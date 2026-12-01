package jp.yasaitachi.walk_stopalarm.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class WorldClockItem(
    val id: String,
    val cityName: String,
    val timeZoneId: String
) {
    fun getFormattedTime(): String {
        return try {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone(timeZoneId)
            sdf.format(Date())
        } catch (e: Exception) {
            "--:--"
        }
    }

    fun getTimeDifference(): String {
        return try {
            val localTz = TimeZone.getDefault()
            val cityTz = TimeZone.getTimeZone(timeZoneId)
            val now = System.currentTimeMillis()
            val localOffset = localTz.getOffset(now)
            val cityOffset = cityTz.getOffset(now)
            val diffHours = (cityOffset - localOffset) / (1000 * 60 * 60)
            val sign = if (diffHours >= 0) "+" else ""
            "現地時間 (時差 ${sign}${diffHours}時間)"
        } catch (e: Exception) {
            "時差 --"
        }
    }
}
