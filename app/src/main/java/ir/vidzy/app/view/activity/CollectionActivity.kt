package ir.vidzy.app.view.activity

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityCollectionBinding
import ir.vidzy.app.feature.serial.SerialActivity
import ir.vidzy.app.model.EmptyStateCauseUiModel
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.GlideApp
import ir.vidzy.app.util.extension.RQ_SPEECH_REC
import ir.vidzy.app.util.extension.askSpeechInput
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.closeSoftKey
import ir.vidzy.app.util.extension.giveMarketRate
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hideKeyboard
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.isLandscapeDevice
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.view.adapter.CollectionListAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.CollectionViewModel

@AndroidEntryPoint
class CollectionActivity : BaseActivity() {

    companion object {

        fun showCollectionActivity(context: Context) {
            context.startActivity(Intent(context, CollectionActivity::class.java))
        }
    }

    private val viewModel: CollectionViewModel by viewModels()

    private lateinit var binding: ActivityCollectionBinding

    private var collectionAdapter: CollectionListAdapter? = null
    private var searchedAdapter: CollectionListAdapter? = null
    private lateinit var pagingScrollListener: EndlessRecyclerViewScrollListener
    private var hasUserScrolledInSearchMode: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        initViews()
        initObservers()
    }

    override fun onResume() {
        super.onResume()
        closeSoftKey()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level == android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE) {
            GlideApp.get(this).clearMemory()
        } else if (level == android.content.ComponentCallbacks2.TRIM_MEMORY_MODERATE) {
            GlideApp.with(this).onTrimMemory(TRIM_MEMORY_MODERATE)
        }
    }

    override fun onBackPressed() {

        super.onBackPressed()
    }

    private fun initViews() {

        binding.searchBox.searchVideoEditText.hint =
            getString(R.string.collection_page_edit_text_hint)

        initializeUsageTimerLocker(binding.usageTimerLockView.exitButton, onExitClick = {})

        val rowCount = if (isLandscapeDevice()) 4 else 2
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        binding.collectionList.layoutManager = layoutManager
        binding.collectionList.itemAnimator = DefaultItemAnimator()
        binding.collectionList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width -
                rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) /
                rowCount

        collectionAdapter =
            CollectionListAdapter(
                itemWidth,
                arrayListOf(),
                onClick = { serial ->
                    viewModel.sendContentSeasonViewEvent(serial.title)
                    SerialActivity.showSerial(
                        this,
                        serialId = serial.entityId,
                        SourceScreens.SERIAL_LIST
                    )
                },
                this,
            )

        searchedAdapter =
            CollectionListAdapter(
                itemWidth,
                arrayListOf(),
                onClick = { serial ->
                    viewModel.sendContentSeasonViewEvent(serial.title)
                    SerialActivity.showSerial(
                        this,
                        serialId = serial.entityId,
                        SourceScreens.SERIAL_LIST
                    )
                },
                this,
            )

        binding.collectionList.adapter = collectionAdapter

        pagingScrollListener =
            object : EndlessRecyclerViewScrollListener(layoutManager) {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    if (!recyclerView.canScrollVertically(1) && dy > 0) {
                        viewModel.sendCollectionScreenEndListEvent()
                    }
                    if (
                        viewModel.pageState.value == CollectionViewModel.PageState.SEARCHED &&
                            dy > 0
                    ) {
                        hasUserScrolledInSearchMode = true
                    }
                }

                override fun onLoadMore() {
                    when (viewModel.pageState.value) {
                        CollectionViewModel.PageState.SERIALS -> viewModel.getAllSerials()
                        CollectionViewModel.PageState.SEARCHED -> {
                            if (
                                hasUserScrolledInSearchMode && viewModel.canTriggerSearchLoadMore()
                            ) {
                                viewModel.loadMoreSearchedVideos()
                            }
                        }

                        else -> Unit
                    }
                }
            }
        binding.collectionList.addOnScrollListener(pagingScrollListener)

        binding.btnBack.setVidzyClickListener { onBackPressed() }

        binding.searchBox.voiceSearchIcon.setVidzyClickListener {
            hideKeyboard(binding.searchBox.searchVideoEditText)
            askSpeechInput()
        }

        binding.searchBox.searchVideoIcon.setVidzyClickListener {
            viewModel.searchButtonMode.value?.let {
                when (it) {
                    CollectionViewModel.SearchButtonMode.SEARCH_READY -> {
                        searchForTheWord()
                    }

                    CollectionViewModel.SearchButtonMode.CLEAR_READY -> {
                        binding.searchBox.searchVideoEditText.hint =
                            getString(R.string.collection_page_edit_text_hint)
                        binding.searchBox.searchVideoEditText.text?.clear()
                        binding.collectionList.adapter = collectionAdapter
                        binding.collectionList.show()
                        pagingScrollListener.resetState()
                        hasUserScrolledInSearchMode = false
                        viewModel.changeSearchButtonState(
                            CollectionViewModel.SearchButtonMode.SEARCH_READY
                        )
                        viewModel.changePageState(CollectionViewModel.PageState.SERIALS)
                    }
                }
            }
        }

        binding.searchBox.searchVideoEditText.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) binding.searchBox.searchVideoEditText.showSoftKey(this)
        }

        binding.searchBox.searchVideoEditText.setOnEditorActionListener(
            object : TextView.OnEditorActionListener {
                override fun onEditorAction(
                    p0: TextView,
                    actionId: Int,
                    event: KeyEvent?,
                ): Boolean {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                        hideKeyboard(binding.searchBox?.searchVideoEditText)
                        searchForTheWord()
                        return true
                    }
                    return false
                }
            }
        )

        binding.searchBox.searchVideoEditText.setOnKeyListener({ view, keyCode, keyEvent ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && keyEvent.action == KeyEvent.ACTION_UP) {
                // do something.
                searchForTheWord()
                true
            } else false
        })

        binding.searchBox.clearTextIcon.setVidzyClickListener {
            binding.searchBox.searchVideoEditText.hint =
                getString(R.string.collection_page_edit_text_hint)
            binding.searchBox.searchVideoEditText.text?.clear()
            binding.collectionList.adapter = collectionAdapter
            binding.collectionList.layoutManager = RtlGridLayoutManager(this, rowCount)
            binding.collectionList.show()
            pagingScrollListener.resetState()
            hasUserScrolledInSearchMode = false
            viewModel.changeSearchButtonState(CollectionViewModel.SearchButtonMode.SEARCH_READY)
            viewModel.changePageState(CollectionViewModel.PageState.SERIALS)
        }

        binding.searchBox.searchVideoEditText.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    if (!s.isNullOrEmpty()) {
                        if (viewModel.pageState.value == CollectionViewModel.PageState.SEARCHED) {
                            pagingScrollListener.resetState()
                            hasUserScrolledInSearchMode = false
                            viewModel.changeSearchButtonState(
                                CollectionViewModel.SearchButtonMode.SEARCH_READY
                            )
                            viewModel.changePageState(CollectionViewModel.PageState.SERIALS)
                        }
                    }
                }
            }
        )

        viewModel.searchButtonMode.observe(this) {
            when (it) {
                CollectionViewModel.SearchButtonMode.CLEAR_READY -> {
                    binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search_disable)
                    binding.searchBox.clearTextIcon.show()
                }

                CollectionViewModel.SearchButtonMode.SEARCH_READY -> {
                    binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search)
                    if (binding.searchBox.searchVideoEditText.text.isNullOrEmpty())
                        binding.searchBox.clearTextIcon.gone()
                    else binding.searchBox.clearTextIcon.show()
                }
            }
        }
    }

    private fun initObservers() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
                binding.usageTimerLockView.exitButton.requestFocus()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        viewModel.errorEvent.observe(this) { error -> error.showToast(this) }

        viewModel.updatedSearchedSerials.observe(this) { serials ->
            if (serials.isNotEmpty()) {
                binding.collectionList.adapter = searchedAdapter
                binding.collectionLoading.show()
                binding.searchNotFoundLayout.root.gone()
                binding.collectionList.adapter.let { (it as CollectionListAdapter).addAll(serials) }
            } else {
                binding.collectionList.gone()
                binding.searchNotFoundLayout.root.show()
                Toaster.error(this, "نتیجه ای یافت نشد. ")
            }
        }

        viewModel.showRateDialog.observe(this) { isAllowed ->
            if (isAllowed) {
                DialogManager.showRateDialog(
                    this,
                    onGoAction = {
                        this.giveMarketRate()
                        viewModel.setDontShowDate()
                    },
                    onRememberMe = { viewModel.setRememberMeDate() },
                    onDontShowAction = { viewModel.setDontShowDate() },
                )
            }
        }

        viewModel.getInternetConnection().observe(this) {
            if (it)
                DialogManager.showOfflineDialog(
                    this,
                    onDownloadsAction = { MainActivity.showDownloadPage(this) },
                    onTryAgainAction = { viewModel.getAllSerials() },
                )
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.collectionLoading.changeState(isLoading)
        }

        viewModel.serialsUpdated.observe(this) { videos ->
            binding.searchNotFoundLayout?.root?.gone()
            binding.collectionList.adapter?.let { (it as CollectionListAdapter).addAll(videos) }

            // focus on first item of list in tv flavor
            if (isTvFlavor() && viewModel.firstPageIsLoaded()) {
                binding.collectionList.post {
                    (binding.collectionList.layoutManager as RtlGridLayoutManager)
                        .scrollToPositionWithOffset(0, 0)
                    (binding.collectionList.layoutManager as RtlGridLayoutManager)
                        .findViewByPosition(0)
                        ?.requestFocus()
                }
            }
        }

        viewModel.serialEmptyState.observe(this) { state ->
            if (EmptyStateCauseUiModel.None == state) {
                hideEmptyState()
            } else showServerEmptyState()
        }

        viewModel.noVideosFound.observe(this) {}
    }

    private fun searchForTheWord(searchType: String = "keyboard") {
        binding.searchBox.searchVideoEditText.text.toString().let { word ->
            searchedAdapter?.clear()
            pagingScrollListener.resetState()
            hasUserScrolledInSearchMode = false
            closeSoftKey()
            viewModel.searchTheWord(word, searchType)
        }
    }

    private fun hideEmptyState() {}

    private fun showServerEmptyState() {}

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RQ_SPEECH_REC && resultCode == Activity.RESULT_OK) {
            val res = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            res?.get(0).toString()
            res?.get(0)?.let {
                binding.searchBox.searchVideoEditText.setText(it)
                pagingScrollListener.resetState()
                hasUserScrolledInSearchMode = false
                viewModel.searchTheWord(it, "voice")
            }
        }
    }
}
