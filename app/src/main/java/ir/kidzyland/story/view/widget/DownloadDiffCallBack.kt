package ir.kidzyland.story.view.widget

import androidx.recyclerview.widget.DiffUtil
import ir.kidzyland.story.model.story.StoryUiModel

class DownloadDiffCallBack(
    private val oldStoryList: List<StoryUiModel>,
    private val newStoryList: List<StoryUiModel>,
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
        return oldStoryList[oldItemPosition].downloadedBytes ==
            newStoryList[newItemPosition].downloadedBytes
    }

    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
        return super.getChangePayload(oldItemPosition, newItemPosition)
    }
}
