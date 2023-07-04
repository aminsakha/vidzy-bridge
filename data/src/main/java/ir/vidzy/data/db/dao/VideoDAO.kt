package ir.vidzy.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.vidzy.data.model.entity.VideoEntity
import ir.vidzy.domain.model.DownloadState
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVideo(videoEntity: VideoEntity)

    @Query("SELECT * FROM VideoEntity WHERE downloadState = :downloadState ORDER BY id")
    suspend fun getAllDownloadedVideos(downloadState: DownloadState = DownloadState.DOWNLOAD_COMPLETED): List<VideoEntity>?

    @Query("SELECT * FROM VideoEntity ORDER BY id DESC")
    fun getAllVideos(): Flow<List<VideoEntity>?>

    @Query("SELECT * FROM VideoEntity WHERE phoneNumber=:mobile ORDER BY id DESC")
    fun getAllVideos(mobile: String): Flow<List<VideoEntity>?>

    @Query("SELECT * FROM VideoEntity WHERE entityId = :entityId")
    suspend fun getVideo(entityId: Long):VideoEntity?

    @Query("DELETE FROM VideoEntity WHERE entityId = :entityId")
    suspend fun remove(entityId: Long)

    @Query("SELECT EXISTS(SELECT * FROM videoentity WHERE entityId = :entityId)")
    suspend fun isVideoExist(entityId: Long): Boolean

    @Query("SELECT * FROM videoentity WHERE id NOT IN (SELECT id from videoentity ORDER BY id DESC LIMIT 5)")
    suspend fun getExtraVideos(): List<VideoEntity>

    @Query("UPDATE videoentity SET downloadState = :downloadState , downloadedBytes = :downloadedBytes WHERE entityId = :entityId")
    fun updateDownloadVideoAsDownloaded(
        entityId: Long,
        downloadedBytes: Long,
        downloadState: DownloadState = DownloadState.DOWNLOAD_COMPLETED
    ): Int

    @Query("SELECT EXISTS(SELECT * FROM VIDEOENTITY WHERE downloadState = :downloadState)")
    fun isExistNotCompletedVideo(downloadState: DownloadState = DownloadState.IS_DOWNLOADING): Boolean?

    @Query("SELECT EXISTS(SELECT * FROM VIDEOENTITY WHERE downloadState = :downloadState and entityId =:entityId)")
    fun isDownloadedVideo(
        downloadState: DownloadState = DownloadState.DOWNLOAD_COMPLETED,
        entityId: Long
    ): Boolean

    @Query("SELECT * FROM videoentity WHERE downloadState = :downloadState ORDER BY id LIMIT 1")
    fun getNextDownloadingVideo(downloadState: DownloadState = DownloadState.IS_DOWNLOADING): VideoEntity?

    @Query("SELECT * FROM videoentity WHERE downloadState = :downloadState AND entityId != :entityId ORDER BY id LIMIT 1")
    fun getNextPlayingVideo(
        entityId: Long,
        downloadState: DownloadState = DownloadState.DOWNLOAD_COMPLETED
    ): VideoEntity?

    @Query("UPDATE videoentity SET downloadState = :downloadState , downloadedBytes = :downloadedBytes WHERE entityId = :entityId")
    fun updateAsPausedVideo(
        entityId: Long,
        downloadedBytes: Long,
        downloadState: DownloadState = DownloadState.IS_PAUSED
    ): Int

    @Query("UPDATE videoentity SET downloadState = :downloadState , downloadedBytes = :downloadedBytes WHERE entityId = :entityId")
    fun updateAsErrorVideo(
        entityId: Long,
        downloadedBytes: Long,
        downloadState: DownloadState = DownloadState.HAS_ERROR
    ): Int

    @Query("UPDATE videoentity SET downloadState = :downloadState WHERE entityId = :entityId")
    fun updateAsIsDownloadingVideo(
        entityId: Long,
        downloadState: DownloadState = DownloadState.IS_DOWNLOADING
    ): Int

    @Query("UPDATE videoentity SET downloadedBytes = :downloadedBytes WHERE entityId = :entityId")
    fun updateVideoDownloadedBytes(entityId: Long, downloadedBytes: Int): Int


}