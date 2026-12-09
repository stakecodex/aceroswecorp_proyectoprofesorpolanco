package com.example.aceroswecorp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var splashRoot: View
    private lateinit var brand: View
    private lateinit var laserAnimation: LaserWAnimationView
    private var fadeStarted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        applySystemBarInsets()

        splashRoot = findViewById(R.id.screen_root)
        brand = findViewById(R.id.splash_brand)
        laserAnimation = findViewById(R.id.splash_laser)
        brand.alpha = 0f
        brand.translationY = 8f * resources.displayMetrics.density

        laserAnimation.onTimelineProgress = ::updateSplash
        laserAnimation.startAnimation()
    }

    override fun onDestroy() {
        if (::laserAnimation.isInitialized) {
            laserAnimation.onTimelineProgress = null
            laserAnimation.cancelAnimation()
        }
        if (::splashRoot.isInitialized) {
            splashRoot.animate().cancel()
        }
        if (::brand.isInitialized) {
            brand.animate().cancel()
        }
        super.onDestroy()
    }

    private fun updateSplash(elapsedMillis: Long) {
        val revealProgress = (
            (elapsedMillis - BRAND_REVEAL_START_MILLIS).toFloat() /
                BRAND_REVEAL_DURATION_MILLIS
            ).coerceIn(0f, 1f)
        val easedProgress = DecelerateInterpolator(2f).getInterpolation(revealProgress)
        brand.alpha = easedProgress
        brand.translationY = 8f * resources.displayMetrics.density * (1f - easedProgress)

        if (elapsedMillis >= FADE_OUT_START_MILLIS && !fadeStarted) {
            fadeStarted = true
            splashRoot.animate()
                .alpha(0f)
                .setDuration(FADE_OUT_DURATION_MILLIS)
                .withEndAction {
                    if (!isFinishing) {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                }
                .start()
        }
    }

    private companion object {
        const val BRAND_REVEAL_START_MILLIS = 1300L
        const val BRAND_REVEAL_DURATION_MILLIS = 500f
        const val FADE_OUT_START_MILLIS = 1850L
        const val FADE_OUT_DURATION_MILLIS = 550L
    }
}
