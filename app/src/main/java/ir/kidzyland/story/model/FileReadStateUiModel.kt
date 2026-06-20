package ir.kidzyland.story.model

sealed class FileReadStateUiModel {
    object Start : FileReadStateUiModel()

    data class Progress(val percent: Int, val bytesRead: Long, val totalSize: Long) :
        FileReadStateUiModel()

    data class Completed(val data: ByteArray) : FileReadStateUiModel()

    data class Error(val message: String) : FileReadStateUiModel()

    object Canceled : FileReadStateUiModel()
}
