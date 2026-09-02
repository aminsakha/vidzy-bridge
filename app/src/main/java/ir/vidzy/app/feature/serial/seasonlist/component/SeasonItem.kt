package ir.vidzy.app.feature.serial.seasonlist.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.R

@Composable
fun SeasonItem(
    index: Int,
    isSelected: Boolean,
    onSeasonClick: (Int) -> Unit
) {
    VidzyButton(
        style = if (isSelected) VidzyButtonStyle.Text.Filled.Secondary
        else VidzyButtonStyle.Text.Tonal,
        buttonSpec = VidzyButtonSpec.Medium,
        text = stringResource(R.string.serial_season_count, seasonTitles.getValue(index)),
        onClick = { onSeasonClick(index) },
        modifier = Modifier.width(130.dp)
    )
}

private val seasonTitles = mapOf(
    0 to "اول",
    1 to "دوم",
    2 to "سوم",
    3 to "چهارم",
    4 to "پنجم",
    5 to "ششم",
    6 to "هفتم",
    7 to "هشتم",
    8 to "نهم",
    9 to "دهم",
    10 to "یازدهم",
    11 to "دوازدهم",
    12 to "سیزدهم",
    13 to "چهاردهم",
    14 to "پانزدهم",
    15 to "شانزدهم",
    16 to "هفدهم",
    17 to "هجدهم",
    18 to "نوزدهم",
    19 to "بیستم",
    20 to "بیست و یکم",
    21 to "بیست و دوم",
    22 to "بیست و سوم",
    23 to "بیست و چهارم",
    24 to "بیست و پنجم",
    25 to "بیست و ششم",
    26 to "بیست و هفتم",
    27 to "بیست و هشتم",
    28 to "بیست و نهم",
    29 to "سی‌ام",
    30 to "سی و یکم",
    31 to "سی و دوم",
    32 to "سی و سوم",
    33 to "سی و چهارم",
    34 to "سی و پنجم",
    35 to "سی و ششم",
    36 to "سی و هفتم",
    37 to "سی و هشتم",
    38 to "سی و نهم",
    39 to "چهلم",
    40 to "چهل و یکم",
    41 to "چهل و دوم",
    42 to "چهل و سوم",
    43 to "چهل و چهارم",
    44 to "چهل و پنجم",
    45 to "چهل و ششم",
    46 to "چهل و هفتم",
    47 to "چهل و هشتم",
    48 to "چهل و نهم",
    49 to "پنجاهم",
    50 to "پنجاه و یکم",
    51 to "پنجاه و دوم",
    52 to "پنجاه و سوم",
    53 to "پنجاه و چهارم",
    54 to "پنجاه و پنجم",
    55 to "پنجاه و ششم",
    56 to "پنجاه و هفتم",
    57 to "پنجاه و هشتم",
    58 to "پنجاه و نهم",
    59 to "شصتم",
    60 to "شصت و یکم",
    61 to "شصت و دوم",
    62 to "شصت و سوم",
    63 to "شصت و چهارم",
    64 to "شصت و پنجم",
    65 to "شصت و ششم",
    66 to "شصت و هفتم",
    67 to "شصت و هشتم",
    68 to "شصت و نهم",
    69 to "هفتادم",
    70 to "هفتاد و یکم",
    71 to "هفتاد و دوم",
    72 to "هفتاد و سوم",
    73 to "هفتاد و چهارم",
    74 to "هفتاد و پنجم",
    75 to "هفتاد و ششم",
    76 to "هفتاد و هفتم",
    77 to "هفتاد و هشتم",
    78 to "هفتاد و نهم",
    79 to "هشتادم",
    80 to "هشتاد و یکم",
    81 to "هشتاد و دوم",
    82 to "هشتاد و سوم",
    83 to "هشتاد و چهارم",
    84 to "هشتاد و پنجم",
    85 to "هشتاد و ششم",
    86 to "هشتاد و هفتم",
    87 to "هشتاد و هشتم",
    88 to "هشتاد و نهم",
    89 to "نودم",
    90 to "نود و یکم",
    91 to "نود و دوم",
    92 to "نود و سوم",
    93 to "نود و چهارم",
    94 to "نود و پنجم",
    95 to "نود و ششم",
    96 to "نود و هفتم",
    97 to "نود و هشتم",
    98 to "نود و نهم",
    99 to "صدم"
)

@Preview
@Composable
private fun SeasonItemPreview() {
    ProvideVidzyTheme {
        Column {
            SeasonItem(index = 1, isSelected = true) {}
            Spacer(modifier = Modifier.height(12.dp))
            SeasonItem(index = 1, isSelected = false) {}
        }
    }
}