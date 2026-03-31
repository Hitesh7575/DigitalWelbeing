package com.example.digitwellbeing.apiwithroomdb

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "todosTable")
data class TodoEntity(
    @PrimaryKey val id: Int,
    val todo: String,
    val completed: Boolean,
    val userId: Int,
    val page: Int
)
