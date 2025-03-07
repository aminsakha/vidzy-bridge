package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.DefaultItemAnimator
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentCampaignListBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.activity.StoryDetailsActivity
import ir.kidzyland.story.view.adapter.GridCampaignStoryListAdapter
import ir.kidzyland.story.view.adapter.GridStoryListAdapter
import ir.kidzyland.story.view.utils.EndlessRecyclerViewScrollListener
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.getListsGridSize

class CampaignListFragment : BaseFragment() {

    private lateinit var binding: FragmentCampaignListBinding

    override fun fragmentTag(): String = " CampaignListFragment"

    private var campaignTitle: MutableLiveData<String> = MutableLiveData()
    private var userStoryDoneCount: MutableLiveData<Int> = MutableLiveData()
    private var userStoryDoneListIds: MutableLiveData<List<Long>> = MutableLiveData()
    private var campaignStories: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    private var onConfirm: (() -> Unit)? = null
    private var onLoadMoreStories: (() -> Unit)? = null

    fun setInitialData(
        campaignTitle: MutableLiveData<String>,
        userStoryDoneCount: MutableLiveData<Int>,
        userStoryDoneListIds: MutableLiveData<List<Long>>,
        campaignStories: MutableLiveData<MutableList<StoryModel>>,
        onConfirm: () -> Unit,
        onLoadMoreStories: () -> Unit,
    ): BaseFragment {
        this.campaignTitle = campaignTitle
        this.userStoryDoneCount = userStoryDoneCount
        this.userStoryDoneListIds = userStoryDoneListIds
        this.campaignStories = campaignStories
        this.onConfirm = onConfirm
        this.onLoadMoreStories = onLoadMoreStories
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentCampaignListBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()

        initObserver()
    }

    private fun initView() {
        initStoryList()
        binding.apply {

        }
    }

    private fun initObserver() {
        campaignTitle.observe(viewLifecycleOwner) {
            binding.campaignTitle.text = it
        }

        userStoryDoneCount.observe(viewLifecycleOwner) {
            binding.campaignStatistics.text =
                buildString {
                    append(it)
                    append(" ")
                    append(activity?.getString(R.string.campaign_details_info))
                }
        }

        userStoryDoneListIds.observe(viewLifecycleOwner) {

        }

        campaignStories.observe(viewLifecycleOwner) { stories ->
            binding.storyList.adapter?.let {
                (it as GridStoryListAdapter).addAll(stories)
            }
        }
    }


    private fun initStoryList() {
        binding.apply {

            activity?.apply {
                val rowCount = getListsGridSize()
                val layoutManager = RtlGridLayoutManager(context, rowCount)
                storyList.layoutManager = layoutManager
                storyList.itemAnimator = DefaultItemAnimator()
                storyList.setHasFixedSize(true)
                val itemWidth =
                    (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
                        R.dimen.margin_padding_small
                    ) - 2 * resources.getDimensionPixelOffset(
                        R.dimen.margin_padding_xxxLarge
                    )) / rowCount

                storyList.adapter =
                    GridCampaignStoryListAdapter(itemWidth, arrayListOf(), onClick = { story ->
                        activity?.let {
                            StoryDetailsActivity.showStory(
                                it,
                                story.entityId,
                                storyStationType = EventManager.StoryStationType.FROM_CAMPAIGN_ACTIVITY,
                                isCampaign = true
                            )
                        }
                    })

                storyList.addOnScrollListener(object :
                    EndlessRecyclerViewScrollListener(layoutManager) {
                    override fun onLoadMore() {
                        onLoadMoreStories?.invoke()
                    }
                })
            }
        }
    }
}