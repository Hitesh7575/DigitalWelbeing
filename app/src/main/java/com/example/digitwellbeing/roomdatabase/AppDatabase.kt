package com.example.digitwellbeing.roomdatabase

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.digitwellbeing.apiwithroomdb.TodoDAO
import com.example.digitwellbeing.apiwithroomdb.TodoEntity

@Database(entities = [User::class,TodoEntity::class], version = 2)
abstract class AppDatabase: RoomDatabase() {
    abstract fun userDao(): UserDao

    abstract fun todoDao(): TodoDAO
}