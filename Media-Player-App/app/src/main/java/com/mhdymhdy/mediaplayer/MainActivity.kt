package com.mhdymhdy.mediaplayer

import android.Manifest
import android.content.ComponentName
import android.content.ContentUris
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage

data class MediaFile(val id: Long, val title: String, val uri: Uri, val duration: Long = 0L, val artist: String = "")

class MainActivity : ComponentActivity() {
    private val permissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { loadAndShow() }
    private var refresh by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestMediaPermissions()
        setContent { MediaPlayerApp(refresh) { requestMediaPermissions() } }
    }

    private fun requestMediaPermissions() {
        val required = if (Build.VERSION.SDK_INT >= 33) arrayOf(
            Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_IMAGES
        ) else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        val missing = required.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) permissions.launch(missing.toTypedArray()) else refresh++
    }
    private fun loadAndShow() { refresh++ }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaPlayerApp(refresh: Int, requestPermissions: () -> Unit) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var videos by remember { mutableStateOf(emptyList<MediaFile>()) }
    var songs by remember { mutableStateOf(emptyList<MediaFile>()) }
    var photos by remember { mutableStateOf(emptyList<MediaFile>()) }
    var current by remember { mutableStateOf<MediaFile?>(null) }
    var selectedPhoto by remember { mutableStateOf<MediaFile?>(null) }
    var query by remember { mutableStateOf("") }
    var dark by remember { mutableStateOf(true) }
    var player by remember { mutableStateOf<Player?>(null) }
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({ runCatching { player = future.get() } }, MoreExecutors.directExecutor())
        onDispose { MediaController.releaseFuture(future); player = null }
    }

    LaunchedEffect(refresh) {
        videos = queryMedia(context, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, MediaStore.Video.Media._ID, MediaStore.Video.Media.DISPLAY_NAME, MediaStore.Video.Media.DURATION)
        songs = queryMedia(context, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.DURATION, MediaStore.Audio.Media.ARTIST)
        photos = queryMedia(context, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME, null)
    }

    val bg = if (dark) Color(0xFF10131B) else Color(0xFFF5F6FA)
    val surface = if (dark) Color(0xFF1B2130) else Color.White
    val fg = if (dark) Color(0xFFF4F6FC) else Color(0xFF171A22)
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFF8B7CFF), background = bg, surface = surface) else lightColorScheme(primary = Color(0xFF6254D9))) {
        Scaffold(
            containerColor = bg,
            topBar = {
                TopAppBar(
                    title = { Column { Text("مشغل الوسائط", fontWeight = FontWeight.Bold, color = fg); Text("كل ملفاتك في مكان واحد", color = fg.copy(alpha=.65f), fontSize=12.sp) } },
                    actions = { IconButton(onClick = { dark = !dark }) { Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "تغيير المظهر", tint=fg) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = bg)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = surface) {
                    listOf("الفيديو", "الموسيقى", "الصور").forEachIndexed { i, label ->
                        NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = {
                            Icon(listOf(Icons.Default.VideoLibrary, Icons.Default.MusicNote, Icons.Default.PhotoLibrary)[i], label)
                        }, label = { Text(label) })
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp)) {
                Spacer(Modifier.height(10.dp))
                if (current != null && tab != 2) {
                    Card(colors=CardDefaults.cardColors(containerColor=surface), shape=RoundedCornerShape(20.dp), modifier=Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(if(tab==0) "يتم التشغيل الآن" else "المقطع الحالي", color=fg, fontWeight=FontWeight.SemiBold)
                            if (tab == 0) AndroidView(factory={ PlayerView(it).apply { this.player = player; useController=true } }, modifier=Modifier.fillMaxWidth().height(205.dp))
                            else Row(verticalAlignment=Alignment.CenterVertically, modifier=Modifier.padding(vertical=14.dp)) {
                                Icon(Icons.Default.Album, null, tint=Color(0xFF9A8CFF), modifier=Modifier.size(42.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) { Text(current!!.title, color=fg, maxLines=1, overflow=TextOverflow.Ellipsis); Text(current!!.artist, color=fg.copy(alpha=.6f), fontSize=12.sp) }
                                IconButton(onClick={ if(player?.isPlaying == true) player?.pause() else player?.play() }) { Icon(if(player.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint=fg) }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                OutlinedTextField(value=query, onValueChange={query=it}, modifier=Modifier.fillMaxWidth(), placeholder={Text("ابحث في ملفاتك")}, leadingIcon={Icon(Icons.Default.Search,null)}, singleLine=true, shape=RoundedCornerShape(16.dp))
                Spacer(Modifier.height(10.dp))
                when(tab) {
                    0 -> MediaList(videos.filter { it.title.contains(query,true) }, "لا توجد فيديوهات", fg, surface) { player?.let { controller -> play(it, controller); current=it } }
                    1 -> MediaList(songs.filter { it.title.contains(query,true) || it.artist.contains(query,true) }, "لا توجد ملفات موسيقى", fg, surface) { play(it, player); current=it }
                    else -> LazyVerticalGrid(columns=GridCells.Adaptive(108.dp), contentPadding=PaddingValues(bottom=16.dp), horizontalArrangement=Arrangement.spacedBy(9.dp), verticalArrangement=Arrangement.spacedBy(9.dp)) {
                        items(photos.filter { it.title.contains(query,true) }) { photo ->
                            Card(shape=RoundedCornerShape(14.dp), modifier=Modifier.aspectRatio(1f).clickable { selectedPhoto=photo }) {
                                AsyncImage(model=photo.uri, contentDescription=photo.title, modifier=Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }
            if (selectedPhoto != null) AlertDialog(
                onDismissRequest={selectedPhoto=null},
                confirmButton={ TextButton(onClick={selectedPhoto=null}) { Text("إغلاق") } },
                title={Text(selectedPhoto!!.title)},
                text={ AsyncImage(model=selectedPhoto!!.uri, contentDescription=null, modifier=Modifier.fillMaxWidth().heightIn(max=420.dp)) }
            )
        }
    }
}

@Composable
private fun MediaList(files: List<MediaFile>, empty: String, fg: Color, surface: Color, onClick: (MediaFile)->Unit) {
    if (files.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment=Alignment.Center) {
        Column(horizontalAlignment=Alignment.CenterHorizontally) {
            Icon(Icons.Default.FolderOpen, null, tint=fg.copy(alpha=.4f), modifier=Modifier.size(48.dp))
            Spacer(Modifier.height(8.dp)); Text(empty, color=fg.copy(alpha=.7f))
        }
    } else LazyColumn(contentPadding=PaddingValues(bottom=16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
        items(files, key={it.id}) { file ->
            Card(colors=CardDefaults.cardColors(containerColor=surface), shape=RoundedCornerShape(16.dp), modifier=Modifier.fillMaxWidth().clickable { onClick(file) }) {
                Row(Modifier.padding(14.dp), verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF292D43)), contentAlignment=Alignment.Center) {
                        Icon(Icons.Default.PlayArrow, null, tint=Color(0xFFB4A9FF))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(file.title, color=fg, fontWeight=FontWeight.Medium, maxLines=1, overflow=TextOverflow.Ellipsis)
                        Text(if(file.artist.isNotBlank()) file.artist else formatDuration(file.duration), color=fg.copy(alpha=.55f), fontSize=12.sp)
                    }
                    Icon(Icons.Default.PlayCircle, null, tint=Color(0xFF9A8CFF))
                }
            }
        }
    }
}

private fun play(file: MediaFile, player: Player) {
    player.setMediaItem(MediaItem.fromUri(file.uri))
    player.prepare()
    player.playWhenReady = true
}

private fun queryMedia(context: android.content.Context, collection: Uri, idCol: String, titleCol: String, durationCol: String?, artistCol: String? = null): List<MediaFile> {
    val result = mutableListOf<MediaFile>()
    val projection = mutableListOf(idCol, titleCol)
    if (durationCol != null) projection.add(durationCol)
    if (artistCol != null) projection.add(artistCol)
    try {
        context.contentResolver.query(collection, projection.toTypedArray(), null, null, "$titleCol COLLATE NOCASE ASC")?.use { cursor ->
            val idIndex=cursor.getColumnIndexOrThrow(idCol)
            val titleIndex=cursor.getColumnIndexOrThrow(titleCol)
            val durationIndex=durationCol?.let { cursor.getColumnIndex(it) } ?: -1
            val artistIndex=artistCol?.let { cursor.getColumnIndex(it) } ?: -1
            while(cursor.moveToNext()) {
                val id=cursor.getLong(idIndex)
                result.add(MediaFile(id, cursor.getString(titleIndex) ?: "بدون عنوان", ContentUris.withAppendedId(collection,id), if(durationIndex>=0) cursor.getLong(durationIndex) else 0L, if(artistIndex>=0) cursor.getString(artistIndex) ?: "" else ""))
            }
        }
    } catch (_: SecurityException) { }
    return result
}
private fun formatDuration(ms: Long): String {
    val total=ms/1000
    return "%d:%02d".format(total/60,total%60)
}
