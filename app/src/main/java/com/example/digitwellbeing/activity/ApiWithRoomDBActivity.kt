package com.example.digitwellbeing.activity

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.digitwellbeing.R
import com.example.digitwellbeing.ViewModelFactory
import com.example.digitwellbeing.apiwithroomdb.ApiClient
import com.example.digitwellbeing.apiwithroomdb.TodoAdapter
import com.example.digitwellbeing.apiwithroomdb.TodoDAO
import com.example.digitwellbeing.apiwithroomdb.TodoRepository
import com.example.digitwellbeing.databinding.ActivityApiWithRoomDbactivityBinding
import com.example.digitwellbeing.roomdatabase.DatabaseBuilder
import com.example.digitwellbeing.viewmodel.TODOViewModel
import kotlinx.coroutines.launch

class ApiWithRoomDBActivity : AppCompatActivity() {
    private lateinit var viewModel: TODOViewModel
    private lateinit var dao: TodoDAO
    private lateinit var repo: TodoRepository
    private lateinit var adapter: TodoAdapter
    private lateinit var binding: ActivityApiWithRoomDbactivityBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = DataBindingUtil.setContentView(this, R.layout.activity_api_with_room_dbactivity)

        dao = DatabaseBuilder.getInstance(this).todoDao()
        repo = TodoRepository(ApiClient.apiService, dao)

        viewModel = ViewModelProvider.create(this, ViewModelFactory(repo = repo))[TODOViewModel::class.java]
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()
    }

    private fun initView() {

        adapter = TodoAdapter(
            onUpdate = { itemData ->
                viewModel.toggle(itemData)
            },
            onDelete = { itemData ->
                lifecycleScope.launch {
                    dao.deleteItem(itemData.id)
                }
            })

        binding.rvTodo.layoutManager = LinearLayoutManager(this)
        binding.rvTodo.adapter = adapter


        viewModel.loadNextPage()

        viewModel.todos.observe(this) { list ->
            adapter.addAll(ArrayList(list))
        }

        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                binding.pbTodo.visibility = View.VISIBLE
            } else {
                binding.pbTodo.visibility = View.GONE
            }
        }

        binding.rvTodo.addOnScrollListener(object :
            RecyclerView.OnScrollListener() {

            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)

                if (!rv.canScrollVertically(1)) {
                    viewModel.loadNextPage()
                }
            }
        })


    }
}