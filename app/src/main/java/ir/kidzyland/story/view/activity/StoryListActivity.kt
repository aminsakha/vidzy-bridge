package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import androidx.activity.viewModels
import androidx.core.net.toUri
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryListBinding
import ir.kidzyland.story.model.CollectionModel
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.TagModel
import ir.kidzyland.story.view.adapter.CategoryAdapter
import ir.kidzyland.story.view.adapter.CollectionAdapter
import ir.kidzyland.story.view.adapter.GridStoryListAdapter
import ir.kidzyland.story.view.adapter.SubCategoryAdapter
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_EDIT_PROFILE
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_FAV_LIST
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY_DETAILS
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_STORY_LIST
import ir.kidzyland.story.view.utils.EndlessRecyclerViewScrollListener
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.StoryListViewModel
import kotlinx.android.synthetic.main.activity_story_list.*
import kotlin.math.roundToInt

@AndroidEntryPoint
class StoryListActivity : BaseActivity() {

    companion object {

        private const val DEEPLINK_DOMAIN = "kidzy.land"
        fun showList(context: Context) {
            context.startActivity(Intent(context, StoryListActivity::class.java))
        }
    }

    private lateinit var binding: ActivityStoryListBinding
    private val viewModel: StoryListViewModel by viewModels()
    private var collections: List<CollectionModel> = arrayListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
    }

    override fun onResume() {
        super.onResume()
        if (!viewModel.isCategoriesLoaded())
            viewModel.getAllTags()
        if (!viewModel.isCollectionLoaded())
            viewModel.getAllCollections()
        //viewModel.isMute.value = MusicManager.getInstance().isMute
        // viewModel.getProfile()
    }

    private fun loadData() {
        if (!viewModel.isCategoriesLoaded())
            viewModel.getAllTags()
        if (!viewModel.isStoriesLoaded() && !TextUtils.isEmpty(viewModel.selectedCategory))
            viewModel.selectNewCategories(viewModel.selectedCategory)
        if (!viewModel.isSlidersLoaded())
            viewModel.getSliders()
    }

    private fun initViews() {
        initCategoryList()
        initStoryList()
        setupBlurView()

        val width =
            resources.displayMetrics.widthPixels - 2 * resources.getDimension(R.dimen.single_slider_margin)
        val params = slider.layoutParams
        params.height = (width.roundToInt() / 2.70).roundToInt()
        slider.layoutParams = params

        slider.setOnPageChanged {

        }

        binding.slider.setItemClickListener { _, _, index, _ ->
            handleSliderAction(index)
        }
        binding.slider.setOnViewPagerClicked {
            //nothing
        }

        btnBack.setStoryClickListener {
            showMainActivity()
        }

        btnSearch.setStoryClickListener {
            SearchActivity.showSearch(this@StoryListActivity)
        }

        /*btnHome.setStoryClickListener {
            showMainActivity()
        }

        btnScrollDown.setStoryClickListener {
            storyList.smoothScrollToPosition(
                (storyList.layoutManager as GridLayoutManager).findLastVisibleItemPosition() + 1
            )
        }

        // toggle bg song
        playMute.setStoryClickListener {
            viewModel.toggleMainIntro()
        }

        btnProfileParent.setStoryClickListener {
            showLoginActivity(true, notLoginText = getString(R.string.error_not_login_profile))
        }

        userAvatarParent.setStoryClickListener {
            ProfileActivity.showProfile(this@StoryListActivity)
        }*/
    }

    private fun initCategoryList() {
        binding.apply {
            val layoutManager =
                LinearLayoutManager(this@StoryListActivity, LinearLayoutManager.HORIZONTAL, false)
            categoriesList.layoutManager = layoutManager
            categoriesList.adapter =
                CategoryAdapter(arrayListOf(), onClick = { category ->

                    if (category.code.toString() == BuildConfig.LIST_SERIES_CAT_ID) {
                        if (collections.isNotEmpty()) {
                            initCollectionList(collections)
                            subTagsList.adapter.let {
                                (it as CollectionAdapter).selectSubTag(0)
                                collections[0].entityId.let { entityId ->
                                    viewModel.selectNewCategories(
                                        categoryName = category.displayName!!,
                                        collectionId = entityId
                                    )
                                }
                            }
                        } else {
                            //TODO it should be handle in a correct way
                            // you will fetch collection again
                            Toaster.error(
                                context = applicationContext,
                                getString(R.string.error_no_story_found_for_this_category) // TODO bad error message
                            )
                            binding.storyList.hide()
                            binding.slider.hide()
                        }
                    } else if (!category.children.isNullOrEmpty()) {
                        initSubCategoryList(category.children)
                        subTagsList.adapter?.let {
                            (it as SubCategoryAdapter).selectSubTag(0)
                            category.children[0].name?.let { childName ->
                                viewModel.selectNewCategories(
                                    childName
                                )
                            }
                        }
                    } else {
                        subTagsList.gone()
                        category.name?.let { viewModel.selectNewCategories(it, category) }
                    }
                })
        }
    }

    private fun initSubCategoryList(subTags: List<TagModel>) {
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, true)
        binding.apply {
            subTagsList.layoutManager = layoutManager
            subTagsList.itemAnimator = DefaultItemAnimator()
            subTagsList.setHasFixedSize(true)
            subTagsList.adapter =
                SubCategoryAdapter(subTags.toMutableList(), onClick = { category ->
                    category.name?.let { viewModel.selectNewCategories(it) }
                })
            subTagsList.show()
            YoYo.with(Techniques.SlideInDown).duration(300).playOn(subTagsList)
        }
    }

    private fun initCollectionList(collections: List<CollectionModel>) {
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, true)
        binding.apply {
            subTagsList.layoutManager = layoutManager
            subTagsList.itemAnimator = DefaultItemAnimator()
            subTagsList.setHasFixedSize(true)
            subTagsList.adapter =
                CollectionAdapter(collections.toMutableList(), onClick = { collection ->
                    collection.let {
                        viewModel.selectNewCategories(
                            it.persianName ?: "",
                            null,
                            collectionId = it.entityId
                        )
                    }
                })
            subTagsList.show()
            YoYo.with(Techniques.SlideInDown).duration(300).playOn(subTagsList)
        }
    }

    private fun initStoryList() {
        // story list
        val rowCount = 5
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        layoutManager.reverseLayout = true

        binding.apply {

            storyList.layoutManager = layoutManager
            storyList.itemAnimator = DefaultItemAnimator()
            storyList.setHasFixedSize(true)
            val itemWidth =
                (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
                    R.dimen.margin_padding_small
                ) - 2 * resources.getDimensionPixelOffset(
                    R.dimen.margin_padding_xNormal
                )) / rowCount
            storyList.adapter =
                GridStoryListAdapter(itemWidth, arrayListOf(), onClick = { story ->
                    //viewModel.sendClickOnStory(story.title)
                    StoryDetailsActivity.showStory(
                        this@StoryListActivity,
                        story.entityId
                    )
                })

            storyList.addOnScrollListener(object :
                EndlessRecyclerViewScrollListener(layoutManager) {
                override fun onLoadMore() {
                    viewModel.getStoriesByCategory()
                }
            })

        }
    }

    private fun setupBlurView() {
        listPageBlurView.setupWith(rootParent)
            .setBlurAlgorithm(RenderScriptBlur(this))
            .setBlurRadius(0.5f)
            .setBlurAutoUpdate(true)
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            hideNoData()
            if (isLoading && viewModel.showLoading)
                showLoading()
            else
                hideLoading()
        }

        viewModel.storiesUpdated.observe(this) { stories ->
            if (viewModel.isFirstPage()) {
                binding.slider.gone()
                binding.storyList.show()
            }
            binding.storyList.adapter?.let {
                (it as GridStoryListAdapter).addAll(stories)
            }
        }

        viewModel.collections.observe(this) { collections ->
            if (!collections.isNullOrEmpty()) {
                this.collections = collections
            }
        }

        viewModel.clearAdapter.observe(this) {
            if (it)
                binding.storyList.adapter?.let {
                    (it as GridStoryListAdapter).clear()
                }
        }

        viewModel.categories.observe(this) { categories ->
            binding.categoriesList.adapter?.let {
                (it as CategoryAdapter).addAll(categories)
            }
        }

        viewModel.sliders.observe(this) { sliders ->
            binding.storyList.hide()
            binding.slider.show()
            binding.slider.removeAllViews()
            binding.slider.addSlides(sliders.map { bannerModel ->
                Slide(createImageUrlFromHash(bannerModel.image))
            })
            YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                .playOn(binding.slider)
            binding.slider.unFade()
        }


        viewModel.storyListEmptyStateCause.observe(this) { state ->
            if (!viewModel.isStoriesLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError()
                    EmptyStateCause.Data -> Toaster.error(
                        this,
                        getString(R.string.error_no_story_found_for_this_category)
                    )
                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError()
                }
            else
                hideNoData()
        }


        /*viewModel.profileUpdated.observe(this) { user ->
            binding.userAvatar.loadAvatar(user.avatar)
            if (viewModel.isLoggedIn()) {
                binding.btnProfileParent.visibility = View.INVISIBLE
                binding.userAvatarParent.show()
            } else {
                binding.userAvatarParent.visibility = View.INVISIBLE
                binding.btnProfileParent.show()
            }
        }*/

        /* viewModel.notLoggedIn.observe(this) { notLoggedIn ->
             if (notLoggedIn) {
                 binding.userAvatarParent.visibility = View.INVISIBLE
                 binding.btnProfileParent.show()
             } else {
                 binding.btnProfileParent.visibility = View.INVISIBLE
                 binding.userAvatarParent.show()
             }
         }*/

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

/*        viewModel.noVideosFound.observe(this) {
            if (it) {
                binding.storyListNoData.unFade()
            } else {
                binding.storyListNoData.fade()
            }
        }*/

        /*viewModel.isMute.observe(this) { isMute ->
            changeStateOfBgSongImage(isMute)
        }*/

    }

    private fun hideLoading() {
        binding.loading.stop()
    }

/*private fun changeStateOfBgSongImage(isMute: Boolean) {
    if (isMute)
        binding.playMute.setIcon(R.drawable.ic_mute_music)
    else
        binding.playMute.setIcon(R.drawable.ic_play_music)
}*/

    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        when {
            link.contains(ACTION_OPEN_STORY, ignoreCase = true) -> {
                dataUri?.lastPathSegment?.let {
                    try {
                        SingleStoryActivity.playStory(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }
            link.contains(ACTION_OPEN_STORY_DETAILS, ignoreCase = true) -> {
                dataUri?.lastPathSegment?.let {
                    try {
                        StoryDetailsActivity.showStory(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }
            link.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
                if (viewModel.isLoggedIn())
                    ProfileActivity.showProfile(this)
                else
                    showLoginActivity(
                        true,
                        notLoginText = getString(R.string.error_not_login_profile)
                    )
            }
            link.contains(ACTION_FAV_LIST, ignoreCase = true) -> {
                FavouritesActivity.showFaves(this)
            }

            link.contains(ACTION_STORY_LIST, ignoreCase = true) -> {

                dataUri?.let {
                    dataUri.getQueryParameter("tagTreeCode")?.let { tagTreeCode ->
                        doSliderAction(
                            tagTreeCode,
                            dataUri.getQueryParameter("tagModelName"),
                            dataUri.getQueryParameter("collectionId")
                        )
                    }
                }
            }
        }
    }

    private fun handleSliderAction(index: Int) {
        var banner = viewModel.getSelectedSlider(slider.getCurrentPosition())

        banner?.link =
            "sandbox.kidzy.land/deeplink?schema=parandeh&/list/&tagTreeCode=63cb7a4125367&tagModelName=&collectionId=98654"
//            "sandbox.kidzy.land/deeplink?schema=parandeh&/list/&tagTreeCode=639d6eddeda05&tagModelName=&collectionId="
//            "sandbox.kidzy.land/deeplink?schema=parandeh&/list/&tagTreeCode=639d6eddeda05&tagModelName=آرش&collectionId="
//            "sandbox.kidzy.land/deeplink?schema=parandeh&/list/&tagTreeCode=63cb7922f1ed6&tagModelName=&collectionId="

        if (!banner?.link.isNullOrEmpty()) {
            if (banner?.link?.contains(DEEPLINK_DOMAIN) == true) {
                handleDeepLink(banner.link!!, banner.link!!.toUri())
            } else {
                banner?.link?.let { openUrlInBrowser(it) }
            }
        } else if (!banner?.productIds.isNullOrEmpty()) {
            showLoading()
            banner?.productIds?.first()?.toLong()?.let {
                StoryDetailsActivity.showStory(this, it)
            }.also {
                hideLoading()
            }
        }

//       val tagTreeModelList = viewModel.categories.value
//        categoriesList.adapter.let {
//            collections
//        }

//        Log.d("Bee", viewModel.selectedCategory)
//
//        viewModel.selectedCategory = "جدیدها"
//        loadData()
////        viewModel.selectNewCategories("پرنده")
//        Log.d("Bee", viewModel.selectedCategory)


//        categoriesList.findViewHolderForLayoutPosition(2)?.itemView?.performClick()
//        doSliderAction("63cb7a4125367", null, 98654)
    }

    private fun doSliderAction(tagTreeCode: String, tagModelName: String?, collectionId: String?) {

        if (viewModel.categories.value!!.isNotEmpty()) {

            for (category in viewModel.categories.value!!) {

                if (tagTreeCode == category.code) {
                    viewModel.categories.value!![0].selected = false
                    categoriesList.adapter?.notifyItemChanged(0)

                    category.selected = true
                    categoriesList.scrollToPosition(category.order!!.toInt())
                    categoriesList.adapter?.notifyItemChanged(category.order.toInt())


                    if (tagTreeCode == BuildConfig.LIST_SERIES_CAT_ID) {
                        if (collections.isNotEmpty()) {

                            var selectedPosition = 0
                            for (collection in collections) {
                                if (collectionId?.toInt() == collection.entityId.toInt()) {
                                    try {
                                        selectedPosition = collections.indexOf(collection)
                                        break
                                    } catch (_: java.lang.Exception) {
                                    }
                                }
                            }

                            initCollectionList(collections)
                            subTagsList.adapter.let {
                                (it as CollectionAdapter).selectSubTag(selectedPosition)
                                collections[selectedPosition].entityId.let { entityId ->
                                    viewModel.selectNewCategories(
                                        categoryName = category.displayName!!,
                                        collectionId = entityId
                                    )
                                }
                                subTagsList.scrollToPosition(selectedPosition)
                            }

                        } else {
                            //TODO it should be handle in a correct way
                            // you will fetch collection again
                            Toaster.error(
                                context = applicationContext,
                                getString(R.string.error_no_story_found_for_this_category) // TODO bad error message
                            )
                            binding.storyList.hide()
                            binding.slider.hide()
                        }
                    } else if (tagModelName == null && category.children?.isEmpty() == true) {
                        viewModel.selectNewCategories(category.displayName!!, category)

                    } else if (category.children?.isEmpty() == false) {
                        var selectedPosition = 0
                        for (tagModel in category.children) {
                            if (tagModel.name == tagModelName) try {
                                selectedPosition = category.children.indexOf(tagModel)
                                break
                            } catch (_: java.lang.Exception) {
                            }
                        }

                        initSubCategoryList(category.children)
                        subTagsList.adapter?.let {
                            (it as SubCategoryAdapter).selectSubTag(selectedPosition)
                            category.children[selectedPosition].name?.let { childName ->
                                viewModel.selectNewCategories(
                                    childName
                                )
                            }
                        }
                        viewModel.selectNewCategories(
                            category.children[selectedPosition].name!!,
                            category
                        )
                        subTagsList.scrollToPosition(selectedPosition)
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.loading.start()
    }

    private fun showInternetError() {

        binding.storyListNoData.setData(
            R.drawable.bg_error,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network_try_again,
            R.string.retry
        ) {
            hideNoData()
            loadData()
        }
        binding.storyListNoData.show()
        viewModel.noDataIsNotVisible = true
    }

    private fun showServerError() {
        binding.storyListNoData.setData(
            R.drawable.bg_error,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            hideNoData()
            loadData()
        }
        binding.storyListNoData.show()
        viewModel.noDataIsNotVisible = true
    }

    private fun hideNoData() {
        binding.storyListNoData.gone()
        viewModel.noDataIsNotVisible = false
    }

    override fun onBackPressed() {
        showMainActivity()
    }
}