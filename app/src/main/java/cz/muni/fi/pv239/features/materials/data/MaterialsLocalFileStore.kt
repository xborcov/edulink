package cz.muni.fi.pv239.features.materials.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileNotFoundException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Singleton
class MaterialsLocalFileStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:Named("io") private val ioDispatcher: CoroutineDispatcher,
) {
    private val rootDir: File
        get() = File(context.filesDir, MATERIALS_DIR).apply { mkdirs() }

    suspend fun saveFile(materialId: String, sourceUri: Uri, fileName: String): File =
        withContext(ioDispatcher) {
            val targetDir = File(rootDir, materialId).apply { mkdirs() }
            val target = File(targetDir, fileName)
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: throw FileNotFoundException("Cannot open source uri: $sourceUri")
            target
        }

    fun fileFor(materialId: String): File? {
        val dir = File(rootDir, materialId)
        if (!dir.isDirectory) return null
        return dir.listFiles()?.firstOrNull { it.isFile }
    }

    fun delete(materialId: String) {
        File(rootDir, materialId).deleteRecursively()
    }

    fun openFile(context: Context, materialId: String) {
        val file = fileFor(materialId)
            ?: throw FileNotFoundException("No local file for material $materialId")

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val mime = MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(file.extension.lowercase())
            ?: "application/octet-stream"

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private companion object {
        const val MATERIALS_DIR = "materials"
    }
}
