package com.liquidglass.launcher.ui

import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.data.AppEntry
import com.liquidglass.launcher.data.GlassSettings
import com.liquidglass.launcher.data.LauncherStore
import com.liquidglass.launcher.data.NoteItem
import com.liquidglass.launcher.data.ReminderItem
import com.liquidglass.launcher.data.WallpaperPreset

@Composable
fun ControlCenterOverlay(
    settings: GlassSettings,
    isDefaultLauncher: Boolean,
    onSettingsChange: (GlassSettings) -> Unit,
    onOpenNotes: () -> Unit,
    onOpenReminders: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Control Center", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .liquidGlass(cornerRadius = 18.dp, alpha = settings.glassOpacity + 0.1f, elevation = 4.dp)
                    .springBounceClick { onClose() }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text("Done", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Quick connectivity & system actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .liquidGlass(cornerRadius = 26.dp, alpha = settings.glassOpacity + 0.06f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CircleControlTile(Icons.Rounded.Wifi, "Wi-Fi", Color(0xFF0EA5E9)) {
                        LauncherStore.openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS)
                    }
                    CircleControlTile(Icons.Rounded.Bluetooth, "BT", Color(0xFF3B82F6)) {
                        LauncherStore.openSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CircleControlTile(Icons.Rounded.Settings, "System", Color(0xFF64748B)) {
                        LauncherStore.openSystemSettings(context, Settings.ACTION_SETTINGS)
                    }
                    CircleControlTile(Icons.Rounded.AutoAwesome, "Icons", if (settings.clearGlassIcons) Color(0xFF22D3EE) else Color.White.copy(alpha = 0.25f)) {
                        onSettingsChange(settings.copy(clearGlassIcons = !settings.clearGlassIcons))
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .liquidGlass(cornerRadius = 26.dp, alpha = settings.glassOpacity + 0.06f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Quick Apps", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .springBounceClick { onOpenNotes() }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Notes", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .springBounceClick { onOpenReminders() }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reminders", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Liquid Glass Optical Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 26.dp, alpha = settings.glassOpacity + 0.06f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Liquid Glass Engine", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Refraction Intensity", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                Text("${settings.blurRadius.toInt()} px", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = settings.blurRadius,
                onValueChange = { onSettingsChange(settings.copy(blurRadius = it)) },
                valueRange = 6f..36f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color(0xFF67E8F9),
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                )
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Glass Opacity", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                Text("${(settings.glassOpacity * 100).toInt()}%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = settings.glassOpacity,
                onValueChange = { onSettingsChange(settings.copy(glassOpacity = it)) },
                valueRange = 0.08f..0.42f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                )
            )
        }

        // Wallpaper Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 26.dp, alpha = settings.glassOpacity + 0.06f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Wallpaper Surface", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WallpaperPreset.entries.forEach { preset ->
                    val selected = settings.wallpaper == preset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) Color.White.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.12f))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = if (selected) 0.85f else 0.25f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .springBounceClick { onSettingsChange(settings.copy(wallpaper = preset)) }
                            .padding(horizontal = 13.dp, vertical = 8.dp)
                    ) {
                        Text(preset.label, color = Color.White, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
            Text(
                text = "Pick \"Phone WP\" to let your real Android wallpaper show behind the Liquid Glass.",
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 11.sp
            )
        }

        // Default Launcher Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    cornerRadius = 24.dp,
                    alpha = if (isDefaultLauncher) settings.glassOpacity + 0.08f else 0.36f,
                    tint = if (isDefaultLauncher) Color(0xFF34D399) else Color(0xFF38BDF8)
                )
                .springBounceClick { LauncherStore.openDefaultLauncherSettings(context) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isDefaultLauncher) "Default Launcher Active" else "Set as Default Launcher",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isDefaultLauncher) "Tap to manage home app settings" else "Tap to make Liquid Glass your phone's home screen",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun CircleControlTile(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(bgColor.copy(alpha = 0.88f))
                .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                .springBounceClick(0.88f, onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
    }
}

@Composable
fun SpotlightSearchOverlay(
    apps: List<AppEntry>,
    notes: List<NoteItem>,
    reminders: List<ReminderItem>,
    settings: GlassSettings,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenNotes: () -> Unit,
    onOpenReminders: () -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val q = query.trim().lowercase()
    val matchedApps = remember(apps, q) {
        if (q.isEmpty()) apps.take(8) else apps.filter { it.label.lowercase().contains(q) }.take(12)
    }
    val matchedReminders = remember(reminders, q) {
        if (q.isEmpty()) reminders.filter { !it.isDone }.take(3) else reminders.filter { it.title.lowercase().contains(q) }.take(5)
    }
    val matchedNotes = remember(notes, q) {
        if (q.isEmpty()) notes.take(2) else notes.filter { it.title.lowercase().contains(q) || it.body.lowercase().contains(q) }.take(5)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .liquidGlass(cornerRadius = 22.dp, alpha = settings.glassOpacity + 0.08f, elevation = 6.dp)
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text("Search apps, notes, reminders...", color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp)
                        }
                        inner()
                    }
                )
            }
            Text(
                text = "Cancel",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onClose() }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (matchedApps.isNotEmpty()) {
                item {
                    Text("Apps", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp, bottom = 2.dp))
                }
                items(matchedApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(cornerRadius = 20.dp, alpha = settings.glassOpacity + 0.04f, elevation = 4.dp)
                            .springBounceClick(0.96f) {
                                onClose()
                                onLaunchApp(app)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (app.icon != null) {
                            Image(
                                bitmap = app.icon,
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(app.category, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                        }
                    }
                }
            }

            if (matchedReminders.isNotEmpty()) {
                item {
                    Text("Reminders", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 2.dp))
                }
                items(matchedReminders, key = { "rem_${it.id}" }) { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(cornerRadius = 20.dp, alpha = settings.glassOpacity + 0.03f, elevation = 4.dp)
                            .springBounceClick(0.96f) { onOpenReminders() }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(r.title, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${r.priority.label} · ${r.dueLabel}", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                        }
                    }
                }
            }

            if (matchedNotes.isNotEmpty()) {
                item {
                    Text("Notes", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 2.dp))
                }
                items(matchedNotes, key = { "note_${it.id}" }) { n ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(cornerRadius = 20.dp, alpha = settings.glassOpacity + 0.03f, elevation = 4.dp)
                            .springBounceClick(0.96f) { onOpenNotes() }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(n.title.ifBlank { "Untitled Note" }, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(n.body.ifBlank { "Empty note" }, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
