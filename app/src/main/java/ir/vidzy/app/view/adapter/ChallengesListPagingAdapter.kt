package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowChallengeItemBinding
import ir.vidzy.app.model.ChallengeUiModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.loadAdjustable
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.basePaging.BaseDiffCallback
import ir.vidzy.app.view.adapter.basePaging.BasePagingAdapter

class ChallengesListPagingAdapter(
    recyclerView: RecyclerView,
    val onClick: (ChallengeUiModel) -> Unit,
) :
    BasePagingAdapter<ChallengeUiModel, ChallengesListPagingAdapter.ChallengeViewHolder>(
        diffCallback =
            BaseDiffCallback(
                { oldItem, newItem -> oldItem.entityId == newItem.entityId },
                { oldItem, newItem -> oldItem == newItem },
            ),
        recyclerView = recyclerView,
        layout = R.layout.row_challenge_item,
    ) {

    inner class ChallengeViewHolder(private val binding: RowChallengeItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(data: ChallengeUiModel?) =
            with(binding) {
                data?.let { challengeData ->
                    imgChallengeItem.loadAdjustable(challengeData.backgroundImage)

                    if (challengeData.expired) notActiveGroup.show() else notActiveGroup.gone()

                    root.setVidzyClickListener { onClick(challengeData) }
                }
            }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChallengeViewHolder {
        val binding =
            RowChallengeItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChallengeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChallengeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
