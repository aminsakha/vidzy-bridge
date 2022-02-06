package ir.kidzyland.domain.models

data class AvatarCategory(val name: String?, val imageHash: String, val avatars: List<Avatar>)

data class Avatar(val imageHash: String)