package ir.vidzy.data.model.response

data class AvatarCat(val packageName: String,val avatars: MutableList<AvatarItem>)

data class AvatarItem(val picture: String, val thumbnail: String)