package com.tonystark.jarvis.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.tonystark.jarvis.service.JarvisService

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // ဖုန်းပွင့်လာတာ (သို့) App Update ဖြစ်တာကို ဖမ်းမယ်
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {

            Log.d("JARVIS_BOOT", "System Rebooted. Reactivating JARVIS Core...")

            // JarvisService (Immortal Service) ကို လှမ်းနှိုးမယ်
            val serviceIntent = Intent(context, JarvisService::class.java)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Android 8.0 အထက်ဆိုရင် Foreground Service အနေနဲ့ စမယ်
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        }
    }
}