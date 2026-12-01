package jp.yasaitachi.walk_stopalarm.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import jp.yasaitachi.walk_stopalarm.data.AlarmRepository

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val repository = AlarmRepository(context)
            val scheduler = AlarmScheduler(context)
            repository.alarms.value.forEach { alarm ->
                if (alarm.isEnabled) {
                    scheduler.schedule(alarm)
                }
            }
        }
    }
}
