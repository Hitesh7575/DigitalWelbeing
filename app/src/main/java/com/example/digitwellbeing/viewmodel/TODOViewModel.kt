package com.example.digitwellbeing.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.digitwellbeing.apiwithroomdb.TodoEntity
import com.example.digitwellbeing.apiwithroomdb.TodoRepository
import kotlinx.coroutines.launch

class TODOViewModel(
    private val repo: TodoRepository
): ViewModel() {
    private var page = 0
    private val limit = 10

    val todos: LiveData<List<TodoEntity>> = repo.getTodos()

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadNextPage() {
        if (_isLoading.value == true) return

        _isLoading.value = true

        viewModelScope.launch {
            try {
                repo.loadTodos(page, limit)
                page++
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggle(todo: TodoEntity) {
        viewModelScope.launch {
            repo.toggleTodo(todo)
        }
    }

}