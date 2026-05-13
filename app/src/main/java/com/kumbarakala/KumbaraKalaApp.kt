package com.kumbarakala

import android.app.Application
import android.util.Log
import com.kumbarakala.data.local.KumbaraDatabase
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class KumbaraKalaApp : Application() {

    @Inject
    lateinit var database: KumbaraDatabase

    override fun onCreate() {
        super.onCreate()
        // Force Room to open the database file NOW so the onCreate callback
        // (which runs ArtisanDataProvider.populate) actually executes.
        // Without this, Room lazily defers creation and no data is ever inserted.
        Thread {
            try {
                val count = database.productDao().getCountSync()
                Log.d("KumbaraKalaApp", "Database opened — $count products loaded")
            } catch (e: Exception) {
                Log.e("KumbaraKalaApp", "Database init error", e)
            }
        }.start()
    }
}
