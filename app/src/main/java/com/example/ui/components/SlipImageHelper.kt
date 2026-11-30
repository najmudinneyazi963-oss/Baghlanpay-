package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

const val MAX_SLIP_IMAGE_BYTES = 5L * 1024L * 1024L // 5 MB

sealed interface SlipImageImportResult {
    data class Success(val localPath: String, val sizeBytes: Long) : SlipImageImportResult
    data class Error(val messageFa: String) : SlipImageImportResult
}

fun formatFileSizeLabel(bytes: Long): String {
    return when {
        bytes >= 1024L * 1024L -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> "${bytes / 1024L} KB"
        else -> "$bytes B"
    }
}

/**
 * Validates format (JPG/PNG) & max 5 MB size, then persists a local copy inside
 * filesDir/slips/ so the Admin Panel can inspect the photo reliably later.
 */
fun importSlipImageFromUri(context: Context, uri: Uri): SlipImageImportResult {
    val resolver = context.contentResolver
    val mimeType = resolver.getType(uri)?.lowercase()
    val allowedMimes = setOf("image/jpeg", "image/jpg", "image/png")
    if (mimeType != null && mimeType !in allowedMimes) {
        return SlipImageImportResult.Error("فقط فرمت‌های JPG و PNG پشتیبانی می‌شوند")
    }

    var reportedSize: Long = -1L
    runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (idx >= 0 && !cursor.isNull(idx)) {
                    reportedSize = cursor.getLong(idx)
                }
            }
        }
    }
    if (reportedSize > MAX_SLIP_IMAGE_BYTES) {
        return SlipImageImportResult.Error("حجم هر عکس نباید بیشتر از ۵ مگابایت باشد")
    }

    val slipsDir = File(context.filesDir, "slips").apply { if (!exists()) mkdirs() }
    val ext = if (mimeType == "image/png") "png" else "jpg"
    val destFile = File(slipsDir, "slip_${UUID.randomUUID().toString().take(8)}.$ext")

    return runCatching {
        var copiedBytes = 0L
        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                val buffer = ByteArray(8192)
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    copiedBytes += read
                    if (copiedBytes > MAX_SLIP_IMAGE_BYTES) {
                        destFile.delete()
                        return SlipImageImportResult.Error("حجم عکس انتخاب‌شده بیش از ۵ مگابایت است")
                    }
                    output.write(buffer, 0, read)
                }
            }
        } ?: return SlipImageImportResult.Error("امکان خواندن فایل تصویر وجود ندارد")

        if (copiedBytes == 0L) {
            destFile.delete()
            return SlipImageImportResult.Error("فایل تصویر خالی است")
        }
        SlipImageImportResult.Success(destFile.absolutePath, copiedBytes)
    }.getOrElse {
        destFile.delete()
        SlipImageImportResult.Error("خطا در بارگذاری تصویر فیش")
    }
}

fun createCameraSlipTempFile(context: Context): File {
    val cacheSlips = File(context.cacheDir, "slips").apply { if (!exists()) mkdirs() }
    return File(cacheSlips, "cam_${System.currentTimeMillis()}.jpg")
}

fun loadSampledSlipBitmap(path: String, maxDimensionPx: Int = 900): ImageBitmap? {
    return runCatching {
        val file = File(path)
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sampleSize = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        if (maxSide > maxDimensionPx) {
            while (maxSide / (sampleSize * 2) >= maxDimensionPx) {
                sampleSize *= 2
            }
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        BitmapFactory.decodeFile(file.absolutePath, decodeOpts)?.asImageBitmap()
    }.getOrNull()
}
