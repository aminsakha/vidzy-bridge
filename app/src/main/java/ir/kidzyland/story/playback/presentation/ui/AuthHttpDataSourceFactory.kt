package ir.kidzyland.story.playback.presentation.ui

import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource

@UnstableApi
class AuthHttpDataSourceFactory(
    private val tokenProvider: () -> String
) : HttpDataSource.Factory {
    // TODO: implement token refreshing?
    override fun createDataSource(): HttpDataSource {
        return DefaultHttpDataSource.Factory()
            .setDefaultRequestProperties(
                mapOf("Authorization" to "Bearer ${tokenProvider()}")
            )
            .createDataSource()
    }

    override fun setDefaultRequestProperties(defaultRequestProperties: Map<String, String>): HttpDataSource.Factory {
        return this
    }
}