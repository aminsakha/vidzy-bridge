package ir.kidzyland.domain.models

data class Family(
    val relationId: Int,
    val userId: Int,
    val name: String?,
    val type: FamilyMemberType,
    val lastName: String?,
    val nickname: String?,
    val username: String
)

enum class FamilyMemberType(val type: Int) {
    CHILD(0),
    SPOUSE(1)
}

open class UserMetaData(val userId: Long, val nickName: String?, val avatar: String?, val timestamp : Long = System.currentTimeMillis())

class GameMetaData(
    userId: Long,
    nickName: String?,
    avatar: String?,
    val highScore: Int?,
    val gameId: Int?,
    val gameName: String?,
    val gameImage: String?,
) : UserMetaData(userId, nickName, avatar)

class StickerMetaData(
    userId: Long,
    nickName: String?,
    avatar: String?,
    val stickerHash: String
) : UserMetaData(userId, nickName, avatar)