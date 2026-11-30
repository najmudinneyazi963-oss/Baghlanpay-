package com.example.model

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.PromoBannerEntity

enum class BannerStyleMode(val titleFa: String) {
    SIMPLE_IMAGE("بنر تصویری ساده"),
    VIDEO("بنر ویدیویی"),
    HYBRID_CTA("بنر ترکیبی (عکس + دکمه)")
}

enum class BannerActionType(val titleFa: String) {
    PRODUCT("محصول خاص"),
    INTERNAL_SCREEN("صفحه داخلی"),
    EXTERNAL_URL("لینک خارجی")
}

enum class BannerInternalDestination(val code: String, val titleFa: String) {
    TRANSFER("TRANSFER", "صفحه حواله ارزی"),
    SERVICES_INTERNET("SERVICES_INTERNET", "بسته‌های اینترنت و شارژ"),
    SERVICES_GAMING("SERVICES_GAMING", "الماس و UC بازی"),
    WALLET_CONVERT("WALLET_CONVERT", "تبدیل ارز کیف پول"),
    DEPOSIT_SLIP("DEPOSIT_SLIP", "ثبت فیش واریزی"),
    AGENTS("AGENTS", "پنل نمایندگان")
}

enum class BannerScreenSlot {
    HOME,
    SERVICES,
    WALLET,
    AGENTS
}

enum class BannerPlacement(val titleFa: String) {
    HOME_ONLY("فقط صفحه اصلی"),
    HOME_AND_SERVICES("صفحه اصلی و خدمات"),
    SERVICES_ONLY("فقط صفحه خدمات دیجیتال"),
    WALLET_ONLY("فقط صفحه کیف پول"),
    ALL_PAGES("صفحه اصلی و صفحات دیگر");

    fun matches(slot: BannerScreenSlot): Boolean = when (this) {
        HOME_ONLY -> slot == BannerScreenSlot.HOME
        HOME_AND_SERVICES -> slot == BannerScreenSlot.HOME || slot == BannerScreenSlot.SERVICES
        SERVICES_ONLY -> slot == BannerScreenSlot.SERVICES
        WALLET_ONLY -> slot == BannerScreenSlot.WALLET
        ALL_PAGES -> true
    }
}

enum class BannerScheduleStatus(val titleFa: String) {
    LIVE("در حال نمایش"),
    SCHEDULED("زمان‌بندی شده"),
    EXPIRED("منقضی شده"),
    DISABLED("غیرفعال")
}

enum class BannerPresetDrawable(
    val key: String,
    val titleFa: String,
    @DrawableRes val drawableRes: Int
) {
    INTERNET_PROMO("internet_promo", "پیشنهاد اینترنت پرسرعت", R.drawable.img_banner_internet_promo),
    REMITTANCE_PROMO("remittance_promo", "حواله فوری بین‌المللی", R.drawable.img_banner_remittance_promo),
    GAMING_PROMO("gaming_promo", "فروشگاه UC و الماس", R.drawable.img_banner_gaming_promo),
    GOLD_CARD("gold_card", "طرح ویژه نمایندگان", R.drawable.img_card_bg);

    companion object {
        fun fromKey(key: String): BannerPresetDrawable =
            entries.firstOrNull { it.key == key } ?: INTERNET_PROMO
    }
}

object BannerPolicy {
    const val MAX_ACTIVE_SLIDES = 5
    const val AUTO_SLIDE_INTERVAL_MS = 4_500L

    fun parseStyleMode(raw: String): BannerStyleMode =
        BannerStyleMode.entries.firstOrNull { it.name == raw } ?: BannerStyleMode.SIMPLE_IMAGE

    fun parseActionType(raw: String): BannerActionType =
        BannerActionType.entries.firstOrNull { it.name == raw } ?: BannerActionType.INTERNAL_SCREEN

    fun parsePlacement(raw: String): BannerPlacement =
        BannerPlacement.entries.firstOrNull { it.name == raw } ?: BannerPlacement.HOME_ONLY

    fun scheduleStatus(
        banner: PromoBannerEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): BannerScheduleStatus {
        if (!banner.isActive) return BannerScheduleStatus.DISABLED
        if (banner.startDateMillis > 0L && nowMillis < banner.startDateMillis) {
            return BannerScheduleStatus.SCHEDULED
        }
        if (banner.endDateMillis > 0L && nowMillis > banner.endDateMillis) {
            return BannerScheduleStatus.EXPIRED
        }
        return BannerScheduleStatus.LIVE
    }

    fun filterActiveForSlot(
        banners: List<PromoBannerEntity>,
        slot: BannerScreenSlot,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PromoBannerEntity> {
        return banners
            .asSequence()
            .filter { scheduleStatus(it, nowMillis) == BannerScheduleStatus.LIVE }
            .filter { parsePlacement(it.placement).matches(slot) }
            .sortedWith(compareBy<PromoBannerEntity> { it.displayOrder }.thenBy { it.id })
            .take(MAX_ACTIVE_SLIDES)
            .toList()
    }

    fun actionSummaryFa(banner: PromoBannerEntity): String {
        return when (parseActionType(banner.actionType)) {
            BannerActionType.PRODUCT -> {
                val prod = SampleCatalog.digitalProducts.firstOrNull { it.id == banner.actionTarget }
                "محصول: ${prod?.titleFa ?: banner.actionTarget}"
            }
            BannerActionType.INTERNAL_SCREEN -> {
                val dest = BannerInternalDestination.entries.firstOrNull { it.code == banner.actionTarget }
                "صفحه: ${dest?.titleFa ?: banner.actionTarget}"
            }
            BannerActionType.EXTERNAL_URL -> "لینک: ${banner.actionTarget}"
        }
    }
}
