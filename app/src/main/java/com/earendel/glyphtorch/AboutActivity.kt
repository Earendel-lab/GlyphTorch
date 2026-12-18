package com.earendel.glyphtorch

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_about)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.aboutRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.backButton).setOnClickListener { finish() }

        SegmentRows.populate(
            this,
            findViewById<LinearLayout>(R.id.aboutGroup),
            listOf(
                SegmentRows.Row(R.drawable.ic_person, "Developer", "Earendel") { open(WEBSITE) },
                SegmentRows.Row(R.drawable.ic_public, "Website", "Visit page") { open(WEBSITE) },
                SegmentRows.Row(R.drawable.ic_description, "License", "GPL 3.0") { open("$REPO/blob/main/LICENSE") },
                SegmentRows.Row(R.drawable.ic_code, "Source code", "GitHub") { open(REPO) },
                SegmentRows.Row(R.drawable.ic_star, "Star the repo", "GitHub") { open(REPO) },
                SegmentRows.Row(R.drawable.ic_update, "App version", versionName())
            )
        )
    }

    private fun versionName(): String {
        return try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun open(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
        }
    }

    private companion object {
        const val WEBSITE = "https://earendel.pages.dev"
        const val REPO = "https://github.com/Earendel-lab/GlyphTorch"
    }
}
