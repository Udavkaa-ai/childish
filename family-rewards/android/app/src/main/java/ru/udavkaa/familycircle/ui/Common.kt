package ru.udavkaa.familycircle.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.udavkaa.familycircle.R
import ru.udavkaa.familycircle.data.VideoSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.abs
import kotlin.math.sin
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun MemberAvatar(memberId: String, modifier: Modifier = Modifier) {
    val resource = when (memberId) {
        "boom" -> R.drawable.boom
        "mima" -> R.drawable.mima
        "vivi" -> R.drawable.vivi
        else -> R.drawable.pippa
    }
    Image(
        painter = painterResource(resource),
        contentDescription = memberId,
        modifier = modifier
    )
}

@Composable
fun BalancePill(balance: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFFFF0B9))
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Text("✦ $balance", fontWeight = FontWeight.Bold, color = Color(0xFF795912), fontSize = 13.sp)
    }
}

@Composable
fun ScreenHeading(title: String, subtitle: String, balance: Int) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF8A796E))
            Text(title, fontSize = 25.sp, fontWeight = FontWeight.Black, color = WarmText)
        }
        BalancePill(balance)
    }
}

@Composable
fun AppCard(modifier: Modifier = Modifier, container: Color = Color.White, content: @Composable () -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        content()
    }
}

@Composable
fun SectionTitle(title: String, trailing: String? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
        trailing?.let { Text(it, fontSize = 11.sp, color = Coral, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun WarmProgress(progress: Float, color: Color = Coral, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
    }
}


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
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17131F))
        ) {
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(14.dp)) {
                Text(spec.title, fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color.White)
                Box(modifier = Modifier.weight(1f).padding(vertical = 10.dp)) {
                    RemoteVideoPlayer(spec = spec, resolve = resolve)
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Закрыть", color = SparkYellow, fontSize = 16.sp)
                }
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
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF251F2D)),
        contentAlignment = Alignment.Center
    ) {
        when (val current = load) {
            VideoLoadState.Loading -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = SparkYellow)
                Text("Загружаем видео…", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
            }
            is VideoLoadState.Error -> Text(current.message, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(18.dp))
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
                    factory = { ctx ->
                        PlayerView(ctx).also {
                            it.player = player
                            it.resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}


@Composable
fun SmallMemberAvatar(memberId: String, modifier: Modifier = Modifier) {
    val resource = when (memberId) {
        "boom" -> R.drawable.boom_simple
        "mima" -> R.drawable.mima_simple
        "vivi" -> R.drawable.vivi_simple
        else -> R.drawable.pippa_simple
    }
    Image(painterResource(resource), contentDescription = memberId, modifier = modifier)
}

data class CelebrationEvent(val title: String, val subtitle: String, val memberId: String)

@Composable
fun CelebrationOverlay(event: CelebrationEvent, onDismiss: () -> Unit) {
    LaunchedEffect(event) {
        delay(2400)
        onDismiss()
    }
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(32.dp)) {
            Column(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(SparkYellow, SoftCoral, SoftLavender)))
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("✦  ✧  ✦", fontSize = 30.sp, color = Coral)
                AnimatedMascot(
                    memberId = event.memberId,
                    clapping = event.title == "Команда!",
                    modifier = Modifier.size(188.dp)
                )
                Text(event.title, fontSize = 34.sp, fontWeight = FontWeight.Black, color = WarmText)
                Text(
                    event.subtitle,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    color = WarmText.copy(alpha = 0.78f)
                )
                Text("Ты делаешь нашу семью сильнее!", fontSize = 13.sp, color = DeepTeal, fontWeight = FontWeight.Bold)
                TextButton(onClick = onDismiss) { Text("Продолжить", fontSize = 15.sp) }
            }
        }
    }
}


val Cream = Color(0xFFFFF8ED)
val Coral = Color(0xFFFF6B57)
val DeepTeal = Color(0xFF168A78)
val WarmText = Color(0xFF3D302B)
val SparkYellow = Color(0xFFFFCE45)
val SoftCoral = Color(0xFFFFE1D2)
val SoftTeal = Color(0xFFDDF5E9)
val SoftLavender = Color(0xFFEEE4FF)
val SoftPink = Color(0xFFFFE0ED)

private val palette = lightColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    secondary = DeepTeal,
    onSecondary = Color.White,
    tertiary = SparkYellow,
    background = Cream,
    onBackground = WarmText,
    surface = Color.White,
    onSurface = WarmText,
    surfaceVariant = Color(0xFFFFF0DE),
    onSurfaceVariant = Color(0xFF76655C),
    outline = Color(0xFFE4D3C2)
)

@Composable
fun FamilyCircleTheme(fontScale: Float = 1.12f, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * fontScale.coerceIn(0.95f, 1.35f))
    ) {
        MaterialTheme(colorScheme = palette, content = content)
    }
}


private data class MascotPivot(val x: Float, val y: Float)

private fun mascotPivot(memberId: String, part: String): MascotPivot {
    val values = when (memberId) {
        "boom" -> mapOf("arm_l" to (79f to 164f), "arm_r" to (241f to 164f), "leg_l" to (117f to 286f), "leg_r" to (203f to 286f), "ear_l" to (94f to 119f), "ear_r" to (226f to 119f))
        "mima" -> mapOf("arm_l" to (99f to 172f), "arm_r" to (221f to 172f), "leg_l" to (127f to 288f), "leg_r" to (193f to 288f), "ear_l" to (100f to 100f), "ear_r" to (220f to 100f), "tail" to (225f to 242f))
        "pippa" -> mapOf("arm_l" to (105f to 205f), "arm_r" to (215f to 205f), "leg_l" to (135f to 293f), "leg_r" to (185f to 293f), "ear_l" to (99f to 137f), "ear_r" to (221f to 137f), "antenna" to (160f to 108f))
        else -> mapOf("arm_l" to (107f to 183f), "arm_r" to (215f to 183f), "leg_l" to (132f to 291f), "leg_r" to (188f to 291f), "ear_l" to (120f to 118f), "ear_r" to (202f to 120f))
    }
    val point = values[part] ?: when (part) {
        "eye_l" -> (132f to 166f)
        "eye_r" -> (188f to 166f)
        "spark" -> (157f to 247f)
        "bag" -> (210f to 249f)
        else -> (160f to 220f)
    }
    return MascotPivot(point.first, point.second)
}

@Composable
private fun MascotPart(
    memberId: String,
    part: String,
    rotation: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    translationY: Float = 0f
) {
    val context = LocalContext.current
    val resourceId = remember(memberId, part) {
        context.resources.getIdentifier("${memberId}_part_$part", "drawable", context.packageName)
    }
    if (resourceId == 0) return
    val pivot = mascotPivot(memberId, part)
    Image(
        painter = painterResource(resourceId),
        contentDescription = null,
        modifier = Modifier.fillMaxSize().graphicsLayer {
            transformOrigin = TransformOrigin(pivot.x / 320f, pivot.y / 360f)
            rotationZ = rotation
            this.scaleX = scaleX
            this.scaleY = scaleY
            this.translationY = translationY
        }
    )
}

@Composable
fun AnimatedMascot(memberId: String, clapping: Boolean, modifier: Modifier = Modifier) {
    var time by remember(memberId) { mutableStateOf(0f) }
    LaunchedEffect(memberId) {
        val started = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame -> time = (frame - started) / 1_000_000_000f }
        }
    }
    val temperament = when (memberId) {
        "boom" -> 0.72f
        "mima" -> 0.84f
        "pippa" -> 1.28f
        else -> 1.12f
    }
    val phase = time * temperament
    val wave = sin(phase * 7.4f)
    val bounce = abs(sin(phase * 4.1f))
    val jump = if (clapping) -4f * bounce else -17f * bounce
    val armLift = if (clapping) 31f else 57f
    val armWave = if (clapping) wave * 19f else wave * 9f
    val blink = phase % 3.6f < 0.13f
    Box(modifier = modifier) {
        MascotPart(memberId, "shadow", scaleX = 1f + jump / 85f)
        Box(modifier = Modifier.fillMaxSize().graphicsLayer { translationY = jump })
        MascotPart(memberId, "tail", rotation = wave * 7f, translationY = jump)
        MascotPart(memberId, "antenna", rotation = wave * 12f, translationY = jump)
        MascotPart(memberId, "ear_l", rotation = -wave * 8f, translationY = jump)
        MascotPart(memberId, "ear_r", rotation = wave * 8f, translationY = jump)
        MascotPart(memberId, "leg_l", rotation = wave * 4f, translationY = jump * 0.55f)
        MascotPart(memberId, "leg_r", rotation = -wave * 4f, translationY = jump * 0.55f)
        MascotPart(memberId, "arm_l", rotation = armLift + armWave, translationY = jump)
        MascotPart(memberId, "arm_r", rotation = -armLift - armWave, translationY = jump)
        MascotPart(memberId, "body", translationY = jump)
        MascotPart(memberId, "eye_l", scaleY = if (blink) 0.08f else 1.05f, translationY = jump)
        MascotPart(memberId, "eye_r", scaleY = if (blink) 0.08f else 1.05f, translationY = jump)
        MascotPart(memberId, "cheeks", translationY = jump)
        MascotPart(memberId, "nose", translationY = jump)
        MascotPart(memberId, "mouth_excited", scaleX = 1.06f, scaleY = 1.06f, translationY = jump)
        MascotPart(memberId, "spark", rotation = wave * 9f, scaleX = 1f + bounce * 0.18f, scaleY = 1f + bounce * 0.18f, translationY = jump)
        MascotPart(memberId, "bag", rotation = -wave * 7f, translationY = jump)
    }
}
