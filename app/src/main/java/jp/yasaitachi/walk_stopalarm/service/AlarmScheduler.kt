package jp.yasaitachi.walk_stopalarm.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import jp.yasaitachi.walk_stopalarm.data.AlarmItem
import java.util.Calendar

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun schedule(alarm: AlarmItem) {
        if (!alarm.isEnabled) {
            cancel(alarm)
            return
        }

        try {
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra("ALARM_ID", alarm.id)
                putExtra("ALARM_LABEL", alarm.label)
                putExtra("ALARM_SOUND_URI", alarm.soundUri)
                putExtra("ALARM_SOUND_TITLE", alarm.soundTitle)
                putExtra("ALARM_WALK_TO_STOP", alarm.isWalkToStop)
                putExtra("ALARM_STEP_COUNT", alarm.stepCount)
                putExtra("ALARM_VIBRATE", alarm.isVibrate)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, alarm.hour)
                set(Calendar.MINUTE, alarm.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)

                if (before(Calendar.getInstance())) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val showIntent = Intent(context, jp.yasaitachi.walk_stopalarm.MainActivity::class.java)
            val showPendingIntent = PendingIntent.getActivity(
                context,
                alarm.id.hashCode(),
                showIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager?.canScheduleExactAlarms() == false) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                    return
                }
            }

            alarmManager?.setAlarmClock(
                AlarmManager.AlarmClockInfo(calendar.timeInMillis, showPendingIntent),
                pendingIntent
            )
        } catch (e: Exception) {
            e.printStackTrace()
            // フォールバック設定
            try {
                val intent = Intent(context, AlarmReceiver::class.java).apply {
                    putExtra("ALARM_ID", alarm.id)
                    putExtra("ALARM_LABEL", alarm.label)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    alarm.id.hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val calendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, alarm.hour)
                    set(Calendar.MINUTE, alarm.minute)
                    if (before(Calendar.getInstance())) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
                alarmManager?.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    fun scheduleSnooze(
        alarmId: String,
        alarmLabel: String,
        soundUri: String,
        soundTitle: String,
        isWalkToStop: Boolean,
        stepCount: Int,
        isVibrate: Boolean,
        snoozeMinutes: Int = 5
    ) {
        try {
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra("ALARM_ID", alarmId)
                putExtra("ALARM_LABEL", "$alarmLabel (スヌーズ)")
                putExtra("ALARM_SOUND_URI", soundUri)
                putExtra("ALARM_SOUND_TITLE", soundTitle)
                putExtra("ALARM_WALK_TO_STOP", isWalkToStop)
                putExtra("ALARM_STEP_COUNT", stepCount)
                putExtra("ALARM_VIBRATE", isVibrate)
            }

            val snoozeId = (alarmId + "_snooze").hashCode()
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                snoozeId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val triggerTime = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L)

            val showIntent = Intent(context, jp.yasaitachi.walk_stopalarm.MainActivity::class.java)
            val showPendingIntent = PendingIntent.getActivity(
                context,
                snoozeId,
                showIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager?.canScheduleExactAlarms() == false) {
                    alarmManager?.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                    return
                }
            }

            alarmManager?.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerTime, showPendingIntent),
                pendingIntent
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancel(alarm: AlarmItem) {
        try {
            val intent = Intent(context, AlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id.hashCode(),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager?.cancel(pendingIntent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
