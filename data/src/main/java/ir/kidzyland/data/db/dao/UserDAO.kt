package ir.kidzyland.data.db.dao

import androidx.room.*
import ir.kidzyland.data.models.entity.UserEntity

@Dao
interface UserDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUser(user: UserEntity)

    @Query("SELECT * FROM UserEntity WHERE id = :id")
    suspend fun getUserWithId(id: Int): UserEntity?

    @Query("SELECT * FROM UserEntity LIMIT 1")
    suspend fun getUser(): UserEntity?

    @Delete
    suspend fun removeUser(user: UserEntity)

    @Query("DELETE FROM UserEntity")
    suspend fun removeTable()

}