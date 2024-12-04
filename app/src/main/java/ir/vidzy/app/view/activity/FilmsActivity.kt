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
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityFilmsBinding
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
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
import ir.vidzy.app.util.extension.isTablet
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.orientationInitialization
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.view.adapter.FilmsAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.FilmsViewModel
import org.imaginativeworld.whynotimagecarousel.ImageCarousel
import org.imaginativeworld.whynotimagecarousel.listener.CarouselListener
import org.imaginativeworld.whynotimagecarousel.model.CarouselItem


@AndroidEntryPoint
class FilmsActivity : BaseActivity() {


    private enum class AgeRange {
        AGE_2_5, AGE_6_9, AGE_10_PLUS, NONE
    }

    companion object {

        private const val ACTION_BUY_SUBSCRIPTION = "subscription"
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


    private var selectedAgeRange: AgeRange = AgeRange.NONE
    private val filmsItems: ArrayList<VideoModel> = arrayListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = orientationInitialization()
        binding = ActivityFilmsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
    }

    override fun onResume() {
        super.onResume()
        removeSystemUi(window)
        closeSoftKey()
    }

    override fun onBackPressed() {

        if (selectedAgeRange != AgeRange.NONE) {
            selectedAgeRange = AgeRange.NONE
            filmsAdapter?.clear()
            filmsAdapter?.addAll(filmsItems)
            binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder10Plus.setTextColor(resources.getColor(R.color.white))
            return
        }

        super.onBackPressed()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level == android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE) {
            GlideApp.get(this).clearMemory()
        } else if (level == android.content.ComponentCallbacks2.TRIM_MEMORY_MODERATE) {
            GlideApp.with(this).onTrimMemory(TRIM_MEMORY_MODERATE)
        }
    }

    private fun initViews() {

        binding.searchBox?.searchVideoEditText?.hint = getString(R.string.film_page_edit_text_hint)


        initializeUsageTimerLocker(binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        val rowCount = if (isTablet()) 4 else 2
        val filmLayoutManager = RtlGridLayoutManager(this, rowCount)
        val screenWith = windowManager.defaultDisplay.width
        val itemWidth =
            (screenWith - rowCount * (2 * resources.getDimensionPixelSize(R.dimen.margin_padding_small)) - resources.getDimensionPixelSize(
                R.dimen.margin_padding_xxNormal
            )) / rowCount


        searchedAdapter = FilmsAdapter(itemWidth, mutableListOf(), onClick = { film ->
            SingleVideoActivity.showVideo(this@FilmsActivity, film)
        }, this@FilmsActivity)


        filmsAdapter = FilmsAdapter(itemWidth, mutableListOf(), onClick = { film ->
            viewModel.clickOnMovieMoviesPage(film.title)
            SingleVideoActivity.showVideo(this@FilmsActivity, film)
        }, this@FilmsActivity)
        binding.filmsList.apply {
            layoutManager = filmLayoutManager
            itemAnimator = DefaultItemAnimator()
            adapter = filmsAdapter
        }

        binding.filmsList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(filmLayoutManager) {
            override fun onLoadMore() {
                if (viewModel.pageState.value == FilmsViewModel.PageState.FILMS)
                    viewModel.getAllFilms("")
            }
        })

        binding.btnBack.setVidzyClickListener {
            onBackPressed()
        }

        binding.searchBox?.voiceSearchIcon?.setVidzyClickListener {
            hideKeyboard(binding.searchBox?.searchVideoEditText)
            askSpeechInput()

        }

        binding.searchBox?.clearTextIcon?.setVidzyClickListener {
            binding.searchBox?.searchVideoEditText?.hint =
                getString(R.string.film_page_edit_text_hint)
            binding.searchBox?.searchVideoEditText?.text?.clear()
            binding.searchNotFoundLayout.root.gone()
            binding.filmsList.adapter = filmsAdapter
            binding.filmsList.layoutManager = RtlGridLayoutManager(this, rowCount)
            binding.filmsList.show()
            viewModel.changeSearchButtonState(FilmsViewModel.SearchButtonMode.SEARCH_READY)
            viewModel.changePageState(FilmsViewModel.PageState.FILMS)
        }

        binding.searchBox.searchVideoEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrEmpty()) {
                    if (viewModel.pageState.value == FilmsViewModel.PageState.SEARCHED) {
                        viewModel.changeSearchButtonState(FilmsViewModel.SearchButtonMode.SEARCH_READY)
                        viewModel.changePageState(FilmsViewModel.PageState.FILMS)
                    }
                }
            }

        })

        binding.searchBox?.searchVideoIcon?.setVidzyClickListener {
            viewModel.searchButtonMode.value?.let {
                when (it) {
                    FilmsViewModel.SearchButtonMode.SEARCH_READY -> {
                        searchForTheWord()
                    }

                    FilmsViewModel.SearchButtonMode.CLEAR_READY -> {
                        binding.searchBox?.searchVideoEditText?.hint =
                            getString(R.string.film_page_edit_text_hint)
                        binding.searchBox?.searchVideoEditText?.text?.clear()
                        binding.filmsList.adapter = filmsAdapter
                        binding.filmsList.show()
                        viewModel.changeSearchButtonState(FilmsViewModel.SearchButtonMode.SEARCH_READY)
                        viewModel.changePageState(FilmsViewModel.PageState.FILMS)

                    }
                }
            }
        }

        binding.searchBox?.searchVideoEditText?.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus)
                binding.searchBox!!.searchVideoEditText.showSoftKey(this)
        }


        // age ranges
        binding.bannerAgeRangeHolder25.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_2_5) {
                viewModel.clickMovieAgeRangeEvent("AGE_2_5")
                val list: ArrayList<VideoModel>? = arrayListOf()

                for (item in filmsItems)
                    if (item.ageRange in 2..5)
                        list!!.add(item)

                filmsAdapter?.clear()
                filmsAdapter?.addAll(list)
                selectedAgeRange = AgeRange.AGE_2_5
                binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_yellow)
                binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.primary_color_purple_500))
            } else {
                selectedAgeRange = AgeRange.NONE
                filmsAdapter?.clear()
                filmsAdapter?.addAll(filmsItems)
                binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_purple)
                binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.white))
            }
            binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder10Plus.setTextColor(resources.getColor(R.color.white))
        }

        binding.bannerAgeRangeHolder69.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_6_9) {
                viewModel.clickMovieAgeRangeEvent("AGE_6_9")
                var list: ArrayList<VideoModel>? = arrayListOf()

                for (item in filmsItems)
                    if (item.ageRange in 6..9)
                        list!!.add(item)

                filmsAdapter?.clear()
                filmsAdapter?.addAll(list)
                selectedAgeRange = AgeRange.AGE_6_9
                binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_yellow)
                binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.primary_color_purple_500))
            } else {
                selectedAgeRange = AgeRange.NONE
                filmsAdapter?.clear()
                filmsAdapter?.addAll(filmsItems)
                binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_purple)
                binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.white))
            }
            binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_purple)
            (binding.bannerAgeRangeHolder10Plus as TextView).setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.white))
        }

        binding.bannerAgeRangeHolder10Plus.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_10_PLUS) {
                viewModel.clickMovieAgeRangeEvent("AGE_10_PLUS")
                var list: ArrayList<VideoModel>? = arrayListOf()

                for (item in filmsItems)
                    if (item.ageRange != null && item.ageRange >= 10)
                        list!!.add(item)

                filmsAdapter?.clear()
                filmsAdapter?.addAll(list)
                selectedAgeRange =
                    AgeRange.AGE_10_PLUS
                binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_yellow)
                (binding.bannerAgeRangeHolder10Plus as TextView).setTextColor(resources.getColor(R.color.primary_color_purple_500))
            } else {
                selectedAgeRange = AgeRange.NONE
                filmsAdapter?.clear()
                filmsAdapter?.addAll(filmsItems)
                binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_purple)
                (binding.bannerAgeRangeHolder10Plus as TextView).setTextColor(resources.getColor(R.color.white))
            }

            binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.white))
        }


        // Carousel listener
        (binding.bannersList as ImageCarousel).carouselListener = object : CarouselListener {

            override fun onClick(position: Int, carouselItem: CarouselItem) {
                viewModel.sendClickOnFilmBanner()
                carouselItem.caption?.let {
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


        binding.searchBox?.searchVideoEditText?.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus)
                binding.searchBox?.searchVideoEditText?.showSoftKey(this)
        }

        binding.searchBox?.searchVideoEditText?.setOnEditorActionListener(object :
            TextView.OnEditorActionListener {
            override fun onEditorAction(p0: TextView, actionId: Int, event: KeyEvent?): Boolean {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    hideKeyboard(binding.searchBox?.searchVideoEditText)
                    searchForTheWord()
                    return true
                }
                return false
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

        viewModel.errorEvent.observe(this) { error ->
            error.showToast(this)
        }

        viewModel.showRateDialog.observe(this) { isAllowed ->
            if (isAllowed) {
                DialogManager.showRateDialog(this,
                    onGoAction = {
                        this.giveMarketRate()
                        viewModel.setDontShowDate()
                    }, onRememberMe = {
                        viewModel.setRememberMeDate()
                    }, onDontShowAction = {
                        viewModel.setDontShowDate()
                    })
            }
        }


        viewModel.searchButtonMode.observe(this) {
            when (it) {
                FilmsViewModel.SearchButtonMode.CLEAR_READY -> {
                    binding.searchBox?.searchVideoIcon?.setImageResource(R.drawable.ic_search_disable)
                    binding.searchBox?.clearTextIcon?.show()
                }

                FilmsViewModel.SearchButtonMode.SEARCH_READY -> {
                    binding.searchBox?.searchVideoIcon?.setImageResource(R.drawable.ic_search)
                    if (binding.searchBox?.searchVideoEditText?.text.isNullOrEmpty())
                        binding.searchBox?.clearTextIcon?.gone()
                    else
                        binding.searchBox?.clearTextIcon?.show()
                }
            }
        }

        viewModel.updatedSearchedFilms.observe(this) { films ->
            if (films.isNotEmpty()) {
                binding.filmsList.adapter = searchedAdapter
                binding.filmsList.show()
                binding.searchNotFoundLayout.root.gone()
                binding.filmsList.adapter.let {
                    (it as FilmsAdapter).addAll(films)
                }
            } else {
                binding.filmsList.gone()
                Toaster.error(this, "نتیجه ای یافت نشد. ")
                binding.searchNotFoundLayout.root.show()
            }
        }

        viewModel.getInternetConnection().observe(this) {
            DialogManager.showOfflineDialog(
                this,
                onDownloadsAction = {
                    MainActivity.showDownloadPage(this)
                },
                onTryAgainAction = {
                    viewModel.getAllFilms("")
                })
        }

        viewModel.filmBanners.observe(this) { banners ->
//            bannersList.adapter?.let { (it as FilmBannerAdapter).addAll(banners) }
            val list = mutableListOf<CarouselItem>()
            for (banner in banners)
                list.add(
                    CarouselItem(
                        imageUrl = BuildConfig.IMAGE_BASE_URL + banner.imageHash,
                        caption = banner.link
                    )
                )

            (binding.bannersList as ImageCarousel).setData(list)
//            (binding.bannersList as ImageCarousel).setIndicator(CircleIndicator2())

        }

        viewModel.films.observe(this) { films ->
            if (films.isNotEmpty()) {
                binding.searchNotFoundLayout.root.gone()
                filmsItems.addAll(films)

                if (selectedAgeRange == AgeRange.NONE)
                    binding.filmsList.adapter?.let { (it as FilmsAdapter).addAll(films) }
                else {
                    var list: ArrayList<VideoModel>? = arrayListOf()
                    when (selectedAgeRange) {
                        AgeRange.AGE_2_5 -> {
                            for (item in films)
                                if (item.ageRange in 2..5)
                                    list!!.add(item)
                        }

                        AgeRange.AGE_6_9 -> {
                            for (item in films)
                                if (item.ageRange in 6..9)
                                    list!!.add(item)
                        }

                        else -> {
                            for (item in films)
                                if (item.ageRange != null && item.ageRange >= 10)
                                    list!!.add(item)
                        }
                    }

                    filmsAdapter?.addAll(list)
                }
            }
        }

        viewModel.filmEmptyState.observe(this) { state ->
            when (state) {
                EmptyStateCause.Internet -> showNoInternetEmptyState()
                EmptyStateCause.None -> hideEmptyState()
                else -> showServerEmptyState()
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.filmsLoading.changeState(isLoading)
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                binding.bannersList.unFade()

            } else {
                binding.bannersList.fade()
            }
        }

    }


    private fun searchForTheWord(searchType: String = "keyboard") {
        binding.searchBox?.searchVideoEditText?.text.toString().let { word ->
            searchedAdapter?.clear()
            removeSystemUi(window)
            closeSoftKey()
            viewModel.searchTheWord(word, searchType)
        }
    }


    private fun handleIntentData(intent: Intent?) {
        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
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
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
                        Logger.e(e)
                    }
                }

                SubscriptionActivity.showSubscription(
                    this,
                    redirectUrl = BuildConfig.PAYMENT_REDIRECT_URL,
                    selectedSubscriptionId = subscriptionId
                )
            }

            link.contains(MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
//                dataUri?.let { viewModel.extractionDataFromPaymentUri(it) }
            }

            link.contains(ACTION_OPEN_FILM, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_OPEN_SEASON, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
//                        SerialActivity.showSeason(this, seasonId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
//                        SerialActivity.showSeason(this, seasonId = it.toLong())
                    } catch (e: NumberFormatException) {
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
                } ?: dataUri?.lastPathSegment?.let {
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


    private fun showNoInternetEmptyState() {

    }

    private fun hideEmptyState() {
    }

    private fun showServerEmptyState() {

    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)


        if (requestCode == RQ_SPEECH_REC && resultCode == Activity.RESULT_OK) {
            val res = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            res?.get(0).toString()
            res?.get(0)?.let {
                binding.searchBox?.searchVideoEditText?.setText(it)
                viewModel.searchTheWord(it, "voice")
            }
        }
    }
}