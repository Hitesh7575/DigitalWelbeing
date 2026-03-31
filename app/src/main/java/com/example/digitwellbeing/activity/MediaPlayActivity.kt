package com.example.digitwellbeing.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.example.digitwellbeing.R
import com.example.digitwellbeing.adapter.MediaPlayAdapter
import com.example.digitwellbeing.databinding.ActivityMediaPlayBinding
import com.example.digitwellbeing.utils.DataManager
import com.google.android.exoplayer2.ExoPlayer

class MediaPlayActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMediaPlayBinding
    private lateinit var exoPlayer: ExoPlayer
    private var mediaList: ArrayList<MediaModel> = ArrayList()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_media_play)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
    }

    private fun initView() {
        exoPlayer = ExoPlayer.Builder(this).build()

        val position = intent.getIntExtra("pos", 0)
        val type = intent.getStringExtra("Type")

        if (type == "Image") {
            mediaList.addAll(DataManager.imageList)
        } else {
            mediaList.addAll(DataManager.videoList)
        }

        val mediaPlayAdapter = MediaPlayAdapter(mediaList, type, exoPlayer)
        binding.vpMedia.adapter = mediaPlayAdapter
        binding.vpMedia.setCurrentItem(position, false)
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer.release()
    }
}