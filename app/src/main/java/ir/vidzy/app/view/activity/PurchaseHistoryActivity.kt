package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.databinding.ActivityPurchaseHistoryBinding
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.view.adapter.FavouritesVideoAdapter
import ir.vidzy.app.view.adapter.PurchaseHistoryAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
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
    }

    private fun initViews() {

        viewmodel.userPurchaseHistoryList.observe(this) {
            if (it.size > 0) {
                Toaster.message(this,"لیست دانلود شد ! ")
                (binding.historyRecyclerView.adapter as PurchaseHistoryAdapter).addAll(it)
            }
        }

    }


    override fun onResume() {
        super.onResume()
    }
}