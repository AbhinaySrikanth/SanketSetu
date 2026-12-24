package com.abhinay.ISLEnglishGujaratiApp

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import com.abhinay.ISLEnglishGujaratiApp.data.UserStore
import com.abhinay.ISLEnglishGujaratiApp.reminder.Reminder

class SanketSetuApp : Application() {
    val store by lazy { UserStore(this) }

    override fun onCreate() {
        super.onCreate()
        // Android's backup brings the reminder switch back to a new install, but not the job behind it.
        if (store.state.value.reminder) Reminder.schedule(this, ExistingPeriodicWorkPolicy.KEEP)
    }
}
