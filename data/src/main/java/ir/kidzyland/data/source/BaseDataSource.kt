package ir.kidzyland.data.source

import ir.kidzyland.data.preferences.StoryPreferences
import javax.inject.Inject

open class BaseDataSource {

    @Inject
    open lateinit var storyPreferences: StoryPreferences

    fun userNotLoggedIn() = !storyPreferences.isUserLoggedIn()
}
