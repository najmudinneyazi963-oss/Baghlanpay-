package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.model.BannerActionType
import com.example.model.BannerInternalDestination
import com.example.model.BannerPlacement
import com.example.model.BannerPresetDrawable
import com.example.model.BannerStyleMode
import com.example.model.CurrencyCode
import com.example.model.DepositSlipPurpose
import com.example.model.DepositSlipStatus
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * Room TypeConverters ensuring exact BigDecimal storage for financial figures
 * alongside legacy Double projections for UI formatting.
 */
class BaghlanTypeConverters {
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? = value?.let { BigDecimal(it) }
}

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["phone"], unique = true),
        Index(value = ["username"]),
        Index(value = ["status"])
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phone: String,
    val fullName: String,
    val username: String = "",
    val passwordHash: String = "",
    val email: String? = null,
    val countryCode: String = "AF",
    val accountTier: String = "STANDARD",
    val referralCode: String = "",
    val profilePhotoPath: String = "",
    val status: String = "active",
    val kycLevel: Int = 1,
    val referrerId: Long? = null,
    val deletedAt: Long? = null, // Soft Delete timestamp
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "user_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class UserProfileEntity(
    @PrimaryKey val userId: Long,
    val nationalId: String? = null,
    val address: String? = null,
    val city: String? = null,
    val birthDate: String? = null
)

@Entity(
    tableName = "wallets",
    indices = [Index(value = ["currencyCode"])]
)
data class WalletEntity(
    @PrimaryKey val currencyCode: String,
    val balance: Double,
    val lockedBalance: Double = 0.0,
    val balanceDecimal: BigDecimal = BigDecimal.valueOf(balance),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Append-only wallet ledger table (never updated or deleted).
 */
@Entity(
    tableName = "wallet_transactions",
    indices = [Index(value = ["walletCurrency", "createdAt"])]
)
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val walletCurrency: String,
    val type: String, // deposit, withdraw, transfer, commission
    val amount: BigDecimal,
    val balanceAfter: BigDecimal,
    val referenceId: String,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["referenceCode"]),
        Index(value = ["status"]),
        Index(value = ["timestampMillis"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val type: String,
    val currencyCode: String,
    val amount: Double,
    val isCredit: Boolean,
    val status: String,
    val timestampMillis: Long,
    val referenceCode: String,
    val counterparty: String,
    val feeAmount: Double = 0.0
)

@Entity(tableName = "sub_agents")
data class SubAgentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val city: String,
    val phone: String,
    val volumeUsd: Double,
    val commissionEarnedAfn: Double,
    val active: Boolean
)

@Entity(tableName = "saved_contacts")
data class SavedContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val city: String,
    val countryName: String
)

@Entity(tableName = "products", indices = [Index(value = ["category"])])
data class ProductEntity(
    @PrimaryKey val id: String,
    val category: String,
    val name: String,
    val nameFa: String,
    val provider: String,
    val priceUsd: BigDecimal,
    val stock: Int,
    val reservedStock: Int = 0,
    val salesCount: Int = 0,
    val isActive: Boolean,
    val deletedAt: Long? = null // Soft delete support
) {
    val availableStock: Int get() = maxOf(0, stock - reservedStock)
}

@Entity(
    tableName = "auto_orders",
    indices = [
        Index(value = ["trackingCode"], unique = true),
        Index(value = ["status"]),
        Index(value = ["createdAt"])
    ]
)
data class AutoOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackingCode: String,
    val productId: String,
    val productTitle: String,
    val category: String,
    val operatorName: String,
    val supplierChannel: String,
    val targetRecipient: String,
    val paymentMethod: String,
    val payCurrencyCode: String,
    val paidAmount: Double,
    val status: String,
    val attemptCount: Int = 0,
    val maxAttempts: Int = 3,
    val stockDeducted: Boolean = false,
    val supplierRefCode: String = "",
    val statusMessage: String = "",
    val agentCommissionAfn: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val activatedAt: Long? = null
)

@Entity(tableName = "admin_alerts", indices = [Index(value = ["createdAt"])])
data class AdminAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val severityHigh: Boolean = true,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "promo_banners",
    indices = [
        Index(value = ["displayOrder"]),
        Index(value = ["isActive"])
    ]
)
data class PromoBannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val badgeText: String = "",
    val ctaLabel: String = "",
    val styleMode: String = BannerStyleMode.SIMPLE_IMAGE.name,
    val presetDrawableKey: String = BannerPresetDrawable.INTERNET_PROMO.key,
    val localMediaPath: String = "",
    val videoDurationSec: Int = 15,
    val actionType: String = BannerActionType.INTERNAL_SCREEN.name,
    val actionTarget: String = BannerInternalDestination.SERVICES_INTERNET.code,
    val placement: String = BannerPlacement.HOME_ONLY.name,
    val displayOrder: Int = 1,
    val startDateMillis: Long = 0L,
    val endDateMillis: Long = 0L,
    val isActive: Boolean = true,
    val clickCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exchange_rates", indices = [Index(value = ["currencyCode"], unique = true)])
data class ExchangeRateEntity(
    @PrimaryKey val currencyCode: String,
    val ratePerUsd: BigDecimal,
    val marginPercent: BigDecimal,
    val isManual: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_logs", indices = [Index(value = ["createdAt"])])
data class AdminLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actorName: String,
    val roleName: String,
    val actionTitle: String,
    val detail: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "deposit_slips",
    indices = [
        Index(value = ["trackingCode"], unique = true),
        Index(value = ["currencyCode"]),
        Index(value = ["status"]),
        Index(value = ["createdAt"])
    ]
)
data class DepositSlipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackingCode: String,
    val submitterName: String,
    val submitterPhone: String,
    val currencyCode: String,
    val destinationAccountId: String,
    val destinationAccountLabel: String,
    val amountDecimal: BigDecimal,
    val amount: Double,
    val purpose: String,
    val orderOrRemittanceCode: String = "",
    val imageUrisSerialized: String = "",
    val description: String = "",
    val status: String = DepositSlipStatus.PENDING.name,
    val adminNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null
) {
    val imagePaths: List<String>
        get() = imageUrisSerialized.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
}

@Dao
interface BaghlanDao {
    @Query("SELECT username FROM users WHERE deletedAt IS NULL AND username != ''")
    fun observeRegisteredUsernames(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity): Long

    @Query("SELECT * FROM wallets")
    fun observeWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets WHERE currencyCode = :code LIMIT 1")
    suspend fun getWallet(code: String): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(wallet: WalletEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallets(wallets: List<WalletEntity>)

    @Query("SELECT COUNT(*) FROM wallets")
    suspend fun walletCount(): Int

    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
    fun observeWalletLedger(): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun appendWalletLedger(entry: WalletTransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<TransactionEntity>)

    @Query("SELECT * FROM sub_agents ORDER BY commissionEarnedAfn DESC")
    fun observeSubAgents(): Flow<List<SubAgentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubAgents(agents: List<SubAgentEntity>)

    @Query("SELECT * FROM saved_contacts ORDER BY id DESC")
    fun observeSavedContacts(): Flow<List<SavedContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedContact(contact: SavedContactEntity)

    @Query("SELECT * FROM admin_logs ORDER BY createdAt DESC LIMIT 100")
    fun observeAdminLogs(): Flow<List<AdminLogEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAdminLog(log: AdminLogEntity)

    @Query("SELECT * FROM products WHERE deletedAt IS NULL")
    fun observeActiveProducts(): Flow<List<ProductEntity>>

    @Query("SELECT COUNT(*) FROM products WHERE deletedAt IS NULL")
    suspend fun productCount(): Int

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Transaction
    suspend fun reserveProductStock(productId: String): Boolean {
        val prod = getProductById(productId) ?: return false
        if (!prod.isActive || prod.availableStock <= 0) return false
        upsertProduct(prod.copy(reservedStock = prod.reservedStock + 1))
        return true
    }

    @Transaction
    suspend fun commitReservedStockAndSale(productId: String) {
        val prod = getProductById(productId) ?: return
        val nextReserved = maxOf(0, prod.reservedStock - 1)
        val nextStock = maxOf(0, prod.stock - 1)
        upsertProduct(
            prod.copy(
                stock = nextStock,
                reservedStock = nextReserved,
                salesCount = prod.salesCount + 1
            )
        )
    }

    @Transaction
    suspend fun releaseReservedStock(productId: String) {
        val prod = getProductById(productId) ?: return
        upsertProduct(prod.copy(reservedStock = maxOf(0, prod.reservedStock - 1)))
    }

    @Query("SELECT * FROM auto_orders ORDER BY createdAt DESC")
    fun observeAutoOrders(): Flow<List<AutoOrderEntity>>

    @Query("SELECT * FROM auto_orders WHERE id = :id LIMIT 1")
    suspend fun getAutoOrderById(id: Long): AutoOrderEntity?

    @Query("SELECT * FROM auto_orders WHERE status = :status ORDER BY createdAt ASC")
    suspend fun getAutoOrdersByStatus(status: String): List<AutoOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAutoOrder(order: AutoOrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateAutoOrder(order: AutoOrderEntity)

    @Query("SELECT * FROM admin_alerts ORDER BY createdAt DESC LIMIT 50")
    fun observeAdminAlerts(): Flow<List<AdminAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminAlert(alert: AdminAlertEntity)

    @Query("UPDATE admin_alerts SET isRead = 1")
    suspend fun markAllAdminAlertsRead()

    @Query("SELECT * FROM promo_banners ORDER BY displayOrder ASC, id ASC")
    fun observeAllBanners(): Flow<List<PromoBannerEntity>>

    @Query("SELECT COUNT(*) FROM promo_banners")
    suspend fun bannerCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanner(banner: PromoBannerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanners(banners: List<PromoBannerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateBanner(banner: PromoBannerEntity)

    @Query("DELETE FROM promo_banners WHERE id = :id")
    suspend fun deleteBannerById(id: Long)

    @Query("UPDATE promo_banners SET clickCount = clickCount + 1 WHERE id = :id")
    suspend fun incrementBannerClick(id: Long)

    @Query("SELECT * FROM exchange_rates")
    fun observeExchangeRates(): Flow<List<ExchangeRateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExchangeRate(rate: ExchangeRateEntity)

    @Query("SELECT * FROM deposit_slips ORDER BY createdAt DESC")
    fun observeDepositSlips(): Flow<List<DepositSlipEntity>>

    @Query("SELECT * FROM deposit_slips WHERE id = :id LIMIT 1")
    suspend fun getDepositSlipById(id: Long): DepositSlipEntity?

    @Query("SELECT COUNT(*) FROM deposit_slips")
    suspend fun slipCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDepositSlip(slip: DepositSlipEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDepositSlips(slips: List<DepositSlipEntity>)

    @Query("UPDATE deposit_slips SET status = :status, adminNote = :adminNote, reviewedAt = :reviewedAt WHERE id = :id")
    suspend fun updateDepositSlipStatus(id: Long, status: String, adminNote: String, reviewedAt: Long)

    @Transaction
    suspend fun reviewDepositSlip(
        slipId: Long,
        approve: Boolean,
        adminNote: String,
        actorName: String,
        roleName: String
    ): DepositSlipEntity? {
        val slip = getDepositSlipById(slipId) ?: return null
        if (slip.status != DepositSlipStatus.PENDING.name) return null
        val nextStatus = if (approve) DepositSlipStatus.APPROVED.name else DepositSlipStatus.REJECTED.name
        val now = System.currentTimeMillis()
        val resolvedNote = adminNote.ifBlank {
            if (approve) "تأیید واریز توسط مدیر" else "عدم تطابق مبلغ یا تصویر فیش"
        }
        updateDepositSlipStatus(slipId, nextStatus, resolvedNote, now)

        if (approve) {
            if (slip.purpose == DepositSlipPurpose.WALLET_TOPUP.name) {
                val tx = TransactionEntity(
                    title = "شارژ کیف پول از فیش ${slip.trackingCode}",
                    subtitle = slip.destinationAccountLabel,
                    type = TransactionType.DEPOSIT.name,
                    currencyCode = slip.currencyCode,
                    amount = slip.amount,
                    isCredit = true,
                    status = TransactionStatus.COMPLETED.name,
                    timestampMillis = now,
                    referenceCode = slip.trackingCode,
                    counterparty = slip.destinationAccountLabel
                )
                adjustWalletAndRecord(slip.currencyCode, slip.amount, tx)
            } else {
                insertTransaction(
                    TransactionEntity(
                        title = "تأیید فیش ${slip.trackingCode}",
                        subtitle = "${slip.destinationAccountLabel}${if (slip.orderOrRemittanceCode.isNotBlank()) " • ${slip.orderOrRemittanceCode}" else ""}",
                        type = TransactionType.DEPOSIT.name,
                        currencyCode = slip.currencyCode,
                        amount = slip.amount,
                        isCredit = false,
                        status = TransactionStatus.COMPLETED.name,
                        timestampMillis = now,
                        referenceCode = slip.trackingCode,
                        counterparty = slip.submitterName
                    )
                )
            }
        }

        insertAdminLog(
            AdminLogEntity(
                actorName = actorName,
                roleName = roleName,
                actionTitle = if (approve) "تأیید فیش واریزی ${slip.currencyCode}" else "رد فیش واریزی ${slip.currencyCode}",
                detail = "${slip.trackingCode} (${slip.submitterName}): $resolvedNote"
            )
        )
        return slip.copy(status = nextStatus, adminNote = resolvedNote, reviewedAt = now)
    }

    @Transaction
    suspend fun adjustWalletAndRecord(
        currencyCode: String,
        delta: Double,
        tx: TransactionEntity
    ): Boolean {
        val current = getWallet(currencyCode) ?: WalletEntity(currencyCode, 0.0)
        val deltaDecimal = BigDecimal.valueOf(delta)
        val updatedDecimal = current.balanceDecimal.add(deltaDecimal)
        if (updatedDecimal < BigDecimal("-0.0001")) return false
        val safeDecimal = if (updatedDecimal < BigDecimal.ZERO) BigDecimal.ZERO else updatedDecimal
        upsertWallet(
            current.copy(
                balance = safeDecimal.toDouble(),
                balanceDecimal = safeDecimal,
                updatedAt = System.currentTimeMillis()
            )
        )
        insertTransaction(tx)
        appendWalletLedger(
            WalletTransactionEntity(
                walletCurrency = currencyCode,
                type = tx.type.lowercase(),
                amount = deltaDecimal,
                balanceAfter = safeDecimal,
                referenceId = tx.referenceCode,
                description = tx.title
            )
        )
        return true
    }

    @Transaction
    suspend fun convertCurrencyAndRecord(
        fromCode: String,
        fromAmount: Double,
        toCode: String,
        toAmount: Double,
        txOut: TransactionEntity,
        txIn: TransactionEntity
    ): Boolean {
        val fromWallet = getWallet(fromCode) ?: return false
        val fromDecimal = BigDecimal.valueOf(fromAmount)
        if (fromWallet.balanceDecimal < fromDecimal) return false
        val toWallet = getWallet(toCode) ?: WalletEntity(toCode, 0.0)
        val toDecimal = BigDecimal.valueOf(toAmount)

        val nextFrom = fromWallet.balanceDecimal.subtract(fromDecimal)
        val nextTo = toWallet.balanceDecimal.add(toDecimal)

        upsertWallet(fromWallet.copy(balance = nextFrom.toDouble(), balanceDecimal = nextFrom))
        upsertWallet(toWallet.copy(balance = nextTo.toDouble(), balanceDecimal = nextTo))
        insertTransaction(txOut)
        insertTransaction(txIn)
        appendWalletLedger(
            WalletTransactionEntity(
                walletCurrency = fromCode,
                type = "transfer",
                amount = fromDecimal.negate(),
                balanceAfter = nextFrom,
                referenceId = txOut.referenceCode,
                description = txOut.title
            )
        )
        appendWalletLedger(
            WalletTransactionEntity(
                walletCurrency = toCode,
                type = "deposit",
                amount = toDecimal,
                balanceAfter = nextTo,
                referenceId = txIn.referenceCode,
                description = txIn.title
            )
        )
        return true
    }
}

@Database(
    entities = [
        UserEntity::class,
        UserProfileEntity::class,
        WalletEntity::class,
        WalletTransactionEntity::class,
        TransactionEntity::class,
        SubAgentEntity::class,
        SavedContactEntity::class,
        ProductEntity::class,
        ExchangeRateEntity::class,
        AdminLogEntity::class,
        DepositSlipEntity::class,
        AutoOrderEntity::class,
        AdminAlertEntity::class,
        PromoBannerEntity::class
    ],
    version = 7,
    exportSchema = false
)
@TypeConverters(BaghlanTypeConverters::class)
abstract class BaghlanDatabase : RoomDatabase() {
    abstract fun baghlanDao(): BaghlanDao

    companion object {
        @Volatile
        private var INSTANCE: BaghlanDatabase? = null

        fun getInstance(context: Context): BaghlanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BaghlanDatabase::class.java,
                    "baghlan_pay.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}

object SeedData {
    fun initialWallets(): List<WalletEntity> = listOf(
        WalletEntity(CurrencyCode.AFN.code, 48500.0, 0.0, BigDecimal("48500.0000")),
        WalletEntity(CurrencyCode.IRT.code, 26500000.0, 0.0, BigDecimal("26500000.0000")),
        WalletEntity(CurrencyCode.TRY.code, 8450.0, 0.0, BigDecimal("8450.0000")),
        WalletEntity(CurrencyCode.USD.code, 640.0, 0.0, BigDecimal("640.0000")),
        WalletEntity(CurrencyCode.USDT.code, 320.0, 0.0, BigDecimal("320.0000"))
    )

    fun initialTransactions(): List<TransactionEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            TransactionEntity(
                title = "حواله به نمایندگی کابل",
                subtitle = "افغانستان • صرافی امین شهرنو",
                type = TransactionType.TRANSFER.name,
                currencyCode = CurrencyCode.AFN.code,
                amount = 15000.0,
                isCredit = false,
                status = TransactionStatus.COMPLETED.name,
                timestampMillis = now - 35 * 60_000L,
                referenceCode = "BGL-98421",
                counterparty = "صرافی امین شهرنو",
                feeAmount = 120.0
            ),
            TransactionEntity(
                title = "بسته اینترنت ۱۵ گیگابایت روشن",
                subtitle = "۰۷۹۹۱۲۳۴۵۶ • فعالسازی خودکار",
                type = TransactionType.SERVICE_INTERNET.name,
                currencyCode = CurrencyCode.AFN.code,
                amount = 430.0,
                isCredit = false,
                status = TransactionStatus.COMPLETED.name,
                timestampMillis = now - 3 * 3600_000L,
                referenceCode = "BGL-98410",
                counterparty = "روشن (Roshan)"
            ),
            TransactionEntity(
                title = "واریز از صرافی استانبول",
                subtitle = "ترکیه ← کیف پول لیر",
                type = TransactionType.DEPOSIT.name,
                currencyCode = CurrencyCode.TRY.code,
                amount = 4200.0,
                isCredit = true,
                status = TransactionStatus.COMPLETED.name,
                timestampMillis = now - 9 * 3600_000L,
                referenceCode = "BGL-98395",
                counterparty = "دفتر آکسارای استانبول"
            ),
            TransactionEntity(
                title = "۶۶۰ UC پابجی موبایل",
                subtitle = "ID: 5184920312 • تحویل فوری",
                type = TransactionType.SERVICE_UC.name,
                currencyCode = CurrencyCode.USD.code,
                amount = 9.80,
                isCredit = false,
                status = TransactionStatus.COMPLETED.name,
                timestampMillis = now - 26 * 3600_000L,
                referenceCode = "BGL-98340",
                counterparty = "PUBG Mobile"
            ),
            TransactionEntity(
                title = "کمیسیون ۳٪ نمایندگی",
                subtitle = "سفارش مشتری • حواله مشهد",
                type = TransactionType.COMMISSION.name,
                currencyCode = CurrencyCode.AFN.code,
                amount = 640.0,
                isCredit = true,
                status = TransactionStatus.COMPLETED.name,
                timestampMillis = now - 30 * 3600_000L,
                referenceCode = "COM-7721",
                counterparty = "زیرمجموعه پلخمری"
            ),
            TransactionEntity(
                title = "تبدیل دلار به تومان",
                subtitle = "۱۰۰ دلار ← ۶,۴۲۰,۰۰۰ تومان",
                type = TransactionType.EXCHANGE.name,
                currencyCode = CurrencyCode.IRT.code,
                amount = 6420000.0,
                isCredit = true,
                status = TransactionStatus.COMPLETED.name,
                timestampMillis = now - 48 * 3600_000L,
                referenceCode = "FX-4490",
                counterparty = "صرافی داخلی بغلان پی"
            )
        )
    }

    fun initialSubAgents(): List<SubAgentEntity> = listOf(
        SubAgentEntity(
            name = "صرافی برادران نوری",
            city = "پلخمری، بغلان",
            phone = "+93 799 221 440",
            volumeUsd = 14800.0,
            commissionEarnedAfn = 30850.0,
            active = true
        ),
        SubAgentEntity(
            name = "نمایندگی مزار شریف",
            city = "بلخ",
            phone = "+93 700 554 312",
            volumeUsd = 9650.0,
            commissionEarnedAfn = 20120.0,
            active = true
        ),
        SubAgentEntity(
            name = "دفتر خدمات گلشهر",
            city = "مشهد، ایران",
            phone = "+98 915 330 9812",
            volumeUsd = 7400.0,
            commissionEarnedAfn = 15430.0,
            active = true
        ),
        SubAgentEntity(
            name = "مرکز حواله زیتون‌بورنو",
            city = "استانبول، ترکیه",
            phone = "+90 537 884 1209",
            volumeUsd = 4200.0,
            commissionEarnedAfn = 8750.0,
            active = false
        )
    )

    fun initialDepositSlips(): List<DepositSlipEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            DepositSlipEntity(
                trackingCode = "SLP-748201",
                submitterName = "مریم سادات حسینی",
                submitterPhone = "+98 912 650 3319",
                currencyCode = CurrencyCode.IRT.code,
                destinationAccountId = "acc_irt_mellat",
                destinationAccountLabel = "بانک ملت - ۶۰۳۷****۴۵۶۷",
                amountDecimal = BigDecimal("5000000"),
                amount = 5_000_000.0,
                purpose = DepositSlipPurpose.WALLET_TOPUP.name,
                orderOrRemittanceCode = "",
                description = "واریز بابت شارژ کیف پول تومان • شبا ملت",
                status = DepositSlipStatus.PENDING.name,
                createdAt = now - 25 * 60_000L
            ),
            DepositSlipEntity(
                trackingCode = "SLP-748188",
                submitterName = "احمد فهیم بغلانی",
                submitterPhone = "+93 799 123 456",
                currencyCode = CurrencyCode.AFN.code,
                destinationAccountId = "acc_afn_azizi",
                destinationAccountLabel = "عزیزی بانک (کابل) - ۰۰۴۱****۷۸۲۰",
                amountDecimal = BigDecimal("18000"),
                amount = 18_000.0,
                purpose = DepositSlipPurpose.REMITTANCE_PAYMENT.name,
                orderOrRemittanceCode = "TRF-849201",
                description = "فیش پرداخت حواله کابل",
                status = DepositSlipStatus.PENDING.name,
                createdAt = now - 75 * 60_000L
            ),
            DepositSlipEntity(
                trackingCode = "SLP-748112",
                submitterName = "فریدون کارگر",
                submitterPhone = "+90 535 219 8840",
                currencyCode = CurrencyCode.TRY.code,
                destinationAccountId = "acc_try_ziraat",
                destinationAccountLabel = "Ziraat Bankası - TR44****8910",
                amountDecimal = BigDecimal("4500"),
                amount = 4_500.0,
                purpose = DepositSlipPurpose.WALLET_TOPUP.name,
                orderOrRemittanceCode = "",
                description = "Havale Ziraat Bank - شارژ کیف پول لیر",
                status = DepositSlipStatus.APPROVED.name,
                adminNote = "تأیید و به کیف پول لیر اضافه شد",
                createdAt = now - 8 * 3600_000L,
                reviewedAt = now - 7 * 3600_000L
            )
        )
    }

    fun initialProducts(): List<ProductEntity> =
        com.example.model.SampleCatalog.digitalProducts.mapIndexed { index, p ->
            ProductEntity(
                id = p.id,
                category = p.category.name,
                name = p.titleEn,
                nameFa = p.titleFa,
                provider = p.operatorName,
                priceUsd = BigDecimal.valueOf(p.priceUsd),
                stock = if (index % 3 == 0) 25 else 140,
                reservedStock = 0,
                salesCount = 38 + index * 11,
                isActive = true,
                deletedAt = null
            )
        }

    fun initialPromoBanners(nowMillis: Long = System.currentTimeMillis()): List<PromoBannerEntity> {
        val thirtyDaysMs = 30L * 24L * 3600_000L
        return listOf(
            PromoBannerEntity(
                title = "۵۰٪ تخفیف بسته اینترنت پرسرعت",
                subtitle = "فعالسازی کاملاً خودکار بسته‌های روشن، اتصالات و MTN در کمتر از ۵ ثانیه",
                badgeText = "پیشنهاد ویژه",
                ctaLabel = "همین حالا بخر",
                styleMode = BannerStyleMode.HYBRID_CTA.name,
                presetDrawableKey = BannerPresetDrawable.INTERNET_PROMO.key,
                actionType = BannerActionType.PRODUCT.name,
                actionTarget = "roshan_15gb",
                placement = BannerPlacement.HOME_AND_SERVICES.name,
                displayOrder = 1,
                startDateMillis = nowMillis - 24L * 3600_000L,
                endDateMillis = nowMillis + thirtyDaysMs,
                isActive = true,
                clickCount = 142
            ),
            PromoBannerEntity(
                title = "ویدیو معرفی حواله فوری بغلان پی",
                subtitle = "انتقال وجه آنی بین ایران، افغانستان و ترکیه با نرخ لحظه‌ای و کارمزد شفاف",
                badgeText = "ویدیو ۱۵ ثانیه",
                ctaLabel = "ارسال حواله",
                styleMode = BannerStyleMode.VIDEO.name,
                presetDrawableKey = BannerPresetDrawable.REMITTANCE_PROMO.key,
                videoDurationSec = 15,
                actionType = BannerActionType.INTERNAL_SCREEN.name,
                actionTarget = BannerInternalDestination.TRANSFER.code,
                placement = BannerPlacement.HOME_ONLY.name,
                displayOrder = 2,
                startDateMillis = 0L,
                endDateMillis = 0L,
                isActive = true,
                clickCount = 96
            ),
            PromoBannerEntity(
                title = "تحویل آنی الماس و UC پابجی موبایل",
                subtitle = "شارژ مستقیم بدون نیاز به رمز عبور و با پشتیبانی ۲۴ ساعته",
                badgeText = "تحویل فوری",
                ctaLabel = "",
                styleMode = BannerStyleMode.SIMPLE_IMAGE.name,
                presetDrawableKey = BannerPresetDrawable.GAMING_PROMO.key,
                actionType = BannerActionType.INTERNAL_SCREEN.name,
                actionTarget = BannerInternalDestination.SERVICES_GAMING.code,
                placement = BannerPlacement.ALL_PAGES.name,
                displayOrder = 3,
                startDateMillis = 0L,
                endDateMillis = 0L,
                isActive = true,
                clickCount = 78
            ),
            PromoBannerEntity(
                title = "کسب درآمد ۳٪ در پنل نمایندگی",
                subtitle = "سود تضمینی از فروش هر بسته اینترنت، شارژ و حواله مشتریان شما",
                badgeText = "ویژه نمایندگان",
                ctaLabel = "مشاهده پنل",
                styleMode = BannerStyleMode.HYBRID_CTA.name,
                presetDrawableKey = BannerPresetDrawable.GOLD_CARD.key,
                actionType = BannerActionType.INTERNAL_SCREEN.name,
                actionTarget = BannerInternalDestination.AGENTS.code,
                placement = BannerPlacement.HOME_ONLY.name,
                displayOrder = 4,
                startDateMillis = 0L,
                endDateMillis = 0L,
                isActive = true,
                clickCount = 51
            )
        )
    }
}
