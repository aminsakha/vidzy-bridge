package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.material.tabs.TabLayoutMediator
import ir.vidzy.app.R
import ir.vidzy.app.model.AvatarsModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.AgeRangeAdapter
import ir.vidzy.app.view.adapter.AvatarPagerAdapter
import kotlinx.android.synthetic.main.dialog_edit_profile.*
import kotlinx.android.synthetic.main.dialog_edit_profile.ageRangeList
import kotlinx.android.synthetic.main.dialog_edit_profile.avatarsLoading
import kotlinx.android.synthetic.main.dialog_edit_profile.userAvatar
import kotlinx.android.synthetic.main.fragment_login_enter_data.*
import kotlinx.android.synthetic.main.row_avatar_item.view.avatar
import kotlinx.android.synthetic.main.row_avatar_pager_tab.view.*


class EditProfileDialog : BaseDialog() {

    private lateinit var onNewData: (String, Int, String?) -> Unit

    private var subscriptionTimeEnds: Long = 0
    private lateinit var onBuySubscription: () -> Unit
    private lateinit var onLogout: () -> Unit

    private var currentAge = 0
    private var currentName: String? = null
    private var currentAvatar: String? = null
    private var currentCredit : Long = 0
    private var avatarsList: MutableList<AvatarsModel> = arrayListOf()

    fun setValues(
        currentName: String?,
        currentAge: Int = 0,
        currentAvatar: String? = null,
        currentCredit : Long = 0,
        onNewData: (String, Int, String?) -> Unit,
        subscriptionTimeEnds: Long,
        onBuySubscription: () -> Unit,
        onLogout: () -> Unit,
    ): EditProfileDialog {
        this.currentName = currentName
        this.currentAge = currentAge
        this.currentAvatar = currentAvatar
        this.currentCredit = currentCredit
        this.onNewData = onNewData
        this.subscriptionTimeEnds = subscriptionTimeEnds
        this.onBuySubscription = onBuySubscription
        this.onLogout = onLogout
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_edit_profile, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        walletCredit.text = currentCredit.toString()
        // set current name and avatar
        if (!TextUtils.isEmpty(currentName))
            edtUsername.setText(currentName)
        userAvatar.loadAvatar(currentAvatar)

        if (subscriptionTimeEnds > 0) {
            subscriptionStatus.text = timeLeft(
                (subscriptionTimeEnds - System.currentTimeMillis()) / 1000
            )
            btnBuySubscription.gone()
        } else {
            subscriptionStatus.text = getString(R.string.dialog_update_profile_no_subscription)
            btnBuySubscription.show()
        }

        btnBuySubscription.setVidzyClickListener { onBuySubscription() }

        // set age range list
        initAgeRange()
        // set avatars list
        initAvatarsList()

        dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
            } catch (e: Exception) {
            }
        }, 500)

        //click listeners
        btnUpdateProfile.setVidzyClickListener {
            onNewData(edtUsername.text.toString(), currentAge, currentAvatar)
        }

        btnLogout.setVidzyClickListener {
            onLogout()
            dismiss()
        }

        btnCloseDialog.setVidzyClickListener {
            dismiss()
        }
    }

    /**
     * Avatars List
     */
    fun setAvatars(avatars: MutableList<AvatarsModel>) {
        stopAvatarLoading()
        if (!avatars.isNullOrEmpty()) {
            avatarsList = avatars
            avatarsPager?.adapter?.let {
                (it as AvatarPagerAdapter).addAll(avatarsList)
                initTabPager()
            }
            avatarsPagerBg?.unFade()
        }
    }

    private fun initAvatarsList() {
        val avatarPagerAdapter =
            AvatarPagerAdapter(avatarsList, currentAvatar, getGridNumColumns()) { selectedAvatar ->
                currentAvatar = selectedAvatar
                userAvatar.loadAvatar(selectedAvatar)
                avatarsPager?.adapter?.let {
                    (it as AvatarPagerAdapter).setCurrentAvatar(selectedAvatar)
                    it.notifyDataSetChanged()
                }
            }
        avatarsPager.adapter = avatarPagerAdapter
        initTabPager()
        avatarsPagerBg?.unFade()
        startAvatarLoading()
    }

    private fun initTabPager() {
        TabLayoutMediator(avatarPagerTabLayout, avatarsPager) { tab, position ->
            val tabView = LayoutInflater.from(activity).inflate(R.layout.row_avatar_pager_tab, null)
            try {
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
            } catch (e: Exception) {
            }
            tab.customView = tabView
        }.attach()

        val pagerScrollCallback = object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                try {
                    for (index in 0 until avatarPagerTabLayout.tabCount) {
                        if (index == position) {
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
        val ageRangeAdapter = AgeRangeAdapter(resources.getIntArray(R.array.ages).toMutableList()) { newAge ->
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

        rightArrow.setOnClickListener {
            val linearLayoutManager = (ageRangeList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findLastCompletelyVisibleItemPosition() < ageRangeAdapter.itemCount - 1) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findLastCompletelyVisibleItemPosition() + 1)
            }
        }
        leftArrow.setOnClickListener {
            val linearLayoutManager = (ageRangeList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findFirstCompletelyVisibleItemPosition() > 0) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findFirstCompletelyVisibleItemPosition() - 1)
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

}

