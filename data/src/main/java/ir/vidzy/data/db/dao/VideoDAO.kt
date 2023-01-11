package ir.vidzy.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.vidzy.data.model.entity.VideoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVideo(videoEntity: VideoEntity)

    @Query("SELECT * FROM VideoEntity WHERE isDownloaded = 1")
    suspend fun getAllDownloadedVideos(): List<VideoEntity>?

    @Query("SELECT * FROM VideoEntity ORDER BY id DESC")
    fun getAllVideos(): Flow<List<VideoEntity>?>

    @Query("DELETE FROM VideoEntity WHERE entityId = :entityId")
    suspend fun remove(entityId: Long)

    //User only can have 5 downloaded files
    @Query("DELETE FROM videoentity where id NOT IN (SELECT id from videoentity ORDER BY id DESC LIMIT 5)")
    suspend fun necessaryRemove()

    @Query("SELECT EXISTS(SELECT * FROM videoentity WHERE entityId = :entityId)")
    fun isVideoExist(entityId: Long): Boolean

    @Query("SELECT * FROM videoentity WHERE id NOT IN (SELECT id from videoentity ORDER BY id DESC LIMIT 5)")
    suspend fun getExtraVideos(): List<VideoEntity>

    @Query("SELECT downloadId FROM videoentity WHERE entityId = :entityId AND isDownloaded=:isDownloaded LIMIT 1")
    fun getVideoDownloadingId(entityId: Long, isDownloaded: Boolean = false): String?

    @Query("SELECT downloadLink FROM videoentity WHERE entityId = :entityId LIMIT 1")
    fun getDownloadingVideoLink(entityId: Long): String?

    @Query("SELECT allBytes FROM videoentity WHERE entityId = :entityId LIMIT 1")
    fun getDownloadingVideoSize(entityId: Long): Long?

    @Query("UPDATE videoentity SET isDownloaded = 1 WHERE entityId = :entityId")
    fun updateDownloadVideoAsDownloaded(entityId: Long):Int

    @Query("SELECT EXISTS(SELECT * FROM VIDEOENTITY WHERE isDownloaded = 0)")
    fun isExistNotCompletedVideo(): Boolean?


}