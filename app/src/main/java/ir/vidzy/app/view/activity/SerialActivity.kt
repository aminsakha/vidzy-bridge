package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.OnFocusChangeListener
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySerialBinding
import ir.vidzy.app.model.ActivityInfoModel
import ir.vidzy.app.model.CommentModel
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.isFade
import ir.vidzy.app.util.extension.isTablet
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.orientationInitialization
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.CommentAdapter
import ir.vidzy.app.view.adapter.SerialAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.CommentViewModel
import ir.vidzy.app.viewmodel.SerialViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@AndroidEntryPoint
class SerialActivity : BaseActivity() {

    companion object {

        const val SHOW_COMMENTS_ITEM_COUNTS = 3


        private const val EXTRA_SERIAL_ID = "serial_id_extra"
        private const val EXTRA_SERIAL_MODEL = "serial_model_extra"
        private const val EXTRA_SERIAL_NAME = "serial_name_extra"

        fun showSerial(context: Context, serial: VideoModel) {
            val intent = Intent(context, SerialActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_MODEL, serial)
            context.startActivity(intent)
        }

        fun showSerial(context: Context, serialId: Long) {
            val intent = Intent(context, SerialActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_ID, serialId)
            context.startActivity(intent)
        }

        fun showSerial(context: Context, serialId: Long, serialName: String) {
            val intent = Intent(context, SerialActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_ID, serialId)
            intent.putExtra(EXTRA_SERIAL_NAME, serialName)
            context.startActivity(intent)
        }

    }


    private val viewModel: SerialViewModel by viewModels()
    private val commentViewmodel: CommentViewModel by viewModels()

    private lateinit var binding: ActivitySerialBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySerialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleIntent()
        initViews()
        initObservers()
    }

    private fun handleIntent() {
        val serial: VideoModel? = intent.extras?.getParcelable(EXTRA_SERIAL_MODEL)
        viewModel.serial.value = serial
        intent.extras?.let { extras ->
            if (extras.containsKey(EXTRA_SERIAL_ID)) {
                viewModel.setSerialIdAndLoadSeasons(extras.getLong(EXTRA_SERIAL_ID))
                if (viewModel.serial.value?.title.isNullOrBlank())
                    viewModel.getTitle(extras.getLong(EXTRA_SERIAL_ID)) else {
                }
            } else {
                serial?.entityId?.let {
                    viewModel.setSerialIdAndLoadSeasons(it)
                }
            }
        }
    }

    private fun initViews() {

        initializeUsageTimerLocker(binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })


        binding.moreCommentsTextView.setVidzyClickListener {
            viewModel.getSerialId()?.let {
                commentViewmodel.clickOnShowMoreComments()
                commentViewmodel.getAllComments(it)
            }
        }

        binding.writeCommentEditText.setOnFocusChangeListener(object : OnFocusChangeListener {
            override fun onFocusChange(p0: View?, hasFocus: Boolean) {
                if (hasFocus) {
                    if (!viewModel.isLoggedIn()) {
                        commentViewmodel.clickOnCommentNotLogin()
                        binding.writeCommentEditText.clearFocus()
                        DialogManager.showMustLoginDialog(
                            this@SerialActivity,
                            onLoginAction = {
                                showLoginActivity(false)
                            },
                            onCloseAction = {},
                            description = resources.getString(R.string.layout_must_login_comment)
                        )
                    }
                }
            }
        })

        // noData
        binding.seasonNoData.setData(R.drawable.ic_no_video, R.string.season_not_found_error)
        if (!viewModel.serial.value?.title.isNullOrBlank()) {
            binding.serialTitleTextView.text = "${viewModel.serial.value}"
        }
        initSeasonList()

        initCommentList()

        binding.btnBack.setVidzyClickListener { onBackPressed() }

        binding.activityInfoLike?.root?.setVidzyClickListener {
            viewModel.likeOrRemoveProduct()
        }

        binding.activityInfoDislike?.root?.setVidzyClickListener {
            viewModel.dislikeOrRemoveProduct()
        }

        binding.sendIcon.setVidzyClickListener {
            if (!binding.writeCommentEditText.text.isNullOrBlank())
                viewModel.apply {
                    commentViewmodel.comment(
                        entityId = serial.value!!.entityId,
                        serial.value!!.postId,
                        binding.writeCommentEditText.text.toString()
                    )
                }
        }
    }

    private fun initSeasonList() {
        val rowCount = if(isLandscapeDevice()) 2 else 1
        val layoutManager = RtlGridLayoutManager(this,rowCount)
        layoutManager.isAutoMeasureEnabled = true
        binding.seasonList.layoutManager = layoutManager
        binding.seasonList.itemAnimator = DefaultItemAnimator()
        binding.seasonList.adapter = SerialAdapter(arrayListOf(), onClick = { video ->
            viewModel.clickOnSeasonDetail(video.title)
            GridVideoListActivity.showSeasonActivity(this, video.id, video.title)
        })
    }


    private fun initCommentList() {
        val layoutManager = LinearLayoutManager(this)
        layoutManager.isAutoMeasureEnabled = true
        binding.commentsList.layoutManager = layoutManager
        binding.commentsList.itemAnimator = DefaultItemAnimator()
        binding.commentsList.adapter = CommentAdapter(arrayListOf(), onClick = { comment ->
        }, onDisLikeClicked = { comment ->
            if (viewModel.isLoggedIn()) {
                commentViewmodel.disLikeOrRemoveDisLikeComment(comment.copy())
            } else {
                commentViewmodel.commentActionNotLogin()
                DialogManager.showMustLoginDialog(
                    this@SerialActivity,
                    onLoginAction = {
                        showLoginActivity(false)
                    },
                    onCloseAction = {},
                    description = resources.getString(R.string.layout_must_login_comment_action)
                )
            }
        }, onLikeClicked = { comment ->
            if (viewModel.isLoggedIn()) {
                commentViewmodel.likeOrRemoveLikeComment(comment.copy())
            } else {
                commentViewmodel.commentActionNotLogin()
                DialogManager.showMustLoginDialog(
                    this@SerialActivity,
                    onLoginAction = {
                        showLoginActivity(false)
                    },
                    onCloseAction = {},
                    description = resources.getString(R.string.layout_must_login_comment_action)
                )
            }
        })
    }


    private fun initObservers() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
                binding.usageTimerLockView.renewalButton.requestFocus()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        commentViewmodel.updatedCommentModel.observe(this) {
            updateComment(it)
        }

        commentViewmodel.newCommentModel.observe(this) {
            addNewComment(it)
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                showLoadingDialog()
            } else {
                hideLoadingDialog()
            }
        }

        commentViewmodel.loading.observe(this) { isLoading ->
            if (isLoading) {
                showLoadingDialog()
            } else {
                hideLoadingDialog()
            }
        }

        commentViewmodel.messageEvent.observe(this) {
            binding.writeCommentEditText.setText("")
            it.showToast(this)
        }

        commentViewmodel.errorEvent.observe(this) {
            it.showToast(this)
        }

        viewModel.seasons.observe(this) { seasons ->
            binding.seasonList.adapter?.let {
                (it as SerialAdapter).addAll(seasons)
                binding.serialCountTextView.text =
                    resources.getString(R.string.serial_page_season_count) + seasons.size
            }
        }

        commentViewmodel.comments.observe(this) { comments ->

            if (commentViewmodel.hasMoreComments)
                binding.moreCommentsViews.show()
            else {
                binding.moreCommentsViews.gone()
            }
            if (!comments.isNullOrEmpty()) {

                binding.commentsList.adapter?.let {
                    (it as CommentAdapter).updateList(comments)
                }


            }
        }


        viewModel.videosEmptyState.observe(this) { state ->
            if (!viewModel.isDataLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showNoConnectionView()
                    EmptyStateCause.Data -> showNoDataView()
                    EmptyStateCause.None -> hideEmptyStateView()
                    else -> showNoServerView()
                }
            else
                hideEmptyStateView()
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.serial.observe(this) {
            binding.serialTitleTextView.text = it?.title
            binding.serialImageView.loadImage(it?.image)
            binding.ageRangeTextView.text = " +" + "${it?.ageRange.toString()} "
            if (!it?.description.isNullOrBlank()) {
                binding.serialDescriptionTextView.text = it.description
                binding.serialDescriptionTextView.show()
            } else {
                binding.serialDescriptionTextView.gone()
            }
            binding.ageRangeDescriptionTextView.text =
                getString(R.string.serial_age_rage_description, it?.ageRange.toString())

            commentViewmodel.getAllComments(it.entityId)
        }

        viewModel.activityInfoModel.observe(this) {
            initializeActivityInfo(it)
        }

    }

    private fun showNoConnectionView() {
        binding.seasonNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_no_network,
            R.string.retry
        ) {
            hideEmptyStateView()
            viewModel.reloadData()
        }
    }

    private fun showNoServerView() {
        binding.seasonNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_server_timeout,
            R.string.retry
        ) {
            hideEmptyStateView()
            viewModel.reloadData()
        }
    }

    private fun showNoDataView() {
        binding.seasonNoData.setData(R.drawable.ic_no_video, R.string.season_not_found_error)
        showEmptyStateView()
    }

    private fun showEmptyStateView() {
        if (binding.seasonNoData.isFade()) {
            binding.seasonNoData.show()
            YoYo.with(Techniques.FadeIn).duration(500).playOn(binding.seasonNoData)
        }
    }

    private fun updateComment(commentModel: CommentModel) {
        val currentList =
            (binding.commentsList.adapter as CommentAdapter).differ.currentList
        val copyList = ArrayList(currentList.map { it.copy() })

        val newList = copyList.map {
            if (it.id == commentModel.id) {
                commentModel.apply {
                    it.numOfLikes = numOfLikes
                    it.numOfDislikes = numOfDislikes
                    it.liked = liked
                    it.disliked = disliked
                }
            } else {
                it
            }
        }.toList()
        (binding.commentsList.adapter as CommentAdapter).submitList(newList)
    }


    private fun addNewComment(commentModel: CommentModel) {
        val currentList =
            (binding.commentsList.adapter as CommentAdapter).differ.currentList
        val copyList = ArrayList(currentList.map { it.copy() })

        val newList = arrayListOf(commentModel) + copyList
        (binding.commentsList.adapter as CommentAdapter).submitList(newList)

        lifecycleScope.launch {
            delay(400)
            binding.commentsList.smoothScrollToPosition(0)
        }
    }

    private fun hideEmptyStateView() {
        binding.seasonNoData.fade()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onBackPressed() {
        showMainActivity()
    }

    private fun initializeActivityInfo(activityInfoModel: ActivityInfoModel) {

        binding.activityInfoLike?.root?.show()
        binding.activityInfoDislike?.root?.show()

        binding.activityInfoLike?.countTextView?.text = activityInfoModel.numOfLikes.toString()
        binding.activityInfoDislike?.countTextView?.text =
            activityInfoModel.numOfDisLikes.toString()

        binding.activityInfoLike?.iconImageView?.setImageResource(
            if (activityInfoModel.liked) R.drawable.ic_like_white
            else R.drawable.ic_like_purple
        )

        binding.activityInfoDislike?.iconImageView?.setImageResource(
            if (activityInfoModel.disliked) R.drawable.ic_dislike_white
            else R.drawable.ic_dislike_purple
        )
    }
}