package com.example.digitwellbeing

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.digitwellbeing.databinding.ItemDesignBinding

class AppUsageAdapter(
    var list: List<AppUsage>,
    private val callback: (itemData: AppUsage) -> Unit
) :
    RecyclerView.Adapter<AppUsageAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemDesignBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val itemData = list[position]
        holder.setData(itemData)
        holder.itemView.setOnClickListener {
            callback(itemData)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun updateList(newList: List<AppUsage>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(private val binding: ItemDesignBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(itemData: AppUsage) {
            binding.appName.text = itemData.appName
            binding.appTime.text = formatTime(itemData.usageTime)

            try {
                val icon = itemView.context.packageManager
                    .getApplicationIcon(itemData.packageName)
                binding.appIcon.setImageDrawable(icon)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun formatTime(ms: Long): String {
            val seconds = ms / 1000
            val minutes = seconds / 60
            val hours = minutes / 60

            return "${hours}h ${minutes % 60}m"
        }
    }
}