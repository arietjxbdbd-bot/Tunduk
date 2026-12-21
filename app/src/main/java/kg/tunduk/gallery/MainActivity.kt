package kg.tunduk.gallery

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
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
            var showQr by remember { mutableStateOf(false) }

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
            // No visible QR button. The QR badge appears only after an upward swipe.
            Box(
                Modifier.fillMaxWidth().height(h * 0.16f).align(Alignment.BottomCenter)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, dragAmount ->
                                if (dragAmount < -6f) showQr = true
                                if (dragAmount > 6f) showQr = false
                            }
                        )
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                if (showQr) {
                    Box(
                        Modifier.align(Alignment.TopCenter).offset(y = -h * 0.12f)
                            .size(w * 0.32f)
                            .clip(RoundedCornerShape(100))
                            .background(Color.White)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        OriginalQrBadge(Modifier.fillMaxSize())
                    }
                }
                Text(
                    "Потяните для просмотра QR кода",
                    fontSize = 15.sp,
                    color = Color(0xFF111827),
                    modifier = Modifier.padding(bottom = 18.dp)
                )
            }
        }
    }


}

private const val QR_IMAGE_BASE64 = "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";
@Composable
private fun OriginalQrBadge(modifier: Modifier = Modifier) {
    val image = remember {
        val bytes = Base64.decode(QR_IMAGE_BASE64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size).asImageBitmap()
    }
    Image(bitmap = image, contentDescription = "Оригинальный QR-блок Tunduk", contentScale = ContentScale.Fit, modifier = modifier)
}
