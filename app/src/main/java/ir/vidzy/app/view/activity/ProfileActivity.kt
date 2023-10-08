package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.callToNumber
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.relativeDateSubscription
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.view.adapter.AgeRangeAdapter
import ir.vidzy.app.view.dialog.AvatarsDialog
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.SettingBaseFragment
import ir.vidzy.app.view.fragment.SettingCreatePasswordFragment
import ir.vidzy.app.view.fragment.SettingEnterPasswordFragment
import ir.vidzy.app.view.fragment.SettingPasswordCreatedFragment
import ir.vidzy.app.viewmodel.ProfileViewModel
import ir.vidzy.app.viewmodel.SettingViewModel
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.android.synthetic.main.activity_profile.ageRangeList
import kotlinx.android.synthetic.main.activity_profile.btnBack
import kotlinx.android.synthetic.main.activity_profile.btnBuySubscription
import kotlinx.android.synthetic.main.activity_profile.btnClose
import kotlinx.android.synthetic.main.activity_profile.btnLogout
import kotlinx.android.synthetic.main.activity_profile.btnSetting
import kotlinx.android.synthetic.main.activity_profile.btnUpdateProfile
import kotlinx.android.synthetic.main.activity_profile.editAvatar
import kotlinx.android.synthetic.main.activity_profile.edtUsername
import kotlinx.android.synthetic.main.activity_profile.leftArrow
import kotlinx.android.synthetic.main.activity_profile.progressBarrParent
import kotlinx.android.synthetic.main.activity_profile.promotionContent
import kotlinx.android.synthetic.main.activity_profile.rightArrow
import kotlinx.android.synthetic.main.activity_profile.subscriptionProgress
import kotlinx.android.synthetic.main.activity_profile.subscriptionStatus
import kotlinx.android.synthetic.main.activity_profile.supportBtn
import kotlinx.android.synthetic.main.activity_profile.supportImage
import kotlinx.android.synthetic.main.activity_profile.transparentView
import kotlinx.android.synthetic.main.activity_profile.userAvatar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@AndroidEntryPoint
class ProfileActivity : BaseActivity() {

    companion object {

        fun showProfile(context: Context) {
            context.startActivity(Intent(context, ProfileActivity::class.java))
        }

    }

    private val viewModel: ProfileViewModel by viewModels()
    private val settingViewModel: SettingViewModel by viewModels()
    private var avatarsDialog: DialogFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        initViews()
        initObservers()
    }

    private fun initViews() {

        initializeUsageTimerLocker(usageTimerLockView.renewalButton, usageTimerLockView.exitButton)

        initAgeRange()

        edtUsername.setTvFocusableChange()
        edtUsername.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus)
                edtUsername.showSoftKey(this)
        }
        edtUsername.showSoftInputOnFocus = true
        edtUsername.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                viewModel.setNewName(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
                // it is not used
            }

            override fun afterTextChanged(s: Editable) {
                // it is not used
            }
        })

        //click listeners
        btnUpdateProfile.setTvFocusableChange()
        btnUpdateProfile.setVidzyClickListener {
            viewModel.updateProfile(
                getString(
                    R.string.profile_updated_successfully,
                    viewModel.getNewUserName(this)
                )
            )
        }

        editAvatar.setTvFocusableChange()
        editAvatar.setVidzyClickListener { showAvatarsDialog() }

        btnBuySubscription.setTvFocusableChange()
        btnBuySubscription.setVidzyClickListener {
            viewModel.sendOpenSubscriptionFromProfilePage()
            SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_REDIRECT_URL)
        }

        btnLogout.setTvFocusableChange()
        btnLogout.setVidzyClickListener { showConfirmLogoutDialog() }

        btnBack.setTvFocusableChange()
        btnBack.setVidzyClickListener { onBackPressed() }



        supportBtn.setTvFocusableChange()
        supportBtn.gone()
        supportImage.gone()
        supportBtn.setVidzyClickListener {
            DialogManager.showSupportDialog(this) {
                this.callToNumber(viewModel.getSupportNumber())
            }
        }

        /**
         * Setting
         */
        btnClose.setTvFocusableChange()
        btnClose.setVidzyClickListener {
            settingViewModel.resetViewModel()
            showHideSettingDialog(false)
        }

        btnSetting.setTvFocusableChange()
        btnSetting.setVidzyClickListener {
            // show dialog
            if (settingViewModel.isSetPassword()) {
                settingViewModel.setCurrentState(SettingViewModel.SettingDialogState.ENTER_PASSWORD)
            } else {
                settingViewModel.setCurrentState(SettingViewModel.SettingDialogState.BASE)
            }
            showHideSettingDialog(true)
        }


    }

    private fun changeSubscriptionStatus(timeEnd: Long) {
        if (timeEnd - System.currentTimeMillis() > 0) {
            subscriptionProgress.show()
            subscriptionProgress.isIndeterminate = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                subscriptionProgress.setProgress(
                    100 - viewModel.getSubscriptionPlanPercentage(),
                    true
                )
            } else {
                subscriptionProgress.progress = 100 - viewModel.getSubscriptionPlanPercentage()
            }
            subscriptionStatus.text = timeLeft(
                (timeEnd - System.currentTimeMillis()) / 1000
            )
            btnBuySubscription.gone()
        } else {
            subscriptionStatus.text = getString(R.string.profile_you_have_subscription)
            btnBuySubscription.gone()
        }
    }

    private fun setUserData() {
        // set current name and avatar
        if (!TextUtils.isEmpty(viewModel.getUserName(this)))
            edtUsername.setText(viewModel.getUserName(this))
        userAvatar.loadAvatar(viewModel.getUserAvatar())

        if (viewModel.getUserAge() > 0) {
            ageRangeList.adapter?.let {
                val index = (it as AgeRangeAdapter).setCurrentAge(viewModel.getUserAge())
                if (index >= 0)
                    ageRangeList.layoutManager?.scrollToPosition(index)
            }
        }
    }

    private fun showAvatarsDialog() {
        avatarsDialog =
            DialogManager.showAvatarsDialog(this, viewModel.getUserAvatar()) { newAvatar ->
                viewModel.setNewAvatar(newAvatar)
                viewModel.updateProfile(
                    getString(
                        R.string.profile_updated_successfully,
                        viewModel.getUserName(this)
                    )
                )
            }

        viewModel.getAvatars()
    }

    private fun showConfirmLogoutDialog() {
        DialogManager.showConfirmationDialog(this,
            getString(R.string.dialog_logout_message),
            onPositive = {
                viewModel.logout()
            }, onNegative = {
                // just dismiss dialog, do nothing
            })
    }


    /**
     * Age range
     */
    private fun initAgeRange() {
        ageRangeList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        ageRangeList.itemAnimator = null
        val ageRangeAdapter =
            AgeRangeAdapter(resources.getIntArray(R.array.ages).toMutableList()) { newAge ->
                viewModel.setNewAge(newAge)
            }
        ageRangeList.adapter = ageRangeAdapter

        rightArrow.setOnClickListener {
            val linearLayoutManager = (ageRangeList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findLastCompletelyVisibleItemPosition() < ageRangeAdapter.itemCount - 1) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findLastCompletelyVisibleItemPosition() + 1
                )
            }
        }
        leftArrow.setOnClickListener {
            val linearLayoutManager = (ageRangeList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findFirstCompletelyVisibleItemPosition() > 0) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findFirstCompletelyVisibleItemPosition() - 1
                )
            }
        }
    }

    /**
     * Subscription days left
     */
    private fun timeLeft(secondsLeft: Long): String =
        getString(
            R.string.subscription_time_left, this.relativeDateSubscription(secondsLeft)
        )


    private fun initObservers() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                usageTimerLockView.show()
            } else {
                usageTimerLockView.gone()
            }
        }

        viewModel.newProfile.observe(this) {
            if (viewModel.isThereChange()) {
                btnUpdateProfile.show()
            } else {
                btnUpdateProfile.gone()
            }
        }

        viewModel.subscriptionTimeEnds.observe(this) { timeEnd ->
            if (viewModel.hasSubscription()) {
                changeSubscriptionStatus(timeEnd)
            } else {
                subscriptionStatus.text = getString(R.string.dialog_update_profile_no_subscription)
                btnBuySubscription.show()
                subscriptionProgress.gone()
                progressBarrParent.gone()
            }
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.errorEvent.observe(this) { error ->
            error.showToast(this)
        }

        viewModel.loading.observe(this) { loading ->
            if (loading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }

        viewModel.profile.observe(this) { user ->
            setUserData()
        }

        // avatars
        viewModel.dismissAvatarsPopup.observe(this) { dismiss ->
            if (dismiss) {
                avatarsDialog?.dismiss()
                finish()
            }
        }

        viewModel.avatars.observe(this) { avatars ->
            avatarsDialog?.let {
                (it as AvatarsDialog).setAvatars(avatars)
            }
        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        /**
         * setting observers
         */
        settingViewModel.currentState.observe(this) {
            Logger.d("SettingDialogState", "SettingDialogState : ${it.toString()}")
            when (it) {
                SettingViewModel.SettingDialogState.BASE -> {
                    showFragment(SettingBaseFragment(), R.id.settingFragmentContainer, true)
                }

                SettingViewModel.SettingDialogState.CREATE_PASSWORD -> {
                    showFragment(
                        SettingCreatePasswordFragment(),
                        R.id.settingFragmentContainer,
                        true
                    )
                }

                SettingViewModel.SettingDialogState.PASSWORD_CREATED -> {
                    showFragment(
                        SettingPasswordCreatedFragment(), R.id.settingFragmentContainer,
                        true
                    )
                }

                SettingViewModel.SettingDialogState.ENTER_PASSWORD -> {
                    showFragment(
                        SettingEnterPasswordFragment(),
                        R.id.settingFragmentContainer,
                        true
                    )
                }

                SettingViewModel.SettingDialogState.FINISH -> {
                    showHideSettingDialog(false)
                    finish()
                    SettingActivity.showSettingActivity(this)
                }
            }
        }

        settingViewModel.errorEvent.observe(this) {
            it.showToast(this)
        }

    }

    private fun showHideSettingDialog(show: Boolean) {
        if (show) {
            promotionContent.show()
            transparentView.show()
        } else {
            promotionContent.gone()
            transparentView.gone()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getProfile()
        viewModel.updateActiveSubscriptionStatus()
    }

}