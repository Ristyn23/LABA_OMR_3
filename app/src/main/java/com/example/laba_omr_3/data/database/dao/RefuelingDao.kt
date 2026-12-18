
package com.example.laba_omr_3.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.laba_omr_3.data.database.entity.RefuelingEntity

@Dao
interface RefuelingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(refueling: RefuelingEntity): Long

    @Query("SELECT * FROM refuelings ORDER BY createdAt DESC")
    suspend fun getAll(): List<RefuelingEntity>

    @Query("SELECT * FROM refuelings WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RefuelingEntity?

    @Update
    suspend fun update(refueling: RefuelingEntity): Int

    @Query("DELETE FROM refuelings WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM refuelings")
    suspend fun deleteAll(): Int

    @Query("SELECT COUNT(*) FROM refuelings")
    suspend fun getCount(): Int
}
