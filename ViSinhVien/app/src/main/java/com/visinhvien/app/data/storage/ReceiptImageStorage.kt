package com.visinhvien.app.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Quản lý ảnh hóa đơn trong bộ nhớ riêng của ứng dụng (filesDir/receipts).
 * Ảnh chụp tạm thời nằm ở cacheDir/camera_temp và chỉ được lưu chính thức khi nhấn Lưu.
 */
class ReceiptImageStorage(context: Context) {
    private val appContext = context.applicationContext
    private val receiptsDir: File = File(appContext.filesDir, RECEIPTS_FOLDER).apply { mkdirs() }
    private val tempDir: File = File(appContext.cacheDir, TEMP_FOLDER).apply { mkdirs() }
    private val authority: String = "${appContext.packageName}.fileprovider"

    fun createTempPhotoFile(): File {
        if (!tempDir.exists()) tempDir.mkdirs()
        return File(tempDir, "temp_${UUID.randomUUID()}.jpg")
    }

    fun getUriForFile(file: File): Uri = FileProvider.getUriForFile(appContext, authority, file)

    /**
     * Nén, xoay đúng hướng EXIF và lưu ảnh từ file tạm vào bộ nhớ riêng của ứng dụng.
     */
    suspend fun persistTempPhoto(tempPath: String): String? = withContext(Dispatchers.IO) {
        val tempFile = File(tempPath)
        if (!tempFile.exists() || tempFile.length() == 0L) return@withContext null

        if (!receiptsDir.exists()) receiptsDir.mkdirs()
        val targetFile = File(receiptsDir, "receipt_${UUID.randomUUID()}.jpg")

        val saved = try {
            val bitmap = decodeSampledBitmapWithOrientation(tempPath, MAX_STORED_DIMENSION)
            if (bitmap != null) {
                FileOutputStream(targetFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                }
                bitmap.recycle()
                true
            } else {
                tempFile.copyTo(targetFile, overwrite = true)
                true
            }
        } catch (_: Exception) {
            targetFile.delete()
            false
        }

        deleteFileQuietly(tempFile)
        if (saved && targetFile.exists()) targetFile.absolutePath else null
    }

    fun deleteImage(path: String?) {
        if (path.isNullOrBlank()) return
        val file = File(path)
        if (isOwnedByApp(file)) {
            deleteFileQuietly(file)
        }
    }

    private fun isOwnedByApp(file: File): Boolean {
        return try {
            val canonical = file.canonicalPath
            canonical.startsWith(receiptsDir.canonicalPath) ||
                canonical.startsWith(tempDir.canonicalPath)
        } catch (_: Exception) {
            false
        }
    }

    private fun deleteFileQuietly(file: File) {
        try {
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
            // Bỏ qua lỗi xóa file không tồn tại hoặc đã bị hệ thống dọn.
        }
    }

    companion object {
        private const val RECEIPTS_FOLDER = "receipts"
        private const val TEMP_FOLDER = "camera_temp"
        private const val MAX_STORED_DIMENSION = 1600
        private const val JPEG_QUALITY = 82

        fun decodeSampledBitmapWithOrientation(path: String, maxSize: Int): Bitmap? {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxSize || bounds.outHeight / sampleSize > maxSize) {
                sampleSize *= 2
            }

            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bitmap = BitmapFactory.decodeFile(path, options) ?: return null
            val rotation = readExifRotation(path)
            if (rotation == 0f) return bitmap

            val matrix = Matrix().apply { postRotate(rotation) }
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated != bitmap) bitmap.recycle()
            return rotated
        }

        private fun readExifRotation(path: String): Float {
            return try {
                val exif = ExifInterface(path)
                when (
                    exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                ) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } catch (_: Exception) {
                0f
            }
        }
    }
}
