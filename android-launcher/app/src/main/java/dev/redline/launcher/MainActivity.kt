package dev.redline.launcher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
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
    val scope = rememberCoroutineScope()
    var edit by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("REDLINE PERFORMANCE PACK INCLUDED") }
    var offlineName by remember { mutableStateOf(prefs.getString("offline_username", "Player") ?: "Player") }
    val names = listOf("PLAY", "VERSIONS", "MODS", "SETTINGS")
    val positions = remember {
        mutableStateMapOf<String, Offset>().apply {
            names.forEachIndexed { i, name ->
                put(name, Offset(prefs.getFloat("${name}_x", 0f), prefs.getFloat("${name}_y", i * 62f)))
            }
        }
    }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                status = "COPYING OPTIMIZATION MODS..."
                val result = withContext(Dispatchers.IO) {
                    runCatching { copyBundledMods(context, uri) }
                }
                status = result.fold(
                    onSuccess = { "INSTALLED ${it} MODS INTO SELECTED GAME FOLDER" },
                    onFailure = { "INSTALL FAILED: ${it.message ?: "CHECK SELECTED FOLDER"}" }
                )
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
                    Text("PERFORMANCE PACK\n12+ MOD FILES INCLUDED", color = Color(0xFFCC9AA8),
                        modifier = Modifier.align(Alignment.CenterEnd), fontSize = 12.sp)
                    names.forEach { name ->
                        val pos = positions[name] ?: Offset.Zero
                        Button(
                            onClick = {
                                status = when (name) {
                                    "PLAY" -> if (offlineName.trim().matches(Regex("[A-Za-z0-9_]{3,16}"))) {
                                        prefs.edit().putString("offline_username", offlineName.trim()).apply()
                                        "OFFLINE PROFILE READY: ${offlineName.trim()}"
                                    } else "USERNAME MUST BE 3-16 CHARACTERS (A-Z, 0-9, _)"
                                    "VERSIONS" -> "VERSION MANAGER IS NOT IMPLEMENTED YET"
                                    "MODS" -> "OPTIMIZATION MODS ARE BUNDLED IN THIS APK"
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
                Text("OFFLINE ACCOUNT (NO MICROSOFT LOGIN)", color = Color.White, fontSize = 12.sp)
                OutlinedTextField(
                    value = offlineName,
                    onValueChange = { offlineName = it.take(16) },
                    singleLine = true,
                    label = { Text("Minecraft username") },
                    supportingText = { Text("3-16 characters: letters, numbers, underscore") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Red,
                        focusedLabelColor = Red,
                        cursorColor = Red
                    )
                )
                Button(
                    onClick = { folderPicker.launch(null) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) { Text("INSTALL MODS TO MINECRAFT FOLDER") }
                Text("Select your .minecraft folder when Android asks.", color = Color.Gray, fontSize = 10.sp)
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF35101D))
                ) { Text("SAVE LAYOUT") }
                Spacer(Modifier.height(4.dp))
                Text("Build 0.2.0 • bundled NeoForge 1.21.11 performance mods", color = Color.Gray, fontSize = 10.sp)
            }
        }
    }
}

private fun copyBundledMods(context: android.content.Context, treeUri: Uri): Int {
    val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    context.contentResolver.takePersistableUriPermission(treeUri, flags)
    val root = DocumentFile.fromTreeUri(context, treeUri)
        ?: throw IOException("Cannot open selected folder")
    val modsDir = root.findFile("mods")?.takeIf { it.isDirectory }
        ?: root.createDirectory("mods")
        ?: throw IOException("Cannot create mods folder")
    val manifestText = context.assets.open("mods/manifest.json").bufferedReader().use { it.readText() }
    val files = JSONObject(manifestText).getJSONArray("files")
    var copied = 0
    for (i in 0 until files.length()) {
        val name = files.getString(i)
        val existing = modsDir.findFile(name)
        existing?.delete()
        val target = modsDir.createFile("application/java-archive", name)
            ?: throw IOException("Cannot create $name")
        context.assets.open("mods/$name").use { input ->
            context.contentResolver.openOutputStream(target.uri)?.use { output ->
                input.copyTo(output)
            } ?: throw IOException("Cannot write $name")
        }
        copied++
    }
    return copied
}
