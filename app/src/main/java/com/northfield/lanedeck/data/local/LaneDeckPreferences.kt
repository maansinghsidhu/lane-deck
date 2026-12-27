package com.northfield.lanedeck.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.lanedeck.domain.PoolCourse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.laneDeckDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lanedeck_prefs",
)

data class LaneDeckSettings(
    val selectedCourse: PoolCourse = PoolCourse.SC_25M,
    val dynamicColorEnabled: Boolean = false,
    val audioCueEnabled: Boolean = true,
    val flashCueEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val debugProPreview: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val lastSyncUid: String? = null,
)

class LaneDeckPreferences(context: Context) {
    private val store = context.applicationContext.laneDeckDataStore

    val settingsFlow: Flow<LaneDeckSettings> = store.data.map { prefs ->
        LaneDeckSettings(
            selectedCourse = PoolCourse.entries.firstOrNull {
                it.name == prefs[KEY_COURSE]
            } ?: PoolCourse.SC_25M,
            dynamicColorEnabled = prefs[KEY_DYNAMIC_COLOR] ?: false,
            audioCueEnabled = prefs[KEY_AUDIO_CUE] ?: true,
            flashCueEnabled = prefs[KEY_FLASH_CUE] ?: true,
            keepScreenOn = prefs[KEY_KEEP_SCREEN_ON] ?: true,
            debugProPreview = prefs[KEY_DEBUG_PRO_PREVIEW] ?: false,
            lastSyncEpochMs = prefs[KEY_LAST_SYNC_MS] ?: 0L,
            lastSyncUid = prefs[KEY_LAST_SYNC_UID],
        )
    }

    suspend fun getSnapshot(): LaneDeckSettings = withContext(Dispatchers.IO) {
        settingsFlow.first()
    }

    suspend fun setCourse(course: PoolCourse) = withContext(Dispatchers.IO) {
        store.edit { it[KEY_COURSE] = course.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) = withContext(Dispatchers.IO) {
        store.edit { it[KEY_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAudioCue(enabled: Boolean) = withContext(Dispatchers.IO) {
        store.edit { it[KEY_AUDIO_CUE] = enabled }
    }

    suspend fun setFlashCue(enabled: Boolean) = withContext(Dispatchers.IO) {
        store.edit { it[KEY_FLASH_CUE] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) = withContext(Dispatchers.IO) {
        store.edit { it[KEY_KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setDebugProPreview(enabled: Boolean) = withContext(Dispatchers.IO) {
        store.edit { it[KEY_DEBUG_PRO_PREVIEW] = enabled }
    }

    suspend fun recordCloudSync(uid: String, epochMs: Long) = withContext(Dispatchers.IO) {
        store.edit {
            it[KEY_LAST_SYNC_UID] = uid
            it[KEY_LAST_SYNC_MS] = epochMs
        }
    }

    private companion object {
        val KEY_COURSE = stringPreferencesKey("selected_course")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val KEY_AUDIO_CUE = booleanPreferencesKey("audio_cue")
        val KEY_FLASH_CUE = booleanPreferencesKey("flash_cue")
        val KEY_KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val KEY_DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val KEY_LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
        val KEY_LAST_SYNC_UID = stringPreferencesKey("last_sync_uid")
    }
}
