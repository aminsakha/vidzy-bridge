package ir.vidzy.app.view.activity

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityFilmsBinding
import ir.vidzy.app.model.EmptyStateCauseUiModel
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.GlideApp
import ir.vidzy.app.util.extension.RQ_SPEECH_REC
import ir.vidzy.app.util.extension.askSpeechInput
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.closeSoftKey
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.giveMarketRate
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hideKeyboard
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.isLandscapeDevice
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.view.adapter.FilmsAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.FilmsViewModel
import ir.vidzy.data.runtime.RuntimeConfig
import org.imaginativeworld.whynotimagecarousel.ImageCarousel
import org.imaginativeworld.whynotimagecarousel.listener.CarouselListener
import org.imaginativeworld.whynotimagecarousel.model.CarouselItem

@AndroidEntryPoint
class FilmsActivity : BaseActivity() {

    companion object {

        private const val ACTION_OPEN_FILM = "films"
        private const val ACTION_OPEN_SEASON = "episodes"
        private const val ACTION_OPEN_SERIAL = "seasons"
        private const val ACTION_EDIT_PROFILE = "profile"
        private const val ACTION_OPEN_SUBSCRIPTION = "users/subscription"

        private const val REDIRECT_URL_KEY = "redirectUrl"

        private const val TOAST_DELAY_TIME: Long = 1000
        private const val DEEPLINK_DOMAIN = "kidzy.land"

        fun showMoviesActivity(context: Context) {
            context.startActivity(Intent(context, FilmsActivity::class.java))
        }
    }

    private val viewModel: FilmsViewModel by viewModels()

    private lateinit var binding: ActivityFilmsBinding

    private var filmsAdapter: FilmsAdapter? = null
    private var searchedAdapter: FilmsAdapter? = null
    private lateinit var pagingScrollListener: EndlessRecyclerViewScrollListener
    private var hasUserScrolledInSearchMode: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFilmsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        initViews()
        initObservers()
    }

    override fun onResume() {
        super.onResume()
        closeSoftKey()
    }

    override fun onBackPressed() {

        super.onBackPressed()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level == TRIM_MEMORY_COMPLETE) {
            GlideApp.get(this).clearMemory()
        } else if (level == TRIM_MEMORY_MODERATE) {
            GlideApp.with(this).onTrimMemory(TRIM_MEMORY_MODERATE)
        }
    }

    private fun initViews() {

        binding.searchBox?.searchVideoEditText?.hint = getString(R.string.film_page_edit_text_hint)

        initializeUsageTimerLocker(
            binding.usageTimerLockView.exitButton,
            onExitClick = { usageTimerViewModel.clickOnExitTimerDialog() },
        )

        val rowCount = if (isLandscapeDevice()) 4 else 2
        val filmLayoutManager = RtlGridLayoutManager(this, rowCount)
        val screenWith = windowManager.defaultDisplay.width
        val itemWidth =
            (screenWith -
                rowCount * (2 * resources.getDimensionPixelSize(R.dimen.margin_padding_small)) -
                resources.getDimensionPixelSize(R.dimen.margin_padding_xxNormal)) / rowCount

        searchedAdapter =
            FilmsAdapter(
                itemWidth,
                mutableListOf(),
                onClick = { film ->
                    viewModel.sendVideoDetailViewEvent(film.title, film.type.name.lowercase())
                    SingleVideoActivity.showVideo(this@FilmsActivity, film)
                },
                this@FilmsActivity,
            )

        filmsAdapter =
            FilmsAdapter(
                itemWidth,
                mutableListOf(),
                onClick = { film ->
                    viewModel.sendVideoDetailViewEvent(film.title, film.type.name.lowercase())
                    SingleVideoActivity.showVideo(this@FilmsActivity, film)
                },
                this@FilmsActivity,
            )
        binding.filmsList.apply {
            layoutManager = filmLayoutManager
            itemAnimator = DefaultItemAnimator()
            adapter = filmsAdapter
        }

        pagingScrollListener =
            object : EndlessRecyclerViewScrollListener(filmLayoutManager) {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    if (viewModel.pageState.value == FilmsViewModel.PageState.SEARCHED && dy > 0) {
                        hasUserScrolledInSearchMode = true
                    }
                }

                override fun onLoadMore() {
                    when (viewModel.pageState.value) {
                        FilmsViewModel.PageState.FILMS -> viewModel.getAllFilms("")
                        FilmsViewModel.PageState.SEARCHED -> {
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
        binding.filmsList.addOnScrollListener(pagingScrollListener)

        binding.btnBack.setVidzyClickListener { onBackPressed() }

        binding.searchBox.voiceSearchIcon.setVidzyClickListener {
            hideKeyboard(binding.searchBox.searchVideoEditText)
            askSpeechInput()
        }

        binding.searchBox.clearTextIcon.setVidzyClickListener {
            binding.searchBox.searchVideoEditText.hint =
                getString(R.string.film_page_edit_text_hint)
            binding.searchBox.searchVideoEditText.text?.clear()
            binding.searchNotFoundLayout.root.gone()
            binding.filmsList.adapter = filmsAdapter
            binding.filmsList.layoutManager = filmLayoutManager
            binding.filmsList.show()
            pagingScrollListener.resetState()
            hasUserScrolledInSearchMode = false
            viewModel.changeSearchButtonState(FilmsViewModel.SearchButtonMode.SEARCH_READY)
            viewModel.changePageState(FilmsViewModel.PageState.FILMS)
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
                        if (viewModel.pageState.value == FilmsViewModel.PageState.SEARCHED) {
                            pagingScrollListener.resetState()
                            hasUserScrolledInSearchMode = false
                            viewModel.changeSearchButtonState(
                                FilmsViewModel.SearchButtonMode.SEARCH_READY
                            )
                            viewModel.changePageState(FilmsViewModel.PageState.FILMS)
                        }
                    }
                }
            }
        )

        binding.searchBox?.searchVideoIcon?.setVidzyClickListener {
            viewModel.searchButtonMode.value?.let {
                when (it) {
                    FilmsViewModel.SearchButtonMode.SEARCH_READY -> {
                        searchForTheWord()
                    }

                    FilmsViewModel.SearchButtonMode.CLEAR_READY -> {
                        binding.searchBox?.searchVideoEditText?.hint =
                            getString(R.string.film_page_edit_text_hint)
                        binding.searchBox.searchVideoEditText.text?.clear()
                        binding.filmsList.adapter = filmsAdapter
                        pagingScrollListener.resetState()
                        hasUserScrolledInSearchMode = false
                        binding.filmsList.show()
                        viewModel.changeSearchButtonState(
                            FilmsViewModel.SearchButtonMode.SEARCH_READY
                        )
                        viewModel.changePageState(FilmsViewModel.PageState.FILMS)
                    }
                }
            }
        }

        binding.searchBox.searchVideoEditText.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) binding.searchBox.searchVideoEditText.showSoftKey(this)
        }

        // Carousel listener
        (binding.bannersList as ImageCarousel).carouselListener =
            object : CarouselListener {

                override fun onClick(position: Int, carouselItem: CarouselItem) {
                    carouselItem.caption?.let {
                        viewModel.sendClickOnFilmBanner(it)
                        if (it.contains(DEEPLINK_DOMAIN)) {
                            handleDeepLink(it, Uri.parse(it))
                        } else {
                            openUrlInBrowser(it)
                        }
                    }
                }

                override fun onLongClick(position: Int, dataObject: CarouselItem) {
                    // ...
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
                        hideKeyboard(binding.searchBox.searchVideoEditText)
                        searchForTheWord()
                        return true
                    }
                    return false
                }
            }
        )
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

        viewModel.searchButtonMode.observe(this) {
            when (it) {
                FilmsViewModel.SearchButtonMode.CLEAR_READY -> {
                    binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search_disable)
                    binding.searchBox.clearTextIcon.show()
                }

                FilmsViewModel.SearchButtonMode.SEARCH_READY -> {
                    binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search)
                    if (binding.searchBox.searchVideoEditText.text.isNullOrEmpty())
                        binding.searchBox.clearTextIcon.gone()
                    else binding.searchBox.clearTextIcon.show()
                }
            }
        }

        viewModel.updatedSearchedFilms.observe(this) { films ->
            if (films.isNotEmpty()) {
                binding.filmsList.adapter = searchedAdapter
                binding.filmsList.show()
                binding.searchNotFoundLayout.root.gone()
                binding.filmsList.adapter.let { (it as FilmsAdapter).addAll(films) }
            } else {
                binding.filmsList.gone()
                Toaster.error(this, "نتیجه ای یافت نشد. ")
                binding.searchNotFoundLayout.root.show()
            }
        }

        viewModel.getInternetConnection().observe(this) {
            DialogManager.showOfflineDialog(
                this,
                onDownloadsAction = { MainActivity.showDownloadPage(this) },
                onTryAgainAction = { viewModel.getAllFilms("") },
            )
        }

        viewModel.filmBanners.observe(this) { banners ->
            val list = mutableListOf<CarouselItem>()
            for (banner in banners) list.add(
                CarouselItem(
                    imageUrl = RuntimeConfig.env.imageBaseUrl + banner.imageHash,
                    caption = banner.link,
                )
            )

            (binding.bannersList as ImageCarousel).setData(list)
        }

        viewModel.films.observe(this) { films ->
            if (films.isNotEmpty()) {
                binding.searchNotFoundLayout.root.gone()
                binding.filmsList.adapter?.let { (it as FilmsAdapter).addAll(films) }

                // focus on first item of list in tv flavor
                if (isTvFlavor() && viewModel.firstPageIsLoaded()) {
                    binding.filmsList.post {
                        (binding.filmsList.layoutManager as RtlGridLayoutManager)
                            .scrollToPositionWithOffset(0, 0)
                        (binding.filmsList.layoutManager as RtlGridLayoutManager)
                            .findViewByPosition(0)
                            ?.requestFocus()
                    }
                }
            }
        }

        viewModel.filmEmptyState.observe(this) { state ->
            when (state) {
                EmptyStateCauseUiModel.Internet -> showNoInternetEmptyState()
                EmptyStateCauseUiModel.None -> hideEmptyState()
                else -> showServerEmptyState()
            }
        }

        viewModel.loading.observe(this) { isLoading -> binding.filmsLoading.changeState(isLoading) }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                binding.bannersList.unFade()
            } else {
                binding.bannersList.fade()
            }
        }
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

    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        when {
            link.contains(ACTION_OPEN_SUBSCRIPTION, ignoreCase = true) -> {
                var subscriptionId: Long? = null
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
                        Logger.e(e)
                    }
                }
                    ?: dataUri?.lastPathSegment?.let {
                        try {
                            subscriptionId = it.toLong()
                        } catch (e: NumberFormatException) {
                            Logger.e(e)
                        }
                    }

                SubscriptionActivity.showSubscription(
                    this,
                    redirectUrl = BuildConfig.PAYMENT_REDIRECT_URL,
                    selectedSubscriptionId = subscriptionId,
                )
            }

            link.contains(MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {}

            link.contains(ACTION_OPEN_FILM, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
                    ?: dataUri?.lastPathSegment?.let {
                        try {
                            SingleVideoActivity.showVideo(this, it.toLong())
                        } catch (e: NumberFormatException) {
                            finish()
                        }
                    }
            }

            link.contains(ACTION_OPEN_SEASON, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {} catch (e: NumberFormatException) {
                        finish()
                    }
                }
                    ?: dataUri?.lastPathSegment?.let {
                        try {} catch (e: NumberFormatException) {
                            finish()
                        }
                    }
            }

            link.contains(ACTION_OPEN_SERIAL, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SerialActivity.showSerial(this, serialId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
                    ?: dataUri?.lastPathSegment?.let {
                        try {
                            SerialActivity.showSerial(this, serialId = it.toLong())
                        } catch (e: NumberFormatException) {
                            finish()
                        }
                    }
            }

            link.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
                MainActivity.showProfilePage(this)
            }
        }
    }

    private fun showNoInternetEmptyState() {}

    private fun hideEmptyState() {}

    private fun showServerEmptyState() {}

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RQ_SPEECH_REC && resultCode == Activity.RESULT_OK) {
            val res = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            res?.get(0).toString()
            res?.get(0)?.let {
                binding.searchBox?.searchVideoEditText?.setText(it)
                pagingScrollListener.resetState()
                hasUserScrolledInSearchMode = false
                viewModel.searchTheWord(it, "voice")
            }
        }
    }
}
