package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.content.FileProvider
import com.example.R
import java.io.File

/**
 * خروجی واقعی SVG و PNG لوگوها و بنر فروشگاه‌های اپ برای بغلان پی
 */
object BrandAssetExporter {

    fun buildLogoSvg(variant: BaghlanLogoVariant): String {
        val isMonoWhite = variant == BaghlanLogoVariant.MONO_WHITE
        val isMonoDark = variant == BaghlanLogoVariant.MONO_DARK
        val isHorizontal = variant == BaghlanLogoVariant.HORIZONTAL ||
            variant == BaghlanLogoVariant.MONO_WHITE ||
            variant == BaghlanLogoVariant.MONO_DARK

        val width = if (isHorizontal) 340 else 120
        val height = 120
        val bgFill = when {
            isMonoWhite -> "rgba(255,255,255,0.14)"
            isMonoDark -> "#111827"
            else -> "url(#baghlanEmeraldGrad)"
        }
        val arrowColor = when {
            isMonoWhite -> "#FFFFFF"
            isMonoDark -> "#E5E7EB"
            else -> "#C9A227"
        }
        val titleColor = when {
            isMonoWhite -> "#FFFFFF"
            isMonoDark -> "#111827"
            else -> "#0B6E4F"
        }
        val subtitleColor = when {
            isMonoWhite -> "#E5E7EB"
            isMonoDark -> "#4B5563"
            else -> "#C9A227"
        }
        val strokeAttr = if (isMonoWhite) """ stroke="#FFFFFF" stroke-width="3"""" else ""

        return buildString {
            appendLine("""<svg xmlns="http://www.w3.org/2000/svg" width="$width" height="$height" viewBox="0 0 $width $height">""")
            appendLine("""  <defs>""")
            appendLine("""    <linearGradient id="baghlanEmeraldGrad" x1="0%" y1="0%" x2="100%" y2="100%">""")
            appendLine("""      <stop offset="0%" stop-color="#0B6E4F"/>""")
            appendLine("""      <stop offset="100%" stop-color="#047857"/>""")
            appendLine("""    </linearGradient>""")
            appendLine("""  </defs>""")
            appendLine("""  <rect x="12" y="12" width="96" height="96" rx="24" fill="$bgFill"$strokeAttr/>""")
            appendLine("""  <path d="M38 64 C38 77 48 82 60 82 C72 82 82 77 82 64 V56 H38" fill="none" stroke="#FFFFFF" stroke-width="6.5" stroke-linecap="round" stroke-linejoin="round"/>""")
            appendLine("""  <path d="M46 46 L60 32 L74 46 M60 32 V61" fill="none" stroke="$arrowColor" stroke-width="6.5" stroke-linecap="round" stroke-linejoin="round"/>""")
            if (variant != BaghlanLogoVariant.FAVICON) {
                appendLine("""  <circle cx="60" cy="91" r="4.2" fill="$arrowColor"/>""")
            }
            if (isHorizontal) {
                appendLine("""  <text x="126" y="60" font-family="Vazirmatn, sans-serif" font-size="30" font-weight="700" fill="$titleColor">بغلان پی</text>""")
                appendLine("""  <text x="126" y="86" font-family="Inter, sans-serif" font-size="13" font-weight="600" letter-spacing="2.2" fill="$subtitleColor">BAGHLAN PAY</text>""")
            }
            appendLine("</svg>")
        }
    }

    fun renderLogoPng(variant: BaghlanLogoVariant, sizePx: Int = 512): Bitmap {
        val isMonoWhite = variant == BaghlanLogoVariant.MONO_WHITE
        val isMonoDark = variant == BaghlanLogoVariant.MONO_DARK
        val isHorizontal = variant == BaghlanLogoVariant.HORIZONTAL ||
            variant == BaghlanLogoVariant.MONO_WHITE ||
            variant == BaghlanLogoVariant.MONO_DARK

        val width = if (isHorizontal) (sizePx * 2.5f).toInt() else sizePx
        val height = sizePx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val markSize = sizePx * 0.8f
        val margin = sizePx * 0.1f
        val rect = RectF(margin, margin, margin + markSize, margin + markSize)
        val radius = markSize * 0.24f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when {
            isMonoWhite -> bgPaint.color = Color.argb(40, 255, 255, 255)
            isMonoDark -> bgPaint.color = Color.parseColor("#111827")
            else -> bgPaint.shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                Color.parseColor("#0B6E4F"),
                Color.parseColor("#047857"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radius, radius, bgPaint)

        val archPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = markSize * 0.068f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val archPath = Path().apply {
            moveTo(rect.left + markSize * 0.27f, rect.top + markSize * 0.55f)
            cubicTo(
                rect.left + markSize * 0.27f, rect.top + markSize * 0.69f,
                rect.left + markSize * 0.37f, rect.top + markSize * 0.74f,
                rect.left + markSize * 0.50f, rect.top + markSize * 0.74f
            )
            cubicTo(
                rect.left + markSize * 0.63f, rect.top + markSize * 0.74f,
                rect.left + markSize * 0.73f, rect.top + markSize * 0.69f,
                rect.left + markSize * 0.73f, rect.top + markSize * 0.55f
            )
            lineTo(rect.left + markSize * 0.73f, rect.top + markSize * 0.47f)
            lineTo(rect.left + markSize * 0.27f, rect.top + markSize * 0.47f)
        }
        canvas.drawPath(archPath, archPaint)

        val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when {
                isMonoWhite -> Color.WHITE
                isMonoDark -> Color.parseColor("#E5E7EB")
                else -> Color.parseColor("#C9A227")
            }
            style = Paint.Style.STROKE
            strokeWidth = markSize * 0.068f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val arrowPath = Path().apply {
            moveTo(rect.left + markSize * 0.35f, rect.top + markSize * 0.38f)
            lineTo(rect.left + markSize * 0.50f, rect.top + markSize * 0.22f)
            lineTo(rect.left + markSize * 0.65f, rect.top + markSize * 0.38f)
            moveTo(rect.left + markSize * 0.50f, rect.top + markSize * 0.22f)
            lineTo(rect.left + markSize * 0.50f, rect.top + markSize * 0.52f)
        }
        canvas.drawPath(arrowPath, arrowPaint)

        if (variant != BaghlanLogoVariant.FAVICON) {
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = arrowPaint.color }
            canvas.drawCircle(
                rect.left + markSize * 0.50f,
                rect.top + markSize * 0.83f,
                markSize * 0.044f,
                dotPaint
            )
        }

        if (isHorizontal) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when {
                    isMonoWhite -> Color.WHITE
                    isMonoDark -> Color.parseColor("#111827")
                    else -> Color.parseColor("#0B6E4F")
                }
                textSize = sizePx * 0.24f
                isFakeBoldText = true
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when {
                    isMonoWhite -> Color.parseColor("#E5E7EB")
                    isMonoDark -> Color.parseColor("#4B5563")
                    else -> Color.parseColor("#C9A227")
                }
                textSize = sizePx * 0.11f
                letterSpacing = 0.12f
            }
            val textX = rect.right + sizePx * 0.12f
            canvas.drawText("بغلان پی", textX, sizePx * 0.50f, textPaint)
            canvas.drawText("BAGHLAN PAY", textX, sizePx * 0.69f, subPaint)
        }
        return bitmap
    }

    fun shareLogoSvg(context: Context, variant: BaghlanLogoVariant): Result<File> = runCatching {
        val dir = File(context.cacheDir, "brand_kit").apply { mkdirs() }
        val file = File(dir, "baghlan_pay_${variant.name.lowercase()}.svg")
        file.writeText(buildLogoSvg(variant), Charsets.UTF_8)
        shareFile(context, file, "image/svg+xml", "لوگوی SVG بغلان پی")
        file
    }

    fun shareLogoPng(context: Context, variant: BaghlanLogoVariant): Result<File> = runCatching {
        val dir = File(context.cacheDir, "brand_kit").apply { mkdirs() }
        val file = File(dir, "baghlan_pay_${variant.name.lowercase()}.png")
        val bmp = renderLogoPng(variant)
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        shareFile(context, file, "image/png", "لوگوی PNG بغلان پی")
        file
    }

    fun shareStoreFeaturePng(context: Context): Result<File> = runCatching {
        val dir = File(context.cacheDir, "brand_kit").apply { mkdirs() }
        val file = File(dir, "baghlan_pay_store_feature_1024x500.png")
        val raw = BitmapFactory.decodeResource(context.resources, R.drawable.img_store_feature)
        val scaled = Bitmap.createScaledBitmap(raw, 1024, 500, true)
        file.outputStream().use { scaled.compress(Bitmap.CompressFormat.PNG, 100, it) }
        if (scaled !== raw) scaled.recycle()
        raw.recycle()
        shareFile(context, file, "image/png", "بنر فروشگاه Google Play و کافه‌بازار")
        file
    }

    private fun shareFile(context: Context, file: File, mime: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
