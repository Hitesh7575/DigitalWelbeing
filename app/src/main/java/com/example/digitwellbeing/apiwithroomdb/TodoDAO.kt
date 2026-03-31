package com.example.digitwellbeing.apiwithroomdb

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TodoDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<TodoEntity>)

    @Query("SELECT * FROM todosTable ORDER BY id ASC")
    fun getTodos(): LiveData<List<TodoEntity>>

    @Query("UPDATE todosTable SET completed = :status WHERE id = :id")
    suspend fun updateCompleted(id: Int, status: Boolean)

    @Query("DELETE FROM todosTable WHERE id = :id")
    suspend fun deleteItem(id: Int)

}