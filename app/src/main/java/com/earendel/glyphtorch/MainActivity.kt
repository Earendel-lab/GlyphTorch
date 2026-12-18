package com.earendel.glyphtorch

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import com.google.android.material.slider.Slider

class MainActivity : AppCompatActivity(), GlyphHelper.Listener {

    private lateinit var track: FrameLayout
    private lateinit var thumb: FrameLayout
    private lateinit var toggleIcon: ImageView
    private lateinit var customToast: TextView
    private lateinit var brightnessSlider: Slider
    private lateinit var brightnessValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        track = findViewById(R.id.bigToggleTrack)
        thumb = findViewById(R.id.bigToggleThumb)
        toggleIcon = findViewById(R.id.toggleIcon)
        customToast = findViewById(R.id.customToast)
        brightnessSlider = findViewById(R.id.brightnessSlider)

        GlyphHelper.initIfNeeded(this)

        SegmentRows.populate(
            this,
            findViewById<LinearLayout>(R.id.tipsGroup),
            listOf(
                SegmentRows.Row(R.drawable.ic_sos, "SOS mode", "Long-press the toggle when off"),
                SegmentRows.Row(R.drawable.ic_qs_tile, "Quick Settings tile", "Tap to toggle, long-press for SOS")
            )
        )

        findViewById<View>(R.id.kebabButton).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }

        brightnessValue = findViewById(R.id.brightnessValue)
        brightnessSlider.value = GlyphHelper.brightnessPercent.toFloat()
        brightnessValue.text = "${GlyphHelper.brightnessPercent}%"
        brightnessSlider.addOnChangeListener { _, value, fromUser ->
            val percent = Math.round(value)
            brightnessValue.text = "$percent%"
            if (fromUser) {
                GlyphHelper.setBrightness(this, percent)
            }
        }

        thumb.setOnClickListener {
            GlyphHelper.toggle(this)
        }

        thumb.setOnLongClickListener {
            if (!GlyphHelper.isGlyphOn) {
                GlyphHelper.startSOS(this)
                true
            } else {
                false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        GlyphHelper.addListener(this)
        updateToggleVisuals(animate = false)
    }

    override fun onPause() {
        super.onPause()
        GlyphHelper.removeListener(this)
    }

    override fun onTorchStateChanged(isOn: Boolean, isSOS: Boolean) {
        runOnUiThread {
            updateToggleVisuals(animate = true)
            if (isSOS) {
                showCustomToast("SOS ACTIVE")
            } else {
                showCustomToast(if (isOn) "Glyph ON" else "Glyph OFF")
            }
        }
    }

    override fun onError(message: String) {
        runOnUiThread {
            showCustomToast(message)
        }
    }

    private fun updateToggleVisuals(animate: Boolean) {
        val density = resources.displayMetrics.density
        val trackWidthPx = 256f * density
        val thumbWidthPxOn = 104f * density
        val thumbWidthPxOff = 92f * density
        val marginPx = 12f * density
        
        val isTorchOn = GlyphHelper.isGlyphOn
        val isSOS = GlyphHelper.isSOSMode

        toggleIcon.setImageResource(if (isSOS) R.drawable.ic_sos else R.drawable.ic_qs_tile)
        toggleIcon.imageTintList = ColorStateList.valueOf(
            if (isTorchOn) ContextCompat.getColor(this, R.color.thumb_red) else Color.WHITE
        )

        val targetScale = if (isTorchOn) 1f else (thumbWidthPxOff / thumbWidthPxOn)
        
        val targetTranslationX = if (isTorchOn) {
            trackWidthPx - thumbWidthPxOn - (marginPx * 2)
        } else {
            0f
        }

        if (animate) {
            thumb.animate()
                .translationX(targetTranslationX)
                .scaleX(targetScale)
                .scaleY(targetScale)
                .setDuration(250)
                .setInterpolator(FastOutSlowInInterpolator())
                .start()
        } else {
            thumb.translationX = targetTranslationX
            thumb.scaleX = targetScale
            thumb.scaleY = targetScale
        }

        if (isTorchOn) {
            track.setBackgroundResource(R.drawable.toggle_track_on)
            thumb.setBackgroundResource(R.drawable.toggle_thumb_on)
        } else {
            track.setBackgroundResource(R.drawable.toggle_track_off)
            thumb.setBackgroundResource(R.drawable.toggle_thumb_off)
        }
    }

    private fun showCustomToast(message: String) {
        customToast.text = message
        customToast.animate().cancel()
        customToast.alpha = 1f
        customToast.animate()
            .alpha(0f)
            .setStartDelay(1000)
            .setDuration(150)
            .setListener(null)
            .start()
    }
}
