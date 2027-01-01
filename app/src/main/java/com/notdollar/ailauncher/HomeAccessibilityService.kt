package com.notdollar.ailauncher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/** Optional helper. Enable explicitly in Android Accessibility settings. */
class HomeAccessibilityService : AccessibilityService() {
    private var lastPackage: String? = null
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg != packageName && lastPackage == CHATGPT_PACKAGE && getSharedPreferences("launcher", MODE_PRIVATE).getBoolean("auto_return", false)) {
            // ChatGPT does not expose voice-session lifecycle events; this consented setting uses its departure from foreground as a proxy.
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
        lastPackage = pkg
    }
    override fun onInterrupt() = Unit
    override fun onServiceConnected() { serviceInfo = serviceInfo.apply { eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOWS_CHANGED } }

    private companion object { const val CHATGPT_PACKAGE = "com.openai.chatgpt" }
}
