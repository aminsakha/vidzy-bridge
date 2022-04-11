package ir.kidzyland.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.kidzyland.data.models.entity.FavEntity


@Dao
interface FavDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fav: FavEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(favList: List<FavEntity>)

    @Query("SELECT * FROM FavEntity")
    suspend fun getAll(): List<FavEntity>


    @Query("SELECT count(*)!=0 FROM FavEntity WHERE postId = :postId ")
    suspend fun isFav(postId: Long): Boolean

    @Query("DELETE FROM FavEntity WHERE postId = :postId")
    suspend fun remove(postId: Long)

    @Query("DELETE FROM FavEntity")
    suspend fun removeAll()

}