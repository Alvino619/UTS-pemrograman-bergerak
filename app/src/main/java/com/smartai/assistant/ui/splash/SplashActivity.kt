package com.smartai.assistant.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartai.assistant.R
import com.smartai.assistant.databinding.ActivitySplashBinding
import com.smartai.assistant.ui.main.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Logo fade-in + scale 0.5 -> 1.0 (600ms)
        val fadeScaleIn = AnimationUtils.loadAnimation(this, R.anim.fade_scale_in)
        binding.ivLogo.startAnimation(fadeScaleIn)
        binding.tvAppName.startAnimation(fadeScaleIn)

        lifecycleScope.launch {
            delay(2_000)
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
        }
    }
}
