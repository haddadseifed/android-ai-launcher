package com.notdollar.ailauncher

import android.content.Context
import android.content.Intent
import android.widget.Toast

object ChatGptVoiceBridge {
    private const val PACKAGE = "com.openai.chatgpt"
    /** ChatGPT voice cannot be embedded inside this app; this is an Intent handoff only. */
    fun open(context: Context) {
        // App-specific voice actions can change between ChatGPT versions; try documented/known routes, then launch normally.
        val actions = listOf("com.openai.chatgpt.action.VOICE", "com.openai.chatgpt.action.START_VOICE", "android.intent.action.VOICE_COMMAND")
        for (action in actions) {
            val intent = Intent(action).setPackage(PACKAGE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(context.packageManager) != null) { try { context.startActivity(intent); return } catch (_: Exception) { } }
        }
        val launch = context.packageManager.getLaunchIntentForPackage(PACKAGE)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (launch != null) context.startActivity(launch)
        else Toast.makeText(context, R.string.chatgpt_not_installed, Toast.LENGTH_LONG).show()
    }
}
