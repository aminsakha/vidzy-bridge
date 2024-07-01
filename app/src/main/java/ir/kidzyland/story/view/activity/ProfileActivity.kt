package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.jackandphantom.carouselrecyclerview.CarouselLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityProfileBinding
import ir.kidzyland.story.model.AvatarsModel
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.view.adapter.AgeRangeAdapter
import ir.kidzyland.story.view.adapter.HorizontalAvatarsAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.isVisible
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.toEditable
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
        initAgeRangeList()
        binding.ageList.show()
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

//        binding.wheelView.setWheelItemCount(viewModel.wheelSize)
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
//                    if (viewModel.profile.value?.avatar == viewModel.hashes[viewModel.counter])
//                        binding.wheelView.setSelected(viewModel.counter)
//                    viewModel.counter += 1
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

        viewModel.avatarsHash.observe(this) { avatars ->

            initAvatarsList(avatars)
            if (avatars.size > 0) {
                binding.avatarList.adapter?.let {
//                    viewModel.userAvatar = avatars[0]
                    if (it.itemCount == 0) {
                        (it as HorizontalAvatarsAdapter).addAll(avatars)
                    }
                    binding.avatarList.setItemSelectListener(object :
                        CarouselLayoutManager.OnSelected {
                        override fun onItemSelected(position: Int) {
//                            viewModel.userAvatar = avatars[position]
                        }
                    })
                }
            }
        }


//        viewModel.avatars.observe(this) { avatars ->
//
//
//
//            if (avatars.size > 0) {
//                binding.avatarList.adapter?.let {
//                    viewModel.userAvatar = avatars[0]
//                    if (it.itemCount == 0) {
//                        (it as HorizontalAvatarsAdapter).addAll(avatars)
//                    }
//                    binding.avatarList.setItemSelectListener(object :
//                        CarouselLayoutManager.OnSelected {
//                        override fun onItemSelected(position: Int) {
//                            viewModel.userAvatar = avatars[position]
//                        }
//                    })
//                }
//            }
//        }

        viewModel.showAvatars.observe(this) { showAvatars ->
            if (showAvatars) {
                viewModel.stopLoading()


//                binding.wheelView.adapter = object : WheelAdapter {
//                    override fun getDrawable(position: Int): Drawable {
//                        binding.wheelView.setOnWheelItemSelectedListener { _, _, index ->
//                            YoYo.with(Techniques.Bounce).duration(1000).delay(200)
//                                .playOn(binding.btnScrollDown)
//                            viewModel.setNewAvatar(viewModel.hashes[index])
//                        }
//                        return viewModel.avatarsDrawable[position]
//                    }
//
//                    override fun getCount(): Int {
//                        return viewModel.avatarsDrawable.size
//                    }
//                }
            }
        }

        viewModel.profileEmptyStateCause.observe(this) { state ->
            if (!viewModel.avatarsIsLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError {
//                        viewModel.getAvatars()
                        viewModel.getAvatarsFromServer()
                    }
                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError {
//                        viewModel.getAvatars()
                        viewModel.getAvatarsFromServer()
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

        viewModel.profile.observe(this) { userModel ->
            userModel.fullName?.let {
                binding.edtUsername.text = userModel.fullName!!.toEditable()
            }
        }

//        combineTuple(viewModel.avatars, viewModel.profile).observe(this) { (avatars, _) ->
//            if (!avatars.isNullOrEmpty() && viewModel.profileIsLoaded())
//                initWheelView(avatars)
//        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }
    }

    private fun initAvatarsList(objects: MutableList<String>) {
        binding.avatarList.adapter = HorizontalAvatarsAdapter(objects)
        binding.avatarList.apply {
            set3DItem(true)
            setAlpha(true)
            setInfinite(true)
            setIntervalRatio(0.97f)
            setFlat(false)

        }
    }
    private fun animateAgeList() {
        if (!binding.ageList.isVisible()) {
            binding.ageList.show()
            YoYo.with(Techniques.FadeIn).duration(5000).playOn(binding.ageList)
        }
    }
    private fun initAgeRangeList() {
        binding.ageList.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        binding.ageList.itemAnimator = DefaultItemAnimator()
        binding.ageList.setHasFixedSize(true)
        val adapter =
            AgeRangeAdapter(resources.getIntArray(R.array.ages).toMutableList()) { selectedAge ->
                if (selectedAge == 11) {
                    DialogManager.showEnterAgeDialog(
                        this,
                        "سن",
                        getString(R.string.login_enter_age_hint),
                        onPositive = { age ->
//                            setSelectedAge(age)
                        },
                        onDismiss = {

                        },
                        true
                    )
                } else {
                    setSelectedAge(selectedAge)
                }
            }
        binding.ageList.adapter = adapter
//        viewModel.userAge.let {
            val position = adapter.setCurrentAge(5)
            binding.ageList.scrollToPosition(position)

//        }
    }

    private fun setSelectedAge(selectedAge: Int) {
//        viewModel.userAge = selectedAge
//        binding.txtViewAgeLogin.text = selectedAge.toString()
//        binding.txtViewAgeLogin.setTextColor(Color.WHITE)
//        binding.txtViewAgeLogin.show()
//        binding.edtUsernameLogin.show()
//        YoYo.with(Techniques.FadeIn).duration(500).playOn(binding.txtViewAgeLogin)
//        YoYo.with(Techniques.FadeIn).duration(500).playOn(binding.edtUsernameLogin)
//        YoYo.with(Techniques.FadeOut).duration(500).playOn(binding.ageList)
//        binding.ageList.gone()
    }

    override fun onResume() {
        super.onResume()
        viewModel.getProfile()
        viewModel.getAvatarsFromServer()

//        if (!viewModel.avatarsIsLoaded())
//            viewModel.getAvatars()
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