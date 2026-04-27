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
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySearchBinding
import ir.kidzyland.story.util.EventManager
import ir.kidzyland.story.view.adapter.SearchStoryAdapter
import ir.kidzyland.story.view.utils.extension.changeState
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hideKeyboard
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.SearchViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    showHomeActivity()
                }
            },
        )
    }

    private fun initViews() =
        with(binding) {
            // search list
            initSearchedListLayout()

            btnBack.setStoryClickListener { onBackPressed() }

            // Search actions
            btnSearch.setStoryClickListener { handleClickOnSearchButton() }

            edtSearchFor.addTextChangedListener(
                object : TextWatcher {
                    override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

                    override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                        viewModel.changeSearchButtonState(p0.isNullOrEmpty())
                    }

                    override fun afterTextChanged(p0: Editable?) {}
                }
            )

            edtSearchFor.setOnEditorActionListener(
                object : TextView.OnEditorActionListener {
                    override fun onEditorAction(
                        p0: TextView,
                        actionId: Int,
                        event: KeyEvent?,
                    ): Boolean {
                        if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                            hideKeyboard(edtSearchFor)
                            searchForTheWord()
                            return true
                        }
                        return false
                    }
                }
            )
        }

    private fun handleClickOnSearchButton() =
        with(binding) {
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

    private fun initSearchedListLayout() =
        with(binding) {
            val layoutManager =
                LinearLayoutManager(this@SearchActivity, LinearLayoutManager.HORIZONTAL, false)
            layoutManager.reverseLayout = true
            searchList.layoutManager = layoutManager
            searchList.itemAnimator = DefaultItemAnimator()
            searchList.setHasFixedSize(true)
            val adapter =
                SearchStoryAdapter(
                        searchList,
                        onClick = { story ->
                            StoryDetailsActivity.showStory(
                                context = this@SearchActivity,
                                entityId = story.entityId,
                                storyStationType = getActivityStationType(),
                            )
                        },
                    )
                    .apply {
                        loadStateListener {
                            when (val refreshState = it.refresh) {
                                is LoadState.Loading -> {}

                                is LoadState.NotLoading -> {}

                                is LoadState.Error -> {
                                    viewModel.sendSearchStoryErrorEvent(
                                        refreshState.error.toString()
                                    )
                                }
                            }
                        }

                        // Customize skeleton line height to improve UI
                        changeSkeletonTextLineSpacing(lineSpacing = R.dimen.margin_padding_xNormal)

                        newPageLoading.observe(this@SearchActivity) { isLoading ->
                            binding.moreLoading.changeState(isLoading)
                        }
                    }

            searchList.apply {
                setAdapter(adapter)
                setLayoutManager(layoutManager)
                setHasFixedSize(true)
            }

            lifecycleScope.launch {
                viewModel.allStoriesPaging.collectLatest { data -> adapter.submitData(data) }
            }
        }

    private fun getActivityStationType() =
        if (viewModel.isSuggestedStories())
            EventManager.StoryStationType.FROM_SEARCH_ACTIVITY_SUGGESTED_LIST
        else EventManager.StoryStationType.FROM_SEARCH_ACTIVITY

    private fun searchForTheWord() {
        binding.edtSearchFor.text.toString().let { word ->
            viewModel.sendSearchQueryEnterEvent(searchQuery = word, searchType = "voice")
            viewModel.searchTheWord(word)
        }
    }

    private fun initObservers() {
        viewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
                binding.bgSearch.setImageResource(R.drawable.bg_search_night)
                binding.storyNotFound.setTextColor(resources.getColor(R.color.white))
                binding.suggestedStoriesTitle.setTextColor(
                    resources.getColor(R.color.primary_color_200)
                )
            } else {
                binding.bgSearch.setImageResource(R.drawable.bg_search_day)
                binding.edtSearchFor.setTextColor(resources.getColor(R.color.tertiaryText))
                binding.suggestedStoriesTitle.setTextColor(
                    resources.getColor(R.color.primary_color_800)
                )
            }
        }

        viewModel.loading.observe(this) { isLoading -> binding.loading.changeState(isLoading) }

        viewModel.errorEvent.observe(this) { errorEvent -> errorEvent.showToast(this) }

        viewModel.isSuggestedStories.observe(this) {
            if (it) {
                viewModel.sendSearchStoryResultByZeroValueEvent()
                showNoDataView()
            } else hideNoData()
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
        binding.storyNotFound.show()
        binding.suggestedStoriesTitleParent.show()
    }

    private fun hideNoData() {
        binding.storyNotFound.gone()
        binding.suggestedStoriesTitleParent.gone()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RQ_SPEECH_REC && resultCode == Activity.RESULT_OK) {
            val res = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            res?.get(0).toString()
            res?.get(0)?.let {
                viewModel.sendSearchQueryEnterEvent(searchQuery = it, searchType = "voice")
                binding.edtSearchFor.setText(it)
                viewModel.searchTheWord(it)
            }
        }
    }

    private fun askSpeechInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toaster.message(this, getString(R.string.voice_search_is_no_active))
        } else {
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            i.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            )
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa")
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_search_hint))

            startActivityForResult(i, RQ_SPEECH_REC)
        }
    }
}
