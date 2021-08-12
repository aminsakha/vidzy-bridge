package ir.vidzy.data.model.response

data class AvatarCat(val name: String, val id: Int, val avatars: MutableList<AvatarItem>)

data class AvatarItem(val picture: String, val thumbnail: String)