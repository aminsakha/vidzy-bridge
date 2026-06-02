package ir.vidzy.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.vidzy.data.model.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUser(user: UserEntity)

    @Query("SELECT * FROM UserEntity LIMIT 1")
    fun getUser(): Flow<UserEntity?>

    @Query("DELETE FROM UserEntity")
    suspend fun removeTable()

    @Query("SELECT phoneNumber FROM UserEntity LIMIT 1")
    suspend fun getMobileNumber(): String?
}