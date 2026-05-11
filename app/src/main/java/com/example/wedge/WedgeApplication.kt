package com.example.wedge

import android.app.Application
import com.example.wedge.data.ExpenseDatabase
import com.google.firebase.FirebaseApp

class WedgeApplication : Application() {
    val database: ExpenseDatabase by lazy { ExpenseDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
