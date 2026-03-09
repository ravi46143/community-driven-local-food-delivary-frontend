package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        
        // Start Animations
        startLogoAnimations()

        // Handle window insets for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Delay for 3.5 seconds then start OnboardingActivity
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
        }, 3500)
    }

    private fun startLogoAnimations() {
        val logoCard = findViewById<android.view.View>(R.id.logoCard)
        val smokeBike1 = findViewById<android.view.View>(R.id.smokeBike1)
        val smokeBike2 = findViewById<android.view.View>(R.id.smokeBike2)
        val smokePan1 = findViewById<android.view.View>(R.id.smokePan1)
        val smokePan2 = findViewById<android.view.View>(R.id.smokePan2)

        // 1. Bike Riding Animation (Subtle horizontal vibration)
        val ridingAnim = android.animation.ObjectAnimator.ofFloat(logoCard, "translationX", -2f, 2f)
        ridingAnim.duration = 100
        ridingAnim.repeatCount = android.animation.ObjectAnimator.INFINITE
        ridingAnim.repeatMode = android.animation.ObjectAnimator.REVERSE
        ridingAnim.start()

        // 2. Vertical "Bumping" to simulate road movement
        val bumpAnim = android.animation.ObjectAnimator.ofFloat(logoCard, "translationY", -1f, 1f)
        bumpAnim.duration = 150
        bumpAnim.repeatCount = android.animation.ObjectAnimator.INFINITE
        bumpAnim.repeatMode = android.animation.ObjectAnimator.REVERSE
        bumpAnim.start()

        // 3. Smoke Animations
        animateSmoke(smokeBike1, -100f, -50f, 0)
        animateSmoke(smokeBike2, -80f, -40f, 400)
        animateSmoke(smokePan1, -30f, -120f, 200)
        animateSmoke(smokePan2, 20f, -100f, 600)
    }

    private fun animateSmoke(view: android.view.View, targetX: Float, targetY: Float, startDelay: Long) {
        val animX = android.animation.ObjectAnimator.ofFloat(view, "translationX", 0f, targetX)
        val animY = android.animation.ObjectAnimator.ofFloat(view, "translationY", 0f, targetY)
        val animAlpha = android.animation.ObjectAnimator.ofFloat(view, "alpha", 0f, 0.8f, 0f)
        val animScaleX = android.animation.ObjectAnimator.ofFloat(view, "scaleX", 0.5f, 1.5f)
        val animScaleY = android.animation.ObjectAnimator.ofFloat(view, "scaleY", 0.5f, 1.5f)

        val set = android.animation.AnimatorSet()
        set.playTogether(animX, animY, animAlpha, animScaleX, animScaleY)
        set.duration = 1500
        set.startDelay = startDelay
        
        set.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                if (!isFinishing) {
                    set.start() // Loop the smoke
                }
            }
        })
        set.start()
    }
}
