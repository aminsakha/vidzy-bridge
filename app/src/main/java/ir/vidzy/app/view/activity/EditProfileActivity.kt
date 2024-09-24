package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityEditProfileBinding
import ir.vidzy.app.databinding.RowAvatarPagerTabBinding
import ir.vidzy.app.util.extension.getAvatarGridSize
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.loadCircleImage
import ir.vidzy.app.util.extension.orientationInitialization
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.adapter.AgeRangeAdapter
import ir.vidzy.app.view.adapter.AvatarPagerAdapter
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.EditProfileViewModel


@AndroidEntryPoint
class EditProfileActivity : BaseActivity() {


    companion object {

        fun showEditProfileActivity(context: Context) {
            context.startActivity(Intent(context, EditProfileActivity::class.java))
        }

    }

    lateinit var binding: ActivityEditProfileBinding

    private val viewModel: EditProfileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = orientationInitialization()
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
    }


    override fun onResume() {
        super.onResume()

        removeSystemUi(window)
    }

    private fun initObservers() {

        viewModel.profileIsUpdated.observe(this) {
            if (it){
                viewModel.confirmEditProfileEvent()
                finish()
            }
        }

        viewModel.messageEvent.observe(this) {
            Toaster.message(this, it.text)
        }

        viewModel.avatars.observe(this) { avatars ->
            initAvatarsList()

        }


        viewModel.profile.observe(this) { user ->
            setUserData()
        }

    }

    private fun initViews() {

        binding.toolBar.titleTextView.text = getString(R.string.activity_edit_profile_title)

        initAgeRange()

        binding.toolBar.backButton.setVidzyClickListener {
            onBackPressed()
        }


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

        binding.saveChangeButton.setVidzyClickListener {
            viewModel.updateProfile(
                getString(
                    R.string.profile_updated_successfully,
                    viewModel.newProfile?.fullName
                )
            )
        }

    }


    private fun initTabPager() {
        TabLayoutMediator(binding.avatarPagerTabLayout, binding.avatarsPager) { tab, position ->
            val tabView = LayoutInflater.from(this).inflate(R.layout.row_avatar_pager_tab, null)
            val tabBinding: RowAvatarPagerTabBinding =
                RowAvatarPagerTabBinding.inflate(LayoutInflater.from(this))
            try {
                viewModel.avatars.value?.let {
                    tabBinding.avatar.loadCircleImage(it[position].categoryIcon)
                }
/*                if (position == binding.avatarsPager.currentItem)
                    tabView.selectedTab.unFade()
                else
                    tabView.selectedTab.fade()*/

                tabBinding.avatarTabParent.setOnClickListener {
                    binding.avatarsPager.setCurrentItem(
                        position,
                        false
                    )
                }
            } catch (e: Exception) {
                Logger.e(e)
            }
            tab.customView = tabBinding.root
        }.attach()

        val pagerScrollCallback = object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                try {
                    for (index in 0 until binding.avatarPagerTabLayout.tabCount) {
                        /*                        if (index == position) {
                                                    (binding.avatarPagerTabLayout.getTabAt(index)?.customView as ViewGroup).selectedTab.unFade()
                                                } else {
                                                    (binding.avatarPagerTabLayout.getTabAt(index)?.customView as ViewGroup).selectedTab.fade()
                                                }*/
                    }
                } catch (e: Exception) {
                    Logger.e(e)
                }
            }
        }

        binding.avatarsPager.registerOnPageChangeCallback(pagerScrollCallback)
    }

    private fun initAvatarsList() {
        val avatarPagerAdapter =
            viewModel.avatars.value?.let {
                AvatarPagerAdapter(
                    it,
                    viewModel.getUserAvatar(),
                    getAvatarGridSize()
                ) { selectedAvatar ->
//                    currentAvatar = selectedAvatar
                    binding.userAvatar.loadAvatar(selectedAvatar)
                    viewModel.setNewAvatar(selectedAvatar)
                    binding.avatarsPager?.adapter?.let {
                        (it as AvatarPagerAdapter).setCurrentAvatar(selectedAvatar)
                        it.notifyDataSetChanged()
                    }
                }
            }
        binding.avatarsPager.adapter = avatarPagerAdapter
        initTabPager()
        if (!viewModel.avatars.value.isNullOrEmpty())
            binding.avatarsPager.show()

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


}