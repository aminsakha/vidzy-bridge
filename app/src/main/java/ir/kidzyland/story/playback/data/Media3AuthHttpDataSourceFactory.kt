package ir.kidzyland.story.playback.data

import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import ir.kidzyland.data.BuildConfig

@UnstableApi
class Media3AuthHttpDataSourceFactory(private val tokenProvider: () -> String) :
    HttpDataSource.Factory {

    override fun createDataSource(): HttpDataSource {
        val headers =
            mapOf(
                "Authorization" to "Bearer ${tokenProvider()}",
                "App-Version" to BuildConfig.VERSION_NAME,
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
