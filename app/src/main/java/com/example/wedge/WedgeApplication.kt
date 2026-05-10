package com.example.wedge

import android.app.Application
import com.example.wedge.data.ExpenseDatabase

class WedgeApplication : Application() {
    val database: ExpenseDatabase by lazy { ExpenseDatabase.getDatabase(this) }
}
