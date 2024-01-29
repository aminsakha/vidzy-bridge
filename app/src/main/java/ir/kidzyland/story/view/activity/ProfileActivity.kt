package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.viewModels
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.lukedeighton.wheelview.adapter.WheelAdapter
import com.zhuinden.livedatacombinetuplekt.combineTuple
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityProfileBinding
import ir.kidzyland.story.model.AvatarsModel
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.NoData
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

    private fun initViews() {
        binding.apply {

            btnLogout.setStoryClickListener { showConfirmLogoutDialog() }

            btnBack.setStoryClickListener {
                onBackPressed()
            }

            btnUpdateParent.setStoryClickListener {
                viewModel.updateProfile(this@ProfileActivity)
            }
        }
    }

    private fun initWheelView(avatars: List<AvatarsModel>) {
        avatars.forEach { avatarsModel ->
            avatarsModel.categoryAvatars.forEach {
                viewModel.hashes.add(it)
            }
        }

        viewModel.configWheelSize()

        binding.wheelView.setWheelItemCount(viewModel.wheelSize)
        loadAvatarToDrawable()
    }

    private fun loadAvatarToDrawable() {
        Glide.with(this)
            .asDrawable()
            .circleCrop()
            .load(createImageUrlFromHash(viewModel.hashes[viewModel.counter]))
            .into(object : CustomTarget<Drawable>() {
                override fun onResourceReady(
                    resource: Drawable,
                    transition: Transition<in Drawable>?
                ) {
                    viewModel.avatarsDrawable.add(resource)
                    if (viewModel.profile.value?.avatar == viewModel.hashes[viewModel.counter])
                        binding.wheelView.setSelected(viewModel.counter)
                    viewModel.counter += 1
                    if (viewModel.counter == viewModel.wheelSize) {
                        viewModel.showAvatars.value = true
                    }
                    if (viewModel.counter < viewModel.wheelSize)
                        loadAvatarToDrawable()
                }

                override fun onLoadCleared(placeholder: Drawable?) {

                }

            })
    }

    private fun showConfirmLogoutDialog() {
        DialogManager.showConfirmationDialogNewDesign(this,
            getString(R.string.dialog_logout_message),
            onPositive = {
                viewModel.logout()
            }, onNegative = {
                // just dismiss dialog, do nothing
            },
            true)
    }

    private fun initObservers() {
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

        viewModel.showAvatars.observe(this) { showAvatars ->
            if (showAvatars) {
                viewModel.stopLoading()
                binding.wheelView.adapter = object : WheelAdapter {
                    override fun getDrawable(position: Int): Drawable {
                        binding.wheelView.setOnWheelItemSelectedListener { _, _, index ->
                            YoYo.with(Techniques.Bounce).duration(1000).delay(200)
                                .playOn(binding.btnScrollDown)
                            viewModel.setNewAvatar(viewModel.hashes[index])
                        }
                        return viewModel.avatarsDrawable[position]
                    }

                    override fun getCount(): Int {
                        return viewModel.avatarsDrawable.size
                    }
                }
            }
        }

        viewModel.profileEmptyStateCause.observe(this) { state ->
            if (!viewModel.avatarsIsLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError {
                        viewModel.getAvatars()
                    }
                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError {
                        viewModel.getAvatars()
                    }
                }
            else
                hideNoData()
            viewModel.stopLoading()
        }

        viewModel.profileNoDataViewStateCause.observe(this) { state ->
            when (state) {
                EmptyStateCause.Internet -> showInternetError {
                    viewModel.profileNoDataViewStateCause.value = EmptyStateCause.None
                    viewModel.updateProfile(this@ProfileActivity)
                }
                EmptyStateCause.Server -> showServerError {
                    viewModel.profileNoDataViewStateCause.value = EmptyStateCause.None
                    viewModel.updateProfile(this@ProfileActivity)
                }
                else -> hideNoData()
            }
        }

        viewModel.closeProfileActivity.observe(this) { dismiss ->
            if (dismiss) {
                super.onBackPressed()
            }
        }

        combineTuple(viewModel.avatars, viewModel.profile).observe(this) { (avatars, _) ->
            if (!avatars.isNullOrEmpty() && viewModel.profileIsLoaded())
                initWheelView(avatars)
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
        if (!viewModel.avatarsIsLoaded())
            viewModel.getAvatars()
        viewModel.sendScreenViewEvent(activityName())
    }

    /**
     * Error in ui
     */
    private fun showInternetError(action: () -> Unit) {
        binding.childProfileNoData.setData(
            R.drawable.bg_error,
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
            R.drawable.bg_error,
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