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
import com.example.digitwellbeing.databinding.FragmentImagesBinding
import com.example.digitwellbeing.utils.DataManager

class ImagesFragment : Fragment() {
    private lateinit var binding: FragmentImagesBinding
    private lateinit var adapter: MediaAdapter
    private var imageList: ArrayList<MediaModel> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentImagesBinding.inflate(inflater, container, false)
        initView()
        return binding.root
    }

    private fun initView() {

        getAllImages(requireActivity())

        DataManager.imageList.addAll(imageList)

        adapter = MediaAdapter { mediaData, pos ->
            val intent = Intent(requireActivity(), MediaPlayActivity::class.java)
            intent.putExtra("Type", "Image")
            intent.putExtra("pos", pos)
            requireActivity().startActivity(intent)
        }

        binding.rvImages.adapter = adapter
        binding.rvImages.layoutManager = GridLayoutManager(requireActivity(), 3)
        adapter.addAll(imageList)
    }

    fun getAllImages(context: Context): List<MediaModel> {

        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATA,
            MediaStore.Images.Media.DATE_ADDED
        )

        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        val cursor = context.contentResolver.query(
            uri,
            projection,
            null,
            null,
            sortOrder
        )

        cursor?.use {

            val idCol = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = it.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val pathCol = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            val dateCol = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)

            while (it.moveToNext()) {

                val id = it.getLong(idCol)
                val name = it.getString(nameCol)
                val path = it.getString(pathCol)
                val date = it.getLong(dateCol)

                val contentUri = ContentUris.withAppendedId(uri, id)

                imageList.add(
                    MediaModel(
                        id = id,
                        uri = contentUri,
                        name = name,
                        path = path,
                        dateAdded = date,
                        duration = 0
                    )
                )
            }
        }
        return imageList
    }
}