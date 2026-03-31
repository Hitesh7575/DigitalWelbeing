package com.example.digitwellbeing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.digitwellbeing.apiwithroomdb.TodoDAO
import com.example.digitwellbeing.apiwithroomdb.TodoRepository
import com.example.digitwellbeing.viewmodel.TODOViewModel

class ViewModelFactory(
    private val repo: TodoRepository,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass) {
            TODOViewModel::class.java -> TODOViewModel(repo) as T

            else -> super.create(modelClass)
        }

    }
}