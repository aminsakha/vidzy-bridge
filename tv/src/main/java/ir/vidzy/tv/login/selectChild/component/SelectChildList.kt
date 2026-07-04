package ir.vidzy.tv.login.selectChild.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.vidzy.tv.login.selectChild.component.model.SelectChildModel

@Composable
fun SelectChildList(childList: List<SelectChildModel>, onSelectedChild: (ssoId: Long) -> Unit) {
    LazyRow(modifier = Modifier.fillMaxWidth(0.9f), horizontalArrangement = Arrangement.Center) {
        items(childList.size) { SelectChildItem(childList[it]) { ssoId -> onSelectedChild(ssoId) } }
    }
}
