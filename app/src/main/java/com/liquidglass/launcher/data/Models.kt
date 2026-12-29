package com.liquidglass.launcher.data

import androidx.compose.ui.graphics.ImageBitmap

enum class WallpaperPreset(val label: String) {
    AURORA("Aurora"),
    SUNSET("Sunset"),
    OCEAN("Ocean"),
    FOREST("Forest"),
    OBSIDIAN("Obsidian"),
    SYSTEM("Phone WP")
}

enum class ReminderPriority(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class ActiveOverlay {
    NONE,
    CONTROL_CENTER,
    SPOTLIGHT,
    NOTES,
    REMINDERS
}

data class AppEntry(
    val label: String,
    val packageName: String,
    val activityName: String,
    val category: String,
    val icon: ImageBitmap?
)

data class ReminderItem(
    val id: Long,
    val title: String,
    val priority: ReminderPriority = ReminderPriority.MEDIUM,
    val dueLabel: String = "Today",
    val isDone: Boolean = false
)

data class NoteItem(
    val id: Long,
    val title: String,
    val body: String,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

data class GlassSettings(
    val blurRadius: Float = 22f,
    val glassOpacity: Float = 0.22f,
    val clearGlassIcons: Boolean = false,
    val wallpaper: WallpaperPreset = WallpaperPreset.AURORA
)
