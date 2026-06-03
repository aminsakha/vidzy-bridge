package ir.kidzyland.core.ui.components.textfield

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeTextFieldState {
    Default,
    Active,
    Error,
    Success,
}

@Composable
fun ParandeTextField(
    text: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    state: ParandeTextFieldState = ParandeTextFieldState.Default,
) {
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier =
            modifier
                .width(190.dp)
                .height(60.dp)
                .clip(shape)
                .background(ParandeTheme.colors.surfaceBackground, shape)
                .border(1.dp, state.borderColor(), shape)
                .padding(10.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        Text(
            text = text.takeIf { it.isNotBlank() } ?: placeholder,
            style =
                ParandeTheme.typography.labelSmall.copy(
                    color = state.textColor(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 10.sp,
                    textAlign = TextAlign.Right,
                ),
            maxLines = 1,
        )
    }
}

@Composable
private fun ParandeTextFieldState.borderColor(): Color =
    when (this) {
        ParandeTextFieldState.Error -> ParandeTheme.colors.error
        ParandeTextFieldState.Success -> ParandeTheme.colors.success
        ParandeTextFieldState.Default,
        ParandeTextFieldState.Active -> ParandeTheme.colors.borderDefault
    }

@Composable
private fun ParandeTextFieldState.textColor(): Color =
    when (this) {
        ParandeTextFieldState.Active -> ParandeTheme.colors.textBrand
        ParandeTextFieldState.Default,
        ParandeTextFieldState.Error,
        ParandeTextFieldState.Success -> ParandeTheme.colors.textDisable
    }

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 240, heightDp = 320)
@Composable
private fun ParandeTextFieldLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ParandeTextField(
                text = "",
                placeholder = "نوشتن",
                state = ParandeTextFieldState.Default,
            )
            ParandeTextField(
                text = "متن نوشته شده",
                placeholder = "نوشتن",
                state = ParandeTextFieldState.Active,
            )
            ParandeTextField(
                text = "",
                placeholder = "نوشتن",
                state = ParandeTextFieldState.Error,
            )
            ParandeTextField(
                text = "",
                placeholder = "نوشتن",
                state = ParandeTextFieldState.Success,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67, widthDp = 240, heightDp = 320)
@Composable
private fun ParandeTextFieldDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ParandeTextField(
                text = "",
                placeholder = "نوشتن",
                state = ParandeTextFieldState.Default,
            )
            ParandeTextField(
                text = "متن نوشته شده",
                placeholder = "نوشتن",
                state = ParandeTextFieldState.Active,
            )
            ParandeTextField(
                text = "",
                placeholder = "نوشتن",
                state = ParandeTextFieldState.Error,
            )
            ParandeTextField(
                text = "",
                placeholder = "نوشتن",
                state = ParandeTextFieldState.Success,
            )
        }
    }
}
