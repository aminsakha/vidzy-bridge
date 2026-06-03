package ir.kidzyland.core.ui.components.filecard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.progress.ParandeLinearProgress
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeFileCardState {
    Error,
    Success,
    Linear,
}

@Composable
fun ParandeFileCard(
    fileName: String,
    state: ParandeFileCardState,
    modifier: Modifier = Modifier,
    progress: Float = 0.5f,
    showDeleteIcon: Boolean = true,
    showFileIcon: Boolean = true,
    onDeleteClick: (() -> Unit)? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val colors = ParandeTheme.colors
    val shape = RoundedCornerShape(4.dp)

    Column(
        modifier =
            modifier
                .width(474.dp)
                .height(132.dp)
                .clip(shape)
                .background(colors.surfaceBackground, shape)
                .border(1.dp, colors.borderDefault, shape)
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        HeaderRow(
            fileName = fileName,
            showDeleteIcon = showDeleteIcon,
            onDeleteClick = onDeleteClick,
        )

        StatusRow(
            state = state,
            showFileIcon = showFileIcon,
        )

        BottomRow(
            state = state,
            progress = progress,
            modifier = Modifier.weight(1f),
            onActionClick = onActionClick,
        )
    }
}

@Composable
private fun HeaderRow(
    fileName: String,
    showDeleteIcon: Boolean,
    onDeleteClick: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = fileName,
            style =
                ParandeTheme.typography.titleMedium.copy(
                    color = ParandeTheme.colors.textOnSurface,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Right,
                ),
            maxLines = 1,
        )

        if (showDeleteIcon) {
            Icon(
                modifier =
                    Modifier
                        .size(32.dp)
                        .clickable(enabled = onDeleteClick != null) { onDeleteClick?.invoke() }
                        .padding(4.dp),
                painter = painterResource(R.drawable.ic_parande_delete),
                contentDescription = null,
                tint = ParandeTheme.colors.brandPrimary,
            )
        } else {
            Spacer(modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun StatusRow(
    state: ParandeFileCardState,
    showFileIcon: Boolean,
) {
    val statusColor = state.statusColor()

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showFileIcon) {
            Icon(
                modifier = Modifier.size(32.dp),
                painter = painterResource(R.drawable.ic_parande_upload_file),
                contentDescription = null,
                tint = statusColor,
            )
        }

        Text(
            text = state.statusText,
            style =
                ParandeTheme.typography.labelSmall.copy(
                    color = statusColor,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Right,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun BottomRow(
    state: ParandeFileCardState,
    progress: Float,
    modifier: Modifier = Modifier,
    onActionClick: (() -> Unit)?,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .wrapContentHeight(unbounded = true),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            ParandeFileCardState.Error ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "لطفا دوباره صدات رو برامون بفرست",
                        style =
                            ParandeTheme.typography.labelSmall.copy(
                                color = ParandeTheme.colors.error,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )

                    CardActionButton(
                        modifier = Modifier,
                        text = "ارسال مجدد",
                        state = state,
                        onClick = onActionClick,
                    )
                }

            ParandeFileCardState.Success ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    CardActionButton(
                        modifier = Modifier.padding(bottom = 16.dp),
                        text = "ارسال صدا",
                        state = state,
                        onClick = onActionClick,
                    )
                }

            ParandeFileCardState.Linear ->
                ParandeLinearProgress(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth(),
                )
        }
    }
}

@Composable
private fun CardActionButton(
    modifier: Modifier,
    text: String,
    state: ParandeFileCardState,
    onClick: (() -> Unit)?,
) {
    ParandeButton(
        modifier = modifier.width(140.dp),
        text = text,
        onClick = { onClick?.invoke() },
        style = state.actionButtonStyle,
        buttonSpec = ParandeButtonSpec.Small,
        enabled = onClick != null,
        leadingIcon = if (state == ParandeFileCardState.Error) R.drawable.ic_parande_redo else null,
    )
}

private val ParandeFileCardState.actionButtonStyle: ParandeButtonStyle.Text
    get() =
        when (this) {
            ParandeFileCardState.Success -> ParandeButtonStyle.Filled.Primary
            else -> ParandeButtonStyle.Filled.Secondary
        }

private val ParandeFileCardState.statusText: String
    get() =
        when (this) {
            ParandeFileCardState.Error -> "خطا در بارگزاری"
            ParandeFileCardState.Success -> "با موفقیت انجام شد"
            ParandeFileCardState.Linear -> "50  ثانیه باقی مانده"
        }

@Composable
private fun ParandeFileCardState.statusColor(): Color =
    when (this) {
        ParandeFileCardState.Error -> ParandeTheme.colors.error
        ParandeFileCardState.Success -> ParandeTheme.colors.success
        ParandeFileCardState.Linear -> ParandeTheme.colors.textBrand
    }

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 520, heightDp = 860)
@Composable
private fun ParandeFileCardLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            ParandeFileCard(
                fileName = "نام فایل - خطا با دکمه فعال",
                state = ParandeFileCardState.Error,
                onActionClick = {},
            )
            ParandeFileCard(
                fileName = "نام فایل - خطا با دکمه غیرفعال",
                state = ParandeFileCardState.Error,
                onActionClick = null,
            )
            ParandeFileCard(
                fileName = "نام فایل - موفق با دکمه فعال",
                state = ParandeFileCardState.Success,
                onActionClick = {},
            )
            ParandeFileCard(
                fileName = "نام فایل - موفق با دکمه غیرفعال",
                state = ParandeFileCardState.Success,
                onActionClick = null,
            )
            ParandeFileCard(
                fileName = "نام فایل - در حال بارگذاری",
                state = ParandeFileCardState.Linear,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67, widthDp = 520, heightDp = 860)
@Composable
private fun ParandeFileCardDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            ParandeFileCard(
                fileName = "نام فایل - خطا با دکمه فعال",
                state = ParandeFileCardState.Error,
                onActionClick = {},
            )
            ParandeFileCard(
                fileName = "نام فایل - خطا با دکمه غیرفعال",
                state = ParandeFileCardState.Error,
                onActionClick = null,
            )
            ParandeFileCard(
                fileName = "نام فایل - موفق با دکمه فعال",
                state = ParandeFileCardState.Success,
                onActionClick = {},
            )
            ParandeFileCard(
                fileName = "نام فایل - موفق با دکمه غیرفعال",
                state = ParandeFileCardState.Success,
                onActionClick = null,
            )
            ParandeFileCard(
                fileName = "نام فایل - در حال بارگذاری",
                state = ParandeFileCardState.Linear,
            )
        }
    }
}
