package kg.tunduk.gallery

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
    var selected by remember { mutableStateOf<Uri?>(null) }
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

            // The white card is the photo area. Tap it to view the selected photo.
            Box(
                Modifier.offset(x = w * 0.08f, y = h * 0.225f)
                    .width(w * 0.84f).height(h * 0.423f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White)
                    .clickable { photos.lastOrNull()?.let { selected = it } }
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
                Modifier.offset(x = w * 0.375f, y = h * 0.825f)
                    .size(w * 0.25f)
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

    selected?.let { uri ->
        Dialog(
            onDismissRequest = { selected = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                AsyncImage(model = uri, contentDescription = "Фото на весь экран", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                Text("×", color = Color.White, fontSize = 34.sp, modifier = Modifier.align(Alignment.TopEnd).clickable { selected = null }.padding(16.dp))
            }
        }
    }
}

@Composable
private fun FakeQrCode(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val cell = size.minDimension / 13f
        val dark = Color.White
        // Finder squares in three corners.
        fun finder(x: Int, y: Int) {
            drawRect(dark, androidx.compose.ui.geometry.Offset(x * cell, y * cell), androidx.compose.ui.geometry.Size(5 * cell, 5 * cell))
            drawRect(TundukBlue, androidx.compose.ui.geometry.Offset((x + 1) * cell, (y + 1) * cell), androidx.compose.ui.geometry.Size(3 * cell, 3 * cell))
            drawRect(dark, androidx.compose.ui.geometry.Offset((x + 2) * cell, (y + 2) * cell), androidx.compose.ui.geometry.Size(cell, cell))
        }
        finder(0, 0); finder(8, 0); finder(0, 8)
        for (y in 0 until 13) for (x in 0 until 13) {
            val inFinder = (x < 5 && y < 5) || (x >= 8 && y < 5) || (x < 5 && y >= 8)
            if (!inFinder && ((x * 7 + y * 11 + x * y) % 4 != 0)) {
                drawRect(dark, androidx.compose.ui.geometry.Offset(x * cell, y * cell), androidx.compose.ui.geometry.Size(cell * 0.78f, cell * 0.78f))
            }
        }
    }
}