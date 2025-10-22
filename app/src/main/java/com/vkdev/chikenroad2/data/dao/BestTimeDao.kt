package com.vkdev.chikenroad2.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vkdev.chikenroad2.data.entity.BestTimeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BestTimeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTime(time: BestTimeEntity)

    @Query("SELECT * FROM best_times ORDER BY timeMillis ASC LIMIT 5")
    fun getTop5Times(): Flow<List<BestTimeEntity>>
}