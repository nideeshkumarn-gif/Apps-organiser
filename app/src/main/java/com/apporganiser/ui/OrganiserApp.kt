@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.apporganiser.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apporganiser.AppLauncher
import com.apporganiser.OrganiserViewModel
import com.apporganiser.data.AppEntry
import com.apporganiser.ui.theme.backdropBrush
import com.apporganiser.ui.theme.glowColor

/** One screen: a clean list of only the apps you chose. No icons. */
@Composable
fun OrganiserApp(vm: OrganiserViewModel) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme

    var showPicker by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf<AppEntry?>(null) }

    val myApps = vm.mine
    val glow = glowColor()

    LaunchedEffect(showPicker) { if (showPicker) vm.loadInstalled() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropBrush())
            .drawBehind {
                // Soft light bloom in the top-right corner.
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(glow, Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.05f),
                        radius = size.width * 0.9f,
                    )
                )
            },
    ) {
        Scaffold(containerColor = Color.Transparent) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = padding.calculateTopPadding() + 16.dp,
                    bottom = padding.calculateBottomPadding() + 32.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, bottom = 18.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "My Apps",
                                style = MaterialTheme.typography.headlineLarge,
                                color = colors.onBackground,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (myApps.size == 1) "1 app made with Claude" else "${myApps.size} apps made with Claude",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { showPicker = true }) {
                            Text(if (myApps.isEmpty()) "Add" else "Edit list")
                        }
                    }
                }

                when {
                    myApps.isEmpty() -> item(key = "empty") {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 64.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Nothing here yet", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Choose the apps you built with Claude and they'll show up here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(20.dp))
                            Button(onClick = { showPicker = true }, shape = RoundedCornerShape(16.dp)) {
                                Text("Choose apps")
                            }
                        }
                    }

                    else -> items(myApps, key = { it.packageName }) { app ->
                        AppRow(
                            app = app,
                            onClick = { AppLauncher.launch(context, app.packageName) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                removing = app
                            },
                        )
                    }
                }
            }
        }
    }

    if (showPicker) {
        AppPickerSheet(
            all = vm.installed,
            loading = vm.installedLoading,
            initial = vm.mine.map { it.packageName }.toSet(),
            onDismiss = { showPicker = false },
            onDone = {
                vm.saveMine(it)
                showPicker = false
            },
        )
    }

    removing?.let { app ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text(app.label) },
            text = { Text("Remove it from your list? It stays installed on your phone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.remove(app.packageName)
                    removing = null
                }) { Text("Remove", color = colors.error) }
            },
            dismissButton = {
                TextButton(onClick = {
                    removing = null
                    AppLauncher.openAppInfo(context, app.packageName)
                }) { Text("App info") }
            },
        )
    }
}

@Composable
private fun AppRow(app: AppEntry, onClick: () -> Unit, onLongClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow.copy(alpha = 0.72f))
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.7f), shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            app.label,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open",
            tint = colors.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun AppPickerSheet(
    all: List<AppEntry>,
    loading: Boolean,
    initial: Set<String>,
    onDismiss: () -> Unit,
    onDone: (Set<String>) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selected by remember { mutableStateOf(initial) }
    var query by remember { mutableStateOf("") }
    val shown = remember(all, query) {
        val q = query.trim()
        if (q.isEmpty()) all else all.filter { it.label.contains(q, ignoreCase = true) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Choose your apps", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Text("${selected.size} selected", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            TextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Search") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, contentDescription = "Clear") }
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(8.dp))

            if (loading && all.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            LazyColumn(Modifier.weight(1f)) {
                items(shown, key = { it.packageName }) { app ->
                    val checked = app.packageName in selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = if (checked) selected - app.packageName else selected + app.packageName
                            }
                            .padding(start = 24.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            app.label,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Checkbox(checked = checked, onCheckedChange = null)
                    }
                }
            }

            Button(
                onClick = { onDone(selected) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).height(52.dp),
            ) { Text("Done") }
        }
    }
}
