package ir.vidzy.app.feature.search

import android.app.Activity
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import ir.kidzyland.core.ui.components.search.VidzySearchBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.search.SearchContract.Action
import ir.vidzy.app.feature.search.SearchContract.Effect
import ir.vidzy.app.feature.search.SearchContract.SearchContentState
import ir.vidzy.app.feature.search.SearchContract.State
import ir.vidzy.app.feature.search.component.SearchResultsContent
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.flowOf

@Composable
fun SearchScreenRoot(
    viewModel: SearchViewModel,
    onNavigateToVideo: (Long) -> Unit,
    onNavigateToSerial: (Long) -> Unit,
    onNavigateToSeason: (Long, String) -> Unit,
    onShowError: (String) -> Unit,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val results = viewModel.searchResults.collectAsLazyPagingItems()
    val onAction = viewModel::onAction
    val voiceSearchLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
            result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.let { onAction(Action.VoiceSearchResult(it)) }
        }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            Effect.StartVoiceSearch -> {
                focusManager.clearFocus()
                keyboardController?.hide()
                if (SpeechRecognizer.isRecognitionAvailable(context)) {
                    voiceSearchLauncher.launch(
                        createVoiceSearchIntent(
                            context.getString(R.string.voice_detection_video_name),
                        ),
                    )
                } else {
                    onAction(Action.VoiceSearchUnavailable)
                }
            }

            is Effect.NavigateToVideo -> onNavigateToVideo(effect.entityId)
            is Effect.NavigateToSerial -> onNavigateToSerial(effect.entityId)
            is Effect.NavigateToSeason -> onNavigateToSeason(effect.entityId, effect.title)
            is Effect.ShowError -> onShowError(effect.message.asString(context))
        }
    }

    val refreshState = results.loadState.refresh
    val itemCount = results.itemCount
    LaunchedEffect(state.query.isBlank(), refreshState, itemCount) {
        onAction(Action.PagingStateChanged(refreshState = refreshState, itemCount = itemCount))
    }

    SearchScreen(state = state, results = results, onAction = onAction)
}

@Composable
internal fun SearchScreen(
    state: State,
    results: LazyPagingItems<Video>,
    onAction: (Action) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(modifier = Modifier
        .fillMaxSize()
        .background(VidzyTheme.colors.surfaceBackground)) {
        Image(
            painter = painterResource(R.mipmap.bg_background_page_shadow),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f)
                .align(Alignment.BottomCenter),
            contentScale = ContentScale.FillBounds,
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 30.dp, end = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                VidzySearchBar(
                    value = state.query,
                    onValueChange = { onAction(Action.QueryChanged(it)) },
                    placeholder = stringResource(R.string.home_page_edit_text_hint),
                    showClear = state.query.isNotEmpty(),
                    onClearClick = { onAction(Action.QueryChanged("")) },
                    onMicClick = { onAction(Action.VoiceSearchClicked) },
                    onSearchClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        onAction(Action.SearchClicked)
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions =
                        KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                onAction(Action.SearchClicked)
                            },
                        ),
                )
            }

            Box(modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 16.dp)) {
                SearchResultsContent(
                    state = state,
                    results = results,
                    onResultClick = { onAction(Action.ResultClicked(it)) },
                )
            }
        }
    }
}

private val previewResults =
    listOf(
        previewVideo(1, ProductType.Film, "پسر دلفینی"),
        previewVideo(2, ProductType.Serial, "مهمونی"),
        previewVideo(3, ProductType.Season, "فصل اول"),
        previewVideo(4, ProductType.Episode, "قسمت تازه"),
    )

private fun previewVideo(entityId: Long, type: ProductType, name: String) =
    Video(
        postId = 0,
        entityId = entityId,
        type = type,
        name = name,
        description = null,
        thumbnail = null,
        isFaved = false,
        videoHash = null,
        ageRange = null,
        duration = null,
        desktopCover = null
    )

@Preview(name = "Search Results", showBackground = true, device = "id:pixel_5")
@Composable
private fun SearchScreenPreview() {
    ProvideVidzyTheme {
        val results =
            remember { flowOf(PagingData.from(previewResults)) }.collectAsLazyPagingItems()
        SearchScreen(
            state =
                State(
                    query = "کارتون",
                    contentState = SearchContentState.Success,
                ),
            results = results,
            onAction = {},
        )
    }
}

@Preview(name = "Search Empty", showBackground = true, device = "id:pixel_5")
@Composable
private fun SearchEmptyScreenPreview() {
    ProvideVidzyTheme {
        val results =
            remember { flowOf(PagingData.empty<Video>()) }.collectAsLazyPagingItems()
        SearchScreen(
            state =
                State(
                    query = "ناپیدا",
                    contentState = SearchContentState.Empty,
                ),
            results = results,
            onAction = {},
        )
    }
}
