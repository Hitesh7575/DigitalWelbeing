package com.example.digitwellbeing.fragments

import android.content.ContentUris
import android.content.Context
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.digitwellbeing.activity.Folder
import com.example.digitwellbeing.adapter.FolderAdapter
import com.example.digitwellbeing.databinding.FragmentFoldersBinding

class FoldersFragment : Fragment() {
    private lateinit var binding: FragmentFoldersBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFoldersBinding.inflate(inflater, container, false)
        initView()
        return binding.root
    }

    private fun initView() {
        val folderList = ArrayList(getAllFolders(requireActivity()))

        val folderAdapter = FolderAdapter(folderList)
        binding.rvFolders.adapter = folderAdapter
        binding.rvFolders.layoutManager = GridLayoutManager(requireActivity(), 3)

    }

    fun getAllFolders(context: Context): List<Folder> {

        val folderMap = mutableMapOf<String, Folder>()

        val uri = MediaStore.Files.getContentUri("external")

        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.BUCKET_ID,
            MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
            MediaStore.Files.FileColumns.MEDIA_TYPE
        )

        val selection =
            "${MediaStore.Files.FileColumns.MEDIA_TYPE}=? OR ${MediaStore.Files.FileColumns.MEDIA_TYPE}=?"

        val selectionArgs = arrayOf(
            MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
            MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString()
        )

        val sortOrder = "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"

        val cursor = context.contentResolver.query(
            uri,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )

        cursor?.use {

            val idCol = it.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val bucketIdCol = it.getColumnIndexOrThrow(MediaStore.Files.FileColumns.BUCKET_ID)
            val bucketNameCol =
                it.getColumnIndexOrThrow(MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME)

            while (it.moveToNext()) {

                val id = it.getLong(idCol)
                val bucketId = it.getString(bucketIdCol)
                val bucketName = it.getString(bucketNameCol)

                val contentUri = ContentUris.withAppendedId(uri, id)

                if (folderMap.containsKey(bucketId)) {
                    val existing = folderMap[bucketId]!!
                    folderMap[bucketId] = existing.copy(count = existing.count + 1)
                } else {
                    folderMap[bucketId] = Folder(
                        bucketId = bucketId,
                        bucketName = bucketName ?: "Unknown",
                        thumbnail = contentUri,
                        count = 1
                    )
                }
            }
        }

        return folderMap.values.toList()
    }
}