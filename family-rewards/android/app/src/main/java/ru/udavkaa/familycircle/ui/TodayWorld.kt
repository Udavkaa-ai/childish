package ru.udavkaa.familycircle.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import ru.udavkaa.familycircle.data.Episode
import ru.udavkaa.familycircle.data.FamilyState
import ru.udavkaa.familycircle.data.FamilyTask
import ru.udavkaa.familycircle.data.Member
import ru.udavkaa.familycircle.data.MediaCatalog
import ru.udavkaa.familycircle.data.VideoSpec
import ru.udavkaa.familycircle.data.TaskStatus
import ru.udavkaa.familycircle.data.TaskTemplates

@Composable
fun TodayScreen(
    state: FamilyState,
    member: Member,
    padding: PaddingValues,
    onComplete: (String) -> Unit,
    onSelectMember: (Member) -> Unit,
    onAddTask: () -> Unit,
    onShowPicker: () -> Unit,
    onAddTemplate: (FamilyTask) -> Unit,
    onPlayVideo: (VideoSpec) -> Unit
) {
    val earned = state.earned(member.id)
    val level = state.level(member.id)
    val levelProgress = (earned % 100) / 100f
    val memberVideo = MediaCatalog.forMember(member.id)
    var showTemplates by remember(member.id) { mutableStateOf(false) }
    LazyColumn(
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = padding.calculateTopPadding() + 10.dp,
            bottom = padding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ScreenHeading("Моё приключение", "Привет, ${member.name}!", state.balance(member.id)) }
        item {
            TextButton(onClick = onShowPicker) {
                Text("Я: ${member.name} · сменить профиль", color = Coral, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(218.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(SoftCoral)
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.TopStart)) {
                    Text("УРОВЕНЬ $level", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    Text(member.name, fontSize = 27.sp, fontWeight = FontWeight.Black, color = WarmText)
                    Text("Искрик Домландии", fontSize = 12.sp, color = Color(0xFF8A6E60))
                    Text("Серия поддержки: каждый день важен", fontSize = 11.sp, color = DeepTeal, modifier = Modifier.padding(top = 10.dp))
                }
                MemberAvatar(member.id, modifier = Modifier
                    .size(172.dp)
                    .align(Alignment.BottomEnd))
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)) {
                    Text("До уровня ${level + 1}: ${100 - earned % 100} опыта", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = WarmText)
                    WarmProgress(levelProgress, modifier = Modifier.padding(top = 7.dp))
                }
            }
        }
        item {
            VideoCelebrationCard(memberVideo, memberVideo.localResource != null) {
                onPlayVideo(memberVideo)
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                state.members.forEach { item ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MemberAvatar(item.id, modifier = Modifier.size(46.dp))
                        Text(item.name, fontSize = 9.sp, color = WarmText)
                        Text("${state.balance(item.id)} ✦", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DeepTeal)
                    }
                }
            }
        }
        item { SectionTitle("Задания дня", "${state.tasks.count { it.memberId == member.id && state.statusOf(it.id) == TaskStatus.APPROVED }} / ${state.tasks.count { it.memberId == member.id }}") }
        items(state.tasks.filter { it.memberId == member.id }) { task ->
            TaskRow(task, state.statusOf(task.id), onComplete)
        }
        item {
            OutlinedButton(onClick = onAddTask, modifier = Modifier.fillMaxWidth()) {
                Text("＋  Новое задание")
            }
        }
        item {
            AppCard(container = Color.White) {
                Column(modifier = Modifier.padding(13.dp)) {
                    TextButton(onClick = { showTemplates = !showTemplates }) {
                        Text(if (showTemplates) "Скрыть шаблоны" else "Шаблоны заданий (${TaskTemplates.forMember(member.id).size})", color = Coral, fontWeight = FontWeight.Bold)
                    }
                    if (showTemplates) {
                        TaskTemplates.forMember(member.id).forEach { template ->
                            Row(modifier = Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(template.title, fontSize = 12.sp, color = WarmText)
                                    Text("${categoryLabel(template.category)} · +${template.reward} ✦", fontSize = 10.sp, color = DeepTeal)
                                }
                                TextButton(onClick = { onAddTemplate(template) }) { Text("＋", fontSize = 20.sp, color = Coral) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskRow(task: FamilyTask, status: TaskStatus, onComplete: (String) -> Unit) {
    AppCard(container = Color.White) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(43.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoftTeal),
                contentAlignment = Alignment.Center
            ) { Text(categoryIcon(task.category), fontSize = 20.sp) }
            Column(modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp)) {
                Text(categoryLabel(task.category).uppercase(), fontSize = 9.sp, color = Coral, fontWeight = FontWeight.Bold)
                Text(task.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WarmText)
                Text("+${task.reward} ✦", fontSize = 11.sp, color = DeepTeal, fontWeight = FontWeight.Bold)
            }
            when (status) {
                TaskStatus.NOT_STARTED -> Button(
                    onClick = { onComplete(task.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepTeal),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                ) { Text("Готово", fontSize = 11.sp) }
                TaskStatus.PENDING -> Text("На проверке", fontSize = 10.sp, color = Color(0xFF9A6B37))
                TaskStatus.APPROVED -> Text("✓", fontSize = 25.sp, color = DeepTeal, fontWeight = FontWeight.Black)
                TaskStatus.REJECTED -> Text("В работе", fontSize = 10.sp, color = Coral)
            }
        }
    }
}

@Composable
fun WorldScreen(state: FamilyState, member: Member, padding: PaddingValues, onPlayVideo: (VideoSpec) -> Unit) {
    val total = state.totalEarned()
    val progress = total / 800f
    LazyColumn(
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = padding.calculateTopPadding() + 10.dp,
            bottom = padding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ScreenHeading("Домландия", "Карманный мир Искриков", state.balance(member.id)) }
        item {
            AppCard(container = DeepTeal) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("ОБЩЕЕ ПРИКЛЮЧЕНИЕ", color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
                    Text("Зажечь тёплый очаг", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("Личные дела складываются в общую победу", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, modifier = Modifier.padding(bottom = 14.dp))
                    WarmProgress(progress, SparkYellow)
                    Text("$total из 800 искр · ${(progress * 100).toInt()}%", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(top = 7.dp))
                }
            }
        }
        item { LocationCard("📚", "Библиотечные холмы", if (total >= 100) "Открыто · первые находки" else "Откроется на 100 ✦", total >= 100) }
        item { LocationCard("🌋", "Кухонный вулкан", if (total >= 300) "Текущая глава" else "Откроется на 300 ✦", total >= 300) }
        item { LocationCard("☁️", "Прачечные облака", if (total >= 800) "Локация пройдена" else "Откроется на 800 ✦", total >= 800) }
        item { SectionTitle("Семейные истории", "Яндекс Диск · кэш") }
        items(MediaCatalog.familyVideos) { video ->
            VideoCelebrationCard(video, false) { onPlayVideo(video) }
        }
    }
}

@Composable
private fun LocationCard(icon: String, title: String, status: String, unlocked: Boolean) {
    AppCard(container = if (unlocked) SoftTeal else Color(0xFFF0ECE7)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 30.sp)
            Column(modifier = Modifier.padding(start = 13.dp)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = WarmText)
                Text(status, fontSize = 11.sp, color = if (unlocked) DeepTeal else Color(0xFF887B72))
            }
        }
    }
}

@Composable
private fun EpisodeCard(episode: Episode) {
    AppCard(container = Color(0xFF3F354C)) {
        Column(modifier = Modifier.padding(15.dp)) {
            Text("ВИДЕО · СЕМЕЙНАЯ ИСТОРИЯ", color = SparkYellow, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(episode.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
            if (!episode.videoUrl.isNullOrBlank()) {
                VideoPlayer(episode.videoUrl, modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .padding(top = 10.dp))
                Text("MP4 / H.264 · 16:9 · ${episode.durationSec} с", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(Color.White.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("▶", color = SparkYellow, fontSize = 30.sp)
                        Text("Место для OpenArt-ролика · ${episode.durationSec} с", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                        Text("1280 × 720 · 24 fps", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoPlayer(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
        }
    }
    DisposableEffect(url) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { ctx -> PlayerView(ctx).also { it.player = player } },
        modifier = modifier.clip(RoundedCornerShape(16.dp))
    )
}
