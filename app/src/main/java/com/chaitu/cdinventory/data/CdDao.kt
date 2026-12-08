package com.chaitu.cdinventory.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CdDao {
    @Query("SELECT * FROM cd_records ORDER BY id DESC") fun observeAll(): Flow<List<CdRecord>>
    @Query("SELECT * FROM cd_records WHERE title LIKE '%' || :query || '%' OR contentDetails LIKE '%' || :query || '%' OR cdNumber LIKE '%' || :query || '%' ORDER BY id DESC") fun search(query: String): Flow<List<CdRecord>>
    @Insert suspend fun insert(record: CdRecord): Long
    @Query("SELECT COUNT(*) FROM cd_records") suspend fun count(): Int
    @Query("SELECT * FROM cd_records ORDER BY id ASC") suspend fun allOnce(): List<CdRecord>
    @Query("DELETE FROM cd_records WHERE id = :id") suspend fun delete(id: Long)
}
