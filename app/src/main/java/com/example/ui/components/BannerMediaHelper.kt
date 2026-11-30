package com.example.ui.components

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

const val MAX_BANNER_IMAGE_BYTES = 8L * 1024L * 1024L // 8 MB
const val MAX_BANNER_VIDEO_BYTES = 25L * 1024L * 1024L // 25 MB

sealed interface BannerMediaImportResult {
    data class Success(val localPath: String, val sizeBytes: Long, val isVideo: Boolean) : BannerMediaImportResult
    data class Error(val messageFa: String) : BannerMediaImportResult
}

fun importBannerMediaFromUri(
    context: Context,
    uri: Uri,
    expectVideo: Boolean
): BannerMediaImportResult {
    val resolver = context.contentResolver
    val mimeType = resolver.getType(uri)?.lowercase().orEmpty()
    val maxBytes = if (expectVideo) MAX_BANNER_VIDEO_BYTES else MAX_BANNER_IMAGE_BYTES

    if (expectVideo) {
        if (mimeType.isNotEmpty() && !mimeType.startsWith("video/")) {
            return BannerMediaImportResult.Error("لطفاً یک فایل ویدیویی معتبر (MP4 / WebM) انتخاب کنید")
        }
    } else {
        if (mimeType.isNotEmpty() && !mimeType.startsWith("image/")) {
            return BannerMediaImportResult.Error("لطفاً یک تصویر معتبر (JPG / PNG / WebP) انتخاب کنید")
        }
    }

    var reportedSize = -1L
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
    if (reportedSize > maxBytes) {
        val limitMb = maxBytes / (1024L * 1024L)
        return BannerMediaImportResult.Error("حجم فایل انتخاب‌شده نباید بیشتر از $limitMb مگابایت باشد")
    }

    val bannersDir = File(context.filesDir, "banners").apply { if (!exists()) mkdirs() }
    val ext = when {
        expectVideo && mimeType.contains("webm") -> "webm"
        expectVideo -> "mp4"
        mimeType.contains("png") -> "png"
        mimeType.contains("webp") -> "webp"
        else -> "jpg"
    }
    val prefix = if (expectVideo) "vid" else "img"
    val destFile = File(bannersDir, "${prefix}_${UUID.randomUUID().toString().take(8)}.$ext")

    return runCatching {
        var copiedBytes = 0L
        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                val buffer = ByteArray(8192)
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    copiedBytes += read
                    if (copiedBytes > maxBytes) {
                        destFile.delete()
                        val limitMb = maxBytes / (1024L * 1024L)
                        return BannerMediaImportResult.Error("حجم فایل بیش از $limitMb مگابایت است")
                    }
                    output.write(buffer, 0, read)
                }
            }
        } ?: return BannerMediaImportResult.Error("امکان خواندن فایل رسانه وجود ندارد")

        if (copiedBytes == 0L) {
            destFile.delete()
            return BannerMediaImportResult.Error("فایل انتخاب‌شده خالی است")
        }
        BannerMediaImportResult.Success(destFile.absolutePath, copiedBytes, expectVideo)
    }.getOrElse {
        destFile.delete()
        BannerMediaImportResult.Error("خطا در ذخیره فایل رسانه بنر")
    }
}
