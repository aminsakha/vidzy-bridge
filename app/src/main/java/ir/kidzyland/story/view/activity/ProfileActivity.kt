package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.jackandphantom.carouselrecyclerview.CarouselLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityProfileBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.view.adapter.AgeRangeAdapter
import ir.kidzyland.story.view.adapter.HorizontalAvatarsAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.extension.gone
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
    private var ageAdapter: AgeRangeAdapter? = null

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
                viewModel.updateProfile()
            }

            edtUsername.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                }

                override fun afterTextChanged(p0: Editable?) {
                    viewModel.setNewName(p0.toString())
                }

            })
        }
        initAgeRangeList()

        binding.leftArrow.setStoryClickListener {
            viewModel.profile?.let {
                if (viewModel.profile!!.age!! > 2) {
                    viewModel.profile!!.age = viewModel.profile!!.age?.minus(1)
                    setNewAge(viewModel.profile!!.age!!)
                    ageAdapter?.let {
                        val position = ageAdapter!!.setCurrentAge(viewModel.profile!!.age!!)
                        binding.ageList.scrollToPosition(position)
                    }
                } else if (viewModel.profile!!.age!! > 11) {
                    viewModel.profile!!.age = viewModel.profile!!.age?.minus(1)
                    setNewAge(viewModel.profile!!.age!!)
                }
            }
        }

        binding.rightArrow.setStoryClickListener {
            viewModel.profile?.let {
                if (viewModel.profile!!.age!! < 11) {
                    addOne()
                } else {
                    addOne()
                }
            }
        }

        binding.btnSetting.setStoryClickListener {
            SettingActivity.showSetting(this)
        }
    }

    private fun showConfirmLogoutDialog() {
        DialogManager.showConfirmationDialogNewDesign(this,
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
                binding.age.setTextColor(resources.getColor(R.color.white))
                binding.ageTitle.setTextColor(resources.getColor(R.color.white))
                binding.leftArrow.setColorFilter(ContextCompat.getColor(this, R.color.white))
                binding.rightArrow.setColorFilter(ContextCompat.getColor(this, R.color.white))
            } else {
                binding.bgProfile.setImageResource(R.drawable.bg_profile_day)
                binding.age.setTextColor(resources.getColor(R.color.primary_color_700))
                binding.ageTitle.setTextColor(resources.getColor(R.color.primary_color_500))
                binding.leftArrow.setColorFilter(ContextCompat.getColor(this, R.color.primary_color_500))
                binding.rightArrow.setColorFilter(ContextCompat.getColor(this, R.color.primary_color_500))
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

        viewModel.emptyNameError.observe(this) { emptyNameError ->
            if (emptyNameError) {
                YoYo.with(Techniques.Shake).duration(700).playOn(binding.edtUsername)
                Toaster.message(this, "اسم را وارد کنید")
                viewModel.emptyNameError.value = false
            }
        }

        viewModel.zeroAgeError.observe(this) { zeroAgeError ->
            if (zeroAgeError) {
                YoYo.with(Techniques.Shake).duration(700).playOn(binding.ageList)
                Toaster.message(this, "سن با مقدار صفر وارد شده است")
                viewModel.zeroAgeError.value = false
            }

        }

        viewModel.avatarsHash.observe(this) { avatars ->

            initAvatarsList(avatars)
            if (avatars.size > 0) {
                binding.avatarList.adapter?.let {
                    if (it.itemCount == 0) {
                        (it as HorizontalAvatarsAdapter).addAll(avatars)
                    }
                    binding.avatarList.setItemSelectListener(object :
                        CarouselLayoutManager.OnSelected {
                        override fun onItemSelected(position: Int) {
                            viewModel.setNewAvatar(avatars[position])
                        }
                    })
                }
            }
        }

        viewModel.profileEmptyStateCause.observe(this) { state ->
            if (!viewModel.avatarsIsLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError {
                        viewModel.getAvatarsFromServer()
                    }

                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError {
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
                    viewModel.getProfile()
                }

                EmptyStateCause.Server -> showServerError {
                    viewModel.profileNoDataViewStateCause.value = EmptyStateCause.None
                    viewModel.getProfile()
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
                binding.edtUsername.text = name.toEditable()
            }
        }

        viewModel.age.observe(this) { age ->
            age?.let {
                ageAdapter?.let {
                    val position = ageAdapter!!.setCurrentAge(age)
                    binding.ageList.scrollToPosition(position)
                }
                binding.age.text = "$age ساله"
            }
        }

        viewModel.avatar.observe(this) { avatar ->
            avatar?.let {
                binding.userAvatar.loadAvatar(avatar)
            }
        }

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

    private fun initAgeRangeList() {
        binding.ageList.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        binding.ageList.itemAnimator = DefaultItemAnimator()
        binding.ageList.setHasFixedSize(true)
        ageAdapter =
            AgeRangeAdapter(
                this, true,
                resources.getIntArray(R.array.ages).toMutableList()
            ) { selectedAge ->
                if (selectedAge == 11) {
                    showEnterAgeDialog()
                } else {
                    setNewAge(selectedAge)
                }
            }

        binding.ageList.adapter = ageAdapter
    }

    private fun showEnterAgeDialog() {
        DialogManager.showEnterAgeDialog(
            this,
            getString(R.string.login_write_your_age),
            getString(R.string.login_enter_age_hint),
            onPositive = { age ->
                setNewAge(age)
            },
            onDismiss = {

            },
            true,
            isNightMode()
        )
    }

    private fun setNewAge(age: Int) {
        viewModel.setNewAge(age)
    }

    private fun addOne() {
        viewModel.profile!!.age = viewModel.profile!!.age?.plus(1)
        setNewAge(viewModel.profile!!.age!!)
    }

    override fun onResume() {
        super.onResume()
        if (!viewModel.avatarsIsLoaded())
            viewModel.getAvatarsFromServer()

        viewModel.getProfile()
        viewModel.sendScreenViewEvent(activityName())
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