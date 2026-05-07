package com.example.kazilink

import android.app.Application as AndroidApplication
import com.cloudinary.android.MediaManager

class KaziLinkApp : AndroidApplication() {
    override fun onCreate() {
        super.onCreate()
        
        val config = mapOf(
            "cloud_name" to "dpjyg5o2i",
            "api_key" to "884557239671564",
            "api_secret" to "zDCJI9-mS4DdyfEijd8nxwZmpjw",
            "secure" to true
        )

        MediaManager.init(this, config)
    }
}
