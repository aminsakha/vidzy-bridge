package ir.vidzy.app.util.downloader

object DownloadConstants {


    /**
     * Keys
     */
    const val DOWNLOAD_COMMAND_KEY = "download_command_key"
    const val DOWNLOAD_VIDEO_MODEL_KEY = "download_video_model"


    /**
     * constants
     */
    const val DOWNLOAD_TRY_AGAIN_MAX_COUNTER = 5
    const val DOWNLOAD_TIME_OUT = 100
    const val DOWNLOAD_RANGE = 500000
    const val DOWNLOAD_SAVE_RANGE = DOWNLOAD_RANGE * 10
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