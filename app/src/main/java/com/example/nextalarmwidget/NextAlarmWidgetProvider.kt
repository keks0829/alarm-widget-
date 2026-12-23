package com.example.nextalarmwidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.text.format.DateFormat
import android.widget.RemoteViews
import java.util.Date

class NextAlarmWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        when (intent.action) {
            AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED,
            AppWidgetManager.ACTION_APPWIDGET_UPDATE -> {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val componentName = ComponentName(context, NextAlarmWidgetProvider::class.java)
                val ids = appWidgetManager.getAppWidgetIds(componentName)
                if (ids.isNotEmpty()) {
                    onUpdate(context, appWidgetManager, ids)
                }
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_next_alarm)
            views.setTextViewText(R.id.tv_next_alarm, getNextAlarmText(context))

            val openIntent = createOpenClockIntent(context)
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun getNextAlarmText(context: Context): String {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            val nextAlarm = alarmManager?.nextAlarmClock ?: return "—"

            val triggerDate = Date(nextAlarm.triggerTime)
            val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
            return DateFormat.format(pattern, triggerDate).toString()
        }

        private fun createOpenClockIntent(context: Context): Intent {
            val samsungClock = Intent().apply {
                component = ComponentName(
                    "com.sec.android.app.clockpackage",
                    "com.sec.android.app.clockpackage.ClockPackage"
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val pm = context.packageManager
            if (samsungClock.resolveActivity(pm) != null) {
                return samsungClock
            }
            return Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }
}
