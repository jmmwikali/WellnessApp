package com.example.wellnessapp

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SplashActivity : AppCompatActivity() {

    private val SPLASH_DURATION = 5000L   // 5 seconds total

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupAnimations()

//        Navigate to MainActivity after splash duration
//        This activity is going to appear for like 5 seconds, and then we shall be taken to the main activity.
        Handler(Looper.getMainLooper()).postDelayed(
            {
                val intent = Intent(applicationContext, MainActivity::class.java)
                startActivity(intent)
                finish()
            },SPLASH_DURATION
        )
    }

    private fun setupAnimations() {
        val icon       = findViewById<TextView>(R.id.splash_icon)
        val title      = findViewById<TextView>(R.id.splash_title)
        val tagline    = findViewById<TextView>(R.id.splash_tagline)
        val pills      = findViewById<android.view.View>(R.id.splash_pills)
        val progress   = findViewById<ProgressBar>(R.id.splash_progress)
        val loadLabel  = findViewById<TextView>(R.id.splash_loading_label)
        val quote      = findViewById<TextView>(R.id.splash_quote)

        // --- Initial state: invisible & slightly offset downward ---
        listOf(icon, title, tagline, pills, loadLabel, quote).forEach {
            it.alpha = 0f
        }
        icon.scaleX    = 0.3f
        icon.scaleY    = 0.3f
        title.translationY   = 40f
        tagline.translationY = 40f
        pills.translationY   = 40f
        quote.translationY   = 20f
        progress.alpha = 0f

        // ── 1. Icon bounces in (0ms) ──────────────────────────────
        val iconScaleX = ObjectAnimator.ofFloat(icon, "scaleX", 0.3f, 1f)
        val iconScaleY = ObjectAnimator.ofFloat(icon, "scaleY", 0.3f, 1f)
        val iconFade   = ObjectAnimator.ofFloat(icon, "alpha", 0f, 1f)
        AnimatorSet().apply {
            playTogether(iconScaleX, iconScaleY, iconFade)
            duration = 600
            interpolator = OvershootInterpolator(1.8f)
            start()
        }

        // ── 2. Gentle continuous pulse on icon (starts after 600ms) ──
        Handler(Looper.getMainLooper()).postDelayed({
            val pX = ObjectAnimator.ofFloat(icon, "scaleX", 1f, 1.08f, 1f).apply {
                repeatCount = ValueAnimator.INFINITE
            }
            val pY = ObjectAnimator.ofFloat(icon, "scaleY", 1f, 1.08f, 1f).apply {
                repeatCount = ValueAnimator.INFINITE
            }

            val pulse = AnimatorSet().apply {
                playTogether(pX, pY)
                duration = 1400
                interpolator = AccelerateDecelerateInterpolator()
            }
            pulse.start()
        }, 600)

        // ── 3. Title slides up (200ms delay) ─────────────────────
        Handler(Looper.getMainLooper()).postDelayed({
            AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(title, "alpha", 0f, 1f),
                    ObjectAnimator.ofFloat(title, "translationY", 40f, 0f)
                )
                duration = 500
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }
        },200)

        // ── 4. Tagline slides up (450ms delay) ───────────────────
        Handler(Looper.getMainLooper()).postDelayed({
            AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(tagline, "alpha", 0f, 1f),
                    ObjectAnimator.ofFloat(tagline, "translationY", 40f, 0f)
                )
                duration = 500
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }
        }, 450)

        // ── 5. Pills fade+slide up (750ms delay) ─────────────────
        Handler(Looper.getMainLooper()).postDelayed({
            AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(pills, "alpha", 0f, 1f),
                    ObjectAnimator.ofFloat(pills, "translationY", 40f, 0f)
                )
                duration = 500
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }
        }, 750)

        // ── 6. Progress bar fades in then animates to 100 (1000ms delay) ──
        Handler(Looper.getMainLooper()).postDelayed({
            // Fade in bar + label
            ObjectAnimator.ofFloat(progress, "alpha", 0f, 1f).apply {
                duration = 300; start()
            }
            ObjectAnimator.ofFloat(loadLabel, "alpha", 0f, 1f).apply {
                duration = 300; start()
            }

            // Fill progress over ~3.5 seconds (remaining splash time)
            val fillDuration = SPLASH_DURATION - 1000L - 300L
            ValueAnimator.ofInt(0, 100).apply {
                duration = fillDuration
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { progress.progress = it.animatedValue as Int }
                start()
            }

            // Cycle loading messages as progress grows
            val messages = listOf(
                "Loading your wellness journey…",
                "Preparing daily routines…",
                "Setting up your goals…",
                "Almost ready to thrive! 🌿"
            )

            val interval = fillDuration / messages.size

            for (i in messages.indices) {
                val msg = messages[i]
                Handler(Looper.getMainLooper()).postDelayed({
                    loadLabel.text = msg
                }, interval * i)
            }
        }, 1000)

        // ── 7. Bottom quote fades in (1200ms delay) ──────────────
        Handler(Looper.getMainLooper()).postDelayed({
            AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(quote, "alpha", 0f,1f),
                    ObjectAnimator.ofFloat(quote, "translationY", 20f, 0f)
                )
                duration = 600
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }
        },1200)
    }
}