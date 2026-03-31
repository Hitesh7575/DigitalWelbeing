package com.example.digitwellbeing.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.digitwellbeing.activity.MediaModel
import com.example.digitwellbeing.databinding.MediaPlayDesignBinding
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSource
import com.google.android.exoplayer2.util.MimeTypes

class MediaPlayAdapter(
    private val mediaList: ArrayList<MediaModel>,
    private val type: String?,
    private val exoPlayer: ExoPlayer
) :
    RecyclerView.Adapter<MediaPlayAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            MediaPlayDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val mediaData = mediaList[position]
        holder.setData(mediaData, type)
    }

    override fun getItemCount(): Int {
        return mediaList.size
    }

    inner class ViewHolder(private val binding: MediaPlayDesignBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(mediaData: MediaModel, type: String?) {
            if (type == "Image") {
                binding.exoplayerView.isVisible = false
                binding.ivImage.isVisible = true
                Glide.with(binding.root.context).load(mediaData.uri).into(binding.ivImage)
            } else {
                binding.ivImage.isVisible = false
                binding.exoplayerView.isVisible = true

                val mediaItem = MediaItem.Builder()
                    .setUri(mediaData.uri)
                    .setMimeType(MimeTypes.APPLICATION_MP4)
                    .build()
                val mediaSource = ProgressiveMediaSource.Factory(
                    DefaultDataSource.Factory(binding.root.context)
                ).createMediaSource(mediaItem)

                exoPlayer.apply {
                    setMediaSource(mediaSource)
                    playWhenReady = true
                    seekTo(0, 0L)
                    prepare()
                }.also {
                    binding.exoplayerView.player = it
                }

            }
        }
    }
}