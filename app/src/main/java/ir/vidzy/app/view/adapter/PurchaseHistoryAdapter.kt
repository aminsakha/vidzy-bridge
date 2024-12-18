package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowPurchaseHistoryItemBinding
import ir.vidzy.app.model.PurchaseHistoryModel
import ir.vidzy.app.util.extension.toPresentationDate


class PurchaseHistoryAdapter(
    objects: MutableList<PurchaseHistoryModel>,
) :
    BaseRecyclerAdapter<PurchaseHistoryModel, PurchaseHistoryAdapter.PurchaseHistoryViewHolder>(
        objects
    ) {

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

        fun bind(purchaseHistory: PurchaseHistoryModel, position: Int) {

            binding.purchaseState.text = purchaseHistory.status
            purchaseHistory.isActive?.let {
                if (it) {
                    binding.purchaseState.setTextColor(binding.root.context.resources.getColor(R.color.green_500))
                } else {
                    binding.purchaseState.setTextColor(binding.root.context.resources.getColor(R.color.red_500))
                }
            }
            binding.purchaseTitle.text = purchaseHistory.name
            binding.fromDate.text = buildString {
                append(binding.root.context.getString(R.string.activity_purchase_from_date))
                append(purchaseHistory.fromDate.toPresentationDate())
            }
            if (purchaseHistory.toDate > 0) binding.toDate.text =
                buildString {
                    append(binding.root.context.getString(R.string.activity_purchase_to_date))
                    append(purchaseHistory.toDate.toPresentationDate())
                } else binding.toDate.text =
                ""
            binding.priceAfterDiscountTextView.text =
                buildString {
                    append(binding.root.context.getString(R.string.activity_purchase_paid))
                    append(purchaseHistory.priceAfterCountToman.toString())
                    append(binding.root.context.getString(R.string.activity_purchase_toman))
                }
            binding.voucherHashTextView.text =
                if (!purchaseHistory.voucherHash.isNullOrBlank()) binding.root.context.getString(R.string.activity_purchase_discount_code) + purchaseHistory.voucherHash else ""
            binding.paymentNumberTextView.text =
                buildString {
                    append(binding.root.context.getString(R.string.activity_purchase_payment_num))
                    append(purchaseHistory.paymentBillNumber)
                }
            binding.parentSsoIdTextView.text =
                buildString {
                    append(binding.root.context.getString(R.string.activity_purchase_family_id))
                    append(purchaseHistory.parentSsoId.toString())
                }

        }

    }

}