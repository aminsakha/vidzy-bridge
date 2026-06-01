package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.databinding.RowChallengeRulesBinding
import ir.kidzyland.story.view.adapter.basaAdapter.BaseRecyclerAdapter

class ChallengeFileRulesAdapter(objects: MutableList<String>) :
    BaseRecyclerAdapter<String, ChallengeFileRulesAdapter.ChallengeFileRulesViewHolder>(objects) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ChallengeFileRulesViewHolder {
        val binding = RowChallengeRulesBinding.inflate(LayoutInflater.from(parent.context))
        return ChallengeFileRulesViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ChallengeFileRulesViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position), position)
    }

    inner class ChallengeFileRulesViewHolder(private val binding: RowChallengeRulesBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: String, position: Int) {

            binding.txtRules.text = "${position + 1}.   $item"

        }
    }

}