package ir.vidzy.data.source.cache

import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.AvatarCategory
import javax.inject.Inject

class CachedProfileDataSource @Inject constructor(private val cacher: Cacher) {

    suspend fun getAvatars(): Result<List<AvatarCategory>> {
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
    }

}