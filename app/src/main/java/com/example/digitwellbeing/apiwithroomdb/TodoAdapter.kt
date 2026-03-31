package com.example.digitwellbeing.apiwithroomdb

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.digitwellbeing.databinding.TodoDesignBinding

class TodoAdapter(
    private val onUpdate: (TodoEntity) -> Unit,
    private val onDelete: (TodoEntity) -> Unit
) :
    RecyclerView.Adapter<TodoAdapter.TodoHolder>() {
    var todoList: ArrayList<TodoEntity> = ArrayList()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TodoHolder {
        val binding = TodoDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TodoHolder(binding)
    }

    override fun onBindViewHolder(
        holder: TodoHolder,
        position: Int
    ) {
        val itemData = todoList[position]
        holder.setData(itemData)

        holder.binding.btnComplete.setOnClickListener {
            onUpdate(itemData)
        }

        holder.binding.btnDelete.setOnClickListener {
            onDelete(itemData)
        }
    }

    fun addAll(todoList: ArrayList<TodoEntity>) {
        this.todoList.clear()
        this.todoList.addAll(todoList)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return todoList.size
    }

    class TodoHolder(val binding: TodoDesignBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun setData(itemData: TodoEntity) {
            binding.tvIndex.text = "${itemData.id}"
            binding.tvTodo.text = itemData.todo

            if (itemData.completed) {
                binding.btnComplete.text = "Complete"
            } else {
                binding.btnComplete.text = "Incomplete"
            }
        }
    }
}