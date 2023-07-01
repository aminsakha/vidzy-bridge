package ir.vidzy.app.view.adapter

import android.text.Spannable
import android.text.Spanned
import android.text.style.StrikethroughSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowSubscriptionBinding
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.setVidzyClickListener


class SubscriptionsAdapter(
    items: MutableList<SubscriptionModel>,
    private var selectedId: Long? = null,
    private val onItemSelected: (SubscriptionModel) -> Unit
) : BaseRecyclerAdapter<SubscriptionModel, SubscriptionsAdapter.SubscriptionVieHolder>(items) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubscriptionVieHolder {
        if (!::inflater.isInitialized)
            inflater = LayoutInflater.from(parent.context)

        return SubscriptionVieHolder(RowSubscriptionBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: SubscriptionVieHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class SubscriptionVieHolder(private val binding: RowSubscriptionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SubscriptionModel, position: Int) {
            binding.plan = item
            binding.executePendingBindings()


            when (position % 3) {
                0 -> {
                    binding.planParent.setBackgroundResource(R.drawable.bg_subscription_plan_pink)
                }

                1 -> {
                    binding.planParent.setBackgroundResource(R.drawable.bg_subscription_plan_blue)
                }

                2 -> {
                    binding.planParent.setBackgroundResource(R.drawable.bg_subscription_yellow)
                }
            }


            binding.root.setVidzyClickListener {
                selectedId = item.id
                notifyDataSetChanged()
                onItemSelected(item)
            }
        }
    }
}