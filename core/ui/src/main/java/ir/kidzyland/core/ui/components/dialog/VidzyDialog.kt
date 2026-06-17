package ir.kidzyland.core.ui.components.dialog

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ir.kidzyland.core.ui.components.surface.VidzySurface
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyDialogSize(val width: Dp, val height: Dp) {
  Small(width = 328.dp, height = 180.dp),
  Medium(width = 328.dp, height = 370.dp),
  Large(width = 475.dp, height = 270.dp),
  Giant(width = 475.dp, height = 400.dp);

  val contentPadding: Dp
    get() =
      when (this) {
        Small,
        Medium -> 8.dp

        Large,
        Giant -> 16.dp
      }
}

@Composable
fun VidzyDialog(
  modifier: Modifier = Modifier,
  size: VidzyDialogSize = VidzyDialogSize.Small,
  onDismissRequest: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  if (onDismissRequest != null) {
    Dialog(onDismissRequest = onDismissRequest) {
      VidzySurface(modifier = modifier.height(size.height).width(size.width), content = content)
    }
  } else {
    VidzySurface(modifier = modifier, content = content)
  }
}

@Preview(showBackground = true, backgroundColor = 0xFFE3E3E3, widthDp = 860, heightDp = 640)
@Composable
private fun VidzyDialogLightPreview() {
  ProvideVidzyTheme {
    Row(
      modifier = Modifier.padding(20.dp),
      horizontalArrangement = Arrangement.spacedBy(28.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        listOf(VidzyDialogSize.Small, VidzyDialogSize.Medium).forEach { size ->
          VidzyDialog(size = size) {
            Box(
              modifier = Modifier.fillMaxSize().padding(size.contentPadding),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "محتوای نمونه",
                style =
                  VidzyTheme.typography.titleMedium.copy(
                    color = VidzyTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                  ),
                maxLines = 1,
              )
            }
          }
        }
      }
      Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        listOf(VidzyDialogSize.Large, VidzyDialogSize.Giant).forEach { size ->
          VidzyDialog(size = size) {
            Box(
              modifier = Modifier.fillMaxSize().padding(size.contentPadding),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "محتوای نمونه",
                style =
                  VidzyTheme.typography.titleMedium.copy(
                    color = VidzyTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                  ),
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}
