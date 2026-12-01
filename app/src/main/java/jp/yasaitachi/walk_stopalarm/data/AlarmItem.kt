package jp.yasaitachi.walk_stopalarm.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AlarmItem(
    val id: String = UUID.randomUUID().toString(),
    val hour: Int = 6,
    val minute: Int = 0,
    val isEnabled: Boolean = true,
    val daysOfWeek: List<Boolean> = listOf(false, true, true, true, true, true, false), // 日, 月, 火, 水, 木, 金, 土
    val soundTitle: String = "端末標準のアラーム音",
    val soundUri: String = "",
    val isRepeat: Boolean = true,
    val isWalkToStop: Boolean = true,
    val stepCount: Int = 10,
    val isVibrate: Boolean = true,
    val label: String = "目覚まし"
) {
    fun formatTime(): String {
        return String.format("%02d:%02d", hour, minute)
    }

    fun toJsonObject(): JSONObject {
        val json = JSONObject()
        json.put("id", id)
        json.put("hour", hour)
        json.put("minute", minute)
        json.put("isEnabled", isEnabled)
        val daysArray = JSONArray()
        daysOfWeek.forEach { daysArray.put(it) }
        json.put("daysOfWeek", daysArray)
        json.put("soundTitle", soundTitle)
        json.put("soundUri", soundUri)
        json.put("isRepeat", isRepeat)
        json.put("isWalkToStop", isWalkToStop)
        json.put("stepCount", stepCount)
        json.put("isVibrate", isVibrate)
        json.put("label", label)
        return json
    }

    companion object {
        fun fromJsonObject(json: JSONObject): AlarmItem {
            val daysArray = json.optJSONArray("daysOfWeek")
            val days = mutableListOf<Boolean>()
            if (daysArray != null) {
                for (i in 0 until daysArray.length()) {
                    days.add(daysArray.optBoolean(i, false))
                }
            } else {
                days.addAll(listOf(false, true, true, true, true, true, false))
            }
            return AlarmItem(
                id = json.optString("id", UUID.randomUUID().toString()),
                hour = json.optInt("hour", 6),
                minute = json.optInt("minute", 0),
                isEnabled = json.optBoolean("isEnabled", true),
                daysOfWeek = days,
                soundTitle = json.optString("soundTitle", "端末標準のアラーム音"),
                soundUri = json.optString("soundUri", ""),
                isRepeat = json.optBoolean("isRepeat", true),
                isWalkToStop = json.optBoolean("isWalkToStop", true),
                stepCount = json.optInt("stepCount", 10),
                isVibrate = json.optBoolean("isVibrate", true),
                label = json.optString("label", "目覚まし")
            )
        }
    }
}
