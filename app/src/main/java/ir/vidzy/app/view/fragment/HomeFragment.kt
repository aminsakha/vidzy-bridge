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
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentHomeBinding
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.util.extension.RQ_SPEECH_REC
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.closeSoftKey
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.handleDeepLink
import ir.vidzy.app.util.extension.hideKeyboard
import ir.vidzy.app.util.extension.isLandscapeDevice
import ir.vidzy.app.util.extension.isTVDevice
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.setMargins
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.view.activity.CollectionActivity
import ir.vidzy.app.view.activity.FilmsActivity
import ir.vidzy.app.view.activity.GridVideoListActivity
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.activity.SerialActivity
import ir.vidzy.app.view.activity.SingleVideoActivity
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.app.view.adapter.HomeVideosAdapter
import ir.vidzy.app.view.adapter.SearchedHomeAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.HomeViewModel
import org.imaginativeworld.whynotimagecarousel.ImageCarousel
import org.imaginativeworld.whynotimagecarousel.listener.CarouselListener
import org.imaginativeworld.whynotimagecarousel.model.CarouselItem


@AndroidEntryPoint
class HomeFragment : BaseFragment() {


    private val isTvVersion = BuildConfig.FLAVOR == "tv"


    private lateinit var binding: FragmentHomeBinding

    private var homeAdapter: HomeVideosAdapter? = null
    private var searchedAdapter: SearchedHomeAdapter? = null

    private val viewModel: HomeViewModel by viewModels()

    var zypodCollaborationSubscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()


    private val DEEPLINK_DOMAIN = "kidzy.land"


    override fun fragmentTag(): String {
        return "HomeFragment"
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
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
            if (it)
                viewModel.updateActiveSubscriptionStatus()
        }

        viewModel.errorEvent.observe(viewLifecycleOwner) { error ->
            error.showToast(requireActivity())
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.homeLoading.changeState(isLoading)
        }

        viewModel.updatedSearchedVideos.observe(viewLifecycleOwner) { films ->
            if (films.isNotEmpty()) {
                binding.serverErrorLayout.root.gone()
                if (isTvVersion) toggleBannersVisibility(false)
                val rowCount =
                    if (resources.configuration.orientation == ORIENTATION_LANDSCAPE) 4 else 2
                val filmLayoutManager = RtlGridLayoutManager(requireContext(), rowCount)
                binding.homeLists.layoutManager = filmLayoutManager
                binding.homeLists.show()
                binding.searchNotFoundLayout?.root?.gone()
                binding.homeLists.adapter = searchedAdapter
                binding.homeLists.adapter.let {
                    (it as? SearchedHomeAdapter)?.addAll(films)
                }
            } else {
                if (isTvVersion) toggleBannersVisibility(false)
                binding.homeLists.gone()
                binding.serverErrorLayout.root.gone()
                Toaster.error(requireContext(), "نتیجه ای یافت نشد. ")
                binding.searchNotFoundLayout?.root?.show()
            }
        }


        viewModel.searchButtonMode.observe(viewLifecycleOwner) {
            when (it) {
                HomeViewModel.SearchButtonMode.CLEAR_READY -> {
                    binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search_disable)
                    binding.searchBox.searchVideoIcon.isClickable = false
                    binding.searchBox.clearTextIcon.show()
                }

                HomeViewModel.SearchButtonMode.SEARCH_READY -> {
                    binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search)
                    binding.searchBox.searchVideoIcon.isClickable = true
                    if (binding.searchBox.searchVideoEditText.text.isNullOrEmpty())
                        binding.searchBox.clearTextIcon.gone()
                    else
                        binding.searchBox.clearTextIcon.show()
                }
            }
        }


        viewModel.hasPremiumService.observe(viewLifecycleOwner) {
            if (it) {
/*                binding.btnBuySubscription?.gone()
                if (requireActivity().isLandscapeDevice()) {
                    *//*                    binding.searchBox.root.startToStartOf(binding.centerGuideline as View)
                                        binding.searchBox.root.endToEndOf(binding.centerGuideline as View)*//*
                }*/
                binding.premiumIcon.gone()
                binding.premiumTitle?.gone()
            } else {
/*
                binding.btnBuySubscription?.show()
*/
                binding.premiumIcon.show()
                binding.premiumTitle?.show()
            }
        }

        // Carousel listener
        (binding.bannersList as ImageCarousel).carouselListener = object : CarouselListener {

            override fun onClick(position: Int, carouselItem: CarouselItem) {
                carouselItem.caption?.let {
                    viewModel.sendClickOnHomeBanner(it)
                    handleBannerAction(it)
                }
            }

            override fun onLongClick(position: Int, dataObject: CarouselItem) {
                // ...
            }
        }

        viewModel.videoEmptyState.observe(viewLifecycleOwner) { state ->
            Logger.d("videoEmptyState", "videoEmptyState is : $state")
            when (state) {
                EmptyStateCause.Internet -> {
                    DialogManager.showOfflineDialog(
                        requireActivity(),
                        onDownloadsAction = { MainActivity.showDownloadPage(requireActivity()) },
                        onTryAgainAction = { viewModel.loadHomeData() })
                }

                EmptyStateCause.Data, EmptyStateCause.Server -> {
                    binding.serverErrorLayout?.root?.show()
                    binding.searchBox.searchVideoEditText.nextFocusDownId =
                        binding.serverErrorLayout.tryAgainButton.id
                    /*binding.btnBuySubscription?.nextFocusDownId =
                        binding.serverErrorLayout.tryAgainButton.id*/
                    binding.searchNotFoundLayout?.root?.gone()
                    binding.bannersList.gone()
                    binding.searchBox.root.setMargins(
                        topMarginPx = resources.getDimension(R.dimen.margin_padding_large).toInt()
                    )
/*                    binding.btnBuySubscription?.setMargins(
                        topMarginPx = resources.getDimension(R.dimen.margin_padding_large).toInt()
                    )*/
                }

                else -> {}
            }
        }

        // lists
        viewModel.homeVideos.observe(viewLifecycleOwner) { videoGroups ->

            val bannerList = mutableListOf<CarouselItem>()
            if (videoGroups.size > 0)
                for (videoGroup in videoGroups[0].items) {
                    val imageHash =
                        if (!videoGroup.image.isNullOrEmpty()) videoGroup.image else videoGroup.gifHash
                    if (!requireActivity().isTVDevice()) {
                        bannerList.add(
                            CarouselItem(
                                imageUrl = BuildConfig.IMAGE_BASE_URL + imageHash,
                                caption = videoGroup.link
                            )
                        )
                    } else {
                        if (isPlayable(videoGroup.link)) {
                            bannerList.add(
                                CarouselItem(
                                    imageUrl = BuildConfig.IMAGE_BASE_URL + imageHash,
                                    caption = videoGroup.link
                                )
                            )
                        }
                    }
                }

            binding.searchNotFoundLayout?.root?.gone()
            binding.bannersList.setData(bannerList)
            if (bannerList.size > 0)
                toggleBannersVisibility(true)

            if (videoGroups.size > 0)
                binding.homeLists.adapter?.let {
                    binding.homeLists.show()
                    binding.serverErrorLayout?.root?.gone()
                    binding.searchBox.searchVideoEditText.nextFocusDownId =
                        binding.homeLists.id
/*                    binding.btnBuySubscription?.nextFocusDownId =
                        binding.homeLists.id*/
                    binding.searchBox.root.setMargins(
                        topMarginPx = resources.getDimension(R.dimen.margin_padding_tiny)
                            .toInt()
                    )
/*                    binding.btnBuySubscription?.setMargins(
                        topMarginPx = resources.getDimension(R.dimen.margin_padding_tiny)
                            .toInt()
                    )*/
                    if (!requireActivity().isTVDevice()) {
                        (it as? HomeVideosAdapter)?.addAllToPosition(
                            0,
                            videoGroups.subList(1, videoGroups.size - 1)
                        )
                    } else {
                        (it as? HomeVideosAdapter)?.addAllToPosition(
                            0,
                            videoGroups.subList(3, videoGroups.size - 1)
                        )
                    }

                }

        }

        viewModel.videosLoading.observe(viewLifecycleOwner) {
            binding.homeLoading.changeState(it)
            if (!it) {
                binding.homeLists.unFade()
            }
        }
    }

    private fun initViews() {


        val layoutManager = LinearLayoutManager(requireActivity())

        binding.homeLists.layoutManager = layoutManager
        binding.homeLists.itemAnimator = DefaultItemAnimator()
        binding.homeLists.setHasFixedSize(true)
        binding.homeLists.itemAnimator = null
        binding.homeLists.itemAnimator?.changeDuration = 0
        binding.homeLists.setItemViewCacheSize(20)
        binding.homeLists.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                if (!recyclerView.canScrollVertically(1) && dy > 0) {
                    //send event to firebase
                    viewModel.sendHomeScreenEndListEvent()
                }
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                try {
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    }
                } catch (e: Exception) {
                    Logger.e(e)
                }
            }
        })

        binding.serverErrorLayout?.tryAgainButton?.setVidzyClickListener {
            viewModel.loadHomeData()
        }

        binding.searchBox.searchVideoEditText.setOnKeyListener { view, keyCode, keyEvent ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && keyEvent.action == KeyEvent.ACTION_UP) {
                //do something.
                searchForTheWord()
                true
            } else false
        }

        binding.searchBox.clearTextIcon.setVidzyClickListener {
            binding.searchBox?.searchVideoEditText?.hint =
                getString(R.string.home_page_edit_text_hint)
            binding.searchBox?.searchVideoEditText?.text?.clear()
            binding.searchNotFoundLayout?.root?.gone()
            binding.homeLists.adapter = homeAdapter
            binding.homeLists.layoutManager = LinearLayoutManager(requireContext())
            binding.homeLists.show()
            viewModel.changeSearchButtonState(HomeViewModel.SearchButtonMode.SEARCH_READY)
            viewModel.changePageState(HomeViewModel.PageState.VIDEOS)
        }

/*        binding.btnBuySubscription?.setVidzyClickListener {
            viewModel.clickOnPremiumIconHomePage()
            SubscriptionActivity.showSubscription(
                requireActivity(),
                BuildConfig.PAYMENT_REDIRECT_URL
            )
        }*/

        homeAdapter = HomeVideosAdapter(arrayListOf(),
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

                        SingleVideoActivity.showVideo(requireActivity(), video)
                    }

                    video.isSeason() -> GridVideoListActivity.showSeasonActivity(
                        requireActivity(),
                        video.entityId,
                        video.title
                    )

                    video.isSerial() -> {
                        if (viewModel.isSearchedState()) {
                            viewModel.clickOnSerialSearchedHomeEvent(video.title)
                        } else {
                            viewModel.clickOnSerialHomeEvent(video.title)
                        }
                        SerialActivity.showSerial(
                            requireActivity(), serial = video
                        )
                    }
                }
            }, onMoreItemClick = {
                if (it.isFilmGroup()) {
                    viewModel.sendClickOnFilmIconHomePage()
                    FilmsActivity.showMoviesActivity(requireActivity())
                }

                if (it.isSerialGroup()) {
                    viewModel.sendClickOnCollectionIconHomePage()
                    CollectionActivity.showCollectionActivity(requireActivity())
                }
            }, onCharacterClick = {
                // got to character page
                GridVideoListActivity.showCharacterVideosActivity(requireActivity(), it)
            })

        val rowCount = if (resources.configuration.orientation == ORIENTATION_LANDSCAPE) 4 else 2
        val itemWidth: Int = requireActivity().windowManager.defaultDisplay?.let {
            (it.width - rowCount * (2 * resources.getDimensionPixelSize(
                R.dimen.margin_padding_small
            )) - resources.getDimensionPixelSize(
                R.dimen.margin_padding_xxNormal
            )) / rowCount

        } ?: run { 100 }
        searchedAdapter = SearchedHomeAdapter(itemWidth, mutableListOf(), onClick = { video ->
            when {
                video.isVideo() -> {
                    SingleVideoActivity.showVideo(requireActivity(), video)
                }

                video.isSeason() -> GridVideoListActivity.showSeasonActivity(
                    requireActivity(),
                    video.entityId,
                    video.title
                )

                video.isSerial() -> SerialActivity.showSerial(
                    requireActivity(),
                    video
                )
            }
        }, requireContext())

        binding.homeLists.adapter = homeAdapter

        binding.searchBox.voiceSearchIcon.setVidzyClickListener {
            requireActivity().hideKeyboard(binding.searchBox.searchVideoEditText)
            if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
                Toaster.message(requireContext(), "تشخیص صدا فعال نیست")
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

        binding.searchBox.searchVideoEditText.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus)
                binding.searchBox.searchVideoEditText.showSoftKey(requireActivity())
        }

        binding.searchBox.searchVideoEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrEmpty()) {
                    if (viewModel.pageState.value == HomeViewModel.PageState.SEARCHED) {
                        /*                        binding.homeLists.adapter = homeAdapter
                                                binding.homeLists.layoutManager = LinearLayoutManager(requireContext())
                                                binding.homeLists.show()*/
                        viewModel.changeSearchButtonState(HomeViewModel.SearchButtonMode.SEARCH_READY)
                        viewModel.changePageState(HomeViewModel.PageState.VIDEOS)
                    }
                }
            }

        })

        binding.searchBox.searchVideoIcon.setVidzyClickListener {
            viewModel.searchButtonMode.value?.let {
                when (it) {
                    HomeViewModel.SearchButtonMode.SEARCH_READY -> {
                        searchForTheWord()
                    }

                    HomeViewModel.SearchButtonMode.CLEAR_READY -> {
                        binding.searchBox?.searchVideoEditText?.hint =
                            getString(R.string.home_page_edit_text_hint)
                        binding.searchBox?.searchVideoEditText?.text?.clear()
                        binding.homeLists.adapter = homeAdapter
                        binding.homeLists.layoutManager = LinearLayoutManager(requireContext())
                        binding.homeLists.show()
                        viewModel.changeSearchButtonState(HomeViewModel.SearchButtonMode.SEARCH_READY)
                        viewModel.changePageState(HomeViewModel.PageState.VIDEOS)
                    }
                }
            }
        }

        binding.moviesHolder?.setVidzyClickListener {
            viewModel.sendClickOnFilmIconHomePage()
            FilmsActivity.showMoviesActivity(requireActivity())
        }

        binding.serialsHolder?.setVidzyClickListener {
            viewModel.sendClickOnFilmIconHomePage()
            CollectionActivity.showCollectionActivity(requireActivity())
        }

        binding.premiumHolder?.setVidzyClickListener {
            SubscriptionActivity.showSubscription(
                requireActivity(),
                BuildConfig.PAYMENT_REDIRECT_URL
            )
        }

        binding.playBannerHolder?.setVidzyClickListener {
            binding.bannersList.apply {
                val item = getData()?.get(currentPosition)
                item?.caption?.let {
                    handleBannerAction(it)
                }
            }
        }


        binding.homeLists.setHasFixedSize(false)
        binding.homeLists.setOnFocusChangeListener { v, hasFocus ->
            if (!hasFocus) {
                binding.homeLists.post {
                    binding.homeLists.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
                }
            }
        }

    }

    private fun handleBannerAction(bannerLink: String) {
        if (!bannerLink.isNullOrEmpty()) {
            if (bannerLink.contains(DEEPLINK_DOMAIN)) {
                activity?.handleDeepLink(
                    bannerLink,
                    Uri.parse(bannerLink),
                    onBuyingSubscription = {})
            } else {
                activity?.openUrlInBrowser(bannerLink)
            }
        }
    }


    private fun searchForTheWord(searchType: String = "keyboard") {
        binding.searchBox?.searchVideoEditText?.text.toString().let { word ->
            searchedAdapter?.clear()
            removeSystemUi(requireActivity().window)
            requireActivity().closeSoftKey()
            viewModel.searchTheWord(word, searchType)
        }
    }

    fun toggleBannersVisibility(show: Boolean) {
        if (show) {
            binding.bannersList.show()
            binding.playBannerIcon?.show()
            binding.playBannerTitle?.show()
            binding.playBannerHolder?.show()
            binding.bottomShadowHolder?.show()
            binding.topShadowHolder?.show()
        } else {
            binding.bannersList.gone()
            binding.playBannerIcon?.gone()
            binding.playBannerTitle?.gone()
            binding.playBannerHolder?.gone()
            binding.bottomShadowHolder?.gone()
            binding.topShadowHolder?.gone()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)


        if (requestCode == RQ_SPEECH_REC && resultCode == Activity.RESULT_OK) {
            val res = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            res?.get(0).toString()
            res?.get(0)?.let {
                binding.searchBox.searchVideoEditText.setText(it)
                searchedAdapter?.clear()
                viewModel.searchTheWord(it, "voice")
            }
        }
    }


    private fun isPlayable(url: String?): Boolean {
        return url?.contains("films") ?: kotlin.run { false }
    }


}