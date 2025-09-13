package ir.kidzyland.story.util.services

object MediaPlaybackConstants {


    /**
     * Keys
     */
    const val PLAYBACK_COMMAND_KEY = "playback_command_key"
    const val PLAYBACK_STORY_MODEL_KEY = "playback_story_model"
    const val PLAYER_WENT_BACKGROUND = "player_went_background"

    //storyType
    const val PLAYBACK_COMMAND_KEY_DOWNLOADED_STORY = "downloaded_story"
    const val PLAYBACK_COMMAND_KEY_ONLINE_STORY = "online_story"


    /**fields **/

    const val PLAYBACK_STORY_MODEL_SIZE = "playbackSize"
    const val PLAYBACK_STORY_MODEL_LINK = "playbackLink"
    const val PLAYBACK_STORY_HLS_LINK = "playbackLinkHLS"
    const val PLAYBACK_STORY_MODEL_SUBMITTED = "submitted"
    const val PLAYBACK_STORY_MODEL_HASH = "playbackHash"
    const val PLAYBACK_STORY_NAME = "playbackStoryName"
    const val PLAYBACK_STORY_ENTITY_ID = "entityId"
    const val PLAYBACK_STORY_NARRATOR = "playbackStoryNarrator"
    const val PLAYBACK_STORY_COVER_IMAGE_URL = "playbackStoryCoverImageURL"
    const val PLAYBACK_STORY_REGISTER_START_TIME = "storyRegisterStartTime"
    const val PLAYBACK_LAST_POSITION = "playLastPosition"


    const val STORY_ENDED = 999999L

    const val IS_LOADING_TRUE = 888881L
    const val IS_LOADING_FALSE = 888882L

    const val REGISTER_ERROR_TRUE = 777771L
    const val REGISTER_ERROR_FALSE = 777772L
    const val REGISTER_NO_LINK_TRUE = 777773L
    const val REGISTER_NO_LINK_FALSE = 777774L

    const val STORY_PLAY_SOURCE_ERROR_NOT_FOUND = 666661L
    const val STORY_PLAY_SOURCE_ERROR = 666662L
    const val STORY_PLAY_UNKNOWN_ERROR = 666663L
    const val STORY_PLAY_INTERNET_ERROR = 666664L

}