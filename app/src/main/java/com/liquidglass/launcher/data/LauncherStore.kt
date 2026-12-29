package com.liquidglass.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object LauncherStore {
    private const val PREFS_NAME = "liquid_glass_launcher_prefs"
    private const val KEY_REMINDERS = "reminders_json"
    private const val KEY_NOTES = "notes_json"
    private const val KEY_SETTINGS = "settings_json"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    suspend fun loadInstalledApps(context: Context): List<AppEntry> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val selfPkg = context.packageName
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        resolveInfos
            .filter { it.activityInfo.packageName != selfPkg }
            .mapNotNull { info ->
                try {
                    val pkg = info.activityInfo.packageName
                    val act = info.activityInfo.name
                    val label = info.loadLabel(pm).toString().ifBlank { pkg }
                    val iconDrawable = info.loadIcon(pm)
                    val bitmap = drawableToBitmap(iconDrawable, 144)?.asImageBitmap()
                    val category = categorizeApp(pm, pkg, label)
                    AppEntry(
                        label = label,
                        packageName = pkg,
                        activityName = act,
                        category = category,
                        icon = bitmap
                    )
                } catch (_: Exception) {
                    null
                }
            }
            .distinctBy { "${it.packageName}/${it.activityName}" }
            .sortedBy { it.label.lowercase() }
    }

    private fun categorizeApp(pm: PackageManager, packageName: String, label: String): String {
        val lower = "$packageName $label".lowercase()
        return when {
            lower.containsAny("whatsapp", "telegram", "message", "mms", "dial", "phone", "call", "contact", "mail", "gmail", "slack", "discord", "chat", "signal", "teams") -> "Communication"
            lower.containsAny("camera", "photo", "gallery", "video", "youtube", "music", "spotify", "netflix", "prime", "audio", "podcast", "vlc") -> "Media"
            lower.containsAny("note", "keep", "task", "todo", "calendar", "doc", "sheet", "drive", "file", "pdf", "office", "notion", "calc", "clock", "alarm", "remind") -> "Productivity"
            lower.containsAny("game", "play", "chess", "ludo", "pubg", "bgmi", "clash", "candy") -> "Games"
            lower.containsAny("map", "uber", "ola", "bank", "pay", "upi", "gpay", "phonepe", "paytm", "wallet", "shop", "amazon", "flipkart") -> "Lifestyle"
            else -> try {
                val appInfo = pm.getApplicationInfo(packageName, 0)
                when (appInfo.category) {
                    ApplicationInfo.CATEGORY_GAME -> "Games"
                    ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_IMAGE -> "Media"
                    ApplicationInfo.CATEGORY_SOCIAL -> "Communication"
                    ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Productivity"
                    ApplicationInfo.CATEGORY_MAPS -> "Lifestyle"
                    else -> "Utilities"
                }
            } catch (_: Exception) {
                "Utilities"
            }
        }
    }

    private fun String.containsAny(vararg tokens: String): Boolean = tokens.any { this.contains(it) }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap? {
        return try {
            val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth.coerceAtMost(sizePx) else sizePx
            val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight.coerceAtMost(sizePx) else sizePx
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    fun launchApp(context: Context, entry: AppEntry) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(entry.packageName, entry.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = context.packageManager.getLaunchIntentForPackage(entry.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
            }
        }
    }

    fun openDialer(context: Context) {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) { }
    }

    fun openSystemSettings(context: Context, action: String = Settings.ACTION_SETTINGS) {
        try {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) { }
        }
    }

    fun isDefaultLauncher(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val info = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return info?.activityInfo?.packageName == context.packageName
    }

    fun openDefaultLauncherSettings(context: Context) {
        try {
            context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) { }
        }
    }

    // ---- Reminders Persistence ----
    fun loadReminders(context: Context): List<ReminderItem> {
        val raw = prefs(context).getString(KEY_REMINDERS, null)
        if (raw.isNullOrBlank()) {
            val defaults = listOf(
                ReminderItem(1L, "Set Liquid Glass as default launcher", ReminderPriority.HIGH, "Today", false),
                ReminderItem(2L, "Try Clear Glass icon mode in Control Center", ReminderPriority.MEDIUM, "Today", false),
                ReminderItem(3L, "Add your daily tasks & notes", ReminderPriority.LOW, "Anytime", false)
            )
            saveReminders(context, defaults)
            return defaults
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                ReminderItem(
                    id = obj.optLong("id", i.toLong()),
                    title = obj.optString("title", ""),
                    priority = runCatching {
                        ReminderPriority.valueOf(obj.optString("priority", "MEDIUM"))
                    }.getOrDefault(ReminderPriority.MEDIUM),
                    dueLabel = obj.optString("dueLabel", "Today"),
                    isDone = obj.optBoolean("isDone", false)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveReminders(context: Context, items: List<ReminderItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("priority", item.priority.name)
                    put("dueLabel", item.dueLabel)
                    put("isDone", item.isDone)
                }
            )
        }
        prefs(context).edit().putString(KEY_REMINDERS, arr.toString()).apply()
    }

    // ---- Notes Persistence ----
    fun loadNotes(context: Context): List<NoteItem> {
        val raw = prefs(context).getString(KEY_NOTES, null)
        if (raw.isNullOrBlank()) {
            val defaults = listOf(
                NoteItem(
                    id = 1L,
                    title = "Welcome to Liquid Glass",
                    body = "Swipe right for App Library, swipe left for Today View, and tap the Dock icons for quick Notes, Reminders, and Control Center.\n\nGo to Control Center -> Phone WP to see your real phone wallpaper behind the glass!",
                    isPinned = true
                ),
                NoteItem(
                    id = 2L,
                    title = "Daily Focus",
                    body = "• Top 3 priorities today\n• Quick ideas & drafts\n• Evening review",
                    isPinned = false
                )
            )
            saveNotes(context, defaults)
            return defaults
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                NoteItem(
                    id = obj.optLong("id", i.toLong()),
                    title = obj.optString("title", ""),
                    body = obj.optString("body", ""),
                    isPinned = obj.optBoolean("isPinned", false),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveNotes(context: Context, notes: List<NoteItem>) {
        val arr = JSONArray()
        notes.forEach { note ->
            arr.put(
                JSONObject().apply {
                    put("id", note.id)
                    put("title", note.title)
                    put("body", note.body)
                    put("isPinned", note.isPinned)
                    put("updatedAt", note.updatedAt)
                }
            )
        }
        prefs(context).edit().putString(KEY_NOTES, arr.toString()).apply()
    }

    // ---- Settings Persistence ----
    fun loadSettings(context: Context): GlassSettings {
        val raw = prefs(context).getString(KEY_SETTINGS, null) ?: return GlassSettings()
        return try {
            val obj = JSONObject(raw)
            GlassSettings(
                blurRadius = obj.optDouble("blurRadius", 22.0).toFloat(),
                glassOpacity = obj.optDouble("glassOpacity", 0.22).toFloat(),
                clearGlassIcons = obj.optBoolean("clearGlassIcons", false),
                wallpaper = runCatching {
                    WallpaperPreset.valueOf(obj.optString("wallpaper", WallpaperPreset.AURORA.name))
                }.getOrDefault(WallpaperPreset.AURORA)
            )
        } catch (_: Exception) {
            GlassSettings()
        }
    }

    fun saveSettings(context: Context, settings: GlassSettings) {
        val obj = JSONObject().apply {
            put("blurRadius", settings.blurRadius.toDouble())
            put("glassOpacity", settings.glassOpacity.toDouble())
            put("clearGlassIcons", settings.clearGlassIcons)
            put("wallpaper", settings.wallpaper.name)
        }
        prefs(context).edit().putString(KEY_SETTINGS, obj.toString()).apply()
    }
}
