package ir.kidzyland.data.models.response


data class AvatarCat(val packageName: String?, val avatars: MutableList<AvatarItem>)

data class AvatarItem(val picture: String, val thumbnail: String, val imageHash: String)