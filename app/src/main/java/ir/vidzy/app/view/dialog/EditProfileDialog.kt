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
import ir.vidzy.app.databinding.RowAgeRangeBinding
import ir.vidzy.app.model.AvatarsModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.BaseRecyclerAdapter
import kotlinx.android.synthetic.main.dialog_edit_profile.*
import kotlinx.android.synthetic.main.row_avatar_item.view.*
import kotlinx.android.synthetic.main.row_avatar_item.view.avatar
import kotlinx.android.synthetic.main.row_avatar_list.view.*
import kotlinx.android.synthetic.main.row_avatar_pager_tab.view.*


class EditProfileDialog : BaseDialog() {

    private lateinit var onNewData: (String, Int, String?) -> Unit
    private var currentAge = 0
    private var currentName: String? = null
    private var currentAvatar: String? = null
    private var avatarPagerAdapter: AvatarPagerAdapter? = null
    private var avatarsList: MutableList<AvatarsModel> = arrayListOf()

    private val ageRange = mutableListOf(5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18)

    fun setValues(
        currentName: String,
        currentAge: Int = 0,
        currentAvatar: String? = null,
        onNewData: (String, Int, String?) -> Unit
    ): EditProfileDialog {
        this.currentName = currentName
        this.currentAge = currentAge
        this.currentAvatar = currentAvatar
        this.onNewData = onNewData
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
        btnUpdateProfile.setOnClickListener {
            onNewData(edtUsername.text.toString(), currentAge, currentAvatar)
        }

        btnCloseDialog.setOnClickListener {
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
        avatarPagerAdapter = AvatarPagerAdapter(avatarsList) { selectedAvatar ->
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
            return when (it.getDeviceSizeCategory()) {
                DeviceSize.TABLET -> 5
                DeviceSize.PHONE_SMALL -> 3
                else -> 4
            }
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

    private var selectedAvatarTabPosition = -1
    private var selectedAvatarListPosition = -1

    // Avatar PagerAdapter
    inner class AvatarPagerAdapter(
        objects: MutableList<AvatarsModel>,
        val onClick: (String) -> Unit
    ) :
        BaseRecyclerAdapter<AvatarsModel, AvatarPagerAdapter.AvatarPagerViewHolder>(objects) {

        private lateinit var inflater: LayoutInflater


        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvatarPagerViewHolder {
            if (!::inflater.isInitialized) {
                inflater = LayoutInflater.from(parent.context)
            }

            return AvatarPagerViewHolder(inflater.inflate(R.layout.row_avatar_list, parent, false))
        }

        override fun onBindViewHolder(holder: AvatarPagerViewHolder, position: Int) {
            holder.bind(getItem(position), position)
        }

        inner class AvatarPagerViewHolder(private val view: View) : RecyclerView.ViewHolder(view) {
            fun bind(avatarsModel: AvatarsModel, position: Int) {
                view.avatarList.layoutManager = GridLayoutManager(view.context, getGridNumColumns())
                view.avatarList.itemAnimator = DefaultItemAnimator()
                view.avatarList.setHasFixedSize(true)
                val adapter = AvatarsAdapter(position, avatarsModel.categoryAvatars, onClick)
                view.avatarList.adapter = adapter
                currentAvatar?.let { adapter.setCurrentAvatar(it) }
            }
        }
    }

    inner class AvatarsAdapter(private val tabIndex : Int, objects: MutableList<String>, val onClick: (String) -> Unit) :
        BaseRecyclerAdapter<String, AvatarsAdapter.AvatarViewHolder>(objects) {

        private lateinit var inflater: LayoutInflater

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvatarViewHolder {
            if (!::inflater.isInitialized) {
                inflater = LayoutInflater.from(parent.context)
            }

            return AvatarViewHolder(inflater.inflate(R.layout.row_avatar_item, parent, false))
        }

        override fun onBindViewHolder(holder: AvatarViewHolder, position: Int) {
            holder.bind(getItem(position), position)
        }

        inner class AvatarViewHolder(private val view: View) :
            RecyclerView.ViewHolder(view) {

            fun bind(avatar: String, position: Int) {

                view.avatar.loadCircleImage(avatar)

                if (tabIndex == selectedAvatarTabPosition && position == selectedAvatarListPosition)
                    view.selectedAvatar.show()
                else
                    view.selectedAvatar.gone()

                view.avatarParent.setOnClickListener {
                    changeSelectedPosition(position)
                    onClick(avatar)
                }
            }
        }

        fun setCurrentAvatar(currentAvatar: String): Int {
            val currentIndex = findCurrentAvatarPosition(currentAvatar)
            changeSelectedPosition(currentIndex)
            return currentIndex
        }

        private fun findCurrentAvatarPosition(currentAvatar: String): Int {
            allItems.forEachIndexed { index, avatar ->
                if (avatar == currentAvatar)
                    return index
            }
            return -1
        }

        private fun changeSelectedPosition(newPosition: Int) {
            val lastSelected = selectedAvatarListPosition
            selectedAvatarListPosition = newPosition
            selectedAvatarTabPosition = tabIndex

            notifyItemChanged(lastSelected)
            notifyItemChanged(selectedAvatarListPosition)
        }

    }


    /**
     * Age range
     */
    private fun initAgeRange() {
        ageRangeList.layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        ageRangeList.itemAnimator = null
        val ageRangeAdapter = AgeRangeAdapter(ageRange) { newAge ->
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

    // Age Range Adapter
    inner class AgeRangeAdapter(objects: MutableList<Int>, val onClick: (Int) -> Unit) :
        BaseRecyclerAdapter<Int, AgeRangeAdapter.AgeRangeViewHolder>(objects) {

        private lateinit var inflater: LayoutInflater
        private var selectedPosition = -1

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AgeRangeViewHolder {
            if (!::inflater.isInitialized) {
                inflater = LayoutInflater.from(parent.context)
            }

            return AgeRangeViewHolder(RowAgeRangeBinding.inflate(inflater, parent, false))
        }

        override fun onBindViewHolder(holder: AgeRangeViewHolder, position: Int) {
            holder.bind(getItem(position), position)
        }

        inner class AgeRangeViewHolder(private val binding: RowAgeRangeBinding) :
            RecyclerView.ViewHolder(binding.root) {

            fun bind(age: Int, position: Int) {
                binding.age = age
                binding.executePendingBindings()

                if (position == selectedPosition)
                    binding.txtAge.setBackgroundResource(R.drawable.bg_edit_profile_age_selected)
                else
                    binding.txtAge.setBackgroundResource(R.drawable.bg_edit_profile_age)

                binding.txtAge.setOnClickListener {
                    changeSelectedPosition(position)
                    onClick(age)
                }
            }
        }

        fun setCurrentAge(currentAge: Int): Int {
            val currentIndex = findCurrentAgePosition(currentAge)
            changeSelectedPosition(currentIndex)
            return currentIndex
        }

        private fun findCurrentAgePosition(currentAge: Int): Int {
            allItems.forEachIndexed { index, age ->
                if (age == currentAge)
                    return index
            }
            return -1
        }

        private fun changeSelectedPosition(newPosition: Int) {
            val lastSelected = selectedPosition
            selectedPosition = newPosition

            notifyItemChanged(lastSelected)
            notifyItemChanged(selectedPosition)
        }

    }

}

