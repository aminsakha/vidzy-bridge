package ir.vidzy.data.datasource.local

import ir.vidzy.data.preferences.VidzyPreferences
import javax.inject.Inject

class VideoLocalDataSource @Inject constructor(
    private val preferences: VidzyPreferences
) {

    fun userNotLoggedIn() = preferences.userNotLoggedIn()

    fun getDefaultQuality(): String = preferences.defaultVideoQuality

    fun getUserToken(): String? = preferences.userToken

    fun getAllowedWatchTimeFilm() = preferences.allowedWatchTimeFilm

    fun getFilmWatchTimeInterval() = preferences.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend

}