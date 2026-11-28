package com.aashish.myrings.service

import com.aashish.myrings.BlePermissions
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Restarts background syncing after the phone reboots or the app is updated, like the official app. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        if (BlePermissions.canConnect(ctx) && RingManager.get(ctx).store.rings().isNotEmpty()) RingService.start(ctx)
    }
}
