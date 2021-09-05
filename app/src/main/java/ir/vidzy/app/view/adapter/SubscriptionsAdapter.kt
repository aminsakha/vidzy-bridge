package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowSubscriptionBinding
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.setVidzyClickListener

class SubscriptionsAdapter(items: MutableList<SubscriptionModel>, private val onItemSelected: (SubscriptionModel) -> Unit) : BaseRecyclerAdapter<SubscriptionModel, SubscriptionsAdapter.SubscriptionVieHolder>(items) {

    private lateinit var inflater: LayoutInflater
    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubscriptionVieHolder {
        if (!::inflater.isInitialized)
            inflater = LayoutInflater.from(parent.context)

        return SubscriptionVieHolder(RowSubscriptionBinding.inflate(inflater, parent,false))
    }

    override fun onBindViewHolder(holder: SubscriptionVieHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class SubscriptionVieHolder(private val binding : RowSubscriptionBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SubscriptionModel, position: Int) {
            binding.plan = item
            binding.executePendingBindings()

            if (position == selectedPosition) {
                binding.planImage.setIcon(R.drawable.ic_calendar_selected)
                binding.planParent.setBackgroundResource(R.drawable.bg_subscription_plan_selected)
            } else {
                binding.planImage.setIcon(R.drawable.ic_calendar)
                binding.planParent.setBackgroundResource(R.drawable.bg_subscription_plan)
            }

            binding.root.setVidzyClickListener {
                selectedPosition = position
                notifyDataSetChanged()
                onItemSelected(item)
            }
        }
    }
}