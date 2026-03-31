package com.example.digitwellbeing.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.digitwellbeing.activity.Folder
import com.example.digitwellbeing.databinding.FolderDesignBinding

class FolderAdapter(private val folderList: ArrayList<Folder>) :
    RecyclerView.Adapter<FolderAdapter.FolderHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FolderHolder {
        val binding =
            FolderDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FolderHolder(binding)
    }

    override fun onBindViewHolder(
        holder: FolderHolder,
        position: Int
    ) {
        val folderData = folderList[position]
        holder.setData(folderData)
    }

    override fun getItemCount(): Int {
        return folderList.size
    }

    class FolderHolder(private val binding: FolderDesignBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun setData(folderData: Folder) {
            Glide.with(binding.ivFolder.context).load(folderData.thumbnail).into(binding.ivFolder)
            binding.tvFolderName.text = folderData.bucketName
        }

    }
}