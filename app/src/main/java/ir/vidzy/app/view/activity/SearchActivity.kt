package ir.vidzy.app.view.activity

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SearchViewModel
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.android.synthetic.main.activity_grid_video_list.*
import kotlinx.android.synthetic.main.activity_search.*
import kotlinx.android.synthetic.main.activity_search.btnBack

@AndroidEntryPoint
class SearchActivity : BaseActivity() {

    companion object {
        fun showSearch(context: Context) {
            context.startActivity(Intent(context, SearchActivity::class.java))
        }
    }

    private val viewModel: SearchViewModel by viewModels()

    private val RQ_SPEECH_REC = 102


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        initViews()
        initObservers()

    }

    private fun initViews() {

        initializeUsageTimerLocker(usageTimerLockView.renewalButton, usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        // noData
        searchNoData.setData(R.drawable.ic_no_video, R.string.search_not_found_error)

        // firebase event
        viewModel.enterSearchActivity()

        // search list
        val rowCount = getListsGridSize()
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        searchList.layoutManager = layoutManager
        searchList.itemAnimator = DefaultItemAnimator()
        searchList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_normal)) / rowCount
        searchList.adapter = GridVideoListAdapter(itemWidth, arrayListOf(), onClick = { video ->
            when {
                video.isVideo() -> {
                    viewModel.clickOnVideoSearchPage(video.title, video.type)
                    SingleVideoActivity.showVideo(this, video)
                }

                video.isSeason() -> SeasonActivity.showSeason(this, video.entityId, video.title)
                video.isSerial() -> SeasonActivity.showSerial(this, video.entityId, video.title)
            }
        })
        searchList.addOnScrollListener(object : EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.loadNextPage()
            }
        })

        btnBack.setTvFocusableChange()
        btnBack.setVidzyClickListener {
            onBackPressed()
        }

        // Search actions
        btnSearch.setTvFocusableChange()
        btnSearch.setVidzyClickListener {
            hideKeyboard(edtSearchFor)

            when (viewModel.searchButtonMode.value) {
                SearchViewModel.SearchButtonMode.VOICE_READY -> {
                    askSpeechInput()
                }

                SearchViewModel.SearchButtonMode.SEARCH_READY -> {
                    searchForTheWord()
                }

                else -> {
                    edtSearchFor.text.clear()
                }
            }
        }

        edtSearchFor.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus)
                edtSearchFor.showSoftKey(this)
        }

        edtSearchFor.setOnEditorActionListener(object : TextView.OnEditorActionListener {
            override fun onEditorAction(p0: TextView, actionId: Int, event: KeyEvent?): Boolean {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    hideKeyboard(edtSearchFor)
                    searchForTheWord()
                    return true
                }
                return false
            }
        })

        edtSearchFor.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                if (p0.isNullOrEmpty()) {
                    viewModel.searchButtonMode.value =
                        SearchViewModel.SearchButtonMode.VOICE_READY
                } else {
                    viewModel.searchButtonMode.value =
                        SearchViewModel.SearchButtonMode.SEARCH_READY
                }
            }

            override fun afterTextChanged(p0: Editable?) {
            }
        })
    }

    private fun searchForTheWord(searchType: String = "keyboard") {
        edtSearchFor.text.toString().let { word ->
            viewModel.searchTheWord(word, searchType)
        }
    }

    private fun initObservers() {

        viewModel.searchButtonMode.observe(this) {
            when (it) {
                SearchViewModel.SearchButtonMode.VOICE_READY -> {
                    btnSearch.setImageResource(R.drawable.ic_mic_search_white)
                }

                SearchViewModel.SearchButtonMode.SEARCH_READY -> {
                    btnSearch.setImageResource(R.drawable.ic_magnifier)
                }

                SearchViewModel.SearchButtonMode.CLEAR_READY -> {
                    btnSearch.setImageResource(R.drawable.ic_close_narrow)
                }
            }
        }

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                usageTimerLockView.show()
            } else {
                usageTimerLockView.gone()
            }
        }

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn)
                showLoginActivity()
        }

        viewModel.loading.observe(this) { isLoading ->
            searchLoading.changeState(isLoading)
        }

        viewModel.videosUpdated.observe(this) { videos ->
            searchList.adapter?.let { (it as GridVideoListAdapter).addAll(videos) }
        }

        viewModel.clearAdapter.observe(this) { clear ->
            if (clear)
                searchList.adapter?.let { (it as GridVideoListAdapter).clear() }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                searchNoData.unFade()
            } else {
                searchNoData.fade()
            }
        }
    }


    private fun askSpeechInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toaster.message(this, "تشخیص صدا فعال نیست")
        } else {
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            i.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            i.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE, "fa"
            )
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "اسم ویدیو رو بگو")

            startActivityForResult(i, RQ_SPEECH_REC)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RQ_SPEECH_REC && resultCode == Activity.RESULT_OK) {
            val res = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            res?.get(0).toString()
            res?.get(0)?.let {
                edtSearchFor.setText(it)
                viewModel.searchTheWord(it,"voice")
            }
        }
    }

    override fun onBackPressed() {
        showMainActivity()
    }
}