package ir.vidzy.data.util

import com.google.gson.reflect.TypeToken
import com.iainconnor.objectcache.CacheManager
import com.iainconnor.objectcache.DiskCache
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.model.VideoSection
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
        private val CACHE_EXPIRE_TIME = 12 * CacheManager.ExpiryTimes.ONE_HOUR.asSeconds()

        // cache keys
        private const val HOME_QUERY = "HomeQueryListCacheKey"
        private const val HOME_TAG = "HomeTagListCacheKey"
        private const val HOME_SERIAL = "HomeSerialCacheKey"

        private const val SERIAL_BASE = "SerialBaseCacheKey"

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
    fun homeQueryCacheExists(): Boolean = cacheManager.exists(HOME_QUERY)

    fun homeTagCacheExists(): Boolean = cacheManager.exists(HOME_TAG)

    suspend fun saveHomeQuery(videoGroup: List<VideoSection>) {
        saveInCache(HOME_QUERY, videoGroup)
    }

    suspend fun saveHomeTag(videoGroup: List<VideoSection>) {
        saveInCache(HOME_TAG, videoGroup)
    }

    suspend fun getHomeQueryVideo(): List<VideoSection>? {
        try {
            val type = object : TypeToken<List<VideoSection>>() {}.type
            val avatars = cacheManager.get(HOME_QUERY, VideoSection::class.java, type)
            avatars?.let {
                return it as List<VideoSection>
            }
        } catch (e: Exception) {
        }
        return null
    }

    suspend fun getHomeTagsVideo(): List<VideoSection>? {
        try {
            val type = object : TypeToken<List<VideoSection>>() {}.type
            val avatars = cacheManager.get(HOME_TAG, VideoSection::class.java, type)
            avatars?.let {
                return it as List<VideoSection>
            }
        } catch (e: Exception) {
        }
        return null
    }

    fun homeSerialCacheExists(): Boolean = cacheManager.exists(HOME_SERIAL)

    suspend fun saveHomeSerial(serials: List<Serial>) {
        saveInCache(HOME_SERIAL, serials)
    }

    suspend fun getHomeSerialsVideo(): List<Serial>? {
        try {
            val type = object : TypeToken<List<Serial>>() {}.type
            val avatars = cacheManager.get(HOME_SERIAL, Serial::class.java, type)
            avatars?.let {
                return it as List<Serial>
            }
        } catch (e: Exception) {
        }
        return null
    }

    /**
     * Serial
     */
    private fun generateSerialCacheKey(serialId: Long) : String = SERIAL_BASE + serialId

    fun serialCacheExists(serialId: Long): Boolean = cacheManager.exists(generateSerialCacheKey(serialId))

    suspend fun saveSerial(serialId: Long, seasons: List<Season>) {
        saveInCache(generateSerialCacheKey(serialId), seasons)
    }

    suspend fun getSerial(serialId: Long): List<Season>? {
        try {
            val type = object : TypeToken<List<Season>>() {}.type
            val avatars = cacheManager.get(generateSerialCacheKey(serialId), Season::class.java, type)
            avatars?.let {
                return it as List<Season>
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