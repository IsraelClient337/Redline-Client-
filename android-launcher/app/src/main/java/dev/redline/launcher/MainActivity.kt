package dev.redline.launcher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import kotlin.math.PI
import kotlin.math.sin

private val Red = Color(0xFFF20D3A)
private val Ink = Color(0xFF08070C)
private val Panel = Color(0xD914101A)
private val SoftWhite = Color(0xFFF5EDF1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 7, 12)
        window.navigationBarColor = android.graphics.Color.rgb(8, 7, 12)
        setContent { RedlineApp() }
    }
}

@Composable
private fun RedlineApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("MINECRAFT JAVA • REDLINE CLIENT") }
    var showSettings by remember { mutableStateOf(false) }
    var showVersions by remember { mutableStateOf(false) }
    var showMods by remember { mutableStateOf(false) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                status = "УСТАНОВКА МОДОВ..."
                val result = withContext(Dispatchers.IO) {
                    runCatching { copyBundledMods(context, uri) }
                }
                status = result.fold(
                    onSuccess = { "УСТАНОВЛЕНО МОДОВ: $it" },
                    onFailure = { "ОШИБКА УСТАНОВКИ: ${it.message ?: "ПРОВЕРЬ ПАПКУ"}" }
                )
            }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Red,
        background = Ink,
        surface = Panel,
        onPrimary = Color.White,
        onBackground = SoftWhite,
        onSurface = SoftWhite
    )) {
        Box(Modifier.fillMaxSize()) {
            RedlineSky(Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("RED", color = Red, fontSize = 27.sp, letterSpacing = 3.sp)
                    Text("LINE", color = SoftWhite, fontSize = 27.sp, letterSpacing = 3.sp)
                    Spacer(Modifier.width(10.dp))
                    Text("CLIENT", color = Color(0xFFBDAAB4), fontSize = 10.sp, letterSpacing = 2.sp)
                }

                Spacer(Modifier.weight(1f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Panel, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text("REDLINE JAVA", color = Red, fontSize = 20.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("ТВОЙ МИР. ТВОИ ПРАВИЛА.", color = SoftWhite, fontSize = 11.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(status, color = Color(0xFFD5AAB9), fontSize = 10.sp)
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 210.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RedlineMenuButton("ИГРАТЬ", true) {
                            status = "ИГРОВОЙ ДВИЖОК ЕЩЁ НЕ ПОДКЛЮЧЁН"
                        }
                        RedlineMenuButton("ВЕРСИИ") {
                            showVersions = true
                        }
                        RedlineMenuButton("МОДЫ") {
                            showMods = true
                        }
                        RedlineMenuButton("НАСТРОЙКИ") {
                            showSettings = true
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "JAVA EDITION\nANDROID CLIENT",
                        color = Color(0xFFBDAAB4),
                        fontSize = 9.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                containerColor = Color(0xFF171019),
                title = { Text("НАСТРОЙКИ REDLINE", color = Red) },
                text = { Text("Оформление REDLINE включено. Настройки графики Minecraft появятся после подключения игрового движка.", color = SoftWhite) },
                confirmButton = {
                    TextButton(onClick = { showSettings = false }) { Text("ЗАКРЫТЬ", color = Red) }
                }
            )
        }

        if (showVersions) {
            AlertDialog(
                onDismissRequest = { showVersions = false },
                containerColor = Color(0xFF171019),
                title = { Text("ВЕРСИИ", color = Red) },
                text = { Text("Целевая версия проекта: Minecraft Java 1.21.11. Установка и запуск версии пока не подключены.", color = SoftWhite) },
                confirmButton = {
                    TextButton(onClick = { showVersions = false }) { Text("ПОНЯТНО", color = Red) }
                }
            )
        }

        if (showMods) {
            AlertDialog(
                onDismissRequest = { showMods = false },
                containerColor = Color(0xFF171019),
                title = { Text("REDLINE MODS", color = Red) },
                text = { Text("Можно скопировать подготовленные файлы оптимизации в папку mods выбранной сборки Minecraft.", color = SoftWhite) },
                confirmButton = {
                    TextButton(onClick = {
                        showMods = false
                        folderPicker.launch(null)
                    }) { Text("ВЫБРАТЬ ПАПКУ", color = Red) }
                },
                dismissButton = {
                    TextButton(onClick = { showMods = false }) { Text("ОТМЕНА", color = Color.LightGray) }
                }
            )
        }
    }
}

@Composable
private fun RedlineMenuButton(label: String, primary: Boolean = false, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
        shape = RoundedCornerShape(7.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) Red else Color(0xE51B111A),
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)
    ) {
        Text(label, fontSize = 12.sp, letterSpacing = 1.5.sp)
    }
}

@Composable
private fun RedlineSky(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF08070D), Color(0xFF21101D), Color(0xFF4A1427), Color(0xFF100B14)),
                startY = 0f,
                endY = h
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x88F20D3A), Color(0x22F20D3A), Color.Transparent),
                center = Offset(w * 0.76f, h * 0.57f),
                radius = w * 0.42f
            ),
            radius = w * 0.42f,
            center = Offset(w * 0.76f, h * 0.57f)
        )
        drawCircle(
            color = Color(0xFFD9A1AD),
            radius = w * 0.105f,
            center = Offset(w * 0.76f, h * 0.57f)
        )
        val stars = listOf(
            0.08f to 0.12f, 0.19f to 0.21f, 0.34f to 0.10f, 0.48f to 0.19f,
            0.62f to 0.09f, 0.88f to 0.15f, 0.94f to 0.31f, 0.12f to 0.39f,
            0.39f to 0.34f, 0.55f to 0.29f, 0.69f to 0.39f, 0.91f to 0.44f
        )
        stars.forEachIndexed { i, p ->
            val radius = if (i % 3 == 0) 2.1f else 1.2f
            drawCircle(Color(0xFFD9C7D0), radius, Offset(w * p.first, h * p.second))
        }
        val ridge = Path().apply {
            moveTo(0f, h * 0.77f)
            lineTo(w * 0.16f, h * 0.68f)
            lineTo(w * 0.29f, h * 0.75f)
            lineTo(w * 0.45f, h * 0.64f)
            lineTo(w * 0.59f, h * 0.74f)
            lineTo(w * 0.76f, h * 0.66f)
            lineTo(w, h * 0.75f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(ridge, Color(0xFF100B14))
        val front = Path().apply {
            moveTo(0f, h * 0.86f)
            lineTo(w * 0.22f, h * 0.79f)
            lineTo(w * 0.38f, h * 0.87f)
            lineTo(w * 0.63f, h * 0.78f)
            lineTo(w * 0.82f, h * 0.86f)
            lineTo(w, h * 0.81f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(front, Color(0xFF08070C))
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xCC08070C)),
                startY = h * 0.78f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.78f),
            size = androidx.compose.ui.geometry.Size(w, h * 0.22f)
        )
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
