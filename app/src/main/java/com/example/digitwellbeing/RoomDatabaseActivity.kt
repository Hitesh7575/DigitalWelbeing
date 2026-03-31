package com.example.digitwellbeing

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.digitwellbeing.databinding.ActivityRoomDatabaseBinding
import com.example.digitwellbeing.roomdatabase.AppDatabase
import com.example.digitwellbeing.roomdatabase.DatabaseBuilder
import com.example.digitwellbeing.roomdatabase.User
import com.example.digitwellbeing.roomdatabase.UserAdapter
import kotlinx.coroutines.launch

class RoomDatabaseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRoomDatabaseBinding
    private lateinit var db: AppDatabase

    private lateinit var userAdapter: UserAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_room_database)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
    }

    private fun initView() {
        db = DatabaseBuilder.getInstance(this@RoomDatabaseActivity)

        userAdapter = UserAdapter(
            onDelete = { userData ->
                lifecycleScope.launch {
                    db.userDao().deleteUser(userData)
                }
            },

            onUpdate = { userData ->
                lifecycleScope.launch {
                    db.userDao().updateUser(
                        userData.copy(name = userData.name + " Updated")
                    )
                }
            })

        binding.rvUser.adapter = userAdapter
        binding.rvUser.layoutManager = LinearLayoutManager(this)

        binding.btnSubmit.setOnClickListener {
            if (binding.edtAge.text.toString().isNotEmpty() && binding.edtName.text.toString().isNotEmpty()) {
                lifecycleScope.launch {
                    db.userDao().insertUser(User(name = binding.edtName.text.toString().trim(), age = binding.edtAge.text.toString().toInt()))
                }
            } else {
                Toast.makeText(this, "Enter Name & Age", Toast.LENGTH_SHORT).show()
            }
        }

        lifecycleScope.launch {
            db.userDao().getAllUsers().observe(this@RoomDatabaseActivity) { userList ->
                userAdapter.setData(userList)
            }
        }
    }
}