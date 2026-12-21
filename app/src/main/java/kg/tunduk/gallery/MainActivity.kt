package kg.tunduk.gallery

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import coil.compose.AsyncImage

private val TundukBlue = Color(0xFF08669F)
private val Sky = Color(0xFFC9E4FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TundukApp() }
    }
}

@Composable
private fun TundukApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("tunduk_local", 0) }
    val photos = remember {
        mutableStateListOf<Uri>().apply {
            prefs.getStringSet("photos", emptySet()).orEmpty().forEach { add(Uri.parse(it)) }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri ->
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
            if (uri !in photos) photos.add(uri)
        }
        prefs.edit().putStringSet("photos", photos.map { it.toString() }.toSet()).apply()
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = TundukBlue, background = Sky)) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Sky)) {
            val w = maxWidth
            val h = maxHeight

            // Pale-blue identification-card background.
            Column(
                Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(top = 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("‹", fontSize = 34.sp, color = Color(0xFF172B45),
                    modifier = Modifier.align(Alignment.Start).padding(start = 22.dp))
                Text("Идентификационная карта", fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold, color = Color(0xFF172B45))
            }

            // The white card only displays the selected photo; it is not clickable.
            Box(
                Modifier.offset(x = w * 0.08f, y = h * 0.225f)
                    .width(w * 0.84f).height(h * 0.423f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White)
            ) {
                photos.lastOrNull()?.let { uri ->
                    AsyncImage(
                        model = uri,
                        contentDescription = "Фотография на карте",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Small green progress marks, matching the reference card.
            Row(
                Modifier.offset(y = h * 0.72f).align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(width = 34.dp, height = 9.dp).clip(RoundedCornerShape(50)).background(Color(0xFF16B9A8)))
                Spacer(Modifier.width(9.dp))
                Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(Color(0xFF16B9A8)))
            }

            // White bottom panel.
            Box(
                Modifier.fillMaxWidth().height(h * 0.115f).align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(Color(0xFFF9F9FB))
            )
            // QR is a visual trigger: tapping it opens the photo picker.
            Box(
                Modifier.offset(x = w * 0.395f, y = h * 0.842f)
                    .size(w * 0.21f)
                    .clip(RoundedCornerShape(100))
                    .background(Color.White)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(100))
                    .background(TundukBlue)
                    .clickable { picker.launch(arrayOf("image/*")) },
                contentAlignment = Alignment.Center
            ) {
                FakeQrCode(Modifier.fillMaxSize().padding(10.dp))
            }
            Text(
                "Потяните для просмотра QR кода",
                fontSize = 15.sp,
                color = Color(0xFF111827),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)
            )
        }
    }


}

@Composable
private fun FakeQrCode(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val count = 29
        val cell = size.minDimension / count
        val white = Color.White

        fun module(x: Int, y: Int, scale: Float = 0.78f) {
            val inset = (1f - scale) * cell / 2f
            drawRoundRect(
                color = white,
                topLeft = androidx.compose.ui.geometry.Offset(x * cell + inset, y * cell + inset),
                size = androidx.compose.ui.geometry.Size(cell * scale, cell * scale),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cell * 0.12f)
            )
        }

        fun finder(left: Int, top: Int) {
            drawRoundRect(white,
                androidx.compose.ui.geometry.Offset(left * cell, top * cell),
                androidx.compose.ui.geometry.Size(7 * cell, 7 * cell),
                androidx.compose.ui.geometry.CornerRadius(cell * 0.8f))
            drawRoundRect(TundukBlue,
                androidx.compose.ui.geometry.Offset((left + 1) * cell, (top + 1) * cell),
                androidx.compose.ui.geometry.Size(5 * cell, 5 * cell),
                androidx.compose.ui.geometry.CornerRadius(cell * 0.45f))
            drawRoundRect(white,
                androidx.compose.ui.geometry.Offset((left + 2) * cell, (top + 2) * cell),
                androidx.compose.ui.geometry.Size(3 * cell, 3 * cell),
                androidx.compose.ui.geometry.CornerRadius(cell * 0.25f))
            drawRect(TundukBlue,
                androidx.compose.ui.geometry.Offset((left + 3) * cell, (top + 3) * cell),
                androidx.compose.ui.geometry.Size(cell, cell))
        }

        finder(1, 1)
        finder(21, 1)
        finder(1, 21)

        // Dense QR-like white modules, leaving the three finder patterns clear.
        for (y in 0 until count) {
            for (x in 0 until count) {
                val inFinder = (x in 0..8 && y in 0..8) ||
                    (x in 20..28 && y in 0..8) ||
                    (x in 0..8 && y in 20..28)
                if (!inFinder) {
                    val v = (x * 17 + y * 31 + x * y * 7 + x * x * 3 + y * y * 5) % 19
                    if (v < 11) module(x, y, if (v % 3 == 0) 0.62f else 0.78f)
                }
            }
        }

        // Small central emblem-like mark, matching the reference's center detail.
        val center = size.minDimension / 2f
        drawCircle(TundukBlue, radius = cell * 3.0f,
            center = androidx.compose.ui.geometry.Offset(center, center))
        drawCircle(white, radius = cell * 2.15f,
            center = androidx.compose.ui.geometry.Offset(center, center), style = androidx.compose.ui.graphics.drawscope.Stroke(width = cell * 0.8f))
        drawLine(white,
            androidx.compose.ui.geometry.Offset(center - cell * 1.3f, center),
            androidx.compose.ui.geometry.Offset(center + cell * 1.3f, center),
            strokeWidth = cell * 0.65f)
        drawLine(white,
            androidx.compose.ui.geometry.Offset(center, center - cell * 1.3f),
            androidx.compose.ui.geometry.Offset(center, center + cell * 1.3f),
            strokeWidth = cell * 0.65f)
    }
}
