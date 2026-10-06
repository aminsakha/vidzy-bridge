package ir.vidzy.tv.crash

import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.dialog.DialogSizeMode
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.mainActivity.MainActivity

@Composable
fun CrashScreen(title: String, stackTrace: String) {
    val vm = hiltViewModel<CrashViewModel>()
    val activity = LocalActivity.current
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.setCrashData(title, stackTrace)
    }

    SingleEventEffect(vm.events) { event ->
        when (event) {
            CrashViewModel.Event.CloseApp -> activity?.finish()
            CrashViewModel.Event.NavToSplash -> activity?.apply {
                startActivity(
                    Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
                finish()
            }
        }
    }

    Crash(
        onConfirmClick = vm::onConfirmClick,
        onDeniedClick = vm::onDeniedClick
    )
}

@Composable
private fun Crash(
    onConfirmClick: () -> Unit = {},
    onDeniedClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        VidzyDialog(
            modifier = Modifier,
            size = VidzyDialogSize.Giant,
            sizeMode = DialogSizeMode.WrapHeight,
            onDismissRequest = {}
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.exception_catch_detail),
                    style = VidzyTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    VidzyButton(
                        text = stringResource(R.string.button_confirm_text),
                        style = VidzyButtonStyle.Text.Filled.Primary,
                        modifier = Modifier
                            .tvFocusableScale()
                            .weight(1f),
                        onClick = onConfirmClick
                    )

                    VidzyButton(
                        text = stringResource(R.string.button_cancel_text),
                        style = VidzyButtonStyle.Text.Tonal,
                        modifier = Modifier
                            .tvFocusableScale()
                            .weight(1f),
                        onClick = onDeniedClick
                    )
                }
            }
        }
    }
}

@Preview(device = "id:tv_4k")
@Composable
private fun CrashPreview() {
    ProvideVidzyTheme {
        Crash()
    }
}