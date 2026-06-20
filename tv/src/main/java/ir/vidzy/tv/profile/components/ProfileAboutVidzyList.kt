package ir.vidzy.tv.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.model.AboutVidzyItemModel

@Composable
fun ProfileAboutVidzyList(onItemClick: (Int) -> Unit, onLogoutClick: () -> Unit) {

    val aboutItemList =
        listOf(
            AboutVidzyItemModel(
                id = 0,
                title = R.string.profile_about_page,
                icon = R.drawable.ic_about_us,
            ),
            AboutVidzyItemModel(
                id = 1,
                title = R.string.profile_privacy,
                icon = R.drawable.ic_privacy,
            ),
            AboutVidzyItemModel(
                id = 2,
                title = R.string.profile_log_out,
                icon = R.drawable.ic_logout,
            ),
        )

    VidzyDialog(modifier = Modifier
        .fillMaxWidth(0.5f)
        .height(50.dp)) {
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(aboutItemList.size) {
                ProfileAboutVidzyItem(aboutItemList[it]) { id ->
                    if (id == 2) onLogoutClick() else onItemClick(id)
                }
            }
        }
    }
}
