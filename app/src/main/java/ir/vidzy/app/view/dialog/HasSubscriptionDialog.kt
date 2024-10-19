package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import ir.vidzy.app.databinding.DialogHasSubscriptionBinding
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import ir.vidzy.domain.model.TimerModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class HasSubscriptionDialog : BaseDialog() {


    private lateinit var binding: DialogHasSubscriptionBinding
    private lateinit var viewModel: SubscriptionViewModel
    private lateinit var onDismissClicked: () -> Unit


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SubscriptionViewModel::class.java)
        binding = DialogHasSubscriptionBinding.inflate(inflater)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()

        initObservers()
    }

    private fun initObservers() {
        viewModel.remainTimer.observe(viewLifecycleOwner) { remainTimer ->
            if (remainTimer.isPositive()) {
                updateLeagueTimerView(remainTimer)
                lifecycleScope.launch {
                    delay(1000)
                    viewModel.decreaseRemainingTimer()
                }
            } else {
                binding.timerWidget.root.gone()
            }
        }

        viewModel.purchasedSubscriptionName.observe(viewLifecycleOwner) {
            binding.subscriptionName.text = it
        }
    }

    private fun updateLeagueTimerView(timer: TimerModel) {
        binding.timerWidget.day.text = timer.day.toString()
        binding.timerWidget.hour.text = timer.getHour()
        binding.timerWidget.minute.text = timer.getMinute()
        binding.timerWidget.seconds.text = timer.getSecond()
    }

    override fun dismiss() {
        super.dismiss()
    }

    private fun initViews() {
        if (::binding.isInitialized)
            binding.apply {

                binding.btnAction.setVidzyClickListener {
                    if (::onDismissClicked.isInitialized) {
                        dismiss()
                    }
                }

            }
    }

    fun setValues(
        onDismissClicked: () -> Unit
    ): HasSubscriptionDialog {
        this.onDismissClicked = onDismissClicked
        return this
    }


    override fun onResume() {
        super.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onDestroyView() {
        if (getDialog() != null) {
            getDialog()?.setDismissMessage(null);
        }
        super.onDestroyView()

    }

    override fun onDismiss(dialog: DialogInterface) {
        onDismissClicked()
        super.onDismiss(dialog)
    }
}