package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.material.tabs.TabLayoutMediator
import ir.vidzy.app.R
import ir.vidzy.app.model.AvatarsModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.AgeRangeAdapter
import ir.vidzy.app.view.adapter.AvatarPagerAdapter
import ir.vidzy.app.view.adapter.AvatarsGridAdapter
import ir.vidzy.app.view.adapter.BaseRecyclerAdapter
import kotlinx.android.synthetic.main.dialog_edit_profile.*
import kotlinx.android.synthetic.main.row_avatar_item.view.avatar
import kotlinx.android.synthetic.main.row_avatar_list.view.*
import kotlinx.android.synthetic.main.row_avatar_pager_tab.view.*


class EditProfileDialog : BaseDialog() {

    private lateinit var onNewData: (String, Int, String?) -> Unit

    private var subscriptionLeft: String? = null
    private lateinit var onBuySubscription: () -> Unit
    private lateinit var onLogout: () -> Unit

    private var currentAge = 0
    private var currentName: String? = null
    private var currentAvatar: String? = null
    private var avatarPagerAdapter: AvatarPagerAdapter? = null
    private var avatarsList: MutableList<AvatarsModel> = arrayListOf()

    fun setValues(
        currentName: String?,
        currentAge: Int = 0,
        currentAvatar: String? = null,
        onNewData: (String, Int, String?) -> Unit,
        subscriptionLeft: String? = null,
        onBuySubscription: () -> Unit,
        onLogout: () -> Unit,
    ): EditProfileDialog {
        this.currentName = currentName
        this.currentAge = currentAge
        this.currentAvatar = currentAvatar
        this.onNewData = onNewData
        this.subscriptionLeft = subscriptionLeft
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

        // set current name and avatar
        if (!TextUtils.isEmpty(currentName))
            edtUsername.setText(currentName)
        userAvatar.loadAvatar(currentAvatar)

        if (!TextUtils.isEmpty(subscriptionLeft)) {
            subscriptionStatus.text = getString(R.string.dialog_update_profile_subscription_days_left, subscriptionLeft)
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
            avatarPagerAdapter?.addAll(avatarsList)
            avatarPagerAdapter?.notifyDataSetChanged()
        }
    }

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
            tabView.avatarTabParent.setVidzyClickListener {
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

