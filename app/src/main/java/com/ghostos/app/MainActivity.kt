package com.ghostos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold = Color(0xFFD8B66A)
private val GoldBright = Color(0xFFF3D99A)
private val Background = Color(0xFF090A0D)
private val Surface = Color(0xFF14161B)
private val Muted = Color(0xFF858891)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GhostHome() }
    }
}

@Composable
private fun GhostHome() {
    var selected by remember { mutableStateOf("Home") }
    var showInfo by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            secondary = GoldBright,
            background = Background,
            surface = Surface
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF17140F), Background, Color(0xFF08090C))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("GHOST", color = GoldBright, fontSize = 12.sp, letterSpacing = 5.sp, fontWeight = FontWeight.Bold)
                        Text("OPERATING SYSTEM", color = Muted, fontSize = 9.sp, letterSpacing = 2.4.sp)
                    }
                    Box(
                        modifier = Modifier.size(42.dp).clip(CircleShape)
                            .background(Color(0xFF242016))
                            .border(1.dp, Gold.copy(alpha = .55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Bolt, null, tint = Gold, modifier = Modifier.size(22.dp))
                    }
                }

                Spacer(Modifier.height(38.dp))
                Text("GOOD EVENING", color = Muted, fontSize = 10.sp, letterSpacing = 3.sp)
                Text("Welcome back.", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Light)
                Spacer(Modifier.height(22.dp))

                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF3A2D17), Color(0xFF191711), Color(0xFF17191D))
                            )
                        )
                        .border(1.dp, Gold.copy(alpha = .35f), RoundedCornerShape(24.dp))
                        .padding(22.dp)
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
                            Text("GHOST CORE  •  v0.1.0", color = Gold, fontSize = 10.sp, letterSpacing = 1.2.sp)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Outlined.ArrowOutward, null, tint = Gold, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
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
                    item { ModuleCard("Assistant", "Your AI space", Icons.Outlined.AutoAwesome) { selected = "Assistant"; showInfo = true } }
                    item { ModuleCard("Tools", "Useful utilities", Icons.Outlined.Tune) { selected = "Tools"; showInfo = true } }
                    item { ModuleCard("Vault", "Private storage", Icons.Outlined.Shield) { selected = "Vault"; showInfo = true } }
                    item { ModuleCard("Settings", "Make it yours", Icons.Outlined.Settings) { selected = "Settings"; showInfo = true } }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp, top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("GHOST OS", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                    Text("DESIGNED TO BE DIFFERENT", color = Gold.copy(alpha = .8f), fontSize = 8.sp, letterSpacing = 1.sp)
                }
            }

            if (showInfo) {
                AlertDialog(
                    onDismissRequest = { showInfo = false },
                    containerColor = Color(0xFF1A1B1F),
                    title = { Text(selected, color = GoldBright) },
                    text = { Text("این بخش در نسخه‌های بعدی Ghost OS فعال می‌شود.", color = Color.LightGray) },
                    confirmButton = {
                        TextButton(onClick = { showInfo = false }) {
                            Text("متوجه شدم", color = Gold)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ModuleCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Surface.copy(alpha = .92f),
        shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .16f)),
        modifier = Modifier.fillMaxWidth().height(116.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(23.dp))
            Column {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
        }
    }
}
