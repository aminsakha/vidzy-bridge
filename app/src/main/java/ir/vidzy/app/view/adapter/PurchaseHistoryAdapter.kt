package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowPurchaseHistoryItemBinding
import ir.vidzy.domain.model.PurchaseHistory


class PurchaseHistoryAdapter(
    objects: MutableList<PurchaseHistory>,
) :
    BaseRecyclerAdapter<PurchaseHistory, PurchaseHistoryAdapter.PurchaseHistoryViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PurchaseHistoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        return PurchaseHistoryViewHolder(
            RowPurchaseHistoryItemBinding.inflate(
                inflater,
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(holder: PurchaseHistoryViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class PurchaseHistoryViewHolder(private val binding: RowPurchaseHistoryItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(purchaseHistory: PurchaseHistory, position: Int) {

//            binding.purchaseTitle.text = purchaseHistory.plan.name

        }

    }

}