package at.cip.sevensegment

import android.os.Build
import android.os.Bundle
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val info = packageManager.getPackageInfo(packageName, 0)
        @Suppress("DEPRECATION")
        val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
        val version = "Version ${info.versionName} ($code)"
        val details = listOf(
            packageName, BuildConfig.BUILD_TYPE,
            BuildConfig.SOURCE_REF, BuildConfig.SOURCE_SHA,
            if (BuildConfig.CI_RUN.isNotEmpty()) "CI ${BuildConfig.CI_RUN} / ${BuildConfig.CI_ATTEMPT}" else ""
        ).filter { it.isNotBlank() }.joinToString("\n")
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFFFF5656), onPrimary = Color(0xFF210000),
                background = Color(0xFF101113), surface = Color(0xFF1B1C20),
                onSurface = Color(0xFFEDEDEF)
            )) {
                DisplayScreen(version, details) {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Build info", "$version\n$details"))
                }
            }
        }
    }
}

@Composable
private fun DisplayScreen(version: String, details: String, copy: () -> Unit) {
    var mask by rememberSaveable { mutableIntStateOf(SegmentModel.digit(8)) }
    var about by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val current = SegmentModel.matchingDigit(mask)
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Seven Segment", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onClick = { about = true }) { Text("Info") }
            }
            Box(
                Modifier.fillMaxWidth().background(Color(0xFF080809), RoundedCornerShape(24.dp)).padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                SegmentDisplay(mask, Modifier.width(150.dp).aspectRatio(120f / 200f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (current >= 0) "Digit $current" else "Custom pattern", color = Color(0xFFEDEDEF))
                Text(mask.toString(2).padStart(7, '0') + "  ·  0x" + mask.toString(16).uppercase(), color = Color(0xFFB7B7BD))
            }
            Text("Digit", modifier = Modifier.align(Alignment.Start), fontWeight = FontWeight.Medium)
            for (row in 0..1) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (n in row * 5 until row * 5 + 5) {
                        FilterChip(selected = current == n, onClick = { mask = SegmentModel.digit(n) },
                            label = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Text(n.toString()) } },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp))
                    }
                }
            }
            Text("Segments A–G", modifier = Modifier.align(Alignment.Start), fontWeight = FontWeight.Medium)
            for (range in listOf(0..3, 4..6)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in range) {
                        FilterChip(selected = SegmentModel.lit(mask, i), onClick = { mask = SegmentModel.toggle(mask, i) },
                            label = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Text(('A' + i).toString()) } },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp))
                    }
                    if (range.last == 6) Spacer(Modifier.weight(1f))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { mask = 0 }, modifier = Modifier.weight(1f)) { Text("All off") }
                OutlinedButton(onClick = { mask = SegmentModel.ALL }, modifier = Modifier.weight(1f)) { Text("All on") }
            }
        }
    }
    if (about) {
        AlertDialog(onDismissRequest = { about = false; expanded = false },
            title = { Text("App info") },
            text = { Column {
                Text(version)
                TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide build details" else "Build details") }
                if (expanded) Text(details)
                TextButton(onClick = copy) { Text("Copy build info") }
            } },
            confirmButton = { TextButton(onClick = { about = false; expanded = false }) { Text("Close") } }
        )
    }
}

private val outlines = listOf(
    floatArrayOf(18f,8f,102f,8f,112f,18f,102f,28f,18f,28f,8f,18f),
    floatArrayOf(104f,31f,114f,21f,114f,86f,104f,96f,94f,86f,94f,41f),
    floatArrayOf(104f,104f,114f,114f,114f,179f,104f,169f,94f,159f,94f,114f),
    floatArrayOf(18f,172f,102f,172f,112f,182f,102f,192f,18f,192f,8f,182f),
    floatArrayOf(16f,104f,26f,114f,26f,159f,16f,169f,6f,179f,6f,114f),
    floatArrayOf(16f,31f,26f,41f,26f,86f,16f,96f,6f,86f,6f,21f),
    floatArrayOf(18f,90f,102f,90f,112f,100f,102f,110f,18f,110f,8f,100f)
)

@Composable
private fun SegmentDisplay(mask: Int, modifier: Modifier) {
    val digit = SegmentModel.matchingDigit(mask)
    val lit = (0..6).filter { SegmentModel.lit(mask, it) }.joinToString(", ") { ('A' + it).toString() }
    Canvas(modifier.semantics { contentDescription = if (digit >= 0) "Digit $digit; segments $lit" else "Segments: ${lit.ifEmpty { "none" }}" }) {
        outlines.forEachIndexed { index, points ->
            val shape = Path().apply {
                moveTo(points[0] * size.width / 120f, points[1] * size.height / 200f)
                for (i in 2 until points.size step 2) lineTo(points[i] * size.width / 120f, points[i + 1] * size.height / 200f)
                close()
            }
            drawPath(shape, if (SegmentModel.lit(mask, index)) Color(0xFFFF3535) else Color(0xFF341717))
        }
    }
}
