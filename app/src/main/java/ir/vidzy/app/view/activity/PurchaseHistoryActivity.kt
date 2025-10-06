package ir.vidzy.app.view.activity

import UiState
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityPurchaseHistoryBinding
import ir.vidzy.app.model.PurchaseHistoryModel
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.isFade
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.PurchaseHistoryAdapter
import ir.vidzy.app.viewmodel.PurchaseHistoryViewmodel
import ir.vidzy.domain.base.Error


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


    private fun initViews() = with(binding) {

        toolBar.titleTextView.text =
            resources.getString(R.string.activity_purchase_history_title_simple)

        initPurchaseHistoryList()

        toolBar.backButton.setVidzyClickListener {
            onBackPressed()
        }

    }

    private fun initObservers() {

        viewmodel.purchasesHistoryState.observe(this) { state ->
            handlePurchaseHistoryState(state)
        }

        viewmodel.loading.observe(this) { isLoading ->
            if (isLoading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }

    }

    private fun handlePurchaseHistoryState(purchaseState: UiState<List<PurchaseHistoryModel>>?) {

        val state = purchaseState ?: return

        when (state) {
            is UiState.Loading -> {
                showLoadingDialog()
                hideNoDataView()
            }

            is UiState.Data -> {
                hideLoadingDialog()
                initPurchaseHistoryData(state.data)
            }

            is UiState.Error -> {
                hideLoadingDialog()
                initPurchaseHistoryError(state.error is Error.EmptyResult)
            }

            else -> {
                hideLoadingDialog()
            }
        }
    }

    private fun initPurchaseHistoryError(isEmptyResult: Boolean) {
        if (isEmptyResult)
            showNoDataView()
        else
            showNoServerView()
    }

    private fun initPurchaseHistoryData(histories: List<PurchaseHistoryModel>) {
        binding.historyRecyclerView.show()
        (binding.historyRecyclerView.adapter as PurchaseHistoryAdapter).addAll(histories)
    }

    private fun hideNoDataView() {
        binding.historyNoData.fade()
    }

    private fun showNoServerView() {
        binding.historyRecyclerView.gone()
        binding.historyNoData.setData(
            R.drawable.bg_problem_purple,
            R.string.server_error_layout_description,
            R.string.dialog_download_try_again
        ) {
            viewmodel.getUserSubscriptionHistory()
        }
        if (binding.historyNoData.isFade()) {
            binding.historyNoData.showWithAnimation()
        }
    }

    private fun showNoDataView() {
        binding.historyRecyclerView.gone()
        binding.historyNoData.setData(
            R.drawable.bg_not_found_purchase_history,
            R.string.activity_purchase_history_not_found,
        )
        if (binding.historyNoData.isFade()) {
            binding.historyNoData.showWithAnimation()
        }
    }

    private fun initPurchaseHistoryList() = with(binding.historyRecyclerView) {
        layoutManager =
            LinearLayoutManager(this@PurchaseHistoryActivity, LinearLayoutManager.VERTICAL, false)
        itemAnimator = DefaultItemAnimator()
        setHasFixedSize(true)
        val adapter = PurchaseHistoryAdapter(arrayListOf())
        this.adapter = adapter
    }

}