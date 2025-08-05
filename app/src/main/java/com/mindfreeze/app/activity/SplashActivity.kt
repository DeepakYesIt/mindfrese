package com.mindfreeze.app.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.media.MediaPlayer
import android.media.MediaPlayer.OnCompletionListener
import android.media.MediaPlayer.OnPreparedListener
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mindfreeze.app.R
import com.mindfreeze.app.base.SessionManagement
import com.mindfreeze.app.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var session: SessionManagement


    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.getRoot())
        session=SessionManagement(this)
    }

    override fun onStart() {
        super.onStart()
        moveScreen()

    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun moveScreen(){
        binding.videoView.setZOrderOnTop(false)
        val video = Uri.parse("android.resource://" + packageName + "/" + R.raw.splash_video)
        binding.videoView.setVideoURI(video)

        binding.videoView.setOnPreparedListener { mediaPlayer->
            binding.videoView.setZOrderOnTop(true)
            binding.videoView.background = getDrawable(R.color.splash_cokor)
        }
        binding.videoView.setOnCompletionListener {
            val sharedPrefsManager = SessionManagement(this@SplashActivity)
            val destination = if (sharedPrefsManager.getHasLogined()) {
                MainActivity::class.java
            } else {
                AuthActivity::class.java
            }
            val intent=Intent(this@SplashActivity, destination)
            startActivity(intent)
            finish()
        }
        binding.videoView.setZOrderOnTop(true)
        binding.videoView.start()
    }


}