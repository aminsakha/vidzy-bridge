package ir.kidzyland.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.kidzyland.data.models.entity.DownloadStoryEntity
import ir.kidzyland.domain.models.DownloadState
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadStoryDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(story: DownloadStoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stories: List<DownloadStoryEntity>)

    @Query("SELECT * FROM DownloadStoryEntity  WHERE downloadState = 1")
    suspend fun getAllDownloadCompleted(): List<DownloadStoryEntity>

    @Query("SELECT * FROM DownloadStoryEntity")
    suspend fun getAll(): List<DownloadStoryEntity>

    @Query("SELECT * FROM DownloadStoryEntity WHERE entityId = :id")
    suspend fun getStory(id: Long): DownloadStoryEntity?

    @Query("SELECT * FROM DownloadStoryEntity")
    fun getAllDownloadedStories(): Flow<List<DownloadStoryEntity>?>

    @Query("DELETE FROM DownloadStoryEntity WHERE entityId = :entityId")
    suspend fun delete(entityId: Long): Int

    @Query("DELETE FROM DownloadStoryEntity")
    suspend fun removeAll()

    @Query("SELECT EXISTS(SELECT * FROM DownloadStoryEntity WHERE entityId = :entityId)")
    suspend fun isStoryExist(entityId: Long): Boolean

    @Query("SELECT EXISTS(SELECT * FROM DownloadStoryEntity WHERE entityId = :entityId AND downloadState = :downloadState)")
    suspend fun isDownloadedStory(
        entityId: Long,
        downloadState: DownloadState = DownloadState.DOWNLOAD_COMPLETED
    ): Boolean

    @Query("UPDATE DownloadStoryEntity SET downloadState = :downloadState , downloadedBytes = :downloadedBytes WHERE entityId = :entityId")
    fun updateDownloadStoryAsDownloaded(
        entityId: Long,
        downloadedBytes: Long,
        downloadState: Int
    ): Int

    @Query("UPDATE DownloadStoryEntity SET downloadState = :downloadState, downloadedBytes = :downloadedBytes WHERE entityId = :entityId")
    fun updateAsIsDownloadingStory(
        entityId: Long,
        downloadedBytes: Long,
        downloadState: DownloadState = DownloadState.IS_DOWNLOADING
    ): Int

    @Update
    fun updateDownloadingStory(
        story: DownloadStoryEntity
    ): Int

    @Query("UPDATE DownloadStoryEntity SET downloadState = :downloadState , downloadedBytes = :downloadedBytes WHERE entityId = :entityId")
    fun updateAsPausedStory(
        entityId: Long,
        downloadedBytes: Long,
        downloadState: DownloadState = DownloadState.IS_PAUSED
    ): Int

    @Query("UPDATE DownloadStoryEntity SET downloadState = :downloadState WHERE entityId = :entityId")
    fun updateAsPausedStory2(
        entityId: Long,
        downloadState: DownloadState = DownloadState.IS_PAUSED
    ): Int

    @Query("UPDATE DownloadStoryEntity SET downloadState = :downloadState , downloadedBytes = :downloadedBytes WHERE entityId = :entityId")
    fun updateAsErrorStory(
        entityId: Long,
        downloadedBytes: Long,
        downloadState: DownloadState = DownloadState.HAS_ERROR
    ): Int

    @Query("UPDATE DownloadStoryEntity SET downloadedBytes = :downloadedBytes WHERE entityId = :entityId")
    fun updateStoryDownloadedBytes(entityId: Long, downloadedBytes: Int): Int

    @Query("SELECT * FROM DownloadStoryEntity WHERE id = 1")
    fun getNextDownloadingStory(): DownloadStoryEntity?

}