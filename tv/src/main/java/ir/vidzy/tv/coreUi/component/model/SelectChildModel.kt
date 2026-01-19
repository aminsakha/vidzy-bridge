package ir.vidzy.tv.coreUi.component.model

import ir.vidzy.domain.model.User

data class SelectChildModel(
    val ssoId: Long,
    val name: String?,
    val avatar: String?
)

fun User.toSelectChildModel(): SelectChildModel = SelectChildModel(
    ssoId = ssoId,
    name = name,
    avatar = avatar
)
