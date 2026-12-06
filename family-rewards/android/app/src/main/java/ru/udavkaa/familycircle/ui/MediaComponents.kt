package ru.udavka.familycircle.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import ru.udavka.familycircle.data.VideoSpec

private sealed interface VideoLoadState {
    data object Loading : VideoLoadState
    data class Ready(val uri: String) : VideoLoadState
    data class Error(val message: String) : VideoLoadState
}

@Composable
fun VideoCelebrationCard(spec: VideoSpec, availableOffline: Boolean, onPlay: () -> Unit) {
    AppCard(container = SoftLavender) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("ВИДЕО-НАГРАДА", color = Coral, fontSize = 10.sp, fontWeight = FontWeight.Black)
            Text(spec.title, color = WarmText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(spec.description, color = WarmText.copy(alpha = 0.72f), fontSize = 11.sp)
            Button(onClick = onPlay, modifier = Modifier.fillMaxWidth()) {
                Text(if (availableOffline) "▶  Смотреть без интернета" else "▶  Смотреть видео")
            }
        }
    }
}

@Composable
fun VideoDialog(spec: VideoSpec, resolve: suspend (VideoSpec) -> String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(spec.title, fontWeight = FontWeight.Black, fontSize = 20.sp, color = WarmText)
                RemoteVideoPlayer(spec = spec, resolve = resolve)
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Закрыть") }
            }
        }
    }
}

@Composable
private fun RemoteVideoPlayer(spec: VideoSpec, resolve: suspend (VideoSpec) -> String) {
    val context = LocalContext.current
    val load by produceState<VideoLoadState>(initialValue = VideoLoadState.Loading, spec.id) {
        value = try {
            VideoLoadState.Ready(resolve(spec))
        } catch (error: Exception) {
            VideoLoadState.Error(error.message ?: "Не удалось открыть видео")
        }
    }
    Box(
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF251F2D)),
        contentAlignment = Alignment.Center
    ) {
        when (val current = load) {
            VideoLoadState.Loading -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = SparkYellow)
                Text("Загружаем видео…", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
            }
            is VideoLoadState.Error -> Text(
                current.message,
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.padding(18.dp)
            )
            is VideoLoadState.Ready -> {
                val player = remember(current.uri) {
                    ExoPlayer.Builder(context).build().apply {
                        setMediaItem(MediaItem.fromUri(current.uri))
                        prepare()
                        playWhenReady = true
                        repeatMode = Player.REPEAT_MODE_OFF
                    }
                }
                DisposableEffect(current.uri) { onDispose { player.release() } }
                AndroidView(
                    factory = { ctx -> PlayerView(ctx).also { it.player = player } },
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                )
            }
        }
    }
}
