package ir.vidzy.data.util

import android.content.Context
import android.os.Environment
import androidx.core.content.ContextCompat
import ir.kidzy.logger.Logger
import java.io.File
import javax.inject.Inject

class FileUtil @Inject constructor(
    private val context: Context
) {



    fun getFilesDirFilesPath(): String? {
        return context.filesDir.path
    }


    fun deleteFile(fileName: String) {
        try {
            val path = getFilesDirFilesPath()
            val file = File("${path}/${fileName}")
            val deleted: Boolean = file.delete()
            if (!deleted) {
                val deleted2: Boolean = file.getCanonicalFile().delete()
                if (!deleted2) {
                    val deleted3: Boolean = context.deleteFile(file.getName())
                }
            }
        } catch (e: Exception) {
            Logger.e("${e.message}")
        }
    }

}