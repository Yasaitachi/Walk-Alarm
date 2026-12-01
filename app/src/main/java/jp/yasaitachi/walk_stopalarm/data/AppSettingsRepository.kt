package jp.yasaitachi.walk_stopalarm.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val timerAddMinutes: Int = 1,
    val defaultStepCount: Int = 10,
    val defaultAutoStopSeconds: Int = 60,
    val defaultSoundTitle: String = "端末標準のアラーム/タイマー音",
    val defaultSoundUri: String = ""
)

class AppSettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("walk_stop_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        try {
            val addMin = prefs.getInt("timer_add_minutes", 1)
            val steps = prefs.getInt("default_step_count", 10)
            val autoStop = prefs.getInt("default_auto_stop_seconds", 60)
            val soundTitle = prefs.getString("default_sound_title", "端末標準のアラーム/タイマー音") ?: "端末標準のアラーム/タイマー音"
            val soundUri = prefs.getString("default_sound_uri", "") ?: ""

            _settings.value = AppSettings(
                timerAddMinutes = addMin,
                defaultStepCount = steps,
                defaultAutoStopSeconds = autoStop,
                defaultSoundTitle = soundTitle,
                defaultSoundUri = soundUri
            )
        } catch (e: Exception) {
            e.printStackTrace()
            _settings.value = AppSettings()
        }
    }

    fun updateTimerAddMinutes(minutes: Int) {
        try {
            _settings.value = _settings.value.copy(timerAddMinutes = minutes)
            prefs.edit().putInt("timer_add_minutes", minutes).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateDefaultStepCount(steps: Int) {
        try {
            _settings.value = _settings.value.copy(defaultStepCount = steps)
            prefs.edit().putInt("default_step_count", steps).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateDefaultAutoStopSeconds(seconds: Int) {
        try {
            _settings.value = _settings.value.copy(defaultAutoStopSeconds = seconds)
            prefs.edit().putInt("default_auto_stop_seconds", seconds).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateDefaultSound(title: String, uri: String) {
        try {
            _settings.value = _settings.value.copy(defaultSoundTitle = title, defaultSoundUri = uri)
            prefs.edit()
                .putString("default_sound_title", title)
                .putString("default_sound_uri", uri)
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
