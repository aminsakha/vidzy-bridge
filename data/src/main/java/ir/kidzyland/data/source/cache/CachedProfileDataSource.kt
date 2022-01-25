package ir.kidzyland.data.source.cache

//import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.AvatarCategory
import javax.inject.Inject

class CachedProfileDataSource @Inject constructor(
//private val cacher: Cacher

) {

/*    suspend fun getAvatars(): Result<List<AvatarCategory>> {
        if (cacher.avatarsCacheExists()) {
            val items = cacher.getAvatars()
            items?.let {
                return Result.Success(it)
            }
        }
        return Result.Error(Error.NoCache)
    }

    suspend fun saveAvatars(avatars: List<AvatarCategory>) {
        cacher.saveAvatar(avatars)
    }*/

}