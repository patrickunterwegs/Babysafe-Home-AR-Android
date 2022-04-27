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
import androidx.preference.PreferenceManager
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.model.BabysafeModel


class NotificationPublisher : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = intent.getParcelableExtra<Notification>(SAFETYTIP_NOTIFICATION)
        notification?.`when` = System.currentTimeMillis()                               // overwriting the creation time to show the current trigger time when the notification is shown
        val safetyTipId = intent.getIntExtra(SAFETYTIP_ID, -1)

        if(safetyTipId < 0 || safetyTipId > SafetyTip.values().size) {
            notificationManager.cancel(safetyTipId)
        } else {
            val curSafetyTip = SafetyTip.values()[safetyTipId]

            // get the unlocked articles to doublecheck if it is already there
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val safetyTipsUnlocked = SafetyTip.getBabySafetyTipFromStringList(prefs.getStringSet(BabysafeModel.PREFS_SAFETYTIPS_UNLOCKED, null)?.toMutableList())

            if(safetyTipsUnlocked.contains(curSafetyTip))
                notificationManager.cancel(safetyTipId)
            else {
                notificationManager.notify(safetyTipId, notification)
                prefs.edit().putString(BabysafeModel.PREFS_SAFETYTIPS_UNLOCKED_NEW, curSafetyTip.name).apply()

            }
        }
    }

    companion object {
        var SAFETYTIP_ID = "safetytip-id"   // identifier behind the value for alarmId
        var SAFETYTIP_NOTIFICATION = "safetyTipNotification"
    }
}