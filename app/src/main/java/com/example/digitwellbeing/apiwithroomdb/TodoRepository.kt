package com.example.digitwellbeing.apiwithroomdb

import android.util.Log
import androidx.lifecycle.LiveData

class TodoRepository(
    private val api: ApiService,
    private val dao: TodoDAO
) {
    fun getTodos(): LiveData<List<TodoEntity>> {
        return dao.getTodos()
    }

    suspend fun loadTodos(page: Int, limit: Int) {
        val skip = page * limit
        val response = api.getTodos(limit, skip)
        val body = response.body()

        if (response.isSuccessful && body != null) {

            val list = body.todos.map {
                TodoEntity(
                    id = it.id,
                    todo = it.todo,
                    completed = it.completed,
                    userId = it.userId,
                    page = page
                )
            }

            dao.insertAll(list)

        } else {
            Log.e("API_ERROR", response.message())
        }

    }

    suspend fun toggleTodo(todo: TodoEntity) {
        dao.updateCompleted(todo.id, !todo.completed)
    }

}