package kg.tunduk.gallery

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage

private val TundukBlue = Color(0xFF08669F)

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

    MaterialTheme(colorScheme = lightColorScheme(primary = TundukBlue, background = Color(0xFFF7F9FB))) {
        Scaffold(
            containerColor = Color(0xFFF7F9FB),
            topBar = {
                Row(
                    Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 20.dp, vertical = 17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.tunduk_logo),
                        contentDescription = "Tunduk",
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("Tunduk", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = TundukBlue)
                }
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { picker.launch(arrayOf("image/*")) }, containerColor = TundukBlue, contentColor = Color.White) {
                    Text("+", fontSize = 30.sp)
                }
            }
        ) { padding ->
            if (photos.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Здесь пока пусто", fontSize = 19.sp, fontWeight = FontWeight.Medium, color = Color(0xFF344054))
                        Spacer(Modifier.height(7.dp))
                        Text("Нажмите +, чтобы добавить фотографии", color = Color(0xFF7A8491), fontSize = 14.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(3.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    items(photos, key = { it.toString() }) { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = "Фотография",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clickable { selected = uri }
                        )
                    }
                }
            }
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