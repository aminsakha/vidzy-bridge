package ir.kidzyland.core.ui.components.profile

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class ParandeProfileUser(
    val ssoId: Long,
    val name: String?,
    val avatar: String?,
    val age: Int?,
    val userType: ParandeProfileUserType,
    val isAuthorized: Boolean,
    val phoneNumber: String?,
)

enum class ParandeProfileUserType {
    Child,
    Parent,
}

enum class ParandeProfileSelectorSize(
    val width: Dp,
    val maxChildrenInRow: Int,
) {
    Small(
        width = 480.dp,
        maxChildrenInRow = 2,
    ),
    Medium(
        width = 656.dp,
        maxChildrenInRow = 3,
    ),
}

enum class ParandeProfileSelectorState {
    Authorized,
    Stranger,
}
