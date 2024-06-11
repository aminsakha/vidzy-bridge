package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityProfileBinding
import ir.vidzy.app.util.extension.callToNumber
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.relativeDateSubscription
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.view.adapter.AgeRangeAdapter
import ir.vidzy.app.view.dialog.AvatarsDialog
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.viewmodel.ProfileViewModel


@AndroidEntryPoint
class ProfileActivity : BaseActivity() {

    companion object {

        fun showProfile(context: Context) {
            context.startActivity(Intent(context, ProfileActivity::class.java))
        }

    }

    // A/B test flag
    private val isButtonState = BuildConfig.FLAVOR == "myket"

    private lateinit var binding: ActivityProfileBinding

    private val viewModel: ProfileViewModel by viewModels()
    private var avatarsDialog: DialogFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
        initObservers()
    }

    private fun initViews() {

        viewModel.enterProfilePage()

        // A/B test
        if (isButtonState) {
            binding.btnSetting.gone()
            binding.settingIconBadge.gone()
            binding.btnSettingParent?.show()
        } else {
            binding.btnSetting.show()
            binding.btnSettingParent?.gone()


            val constraintLayout = findViewById<ConstraintLayout>(R.id.parentView)
            val constraintSet = ConstraintSet()
            constraintSet.clone(constraintLayout)
            constraintSet.connect(
                R.id.btnUpdateProfile,
                ConstraintSet.RIGHT,
                R.id.parentView,
                ConstraintSet.RIGHT,
                0
            )
            constraintSet.connect(
                R.id.btnUpdateProfile,
                ConstraintSet.LEFT,
                R.id.btnUpdateProfile,
                ConstraintSet.LEFT,
                0
            )
            constraintSet.applyTo(constraintLayout);

        }

        initializeUsageTimerLocker(binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        initAgeRange()

        //setting icon badge
        if (viewModel.settingIconIsClicked())
            binding.settingIconBadge.gone()
        else
            if (!isButtonState)
                binding.settingIconBadge.show()



        binding.edtUsername.setTvFocusableChange()
        binding.edtUsername.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus)
                binding.edtUsername.showSoftKey(this)
        }
        binding.edtUsername.showSoftInputOnFocus = true
        binding.edtUsername.addTextChangedListener(object : TextWatcher {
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
        binding.btnUpdateProfile.setTvFocusableChange()
        binding.btnUpdateProfile.setVidzyClickListener {
            viewModel.updateProfile(
                getString(
                    R.string.profile_updated_successfully,
                    viewModel.getNewUserName(this)
                )
            )
        }

        binding.editAvatar.setTvFocusableChange()
        binding.editAvatar.setVidzyClickListener { showAvatarsDialog() }

        binding.btnBuySubscription.setTvFocusableChange()
        binding.btnBuySubscription.setVidzyClickListener {
            viewModel.sendOpenSubscriptionFromProfilePage()
            SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_REDIRECT_URL)
        }

        binding.btnLogout.setTvFocusableChange()
        binding.btnLogout.setVidzyClickListener { showConfirmLogoutDialog() }

        binding.btnBack.setTvFocusableChange()
        binding.btnBack.setVidzyClickListener { onBackPressed() }



        binding.supportBtn.setTvFocusableChange()
        binding.supportBtn.gone()
        binding.supportImage.gone()
        binding.supportBtn.setVidzyClickListener {
            DialogManager.showSupportDialog(this) {
                this.callToNumber(viewModel.getSupportNumber())
            }
        }

        binding.btnSetting.setTvFocusableChange()
        binding.btnSetting.setVidzyClickListener {
            viewModel.setSettingIconIsClicked()
            viewModel.sendClickOnSetting()
            SettingActivity.showSettingActivity(this, SettingActivity.SETTING_TYPE_WITH_PASS)
        }

        binding.btnSettingParent.setVidzyClickListener {
            viewModel.sendClickOnSettingParent()
            SettingActivity.showSettingActivity(this, SettingActivity.SETTING_TYPE_WITH_PASS)
        }


    }

    private fun changeSubscriptionStatus(timeEnd: Long) {
        if (timeEnd - System.currentTimeMillis() > 0) {
            binding.subscriptionProgress.show()
            binding.subscriptionProgress.isIndeterminate = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                binding.subscriptionProgress.setProgress(
                    100 - viewModel.getSubscriptionPlanPercentage(),
                    true
                )
            } else {
                binding.subscriptionProgress.progress =
                    100 - viewModel.getSubscriptionPlanPercentage()
            }
            binding.subscriptionStatus.text = timeLeft(
                (timeEnd - System.currentTimeMillis()) / 1000
            )
            binding.btnBuySubscription.gone()
        } else {
            binding.subscriptionStatus.text = getString(R.string.profile_you_have_subscription)
            binding.btnBuySubscription.gone()
        }
    }

    private fun setUserData() {
        // set current name and avatar
        if (!TextUtils.isEmpty(viewModel.getUserName(this)))
            binding.edtUsername.setText(viewModel.getUserName(this))
        binding.userAvatar.loadAvatar(viewModel.getUserAvatar())

        if (viewModel.getUserAge() > 0) {
            binding.ageRangeList.adapter?.let {
                val index = (it as AgeRangeAdapter).setCurrentAge(viewModel.getUserAge())
                if (index >= 0)
                    binding.ageRangeList.layoutManager?.scrollToPosition(index)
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
        binding.ageRangeList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.ageRangeList.itemAnimator = null
        val ageRangeAdapter =
            AgeRangeAdapter(resources.getIntArray(R.array.ages).toMutableList()) { newAge ->
                viewModel.setNewAge(newAge)
            }
        binding.ageRangeList.adapter = ageRangeAdapter

        binding.rightArrow.setOnClickListener {
            val linearLayoutManager = (binding.ageRangeList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findLastCompletelyVisibleItemPosition() < ageRangeAdapter.itemCount - 1) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findLastCompletelyVisibleItemPosition() + 1
                )
            }
        }
        binding.leftArrow.setOnClickListener {
            val linearLayoutManager = (binding.ageRangeList.layoutManager as LinearLayoutManager)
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
                binding.usageTimerLockView.root.show()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        viewModel.newProfile.observe(this) {
            if (viewModel.isThereChange()) {
                binding.btnUpdateProfile.show()
            } else {
                binding.btnUpdateProfile.gone()
            }
        }

        viewModel.subscriptionTimeEnds.observe(this) { timeEnd ->
            if (viewModel.hasSubscription()) {
                changeSubscriptionStatus(timeEnd)
            } else {
                binding.subscriptionStatus.text =
                    getString(R.string.dialog_update_profile_no_subscription)
                binding.btnBuySubscription.show()
                binding.subscriptionProgress.gone()
                binding.progressBarrParent.gone()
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

    }

    override fun onResume() {
        super.onResume()
        viewModel.getProfile()
        viewModel.updateActiveSubscriptionStatus()
    }

}