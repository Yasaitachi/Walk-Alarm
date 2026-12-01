package jp.yasaitachi.walk_stopalarm.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class WorldClockRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("walk_stop_world_clocks", Context.MODE_PRIVATE)

    private val _cities = MutableStateFlow<List<WorldClockItem>>(emptyList())
    val cities: StateFlow<List<WorldClockItem>> = _cities.asStateFlow()

    init {
        loadCities()
    }

    private fun loadCities() {
        try {
            val jsonStr = prefs.getString("city_list", null)
            if (jsonStr.isNullOrEmpty()) {
                val defaults = listOf(
                    WorldClockItem("1", "日本 - 東京", "Asia/Tokyo"),
                    WorldClockItem("2", "イギリス - ロンドン", "Europe/London"),
                    WorldClockItem("3", "アメリカ - ニューヨーク", "America/New_York"),
                    WorldClockItem("4", "フランス - パリ", "Europe/Paris"),
                    WorldClockItem("5", "オーストラリア - シドニー", "Australia/Sydney")
                )
                saveCities(defaults)
            } else {
                val jsonArray = JSONArray(jsonStr)
                val list = mutableListOf<WorldClockItem>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    list.add(
                        WorldClockItem(
                            id = obj.optString("id"),
                            cityName = obj.optString("cityName"),
                            timeZoneId = obj.optString("timeZoneId")
                        )
                    )
                }
                _cities.value = list
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _cities.value = emptyList()
        }
    }

    fun saveCities(list: List<WorldClockItem>) {
        try {
            _cities.value = list
            val jsonArray = JSONArray()
            list.forEach { item ->
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("cityName", item.cityName)
                obj.put("timeZoneId", item.timeZoneId)
                jsonArray.put(obj)
            }
            prefs.edit().putString("city_list", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addCity(item: WorldClockItem) {
        val current = _cities.value.toMutableList()
        if (current.none { it.timeZoneId == item.timeZoneId && it.cityName == item.cityName }) {
            current.add(item)
            saveCities(current)
        }
    }

    fun deleteCity(id: String) {
        val current = _cities.value.filter { it.id != id }
        saveCities(current)
    }
}
