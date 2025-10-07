package ir.kidzyland.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.kidzyland.data.models.entity.DownloadStoryEntity
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.toInt
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadStoryDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(story: DownloadStoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stories: List<DownloadStoryEntity>)

    @Query("SELECT * FROM DownloadStoryEntity WHERE downloadState = 1")
    suspend fun getAllDownloadCompleted(): List<DownloadStoryEntity>

    @Query("SELECT * FROM DownloadStoryEntity")
    suspend fun getAll(): List<DownloadStoryEntity>

    @Query("SELECT * FROM DownloadStoryEntity WHERE entityId = :id")
    suspend fun getStory(id: Long): DownloadStoryEntity?

    @Query("SELECT * FROM DownloadStoryEntity")
    fun getAllDownloadStories(): Flow<List<DownloadStoryEntity>>

    @Query("DELETE FROM DownloadStoryEntity WHERE entityId = :entityId")
    suspend fun delete(entityId: Long): Int

    @Query("DELETE FROM DownloadStoryEntity")
    suspend fun removeAll()

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM DownloadStoryEntity 
            WHERE entityId = :entityId AND downloadState = :downloadState
        )
    """)
    suspend fun isDownloadedStory(
        entityId: Long,
        downloadState: Int = DownloadState.DOWNLOAD_COMPLETED.toInt()
    ): Boolean

    @Query("""
        UPDATE DownloadStoryEntity 
        SET 
          downloadState   = COALESCE(:downloadState, downloadState),
          downloadedBytes = COALESCE(:downloadedBytes, downloadedBytes)
        WHERE entityId = :entityId
    """)
    fun updatePartial(
        entityId: Long,
        downloadedBytes: Long?,
        downloadState: Int?
    ): Int

    @Update
    fun updateDownloadingStory(story: DownloadStoryEntity): Int

    @Query("SELECT * FROM DownloadStoryEntity WHERE id = 1")
    fun getNextDownloadingStory(): DownloadStoryEntity?
}
