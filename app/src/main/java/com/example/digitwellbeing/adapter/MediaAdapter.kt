package com.example.digitwellbeing.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.digitwellbeing.activity.MediaModel
import com.example.digitwellbeing.databinding.ImagesDesignBinding

class MediaAdapter(private val onMedaClick: (MediaModel, Int) -> Unit) :
    RecyclerView.Adapter<MediaAdapter.ImagesViewHolder>() {
    var imageList: ArrayList<MediaModel> = ArrayList()
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ImagesViewHolder {
        val binding =
            ImagesDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ImagesViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ImagesViewHolder,
        position: Int
    ) {
        val mediaData = imageList[position]
        Glide.with(holder.binding.root.context).load(mediaData.uri)
            .into(holder.binding.ivImage)

        holder.itemView.setOnClickListener {
            onMedaClick(mediaData,position)
        }
    }

    override fun getItemCount(): Int {
        return imageList.size
    }

    fun addAll(newImageList: ArrayList<MediaModel>) {
        imageList.clear()
        imageList.addAll(newImageList)
        notifyDataSetChanged()
    }

    class ImagesViewHolder(var binding: ImagesDesignBinding) :
        RecyclerView.ViewHolder(binding.root) {

    }
}