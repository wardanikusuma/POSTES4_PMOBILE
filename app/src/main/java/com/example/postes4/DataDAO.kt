package com.example.postes4

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update

@Dao
interface DataDAO {
    @Insert
    suspend fun insertData(data: Data)

    @Update
    suspend fun updateData(data: Data)

    @Delete
    suspend fun deleteData(data: Data)

    // Hapus semua data dalam tabel
    @Query("DELETE FROM data_warga")
    suspend fun deleteAll()

    @Query("SELECT * FROM data_warga")
    suspend fun getAllData(): List<Data>
}