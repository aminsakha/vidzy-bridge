package ir.vidzy.tv.profile.components

import androidx.compose.runtime.Composable
import ir.vidzy.tv.profile.components.model.ChildrenItemModel

@Composable
fun ChildrenList(children: List<ChildrenItemModel>, onItemClick: (Long) -> Unit) {
    children.forEachIndexed { index, child ->
        ChildrenListItem(
            data = child,
            isLastIndex = index == children.size - 1,
            onItemClick = onItemClick,
        )
    }
}
