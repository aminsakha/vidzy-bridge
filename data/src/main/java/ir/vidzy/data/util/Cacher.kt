package ir.vidzy.data.util

import com.google.gson.reflect.TypeToken
import com.iainconnor.objectcache.CacheManager
import com.iainconnor.objectcache.DiskCache
import ir.vidzy.domain.model.AvatarCategory
import java.io.File
import java.io.IOException
import javax.inject.Inject

class Cacher @Inject constructor(cacheDirectoryPath: String) {

    private val cacheDirectory: File = File(cacheDirectoryPath)
    private val diskCache: DiskCache = DiskCache(cacheDirectory, 1, CACHE_SIZE * 1024 * 1024)
    private val cacheManager: CacheManager = CacheManager.getInstance(diskCache)

    companion object {

        private const val TAG = "Cacher"
        private const val CACHE_SIZE = 8 //Mega Byte
        const val CACHE_DIRECTORY_NAME = "caches"
        private val CACHE_EXPIRE_TIME = CacheManager.ExpiryTimes.ONE_WEEK

        // cache keys
        private const val AVATARS = "AvatarsCacheKey"
    }

    /**
     *  General function for saving items in cache
     */
    private fun saveInCache(key: String, item: Any) {
        cacheManager.put(key, item, CACHE_EXPIRE_TIME.asSeconds(), true)
    }


    /**
     * Delete all caches
     */
    fun clearDiskCache() {
        try {
            diskCache.clearCache()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    /**
     * Avatar
     */
    fun avatarsCacheExists(): Boolean = cacheManager.exists(AVATARS)

    suspend fun saveAvatar(avatars: List<AvatarCategory>) {
        saveInCache(AVATARS, avatars)
    }

    suspend fun getAvatars(): List<AvatarCategory>? {
        try {
            val type = object : TypeToken<List<AvatarCategory>>() {}.type
            val avatars = cacheManager.get(AVATARS, AvatarCategory::class.java, type)
            avatars?.let {
                return it as List<AvatarCategory>
            }
        } catch (e: Exception) {
        }
        return null
    }

}