package com.lazycoder.expensemonitor.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

private const val PHOTO_FILE_NAME = "profile_photo.jpg"
private const val MAX_DIMENSION = 512
private const val JPEG_QUALITY = 85

/** The photo lives in local app storage (context.filesDir), not DataStore — DataStore is
 * for small values only. No reactivity here: spec's own wording ("refreshed whenever
 * returning from Profile to Home") describes a reload-on-screen-entry pattern, not a
 * live stream, so callers just re-call loadPhoto() when their screen re-enters. */
@Singleton
class ProfilePhotoStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val photoFile: File get() = File(context.filesDir, PHOTO_FILE_NAME)

    fun hasPhoto(): Boolean = photoFile.exists()

    fun loadPhoto(): Bitmap? = if (photoFile.exists()) BitmapFactory.decodeFile(photoFile.path) else null

    fun savePhoto(bitmap: Bitmap) {
        val scaled = downscale(bitmap)
        FileOutputStream(photoFile).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
        }
    }

    fun deletePhoto() {
        if (photoFile.exists()) photoFile.delete()
    }

    private fun downscale(bitmap: Bitmap): Bitmap {
        val largestSide = maxOf(bitmap.width, bitmap.height)
        if (largestSide <= MAX_DIMENSION) return bitmap
        val scale = MAX_DIMENSION.toFloat() / largestSide
        val width = (bitmap.width * scale).toInt()
        val height = (bitmap.height * scale).toInt()
        return Bitmap.createScaledBitmap(bitmap, min(width, MAX_DIMENSION), min(height, MAX_DIMENSION), true)
    }
}
