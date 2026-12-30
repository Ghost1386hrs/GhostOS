package com.ghostos.app

import android.content.Context
import android.os.Bundle
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private val Gold = Color(0xFFD8B66A)
private val GoldBright = Color(0xFFF3D99A)
private val Background = Color(0xFF090A0D)
private val Panel = Color(0xFF14161B)
private val Muted = Color(0xFF858891)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GhostApp() }
    }
}

private enum class Page { HOME, TOOLS, VAULT, SETTINGS }

@Composable
private fun GhostApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var notifications by remember { mutableStateOf(true) }
    var goldGlow by remember { mutableStateOf(true) }
    var showIntro by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(1900); showIntro = false }
    BackHandler(enabled = page != Page.HOME) { page = Page.HOME }

    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, secondary = GoldBright, background = Background, surface = Panel)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF17140F), Background, Color(0xFF08090C)))
            )
        ) {
            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                TopBar()
                AnimatedContent(targetState = page, modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = { (slideInHorizontally(animationSpec = tween(520, easing = androidx.compose.animation.core.CubicBezierEasing(.65f, 0f, .35f, 1f))) { it }) togetherWith slideOutHorizontally(animationSpec = tween(520, easing = androidx.compose.animation.core.CubicBezierEasing(.65f, 0f, .35f, 1f))) { -it } },
                    label = "ghost-page-transition") { targetPage ->
                    when (targetPage) {
                        Page.HOME -> HomePage(onNavigate = { page = it })
                        Page.TOOLS -> ToolsPage()
                        Page.VAULT -> VaultPage()
                        Page.SETTINGS -> SettingsPage(notifications, { notifications = it }, goldGlow, { goldGlow = it })
                    }
                }
                Row(
                    Modifier.fillMaxWidth().background(Color(0xFF101115)).padding(horizontal = 8.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavItem("Home", Icons.Outlined.Home, page == Page.HOME) { page = Page.HOME }
                    NavItem("Tools", Icons.Outlined.Tune, page == Page.TOOLS) { page = Page.TOOLS }
                    NavItem("Vault", Icons.Outlined.Shield, page == Page.VAULT) { page = Page.VAULT }
                    NavItem("Settings", Icons.Outlined.Settings, page == Page.SETTINGS) { page = Page.SETTINGS }
                }
            }
            AnimatedVisibility(visible = showIntro, enter = fadeIn(tween(180)) + scaleIn(initialScale = .96f, animationSpec = tween(280)), exit = fadeOut(tween(260)) + scaleOut(targetScale = 1.04f, animationSpec = tween(260)), modifier = Modifier.fillMaxSize()) { IntroScreen() }
        }
    }
}

@Composable
private fun IntroScreen() {
    var reveal by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { reveal = true }
    val logoScale by animateFloatAsState(if (reveal) 1f else .72f, tween(650, easing = FastOutSlowInEasing), label = "intro-logo")
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17140F), Color(0xFF08090C)))), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(112.dp).scale(logoScale).clip(RoundedCornerShape(32.dp)).background(Brush.linearGradient(listOf(Color(0xFF3B2D17), Color(0xFF17130D)))).border(1.dp, Gold.copy(alpha = .7f), RoundedCornerShape(32.dp)), contentAlignment = Alignment.Center) {
                Text("G", color = GoldBright, fontSize = 66.sp, fontWeight = FontWeight.Light)
                Box(Modifier.align(Alignment.BottomEnd).padding(17.dp).size(9.dp).clip(CircleShape).background(GoldBright))
            }
            Spacer(Modifier.height(24.dp))
            Text("GHOST OS", color = GoldBright, fontSize = 18.sp, letterSpacing = 6.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("YOUR SPACE. YOUR RULES.", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(34.dp))
            Text("INITIALIZING", color = Gold.copy(alpha = .8f), fontSize = 9.sp, letterSpacing = 3.sp)
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("GHOST", color = GoldBright, fontSize = 12.sp, letterSpacing = 5.sp, fontWeight = FontWeight.Bold)
            Text("OPERATING SYSTEM", color = Muted, fontSize = 9.sp, letterSpacing = 2.4.sp)
        }
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF242016))
                .border(1.dp, Gold.copy(alpha = .55f), CircleShape),
            contentAlignment = Alignment.Center
        ) { Text("G", color = GoldBright, fontSize = 25.sp, fontWeight = FontWeight.Light) }
    }
}

@Composable
private fun HomePage(onNavigate: (Page) -> Unit) {
    val greeting = remember {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        when (hour) { in 5..11 -> "GOOD MORNING"; in 12..17 -> "GOOD AFTERNOON"; else -> "GOOD EVENING" }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(12.dp))
        Text(greeting, color = Muted, fontSize = 10.sp, letterSpacing = 3.sp)
        Text("Welcome back.", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Light)
        Spacer(Modifier.height(22.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF3A2D17), Color(0xFF191711), Color(0xFF17191D))))
                .border(1.dp, Gold.copy(alpha = .35f), RoundedCornerShape(24.dp)).padding(22.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(Gold))
                    Spacer(Modifier.width(8.dp))
                    Text("SYSTEM ONLINE", color = GoldBright, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(18.dp))
                Text("Your space.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Medium)
                Text("Your rules. Your world.", color = Color(0xFFC5BDAE), fontSize = 14.sp)
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("GHOST CORE  •  v0.6.0", color = Gold, fontSize = 10.sp, letterSpacing = 1.2.sp)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Outlined.ArrowOutward, null, tint = Gold, modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(26.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("QUICK ACCESS", color = Color.White, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("4 MODULES", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(13.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 14.dp)
        ) {
            item { ModuleCard("Assistant", "Coming soon", Icons.Outlined.AutoAwesome) { onNavigate(Page.TOOLS) } }
            item { ModuleCard("Tools", "Calculator & timer", Icons.Outlined.Tune) { onNavigate(Page.TOOLS) } }
            item { ModuleCard("Vault", "Private space", Icons.Outlined.Shield) { onNavigate(Page.VAULT) } }
            item { ModuleCard("Settings", "Make it yours", Icons.Outlined.Settings) { onNavigate(Page.SETTINGS) } }
        }
    }
}

@Composable
private fun ModuleCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val context = LocalContext.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scope = rememberCoroutineScope()
    var tapPressed by remember { mutableStateOf(false) }
    val cardScale by animateFloatAsState(if (pressed || tapPressed) .90f else 1f, tween(150, easing = FastOutSlowInEasing), label = "module-press")
    Surface(
        onClick = { ghostTap(context); scope.launch { tapPressed = true; delay(150); onClick(); delay(100); tapPressed = false } }, interactionSource = interaction, color = Panel.copy(alpha = .92f), shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .16f)),
        modifier = Modifier.fillMaxWidth().height(116.dp).scale(cardScale)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(23.dp))
            Column {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ToolsPage() {
    var first by remember { mutableStateOf("0") }
    var second by remember { mutableStateOf("0") }
    var operator by remember { mutableStateOf("+") }
    val a = first.toDoubleOrNull()
    val b = second.toDoubleOrNull()
    val result = if (a == null || b == null) "—" else {
        when (operator) { "+" -> a + b; "−" -> a - b; "×" -> a * b; else -> if (b == 0.0) Double.NaN else a / b }
            .let { if (it.isNaN() || it.isInfinite()) "Not defined" else String.format(Locale.US, "%.6f", it).trimEnd('0').trimEnd('.') }
    }
    var seconds by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running) { delay(1000); seconds++ }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Text("TOOLS", color = GoldBright, fontSize = 11.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
        Text("Small utilities. Big control.", color = Color.White, fontSize = 23.sp)
        Spacer(Modifier.height(18.dp))
        ToolPanel("QUICK CALCULATOR") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField("First", first, { first = it }, Modifier.weight(1f))
                NumberField("Second", second, { second = it }, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("+", "−", "×", "÷").forEach { op ->
                    FilterChip(selected = operator == op, onClick = { operator = op }, label = { Text(op) })
                }
            }
            Text("RESULT", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
            Text(result, color = GoldBright, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(14.dp))
        ToolPanel("STOPWATCH") {
            Text(String.format(Locale.US, "%02d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Light)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { running = !running }) { Text(if (running) "Pause" else "Start") }
                OutlinedButton(onClick = { running = false; seconds = 0 }) { Text("Reset") }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("More Ghost utilities are on the roadmap.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun NumberField(label: String, value: String, onValue: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = value, onValueChange = { onValue(it.filter { c -> c.isDigit() || c == '.' || c == '-' }) },
        label = { Text(label) }, modifier = modifier, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@Composable
private fun ToolPanel(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .18f)), modifier = Modifier.fillMaxWidth().animateContentSize(tween(260, easing = FastOutSlowInEasing))) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, color = Gold, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun VaultPage() {
    val context = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(false) }
    var entries by remember { mutableStateOf(listOf<Triple<String, String, String>>()) }
    var error by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var service by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var reveal by remember { mutableStateOf(false) }
    var unlockStep by remember { mutableIntStateOf(0) }
    var keyEntering by remember { mutableStateOf(false) }
    var lockOpened by remember { mutableStateOf(false) }
    var unlockAnimating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val configured = VaultCrypto.isConfigured(context)

    fun persist(list: List<Triple<String, String, String>>) {
        val array = org.json.JSONArray()
        list.forEach { item -> array.put(org.json.JSONObject().put("service", item.first).put("username", item.second).put("password", item.third)) }
        if (VaultCrypto.save(context, pin, array.toString())) entries = list else error = "Could not save securely. Check your PIN and try again."
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp).animateContentSize(tween(320, easing = FastOutSlowInEasing))) {
        Text("VAULT", color = GoldBright, fontSize = 11.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
        Text("Your private space.", color = Color.White, fontSize = 24.sp)
        Spacer(Modifier.height(18.dp))
        if (!unlocked) {
            ToolPanel(if (configured) "VAULT LOCKED" else "CREATE YOUR VAULT") {
                Icon(Icons.Outlined.Lock, null, tint = Gold, modifier = Modifier.size(32.dp))
                Text(if (configured) "Enter your 6-digit master PIN to unlock your passwords." else "Create a 6-digit master PIN. Your vault is encrypted and stored only on this device.", color = Color.White, fontSize = 13.sp)
                PinSlots(pin = pin, onPinChange = { if (!unlockAnimating) pin = it }, enabled = !unlockAnimating, step = unlockStep, keyEntering = keyEntering)
                if (unlockAnimating) PinOpeningAnimation(keyEntering = keyEntering, lockOpened = lockOpened)
                Button(onClick = {
                    if (unlockAnimating) return@Button
                    ghostTap(context)
                    if (pin.length != 6) error = "PIN must contain exactly 6 digits."
                    else {
                        val data = if (configured) VaultCrypto.unlock(context, pin) else if (VaultCrypto.initialize(context, pin)) "[]" else null
                        if (data == null) error = if (configured) "Incorrect PIN." else "Vault setup failed. Please try again."
                        else {
                            val arr = org.json.JSONArray(data)
                            val loaded = (0 until arr.length()).map { i -> val o = arr.getJSONObject(i); Triple(o.optString("service"), o.optString("username"), o.optString("password")) }
                            error = ""
                            scope.launch {
                                unlockAnimating = true; unlockStep = 0; keyEntering = false; lockOpened = false
                                for (i in 1..6) { delay(115); unlockStep = i }
                                delay(260); keyEntering = true; delay(520); lockOpened = true; delay(260)
                                entries = loaded; unlocked = true; unlockAnimating = false
                            }
                        }
                    }
                }, modifier = Modifier.fillMaxWidth(), enabled = !unlockAnimating) { Text(if (configured) "UNLOCK VAULT" else "CREATE VAULT") }
                if (error.isNotBlank()) Text(error, color = Color(0xFFFF8A80), fontSize = 11.sp)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${entries.size} SAVED PASSWORDS", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { ghostTap(context); unlocked = false; pin = ""; entries = emptyList() }) { Text("LOCK", color = Gold) }
            }
            Button(onClick = { ghostTap(context); service = ""; username = ""; password = ""; showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Add, null); Spacer(Modifier.width(8.dp)); Text("ADD PASSWORD")
            }
            Spacer(Modifier.height(12.dp))
            if (entries.isEmpty()) {
                ToolPanel("YOUR VAULT IS EMPTY") {
                    Icon(Icons.Outlined.Key, null, tint = Gold, modifier = Modifier.size(30.dp))
                    Text("Add your first account. Your passwords are encrypted before being saved.", color = Muted, fontSize = 12.sp)
                }
            } else {
                androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    items(entries.size) { index ->
                        val item = entries[index]
                        var visible by remember(item.first, item.second) { mutableStateOf(false) }
                        ToolPanel(item.first.ifBlank { "Untitled account" }) {
                            Text(item.second, color = Muted, fontSize = 12.sp)
                            AnimatedSecret(text = item.third, visible = visible)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { ghostTap(context); visible = !visible }) { Text(if (visible) "HIDE" else "SHOW", color = Gold) }
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { persist(entries.filterIndexed { i, _ -> i != index }) }) { Text("DELETE", color = Color(0xFFFF8A80)) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(onDismissRequest = { showAdd = false }, title = { Text("Add password", color = GoldBright) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(service, { service = it }, label = { Text("Service / website") }, singleLine = true)
                OutlinedTextField(username, { username = it }, label = { Text("Username / email") }, singleLine = true)
                OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true, visualTransformation = if (reveal) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation())
                TextButton(onClick = { ghostTap(context); reveal = !reveal }) { Text(if (reveal) "Hide password" else "Show password", color = Gold) }
            } },
            confirmButton = { TextButton(onClick = {
                ghostTap(context)
                if (service.isBlank() || password.isBlank()) error = "Service and password are required."
                else { persist(entries + Triple(service.trim(), username.trim(), password)); showAdd = false; reveal = false }
            }) { Text("SAVE", color = GoldBright) } },
            dismissButton = { TextButton(onClick = { ghostTap(context); showAdd = false }) { Text("CANCEL") } }, containerColor = Panel)
    }
}

@Composable
private fun SettingsPage(notifications: Boolean, onNotifications: (Boolean) -> Unit, goldGlow: Boolean, onGoldGlow: (Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("SETTINGS", color = GoldBright, fontSize = 11.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
        Text("Make Ghost yours.", color = Color.White, fontSize = 24.sp)
        Spacer(Modifier.height(18.dp))
        ToolPanel("PREFERENCES") {
            SettingRow("Notifications", "UI preference preview", notifications, onNotifications)
            HorizontalDivider(color = Color.White.copy(alpha = .08f))
            SettingRow("Gold accents", "Visual theme preference", goldGlow, onGoldGlow)
        }
        Spacer(Modifier.height(14.dp))
        ToolPanel("ABOUT GHOST OS") {
            Text("Version 0.6.0", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text("Built for a different kind of experience.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun NavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val navScale by animateFloatAsState(if (pressed) .94f else if (selected) 1.08f else 1f, tween(180, easing = FastOutSlowInEasing), label = "nav-item-scale")
    Surface(
        onClick = { ghostTap(context, view); scope.launch { delay(135); onClick() } }, interactionSource = interaction,
        color = if (selected) Color(0xFF302719) else Color.Transparent,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 14.dp, bottomEnd = 14.dp), modifier = Modifier.scale(navScale).offset(y = if (selected) (-5).dp else 0.dp)
    ) {
        Column(
            Modifier.width(76.dp).padding(vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(Modifier.size(if (selected) 42.dp else 36.dp).clip(CircleShape).background(if (selected) Brush.verticalGradient(listOf(Color(0xFF594321), Color(0xFF302719))) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = if (selected) GoldBright else Muted, modifier = Modifier.size(if (selected) 27.dp else 23.dp))
            }
            Text(label, color = if (selected) GoldBright else Muted, fontSize = 10.sp)
        }
    }
}



@Composable
private fun PinSlots(pin: String, onPinChange: (String) -> Unit, enabled: Boolean, step: Int, keyEntering: Boolean) {
    BasicTextField(
        value = pin, onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) onPinChange(it) },
        enabled = enabled, modifier = Modifier.fillMaxWidth().height(58.dp), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        textStyle = TextStyle(color = Color.Transparent), cursorBrush = SolidColor(Color.Transparent),
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(6) { index ->
                        val filled = index < pin.length
                        val done = index < step
                        val angle by animateFloatAsState(if (done) 180f else 0f, tween(280, easing = FastOutSlowInEasing), label = "pin-slot-$index")
                        Box(Modifier.weight(1f).height(54.dp).graphicsLayer { rotationY = angle; cameraDistance = 12f * density }
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (done) Color(0xFF164D35) else if (filled) Color(0xFF292316) else Color(0xFF101216))
                            .border(1.dp, if (done) Color(0xFF4BE09A) else if (filled) Gold.copy(alpha = .85f) else Gold.copy(alpha = .28f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center) {
                            Text(if (done) "✓" else if (filled) "•" else "", color = if (done) Color(0xFF75F0B1) else GoldBright, fontSize = 22.sp)
                        }
                    }
                }
                Box(Modifier.fillMaxSize().background(Color.Transparent)) { inner() }
            }
        }
    )
}

@Composable
private fun PinOpeningAnimation(keyEntering: Boolean, lockOpened: Boolean) {
    val keyOffset by animateFloatAsState(if (keyEntering) 0f else -72f, tween(500, easing = FastOutSlowInEasing), label = "vault-key-enter")
    Box(Modifier.fillMaxWidth().height(42.dp), contentAlignment = Alignment.Center) {
        if (!lockOpened) Icon(Icons.Outlined.Lock, null, tint = Gold.copy(alpha = .8f), modifier = Modifier.size(30.dp))
        Icon(if (lockOpened) Icons.Outlined.LockOpen else Icons.Outlined.Key, null,
            tint = if (lockOpened) Color(0xFF75F0B1) else GoldBright,
            modifier = Modifier.size(30.dp).offset(x = keyOffset.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimatedSecret(text: String, visible: Boolean) {
    var revealed by remember { mutableIntStateOf(0) }
    LaunchedEffect(visible, text) {
        if (visible) { revealed = 0; for (i in 1..text.length) { delay(38); revealed = i } }
        else { for (i in revealed downTo 0) { revealed = i; delay(18) } }
    }
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        val count = if (visible) text.length else 12
        repeat(count) { index ->
            val showChar = visible && index < revealed && index < text.length
            val angle by animateFloatAsState(if (showChar) 180f else 0f, tween(220, easing = FastOutSlowInEasing), label = "secret-char-$index")
            Text(if (showChar) text[index].toString() else "•",
                color = if (showChar) GoldBright else Color.White, fontSize = 15.sp,
                modifier = Modifier.graphicsLayer { rotationY = angle; scaleX = if (angle > 90f) -1f else 1f })
        }
    }
}


@Suppress("DEPRECATION")
private fun ghostTap(context: Context, view: android.view.View? = null) {
    try {
        view?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 55, 45, 42), intArrayOf(0, 255, 0, 220), -1))
        }
    } catch (_: Exception) {
        // Haptics are optional; a disabled or unavailable vibrator must not affect clicks.
    }
}
