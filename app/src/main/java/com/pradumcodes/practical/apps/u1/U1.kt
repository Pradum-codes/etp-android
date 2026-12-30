package com.pradumcodes.practical.apps.u1

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// ==========================================
// 1. DATA MODELS & ENUMS
// ==========================================

enum class AppName(val title: String) {
    ANIMATIONS("Animations"),
    BOTTOMSHEET("Bottom Sheet"),
    SYSTEMLOGS("System Logs")
}

enum class LogLevel { INFO, SUCCESS, WARNING }

data class LogEntry(
    val timestamp: String,
    val message: String,
    val level: LogLevel
)

// ==========================================
// 2. MAIN ENTRY SCREEN
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun U1() {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var selectedApp by rememberSaveable { mutableStateOf(AppName.ANIMATIONS) }

    if (showSplash) {
        SplashScreen(onTimeout = { showSplash = false })
    } else {
        Scaffold(
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Compose Playground", fontWeight = FontWeight.Bold)
                                Text("Unit I · Android Practicals", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    )
                    SecondaryTabRow(selectedTabIndex = selectedApp.ordinal) {
                        AppName.entries.forEach { app ->
                            Tab(
                                selected = selectedApp == app,
                                onClick = { selectedApp = app },
                                text = { Text(app.title) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                when (selectedApp) {
                    AppName.ANIMATIONS -> Animations()
                    AppName.BOTTOMSHEET -> BottomSheet()
                    AppName.SYSTEMLOGS -> SystemLogs()
                }
            }
        }
    }
}

// ==========================================
// 3. SPLASH SCREEN
// ==========================================

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val currentOnTimeout by rememberUpdatedState(onTimeout)
    var started by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.5f,
        animationSpec = tween(800),
        label = "SplashScale"
    )

    LaunchedEffect(Unit) {
        started = true
        delay(2000)
        currentOnTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.scale(scale),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("CP", color = MaterialTheme.colorScheme.onPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            }
            Text("Compose Playground", style = MaterialTheme.typography.headlineSmall)
            Text("Learn. Build. Experiment.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// ==========================================
// 4. SHARED REUSABLE CARD
// ==========================================

@Composable
fun DemoCard(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider()
            content()
        }
    }
}

// ==========================================
// 5. TAB 1: ANIMATIONS
// ==========================================

@Composable
fun Animations() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DemoCard("AnimatedVisibility", "Animate content entering and leaving composition.") {
            var isVisible by rememberSaveable { mutableStateOf(false) }
            Button(onClick = { isVisible = !isVisible }, modifier = Modifier.fillMaxWidth()) {
                Text(if (isVisible) "Hide Content" else "Show Content")
            }
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Animated Content")
                }
            }
        }

        DemoCard("animateFloatAsState", "Animate a float value towards a target.") {
            var expanded by rememberSaveable { mutableStateOf(false) }
            val scale by animateFloatAsState(
                targetValue = if (expanded) 1.5f else 1f,
                animationSpec = tween(600),
                label = "ScaleAnimation"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .scale(scale)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Box", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Button(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                Text(if (expanded) "Shrink" else "Expand")
            }
        }
    }
}

// ==========================================
// 6. TAB 2: BOTTOM SHEET
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet() {
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    DemoCard("Modal Bottom Sheet", "Display supplementary content above the current screen.") {
        Button(onClick = { showSheet = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Open Bottom Sheet")
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = { showSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Modal Bottom Sheet", style = MaterialTheme.typography.headlineSmall)
                Text("Displays extra info without taking the user to a new screen.")
                HorizontalDivider()
                Button(
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            showSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close Sheet")
                }
            }
        }
    }
}

// ==========================================
// 7. TAB 3: SYSTEM LOGS & SIDE-EFFECTS
// ==========================================

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SystemLogs() {
    var logs by remember { mutableStateOf(listOf<LogEntry>()) }
    var isRunning by remember { mutableStateOf(false) }
    val formatter = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }

    fun addLog(msg: String, lvl: LogLevel) {
        logs = logs + LogEntry(LocalTime.now().format(formatter), msg, lvl)
    }

    DemoCard("System Logs & Side Effects", "Demonstrates LaunchedEffect & DisposableEffect.") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { isRunning = !isRunning }, modifier = Modifier.weight(1f)) {
                Text(if (isRunning) "Stop Task" else "Start Task")
            }
            OutlinedButton(onClick = { logs = emptyList() }) {
                Text("Clear Logs")
            }
        }

        if (isRunning) {
            FetchTaskEffect(onLog = { msg, lvl -> addLog(msg, lvl) })
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = Color(0xFF1E1E1E)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (logs.isEmpty()) {
                    Text("No logs yet. Tap 'Start Task'.", color = Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                } else {
                    logs.forEach { entry ->
                        Text(
                            text = "${entry.timestamp} [${entry.level.name}] ${entry.message}",
                            color = when (entry.level) {
                                LogLevel.INFO -> Color(0xFF90CAF9)
                                LogLevel.SUCCESS -> Color(0xFF81C784)
                                LogLevel.WARNING -> Color(0xFFFFD54F)
                            },
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FetchTaskEffect(onLog: (String, LogLevel) -> Unit) {
    val currentOnLog by rememberUpdatedState(onLog)

    // Resource acquisition & cleanup
    DisposableEffect(Unit) {
        currentOnLog("Resources Acquired", LogLevel.INFO)
        onDispose {
            currentOnLog("Resources Released", LogLevel.WARNING)
        }
    }

    // Async task simulation
    LaunchedEffect(Unit) {
        delay(1000)
        currentOnLog("Fetching data...", LogLevel.INFO)
        delay(1500)
        currentOnLog("Data fetched successfully!", LogLevel.SUCCESS)
    }
}
