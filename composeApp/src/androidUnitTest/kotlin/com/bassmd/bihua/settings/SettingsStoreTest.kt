package com.bassmd.bihua.settings

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsStoreTest {
    private lateinit var context: Context
    private lateinit var store: SettingsStore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        File(context.filesDir, "datastore/bihua_prefs.preferences_pb").delete()
        store = SettingsStore(context)
    }

    @After
    fun tearDown() {
        File(context.filesDir, "datastore/bihua_prefs.preferences_pb").delete()
    }

    @Test
    fun settingsWritesDoNotRunOnTheMainThread() = runBlocking {
        val main = Looper.getMainLooper()
        var ranOnMain = false
        store.updateSettings { current ->
            ranOnMain = Looper.myLooper() == main
            current.copy(dailyNewGoal = 7)
        }
        assertFalse("settings transform ran on the main thread", ranOnMain)
        assertEquals(7, store.currentSettings().dailyNewGoal)
    }

}
