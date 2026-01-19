package ir.vidzy.tv.profile.components.model

import ir.vidzy.domain.model.User

data class ChildrenItemModel(
    val id: Long,
    val name: String?,
    val avatar: String?
)

internal fun User.toChildrenItemModel(): ChildrenItemModel = ChildrenItemModel(
    id = ssoId,
    name = name,
    avatar = avatar
)
