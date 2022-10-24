package ir.vidzy.app.helper

import com.downloader.httpclient.HttpClient
import com.downloader.request.DownloadRequest
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URLConnection

class DownloadHttpsClient : HttpClient {

    private val connection: URLConnection? = null

    override fun clone(): HttpClient {
        return DownloadHttpsClient()
    }

    override fun connect(request: DownloadRequest?) {
        TODO("Not yet implemented")
    }

    override fun getResponseCode(): Int {
        var responseCode = 0
        if (connection is HttpURLConnection) {
            responseCode = (connection as HttpURLConnection).responseCode
        }
        return responseCode
    }

    override fun getInputStream(): InputStream {
        return connection!!.getInputStream()
    }

    override fun getContentLength(): Long {
        val length = connection!!.getHeaderField("Content-Length")
        return try {
            length.toLong()
        } catch (e: NumberFormatException) {
            -1
        }
    }

    override fun getResponseHeader(name: String?): String {
        return connection!!.getHeaderField(name)
    }

    override fun close() {
        //
    }

    override fun getHeaderFields(): MutableMap<String, MutableList<String>> {
        return connection!!.getHeaderFields()
    }

    override fun getErrorStream(): InputStream? {
        return if (connection is HttpURLConnection) {
            connection.errorStream
        } else null
    }
}