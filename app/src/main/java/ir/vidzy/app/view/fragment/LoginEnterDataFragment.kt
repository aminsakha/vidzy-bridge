package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginEnterDataBinding
import ir.vidzy.app.model.AvatarsModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.AgeRangeAdapter
import ir.vidzy.app.view.adapter.AvatarPagerAdapter
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.dialog_edit_profile.*
import kotlinx.android.synthetic.main.row_avatar_item.view.avatar
import kotlinx.android.synthetic.main.row_avatar_pager_tab.view.*

class LoginEnterDataFragment: BaseFragment() {

    private var currentAge = 0
    private var currentAvatar: String? = null
    private var avatarPagerAdapter: AvatarPagerAdapter? = null
    private var avatarsList: MutableList<AvatarsModel> = arrayListOf()

    private lateinit var viewModel: LoginViewModel

    override fun fragmentTag(): String = "EnterDataFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)

        val binding: FragmentLoginEnterDataBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_login_enter_data, container, false)
        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initAgeRange()
        initAvatarsList()
    }

    /**
     * Avater Lists
     */

    private fun initAvatarsList() {
        avatarPagerAdapter = AvatarPagerAdapter(avatarsList, currentAvatar, getGridNumColumns()) { selectedAvatar ->
            currentAvatar = selectedAvatar
            userAvatar.loadAvatar(selectedAvatar)
            avatarPagerAdapter?.notifyDataSetChanged()
        }
        avatarsPager.adapter = avatarPagerAdapter

        TabLayoutMediator(avatarPagerTabLayout, avatarsPager) { tab, position ->
            val tabView = LayoutInflater.from(activity).inflate(R.layout.row_avatar_pager_tab, null)
            tabView.avatar.loadCircleImage(avatarsList[position].categoryIcon)
            if (position == avatarsPager.currentItem)
                tabView.selectedTab.unFade()
            else
                tabView.selectedTab.fade()
            tabView.avatarTabParent.setOnClickListener {
                avatarsPager.setCurrentItem(
                    position,
                    false
                )
            }
            tab.customView = tabView
        }.attach()

        val pagerScrollCallback = object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                try {
                    for (index in 0 until avatarPagerTabLayout.tabCount) {
                        if (index == position){
                            (avatarPagerTabLayout.getTabAt(index)?.customView as ViewGroup).selectedTab.unFade()
                        } else {
                            (avatarPagerTabLayout.getTabAt(index)?.customView as ViewGroup).selectedTab.fade()
                        }
                    }
                } catch (e: Exception) {
                }
            }
        }

        avatarsPager.registerOnPageChangeCallback(pagerScrollCallback)
        startAvatarLoading()
    }

    private fun getGridNumColumns(): Int {
        activity?.let {
            return it.getAvatarGridSize()
        } ?: kotlin.run {
            return 4
        }
    }

    private fun startAvatarLoading() {
        if (avatarsList.isNullOrEmpty())
            avatarsLoading.start()
    }

    private fun stopAvatarLoading() {
        try {
            avatarsLoading.stop()
        } catch (e: Exception) {
        }
    }

    /**
     * Age range
     */
    private fun initAgeRange() {
        ageRangeList.layoutManager = LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        ageRangeList.itemAnimator = null
        val ageRangeAdapter = AgeRangeAdapter(mutableListOf(5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18)) { newAge ->
            currentAge = newAge
        }
        ageRangeList.adapter = ageRangeAdapter

        if (currentAge > 0) {
            val index = ageRangeAdapter.setCurrentAge(currentAge)
            if (index >= 0)
                ageRangeList.layoutManager?.let {
                    it.scrollToPosition(index)
                }
        }
    }
}