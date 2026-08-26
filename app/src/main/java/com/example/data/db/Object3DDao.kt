package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.Object3DEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface Object3DDao {

    @Query("SELECT * FROM analyzed_objects ORDER BY timestamp DESC")
    fun getAllObjects(): Flow<List<Object3DEntity>>

    @Query("SELECT * FROM analyzed_objects WHERE id = :id LIMIT 1")
    suspend fun getObjectById(id: Long): Object3DEntity?

    @Query("SELECT * FROM analyzed_objects WHERE name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchObjects(query: String): Flow<List<Object3DEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: Object3DEntity): Long

    @Update
    suspend fun update(entity: Object3DEntity)

    @Query("DELETE FROM analyzed_objects WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM analyzed_objects")
    suspend fun deleteAll()
}
