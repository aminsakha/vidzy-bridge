package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryListBinding
import ir.kidzyland.story.model.CollectionModel
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.TagModel
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.adapter.CollectionAdapter
import ir.kidzyland.story.view.adapter.GridStoryListAdapter
import ir.kidzyland.story.view.adapter.SubCategoryAdapter
import ir.kidzyland.story.view.utils.EndlessRecyclerViewScrollListener
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.getListsGridSize
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForList
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.StoryListViewModel

@AndroidEntryPoint
class StoryListActivity : BaseActivity() {
    override fun activityName(): String = "StoryListActivity"

    companion object {
        private const val EXTRA_CATEGORY = "extra_category"
        private const val EXTRA_TAG_TREE_CODE = "extra_tag_tree_code"
        private const val EXTRA_TAG_TREE_NAME = "extra_tag_tree_name"
        private const val EXTRA_COLLECTION_ID = "extra_collection_Id"

        fun showList(context: Context, category: TagTreeModel) {
            context.let {
                val intent = Intent(context, StoryListActivity::class.java)
                intent.putExtra(EXTRA_CATEGORY, category)
                it.startActivity(intent)
            }
        }

        fun showList(
            context: Context,
            tagTreeCode: String,
            tagModelName: String?,
            collectionId: String?,
        ) {
            context.let {
                val intent = Intent(context, StoryListActivity::class.java)
                intent.putExtra(EXTRA_TAG_TREE_CODE, tagTreeCode)

                tagModelName?.let {
                    intent.putExtra(EXTRA_TAG_TREE_NAME, tagModelName)
                }

                collectionId?.let {
                    try {
                        intent.putExtra(EXTRA_COLLECTION_ID, collectionId.toLong())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                it.startActivity(intent)
            }
        }
    }

    private lateinit var binding: ActivityStoryListBinding
    private val viewModel: StoryListViewModel by viewModels()
    private var collections: List<CollectionModel> = arrayListOf()
    private var selectedCollectionPosition = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()

        handleIntentData()
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    showMainActivity()
                }
            }
        )
    }

    override fun onResume() {
        super.onResume()

        viewModel.isMute.value = MusicManager.getInstance().isMute

        if (applicationContext.isMyServiceRunning(
                MediaPlaybackService::class.java
            )
        ) {
            MusicManager.getInstance().muteMusic()
        }
        viewModel.sendScreenViewEvent(activityName())
    }

    private fun loadData() {
        if (!viewModel.isStoriesLoaded()) {
            viewModel.category.value?.code?.let {
                viewModel.loadStories(viewModel.category.value!!.code)
            }
        }
    }

    private fun initViews() {
        initStoryList()
        setupBlurView()

        binding.btnBack.setStoryClickListener {
            showMainActivity()
        }

        binding.btnSearch.setStoryClickListener {
            viewModel.sendSearchFromCategoryEvent()
            SearchActivity.showSearch(this@StoryListActivity)
        }
    }

    private fun initCategory(category: TagTreeModel) {
        binding.apply {
            viewModel.loading.value = true
            if (category.code.toString() == BuildConfig.LIST_SERIES_CAT_ID) {
                viewModel.getAllCollections()
            } else if (!category.children.isNullOrEmpty()) {
                initSubCategoryList(category.children)
                subTagsList.adapter?.let {
                    (it as SubCategoryAdapter).selectSubTag(0)
                    category.children[0].name?.let { childName ->
                        viewModel.getStories(childName)
                        viewModel.sendSelectSubCategoryEvent(childName)
                    }
                }
            } else {
                subTagsList.gone()
                category.name?.let { viewModel.getStories(it) }
            }
        }
    }

    private fun initSubCategoryList(subTags: List<TagModel>) {
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, true)
        binding.apply {
            subTagsList.layoutManager = layoutManager
            subTagsList.itemAnimator = DefaultItemAnimator()
            subTagsList.setHasFixedSize(true)
            subTagsList.adapter =
                SubCategoryAdapter(subTags.toMutableList(), onClick = { subCategory ->
                    subCategory.name?.let {
                        viewModel.getStories(it)
                        viewModel.sendSelectSubCategoryEvent(it)
                    }
                })
            subTagsList.show()
            YoYo.with(Techniques.FadeIn).duration(300).playOn(subTagsList)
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
                        viewModel.getStories(
                            it.persianName ?: "",
                            collectionId = it.entityId
                        )
                    }
                })
            subTagsList.show()
            YoYo.with(Techniques.FadeIn).duration(300).playOn(subTagsList)
        }
    }

    private fun initStoryList() {
        binding.apply {
            val rowCount = getListsGridSize()
            val layoutManager = RtlGridLayoutManager(this@StoryListActivity, rowCount)
            storyList.layoutManager = layoutManager
            storyList.itemAnimator = DefaultItemAnimator()
            storyList.setHasFixedSize(true)
            val itemWidth =
                (
                        windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
                            R.dimen.margin_padding_small
                        ) - 2 * resources.getDimensionPixelOffset(
                            R.dimen.margin_padding_xxxLarge
                        )
                        ) / rowCount

            storyList.adapter =
                GridStoryListAdapter(itemWidth, arrayListOf(), onClick = { story ->
                    StoryDetailsActivity.showStory(
                        this@StoryListActivity,
                        story.entityId,
                        storyStationType = EventManager.StoryStationType.FROM_LIST_ACTIVITY,
                        viewModel.category.value?.code == BuildConfig.LIST_TAG_SUBMISSION_CAT_ID
                    )
                })

            storyList.addOnScrollListener(object :
                EndlessRecyclerViewScrollListener(layoutManager) {
                override fun onLoadMore() {
                    viewModel.loadStories(
                        viewModel.category.value?.code
                    )
                }
            })
        }
    }

    private fun setupBlurView() {
        binding.listPageBlurView.setupWith(binding.rootParent)
            .setBlurAlgorithm(RenderScriptBlur(this))
            .setBlurRadius(0.5f)
            .setBlurAutoUpdate(true)
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            hideNoData()
            if (isLoading && viewModel.showLoading) {
                showLoading()
            } else {
                hideLoading()
            }
        }

        nightModeViewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
                binding.bgList.setImageResource(R.drawable.bg_list_page_liberary_night)
            } else {
                binding.bgList.setImageResource(R.drawable.bg_list_page_liberary_day)
            }
        }

        viewModel.storiesUpdated.observe(this) { stories ->
            if (viewModel.isFirstPage()) {
                binding.storyList.show()
            }
            binding.storyList.adapter?.let {
                (it as GridStoryListAdapter).addAll(stories)
            }
        }

        viewModel.collections.observe(this) { collections ->
            if (!collections.isNullOrEmpty()) {
                this.collections = collections

                initCollectionList(collections)
                selectCollection(viewModel.category.value!!.displayName.toString())
            }
        }

        viewModel.clearAdapter.observe(this) {
            if (it) {
                binding.storyList.adapter?.let {
                    (it as GridStoryListAdapter).clear()
                }
            }
        }

        viewModel.category.observe(this) { category ->
            binding.title.text = category.name
            category.image?.let {
                binding.categoryImage.loadImageWithRoundedCornersLargeForList(
                    category.image,
                    binding.root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal),
                    R.drawable.ic_all_stories_circle
                )
            }
            binding.categoryImage
            initCategory(category)
        }

        viewModel.categories.observe(this) { categories ->
            if (!categories.isNullOrEmpty()) {
                for (category in categories) {
                    if (category.code == viewModel.categoryCode) {
                        viewModel.selectedCategory = category.name.toString()
                        viewModel.category.value = category
                        break
                    }
                }
            }
        }

        viewModel.storyListEmptyStateCause.observe(this) { state ->
            if (!viewModel.isStoriesLoaded()) {
                when (state) {
                    EmptyStateCause.Internet -> showInternetError()
                    EmptyStateCause.Data -> Toaster.error(
                        this,
                        getString(R.string.error_no_story_found_for_this_category)
                    )

                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError()
                }
            } else {
                hideNoData()
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }
    }

    private fun hideLoading() {
        binding.loading.stop()
    }

    private fun selectCollection(categoryName: String) {
        if (collections.isNotEmpty()) {
            try {
                viewModel.selectedCollectionId?.let { collectionId ->
                    for (collection in collections) {
                        if (collectionId == collection.entityId) {
                            try {
                                selectedCollectionPosition = collections.indexOf(collection)
                                collection.selected = true
                                break
                            } catch (_: java.lang.Exception) {
                            }
                        }
                    }
                }
            } catch (_: java.lang.Exception) {
                selectedCollectionPosition
            }

            binding.subTagsList.adapter.let {
                (it as CollectionAdapter).selectSubTag(selectedCollectionPosition)
                collections[selectedCollectionPosition].entityId.let { entityId ->
                    viewModel.getStories(
                        if (categoryName == "null") "دنباله\u200Cدارامون" else categoryName,
                        collectionId = collections[selectedCollectionPosition].entityId
                    )
                }
                binding.subTagsList.scrollToPosition(selectedCollectionPosition)
            }
        } else {
            Toaster.error(
                context = applicationContext,
                getString(R.string.error_no_collection_found_for_this_category)
            )
            viewModel.getAllCollections()
            binding.storyList.hide()
        }
    }

    private fun showLoading() {
        binding.loading.start()
    }

    private fun showInternetError() {
        binding.storyListNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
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
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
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

    private fun handleIntentData() {
        intent?.extras?.apply {
            if (containsKey(EXTRA_CATEGORY)) {
                viewModel.category.value = getParcelable(EXTRA_CATEGORY)!!
                viewModel.category.value?.let {
                    viewModel.selectedCategory = it.name.toString()
                }
            } else if (containsKey(EXTRA_TAG_TREE_CODE)) {
                viewModel.categoryCode = get(EXTRA_TAG_TREE_CODE)!!.toString()

                if (containsKey(EXTRA_COLLECTION_ID) &&
                    getLong(EXTRA_COLLECTION_ID) > 0
                ) {
                    viewModel.selectedCollectionId = getLong(EXTRA_COLLECTION_ID)
                }

                viewModel.getCategories()
            }
        }
    }
}
