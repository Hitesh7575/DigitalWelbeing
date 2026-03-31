package com.example.digitwellbeing.activity

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.digitwellbeing.R
import com.example.digitwellbeing.databinding.ActivityNewGalleryBinding
import com.example.digitwellbeing.fragments.FoldersFragment
import com.example.digitwellbeing.fragments.ImagesFragment
import com.example.digitwellbeing.fragments.VideoFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import java.io.Serializable

class NewGalleryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNewGalleryBinding

    private lateinit var foldersFragment: FoldersFragment
    private lateinit var imageFragment: ImagesFragment
    private lateinit var videosFragment: VideoFragment
    private lateinit var activeFragment: Fragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_new_gallery)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()
    }

    private fun initView() {

        binding.btnImages.setOnClickListener {
            switchFragments(imageFragment)
        }

        binding.btnVideos.setOnClickListener {
            switchFragments(videosFragment)
        }

        binding.btnFolder.setOnClickListener {
            switchFragments(foldersFragment)
        }

        if (hasPermission()) {
            lifecycleScope.launch(Dispatchers.IO) {
                Log.e(
                    "TAG",
                    "initView:Folder Count  ${getAllFolders(this@NewGalleryActivity).size}"
                )
                Log.e("TAG", "initView:Image Count ${getAllImages(this@NewGalleryActivity).size}")
                Log.e("TAG", "initView:Video Count ${getAllVideos(this@NewGalleryActivity).size}")
            }

        } else {
            requestStoragePermission()
        }



        imageFragment = ImagesFragment()
        videosFragment = VideoFragment()
        foldersFragment = FoldersFragment()

        supportFragmentManager.beginTransaction().add(binding.container.id, videosFragment)
            .hide(videosFragment)
            .add(binding.container.id, foldersFragment).hide(foldersFragment)
            .add(binding.container.id, imageFragment).commit()

        activeFragment = imageFragment
        handleBackPress()
    }

    private fun switchFragments(target: Fragment) {
        if (activeFragment == target) return
        supportFragmentManager.beginTransaction().hide(activeFragment).show(target).commit()
        activeFragment = target
    }

    private fun handleBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (activeFragment !is ImagesFragment) {
                    switchFragments(imageFragment)
                } else {
                    finish()
                }
            }
        })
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

    fun getAllImages(context: Context): List<MediaModel> {

        val imageList = mutableListOf<MediaModel>()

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

    fun getAllVideos(context: Context): List<MediaModel> {

        val videoList = mutableListOf<MediaModel>()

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


    fun formatDuration(duration: Long): String {
        val seconds = duration / 1000
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return String.format("%02d:%02d", minutes, remainingSeconds)
    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->

            val allGranted = result.values.all { it }

            if (allGranted) {
                // ✅ Permission Granted

            } else {
                Toast.makeText(this, "Permission Required", Toast.LENGTH_SHORT).show()
                /* val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                 intent.data = Uri.fromParts("package", packageName, null)
                 startActivity(intent)*/
            }
        }

    fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO
                )
            )
        } else {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
            )
        }
    }

    fun hasPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) ==
                    PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO) ==
                    PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) ==
                    PackageManager.PERMISSION_GRANTED
        }
    }
}


data class Folder(
    val bucketId: String,
    val bucketName: String,
    val thumbnail: Uri,
    val count: Int
)

/*data class ImageItem(
    val id: Long,
    val uri: Uri,
    val name: String,
    val path: String,
    val dateAdded: Long
)*/

@Parcelize
data class MediaModel(
    val id: Long,
    val uri: Uri,
    val name: String,
    val duration: Long,
    val dateAdded: Long,
    val path: String,
) : Parcelable