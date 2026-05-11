package ir.vidzy.downloader.playback.data

import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import ir.kidzyland.core.ui.util.AppVersionProvider

@UnstableApi
class Media3AuthHttpDataSourceFactory(
    private val appVersionProvider: AppVersionProvider,
    private val tokenProvider: () -> String,
) : HttpDataSource.Factory {

    override fun createDataSource(): HttpDataSource {
        val headers =
            mapOf(
                "Authorization" to "Bearer ${tokenProvider()}",
                "App-Version" to appVersionProvider.getVersion(),
                "Origin" to "Android App",
                "Accept-Language" to "fa",
            )
        return DefaultHttpDataSource.Factory()
            .setDefaultRequestProperties(headers)
            .createDataSource()
    }

    override fun setDefaultRequestProperties(
        defaultRequestProperties: Map<String, String>
    ): HttpDataSource.Factory {
        return this
    }
}
