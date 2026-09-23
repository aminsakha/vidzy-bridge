package ir.vidzy.app.feature.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.home.HomeContract.Action
import ir.vidzy.app.feature.home.HomeContract.Effect
import ir.vidzy.app.feature.home.HomeContract.State
import ir.vidzy.app.feature.home.component.HomeBannerCarousel
import ir.vidzy.app.feature.home.component.HomeBuySubscriptionButton
import ir.vidzy.app.feature.home.component.HomeErrorContent
import ir.vidzy.app.feature.home.component.HomeLoadingSkeleton
import ir.vidzy.app.feature.home.component.HomeSectionContentDecider
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.home.HomeSection
import ir.vidzy.domain.model.home.HomeSectionEntity
import ir.vidzy.domain.model.home.HomeSectionType

@Composable
fun HomeScreenRoot(
    viewModel: HomeViewModel,
    onNavigateToBanner: (String) -> Unit,
    onNavigateToCharacter: (String) -> Unit,
    onNavigateToFilm: (Long) -> Unit,
    onNavigateToSerial: (Long) -> Unit,
    onNavigateToContent: (Long) -> Unit,
    onNavigateToFilms: () -> Unit,
    onNavigateToSerials: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToContentList: (String, String?) -> Unit,
    onShowError: (String) -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            is Effect.NavigateToBanner -> onNavigateToBanner(effect.link)
            is Effect.NavigateToCharacter -> onNavigateToCharacter(effect.characterName)
            is Effect.NavigateToFilm -> onNavigateToFilm(effect.entityId)
            is Effect.NavigateToSerial -> onNavigateToSerial(effect.entityId)
            is Effect.NavigateToContent -> onNavigateToContent(effect.entityId)
            Effect.NavigateToFilms -> onNavigateToFilms()
            Effect.NavigateToSerials -> onNavigateToSerials()
            Effect.NavigateToSubscription -> onNavigateToSubscription()
            is Effect.NavigateToContentList ->
                onNavigateToContentList(effect.typeId, effect.tagName)

            is Effect.ShowError -> onShowError(effect.message.asString(context))
        }
    }

    HomeScreen(state = state, onAction = onAction)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreen(
    state: State,
    onAction: (Action) -> Unit,
) {
    val visibleSections = state.sections.filterNot { it.type == HomeSectionType.Unknown }
    val presentation =
        when {
            state.isInitialLoading || state.isRetrying -> HomePresentation.LOADING
            state.shouldShowFailure -> HomePresentation.ERROR
            else -> HomePresentation.CONTENT
        }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { onAction(Action.Refresh) },
        modifier =
            Modifier
                .fillMaxSize()
                .background(VidzyTheme.colors.surfaceBackground),
    ) {
        HomeBackground()

        Crossfade(
            targetState = presentation,
            modifier = Modifier.fillMaxSize(),
            label = "Home presentation",
        ) { targetPresentation ->
            when (targetPresentation) {
                HomePresentation.LOADING -> HomeLoadingSkeleton()
                HomePresentation.ERROR ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        HomeErrorContent(
                            onRetryClick = { onAction(Action.Retry) },
                        )
                    }

                HomePresentation.CONTENT ->
                    HomeContent(
                        state = state,
                        visibleSections = visibleSections,
                        onAction = onAction,
                    )
            }
        }
    }
}

private enum class HomePresentation {
    LOADING,
    ERROR,
    CONTENT,
}

@Composable
private fun HomeContent(
    state: State,
    visibleSections: List<HomeSection>,
    onAction: (Action) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                bottom = dimensionResource(R.dimen.main_bottom_navigation_content_padding)
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(
            key = "home_banners",
        ) {
            Column(
                modifier =
                    Modifier.padding(
                        bottom = if (visibleSections.isNotEmpty()) 8.dp else 0.dp,
                    ),
            ) {
                HomeBannerCarousel(
                    banners = state.banners,
                    onBannerClick = { onAction(Action.BannerClicked(it)) },
                )

                if (state.showBuySubscriptionButton) {
                    HomeBuySubscriptionButton(
                        onClick = { onAction(Action.BuySubscriptionClicked) },
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 16.dp,
                                    top = 16.dp,
                                    end = 16.dp,
                                ),
                    )
                }
            }
        }

        items(
            items = visibleSections,
            key = {
                "${it.type.name}:${it.typeId}:${it.title}"
            },
        ) { section ->
            HomeSectionContentDecider(
                section = section,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun HomeBackground() {
    Box(modifier = Modifier
        .fillMaxSize()
        .background(color = VidzyTheme.colors.surfaceBackground)) {

        Image(
            painter = painterResource(R.mipmap.bg_background_page_shadow),
            contentDescription = null,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.4f)
                    .align(Alignment.BottomCenter),
            contentScale = ContentScale.FillBounds,
        )
    }
}

private val previewState =
    State(
        banners =
            listOf(
                HomeProduct(
                    entityId = 1L,
                    postId = 1L,
                    type = ProductType.Banner,
                    name = "بنر خانه",
                    description = null,
                    thumbnail = null,
                    isFaved = false,
                    videoHash = null,
                    jsonAnimationHash = null,
                    link = "vidzy://home",
                    gifHash = null,
                    ageRange = null,
                    desktopCover = null
                )
            ),
        sections =
            listOf(
                previewSection("شخصیت‌ها", HomeSectionType.Character, "characters", 1L),
                previewSection("قهرمان‌ها", HomeSectionType.Character, "characters-2", 2L),
                previewSection("فیلم‌ها", HomeSectionType.Film, "films", 3L, showMore = true),
                previewSection("سریال‌های جدید", HomeSectionType.Serial, "serials-new", 6L),
                previewSection("محتوا", HomeSectionType.Content, "content", 7L, tagName = "محتوا"),
                previewSection("خواب", HomeSectionType.Content, "609658239feb9", 8L, tagName = "خواب"),
                previewSection("نوع ناشناخته دوم", HomeSectionType.Unknown, "unknown-2", 10L),
            ),
        isInitialLoading = false,
    )

private fun previewSection(
    title: String,
    type: HomeSectionType,
    typeId: String,
    entityId: Long,
    showMore: Boolean = false,
    tagName: String? = null,
) =
    HomeSection(
        title = title,
        type = type,
        typeId = typeId,
        showMore = showMore,
        tagName = tagName,
        entities =
            listOf(
                HomeSectionEntity(
                    entityId = entityId,
                    title = title,
                    thumbnailImageHash = null,
                    imageHash = null,
                )
            ),
    )

@Preview(name = "Home Screen", showBackground = true)
@Preview(name = "Home Screen Small", showBackground = true, device = "id:Nexus S")
@Composable
private fun HomeScreenPreview() {
    ProvideVidzyTheme {
        HomeScreen(
            state = previewState,
            onAction = {},
        )
    }
}
