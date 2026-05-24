package ir.vidzy.data.db.dao

import androidx.room.*
import ir.vidzy.data.model.entity.BannerEntity

@Dao
interface BannerDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BannerEntity>)

    @Query(
        "SELECT * FROM BannerEntity " +
            "WHERE bannerType = :bannerType " +
            "ORDER BY CAST(orderValue AS INTEGER) ASC, orderValue ASC"
    )
    suspend fun getByType(bannerType: String): List<BannerEntity>

    @Query("DELETE FROM BannerEntity")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<BannerEntity>) {
        clearAll()
        if (items.isNotEmpty()) {
            insertAll(items)
        }
    }
}
