package ir.vidzy.app.view.fragment

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration.ORIENTATION_LANDSCAPE
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentHomeBinding
import ir.vidzy.app.model.EmptyStateCauseUiModel
import ir.vidzy.app.model.HomeGroupUiModel
import ir.vidzy.app.model.HomeUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.closeSoftKey
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.handleDeepLink
import ir.vidzy.app.util.extension.hideKeyboard
import ir.vidzy.app.util.extension.isFade
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.setMargins
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.topToBottomOf
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.view.activity.CollectionActivity
import ir.vidzy.app.view.activity.FilmsActivity
import ir.vidzy.app.view.activity.GridVideoListActivity
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.activity.SerialActivity
import ir.vidzy.app.view.activity.SingleVideoActivity
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.app.view.adapter.HomeDataAdapter
import ir.vidzy.app.view.adapter.SearchedHomeAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.HomeViewModel
import ir.vidzy.app.viewmodel.HomeViewModel.SearchButtonMode
import ir.vidzy.data.runtime.RuntimeConfig
import org.imaginativeworld.whynotimagecarousel.listener.CarouselListener
import org.imaginativeworld.whynotimagecarousel.model.CarouselItem

@AndroidEntryPoint
class HomeFragment : BaseFragment() {

    private lateinit var binding: FragmentHomeBinding

    private var homeAdapter: HomeDataAdapter? = null
    private var searchedAdapter: SearchedHomeAdapter? = null

    private val viewModel: HomeViewModel by viewModels()

    var zypodCollaborationSubscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    private val DEEPLINK_DOMAIN = "kidzy.land"

    override fun fragmentTag(): String {
        return "HomeFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    fun setValues(zypodCollaborationSubscriptionActivated: MutableLiveData<Boolean>): HomeFragment {
        this.zypodCollaborationSubscriptionActivated = zypodCollaborationSubscriptionActivated
        return this
    }

    private fun initObservers() {

        this.zypodCollaborationSubscriptionActivated.observe(viewLifecycleOwner) {
            if (it) viewModel.updateActiveSubscriptionStatus()
        }

        viewModel.errorEvent.observe(viewLifecycleOwner) { error ->
            activity?.let { error.showToast(it) }
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.homeLoading.changeState(isLoading)
            if (isLoading) hideNoDataView()
        }

        viewModel.updatedSearchedVideos.observe(viewLifecycleOwner) { films ->
            handleSearchVideosData(films)
        }

        viewModel.searchButtonMode.observe(viewLifecycleOwner) { handleSearchButtonMode(it) }

        viewModel.hasPremiumService.observe(viewLifecycleOwner) { handleUserPremiumViews(it) }

        viewModel.videoEmptyState.observe(viewLifecycleOwner) { state ->
            handleHomeEmptyState(state)
        }

        viewModel.homeVideos.observe(viewLifecycleOwner) { videoGroups ->
            handleHomeData(videoGroups)
        }
    }

    private fun initViews() =
        with(binding) {

            // home list
            homeLists.apply {
                val layoutManager = LinearLayoutManager(context)
                this.layoutManager = layoutManager
                itemAnimator = DefaultItemAnimator()
                setHasFixedSize(true)
                itemAnimator = null
                itemAnimator?.changeDuration = 0
                setItemViewCacheSize(20)
            }
            homeLists.addOnScrollListener(
                object : RecyclerView.OnScrollListener() {

                    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                        super.onScrolled(recyclerView, dx, dy)

                        if (!recyclerView.canScrollVertically(1) && dy > 0) {
                            // send event to firebase
                            viewModel.sendHomeScreenEndListEvent()
                            if (viewModel.isSearchedState()) {
                                viewModel.loadMoreSearchedVideos()
                            }
                        }
                    }

                    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                        super.onScrollStateChanged(recyclerView, newState)
                    }
                }
            )

            searchBox.searchVideoEditText.setOnKeyListener { view, keyCode, keyEvent ->
                if (keyCode == KeyEvent.KEYCODE_ENTER && keyEvent.action == KeyEvent.ACTION_UP) {
                    // do something.
                    searchForTheWord()
                    true
                } else false
            }

            searchBox.clearTextIcon.setVidzyClickListener {
                searchBox.searchVideoEditText.hint = getString(R.string.home_page_edit_text_hint)
                searchBox.searchVideoEditText.text?.clear()
                homeNoData.gone()
                homeLists.apply {
                    adapter = homeAdapter
                    layoutManager = LinearLayoutManager(context)
                    show()
                }
                viewModel.changeSearchButtonState(HomeViewModel.SearchButtonMode.SEARCH_READY)
                viewModel.changePageState(HomeViewModel.PageState.VIDEOS)
            }

            btnBuySubscription.setVidzyClickListener {
                viewModel.sendSubscriptionViewEvent()
                context?.let {
                    SubscriptionActivity.showSubscription(it, BuildConfig.PAYMENT_REDIRECT_URL)
                }
            }

            homeAdapter =
                HomeDataAdapter(
                    arrayListOf(),
                    onVideoClick = { video ->
                        when {
                            video.isVideo() -> {
                                viewModel.sendClickOnVideo(video.title, video.type)

                                if (video.isFilm()) {
                                    if (viewModel.isSearchedState()) {
                                        viewModel.clickOnMovieSearchedHomeEvent(video.title)
                                    } else {
                                        viewModel.clickOnMovieHomeEvent(video.title)
                                    }
                                }

                                context?.let {
                                    viewModel.sendVideoDetailViewEvent(
                                        video.title,
                                        video.type.name.lowercase()
                                    )
                                    SingleVideoActivity.showVideo(it, video)
                                }
                            }

                            video.isSeason() -> {
                                context?.let {
                                    GridVideoListActivity.showSeasonActivity(
                                        it,
                                        video.entityId,
                                        video.title,
                                    )
                                }
                            }

                            video.isSerial() -> {
                                if (viewModel.isSearchedState()) {
                                    viewModel.clickOnSerialSearchedHomeEvent(video.title)
                                } else {
                                    viewModel.clickOnSerialHomeEvent(video.title)
                                }
                                context?.let {
                                    viewModel.sendContentSeasonViewEvent(video.title)
                                    SerialActivity.showSerial(it, serial = video)
                                }
                            }
                        }
                    },
                    onMoreItemClick = {
                        if (!it.supportsShowMore()) return@HomeDataAdapter
                        viewModel.sendCategoryMoreClickEvent(it.title)
                        when {
                            it.isFilmGroup() -> {
                                context?.let { context ->
                                    FilmsActivity.showMoviesActivity(context)
                                }
                            }

                            it.isSerialGroup() -> {
                                context?.let { context ->
                                    CollectionActivity.showCollectionActivity(context)
                                }
                            }

                            it.isOtherGroup() -> {
                                val tags = it.showMoreTags()
                                if (tags.isEmpty()) return@HomeDataAdapter
                                context?.let { context ->
                                    GridVideoListActivity.showTagDataActivity(context, tags)
                                }
                            }
                        }
                    },
                    onCharacterClick = {
                        Log.d("initViews", "initViews: on character $it")
                        // got to character page
                        context?.let { context ->
                            GridVideoListActivity.showCharacterVideosActivity(context, it)
                        }
                    },
                    onBannerClick = { handleBannerAction(it) },
                )

            val rowCount =
                if (resources.configuration.orientation == ORIENTATION_LANDSCAPE) 4 else 2
            val itemWidth: Int =
                activity?.windowManager?.defaultDisplay?.let {
                    (it.width -
                        rowCount *
                            (2 * resources.getDimensionPixelSize(R.dimen.margin_padding_small)) -
                        resources.getDimensionPixelSize(R.dimen.margin_padding_xxNormal)) / rowCount
                } ?: run { 100 }
            searchedAdapter =
                SearchedHomeAdapter(
                    itemWidth,
                    mutableListOf(),
                    onClick = { video ->
                        when {
                            video.isVideo() -> {
                                context?.let {
                                    viewModel.sendVideoDetailViewEvent(
                                        video.title,
                                        video.type.name.lowercase()
                                    )
                                    SingleVideoActivity.showVideo(it, video)
                                }
                            }

                            video.isSeason() -> {
                                context?.let {
                                    GridVideoListActivity.showSeasonActivity(
                                        it,
                                        video.entityId,
                                        video.title,
                                    )
                                }
                            }

                            video.isSerial() -> {
                                viewModel.sendContentSeasonViewEvent(video.title)
                                context?.let { SerialActivity.showSerial(it, video) }
                            }
                        }
                    },
                )

            homeLists.adapter = homeAdapter

            searchBox.voiceSearchIcon.setVidzyClickListener {
                activity?.hideKeyboard(searchBox.searchVideoEditText)
                askSpeechInput()
            }

            searchBox.searchVideoEditText.setOnFocusChangeListener { v, hasFocus ->
                if (hasFocus) activity?.let { searchBox.searchVideoEditText.showSoftKey(it) }
            }

            searchBox.searchVideoEditText.addTextChangedListener(
                object : TextWatcher {
                    override fun beforeTextChanged(
                        s: CharSequence?,
                        start: Int,
                        count: Int,
                        after: Int,
                    ) {}

                    override fun onTextChanged(
                        s: CharSequence?,
                        start: Int,
                        before: Int,
                        count: Int,
                    ) {}

                    override fun afterTextChanged(s: Editable?) {
                        if (!s.isNullOrEmpty()) {
                            if (viewModel.pageState.value == HomeViewModel.PageState.SEARCHED) {
                                /*                        binding.homeLists.adapter = homeAdapter
                                binding.homeLists.layoutManager = LinearLayoutManager(requireContext())
                                binding.homeLists.show()*/
                                viewModel.changeSearchButtonState(
                                    HomeViewModel.SearchButtonMode.SEARCH_READY
                                )
                                viewModel.changePageState(HomeViewModel.PageState.VIDEOS)
                            }
                        }
                    }
                }
            )

            searchBox.searchVideoIcon.setVidzyClickListener {
                viewModel.searchButtonMode.value?.let {
                    when (it) {
                        SearchButtonMode.SEARCH_READY -> {
                            searchForTheWord()
                        }

                        SearchButtonMode.CLEAR_READY -> {
                            binding.searchBox.searchVideoEditText.hint =
                                getString(R.string.home_page_edit_text_hint)
                            searchBox.searchVideoEditText.text?.clear()
                            homeLists.apply {
                                adapter = homeAdapter
                                layoutManager = LinearLayoutManager(context)
                                show()
                            }
                            viewModel.changeSearchButtonState(SearchButtonMode.SEARCH_READY)
                            viewModel.changePageState(HomeViewModel.PageState.VIDEOS)
                        }
                    }
                }
            }

            moviesHolder.setVidzyClickListener {
                viewModel.sendClickOnFilmIconHomePage()
                context?.let { FilmsActivity.showMoviesActivity(it) }
            }

            serialsHolder?.setVidzyClickListener {
                viewModel.sendClickOnFilmIconHomePage()
                context?.let { CollectionActivity.showCollectionActivity(it) }
            }

            premiumHolder?.setVidzyClickListener {
                context?.let {
                    viewModel.sendSubscriptionViewEvent()
                    SubscriptionActivity.showSubscription(it, BuildConfig.PAYMENT_REDIRECT_URL)
                }
            }

            homeLists.setHasFixedSize(false)
            homeLists.setOnFocusChangeListener { v, hasFocus ->
                if (!hasFocus) {
                    homeLists.post {
                        homeLists.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
                    }
                }
            }
        }

    /** handle home views state */
    private fun handleHomeData(videoGroups: MutableList<HomeGroupUiModel>) {

        // set data for bannersList JUST for non tv flavors
        if (!isTvDevice() && videoGroups.isNotEmpty()) {
            // zero index for tv data
            handleBannersDataForNonTv(videoGroups[0].items)
        }

        hideNoDataView()

        if (videoGroups.isNotEmpty())
            binding.homeLists.adapter?.let {
                binding.homeLists.show()
                binding.searchBox.searchVideoEditText.nextFocusDownId = binding.homeLists.id
                binding.searchBox.root.setMargins(
                    topMarginPx = resources.getDimension(R.dimen.margin_padding_tiny).toInt()
                )

                // index 0 --> banner list
                // index 1 --> movies
                // index 2 --> serials
                if (!isTvDevice()) {
                    (it as? HomeDataAdapter)?.addAllToPosition(
                        0,
                        videoGroups.subList(1, videoGroups.size - 1),
                    )
                } else {
                    val withOutFilmAndSerialList =
                        mutableListOf(videoGroups[0]) + videoGroups.subList(3, videoGroups.size - 1)
                    (it as? HomeDataAdapter)?.addAllToPosition(0, withOutFilmAndSerialList)
                }
            }
    }

    private fun handleBannersDataForNonTv(items: MutableList<HomeUiModel>) {

        val bannerList = mutableListOf<CarouselItem>()
        for (videoGroup in items) {
            val imageHash =
                if (!videoGroup.image.isNullOrEmpty()) videoGroup.image else videoGroup.gifHash
            bannerList.add(
                // FIXME: مپ بنر به کروسل آیتم بره تو مپر فانشن تو خود مدل
                CarouselItem(
                    imageUrl = RuntimeConfig.env.imageBaseUrl + imageHash,
                    caption = videoGroup.link,
                )
            )

            if (bannerList.isNotEmpty()) {
                binding.bannersList.setData(bannerList)
                binding.bannersList.show()
            }
            binding.bannersList.carouselListener =
                object : CarouselListener {

                    override fun onClick(position: Int, carouselItem: CarouselItem) {
                        carouselItem.caption?.let {
                            viewModel.sendBannerClickEvent(it)
                            handleBannerAction(it)
                        }
                    }

                    override fun onLongClick(position: Int, dataObject: CarouselItem) {
                        // ...
                    }
                }
        }
    }

    private fun handleSearchVideosData(videos: MutableList<VideoUiModel>) =
        with(binding) {
            if (videos.isEmpty()) {
                homeLists.gone()
                context?.let {
                    Toaster.error(it, getString(R.string.fragment_home_not_found_search))
                }
                showSearchedNotFoundView()
                if (!isTvDevice()) {
                    if (btnBuySubscription.isShown) {
                        root.topToBottomOf(homeNoData, btnBuySubscription)
                    }
                }
                return@with
            }

            hideNoDataView()

            val rowCount = if (isTvDevice()) 4 else 2
            homeLists.apply {
                val searchedLayoutManager = RtlGridLayoutManager(context, rowCount)
                layoutManager = searchedLayoutManager
                show()
                adapter = searchedAdapter
                adapter.let { (it as? SearchedHomeAdapter)?.addAll(videos) }
            }
        }

    private fun handleHomeEmptyState(state: EmptyStateCauseUiModel) {
        when (state) {
            EmptyStateCauseUiModel.Internet -> {
                showOfflineDialog()
            }

            EmptyStateCauseUiModel.Data,
            EmptyStateCauseUiModel.Server -> {
                showSeverErrorView()
                binding.searchBox.searchVideoEditText.nextFocusDownId = binding.homeNoData.id
                binding.searchBox.root.setMargins(
                    topMarginPx = resources.getDimension(R.dimen.margin_padding_large).toInt()
                )
            }

            else -> {}
        }
    }

    private fun handleBannerAction(bannerLink: String) {
        if (!bannerLink.isNullOrEmpty()) {
            if (bannerLink.contains(DEEPLINK_DOMAIN)) {
                activity?.handleDeepLink(
                    bannerLink,
                    Uri.parse(bannerLink),
                    onBuyingSubscription = {},
                )
            } else {
                activity?.openUrlInBrowser(bannerLink)
            }
        }
    }

    private fun handleUserPremiumViews(isPremium: Boolean) {
        if (isPremium) {
            binding.premiumIcon.gone()
            binding.btnBuySubscription.gone()
        } else {
            binding.premiumIcon.show()
            binding.btnBuySubscription.show()
        }
    }

    private fun handleSearchButtonMode(searchButtonMode: SearchButtonMode) {
        when (searchButtonMode) {
            SearchButtonMode.CLEAR_READY -> {
                binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search_disable)
                binding.searchBox.searchVideoIcon.isClickable = false
                binding.searchBox.clearTextIcon.show()
            }

            SearchButtonMode.SEARCH_READY -> {
                binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search)
                binding.searchBox.searchVideoIcon.isClickable = true
                if (binding.searchBox.searchVideoEditText.text.isNullOrEmpty())
                    binding.searchBox.clearTextIcon.gone()
                else binding.searchBox.clearTextIcon.show()
            }
        }
    }

    private fun showOfflineDialog() {
        activity?.let {
            DialogManager.showOfflineDialog(
                it,
                onDownloadsAction = { MainActivity.showDownloadPage(it) },
                onTryAgainAction = { viewModel.loadHomeData() },
            )
        }
    }

    private fun showSearchedNotFoundView() {
        binding.homeNoData.setData(
            R.drawable.bg_not_found_search,
            R.string.home_activity_search_not_found,
        )

        if (binding.homeNoData.isFade()) binding.homeNoData.showWithAnimation()
    }

    private fun showSeverErrorView() {
        binding.homeNoData.setData(
            R.drawable.bg_problem_purple,
            R.string.server_error_layout_description,
            R.string.Button_retry_text,
        ) {
            viewModel.loadHomeData()
        }

        if (binding.homeNoData.isFade()) {
            binding.homeNoData.showWithAnimation()
        }
    }

    private fun hideNoDataView() {
        binding.homeNoData.fade()
    }

    /** search function */
    private fun searchForTheWord(searchType: String = "keyboard") {
        binding.searchBox.searchVideoEditText.text.toString().let { word ->
            searchedAdapter?.clear()
            activity?.closeSoftKey()
            viewModel.searchTheWord(word, searchType)
        }
    }

    fun askSpeechInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            Toaster.message(requireContext(), getString(R.string.voice_detection_not_active))
        } else {
            val intent =
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                    putExtra(
                        RecognizerIntent.EXTRA_PROMPT,
                        getString(R.string.voice_detection_video_name),
                    )
                }

            speechLauncher.launch(intent)
        }
    }

    private val speechLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val res = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)

                res?.firstOrNull()?.let {
                    binding.searchBox.searchVideoEditText.setText(it)
                    searchedAdapter?.clear()
                    viewModel.searchTheWord(it, "voice")
                }
            }
        }
}
