package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridDownloadCardBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForSearch
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.DownloadDiffCallBack

class GridDownloadListAdapter(
    val itemWidth: Int,
    var objects: MutableList<StoryModel>,
    val onClick: (StoryModel) -> Unit,
    val onDeleteClicked: (StoryModel) -> Unit,
    private var isSubsActivated: Boolean = false
) :
    BaseRecyclerAdapter<StoryModel, GridDownloadListAdapter.DownloadListViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DownloadListViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return DownloadListViewHolder(RowGridDownloadCardBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: DownloadListViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DownloadListViewHolder(private val binding: RowGridDownloadCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryModel) {
            binding.story = story
            binding.executePendingBindings()
            binding.bgItem.layoutParams.width = itemWidth
            binding.bgItem.layoutParams.height = (itemWidth * 1.32f).toInt()

            binding.storyPicture.loadImageWithRoundedCornersLargeForSearch(
                story.previewImage,
                binding.root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal)
            )

            if (story.downloadState == DownloadState.DOWNLOAD_COMPLETED) {
                binding.parentCard.setStoryClickListener {
                    onClick(story)
                }

                binding.btnDeleteStory.setStoryClickListener {
                    onDeleteClicked(story)
                }

                binding.btnOpenStory.show()
                binding.btnDeleteStory.show()
                binding.downloadProgress.gone()

            } else {
                binding.btnOpenStory.gone()
                binding.btnDeleteStory.hide()
                binding.downloadProgress.show()
                story.downloadedBytes?.let {
                    story.size?.let {
                        if (story.size!!.toInt() != 0)
                            binding.downloadProgress.progress =
                            ((story.downloadedBytes!! * 100) / story.size!!).toInt()
                        else
                            binding.downloadProgress.progress = 50
                    }
                }
            }
        }
    }

    fun updateDownloadListItems(stories: List<StoryModel>) {
        val diffCallback = DownloadDiffCallBack(this.objects, stories)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        this.clear()
        this.addAll(stories)
        diffResult.dispatchUpdatesTo(this)
    }
}