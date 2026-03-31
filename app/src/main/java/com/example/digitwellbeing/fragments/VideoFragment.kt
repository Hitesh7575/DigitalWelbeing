package com.example.digitwellbeing.fragments

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.digitwellbeing.activity.MediaModel
import com.example.digitwellbeing.activity.MediaPlayActivity
import com.example.digitwellbeing.adapter.MediaAdapter
import com.example.digitwellbeing.databinding.FragmentVideoBinding
import com.example.digitwellbeing.utils.DataManager

class VideoFragment : Fragment() {
    private lateinit var binding: FragmentVideoBinding
    private lateinit var videoAdapter: MediaAdapter
    private var videoList: ArrayList<MediaModel> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentVideoBinding.inflate(inflater, container, false)
        initView()
        return binding.root
    }

    private fun initView() {
        getAllVideos(requireActivity())
        DataManager.videoList.addAll(videoList)

        videoAdapter = MediaAdapter { mediaData, pos ->
            val intent = Intent(requireActivity(), MediaPlayActivity::class.java)
            intent.putExtra("Type", "Video")
            intent.putExtra("pos", pos)
            requireActivity().startActivity(intent)

        }
        binding.rvVideos.adapter = videoAdapter
        binding.rvVideos.layoutManager = GridLayoutManager(requireActivity(), 3)
        videoAdapter.addAll(videoList)
    }

    fun getAllVideos(context: Context): List<MediaModel> {

        val uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.DATE_ADDED
        )

        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"

        val cursor = context.contentResolver.query(
            uri,
            projection,
            null,
            null,
            sortOrder
        )

        cursor?.use {

            val idCol = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val durationCol = it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val dateCol = it.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

            while (it.moveToNext()) {

                val id = it.getLong(idCol)
                val name = it.getString(nameCol)
                val duration = it.getLong(durationCol)
                val date = it.getLong(dateCol)

                val contentUri = ContentUris.withAppendedId(uri, id)

                videoList.add(
                    MediaModel(
                        id = id,
                        uri = contentUri,
                        name = name,
                        duration = duration,
                        dateAdded = date,
                        path = ""
                    )
                )
            }
        }

        return videoList
    }
}