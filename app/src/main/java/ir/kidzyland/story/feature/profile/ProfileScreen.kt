package ir.kidzyland.story.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.feature.profile.component.GuestProfileCard
import ir.kidzyland.story.feature.profile.component.UserProfileCard

@Composable
fun ProfileScreenRoot(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            ProfileContract.Effect.NavigateToLogin -> onNavigateToLogin()
        }
    }
    ProfileScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
private fun ProfileScreen(
    state: ProfileContract.State,
    onAction: (ProfileContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(
            modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground),
        ) {
            Box(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight).padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (state.isGuest) {
                    GuestProfileCard(onLoginClick = { onAction(ProfileContract.Action.LoginClicked) })
                } else {
                    UserProfileCard(
                        state = state,
                    )
                }
            }
        }
    }
}

@Preview(name = "پروفایل مهمان", widthDp = 360, heightDp = 680, locale = "fa")
@Preview(name = "پروفایل مهمان ـ متن بزرگ", widthDp = 320, heightDp = 480, fontScale = 1.5f, locale = "fa")
@Composable
private fun GuestProfileScreenPreview() {
    ProvideParandeTheme {
        ProfileScreen(state = ProfileContract.State(isGuest = true), onAction = {})
    }
}

@Preview(name = "پروفایل کاربر", widthDp = 360, heightDp = 680, locale = "fa")
@Composable
private fun UserProfileScreenPreview() {
    ProvideParandeTheme {
        ProfileScreen(
            state = ProfileContract.State(isGuest = false, name = "آراد", ssoId = 123456),
            onAction = {},
        )
    }
}
