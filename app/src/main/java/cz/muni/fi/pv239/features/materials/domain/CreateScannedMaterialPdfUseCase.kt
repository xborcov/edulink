package cz.muni.fi.pv239.features.materials.domain

import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.net.toUri
import cz.muni.fi.pv239.features.materials.data.MaterialsScanFileManager
import cz.muni.fi.pv239.features.materials.presentation.model.ScannedMaterialPage
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

data class GeneratedMaterialPdf(
    val file: File,
    val uri: Uri,
    val name: String,
    val mimeType: String
)

class CreateScannedMaterialPdfUseCase @Inject constructor(
    private val scanFileManager: MaterialsScanFileManager
) {
    operator fun invoke(pages: List<ScannedMaterialPage>): GeneratedMaterialPdf? {
        if (pages.isEmpty()) return null

        val pdfFile = scanFileManager.createOutputPdfFile()
        val document = PdfDocument()

        try {
            pages.forEachIndexed { index, page ->
                val bitmap = ScannedImageBitmapDecoder.decode(
                    file = page.file,
                    maxWidth = MAX_BITMAP_WIDTH,
                    maxHeight = MAX_BITMAP_HEIGHT
                ) ?: return null
                try {
                    val pageInfo = PdfDocument.PageInfo.Builder(PDF_PAGE_WIDTH, PDF_PAGE_HEIGHT, index + 1).create()
                    val pdfPage = document.startPage(pageInfo)
                    drawBitmapOnPdfPage(bitmap, pdfPage, pageInfo)
                    document.finishPage(pdfPage)
                } finally {
                    bitmap.recycle()
                }
            }

            FileOutputStream(pdfFile).use(document::writeTo)

            return GeneratedMaterialPdf(
                file = pdfFile,
                uri = pdfFile.toUri(),
                name = pdfFile.name,
                mimeType = PDF_MIME_TYPE
            )
        } catch (_: Exception) {
            scanFileManager.delete(pdfFile)
            return null
        } finally {
            document.close()
        }
    }

    private fun drawBitmapOnPdfPage(
        bitmap: Bitmap,
        page: PdfDocument.Page,
        pageInfo: PdfDocument.PageInfo
    ) {
        val canvas = page.canvas
        val maxWidth = pageInfo.pageWidth.toFloat()
        val maxHeight = pageInfo.pageHeight.toFloat()
        val scale = minOf(maxWidth / bitmap.width, maxHeight / bitmap.height)
        val scaledWidth = bitmap.width * scale
        val scaledHeight = bitmap.height * scale
        val left = (maxWidth - scaledWidth) / 2f
        val top = (maxHeight - scaledHeight) / 2f

        canvas.drawColor(android.graphics.Color.WHITE)
        canvas.drawBitmap(
            bitmap,
            null,
            android.graphics.RectF(left, top, left + scaledWidth, top + scaledHeight),
            null
        )
    }

    private companion object {
        const val PDF_PAGE_WIDTH = 595
        const val PDF_PAGE_HEIGHT = 842
        const val MAX_BITMAP_WIDTH = 1800
        const val MAX_BITMAP_HEIGHT = 1800
        const val PDF_MIME_TYPE = "application/pdf"
    }
}
