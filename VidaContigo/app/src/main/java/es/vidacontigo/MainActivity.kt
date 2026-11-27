package es.vidacontigo

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        Store.init(this); Alarms.channel(this); Alarms.scheduleAll(this)
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale("es", "ES") }
        setContent { App { t -> if (Store.voice) tts?.speak(t, TextToSpeech.QUEUE_FLUSH, null, "vc") } }
    }
    override fun onResume() { super.onResume(); if (Store.meds.isNotEmpty() || Store.rems.isNotEmpty()) Alarms.scheduleAll(this) }
    override fun onDestroy() { tts?.shutdown(); super.onDestroy() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(speak: (String) -> Unit) {
    val d = LocalDensity.current
    val colors = if (Store.contrast)
        lightColorScheme(primary = Color.Black, onPrimary = Color.White, background = Color.White, surface = Color.White,
            onSurface = Color.Black, secondaryContainer = Color(0xFFFFEB3B), onSecondaryContainer = Color.Black)
    else lightColorScheme(primary = Color(0xFF08796F), onPrimary = Color.White, secondary = Color(0xFF3B8F83), secondaryContainer = Color(0xFFDDF3ED),
        background = Color(0xFFF3F8F6), surface = Color.White, onSurface = Color(0xFF172A28), surfaceVariant = Color(0xFFE7F0ED), outlineVariant = Color(0xFFD6E5E0))
    CompositionLocalProvider(LocalDensity provides Density(d.density, Store.scale)) {
        MaterialTheme(colorScheme = colors) {
            var tab by remember { mutableIntStateOf(0) }
            var ok by remember { mutableStateOf(Store.consent) }
            val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
            LaunchedEffect(Unit) { if (Build.VERSION.SDK_INT >= 33) perm.launch(Manifest.permission.POST_NOTIFICATIONS) }
            if (!ok) AlertDialog(onDismissRequest = {}, title = { Text("Antes de empezar") },
                text = { Text("Tus datos se guardan solo en este teléfono. Los mensajes que escribes al asistente se envían a un servicio de IA para responderte. Esta app no sustituye a un médico ni a los servicios de emergencia.") },
                confirmButton = { TextButton({ Store.consent = true; ok = true }) { Text("Entiendo y acepto") } })
            val names = listOf("Inicio", "Asistente", "Salud", "Agenda", "Ayuda")
            val navIcons = listOf(Icons.Filled.Home, Icons.Filled.Chat, Icons.Filled.Favorite, Icons.Filled.DateRange, Icons.Filled.HelpOutline)
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Surface(shape = androidx.compose.foundation.shape.CircleShape, color = Color(0xFFDDF3ED)) { Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.padding(9.dp), tint = Color(0xFF08796F)) }
                            Spacer(Modifier.width(9.dp))
                            Column { Text("VidaContigo", style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold); Text("Cerca de ti, cada día", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { tab = 5 }) { Icon(Icons.Filled.Settings, contentDescription = "Ajustes", tint = MaterialTheme.colorScheme.primary) }
                            Button({ tab = 4 }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E))) { Text("SOS") }
                        }
                    }
                },
                bottomBar = {
                    // Barra flotante redondeada, separada del borde inferior como en el nuevo concepto.
                    Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 5.dp, bottom = 10.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(30.dp),
                            color = Color.White.copy(alpha = .96f),
                            shadowElevation = 12.dp,
                            border = BorderStroke(1.dp, Color(0xFFE0ECE7))
                        ) {
                            NavigationBar(
                                modifier = Modifier.height(76.dp).clip(RoundedCornerShape(30.dp)),
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets(0, 0, 0, 0)
                            ) {
                                names.forEachIndexed { i, n ->
                                    val selectedColor = listOf(Color(0xFF08796F), Color(0xFF3976C8), Color(0xFFCE6A43), Color(0xFF8A65B8), Color(0xFFB3261E))[i]
                                    NavigationBarItem(
                                        selected = tab == i,
                                        onClick = { tab = i },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color.White,
                                            selectedTextColor = selectedColor,
                                            indicatorColor = selectedColor,
                                            unselectedIconColor = Color(0xFF53645F),
                                            unselectedTextColor = Color(0xFF53645F)
                                        ),
                                        icon = { Icon(navIcons[i], contentDescription = n) },
                                        label = { Text(n, fontWeight = if (tab == i) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium, fontSize = 10.sp) }
                                    )
                                }
                            }
                        }
                    }
                }
            ) { pad ->
                AnimatedContent(targetState = tab, modifier = Modifier.padding(pad),
                    transitionSpec = { (fadeIn(tween(190)) + slideInHorizontally(tween(220)) { it / 14 }) togetherWith (fadeOut(tween(130)) + slideOutHorizontally(tween(180)) { -it / 18 }) },
                    label = "tabTransition") { page ->
                    when (page) { 0 -> Home { tab = it }; 1 -> Chat(speak); 2 -> Health(); 3 -> Agenda(); 4 -> Help(); else -> SettingsScreen() }
                }
            }
        }
    }
}
