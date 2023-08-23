package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.WindowCompat
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySettingBinding
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.fragment.SettingReportFragment
import ir.vidzy.app.view.fragment.SettingChangePasswordFragment
import ir.vidzy.app.viewmodel.SettingViewModel
import kotlinx.android.synthetic.main.activity_films.filmsLoading

@AndroidEntryPoint
class SettingActivity : AppCompatActivity() {


    companion object {

        const val LEAST_SETTING_CHARACTER_LENGTH = 6

        fun showSettingActivity(context: Context) {
            context.startActivity(Intent(context, SettingActivity::class.java))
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

        binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()

    }

    private fun initObservers() {

        settingViewModel.settingSaved.observe(this) {
            finish()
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

        settingViewModel.getUserSettings()
        firstInitialization()

        binding.btnConfirm.setVidzyClickListener {
            settingViewModel.apply {
                checkAndSaveSettingChanges(this@SettingActivity)
            }
        }

        binding.btnSetPassword.setVidzyClickListener {
            if (isAlreadyNotSelected(binding.btnSetPassword)) {
                selectDesiredItem(binding.btnSetPassword)
                showFragment(SettingChangePasswordFragment(), R.id.settingFragmentHolder)
            }
        }

        binding.btnShowReposts.setVidzyClickListener {
            if (isAlreadyNotSelected(binding.btnShowReposts)) {
                selectDesiredItem(binding.btnShowReposts)
                showFragment(SettingReportFragment(), R.id.settingFragmentHolder)
            }

        }

        binding.btnBack.setVidzyClickListener {
            onBackPressed()
        }
    }

    private fun firstInitialization() {
        whiteIcons[R.id.btnSetPassword] = R.drawable.ic_lock_white
        whiteIcons[R.id.btnShowReposts] = R.drawable.ic_calendar_white

        pinkIcons[R.id.btnSetPassword] = R.drawable.ic_lock_pink
        pinkIcons[R.id.btnShowReposts] = R.drawable.ic_calendar_pink

        viewIcons[R.id.btnSetPassword] = binding.btnSetPassword
        viewIcons[R.id.btnShowReposts] = binding.btnShowReposts

        selectDesiredItem(binding.btnShowReposts)
        showFragment(SettingReportFragment(), R.id.settingFragmentHolder)
    }


    fun selectDesiredItem(view: AppCompatImageView) {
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