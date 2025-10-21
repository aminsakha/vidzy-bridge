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
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryListBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.adapter.GridStoryListAdapter
import ir.kidzyland.story.view.adapter.SubCategoryAdapter
import ir.kidzyland.story.view.utils.EndlessRecyclerViewScrollListener
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.changeState
import ir.kidzyland.story.view.utils.extension.getListsGridSize
import ir.kidzyland.story.view.utils.extension.getParcelableCompat
import ir.kidzyland.story.view.utils.extension.gone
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
        private const val EXTRA_TAG_TREE_MODEL = "extra_tag_tree_model"
        private const val EXTRA_TAG_TREE_CODE = "extra_tag_tree_code"

        fun showList(context: Context, category: TagTreeModel) {
            context.let {
                val intent = Intent(context, StoryListActivity::class.java)
                intent.putExtra(EXTRA_TAG_TREE_MODEL, category)
                it.startActivity(intent)
            }
        }

        fun showList(
            context: Context,
            tagTreeCode: String,
        ) {
            context.let {
                val intent = Intent(context, StoryListActivity::class.java)
                intent.putExtra(EXTRA_TAG_TREE_CODE, tagTreeCode)
                it.startActivity(intent)
            }
        }
    }

    private lateinit var binding: ActivityStoryListBinding
    private val viewModel: StoryListViewModel by viewModels()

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
                    showHomeActivity()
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

        viewModel.updateNightMode()
    }

    private fun loadData() {
        if (!viewModel.isStoriesLoaded()) {
            viewModel.selectedTagTreeCode.let {
                viewModel.loadStories()
            }
        }
    }

    private fun initViews() {
        initStoryList()
        setupBlurView()

        binding.btnBack.setStoryClickListener {
            showHomeActivity()
        }

        binding.btnSearch.setStoryClickListener {
            viewModel.sendSearchFromCategoryEvent()
            SearchActivity.showSearch(this@StoryListActivity)
        }
    }

    private fun initCategory(tagTreeModel: TagTreeModel) = with(binding) {

        if (tagTreeModel.children.isNullOrEmpty()) {
            subTagsList.gone()
            tagTreeModel.id.let { viewModel.getStories(it) }
            return@with
        }

        initSubCategoryList(tagTreeModel.children)
        subTagsList.adapter?.let {
            (it as SubCategoryAdapter).selectSubTag(0)
            val subTagTreeModel = tagTreeModel.children[0]
            viewModel.getStories(subTagTreeModel.id)
            viewModel.sendSelectSubCategoryEvent(subTagTreeModel.name ?: "")
        }
    }

    private fun initSubCategoryList(subTags: List<TagTreeModel>) {
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, true)
        binding.apply {
            subTagsList.layoutManager = layoutManager
            subTagsList.itemAnimator = DefaultItemAnimator()
            subTagsList.setHasFixedSize(true)
            subTagsList.adapter =
                SubCategoryAdapter(subTags.toMutableList(), onClick = { subCategory ->
                    viewModel.getStories(subCategory.id)
                    viewModel.sendSelectSubCategoryEvent(subCategory.name ?: "")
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
                        storyStationType = EventManager.StoryStationType.FROM_LIST_ACTIVITY
                    )
                })

            storyList.addOnScrollListener(object :
                EndlessRecyclerViewScrollListener(layoutManager) {
                override fun onLoadMore() {
                    viewModel.loadStories()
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
            binding.loading.changeState(isLoading)
        }

        viewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
                binding.bgList.setImageResource(R.drawable.bg_list_page_liberary_night)
                binding.bgStoryCategories.setImageResource(R.drawable.bg_rectangle_night)
            } else {
                binding.bgList.setImageResource(R.drawable.bg_list_page_liberary_day)
                binding.bgStoryCategories.setImageResource(R.drawable.bg_rectangle)
            }
        }

        viewModel.storiesUpdated.observe(this) { stories ->
            binding.storyList.show()
            binding.storyList.adapter?.let {
                (it as GridStoryListAdapter).addAll(stories)
            }
        }

        viewModel.clearAdapter.observe(this) {
            if (it) {
                binding.storyList.adapter?.let {
                    (it as GridStoryListAdapter).clear()
                }
            }
        }

        viewModel.tagTreeModel.observe(this) { category ->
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

    private fun showInternetError() {
        binding.storyListNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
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
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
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
        intent?.extras?.let { extras ->
            when {
                extras.containsKey(EXTRA_TAG_TREE_MODEL) -> {
                    val tagTreeModel = intent?.getParcelableCompat<TagTreeModel>(EXTRA_TAG_TREE_MODEL)
                    tagTreeModel?.let {
                        viewModel.tagTreeModel.value = it
                        viewModel.selectedTagTreeCode = it.id
                    }
                }

                extras.containsKey(EXTRA_TAG_TREE_CODE) -> {
                    viewModel.getStories(extras.getString(EXTRA_TAG_TREE_CODE)?.toLong() ?: 0)
                }

                else -> {}
            }
        }
    }

}
