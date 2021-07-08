package ir.vidzy.data.source

import com.google.gson.Gson
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import javax.inject.Inject

class VideoDataSource @Inject constructor(
    private val videoApiService: VideoApiService,
    private val vidzyPreferences: VidzyPreferences
) {

    suspend fun saveLastSeenVideo(video: Video) {
        vidzyPreferences.lastSeenVideo = Gson().toJson(video)


    }

    suspend fun getLastSeenVideo(): Video? {
        val videoJson = vidzyPreferences.lastSeenVideo
        videoJson?.let {
            try {
                return Gson().fromJson(it, Video::class.java)
            } catch (e: Exception) {

            }
        }
        return null
    }

    suspend fun getRelatedVideos(videoId: Long) : Result<List<Video>> {
        return when (val response = videoApiService.getRelatedVideos(videoId)) {
            is NetworkResponse.Success -> {
                val videos = response.body.result
                Result.Success(videos.map {it.toDomain()})
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


}