package ir.kidzyland.data.models.response

data class AvatarResponse(val entities: MutableList<AvatarCat>?)

data class AvatarCat(val name: String?, val id: Int, val avatars: MutableList<AvatarItem>)

data class AvatarItem(val picture: String, val thumbnail: String)