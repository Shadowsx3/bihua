package com.bassmd.bihua

import android.app.Application
import com.bassmd.bihua.diagnostics.CrashHandler
import com.bassmd.bihua.platform.AndroidPlatformServices
import com.bassmd.bihua.reminder.ReminderNotifications
import com.bassmd.bihua.platform.Services

class BihuaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Services.install(AndroidPlatformServices(this))
        CrashHandler.install(this)
        // Create the channel before the permission request so Android 13+
        // settings and the system prompt show what the reminder is for.
        ReminderNotifications.ensureChannel(this)
    }
}
