package ir.kidzyland.story.util.downloader

import android.content.Context
import com.android.volley.NetworkResponse
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.HttpHeaderParser
import com.android.volley.toolbox.Volley
import java.io.File
import java.io.FileOutputStream

class TitleDownloadManager(private val context: Context) {
    private val requestQueue = Volley.newRequestQueue(context)

    fun downloadTitle(url: String, fileName: String, listener: DownloadListener) {

        val file = File("${context.filesDir.path}/${fileName}")

        val request = object : Request<File>(Method.GET, url, null) {
            override fun parseNetworkResponse(response: NetworkResponse): Response<File> {
                saveFile(response.data, file)
                return Response.success(file, HttpHeaderParser.parseCacheHeaders(response))
            }

            override fun deliverResponse(response: File) {
                listener.onDownloadComplete(response)
            }
        }

        requestQueue.add(request)
    }

    private fun saveFile(data: ByteArray, file: File) {
        val fos = FileOutputStream(file)
        fos.write(data)
        fos.close()
    }

    interface DownloadListener {
        fun onDownloadComplete(file: File)
        fun onDownloadFailed(errorMessage: String?)
    }
}


