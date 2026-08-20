package cz.muni.fi.pv239.features.materials.domain

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.File

object ScannedImageBitmapDecoder {
    fun decode(
        file: File,
        maxWidth: Int,
        maxHeight: Int
    ): Bitmap? {
        val bitmap = BitmapFactory.Options().run {
            inJustDecodeBounds = true
            BitmapFactory.decodeFile(file.absolutePath, this)
            inSampleSize = calculateInSampleSize(outWidth, outHeight, maxWidth, maxHeight)
            inJustDecodeBounds = false
            BitmapFactory.decodeFile(file.absolutePath, this)
        }

        return bitmap?.rotateForExif(file)
    }

    private fun calculateInSampleSize(
        width: Int,
        height: Int,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        if (width <= 0 || height <= 0) return 1

        var sampleSize = 1
        var currentWidth = width
        var currentHeight = height

        while (currentWidth / 2 >= reqWidth && currentHeight / 2 >= reqHeight) {
            sampleSize *= 2
            currentWidth /= 2
            currentHeight /= 2
        }

        return sampleSize
    }

    private fun Bitmap.rotateForExif(file: File): Bitmap {
        val orientation = runCatching {
            ExifInterface(file).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val rotation = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        if (rotation == 0f) return this

        val rotatedBitmap = Bitmap.createBitmap(
            this,
            0,
            0,
            width,
            height,
            Matrix().apply { postRotate(rotation) },
            true
        )
        recycle()
        return rotatedBitmap
    }
}
