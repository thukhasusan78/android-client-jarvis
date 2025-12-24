package com.tonystark.jarvis.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log

class AccessibilityWorker : AccessibilityService() {

    override fun onServiceConnected() {
        Log.d("JARVIS_HANDS", "Service Connected. Ready for strict permission handling.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // Permission တောင်းတဲ့ App ဟုတ်မှ လုပ်မယ်
        val packageName = event.packageName?.toString() ?: ""
        if (isPermissionApp(packageName)) {
            // ဒီနေရာမှာ event.source က null ဖြစ်နိုင်လို့ ? ထည့်ပေးရမယ်
            checkForPermissionButtons(event.source)
        }
    }

    private fun isPermissionApp(packageName: String): Boolean {
        return packageName.contains("packageinstaller") ||
                packageName.contains("permissioncontroller") ||
                packageName.contains("com.lbe.security.miui") ||
                packageName.contains("com.miui.securitycenter")
    }

    // ပြင်ဆင်ချက်: rootNode: AccessibilityNodeInfo? (Question mark ထည့်လိုက်ပါပြီ)
    private fun checkForPermissionButtons(rootNode: AccessibilityNodeInfo?) {
        if (rootNode == null) return // Null ဖြစ်နေရင် ဘာမှမလုပ်ဘဲ ပြန်ထွက်မယ်

        val exactKeywords = listOf(
            "While using the app",
            "Allow only while using the app",
            "Only this time",
            "Allow",
            "ခွင့်ပြုမည်",
            "အသုံးပြုနေစဉ်"
        )

        for (keyword in exactKeywords) {
            val nodes = rootNode.findAccessibilityNodeInfosByText(keyword)

            // nodes က null ဖြစ်နိုင်လား စစ်မယ် (Safety Check)
            if (!nodes.isNullOrEmpty()) {
                for (node in nodes) {
                    val nodeText = node.text?.toString() ?: ""
                    if (!nodeText.equals(keyword, ignoreCase = true)) {
                        continue
                    }

                    if (node.className == "android.widget.Button" || node.isClickable) {
                        Log.d("JARVIS_HANDS", "Clicking EXACT MATCH Button: $keyword")
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        // recycle() မလုပ်ခင် node ရှိမရှိ သေချာမှလုပ်မယ်
                        try { node.recycle() } catch (e: Exception) {}
                        return
                    }
                }
            }
        }
    }

    override fun onInterrupt() {}
}