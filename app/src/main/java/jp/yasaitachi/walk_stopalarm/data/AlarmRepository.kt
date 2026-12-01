package jp.yasaitachi.walk_stopalarm.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

class AlarmRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("walk_stop_alarms", Context.MODE_PRIVATE)

    private val _alarms = MutableStateFlow<List<AlarmItem>>(emptyList())
    val alarms: StateFlow<List<AlarmItem>> = _alarms.asStateFlow()

    init {
        loadAlarms()
    }

    private fun loadAlarms() {
        try {
            val jsonStr = prefs.getString("alarm_list", null)
            if (jsonStr.isNullOrEmpty()) {
                val defaultAlarm = AlarmItem(
                    id = "default_alarm_1",
                    hour = 6,
                    minute = 0,
                    isEnabled = true,
                    daysOfWeek = listOf(true, true, true, true, true, true, true),
                    soundTitle = "端末標準のアラーム音",
                    soundUri = "",
                    isRepeat = true,
                    isWalkToStop = true,
                    stepCount = 10,
                    isVibrate = true,
                    label = "目覚まし"
                )
                val list = listOf(defaultAlarm)
                saveAlarms(list)
                _alarms.value = list
            } else {
                val jsonArray = JSONArray(jsonStr)
                val list = mutableListOf<AlarmItem>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    list.add(AlarmItem.fromJsonObject(obj))
                }
                _alarms.value = list
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _alarms.value = emptyList()
        }
    }

    fun saveAlarms(list: List<AlarmItem>) {
        try {
            _alarms.value = list
            val jsonArray = JSONArray()
            list.forEach { jsonArray.put(it.toJsonObject()) }
            prefs.edit().putString("alarm_list", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addAlarm(alarm: AlarmItem) {
        val current = _alarms.value.toMutableList()
        current.add(alarm)
        saveAlarms(current)
    }

    fun updateAlarm(alarm: AlarmItem) {
        val current = _alarms.value.toMutableList()
        val index = current.indexOfFirst { it.id == alarm.id }
        if (index != -1) {
            current[index] = alarm
            saveAlarms(current)
        }
    }

    fun deleteAlarm(id: String) {
        val current = _alarms.value.filter { it.id != id }
        saveAlarms(current)
    }

    fun toggleAlarm(id: String, enabled: Boolean) {
        val current = _alarms.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index != -1) {
            current[index] = current[index].copy(isEnabled = enabled)
            saveAlarms(current)
        }
    }
}
