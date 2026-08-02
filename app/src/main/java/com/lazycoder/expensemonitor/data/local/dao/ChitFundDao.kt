package com.lazycoder.expensemonitor.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import kotlinx.coroutines.flow.Flow

@Dao
interface ChitFundDao {

    @Query("SELECT * FROM chit_funds")
    fun observeAll(): Flow<List<ChitFund>>

    @Query("SELECT * FROM chit_funds")
    suspend fun getAll(): List<ChitFund>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chitFund: ChitFund)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chitFunds: List<ChitFund>)

    @Update
    suspend fun update(chitFund: ChitFund)

    @Delete
    suspend fun delete(chitFund: ChitFund)

    @Query("DELETE FROM chit_funds")
    suspend fun deleteAll()
}
