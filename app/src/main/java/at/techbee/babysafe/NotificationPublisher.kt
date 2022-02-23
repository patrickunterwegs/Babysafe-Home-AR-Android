/*
 * Copyright (c) Techbee e.U.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the GNU Public License v3.0
 * which accompanies this distribution, and is available at
 * http://www.gnu.org/licenses/gpl.html
 */

package at.techbee.babysafe

import android.app.Notification
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import at.techbee.babysafe.model.BabysafeModel


class NotificationPublisher : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = intent.getParcelableExtra<Notification>(NOTIFICATION)
        notification?.`when` = System.currentTimeMillis()                               // overwriting the creation time to show the current trigger time when the notification is shown
        val postId = intent.getIntExtra(NOTIFICATION_ID, 0)

        // get the unlocked articles just to check if it was
        val prefs = context.getSharedPreferences(BabysafeModel.PREFS_MODEL, Context.MODE_PRIVATE)
        val nextArticleUnlockTime = prefs.getLong(BabysafeModel.PREFS_MODEL_ARTICLE_UNLOCK_TIME, 0L)

        // if the nextArticleUnlockTime is in the past, the current article is unread and the notification is sent
        // if the nextArticleUnlockTime is in the future, the current article is already read and no notification is necessary
        if(nextArticleUnlockTime < System.currentTimeMillis())
            notificationManager.notify(postId, notification)
        else
            notificationManager.cancel(postId)
    }

    companion object {
        var NOTIFICATION_ID = "notification-id"   // identifier behind the value for alarmId
        var NOTIFICATION = "articleNotification"
    }
}