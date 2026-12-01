package jp.yasaitachi.walk_stopalarm.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

class TimerRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("walk_stop_timers", Context.MODE_PRIVATE)

    private val _timers = MutableStateFlow<List<TimerItem>>(emptyList())
    val timers: StateFlow<List<TimerItem>> = _timers.asStateFlow()

    init {
        loadTimers()
    }

    private fun loadTimers() {
        try {
            val jsonStr = prefs.getString("timer_list", null)
            if (jsonStr.isNullOrEmpty()) {
                val default1 = TimerItem(
                    id = "timer_1",
                    label = "カップラーメン",
                    initialDurationSeconds = 180L,
                    remainingSeconds = 180L,
                    isRunning = false,
                    isPaused = false
                )
                val default2 = TimerItem(
                    id = "timer_2",
                    label = "タイマー 1分",
                    initialDurationSeconds = 60L,
                    remainingSeconds = 60L,
                    isRunning = false,
                    isPaused = true
                )
                val list = listOf(default1, default2)
                saveTimers(list)
                _timers.value = list
            } else {
                val jsonArray = JSONArray(jsonStr)
                val list = mutableListOf<TimerItem>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    list.add(TimerItem.fromJsonObject(obj))
                }
                _timers.value = list
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _timers.value = emptyList()
        }
    }

    fun saveTimers(list: List<TimerItem>) {
        try {
            _timers.value = list
            val jsonArray = JSONArray()
            list.forEach { jsonArray.put(it.toJsonObject()) }
            prefs.edit().putString("timer_list", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateTimersInMemory(list: List<TimerItem>) {
        _timers.value = list
    }

    fun addTimer(timer: TimerItem) {
        val current = _timers.value.toMutableList()
        current.add(timer)
        saveTimers(current)
    }

    fun updateTimer(timer: TimerItem) {
        val current = _timers.value.toMutableList()
        val index = current.indexOfFirst { it.id == timer.id }
        if (index != -1) {
            current[index] = timer
            saveTimers(current)
        }
    }

    fun deleteTimer(id: String) {
        val current = _timers.value.filter { it.id != id }
        saveTimers(current)
    }
}
