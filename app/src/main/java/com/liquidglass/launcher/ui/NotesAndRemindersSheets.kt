package com.liquidglass.launcher.ui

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.data.GlassSettings
import com.liquidglass.launcher.data.NoteItem
import com.liquidglass.launcher.data.ReminderItem
import com.liquidglass.launcher.data.ReminderPriority
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RemindersGlassSheet(
    reminders: List<ReminderItem>,
    settings: GlassSettings,
    onAdd: (String, ReminderPriority, String) -> Unit,
    onToggle: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onClose: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(ReminderPriority.MEDIUM) }
    var selectedDue by remember { mutableStateOf("Today") }
    var filter by remember { mutableStateOf("All") }

    val filtered = remember(reminders, filter) {
        when (filter) {
            "Active" -> reminders.filter { !it.isDone }
            "High" -> reminders.filter { it.priority == ReminderPriority.HIGH && !it.isDone }
            "Done" -> reminders.filter { it.isDone }
            else -> reminders
        }
    }

    val openCount = reminders.count { !it.isDone }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .liquidGlass(cornerRadius = 20.dp, alpha = settings.glassOpacity + 0.08f, elevation = 4.dp)
                    .springBounceClick { onClose() }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(18.dp))
                Text("Home", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("Reminders", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .liquidGlass(cornerRadius = 16.dp, alpha = settings.glassOpacity + 0.06f, tint = Color(0xFF38BDF8), elevation = 4.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("$openCount left", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Add Glass Composer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 24.dp, alpha = settings.glassOpacity + 0.06f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                    cursorBrush = SolidColor(Color(0xFF7DD3FC)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (draft.isNotBlank()) {
                            onAdd(draft.trim(), selectedPriority, selectedDue)
                            draft = ""
                        }
                    }),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (draft.isEmpty()) {
                            Text("New reminder or to-do...", color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp)
                        }
                        inner()
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0EA5E9))
                        .springBounceClick {
                            if (draft.isNotBlank()) {
                                onAdd(draft.trim(), selectedPriority, selectedDue)
                                draft = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReminderPriority.entries.forEach { priority ->
                    val selected = priority == selectedPriority
                    val chipTint = when (priority) {
                        ReminderPriority.HIGH -> Color(0xFFFB7185)
                        ReminderPriority.MEDIUM -> Color(0xFFFBBF24)
                        ReminderPriority.LOW -> Color(0xFF38BDF8)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) chipTint.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = if (selected) 0.7f else 0.25f), RoundedCornerShape(14.dp))
                            .clickable { selectedPriority = priority }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(priority.label, color = if (selected && priority == ReminderPriority.MEDIUM) Color(0xFF1E1B18) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                listOf("Today", "Tomorrow", "Anytime").forEach { due ->
                    val selected = due == selectedDue
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Color.White.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.1f))
                            .border(1.dp, Color.White.copy(alpha = if (selected) 0.65f else 0.2f), RoundedCornerShape(14.dp))
                            .clickable { selectedDue = due }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(due, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filter pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Active", "High", "Done").forEach { tab ->
                val active = tab == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (active) Color.White.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.10f))
                        .border(1.dp, Color.White.copy(alpha = if (active) 0.65f else 0.22f), RoundedCornerShape(16.dp))
                        .clickable { filter = tab }
                        .padding(horizontal = 13.dp, vertical = 6.dp)
                ) {
                    Text(tab, color = Color.White, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(cornerRadius = 24.dp, alpha = settings.glassOpacity)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No reminders here — all clear!", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    val dotColor = when (item.priority) {
                        ReminderPriority.HIGH -> Color(0xFFFB7185)
                        ReminderPriority.MEDIUM -> Color(0xFFFBBF24)
                        ReminderPriority.LOW -> Color(0xFF38BDF8)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(cornerRadius = 22.dp, alpha = settings.glassOpacity + 0.02f, elevation = 6.dp)
                            .padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (item.isDone) Color(0xFF0EA5E9) else Color.Transparent)
                                .border(2.dp, if (item.isDone) Color(0xFF7DD3FC) else dotColor, CircleShape)
                                .springBounceClick(0.84f) { onToggle(item.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.isDone) {
                                Icon(Icons.Rounded.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(15.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                color = if (item.isDone) Color.White.copy(alpha = 0.55f) else Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = "${item.priority.label} · ${item.dueLabel}",
                                color = dotColor.copy(alpha = 0.9f),
                                fontSize = 11.sp
                            )
                        }
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete",
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onDelete(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotesGlassSheet(
    notes: List<NoteItem>,
    settings: GlassSettings,
    onCreate: () -> NoteItem,
    onUpdate: (NoteItem) -> Unit,
    onDelete: (Long) -> Unit,
    onClose: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var editingNoteId by remember { mutableStateOf<Long?>(null) }

    val activeNote = remember(notes, editingNoteId) {
        notes.firstOrNull { it.id == editingNoteId }
    }

    val dateFormat = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (activeNote == null) {
            // Notes List Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .liquidGlass(cornerRadius = 20.dp, alpha = settings.glassOpacity + 0.08f, elevation = 4.dp)
                        .springBounceClick { onClose() }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(18.dp))
                    Text("Home", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("Notes", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFFBBF24))
                        .springBounceClick {
                            val created = onCreate()
                            editingNoteId = created.id
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text("+ New", color = Color(0xFF1F1606), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(cornerRadius = 20.dp, alpha = settings.glassOpacity + 0.04f, elevation = 4.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                    cursorBrush = SolidColor(Color(0xFFFBBF24)),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (searchQuery.isEmpty()) {
                            Text("Search notes...", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                        }
                        inner()
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val displayed = remember(notes, searchQuery) {
                val q = searchQuery.trim().lowercase()
                notes
                    .filter { q.isEmpty() || it.title.lowercase().contains(q) || it.body.lowercase().contains(q) }
                    .sortedWith(compareByDescending<NoteItem> { it.isPinned }.thenByDescending { it.updatedAt })
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayed, key = { it.id }) { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(cornerRadius = 22.dp, alpha = settings.glassOpacity + 0.04f, elevation = 6.dp)
                            .springBounceClick(0.97f) { editingNoteId = note.id }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                if (note.isPinned) {
                                    Icon(
                                        Icons.Rounded.PushPin,
                                        contentDescription = "Pinned",
                                        tint = Color(0xFFFCD34D),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = note.title.ifBlank { "Untitled Note" },
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = dateFormat.format(Date(note.updatedAt)),
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = note.body.ifBlank { "Tap to start writing..." },
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            // Note Editor
            var title by remember(activeNote.id) { mutableStateOf(activeNote.title) }
            var body by remember(activeNote.id) { mutableStateOf(activeNote.body) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .liquidGlass(cornerRadius = 20.dp, alpha = settings.glassOpacity + 0.08f, elevation = 4.dp)
                        .springBounceClick { editingNoteId = null }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "All Notes", tint = Color(0xFFFCD34D), modifier = Modifier.size(18.dp))
                    Text("Notes", color = Color(0xFFFCD34D), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .liquidGlass(
                                cornerRadius = 16.dp,
                                alpha = if (activeNote.isPinned) 0.42f else settings.glassOpacity + 0.06f,
                                tint = if (activeNote.isPinned) Color(0xFFFBBF24) else Color.White,
                                elevation = 4.dp
                            )
                            .springBounceClick {
                                onUpdate(activeNote.copy(isPinned = !activeNote.isPinned, updatedAt = System.currentTimeMillis()))
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(if (activeNote.isPinned) "Pinned" else "Pin", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFE11D48).copy(alpha = 0.85f))
                            .springBounceClick {
                                onDelete(activeNote.id)
                                editingNoteId = null
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text("Delete", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            BasicTextField(
                value = title,
                onValueChange = {
                    title = it
                    onUpdate(activeNote.copy(title = it, body = body, updatedAt = System.currentTimeMillis()))
                },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold),
                cursorBrush = SolidColor(Color(0xFFFCD34D)),
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(cornerRadius = 22.dp, alpha = settings.glassOpacity + 0.05f, elevation = 6.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                decorationBox = { inner ->
                    if (title.isEmpty()) {
                        Text("Note title", color = Color.White.copy(alpha = 0.55f), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    inner()
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            BasicTextField(
                value = body,
                onValueChange = {
                    body = it
                    onUpdate(activeNote.copy(title = title, body = it, updatedAt = System.currentTimeMillis()))
                },
                textStyle = TextStyle(color = Color.White, fontSize = 15.sp, lineHeight = 22.sp),
                cursorBrush = SolidColor(Color(0xFFFCD34D)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .liquidGlass(cornerRadius = 24.dp, alpha = settings.glassOpacity + 0.04f, elevation = 6.dp)
                    .padding(14.dp),
                decorationBox = { inner ->
                    if (body.isEmpty()) {
                        Text("Write your thoughts, checklists, or ideas...", color = Color.White.copy(alpha = 0.5f), fontSize = 15.sp)
                    }
                    inner()
                }
            )
        }
    }
}
