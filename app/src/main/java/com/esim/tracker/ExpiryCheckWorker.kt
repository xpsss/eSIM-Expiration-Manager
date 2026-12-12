package com.esim.tracker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class ExpiryCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        checkAndNotify(applicationContext, forceTest = false)
        return Result.success()
    }

    companion object {
        const val PREFS_NAME = "esim_tracker_prefs"
        const val KEY_RECORDS = "records_json"
        const val KEY_LAST_NOTIFIED = "last_notified_date"
        private const val CHANNEL_ID = "esim_expiry_channel"

        fun checkAndNotify(context: Context, forceTest: Boolean) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val todayStr = sdf.format(Date())

            if (!forceTest && prefs.getString(KEY_LAST_NOTIFIED, "") == todayStr) {
                return
            }

            val raw = prefs.getString(KEY_RECORDS, "[]") ?: "[]"
            val arr = try {
                JSONArray(raw)
            } catch (_: Exception) {
                JSONArray()
            }

            val todayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val urgentLines = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val label = obj.optString("label", "eSIM")
                val phone = obj.optString("phone", "")
                val expiryStr = obj.optString("expiryDate", "")
                val alertDays = obj.optInt("alertDays", 7)
                if (expiryStr.isBlank()) continue

                val expDate = try {
                    sdf.parse(expiryStr)
                } catch (_: Exception) {
                    null
                } ?: continue

                val expCal = Calendar.getInstance().apply {
                    time = expDate
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val diffDays = TimeUnit.MILLISECONDS.toDays(expCal.timeInMillis - todayCal.timeInMillis).toInt()
                if (diffDays <= alertDays) {
                    val status = when {
                        diffDays < 0 -> "已过期 ${-diffDays} 天"
                        diffDays == 0 -> "今天到期"
                        else -> "剩余 $diffDays 天"
                    }
                    urgentLines.add("$label ($phone)：$status")
                }
            }

            if (urgentLines.isNotEmpty()) {
                val title = "eSIM 到期提醒 (${urgentLines.size} 张需关注)"
                val body = urgentLines.take(4).joinToString("\n")
                showNotification(context, title, body)
                prefs.edit().putString(KEY_LAST_NOTIFIED, todayStr).apply()
            } else if (forceTest) {
                showNotification(
                    context,
                    "eSIM 管家通知已开启",
                    "后台定时提醒已就绪，当前所有号码均在安全有效期内。"
                )
            }
        }

        private fun showNotification(context: Context, title: String, body: String) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "eSIM 到期提醒",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "当 eSIM 手机号码即将到期或已过期时发送提醒"
                }
                nm.createNotificationChannel(channel)
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body.lines().firstOrNull() ?: body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            nm.notify(1001, notification)
        }
    }
}
