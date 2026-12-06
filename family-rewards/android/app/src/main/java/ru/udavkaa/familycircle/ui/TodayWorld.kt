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
import ru.udavkaa.familycircle.data.OperationType
import ru.udavkaa.familycircle.data.Recurrence
import ru.udavkaa.familycircle.data.toLocalDate
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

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
    onPlayVideo: (VideoSpec) -> Unit,
    onUpdateSchedule: (String, Recurrence, List<Int>, Int) -> Unit
) {
    val earned = state.earned(member.id)
    val level = state.level(member.id)
    val levelProgress = (earned % 100) / 100f
    val memberVideo = MediaCatalog.forMember(member.id)
    val today = LocalDate.now()
    val todayTasks = state.tasksFor(member.id, today)
    var showTemplates by remember(member.id) { mutableStateOf(false) }
    var showSchedule by remember(member.id) { mutableStateOf(false) }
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
        item { WeeklyStatsCard(state, member.id, today) }
        item { AchievementHistory(state, member.id, today) }
        item { SectionTitle("Задания дня", "${todayTasks.count { state.statusOf(it, today) == TaskStatus.APPROVED }} / ${todayTasks.size}") }
        items(todayTasks) { task ->
            TaskRow(task, state.statusOf(task, today), onComplete)
        }
        item {
            OutlinedButton(onClick = onAddTask, modifier = Modifier.fillMaxWidth()) {
                Text("＋  Новое задание")
            }
        }
        item {
            AppCard(container = SoftTeal) {
                Column(modifier = Modifier.padding(14.dp)) {
                    TextButton(onClick = { showSchedule = !showSchedule }) {
                        Text(if (showSchedule) "Скрыть расписание" else "📅  Настроить расписание", color = DeepTeal, fontWeight = FontWeight.Bold)
                    }
                    if (showSchedule) {
                        state.tasks.filter { it.memberId == member.id }.forEach { task ->
                            ScheduleEditor(task, onUpdateSchedule)
                        }
                    }
                }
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
private fun WeeklyStatsCard(state: FamilyState, memberId: String, today: LocalDate) {
    val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val values = days.map { state.earnedOn(memberId, it) }
    val maximum = maxOf(values.maxOrNull() ?: 0, 20)
    AppCard(container = SoftLavender) {
        Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle("Моя неделя", "${values.sum()} ✦ за 7 дней")
            Text("${days.count { state.completedOn(memberId, it) > 0 }} дня с достижениями · каждый шаг считается", fontSize = 12.sp, color = WarmText)
            Row(modifier = Modifier.fillMaxWidth().height(96.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                days.forEachIndexed { index, day ->
                    val value = values[index]
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.weight(1f)) {
                        Text(if (value > 0) "$value" else "", fontSize = 9.sp, color = DeepTeal, fontWeight = FontWeight.Bold)
                        Box(modifier = Modifier.padding(vertical = 3.dp).width(24.dp).height(62.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.65f))) {
                            Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height((8 + 52 * value / maximum).dp).background(if (index == 6) Coral else DeepTeal))
                        }
                        Text(day.format(DateTimeFormatter.ofPattern("EE", Locale("ru"))).take(2), fontSize = 10.sp, color = WarmText)
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementHistory(state: FamilyState, memberId: String, today: LocalDate) {
    var expanded by remember(memberId) { mutableStateOf(false) }
    AppCard {
        Column(modifier = Modifier.padding(15.dp)) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Скрыть историю" else "🏆  Мои заслуги по дням", color = Coral, fontWeight = FontWeight.Bold)
            }
            if (expanded) {
                val dates = (0..13).map { today.minusDays(it.toLong()) }
                var hasEntries = false
                dates.forEach { date ->
                    val entries = state.operations.filter {
                        it.memberId == memberId && it.createdAt.toLocalDate() == date &&
                            (it.type == OperationType.APPROVE || it.type == OperationType.REDEEM)
                    }.sortedByDescending { it.createdAt }
                    if (entries.isNotEmpty()) {
                        hasEntries = true
                        Text(date.format(DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))), fontWeight = FontWeight.Black, color = DeepTeal, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                        entries.forEach { operation ->
                            val title = if (operation.type == OperationType.REDEEM) {
                                "Награда: " + (state.rewards.firstOrNull { it.id == operation.refId }?.title ?: "покупка")
                            } else {
                                state.tasks.firstOrNull { it.id == operation.refId }?.title ?: "Достижение"
                            }
                            Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                SmallMemberAvatar(memberId, Modifier.size(34.dp))
                                Text(title, modifier = Modifier.weight(1f).padding(horizontal = 8.dp), fontSize = 12.sp, color = WarmText)
                                Text(if (operation.type == OperationType.REDEEM) "−${operation.amount} ✦" else "+${operation.amount} ✦", fontSize = 11.sp, color = if (operation.type == OperationType.REDEEM) Coral else DeepTeal, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                if (!hasEntries) Text("Первые достижения появятся здесь после выполнения заданий.", fontSize = 12.sp, color = WarmText)
            }
        }
    }
}

@Composable
private fun ScheduleEditor(task: FamilyTask, onSave: (String, Recurrence, List<Int>, Int) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 10.dp)) {
        Text(task.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmText)
        Text(when (task.recurrence) {
            Recurrence.ONCE -> "Один раз"
            Recurrence.DAILY -> "Каждый день"
            Recurrence.WEEKLY -> "Выбранные дни недели"
            Recurrence.MONTHLY -> "${task.monthDay}-е число каждого месяца"
        }, fontSize = 11.sp, color = DeepTeal)
        val choices = listOf(Recurrence.ONCE to "Раз", Recurrence.DAILY to "День", Recurrence.WEEKLY to "Неделя", Recurrence.MONTHLY to "Месяц")
        choices.chunked(2).forEach { rowChoices ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                rowChoices.forEach { (type, label) ->
                    FilterChip(selected = task.recurrence == type, onClick = { onSave(task.id, type, task.weekDays, task.monthDay) }, label = { Text(label, fontSize = 10.sp) })
                }
            }
        }
        if (task.recurrence == Recurrence.WEEKLY) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                listOf(1 to "П", 2 to "В", 3 to "С", 4 to "Ч", 5 to "П", 6 to "С", 7 to "В").forEach { (day, label) ->
                    FilterChip(selected = day in task.weekDays, onClick = {
                        val updated = if (day in task.weekDays) task.weekDays - day else task.weekDays + day
                        if (updated.isNotEmpty()) onSave(task.id, task.recurrence, updated.sorted(), task.monthDay)
                    }, label = { Text(label, fontSize = 9.sp) })
                }
            }
        }
        if (task.recurrence == Recurrence.MONTHLY) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { onSave(task.id, task.recurrence, task.weekDays, (task.monthDay - 1).coerceAtLeast(1)) }) { Text("−") }
                    Text("${task.monthDay} число", fontWeight = FontWeight.Bold, color = WarmText)
                    TextButton(onClick = { onSave(task.id, task.recurrence, task.weekDays, (task.monthDay + 1).coerceAtMost(28)) }) { Text("＋") }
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
