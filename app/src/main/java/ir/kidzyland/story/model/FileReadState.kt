package ir.kidzyland.story.model

sealed class FileReadState {
    object Start : FileReadState()
    data class Progress(val percent: Int, val bytesRead: Long, val totalSize: Long) :
        FileReadState()

    data class Completed(val data: ByteArray) : FileReadState()
    data class Error(val message: String) : FileReadState()
    object Canceled : FileReadState()
}