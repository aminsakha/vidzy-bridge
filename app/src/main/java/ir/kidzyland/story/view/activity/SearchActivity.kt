package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.ViewOutlineProvider
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzy.logger.Logger
import ir.kidzyland.story.databinding.ActivitySearchBinding
import ir.kidzyland.story.view.adapter.SearchStoryAdapter
import ir.kidzyland.story.view.utils.EndlessRecyclerViewScrollListener
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.viewmodel.SearchViewModel

@AndroidEntryPoint
class SearchActivity : BaseActivity() {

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
                StoryDetailsActivity.showStory(this@SearchActivity, story.entityId)
                if (viewModel.showSuggestedTitle.value == true){
                    viewModel.sendOpenSuggestedStoryFromSearchPage(story.entityId, story.persianName ?: "")

                }else{
                    viewModel.sendOpenStoryFromSearchPageEvent(story.entityId, story.persianName ?: "")
                }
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
                val intent = Intent(this@SearchActivity, MainActivity::class.java)
                startActivity(intent)
            }

            // Search actions
            btnSearch.setStoryClickListener {
                hideKeyboard(edtSearchFor)
                searchForTheWord()
            }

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

    private fun searchForTheWord() {
        viewModel.suggestedStories.clear()
        binding.edtSearchFor.text.toString().let { word ->
            viewModel.searchTheWord(word)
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
        }

        viewModel.clearAdapter.observe(this) { clear ->
            if (clear)
                binding.searchList.adapter?.let { (it as SearchStoryAdapter).clear() }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            binding.blurView.setBlurEnabled(false)
            errorEvent.showToast(this)
        }
    }

    private fun showNoDataView() {
        binding.blurView.setBlurEnabled(false)
        binding.storyNotFound.show()
    }

    private fun hideNoData() {
        binding.storyNotFound.gone()
    }

    private fun showSuggestedView() {
        binding.suggestedStoriesTitle.show()
    }

    private fun hideSuggestedView() {
        binding.suggestedStoriesTitle.gone()
    }

    override fun onBackPressed() {
        showMainActivity()
    }
}