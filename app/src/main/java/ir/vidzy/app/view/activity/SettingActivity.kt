package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.WindowCompat
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySettingBinding
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.orientationInitialization
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.fragment.SettingBaseFragment
import ir.vidzy.app.view.fragment.SettingChangePasswordFragment
import ir.vidzy.app.view.fragment.SettingEnterPasswordFragment
import ir.vidzy.app.view.fragment.SettingReportFragment
import ir.vidzy.app.view.fragment.SettingUsageTimerFragment
import ir.vidzy.app.viewmodel.SettingViewModel
import kotlinx.android.synthetic.main.activity_films.filmsLoading

@AndroidEntryPoint
class SettingActivity : AppCompatActivity() {


    private var currentActivityType = SETTING_TYPE_WITHOUT_PASS


    companion object {

        const val LEAST_SETTING_CHARACTER_LENGTH = 6
        const val SETTING_TYPE_WITHOUT_PASS = "without_password"
        const val SETTING_TYPE_WITH_PASS = "with_password"
        const val SETTING_TYPE_KEY = "setting_activity_type"

        fun showSettingActivity(
            context: Context,
            activityType: String = SETTING_TYPE_WITHOUT_PASS
        ) {
            val intent = Intent(context, SettingActivity::class.java)
            intent.putExtra(SETTING_TYPE_KEY, activityType)
            context.startActivity(intent)
        }


    }

    private val settingViewModel: SettingViewModel by viewModels()


    private lateinit var binding: ActivitySettingBinding

    private val whiteIcons = HashMap<Int, Int>()
    private val pinkIcons = HashMap<Int, Int>()
    private val viewIcons = HashMap<Int, AppCompatImageView>()

    private lateinit var currentSelectedItem: AppCompatImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        requestedOrientation = orientationInitialization()
        binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleIntentData()
        initViews()
        initObservers()

    }

    private fun handleIntentData() {
        // get game data from intent
        intent?.extras?.apply {

            if (containsKey(SETTING_TYPE_KEY)) {
                currentActivityType = getString(SETTING_TYPE_KEY)!!
            }
        }
    }

    private fun initObservers() {

        settingViewModel.getSettingState.observe(this) {
            changeSettingState(false, it)
            if (it == SettingViewModel.SettingState.Success) {
                selectDesiredItem(binding.btnShowReposts)
                showFragment(SettingReportFragment(), R.id.settingFragmentHolder)
            }
        }

        /**
         * setting observers
         */
        settingViewModel.currentState.observe(this) {
            Logger.d("SettingDialogState", "SettingDialogState : ${it.toString()}")
            when (it) {
                SettingViewModel.SettingDialogState.BASE -> {
                    settingViewModel.showEnterPasswordDialog("multiple")
                    showFragment(SettingBaseFragment(), R.id.settingFragmentContainer, true)
                }

                SettingViewModel.SettingDialogState.ENTER_PASSWORD -> {
                    settingViewModel.showEnterPasswordDialog("custom")
                    showFragment(
                        SettingEnterPasswordFragment(),
                        R.id.settingFragmentContainer,
                        true
                    )
                }

                SettingViewModel.SettingDialogState.FINISH -> {
                    binding.promotionContent.gone()
                    binding.transparentView.gone()
                    removeSystemUi(window)
                    settingViewModel.getUserSettings()
                }
            }
        }

        settingViewModel.errorEvent.observe(this) {
            it.showToast(this)
        }

        settingViewModel.settingSaved.observe(this) {
//            finish()
        }

        settingViewModel.errorEvent.observe(this) {
            it.showToast(this)
        }

        settingViewModel.passwordIsWrong.observe(this) {

        }

        settingViewModel.newUserSetting.observe(this) { userSetting ->
            userSetting?.let {
/*                if (settingViewModel.settingHasChanges()) {
                    binding.btnConfirm.show()
                } else {
                    binding.btnConfirm.gone()
                }*/

            }
        }

        settingViewModel.loading.observe(this) { isLoading ->
            filmsLoading.changeState(isLoading)
        }
    }

    private fun initViews() {

        binding.toolBar.titleTextView.text = getString(R.string.activity_setting_header)

        if (currentActivityType == SETTING_TYPE_WITH_PASS) {
            binding.promotionContent.show()
            binding.transparentView.show()
            // show dialog
            if (settingViewModel.isSetPassword()) {
                settingViewModel.setCurrentState(SettingViewModel.SettingDialogState.ENTER_PASSWORD)
            } else {
                settingViewModel.setCurrentState(SettingViewModel.SettingDialogState.BASE)
            }
        } else {
            binding.promotionContent.gone()
            binding.transparentView.gone()
        }

        firstInitialization()
        changeSettingState(true)



        binding.btnSetPassword.setTvFocusableChange()
        binding.btnSetPassword.setVidzyClickListener {
            if (isAlreadyNotSelected(binding.btnSetPassword)) {
                settingViewModel.clickOnSetPasswordIcon()
                discardUserChanges()
                selectDesiredItem(binding.btnSetPassword)
                showFragment(SettingChangePasswordFragment(), R.id.settingFragmentHolder)
            }
        }

        binding.btnClose.setTvFocusableChange()
        binding.btnClose.setVidzyClickListener {
            finish()
        }

        binding.btnShowReposts.setTvFocusableChange()
        binding.btnShowReposts.setVidzyClickListener {
            if (isAlreadyNotSelected(binding.btnShowReposts)) {
                settingViewModel.clickOnReportIcon()
                discardUserChanges()
                selectDesiredItem(binding.btnShowReposts)
                showFragment(SettingReportFragment(), R.id.settingFragmentHolder)
            }

        }

        binding.btnUsageTimer.setTvFocusableChange()
        binding.btnUsageTimer.setVidzyClickListener {
            if (isAlreadyNotSelected(binding.btnUsageTimer)) {
                settingViewModel.clickOnTimerIcon()
                discardUserChanges()
                selectDesiredItem(binding.btnUsageTimer)
                showFragment(SettingUsageTimerFragment(), R.id.settingFragmentHolder)
            }
        }

        binding.toolBar.backButton.setTvFocusableChange()
        binding.toolBar.backButton.setVidzyClickListener {
            onBackPressed()
        }
    }

    private fun discardUserChanges() {
        settingViewModel.apply {
            if (isUserSettingInitialized) {
                setUserSettingValue(userSetting.copy())
            }
        }
    }

    private fun firstInitialization() {
        whiteIcons[R.id.btnSetPassword] = R.drawable.ic_lock_white
        whiteIcons[R.id.btnShowReposts] = R.drawable.ic_calendar_white
        whiteIcons[R.id.btnUsageTimer] = R.drawable.ic_setting_timer_white

        pinkIcons[R.id.btnSetPassword] = R.drawable.ic_lock_pink
        pinkIcons[R.id.btnShowReposts] = R.drawable.ic_calendar_pink
        pinkIcons[R.id.btnUsageTimer] = R.drawable.ic_setting_timer_light

        viewIcons[R.id.btnSetPassword] = binding.btnSetPassword
        viewIcons[R.id.btnShowReposts] = binding.btnShowReposts
        viewIcons[R.id.btnUsageTimer] = binding.btnUsageTimer

//        selectDesiredItem(binding.btnShowReposts)
//        showFragment(SettingReportFragment(), R.id.settingFragmentHolder)

        binding.settingNoData.setData(
            R.drawable.ic_no_video,
            R.string.setting_activity_setting_failure,
            R.string.retry,
            buttonClickListener = {
                changeSettingState(true)
                settingViewModel.getUserSettings()
            }
        )
    }

    private fun changeSettingState(
        isLoading: Boolean,
        state: SettingViewModel.SettingState = SettingViewModel.SettingState.Failure
    ) {
        if (!isLoading)
            when (state) {
                SettingViewModel.SettingState.Success -> {
                    binding.settingNoData.gone()
                    binding.iconsScrollView.show()
                    binding.settingFragmentHolder.show()
                }

                SettingViewModel.SettingState.Failure -> {
                    binding.settingNoData.show()
                    binding.iconsScrollView.gone()
                    binding.settingFragmentHolder.gone()
                }
            }
        else {
            binding.settingNoData.gone()
            binding.iconsScrollView.gone()
            binding.settingFragmentHolder.gone()
        }
    }


    private fun selectDesiredItem(view: AppCompatImageView) {
        view.setImageResource(pinkIcons[view.id]!!)
        view.setBackgroundResource(R.drawable.setting_selected_item_white)
        currentSelectedItem = view
        for ((key, value) in viewIcons) {
            if (key != view.id) {
                view.setBackgroundResource(R.color.transparent)
                value.setImageResource(whiteIcons[key]!!)
            }
        }
    }

    private fun isAlreadyNotSelected(view: AppCompatImageView): Boolean =
        ::currentSelectedItem.isInitialized && currentSelectedItem.id != view.id


    override fun onResume() {
        super.onResume()
        removeSystemUi(window)
    }
}