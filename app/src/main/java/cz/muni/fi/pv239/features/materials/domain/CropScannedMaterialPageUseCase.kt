package cz.muni.fi.pv239.features.materials.domain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import cz.muni.fi.pv239.features.materials.presentation.model.ScanCropPoint
import cz.muni.fi.pv239.features.materials.presentation.model.ScanCropSelection
import cz.muni.fi.pv239.features.materials.presentation.model.ScannedMaterialPage
import java.io.File
import java.io.FileOutputStream
import kotlin.math.hypot
import kotlin.math.roundToInt
import javax.inject.Inject

class CropScannedMaterialPageUseCase @Inject constructor() {
    operator fun invoke(
        page: ScannedMaterialPage,
        cropSelection: ScanCropSelection
    ): File? {
        val bitmap = ScannedImageBitmapDecoder.decode(
            file = page.originalFile,
            maxWidth = MAX_BITMAP_WIDTH,
            maxHeight = MAX_BITMAP_HEIGHT
        ) ?: return null
        val croppedBitmap = perspectiveCropBitmap(bitmap, cropSelection) ?: run {
            bitmap.recycle()
            return null
        }

        val outputFile = page.resolveCroppedOutputFile()
        val tempFile = File(outputFile.parentFile, "${outputFile.name}.tmp")

        return try {
            FileOutputStream(tempFile).use { output ->
                croppedBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
            }
            tempFile.copyTo(outputFile, overwrite = true)
            tempFile.delete()
            outputFile
        } catch (_: Exception) {
            tempFile.delete()
            null
        } finally {
            if (croppedBitmap !== bitmap) {
                croppedBitmap.recycle()
            }
            bitmap.recycle()
        }
    }

    private fun ScannedMaterialPage.resolveCroppedOutputFile(): File {
        if (file != originalFile) return file

        return File(originalFile.parentFile, "${originalFile.nameWithoutExtension}-cropped.jpg")
    }

    private fun perspectiveCropBitmap(
        bitmap: Bitmap,
        cropSelection: ScanCropSelection
    ): Bitmap? {
        val sourcePoints = cropSelection.toSourcePoints(bitmap)
        val outputWidth = maxOf(
            cropSelection.topLeft.distanceTo(cropSelection.topRight, bitmap),
            cropSelection.bottomLeft.distanceTo(cropSelection.bottomRight, bitmap)
        ).roundToInt().coerceAtLeast(MIN_OUTPUT_SIZE_PX)
        val outputHeight = maxOf(
            cropSelection.topLeft.distanceTo(cropSelection.bottomLeft, bitmap),
            cropSelection.topRight.distanceTo(cropSelection.bottomRight, bitmap)
        ).roundToInt().coerceAtLeast(MIN_OUTPUT_SIZE_PX)
        val destinationPoints = floatArrayOf(
            0f,
            0f,
            outputWidth.toFloat(),
            0f,
            outputWidth.toFloat(),
            outputHeight.toFloat(),
            0f,
            outputHeight.toFloat()
        )

        val matrix = Matrix()
        if (!matrix.setPolyToPoly(sourcePoints, 0, destinationPoints, 0, 4)) {
            return null
        }

        return Bitmap.createBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888).also { output ->
            Canvas(output).run {
                drawColor(Color.WHITE)
                drawBitmap(bitmap, matrix, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG))
            }
        }
    }

    private fun ScanCropSelection.toSourcePoints(bitmap: Bitmap): FloatArray = floatArrayOf(
        topLeft.toBitmapX(bitmap),
        topLeft.toBitmapY(bitmap),
        topRight.toBitmapX(bitmap),
        topRight.toBitmapY(bitmap),
        bottomRight.toBitmapX(bitmap),
        bottomRight.toBitmapY(bitmap),
        bottomLeft.toBitmapX(bitmap),
        bottomLeft.toBitmapY(bitmap)
    )

    private fun ScanCropPoint.toBitmapX(bitmap: Bitmap): Float =
        x.coerceIn(0f, 1f) * bitmap.width

    private fun ScanCropPoint.toBitmapY(bitmap: Bitmap): Float =
        y.coerceIn(0f, 1f) * bitmap.height

    private fun ScanCropPoint.distanceTo(
        other: ScanCropPoint,
        bitmap: Bitmap
    ): Float = hypot(
        toBitmapX(bitmap) - other.toBitmapX(bitmap),
        toBitmapY(bitmap) - other.toBitmapY(bitmap)
    )

    private companion object {
        const val JPEG_QUALITY = 92
        const val MAX_BITMAP_WIDTH = 2400
        const val MAX_BITMAP_HEIGHT = 2400
        const val MIN_OUTPUT_SIZE_PX = 32
    }
}
