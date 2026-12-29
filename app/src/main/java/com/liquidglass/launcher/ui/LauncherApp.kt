package com.liquidglass.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.liquidglass.launcher.data.ActiveOverlay
import com.liquidglass.launcher.data.AppEntry
import com.liquidglass.launcher.data.GlassSettings
import com.liquidglass.launcher.data.LauncherStore
import com.liquidglass.launcher.data.NoteItem
import com.liquidglass.launcher.data.ReminderItem
import com.liquidglass.launcher.data.ReminderPriority
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiquidGlassLauncherApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var reminders by remember { mutableStateOf(LauncherStore.loadReminders(context)) }
    var notes by remember { mutableStateOf(LauncherStore.loadNotes(context)) }
    var settings by remember { mutableStateOf(LauncherStore.loadSettings(context)) }
    var overlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var isDefaultLauncher by remember { mutableStateOf(LauncherStore.isDefaultLauncher(context)) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })

    // Load installed apps initially & refresh launcher status on resume
    LaunchedEffect(Unit) {
        apps = LauncherStore.loadInstalledApps(context)
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefaultLauncher = LauncherStore.isDefaultLauncher(context)
                scope.launch {
                    apps = LauncherStore.loadInstalledApps(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Live clock update every 15s
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    // Launcher-safe back button handling (never exits home screen)
    BackHandler(enabled = true) {
        when {
            overlay != ActiveOverlay.NONE -> overlay = ActiveOverlay.NONE
            pagerState.currentPage != 1 -> scope.launch { pagerState.animateScrollToPage(1) }
        }
    }

    fun updateSettings(updated: GlassSettings) {
        settings = updated
        LauncherStore.saveSettings(context, updated)
    }

    fun addReminder(title: String, priority: ReminderPriority, due: String) {
        val updated = listOf(
            ReminderItem(System.currentTimeMillis(), title, priority, due, false)
        ) + reminders
        reminders = updated
        LauncherStore.saveReminders(context, updated)
    }

    fun toggleReminder(id: Long) {
        val updated = reminders.map { if (it.id == id) it.copy(isDone = !it.isDone) else it }
        reminders = updated
        LauncherStore.saveReminders(context, updated)
    }

    fun deleteReminder(id: Long) {
        val updated = reminders.filterNot { it.id == id }
        reminders = updated
        LauncherStore.saveReminders(context, updated)
    }

    fun createNote(): NoteItem {
        val created = NoteItem(
            id = System.currentTimeMillis(),
            title = "",
            body = "",
            isPinned = false,
            updatedAt = System.currentTimeMillis()
        )
        val updated = listOf(created) + notes
        notes = updated
        LauncherStore.saveNotes(context, updated)
        return created
    }

    fun updateNote(note: NoteItem) {
        val updated = notes.map { if (it.id == note.id) note else it }
        notes = updated
        LauncherStore.saveNotes(context, updated)
    }

    fun deleteNote(id: Long) {
        val updated = notes.filterNot { it.id == id }
        notes = updated
        LauncherStore.saveNotes(context, updated)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper Layer (Animated Liquid Mesh or Real Phone Live Wallpaper)
        LiquidWallpaperBackground(
            preset = settings.wallpaper,
            blurStrength = settings.blurRadius
        )

        // Main Home Pager + Dock
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Dynamic Island status pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
                        .springBounceClick { overlay = ActiveOverlay.CONTROL_CENTER }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isDefaultLauncher) Color(0xFF34D399) else Color(0xFF38BDF8))
                    )
                    Text(
                        text = if (isDefaultLauncher) "Liquid Glass OS" else "Tap to set Default",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 3-Page Launcher Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> TodayViewPage(
                        nowMs = nowMs,
                        reminders = reminders,
                        notes = notes,
                        settings = settings,
                        isDefaultLauncher = isDefaultLauncher,
                        onToggleReminder = ::toggleReminder,
                        onOpenReminders = { overlay = ActiveOverlay.REMINDERS },
                        onOpenNotes = { overlay = ActiveOverlay.NOTES },
                        onSetDefaultClick = { LauncherStore.openDefaultLauncherSettings(context) }
                    )
                    1 -> HomeScreenPage(
                        nowMs = nowMs,
                        apps = apps,
                        reminders = reminders,
                        settings = settings,
                        onLaunchApp = { LauncherStore.launchApp(context, it) },
                        onOpenReminders = { overlay = ActiveOverlay.REMINDERS },
                        onOpenNotes = { overlay = ActiveOverlay.NOTES }
                    )
                    else -> AppLibraryPage(
                        apps = apps,
                        settings = settings,
                        onLaunchApp = { LauncherStore.launchApp(context, it) }
                    )
                }
            }

            // Search Pill & Page Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .liquidGlass(cornerRadius = 18.dp, alpha = settings.glassOpacity + 0.08f, elevation = 6.dp)
                        .springBounceClick { overlay = ActiveOverlay.SPOTLIGHT }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(13.dp))
                    Text("Search", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .liquidGlass(cornerRadius = 14.dp, alpha = settings.glassOpacity + 0.04f, elevation = 4.dp)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 16.dp else 6.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = if (active) 0.95f else 0.42f))
                                .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                        )
                    }
                }
            }

            // Floating Liquid Glass Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .liquidGlass(cornerRadius = 30.dp, alpha = settings.glassOpacity + 0.07f, elevation = 16.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockGlassButton(
                    icon = Icons.Rounded.Call,
                    label = "Phone",
                    gradientColors = listOf(Color(0xFF34D399), Color(0xFF059669)),
                    clearGlass = settings.clearGlassIcons
                ) {
                    LauncherStore.openDialer(context)
                }
                DockGlassButton(
                    icon = Icons.Rounded.Description,
                    label = "Notes",
                    gradientColors = listOf(Color(0xFFFCD34D), Color(0xFFF59E0B)),
                    clearGlass = settings.clearGlassIcons
                ) {
                    overlay = ActiveOverlay.NOTES
                }
                DockGlassButton(
                    icon = Icons.Rounded.CheckCircle,
                    label = "Reminders",
                    gradientColors = listOf(Color(0xFF7DD3FC), Color(0xFF0284C7)),
                    clearGlass = settings.clearGlassIcons
                ) {
                    overlay = ActiveOverlay.REMINDERS
                }
                DockGlassButton(
                    icon = Icons.Rounded.Tune,
                    label = "Control",
                    gradientColors = listOf(Color(0xFF94A3B8), Color(0xFF475569)),
                    clearGlass = settings.clearGlassIcons
                ) {
                    overlay = ActiveOverlay.CONTROL_CENTER
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // Overlays
        AnimatedVisibility(
            visible = overlay == ActiveOverlay.CONTROL_CENTER,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 2 })
        ) {
            ControlCenterOverlay(
                settings = settings,
                isDefaultLauncher = isDefaultLauncher,
                onSettingsChange = ::updateSettings,
                onOpenNotes = { overlay = ActiveOverlay.NOTES },
                onOpenReminders = { overlay = ActiveOverlay.REMINDERS },
                onClose = { overlay = ActiveOverlay.NONE }
            )
        }

        AnimatedVisibility(
            visible = overlay == ActiveOverlay.SPOTLIGHT,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 3 })
        ) {
            SpotlightSearchOverlay(
                apps = apps,
                notes = notes,
                reminders = reminders,
                settings = settings,
                onLaunchApp = { LauncherStore.launchApp(context, it) },
                onOpenNotes = { overlay = ActiveOverlay.NOTES },
                onOpenReminders = { overlay = ActiveOverlay.REMINDERS },
                onClose = { overlay = ActiveOverlay.NONE }
            )
        }

        AnimatedVisibility(
            visible = overlay == ActiveOverlay.REMINDERS,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
        ) {
            RemindersGlassSheet(
                reminders = reminders,
                settings = settings,
                onAdd = ::addReminder,
                onToggle = ::toggleReminder,
                onDelete = ::deleteReminder,
                onClose = { overlay = ActiveOverlay.NONE }
            )
        }

        AnimatedVisibility(
            visible = overlay == ActiveOverlay.NOTES,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
        ) {
            NotesGlassSheet(
                notes = notes,
                settings = settings,
                onCreate = ::createNote,
                onUpdate = ::updateNote,
                onDelete = ::deleteNote,
                onClose = { overlay = ActiveOverlay.NONE }
            )
        }
    }
}

@Composable
private fun HomeScreenPage(
    nowMs: Long,
    apps: List<AppEntry>,
    reminders: List<ReminderItem>,
    settings: GlassSettings,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenReminders: () -> Unit,
    onOpenNotes: () -> Unit
) {
    val timeStr = remember(nowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs)) }
    val dateStr = remember(nowMs) { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(nowMs)) }
    val openReminders = remember(reminders) { reminders.filter { !it.isDone } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Glass Clock Widget
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 28.dp, alpha = settings.glassOpacity + 0.04f, elevation = 12.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(dateStr.uppercase(), color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                Text(timeStr, color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .springBounceClick(0.9f, onOpenNotes)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("Quick Note", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("Swipe ← Today  |  Apps →", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
            }
        }

        // Mini Glass Reminders Widget
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 24.dp, alpha = settings.glassOpacity + 0.02f, elevation = 10.dp)
                .springBounceClick(0.97f, onOpenReminders)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(16.dp))
                    Text("Reminders", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Text("${openReminders.size} left", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            if (openReminders.isEmpty()) {
                Text("All caught up — tap to add a task", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
            } else {
                openReminders.take(2).forEach { r ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        )
                        Text(r.title, color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Real Installed Apps Grid (4 Columns)
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(apps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                AppIconTile(
                    app = app,
                    clearGlass = settings.clearGlassIcons,
                    glassAlpha = settings.glassOpacity,
                    onClick = { onLaunchApp(app) }
                )
            }
        }
    }
}

@Composable
private fun TodayViewPage(
    nowMs: Long,
    reminders: List<ReminderItem>,
    notes: List<NoteItem>,
    settings: GlassSettings,
    isDefaultLauncher: Boolean,
    onToggleReminder: (Long) -> Unit,
    onOpenReminders: () -> Unit,
    onOpenNotes: () -> Unit,
    onSetDefaultClick: () -> Unit
) {
    val dateStr = remember(nowMs) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(nowMs)) }
    val pinnedNote = remember(notes) { notes.firstOrNull { it.isPinned } ?: notes.firstOrNull() }
    val openCount = remember(reminders) { reminders.count { !it.isDone } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(dateStr.uppercase(), color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("Today", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier
                        .liquidGlass(cornerRadius = 18.dp, alpha = settings.glassOpacity + 0.08f, elevation = 6.dp)
                        .springBounceClick(0.92f, onOpenReminders)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("Add", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!isDefaultLauncher) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(cornerRadius = 24.dp, alpha = 0.34f, tint = Color(0xFF38BDF8))
                        .springBounceClick(0.97f, onSetDefaultClick)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Use as Default Phone Launcher", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Tap here to set Liquid Glass as your Home app", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .liquidGlass(cornerRadius = 26.dp, alpha = settings.glassOpacity + 0.04f)
                        .springBounceClick(0.95f, onOpenReminders)
                        .padding(14.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(26.dp))
                        Text("$openCount", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Reminders", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Open tasks", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .liquidGlass(cornerRadius = 26.dp, alpha = settings.glassOpacity + 0.04f)
                        .springBounceClick(0.95f, onOpenNotes)
                        .padding(14.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(26.dp))
                        Text("${notes.size}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Notes", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Saved notes", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                }
            }
        }

        // Interactive Checklist Widget
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(cornerRadius = 26.dp, alpha = settings.glassOpacity + 0.04f)
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Today's Checklist", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("See All", color = Color(0xFF7DD3FC), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { onOpenReminders() })
                }
                reminders.take(5).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleReminder(item.id) }
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (item.isDone) Color(0xFF0EA5E9) else Color.Transparent)
                                .border(1.8.dp, if (item.isDone) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.8f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.isDone) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = item.title,
                            color = if (item.isDone) Color.White.copy(alpha = 0.5f) else Color.White,
                            fontSize = 13.sp,
                            textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Pinned Note Preview
        if (pinnedNote != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(cornerRadius = 26.dp, alpha = settings.glassOpacity + 0.04f)
                        .springBounceClick(0.97f, onOpenNotes)
                        .padding(15.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(14.dp))
                        Text("Pinned Note", color = Color(0xFFFDE68A), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(pinnedNote.title.ifBlank { "Untitled Note" }, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(pinnedNote.body, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun AppLibraryPage(
    apps: List<AppEntry>,
    settings: GlassSettings,
    onLaunchApp: (AppEntry) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val grouped = remember(apps, query) {
        val q = query.trim().lowercase()
        apps
            .filter { q.isEmpty() || it.label.lowercase().contains(q) || it.category.lowercase().contains(q) }
            .groupBy { it.category }
            .toSortedMap()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text("App Library", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 20.dp, alpha = settings.glassOpacity + 0.06f, elevation = 4.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.72f), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (query.isEmpty()) Text("Filter apps by name or category...", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                    inner()
                }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            grouped.forEach { (category, categoryApps) ->
                item(key = category) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(cornerRadius = 26.dp, alpha = settings.glassOpacity + 0.03f, elevation = 8.dp)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(category, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("${categoryApps.size}", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val rows = categoryApps.chunked(4)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowApps.forEach { app ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            AppIconTile(
                                                app = app,
                                                clearGlass = settings.clearGlassIcons,
                                                glassAlpha = settings.glassOpacity,
                                                onClick = { onLaunchApp(app) }
                                            )
                                        }
                                    }
                                    repeat(4 - rowApps.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIconTile(
    app: AppEntry,
    clearGlass: Boolean,
    glassAlpha: Float,
    onClick: () -> Unit
) {
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .springBounceClick(0.88f, onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .liquidGlass(cornerRadius = 17.dp, alpha = if (clearGlass) glassAlpha + 0.14f else 0.16f, elevation = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (clearGlass) 7.dp else 0.dp)
                        .clip(RoundedCornerShape(if (clearGlass) 12.dp else 16.dp))
                        .alpha(if (clearGlass) 0.9f else 1f),
                    colorFilter = if (clearGlass) grayscaleFilter else null,
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(app.label.take(1).uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = app.label,
            color = Color.White.copy(alpha = 0.95f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DockGlassButton(
    icon: ImageVector,
    label: String,
    gradientColors: List<Color>,
    clearGlass: Boolean,
    onClick: () -> Unit
) {
    val bgBrush = if (clearGlass) {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.14f)))
    } else {
        Brush.linearGradient(gradientColors)
    }

    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(bgBrush)
            .border(1.dp, Color.White.copy(alpha = 0.56f), RoundedCornerShape(17.dp))
            .springBounceClick(0.86f, onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(26.dp))
    }
}
