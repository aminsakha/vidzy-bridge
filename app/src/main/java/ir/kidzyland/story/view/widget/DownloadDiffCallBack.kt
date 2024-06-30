package ir.kidzyland.story.view.widget

import androidx.recyclerview.widget.DiffUtil
import ir.kidzyland.story.model.StoryModel

class DownloadDiffCallBack(
    private val oldStoryList: List<StoryModel>,
    private val newStoryList: List<StoryModel>

) : DiffUtil.Callback() {

    override fun getOldListSize(): Int {
        return oldStoryList.size
    }

    override fun getNewListSize(): Int {
        return newStoryList.size
    }

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldStoryList[oldItemPosition].entityId == newStoryList[newItemPosition].entityId
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldStoryList[oldItemPosition].downloadedBytes == newStoryList[newItemPosition].downloadedBytes
    }

    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
        return super.getChangePayload(oldItemPosition, newItemPosition)
    }
}