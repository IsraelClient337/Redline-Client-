package dev.redline.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val Red = Color(0xFFF20D3A)
private val Panel = Color(0xEE160B10)
private val Ink = Color(0xFF090609)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RedlineApp() }
    }
}

@Composable
private fun RedlineApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("redline_layout", 0) }
    var edit by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("ANDROID LAUNCHER • UI PREVIEW") }
    val names = listOf("PLAY", "VERSIONS", "MODS", "SETTINGS")
    val positions = remember {
        mutableStateMapOf<String, Offset>().apply {
            names.forEachIndexed { i, name ->
                put(name, Offset(
                    prefs.getFloat("${name}_x", 0f),
                    prefs.getFloat("${name}_y", i * 62f)
                ))
            }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Red, background = Ink, surface = Panel,
        onPrimary = Color.White, onBackground = Color.White, onSurface = Color.White
    )) {
        Box(Modifier.fillMaxSize().background(Ink).padding(18.dp)) {
            Column(Modifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("RED", color = Red, fontSize = 29.sp)
                    Text("LINE", color = Color.White, fontSize = 29.sp)
                    Spacer(Modifier.weight(1f))
                    Text("CLIENT", color = Color.LightGray, fontSize = 12.sp)
                }
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().weight(1f).background(Panel, RoundedCornerShape(18.dp)).padding(16.dp)) {
                    Column(Modifier.align(Alignment.TopStart)) {
                        Text("REDLINE", color = Red, fontSize = 25.sp)
                        Text("MINECRAFT JAVA", color = Color.LightGray, fontSize = 12.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(status, color = Color(0xFFCC9AA8), fontSize = 10.sp)
                    }
                    Text("CHARACTER ART\nPLACEHOLDER", color = Color(0xFF79515D),
                        modifier = Modifier.align(Alignment.CenterEnd), fontSize = 12.sp)
                    names.forEach { name ->
                        val pos = positions[name] ?: Offset.Zero
                        Button(
                            onClick = {
                                status = when (name) {
                                    "PLAY" -> "GAME RUNTIME NOT CONNECTED YET"
                                    "VERSIONS" -> "VERSION MANAGER IS NOT IMPLEMENTED YET"
                                    "MODS" -> "MODS FOLDER INTEGRATION IS NOT IMPLEMENTED YET"
                                    else -> "SETTINGS"
                                }
                            },
                            modifier = Modifier
                                .offset { IntOffset(pos.x.roundToInt(), pos.y.roundToInt()) }
                                .then(if (edit) Modifier.pointerInput(name) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        val next = (positions[name] ?: Offset.Zero) + drag
                                        positions[name] = Offset(next.x.coerceIn(-8f, 240f), next.y.coerceIn(-8f, 430f))
                                    }
                                } else Modifier),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF35101D)),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text(name, color = Color.White) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("EDIT BUTTON LAYOUT", color = Color.White, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Switch(checked = edit, onCheckedChange = { edit = it })
                }
                Button(
                    onClick = {
                        positions.forEach { (name, p) ->
                            prefs.edit().putFloat("${name}_x", p.x).putFloat("${name}_y", p.y).apply()
                        }
                        status = "BUTTON POSITIONS SAVED"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) { Text("SAVE LAYOUT") }
                Spacer(Modifier.height(4.dp))
                Text("Build 0.1.0 • Launcher shell only", color = Color.Gray, fontSize = 10.sp)
            }
        }
    }
}
