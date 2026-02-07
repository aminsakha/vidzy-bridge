package ir.kidzyland.data.repositories

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result

interface BaseRepository {

    val storyPreferences: StoryPreferences

    fun userNotLoggedIn() = storyPreferences.isUserLoggedIn().not()

}

suspend inline fun <T : Any> BaseRepository.requireLogin(
    crossinline block: suspend () -> Result<T>,
): Result<T> {
    return if (userNotLoggedIn()) {
        Result.Error(Error.NotLoggedIn)
    } else {
        block()
    }
}
