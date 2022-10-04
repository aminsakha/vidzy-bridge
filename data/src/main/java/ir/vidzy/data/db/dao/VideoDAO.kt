package ir.vidzy.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.vidzy.data.model.entity.VideoEntity

@Dao
interface VideoDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVideo(videoEntity: VideoEntity)

    @Query("SELECT * FROM VideoEntity")
    suspend fun getAll(): List<VideoEntity>?

    @Query("DELETE FROM VideoEntity WHERE videoHash = :videoHash")
    suspend fun remove(videoHash: String)

    //User only can have 5 downloaded files
    @Query("DELETE FROM videoentity where id NOT IN (SELECT id from videoentity ORDER BY id DESC LIMIT 5)")
    suspend fun necessaryRemove()

    @Query("SELECT EXISTS(SELECT * FROM videoentity WHERE entityId = :entityId)")
    fun isVideoExist(entityId : Long) : Boolean

    @Query("SELECT * FROM videoentity WHERE id NOT IN (SELECT id from videoentity ORDER BY id DESC LIMIT 5)")
    suspend fun getExtraVideos() :List<VideoEntity>

}