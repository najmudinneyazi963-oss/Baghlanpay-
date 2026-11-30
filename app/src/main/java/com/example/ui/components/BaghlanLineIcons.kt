package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * سیستم آیکون‌های خطی یکپارچه بغلان پی (Uniform Thin Line Icons)
 * - ضخامت خط یکسان (1.75f)
 * - گوشه‌های گرد (StrokeCap.Round + StrokeJoin.Round)
 * - رنگ پیش‌فرض: سبز اصلی #0B6E4F، رنگ فعال: سبز روشن #10B981 یا طلایی #C9A227
 */
object BaghlanLineIcons {

    private fun buildLineIcon(
        name: String,
        autoMirror: Boolean = false,
        paths: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror
    ).apply(paths).build()

    private fun ImageVector.Builder.strokePath(pathBuilder: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.75f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero,
            pathBuilder = pathBuilder
        )
    }

    // 1. خانه (Home)
    val Home: ImageVector by lazy {
        buildLineIcon("BaghlanLineHome") {
            strokePath {
                moveTo(3.5f, 10.5f)
                lineTo(12f, 3.5f)
                lineTo(20.5f, 10.5f)
            }
            strokePath {
                moveTo(5.5f, 9.5f)
                verticalLineTo(19.2f)
                curveTo(5.5f, 20.0f, 6.1f, 20.5f, 6.9f, 20.5f)
                horizontalLineTo(17.1f)
                curveTo(17.9f, 20.5f, 18.5f, 20.0f, 18.5f, 19.2f)
                verticalLineTo(9.5f)
            }
            strokePath {
                moveTo(9.8f, 20.5f)
                verticalLineTo(14.5f)
                curveTo(9.8f, 13.7f, 10.4f, 13.1f, 11.2f, 13.1f)
                horizontalLineTo(12.8f)
                curveTo(13.6f, 13.1f, 14.2f, 13.7f, 14.2f, 14.5f)
                verticalLineTo(20.5f)
            }
        }
    }

    // 2. کیف پول (Wallet)
    val Wallet: ImageVector by lazy {
        buildLineIcon("BaghlanLineWallet") {
            strokePath {
                moveTo(4.2f, 6.5f)
                horizontalLineTo(18.5f)
                curveTo(19.6f, 6.5f, 20.5f, 7.4f, 20.5f, 8.5f)
                verticalLineTo(17.5f)
                curveTo(20.5f, 18.6f, 19.6f, 19.5f, 18.5f, 19.5f)
                horizontalLineTo(5.5f)
                curveTo(4.4f, 19.5f, 3.5f, 18.6f, 3.5f, 17.5f)
                verticalLineTo(7.2f)
                curveTo(3.5f, 5.7f, 4.7f, 4.5f, 6.2f, 4.5f)
                horizontalLineTo(17.2f)
            }
            strokePath {
                moveTo(15.5f, 11.2f)
                horizontalLineTo(20.5f)
                verticalLineTo(14.8f)
                horizontalLineTo(15.5f)
                curveTo(14.5f, 14.8f, 13.7f, 14.0f, 13.7f, 13.0f)
                curveTo(13.7f, 12.0f, 14.5f, 11.2f, 15.5f, 11.2f)
                close()
            }
            strokePath {
                moveTo(16.2f, 13.0f)
                horizontalLineTo(16.4f)
            }
        }
    }

    // 3. حواله (Transfer)
    val Transfer: ImageVector by lazy {
        buildLineIcon("BaghlanLineTransfer", autoMirror = true) {
            strokePath {
                moveTo(20.5f, 4.2f)
                lineTo(3.8f, 10.7f)
                lineTo(10.5f, 13.4f)
                lineTo(13.2f, 20.2f)
                lineTo(20.5f, 4.2f)
                close()
            }
            strokePath {
                moveTo(10.5f, 13.4f)
                lineTo(20.2f, 4.5f)
            }
        }
    }

    // 4. خدمات دیجیتال (Services Grid)
    val Services: ImageVector by lazy {
        buildLineIcon("BaghlanLineServices") {
            strokePath {
                moveTo(4.2f, 5.5f)
                horizontalLineTo(9.5f)
                curveTo(10.2f, 5.5f, 10.7f, 6.0f, 10.7f, 6.7f)
                verticalLineTo(9.5f)
                curveTo(10.7f, 10.2f, 10.2f, 10.7f, 9.5f, 10.7f)
                horizontalLineTo(5.4f)
                curveTo(4.7f, 10.7f, 4.2f, 10.2f, 4.2f, 9.5f)
                verticalLineTo(5.5f)
                close()
            }
            strokePath {
                moveTo(13.3f, 5.5f)
                horizontalLineTo(18.6f)
                curveTo(19.3f, 5.5f, 19.8f, 6.0f, 19.8f, 6.7f)
                verticalLineTo(9.5f)
                curveTo(19.8f, 10.2f, 19.3f, 10.7f, 18.6f, 10.7f)
                horizontalLineTo(14.5f)
                curveTo(13.8f, 10.7f, 13.3f, 10.2f, 13.3f, 9.5f)
                verticalLineTo(5.5f)
                close()
            }
            strokePath {
                moveTo(4.2f, 14.5f)
                horizontalLineTo(9.5f)
                curveTo(10.2f, 14.5f, 10.7f, 15.0f, 10.7f, 15.7f)
                verticalLineTo(18.5f)
                curveTo(10.7f, 19.2f, 10.2f, 19.7f, 9.5f, 19.7f)
                horizontalLineTo(5.4f)
                curveTo(4.7f, 19.7f, 4.2f, 19.2f, 4.2f, 18.5f)
                verticalLineTo(14.5f)
                close()
            }
            strokePath {
                moveTo(16.6f, 13.8f)
                lineTo(19.8f, 17.0f)
                lineTo(16.6f, 20.2f)
                lineTo(13.4f, 17.0f)
                close()
            }
        }
    }

    // 5. نمایندگان (Agents / Storefront)
    val Agents: ImageVector by lazy {
        buildLineIcon("BaghlanLineAgents") {
            strokePath {
                moveTo(4.0f, 9.5f)
                lineTo(5.5f, 4.8f)
                horizontalLineTo(18.5f)
                lineTo(20.0f, 9.5f)
            }
            strokePath {
                moveTo(3.5f, 9.5f)
                curveTo(3.5f, 11.0f, 4.7f, 12.1f, 6.2f, 12.1f)
                curveTo(7.7f, 12.1f, 8.9f, 11.0f, 8.9f, 9.5f)
                curveTo(8.9f, 11.0f, 10.3f, 12.1f, 12.0f, 12.1f)
                curveTo(13.7f, 12.1f, 15.1f, 11.0f, 15.1f, 9.5f)
                curveTo(15.1f, 11.0f, 16.3f, 12.1f, 17.8f, 12.1f)
                curveTo(19.3f, 12.1f, 20.5f, 11.0f, 20.5f, 9.5f)
            }
            strokePath {
                moveTo(5.5f, 12.2f)
                verticalLineTo(19.5f)
                horizontalLineTo(18.5f)
                verticalLineTo(12.2f)
            }
            strokePath {
                moveTo(9.8f, 19.5f)
                verticalLineTo(15.0f)
                horizontalLineTo(14.2f)
                verticalLineTo(19.5f)
            }
        }
    }

    // 6. پروفایل (Profile)
    val Profile: ImageVector by lazy {
        buildLineIcon("BaghlanLineProfile") {
            strokePath {
                moveTo(12f, 11.2f)
                curveTo(14.1f, 11.2f, 15.8f, 9.5f, 15.8f, 7.4f)
                curveTo(15.8f, 5.3f, 14.1f, 3.6f, 12f, 3.6f)
                curveTo(9.9f, 3.6f, 8.2f, 5.3f, 8.2f, 7.4f)
                curveTo(8.2f, 9.5f, 9.9f, 11.2f, 12f, 11.2f)
                close()
            }
            strokePath {
                moveTo(5.2f, 20.2f)
                curveTo(5.5f, 16.4f, 8.4f, 14.0f, 12f, 14.0f)
                curveTo(15.6f, 14.0f, 18.5f, 16.4f, 18.8f, 20.2f)
            }
        }
    }

    // 7. شارژ (Mobile Top-Up)
    val TopUp: ImageVector by lazy {
        buildLineIcon("BaghlanLineTopUp") {
            strokePath {
                moveTo(7.2f, 3.5f)
                horizontalLineTo(16.8f)
                curveTo(17.7f, 3.5f, 18.4f, 4.2f, 18.4f, 5.1f)
                verticalLineTo(18.9f)
                curveTo(18.4f, 19.8f, 17.7f, 20.5f, 16.8f, 20.5f)
                horizontalLineTo(7.2f)
                curveTo(6.3f, 20.5f, 5.6f, 19.8f, 5.6f, 18.9f)
                verticalLineTo(5.1f)
                curveTo(5.6f, 4.2f, 6.3f, 3.5f, 7.2f, 3.5f)
                close()
            }
            strokePath {
                moveTo(12.6f, 8.0f)
                lineTo(10.0f, 12.2f)
                horizontalLineTo(13.6f)
                lineTo(11.4f, 16.0f)
            }
        }
    }

    // 8. اینترنت (Internet / Wifi)
    val Internet: ImageVector by lazy {
        buildLineIcon("BaghlanLineInternet") {
            strokePath {
                moveTo(3.4f, 9.4f)
                curveTo(8.2f, 4.9f, 15.8f, 4.9f, 20.6f, 9.4f)
            }
            strokePath {
                moveTo(6.5f, 12.7f)
                curveTo(9.6f, 9.8f, 14.4f, 9.8f, 17.5f, 12.7f)
            }
            strokePath {
                moveTo(9.7f, 16.0f)
                curveTo(11.0f, 14.8f, 13.0f, 14.8f, 14.3f, 16.0f)
            }
            strokePath {
                moveTo(12.0f, 19.0f)
                horizontalLineTo(12.05f)
            }
        }
    }

    // 9. بازی (Gaming / UC & Diamonds)
    val Gaming: ImageVector by lazy {
        buildLineIcon("BaghlanLineGaming") {
            strokePath {
                moveTo(6.8f, 7.2f)
                horizontalLineTo(17.2f)
                curveTo(19.4f, 7.2f, 21.0f, 9.1f, 20.7f, 11.4f)
                lineTo(20.0f, 16.2f)
                curveTo(19.8f, 17.6f, 18.3f, 18.5f, 17.0f, 17.8f)
                lineTo(14.8f, 16.2f)
                horizontalLineTo(9.2f)
                lineTo(7.0f, 17.8f)
                curveTo(5.7f, 18.5f, 4.2f, 17.6f, 4.0f, 16.2f)
                lineTo(3.3f, 11.4f)
                curveTo(3.0f, 9.1f, 4.6f, 7.2f, 6.8f, 7.2f)
                close()
            }
            strokePath {
                moveTo(8.2f, 10.2f)
                verticalLineTo(13.6f)
                moveTo(6.5f, 11.9f)
                horizontalLineTo(9.9f)
            }
            strokePath {
                moveTo(15.2f, 10.8f)
                horizontalLineTo(15.3f)
                moveTo(17.2f, 12.5f)
                horizontalLineTo(17.3f)
            }
        }
    }

    // 10. تبدیل ارز (Currency Exchange)
    val Exchange: ImageVector by lazy {
        buildLineIcon("BaghlanLineExchange", autoMirror = true) {
            strokePath {
                moveTo(4.5f, 8.5f)
                horizontalLineTo(19.0f)
                moveTo(15.5f, 5.0f)
                lineTo(19.2f, 8.5f)
                lineTo(15.5f, 12.0f)
            }
            strokePath {
                moveTo(19.5f, 15.5f)
                horizontalLineTo(5.0f)
                moveTo(8.5f, 12.0f)
                lineTo(4.8f, 15.5f)
                lineTo(8.5f, 19.0f)
            }
        }
    }

    // 11. فیش واریزی (Deposit Slip / Receipt)
    val DepositSlip: ImageVector by lazy {
        buildLineIcon("BaghlanLineDepositSlip") {
            strokePath {
                moveTo(5.5f, 3.8f)
                horizontalLineTo(18.5f)
                verticalLineTo(20.2f)
                lineTo(15.8f, 18.4f)
                lineTo(13.2f, 20.2f)
                lineTo(10.8f, 18.4f)
                lineTo(8.2f, 20.2f)
                lineTo(5.5f, 18.4f)
                close()
            }
            strokePath {
                moveTo(9.0f, 8.5f)
                horizontalLineTo(15.0f)
                moveTo(9.0f, 12.0f)
                horizontalLineTo(15.0f)
                moveTo(9.0f, 15.2f)
                horizontalLineTo(12.5f)
            }
        }
    }

    // 12. موفقیت (Success)
    val Success: ImageVector by lazy {
        buildLineIcon("BaghlanLineSuccess") {
            strokePath {
                moveTo(12.0f, 20.5f)
                curveTo(16.7f, 20.5f, 20.5f, 16.7f, 20.5f, 12.0f)
                curveTo(20.5f, 7.3f, 16.7f, 3.5f, 12.0f, 3.5f)
                curveTo(7.3f, 3.5f, 3.5f, 7.3f, 3.5f, 12.0f)
                curveTo(3.5f, 16.7f, 7.3f, 20.5f, 12.0f, 20.5f)
                close()
            }
            strokePath {
                moveTo(8.5f, 12.3f)
                lineTo(10.9f, 14.7f)
                lineTo(15.8f, 9.6f)
            }
        }
    }

    // 13. خطا (Error)
    val Error: ImageVector by lazy {
        buildLineIcon("BaghlanLineError") {
            strokePath {
                moveTo(12.0f, 20.5f)
                curveTo(16.7f, 20.5f, 20.5f, 16.7f, 20.5f, 12.0f)
                curveTo(20.5f, 7.3f, 16.7f, 3.5f, 12.0f, 3.5f)
                curveTo(7.3f, 3.5f, 3.5f, 7.3f, 3.5f, 12.0f)
                curveTo(3.5f, 16.7f, 7.3f, 20.5f, 12.0f, 20.5f)
                close()
            }
            strokePath {
                moveTo(9.2f, 9.2f)
                lineTo(14.8f, 14.8f)
                moveTo(14.8f, 9.2f)
                lineTo(9.2f, 14.8f)
            }
        }
    }

    // 14. در انتظار (Pending)
    val Pending: ImageVector by lazy {
        buildLineIcon("BaghlanLinePending") {
            strokePath {
                moveTo(12.0f, 20.5f)
                curveTo(16.7f, 20.5f, 20.5f, 16.7f, 20.5f, 12.0f)
                curveTo(20.5f, 7.3f, 16.7f, 3.5f, 12.0f, 3.5f)
                curveTo(7.3f, 3.5f, 3.5f, 7.3f, 3.5f, 12.0f)
                curveTo(3.5f, 16.7f, 7.3f, 20.5f, 12.0f, 20.5f)
                close()
            }
            strokePath {
                moveTo(12.0f, 7.5f)
                verticalLineTo(12.2f)
                lineTo(15.2f, 14.0f)
            }
        }
    }

    val allSpecs: List<Pair<String, ImageVector>> by lazy {
        listOf(
            "خانه" to Home,
            "کیف پول" to Wallet,
            "حواله" to Transfer,
            "خدمات دیجیتال" to Services,
            "نمایندگان" to Agents,
            "پروفایل" to Profile,
            "شارژ" to TopUp,
            "اینترنت" to Internet,
            "بازی" to Gaming,
            "تبدیل ارز" to Exchange,
            "فیش واریزی" to DepositSlip,
            "موفقیت" to Success,
            "خطا" to Error,
            "در انتظار" to Pending
        )
    }
}
