package ir.kidzyland.story.util.services




//storyType
enum class StoryType(val commandKey: String) {
    DOWNLOADED("downloaded_story"),
    ONLINE("online_story")
}


object MediaPlaybackConstants {

    /**
     * Keys
     */
    const val PLAYBACK_COMMAND_KEY = "playback_command_key"

    /**fields **/

    const val PLAYBACK_STORY_STORY_MODEL = "storyModel"
    const val PLAYBACK_LAST_POSITION = "playLastPosition"
    const val META_DATA_KEY = "story_meta_data_key"
    const val CUSTOM_EVENT_KEY = "custom_event"

    const val EXTRA_ENTITY_ID = "extra_entity_id"


    const val STORY_ENDED = 999999


    const val REGISTER_ERROR_TRUE = 777771
    const val REGISTER_ERROR_FALSE = 777772
    const val REGISTER_NO_LINK_TRUE = 777773
    const val REGISTER_NO_LINK_FALSE = 777774

    const val REGISTER_ERROR_NOT_FOUND = 666661
    const val STORY_PLAY_SOURCE_ERROR = 666662
    const val STORY_PLAY_UNKNOWN_ERROR = 666663
    const val STORY_PLAY_INTERNET_ERROR = 666664

}