package com.example.e_media

import android.app.Application
import com.example.e_media.data.AppDatabase

class CineflixApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
}
