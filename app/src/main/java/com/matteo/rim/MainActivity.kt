package com.matteo.rim

import android.app.ActivityOptions
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

data class InstalledApp(val label: String, val packageName: String)
data class InstanceEntry(val id: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val installedApps = packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .map {
                InstalledApp(
                    label = it.loadLabel(packageManager).toString(),
                    packageName = it.activityInfo.packageName
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }

        val preferences = getSharedPreferences("rim_slots", MODE_PRIVATE)
        val initialAssignments = (1..10).mapNotNull { slot ->
            val packageName = preferences.getString("slot_$slot", null)
            val app = installedApps.firstOrNull { it.packageName == packageName }
            if (app == null) null else slot to app
        }.toMap()

        setContent {
            RimDashboard(
                installedApps = installedApps,
                initialAssignments = initialAssignments,
                onAssign = { slot, app ->
                    preferences.edit().putString("slot_$slot", app.packageName).apply()
                },
                onLaunch = { packageName, slot, columns ->
                    val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
                    if (launchIntent != null) {
                        try {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                val metrics = resources.displayMetrics
                                val rows = ceil(10f / columns).toInt()
                                val cellWidth = metrics.widthPixels / columns
                                val usableHeight = metrics.heightPixels - (48 * metrics.density).toInt()
                                val cellHeight = usableHeight / rows
                                val column = (slot - 1) % columns
                                val row = (slot - 1) / columns
                                val margin = (8 * metrics.density).toInt()
                                val bounds = Rect(
                                    column * cellWidth + margin,
                                    row * cellHeight + margin,
                                    (column + 1) * cellWidth - margin,
                                    (row + 1) * cellHeight - margin
                                )
                                val options = ActivityOptions.makeBasic()
                                    .setLaunchBounds(bounds)
                                startActivity(launchIntent, options.toBundle())
                            } else {
                                startActivity(launchIntent)
                            }
                        } catch (_: Exception) {
                            // Fall back to the app's normal launch behavior if window bounds are rejected.
                            startActivity(launchIntent)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun RimDashboard(
    installedApps: List<InstalledApp>,
    initialAssignments: Map<Int, InstalledApp>,
    onAssign: (Int, InstalledApp) -> Unit,
    onLaunch: (String, Int, Int) -> Unit
) {
    val instances = remember { (1..10).map { InstanceEntry(it) } }
    val assignments = remember {
        mutableStateMapOf<Int, InstalledApp>().apply { putAll(initialAssignments) }
    }
    var selectedId by remember { mutableStateOf(1) }
    var showPicker by remember { mutableStateOf(false) }
    var appSearch by remember { mutableStateOf("") }
    var columns by remember { mutableStateOf(2) }
    var virtualSpace by remember { mutableStateOf(true) }
    val selectedApp = assignments[selectedId]

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Column {
                        Text("RIM", style = MaterialTheme.typography.headlineLarge)
                        Text("Roblox Instance Manager", style = MaterialTheme.typography.titleMedium)
                    }
                    TextButton(onClick = { virtualSpace = !virtualSpace }) {
                        Text(if (virtualSpace) "App slots" else "Virtual Space")
                    }
                }
                Spacer(Modifier.height(12.dp))

                if (virtualSpace) {
                    VirtualWorkspace()
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricCard("Assigned", assignments.size.toString(), Modifier.weight(1f))
                        MetricCard("Slots", "10", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Window layout", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { columns = 2 }) { Text(if (columns == 2) "✓ 2 columns" else "2 columns") }
                        Button(onClick = { columns = 3 }) { Text(if (columns == 3) "✓ 3 columns" else "3 columns") }
                    }
                    Text(
                        "Android may ignore requested positions for external apps.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Slots", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(instances) { instance ->
                            val app = assignments[instance.id]
                            val selected = instance.id == selectedId
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selectedId = instance.id },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text("Slot %02d".format(instance.id), style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(6.dp))
                                    Text(app?.label ?: "No app assigned", style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(8.dp))
                                    Text(if (selected) "Selected" else "Tap to select", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Selected: Slot %02d".format(selectedId), style = MaterialTheme.typography.titleMedium)
                            Text(selectedApp?.label ?: "No app assigned", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { showPicker = true }) { Text("Choose app") }
                                Button(
                                    onClick = { selectedApp?.let { onLaunch(it.packageName, selectedId, columns) } },
                                    enabled = selectedApp != null
                                ) { Text("Launch app") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Choose installed app") },
            text = {
                Column {
                    OutlinedTextField(
                        value = appSearch,
                        onValueChange = { appSearch = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Search apps") },
                        singleLine = true
                    )
                    val filteredApps = installedApps.filter {
                        it.label.contains(appSearch, ignoreCase = true) ||
                            it.packageName.contains(appSearch, ignoreCase = true)
                    }
                    if (filteredApps.isEmpty()) {
                        Text(if (installedApps.isEmpty()) "No launchable apps found." else "No matching apps.")
                    } else {
                        LazyColumn {
                            items(filteredApps.size) { index ->
                                val app = filteredApps[index]
                                Text(
                                    text = app.label,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        assignments[selectedId] = app
                                        onAssign(selectedId, app)
                                        showPicker = false
                                        appSearch = ""
                                    }.padding(vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPicker = false }) { Text("Close") }
            }
        )
    }
}

private class DemoWindow(
    val id: Int,
    val title: String,
    startX: Float,
    startY: Float,
    startWidth: Int,
    startHeight: Int
) {
    var x by mutableStateOf(startX)
    var y by mutableStateOf(startY)
    var width by mutableIntStateOf(startWidth)
    var height by mutableIntStateOf(startHeight)
}

@Composable
private fun VirtualWorkspace() {
    val windows = remember {
        mutableStateListOf(
            DemoWindow(1, "App preview 1", 12f, 18f, 245, 220),
            DemoWindow(2, "App preview 2", 58f, 270f, 245, 220)
        )
    }
    var nextId by remember { mutableIntStateOf(3) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Virtual Space", style = MaterialTheme.typography.titleLarge)
        Text(
            "Prototype: movable demo windows. Android apps are not running inside these previews yet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (windows.size < 6) {
                        val id = nextId++
                        windows.add(DemoWindow(id, "App preview $id", 24f + (id % 3) * 18f, 24f + (id % 3) * 42f, 230, 205))
                    }
                },
                enabled = windows.size < 6
            ) { Text("＋ Add window") }
            TextButton(onClick = { windows.clear() }) { Text("Clear") }
        }
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            val density = LocalDensity.current
            val workspaceWidthPx = with(density) { maxWidth.roundToPx() }
            val workspaceHeightPx = with(density) { maxHeight.roundToPx() }
            windows.forEach { window ->
                val windowWidthPx = with(density) { window.width.dp.roundToPx() }
                val windowHeightPx = with(density) { window.height.dp.roundToPx() }
                Column(
                    modifier = Modifier
                        .offset { androidx.compose.ui.unit.IntOffset(window.x.roundToInt(), window.y.roundToInt()) }
                        .width(window.width.dp)
                        .height(window.height.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .pointerInput(window.id) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    window.x = (window.x + drag.x).coerceIn(0f, (workspaceWidthPx - windowWidthPx).coerceAtLeast(0).toFloat())
                                    window.y = (window.y + drag.y).coerceIn(0f, (workspaceHeightPx - windowHeightPx).coerceAtLeast(0).toFloat())
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(window.title, style = MaterialTheme.typography.labelLarge)
                        TextButton(
                            onClick = { windows.remove(window) },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) { Text("×") }
                    }
                    Column(Modifier.weight(1f).fillMaxWidth().padding(10.dp)) {
                        Text("Demo app", style = MaterialTheme.typography.titleMedium)
                        Text("This is a UI preview, not a running Android app.", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = { window.width = (window.width - 20).coerceAtLeast(170) }) { Text("−") }
                            Text("Size", style = MaterialTheme.typography.labelSmall)
                            TextButton(onClick = { window.width = (window.width + 20).coerceAtMost(330) }) { Text("+") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
