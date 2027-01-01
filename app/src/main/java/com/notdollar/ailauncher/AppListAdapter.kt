package com.notdollar.ailauncher

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.os.Process
import java.util.Locale

data class AppEntry(val label: String, val icon: Drawable, val launchIntent: Intent)

class AppListAdapter(private val context: Context, private val onClick: (AppEntry) -> Unit) : BaseAdapter() {
    private var all = listOf<AppEntry>()
    private var shown = listOf<AppEntry>()
    fun submit(items: List<LauncherActivityInfo>) {
        all = items.mapNotNull { info ->
            val intent = context.packageManager.getLaunchIntentForPackage(info.applicationInfo.packageName) ?:
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(info.componentName)
            try { AppEntry(info.label?.toString() ?: info.applicationInfo.packageName, info.getBadgedIcon(Process.myUserHandle()), intent) }
            catch (_: Exception) { null }
        }.distinctBy { it.launchIntent.component?.packageName }.sortedBy { it.label.lowercase(Locale.getDefault()) }
        shown = all; notifyDataSetChanged()
    }
    fun filter(query: String) { shown = if (query.isBlank()) all else all.filter { it.label.contains(query, true) }; notifyDataSetChanged() }
    fun firstMatch(): AppEntry? = shown.firstOrNull()
    override fun getCount() = shown.size
    override fun getItem(position: Int) = shown[position]
    override fun getItemId(position: Int) = position.toLong()
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val entry = getItem(position)
        val box = (convertView as? LinearLayout) ?: LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(8, 12, 8, 12)
            background = context.getDrawable(R.drawable.glass_card)
            addView(ImageView(context).apply { id = android.R.id.icon; layoutParams = LinearLayout.LayoutParams(48, 48) })
            addView(TextView(context).apply { id = android.R.id.text1; setTextColor(Color.WHITE); textSize = 12f; gravity = Gravity.CENTER; maxLines = 1; typeface = Typeface.DEFAULT_BOLD })
        }
        box.findViewById<ImageView>(android.R.id.icon).setImageDrawable(entry.icon)
        box.findViewById<TextView>(android.R.id.text1).text = entry.label
        box.setOnClickListener { onClick(entry) }
        return box
    }
}
