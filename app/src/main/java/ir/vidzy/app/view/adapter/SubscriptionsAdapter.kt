package ir.vidzy.app.view.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.text.Spannable
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowSubscriptionBinding
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setVidzyClickListener


class SubscriptionsAdapter(
    items: MutableList<SubscriptionModel>,
    private var selectedId: Long? = null,
    private val onItemSelected: (SubscriptionModel) -> Unit,
    private val onItemSelectedBackground: (Int) -> Unit,
) : BaseRecyclerAdapter<SubscriptionModel, SubscriptionsAdapter.SubscriptionVieHolder>(items) {

    private lateinit var inflater: LayoutInflater

    private var context: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubscriptionVieHolder {
        if (!::inflater.isInitialized)
            inflater = LayoutInflater.from(parent.context)
        context = parent.context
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

            context?.let {
                if (item.beforeDiscountPrice > item.price) {
                    binding.beforeDiscountPrice.setText(
                        String.format(
                            it.resources.getString(R.string.subscription_plan_price),
                            item.beforeDiscountPrice
                        ), TextView.BufferType.SPANNABLE
                    )
                    val STRIKE_THROUGH_SPAN = StrikethroughSpan()
                    val spannable = binding.beforeDiscountPrice.text as Spannable
                    spannable.setSpan(
                        STRIKE_THROUGH_SPAN,
                        0,
                        binding.beforeDiscountPrice.length(),
                        Spanned.SPAN_EXCLUSIVE_INCLUSIVE
                    )
                    binding.beforeDiscountPrice.text = spannable
                    binding.beforeDiscountPrice.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG
                } else {
                    binding.beforeDiscountPrice.gone()
                }

            }

            when (position % 3) {
                0 -> binding.planParent.setBackgroundResource(R.drawable.bg_subscription_plan_pink)
                1 -> binding.planParent.setBackgroundResource(R.drawable.bg_subscription_plan_blue)
                2 -> binding.planParent.setBackgroundResource(R.drawable.bg_subscription_yellow)
            }


            binding.root.setVidzyClickListener {
                selectedId = item.id
                notifyDataSetChanged()
                onItemSelected(item)
                onItemSelectedBackground(position % 3)
            }
        }
    }
}