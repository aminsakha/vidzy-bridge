package ir.vidzy.tv.coreUi.component.dialogs

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.Primary500

@Composable
fun Boolean.EmptyState(
    @DrawableRes image: Int? = R.drawable.ic_no_data,
    @StringRes title: Int? = R.string.empty_state_desc_text,
    @StringRes description: Int? = null
) {

    if (this)
        Column(
            modifier = Modifier
                .background(Primary500),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            image?.let {
                Image(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(170.dp)
                )
            }

            title?.let {
                Text(
                    text = stringResource(it),
                    style = AppTextStyles.textWhiteBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            description?.let {
                Text(
                    text = stringResource(it),
                    style = AppTextStyles.textWhite,
                    textAlign = TextAlign.Center
                )
            }

        }

}

@PreviewLightDark
@Composable
fun EmptyStatePreview() {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        true.EmptyState()
    }
}