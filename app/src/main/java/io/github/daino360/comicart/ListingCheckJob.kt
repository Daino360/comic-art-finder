package io.github.daino360.comicart

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.search.alerts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Checks the listings on the phone about every 6 hours. Android decides the exact time. */
class ListingCheckJob : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { check(applicationContext) }
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters) = true

    companion object {
        fun schedule(context: Context) {
            val scheduler = context.getSystemService(JobScheduler::class.java)
            if (scheduler.getPendingJob(1) != null) return
            val job = JobInfo.Builder(1, ComponentName(context, ListingCheckJob::class.java))
                .setPeriodic(6 * 60 * 60 * 1000L)
                .build()
            scheduler.schedule(job)
        }

        suspend fun check(context: Context) {
            val container = context.container
            val manager = context.getSystemService(NotificationManager::class.java)
            if (!manager.areNotificationsEnabled()) return
            val settings = container.settings.settings.value
            val prefs = context.getSharedPreferences("notified", Context.MODE_PRIVATE)
            val notified = prefs.getStringSet("keys", emptySet()).orEmpty().toSet()
            val found = alerts(
                container.searchEngine,
                container.listings.observeListings().first(),
                settings.follows,
                container.savedSearches.observe().first(),
                container.favourites.notes.value.keys,
                notified,
                container.dataset.rates,
                System.currentTimeMillis(),
            )
            val done = mutableSetOf<String>()

            fun post(id: Int, channel: String, channelNameRes: Int, titleRes: Int, type: String, items: List<Listing>) {
                if (items.isEmpty()) return
                val title = context.getString(titleRes, items.size)
                manager.createNotificationChannel(
                    NotificationChannel(channel, context.getString(channelNameRes), NotificationManager.IMPORTANCE_DEFAULT),
                )
                val open = PendingIntent.getActivity(
                    context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
                )
                val text = items.joinToString("\n") { it.title }
                manager.notify(
                    id,
                    Notification.Builder(context, channel)
                        .setSmallIcon(android.R.drawable.ic_popup_reminder)
                        .setContentTitle(title)
                        .setContentText(items.first().title)
                        .setStyle(Notification.BigTextStyle().bigText(text))
                        .setContentIntent(open)
                        .setAutoCancel(true)
                        .build(),
                )
                done += items.map { "$type:${it.id}" }
            }

            if (settings.notifyNewListings) post(1, "New listings", R.string.channel_new, R.string.alert_new, "new", found.newListings)
            if (settings.notifyAuctionEnding) post(2, "Auctions", R.string.channel_auctions, R.string.alert_auction, "auction", found.endingSoon)
            prefs.edit().putStringSet("keys", notified + done).apply()
        }
    }
}
