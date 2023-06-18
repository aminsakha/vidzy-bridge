package ir.kidzyland.story.util.downloader

object DownloadConstants {


    /**
     * Keys
     */
    const val DOWNLOAD_COMMAND_KEY = "download_command_key"
    const val DOWNLOAD_STORY_MODEL_KEY = "download_story_model"

    /**fields **/

    const val DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE = "downloadSize"
    const val DOWNLOAD_STORY_MODEL_download_Link = "downloadLink"
    const val DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES = "downloaded_bytes"
    const val DOWNLOAD_STORY_MODEL_DOWNLOAD_STATE = "download_state"


    /**
     * constants
     */
    const val DOWNLOAD_TRY_AGAIN_MAX_COUNTER = 10
    const val DOWNLOAD_TIME_OUT = 100
    const val DOWNLOAD_RANGE = 500000
    const val DOWNLOAD_COMMAND_START = "download_command_start"
    const val DOWNLOAD_COMMAND_RESUME = "download_command_resume"
    const val DOWNLOAD_COMMAND_PAUSE = "download_command_pause"


    /**
     * Error codes
     */
    const val NOTHING_FETCH_DATA_ERROR_CODE = 410
    const val TOKEN_EXPIRED = 401
    const val LINK_NOT_FOUND = 404
}