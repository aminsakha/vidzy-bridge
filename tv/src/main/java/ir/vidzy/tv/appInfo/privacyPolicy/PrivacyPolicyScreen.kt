package ir.vidzy.tv.appInfo.privacyPolicy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.appInfo.privacyPolicy.PrivacyPolicyViewModel.Event
import ir.vidzy.tv.appInfo.privacyPolicy.PrivacyPolicyViewModel.State
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.loading.Loading
import ir.vidzy.tv.common.ext.htmlToString
import ir.vidzy.tv.common.ext.onDataComposable
import ir.vidzy.tv.common.ext.onLoadingComposable
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect

@Composable
fun PrivacyPolicyScreen() {
    val vm = hiltViewModel<PrivacyPolicyViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val toast = LocalToast.current

    LaunchedEffect(Unit) { vm.onLaunch() }

    SingleEventEffect(sideEffectFlow = vm.events) { event ->
        when (event) {
            is Event.Toast -> toast.showToast(event.message)
        }
    }

    PrivacyPolicyContent(state = state)
}

@Composable
private fun PrivacyPolicyContent(state: State) {
    MainBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 60.dp)
                .padding(vertical = 30.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = stringResource(R.string.privacy_page_title),
                style = VidzyTheme.typography.titleLarge,
                color = VidzyTheme.colors.textOnPrimary,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            state.privacyPolicy.onDataComposable {
                Text(
                    text = it.htmlToString().toString(),
                    modifier = Modifier.fillMaxWidth(),
                    style = VidzyTheme.typography.paragraphSmall,
                    color = VidzyTheme.colors.textOnPrimary,
                )
            }

            state.privacyPolicy.onLoadingComposable { Loading() }
        }
    }
}
