package ir.kidzyland.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.kidzyland.data.models.entity.StoryEntity


@Dao
interface StoryDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(story: StoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stories: List<StoryEntity>)

    @Query("SELECT * FROM StoryEntity")
    suspend fun getAll(): List<StoryEntity>

    @Query("SELECT * FROM StoryEntity WHERE id = :id")
    suspend fun getStory(id: Long): StoryEntity

    @Query("SELECT * FROM StoryEntity WHERE category = :category")
    suspend fun getAllByCategory(category: String): List<StoryEntity>?


    @Query("DELETE FROM StoryEntity WHERE entityId = :entityId")
    suspend fun remove(entityId: Long)

    @Query("DELETE FROM StoryEntity")
    suspend fun removeAll()

    @Query("DELETE FROM StoryEntity WHERE category = :category")
    suspend fun removeStoriesByCategory(category: String)

}