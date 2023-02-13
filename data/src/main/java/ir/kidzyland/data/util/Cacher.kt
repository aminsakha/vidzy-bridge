package ir.kidzyland.data.util

import com.google.gson.reflect.TypeToken
import com.iainconnor.objectcache.CacheManager
import com.iainconnor.objectcache.DiskCache
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.UpdateInfo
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
        private val CACHE_EXPIRE_TIME = 10 * CacheManager.ExpiryTimes.ONE_HOUR.asSeconds()

        // cache keys
        private const val HOME_QUERY = "HomeStoryListCacheKey"

        private const val AVATARS = "AvatarsCacheKey"
        private const val UPDATE_RESPONSE = "UpdateResponseCacheKey"

    }

    /**
     *  General function for saving items in cache
     */
    private fun saveInCache(key: String, item: Any) {
        cacheManager.put(key, item, CACHE_EXPIRE_TIME, true)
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
     * Home Cache
     */
    fun homeStoriesCacheExists(): Boolean = cacheManager.exists(HOME_QUERY)


    suspend fun saveHomePageStories(stories: List<SingleStory>) {
        saveInCache(HOME_QUERY, stories)
    }

    suspend fun getHomePageStories(): List<SingleStory>? {
        try {
            val type = object : TypeToken<List<SingleStory>>() {}.type
            val stickers = cacheManager.get(HOME_QUERY, SingleStory::class.java, type)
            stickers?.let {
                return it as List<SingleStory>
            }
        } catch (e: Exception) {
        }
        return null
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


    /**
     * Update response
     */

    fun updateResponseCacheExists(): Boolean = cacheManager.exists(UPDATE_RESPONSE)

    suspend fun getUpdateResponse(): UpdateInfo? {
        try {
            val type = object : TypeToken<UpdateInfo>() {}.type
            val response = cacheManager.get(UPDATE_RESPONSE, UpdateInfo::class.java, type)
            response?.let {
                return it as UpdateInfo
            }
        } catch (e: Exception) {
        }
        return null
    }

    suspend fun saveUpdateResponse(updateInfo: UpdateInfo) {
        saveInCache(UPDATE_RESPONSE, updateInfo)
    }
}