package com.earendel.glyphtorch

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class SosTriggerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        GlyphHelper.startSOS(applicationContext)
        
        finish()
    }
}
