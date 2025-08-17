package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityPurchaseHistoryBinding
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.PurchaseHistoryAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.PurchaseHistoryViewmodel


@AndroidEntryPoint
class PurchaseHistoryActivity : BaseActivity() {

    companion object {
        fun openPurchaseHistoryActivity(context: Context) {
            context.startActivity(Intent(context, PurchaseHistoryActivity::class.java))
        }

    }

    private lateinit var binding: ActivityPurchaseHistoryBinding
    private val viewmodel: PurchaseHistoryViewmodel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPurchaseHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)


        initViews()
        initObservers()
    }

    private fun initObservers() {
        // init recycler view
        binding.historyRecyclerView.layoutManager =
            RtlGridLayoutManager(this, 1, LinearLayoutManager.VERTICAL, false)
        binding.historyRecyclerView.itemAnimator = DefaultItemAnimator()
        binding.historyRecyclerView.setHasFixedSize(true)
        val adapter = PurchaseHistoryAdapter(arrayListOf())
        binding.historyRecyclerView.adapter = adapter


        viewmodel.loading.observe(this) { isLoading ->
            if (isLoading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }
    }

    private fun initViews() {

        binding.toolBar.titleTextView.text =
            resources.getString(R.string.activity_purchase_history_title_simple)

        binding.toolBar.backButton.setVidzyClickListener {
            onBackPressed()
        }

        viewmodel.userPurchaseHistoryList.observe(this) {
            if (it.size > 0) {
                (binding.historyRecyclerView.adapter as PurchaseHistoryAdapter).addAll(it)
            } else {
                binding.purchaseHistoryNotFound.root.show()
            }
        }

    }


    override fun onResume() {
        super.onResume()
    }
}