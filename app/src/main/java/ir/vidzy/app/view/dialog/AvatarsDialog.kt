package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager2.widget.ViewPager2
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.material.tabs.TabLayoutMediator
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.model.AvatarsModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.AvatarPagerAdapter
import kotlinx.android.synthetic.main.dialog_avatars.*
import kotlinx.android.synthetic.main.fragment_login_enter_data.avatarsLoading
import kotlinx.android.synthetic.main.row_avatar_item.view.avatar
import kotlinx.android.synthetic.main.row_avatar_pager_tab.view.*


class AvatarsDialog : BaseDialog() {

    private lateinit var onNewAvatar: (String?) -> Unit


    private var currentAvatar: String? = null
    private var avatarsList: MutableList<AvatarsModel> = arrayListOf()

    fun setValues(
        currentAvatar: String? = null,
        onNewAvatar: (String?) -> Unit
    ): AvatarsDialog {
        this.currentAvatar = currentAvatar
        this.onNewAvatar = onNewAvatar
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_avatars, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userAvatar.loadAvatar(currentAvatar)

        // set avatars list
        initAvatarsList()

        try {
            dialogParent.postDelayed({
                try {
                    YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
                } catch (e: Exception) {
                    Logger.e(e)
                }
            }, 500)
        } catch (e: Exception) {
            Logger.e(e)
        }

        btnUpdateProfile.setVidzyClickListener {
            onNewAvatar(currentAvatar)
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
                avatarsPager.show()
            }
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
        if (!avatarsList.isNullOrEmpty())
            avatarsPager.show()

        startAvatarLoading()
    }

    private fun initTabPager() {
        TabLayoutMediator(avatarPagerTabLayout, avatarsPager) { tab, position ->
            val tabView = LayoutInflater.from(activity).inflate(R.layout.row_avatar_pager_tab, null)
            try {
                tabView.avatar.loadCircleImage(avatarsList[position].categoryIcon)
/*                if (position == avatarsPager.currentItem)
                    tabView.selectedTab.unFade()
                else
                    tabView.selectedTab.fade()*/
                tabView.avatarTabParent.setOnClickListener {
                    avatarsPager.setCurrentItem(
                        position,
                        false
                    )
                }
            } catch (e: Exception) {
                Logger.e(e)
            }
            tab.customView = tabView
        }.attach()

        val pagerScrollCallback = object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                try {
                    for (index in 0 until avatarPagerTabLayout.tabCount) {
/*                        if (index == position) {
                            (avatarPagerTabLayout.getTabAt(index)?.customView as ViewGroup).selectedTab.unFade()
                        } else {
                            (avatarPagerTabLayout.getTabAt(index)?.customView as ViewGroup).selectedTab.fade()
                        }*/
                    }
                } catch (e: Exception) {
                    Logger.e(e)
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
            Logger.e(e)
        }
    }


}

