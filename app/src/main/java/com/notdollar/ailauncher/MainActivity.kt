package com.notdollar.ailauncher

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.text.TextUtils
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import android.widget.Switch
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.Build

class MainActivity : Activity() {
    private lateinit var adapter: AppListAdapter
    private lateinit var search: EditText
    private lateinit var voice: VoiceAssistant
    private var receiverRegistered = false
    private val appChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) { loadApps(); adapter.filter(search.text.toString()) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<CharacterView>(R.id.characterView).start()
        search = findViewById(R.id.searchInput)
        val grid = findViewById<GridView>(R.id.appGrid)
        adapter = AppListAdapter(this) { item ->
            try { startActivity(item.launchIntent) }
            catch (_: Exception) { Toast.makeText(this, R.string.cannot_open_app, Toast.LENGTH_SHORT).show() }
        }
        grid.adapter = adapter
        loadApps()
        search.addTextChangedListener(SimpleTextWatcher { adapter.filter(it) })
        search.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEARCH || action == EditorInfo.IME_ACTION_DONE) {
                adapter.firstMatch()?.let { startActivity(it.launchIntent); true } ?: false
            } else false
        }
        voice = VoiceAssistant(this) { reply -> findViewById<TextView>(R.id.replyText).text = reply }
        val startVoice = {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) voice.listen()
            else AlertDialog.Builder(this).setTitle(R.string.mic_permission_title).setMessage(R.string.mic_permission_explanation)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.continue_label) { _, _ -> requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 40) }.show()
        }
        findViewById<ImageButton>(R.id.micButton).setOnClickListener { startVoice() }
        findViewById<CharacterView>(R.id.characterView).setOnClickListener { startVoice() }
        val autoReturn = findViewById<Switch>(R.id.autoReturnSwitch)
        autoReturn.isChecked = getSharedPreferences("launcher", MODE_PRIVATE).getBoolean("auto_return", false)
        autoReturn.setOnCheckedChangeListener { _, checked ->
            getSharedPreferences("launcher", MODE_PRIVATE).edit().putBoolean("auto_return", checked).apply()
            if (checked && !isAccessibilityEnabled()) {
                autoReturn.isChecked = false
                getSharedPreferences("launcher", MODE_PRIVATE).edit().putBoolean("auto_return", false).apply()
                Toast.makeText(this, R.string.enable_accessibility_first, Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        findViewById<TextView>(R.id.chatgptButton).setOnClickListener { ChatGptVoiceBridge.open(this) }
    }

    override fun onStart() {
        super.onStart()
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_PACKAGE_ADDED); addAction(Intent.ACTION_PACKAGE_REMOVED); addAction(Intent.ACTION_PACKAGE_CHANGED)
                addDataScheme("package")
            }
            registerAppReceiver(filter)
            receiverRegistered = true
        }
    }

    override fun onStop() { if (receiverRegistered) { unregisterReceiver(appChanges); receiverRegistered = false }; super.onStop() }

    @Suppress("DEPRECATION")
    private fun registerAppReceiver(filter: IntentFilter) {
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(appChanges, filter, Context.RECEIVER_NOT_EXPORTED)
        else registerReceiver(appChanges, filter)
    }

    @Suppress("DEPRECATION")
    private fun loadApps() {
        try { adapter.submit(getSystemService(android.content.pm.LauncherApps::class.java).getActivityList(null, Process.myUserHandle())) }
        catch (_: Exception) { adapter.submit(emptyList()) }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        val expected = "$packageName/${HomeAccessibilityService::class.java.name}"
        return TextUtils.SimpleStringSplitter(':').run { setString(enabled); any { it.equals(expected, ignoreCase = true) } }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode == 40 && results.firstOrNull() == PackageManager.PERMISSION_GRANTED) voice.listen()
        else if (requestCode == 40) Toast.makeText(this, R.string.mic_permission_needed, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() { if (::voice.isInitialized) voice.destroy(); super.onDestroy() }
}
