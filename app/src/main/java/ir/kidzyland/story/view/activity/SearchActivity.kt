package ir.kidzyland.story.view.activity

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.ViewOutlineProvider
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzy.logger.Logger
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySearchBinding
import ir.kidzyland.story.view.adapter.SearchStoryAdapter
import ir.kidzyland.story.view.utils.EndlessRecyclerViewScrollListener
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hideKeyboard
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.SearchViewModel

@AndroidEntryPoint
class SearchActivity : BaseActivity() {
    override fun activityName(): String = "SearchActivity"

    private val RQ_SPEECH_REC = 102

    companion object {
        fun showSearch(context: Context) {
            context.startActivity(Intent(context, SearchActivity::class.java))
        }
    }

    private lateinit var binding: ActivitySearchBinding
    private val viewModel: SearchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showHomeActivity()
            }
        })
    }

    private fun initViews() {
        // noData
        binding.apply {
            blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
            blurView.clipToOutline = true
            blurView.setupWith(searchParent)
                .setBlurAlgorithm(RenderScriptBlur(this@SearchActivity))
                .setBlurRadius(4f)
                .setBlurEnabled(false)
                .setBlurAutoUpdate(true)

            // firebase event
            viewModel.sendOpenSearchPage()

            // search list
            val layoutManager =
                LinearLayoutManager(this@SearchActivity, LinearLayoutManager.HORIZONTAL, false)
            layoutManager.reverseLayout = true
            searchList.layoutManager = layoutManager
            searchList.itemAnimator = DefaultItemAnimator()
            searchList.setHasFixedSize(true)
            searchList.adapter = SearchStoryAdapter(arrayListOf(), onClick = { story ->
                StoryDetailsActivity.showStory(
                    this@SearchActivity, story.entityId,
                    viewModel.showSuggestedTitle.value.let {
                        if (viewModel.showSuggestedTitle.value!!) EventManager.StoryStationType.FROM_SEARCH_ACTIVITY_SUGGESTED_LIST
                        else EventManager.StoryStationType.FROM_SEARCH_ACTIVITY
                    }
                )
            })
            searchList.addOnScrollListener(object :
                EndlessRecyclerViewScrollListener(layoutManager) {
                override fun onLoadMore() {
                    if (!viewModel.isSuggestedStoriesLoaded()) {
                        viewModel.loadNextPage()
                    }
                }
            })

            btnBack.setStoryClickListener {
                onBackPressed()
            }

            btnHome.setStoryClickListener {
                val intent = Intent(this@SearchActivity, HomeActivity::class.java)
                startActivity(intent)
            }

            // Search actions
            btnSearch.setStoryClickListener {
                hideKeyboard(edtSearchFor)

                when (viewModel.searchButtonMode.value) {
                    SearchViewModel.SearchButtonMode.VOICE_READY -> {
                        askSpeechInput()
                        viewModel.sendClickOnVoiceSearchEvent()
                    }

                    SearchViewModel.SearchButtonMode.SEARCH_READY -> {
                        searchForTheWord()
                    }

                    else -> {
                        edtSearchFor.text.clear()
                    }
                }
            }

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

            edtSearchFor.setOnEditorActionListener(object : TextView.OnEditorActionListener {
                override fun onEditorAction(
                    p0: TextView,
                    actionId: Int,
                    event: KeyEvent?
                ): Boolean {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                        hideKeyboard(edtSearchFor)
                        searchForTheWord()
                        return true
                    }
                    return false
                }
            })
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RQ_SPEECH_REC && resultCode == Activity.RESULT_OK) {
            val res = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            res?.get(0).toString()
            res?.get(0)?.let {
                binding.edtSearchFor.setText(it)
                viewModel.searchTheWord(it, EventManager.SearchType.SEARCH_TYPE_VOICE)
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
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_search_hint))

            startActivityForResult(i, RQ_SPEECH_REC)
        }
    }

    private fun searchForTheWord() {
        viewModel.suggestedStories.clear()
        binding.edtSearchFor.text.toString().let { word ->
            viewModel.searchTheWord(word, EventManager.SearchType.SEARCH_TYPE_TEXT)
        }
    }

    private fun initObservers() {

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn)
                showLoginActivity()
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading && !viewModel.isStoriesLoaded())
                binding.loading.start()
            else
                binding.loading.stop()
        }

        viewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
                binding.bgSearch.setImageResource(R.drawable.bg_search_night)
                binding.storyNotFound.setTextColor(resources.getColor(R.color.white))
                binding.suggestedStoriesTitle.setTextColor(resources.getColor(R.color.primary_color_200))

            } else {
                binding.bgSearch.setImageResource(R.drawable.bg_search_day)
                binding.edtSearchFor.setTextColor(resources.getColor(R.color.tertiaryText))
                binding.suggestedStoriesTitle.setTextColor(resources.getColor(R.color.primary_color_800))
            }
        }

        viewModel.storyNotFound.observe(this) { storyNotFound ->
            if (storyNotFound)
                showNoDataView()
            else
                hideNoData()
        }

        viewModel.showSuggestedTitle.observe(this) { showSuggestedTitle ->
            Logger.d("AAA $showSuggestedTitle")
            if (showSuggestedTitle) {
                showSuggestedView()
            } else
                hideSuggestedView()
        }

        viewModel.storiesUpdated.observe(this) { stories ->
            binding.blurView.setBlurEnabled(true)
            binding.searchList.adapter?.let { (it as SearchStoryAdapter).addAll(stories) }
//            viewModel.searchButtonMode.value = SearchViewModel.SearchButtonMode.CLEAR_READY
        }

        viewModel.clearAdapter.observe(this) { clear ->
            if (clear)
                binding.searchList.adapter?.let { (it as SearchStoryAdapter).clear() }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            binding.blurView.setBlurEnabled(false)
            errorEvent.showToast(this)
        }

        viewModel.searchButtonMode.observe(this) {

            when (it) {
                SearchViewModel.SearchButtonMode.VOICE_READY -> {
                    binding.btnSearch.setImageResource(R.drawable.ic_mic_search_white)

                }

                SearchViewModel.SearchButtonMode.SEARCH_READY -> {
                    binding.btnSearch.setImageResource(R.drawable.ic_magnifire)

                }

                SearchViewModel.SearchButtonMode.CLEAR_READY -> {
                    binding.btnSearch.setImageResource(R.drawable.ic_close_narrow)

                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.sendScreenViewEvent(activityName())

        viewModel.updateNightMode()
    }

    private fun showNoDataView() {
        binding.blurView.setBlurEnabled(false)
        binding.storyNotFound.show()
    }

    private fun hideNoData() {
        binding.storyNotFound.gone()
    }

    private fun showSuggestedView() {
        binding.suggestedStoriesTitleParent.show()
    }

    private fun hideSuggestedView() {
        binding.suggestedStoriesTitleParent.gone()
    }
}