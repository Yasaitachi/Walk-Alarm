package jp.yasaitachi.walk_stopalarm.data

import org.json.JSONObject
import java.util.UUID

data class TimerItem(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "タイマー",
    val initialDurationSeconds: Long = 60L,
    val remainingSeconds: Long = 60L,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val soundTitle: String = "端末標準のタイマー音",
    val soundUri: String = "",
    val isAutoStop: Boolean = true,
    val autoStopSeconds: Int = 60
) {
    fun formatRemainingTime(): String {
        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        return String.format("%d : %02d", minutes, seconds)
    }

    fun toJsonObject(): JSONObject {
        val json = JSONObject()
        json.put("id", id)
        json.put("label", label)
        json.put("initialDurationSeconds", initialDurationSeconds)
        json.put("remainingSeconds", remainingSeconds)
        json.put("isRunning", isRunning)
        json.put("isPaused", isPaused)
        json.put("soundTitle", soundTitle)
        json.put("soundUri", soundUri)
        json.put("isAutoStop", isAutoStop)
        json.put("autoStopSeconds", autoStopSeconds)
        return json
    }

    companion object {
        fun fromJsonObject(json: JSONObject): TimerItem {
            return TimerItem(
                id = json.optString("id", UUID.randomUUID().toString()),
                label = json.optString("label", "タイマー"),
                initialDurationSeconds = json.optLong("initialDurationSeconds", 60L),
                remainingSeconds = json.optLong("remainingSeconds", 60L),
                isRunning = json.optBoolean("isRunning", false),
                isPaused = json.optBoolean("isPaused", false),
                soundTitle = json.optString("soundTitle", "端末標準のタイマー音"),
                soundUri = json.optString("soundUri", ""),
                isAutoStop = json.optBoolean("isAutoStop", true),
                autoStopSeconds = json.optInt("autoStopSeconds", 60)
            )
        }
    }
}
