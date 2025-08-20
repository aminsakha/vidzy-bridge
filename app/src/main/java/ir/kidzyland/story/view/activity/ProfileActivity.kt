package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.children
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityProfileBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.view.adapter.SwitchChildrenAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.fade
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.loadAvatar
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.toEditable
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.ProfileViewModel


@AndroidEntryPoint
class ProfileActivity : BaseActivity() {

    override fun activityName(): String = "ProfileActivity"

    private lateinit var binding: ActivityProfileBinding

    companion object {
        fun showProfile(context: Context) {
            context.startActivity(Intent(context, ProfileActivity::class.java))
        }
    }

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
    }

    private fun initViews() = with(binding) {

        btnLogout.setStoryClickListener { showConfirmLogoutDialog() }

        btnBack.setStoryClickListener {
            onBackPressed()
        }

        btnSetting.setStoryClickListener {
            SettingActivity.showSetting(this@ProfileActivity)
        }

        listOf(moreChildrenIcon, moreChildrenTextView).forEach { item ->
            item.setStoryClickListener {
                handleMoreChildrenViewState()
            }
        }

    }

    private fun handleMoreChildrenViewState() = with(binding) {
        if (childrenListRecyclerview.isShown) {
            childrenListRecyclerview.animate()
                .alpha(0f)
                .setDuration(500)
                .withEndAction {
                    childrenListRecyclerview.children.forEach { item -> item.gone() }
                    childrenListRecyclerview.gone()
                }

            emptyChildrenTextView.gone()
            moreChildrenIcon.rotation = 0f
        } else {
            childrenListRecyclerview.show()
            childrenListRecyclerview.children.forEach { item -> item.show() }
            moreChildrenIcon.rotation = 180f
            viewModel.getAuthorizedChildren()
        }
    }

    private fun showConfirmLogoutDialog() {
        DialogManager.showConfirmationDialogNewDesign(
            this,
            getString(R.string.dialog_logout_message),
            onPositive = {
                viewModel.logout()
            }, onNegative = {
                // just dismiss dialog, do nothing
            },
            true,
            nightMode = isNightMode()
        )
    }

    private fun initObservers() {

        nightModeViewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
                binding.bgProfile.setImageResource(R.drawable.bg_profile_night)
            } else {
                binding.bgProfile.setImageResource(R.drawable.bg_profile_day)
            }
        }

        viewModel.pageState.observe(this) { pageState ->
            when (pageState) {
                ProfileViewModel.ProfileState.LOADING -> {
                    showLoadingDialog()
                }

                ProfileViewModel.ProfileState.NOT_LOGIN -> {
                    hideLoadingDialog()
                    showLoginActivity(showToast = true)
                }

                ProfileViewModel.ProfileState.CHILD_LOGIN -> {
                    hideLoadingDialog()
                    initChildrenData()
                }

                ProfileViewModel.ProfileState.PARENT_LOGIN -> {
                    hideLoadingDialog()
                    initParentData()
                }

                ProfileViewModel.ProfileState.NOT_LOADING -> {
                    hideLoadingDialog()

                }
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

        viewModel.childrenIsLoading.observe(this) {
            if (it)
                binding.childrenLoading.show()
            else
                binding.childrenLoading.gone()
        }

        viewModel.authorizedChildrenList.observe(this) {
            initAuthorizedChildrenList(it)

        }

        viewModel.emptyNameError.observe(this) { emptyNameError ->
            if (emptyNameError) {
                YoYo.with(Techniques.Shake).duration(700).playOn(binding.usernameTextView)
                Toaster.message(this, getString(R.string.activity_profile_enter_name))
                viewModel.emptyNameError.value = false
            }
        }

        viewModel.zeroAgeError.observe(this) { zeroAgeError ->
            if (zeroAgeError) {
                Toaster.message(this, getString(R.string.activity_profile_enter_age))
                viewModel.zeroAgeError.value = false
            }

        }

        viewModel.profileNoDataViewStateCause.observe(this) { state ->
            when (state) {
                EmptyStateCause.Internet -> showInternetError {
                    viewModel.profileNoDataViewStateCause.value = EmptyStateCause.None
                    viewModel.getChildProfile()
                }

                EmptyStateCause.Server -> showServerError {
                    viewModel.profileNoDataViewStateCause.value = EmptyStateCause.None
                    viewModel.getChildProfile()
                }

                else -> hideNoData()
            }
        }

        viewModel.closeProfileActivity.observe(this) { dismiss ->
            if (dismiss) {
                super.onBackPressed()
            }
        }

        viewModel.name.observe(this) { name ->
            name?.let {
                binding.usernameTextView.text = name.toEditable()
            }
        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        viewModel.userSwitched.observe(this) {
            if (it) {
                handleUserSwitchedChild()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        viewModel.sendScreenViewEvent(activityName())
    }

    private fun initChildrenData() = with(binding) {
        moreChildrenGroup.show()
        childrenAvatarHolder.show()
        userAvatar.loadAvatar(viewModel.getUserAvatar())
        usernameTextView.text =
            buildString {
                append(viewModel.getUserName())
                append("      ")
                append(viewModel.getUserAge().toString())
                append(getString(R.string.activity_profile_age_prefix))
            }

    }

    private fun initParentData() = with(binding) {
        childrenAvatarHolder.hide()
        moreChildrenGroup.gone()
        usernameTextView.text =
            getString(R.string.activity_profile_number, viewModel.getUserPhoneNumber())

        // change constraint of usernameTextView programmatically
        if (binding.usernameTextView.layoutParams is ConstraintLayout.LayoutParams) {
            val params = binding.usernameTextView.layoutParams as ConstraintLayout.LayoutParams
            params.rightToLeft = ConstraintLayout.LayoutParams.UNSET
            params.rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
            params.leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
            binding.usernameTextView.layoutParams = params
        }

    }

    private fun initAuthorizedChildrenList(authorizedChildren: List<UserModel>) =
        with(binding) {
            if (authorizedChildren.isEmpty())
                binding.emptyChildrenTextView.show()
            else {
                childrenListRecyclerview.layoutManager =
                    RtlGridLayoutManager(this@ProfileActivity, 2)
                val dependentUsersAdapter =
                    SwitchChildrenAdapter(authorizedChildren.toMutableList()) { user ->
                        showSwitchAccountDialog(user.ssoId, user.name ?: "")
                    }
                childrenListRecyclerview.adapter = dependentUsersAdapter
            }
        }

    private fun showSwitchAccountDialog(ssoId: Long, childName: String) {
        DialogManager.showConfirmationDialogNewDesign(
            this,
            message = getString(R.string.profile_activity_switch_confirm, childName),
            onNegative = {},
            onPositive = {
                viewModel.switchAuthorizedChild(ssoId)
            },
            closeDialogWhenClickOutside = true,
            nightMode = isNightMode()
        )
    }

    private fun handleUserSwitchedChild() = with(binding) {
        childrenListRecyclerview.gone()
        emptyChildrenTextView.gone()
        moreChildrenIcon.rotation = 0f
        (childrenListRecyclerview.adapter as SwitchChildrenAdapter).clear()
    }

    /**
     * Error in ui
     */
    private fun showInternetError(action: () -> Unit) {
        binding.childProfileNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network,
            R.string.retry
        ) {
            binding.childProfileNoData.gone()
            action()
        }
        binding.childProfileNoData.show()
    }

    private fun showServerError(action: () -> Unit) {
        binding.childProfileNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            binding.childProfileNoData.gone()
            action()
        }
        binding.childProfileNoData.show()
    }

    private fun hideNoData() {
        binding.childProfileNoData.gone()
    }
}