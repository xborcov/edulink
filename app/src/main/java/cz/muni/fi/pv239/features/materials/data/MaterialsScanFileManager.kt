package cz.muni.fi.pv239.features.materials.data

import android.content.Context
import androidx.core.content.FileProvider
import cz.muni.fi.pv239.features.materials.presentation.model.ScannedMaterialPage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaterialsScanFileManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    fun createScanCaptureRequest(): ScannedMaterialPage {
        val scanDir = File(context.cacheDir, SCAN_DIR_NAME).apply { mkdirs() }
        val imageFile = File(scanDir, "page-${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )

        return ScannedMaterialPage(
            file = imageFile,
            contentUri = uri
        )
    }

    fun createOutputPdfFile(): File {
        val outputDir = File(context.cacheDir, SCAN_DIR_NAME).apply { mkdirs() }
        return File(outputDir, "scan-${UUID.randomUUID()}.pdf")
    }

    fun delete(file: File) {
        file.delete()
    }

    fun delete(page: ScannedMaterialPage) {
        delete(page.file)
        if (page.originalFile != page.file) {
            delete(page.originalFile)
        }
    }

    private companion object {
        const val SCAN_DIR_NAME = "materials_scan"
    }
}
