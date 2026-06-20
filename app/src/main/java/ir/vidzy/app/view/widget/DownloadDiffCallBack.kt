package ir.vidzy.app.view.widget

import androidx.recyclerview.widget.DiffUtil
import ir.vidzy.app.model.VideoUiModel

class DownloadDiffCallBack(
    private val oldEmployeeList: List<VideoUiModel>,
    private val newEmployeeList: List<VideoUiModel>,
) : DiffUtil.Callback() {

    override fun getOldListSize(): Int {
        return oldEmployeeList.size
    }

    override fun getNewListSize(): Int {
        return newEmployeeList.size
    }

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldEmployeeList[oldItemPosition].entityId ==
                newEmployeeList[newItemPosition].entityId
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldEmployeeList[oldItemPosition] == newEmployeeList[newItemPosition]
    }

    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
        return super.getChangePayload(oldItemPosition, newItemPosition)
    }
}
