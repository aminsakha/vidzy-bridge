package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.AgeRangeAdapter
import ir.vidzy.app.view.dialog.AvatarsDialog
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.viewmodel.ProfileViewModel
import kotlinx.android.synthetic.main.activity_profile.*


@AndroidEntryPoint
class ProfileActivity : BaseActivity() {

    companion object {

        fun showProfile(context: Context) {
            context.startActivity(Intent(context, ProfileActivity::class.java))
        }

    }

    private val viewModel : ProfileViewModel by viewModels()
    private var avatarsDialog: DialogFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        viewModel.getSubscriptionTimeEnds()
        viewModel.updateActiveSubscriptionStatus()
        initViews()
        initObservers()
    }

    private fun initViews() {
        initAgeRange()

        edtUsername.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                viewModel.setNewName(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun afterTextChanged(s: Editable) {
            }
        })

        //click listeners
        btnUpdateProfile.setVidzyClickListener {
            viewModel.updateProfile()
        }

        editAvatar.setVidzyClickListener { showAvatarsDialog() }

        btnBuySubscription.setVidzyClickListener {
            viewModel.sendOpenSubscriptionFromProfilePage()
            SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_REDIRECT_URL)
        }

        btnLogout.setVidzyClickListener { showConfirmLogoutDialog() }

        btnBack.setVidzyClickListener { onBackPressed() }
    }

    private fun changeSubscriptionStatus(timeEnd : Long) {
        if (timeEnd - System.currentTimeMillis() > 0) {
            subscriptionStatus.text = timeLeft(
                (timeEnd - System.currentTimeMillis()) / 1000
            )
            btnBuySubscription.gone()
        } else {
            subscriptionStatus.text = getString(R.string.dialog_update_profile_no_subscription)
            btnBuySubscription.show()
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
        avatarsDialog = DialogManager.showAvatarsDialog(this, viewModel.getUserAvatar()) { newAvatar ->
            viewModel.setNewAvatar(newAvatar)
            viewModel.updateProfile()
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
        ageRangeList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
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
        when {
            secondsLeft < 60 * 60 -> {
                //less than one hour
                getString(R.string.subscription_time_less_than_hour)
            }
            secondsLeft < 24 * 60 * 60 -> {
                //less than one day
                getString(R.string.subscription_time_less_than_day)
            }
            else -> {
//                val daysLeft = secondsLeft / (24 * 60 * 60)
                getString(R.string.subscription_time_left)
            }
        }


    private fun initObservers() {

        viewModel.subscriptionTimeEnds.observe(this) { timeEnd ->
            changeSubscriptionStatus(timeEnd)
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
    }

}