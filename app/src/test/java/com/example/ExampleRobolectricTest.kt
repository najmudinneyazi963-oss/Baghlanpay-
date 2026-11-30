package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.BaghlanDatabase
import com.example.data.SeedData
import com.example.data.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("بغلان پی", appName)
  }

  @Test
  fun `postgres schema asset contains partitioned transactions and append only ledger`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sql = context.assets.open("baghlan_pay_postgres_schema.sql").bufferedReader().use { it.readText() }
    assertTrue(sql.contains("CREATE TABLE wallet_transactions"))
    assertTrue(sql.contains("PARTITION BY RANGE (created_at)"))
    assertTrue(sql.contains("NUMERIC(18,4)"))
    assertTrue(sql.contains("idx_tx_tracking_code"))
  }

  @Test
  fun `room database appends wallet ledger atomically on adjustment`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, BaghlanDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val dao = db.baghlanDao()
      dao.upsertWallets(SeedData.initialWallets())
      val ok = dao.adjustWalletAndRecord(
        currencyCode = "USD",
        delta = 100.0,
        tx = TransactionEntity(
          title = "Test Deposit",
          subtitle = "Unit",
          type = "DEPOSIT",
          currencyCode = "USD",
          amount = 100.0,
          isCredit = true,
          status = "COMPLETED",
          timestampMillis = 123456L,
          referenceCode = "TST-100",
          counterparty = "Test"
        )
      )
      assertTrue(ok)
      val ledger = dao.observeWalletLedger().first()
      assertEquals(1, ledger.size)
      assertEquals("TST-100", ledger.first().referenceId)
      assertEquals("740.0000", ledger.first().balanceAfter.setScale(4).toPlainString())
    } finally {
      db.close()
    }
  }

  @Test
  fun `deposit slip submission and admin approval credits matching currency wallet`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, BaghlanDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val dao = db.baghlanDao()
      dao.upsertWallets(SeedData.initialWallets())
      val slipId = dao.insertDepositSlip(
        com.example.data.DepositSlipEntity(
          trackingCode = "SLP-990011",
          submitterName = "احمد فهیم",
          submitterPhone = "+93799123456",
          currencyCode = "IRT",
          destinationAccountId = "acc_irt_mellat",
          destinationAccountLabel = "بانک ملت - ۶۰۳۷****۴۵۶۷",
          amountDecimal = java.math.BigDecimal("5000000"),
          amount = 5_000_000.0,
          purpose = com.example.model.DepositSlipPurpose.WALLET_TOPUP.name,
          imageUrisSerialized = "/tmp/slip1.jpg",
          status = com.example.model.DepositSlipStatus.PENDING.name
        )
      )
      val reviewed = dao.reviewDepositSlip(
        slipId = slipId,
        approve = true,
        adminNote = "تأیید واریز بانک ملت",
        actorName = "نصرت مقیمی",
        roleName = "SUPER_ADMIN"
      )
      assertEquals(com.example.model.DepositSlipStatus.APPROVED.name, reviewed?.status)
      val irtWallet = dao.getWallet("IRT")
      assertEquals("31500000.0000", irtWallet?.balanceDecimal?.setScale(4)?.toPlainString())
    } finally {
      db.close()
    }
  }

  @Test
  fun `registerUser persists username hashed password and country currency`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, BaghlanDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val dao = db.baghlanDao()
      val prefsRepo = com.example.data.UserPreferencesRepository(context)
      val repo = com.example.data.BaghlanRepository(dao, prefsRepo)

      repo.registerUser(
        fullName = "احمد محمدی",
        phone = "+98 9121234567",
        username = "ahmad_mohammadi",
        password = "Baghlan@2026",
        purchasePin = "4829",
        country = com.example.model.Country.IRAN,
        tier = com.example.model.AccountTier.GOLD,
        language = com.example.localization.AppLanguage.PERSIAN,
        referralCode = "BGL-2026",
        profilePhotoPath = ""
      )

      val usernames = dao.observeRegisteredUsernames().first()
      assertTrue(usernames.contains("ahmad_mohammadi"))

      val prefs = prefsRepo.preferences.first()
      assertTrue(prefs.isLoggedIn)
      assertEquals("ahmad_mohammadi", prefs.username)
      assertEquals("IR", prefs.countryCode)
      assertEquals("4829", prefs.purchasePin)
      assertEquals(com.example.model.CurrencyCode.IRT, prefs.displayCurrency)
      assertEquals(com.example.model.AccountTier.GOLD, prefs.accountTier)
    } finally {
      db.close()
    }
  }

  @Test
  fun `autoOrderProcessor retries offline failures preserves stock emits admin alert and activates when online`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, BaghlanDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val dao = db.baghlanDao()
      dao.upsertWallets(SeedData.initialWallets())
      dao.upsertProducts(SeedData.initialProducts())

      var mode = com.example.model.SupplierApiMode.OFFLINE
      val processor = com.example.data.AutoOrderProcessor(
        dao = dao,
        gateway = com.example.data.DefaultSupplierApiGateway(
          modeProvider = { mode },
          simulatedNetworkDelayMs = 0L
        ),
        retryBackoffMs = 0L,
        autoStartWorker = false
      )

      val roshan = com.example.model.SampleCatalog.digitalProducts.first { it.id == "roshan_15gb" }
      val initialStock = dao.getProductById(roshan.id)!!.stock

      // 1. Offline API -> Queues for retry, releases stock reservation, alerts admin
      val submitOffline = processor.enqueueAutoPurchase(
        product = roshan,
        rawRecipient = "0799123456",
        paymentMethod = com.example.model.AutoPaymentMethod.WALLET,
        payCurrency = com.example.model.CurrencyCode.AFN,
        tier = com.example.model.AccountTier.AGENT,
        language = com.example.localization.AppLanguage.PERSIAN
      )
      assertTrue(submitOffline is com.example.data.AutoOrderSubmitResult.Queued)
      val orderId = (submitOffline as com.example.data.AutoOrderSubmitResult.Queued).orderId
      processor.processOrderSynchronously(orderId)

      val queuedOrder = dao.getAutoOrderById(orderId)!!
      assertEquals(com.example.model.AutoOrderStatus.QUEUED_RETRY.name, queuedOrder.status)
      assertEquals(3, queuedOrder.attemptCount)
      assertEquals(false, queuedOrder.stockDeducted)
      val stockAfterFail = dao.getProductById(roshan.id)!!
      assertEquals(initialStock, stockAfterFail.stock)
      assertEquals(0, stockAfterFail.reservedStock)

      val alerts = dao.observeAdminAlerts().first()
      assertTrue(alerts.isNotEmpty())

      // 2. API recovers (RETRY_THEN_SUCCESS) -> Retry succeeds on attempt 2 and deducts stock
      mode = com.example.model.SupplierApiMode.RETRY_THEN_SUCCESS
      dao.reserveProductStock(roshan.id)
      processor.processOrderSynchronously(orderId)

      val activatedOrder = dao.getAutoOrderById(orderId)!!
      assertEquals(com.example.model.AutoOrderStatus.ACTIVATED.name, activatedOrder.status)
      assertEquals(2, activatedOrder.attemptCount)
      assertTrue(activatedOrder.stockDeducted)
      assertEquals(initialStock - 1, dao.getProductById(roshan.id)!!.stock)

      // 3. Insufficient wallet balance stops purchase before creating an order
      val currentUsd = dao.getWallet("USD")!!.balance
      val drainAmount = (currentUsd - 0.1).coerceAtLeast(0.0)
      dao.adjustWalletAndRecord(
        "USD",
        -drainAmount,
        TransactionEntity(
          title = "Drain",
          subtitle = "Test",
          type = "WITHDRAW",
          currencyCode = "USD",
          amount = drainAmount,
          isCredit = false,
          status = "COMPLETED",
          timestampMillis = 1L,
          referenceCode = "DRN-1",
          counterparty = "Test"
        )
      )
      val insufficient = processor.enqueueAutoPurchase(
        product = roshan,
        rawRecipient = "0799123456",
        paymentMethod = com.example.model.AutoPaymentMethod.WALLET,
        payCurrency = com.example.model.CurrencyCode.USD,
        tier = com.example.model.AccountTier.STANDARD,
        language = com.example.localization.AppLanguage.PERSIAN
      )
      assertTrue(insufficient is com.example.data.AutoOrderSubmitResult.InsufficientBalance)
    } finally {
      db.close()
    }
  }

  @Test
  fun `promoBannerDao seeds initial banners orders by displayOrder and tracks clicks`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, BaghlanDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val dao = db.baghlanDao()
      dao.insertBanners(SeedData.initialPromoBanners())
      val seeded = dao.observeAllBanners().first()
      assertEquals(4, seeded.size)
      assertEquals(1, seeded.first().displayOrder)

      val targetId = seeded.first().id
      val initialClicks = seeded.first().clickCount
      dao.incrementBannerClick(targetId)
      val afterClick = dao.observeAllBanners().first().first { it.id == targetId }
      assertEquals(initialClicks + 1, afterClick.clickCount)

      dao.deleteBannerById(targetId)
      assertEquals(3, dao.observeAllBanners().first().size)
    } finally {
      db.close()
    }
  }
}
