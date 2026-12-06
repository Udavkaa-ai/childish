package ru.udavkaa.familycircle.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.udavkaa.familycircle.data.Audience
import ru.udavkaa.familycircle.data.FamilyState
import ru.udavkaa.familycircle.data.Member
import ru.udavkaa.familycircle.data.Reward
import ru.udavkaa.familycircle.data.Role
import ru.udavkaa.familycircle.data.TaskStatus
import ru.udavkaa.familycircle.data.Operation
import ru.udavkaa.familycircle.data.OperationType
import androidx.compose.material3.Slider
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun RewardsScreen(
    state: FamilyState,
    member: Member,
    padding: PaddingValues,
    onRedeem: (Reward) -> Unit
) {
    var audience by remember(member.id) {
        mutableStateOf(if (member.role == Role.CHILD) Audience.CHILDREN else Audience.ADULTS)
    }
    val balance = state.balance(member.id)
    LazyColumn(
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = padding.calculateTopPadding() + 10.dp,
            bottom = padding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenHeading("Награды", "Обменяй искры на приятное", balance) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf(Audience.CHILDREN to "Детям", Audience.ADULTS to "Взрослым", Audience.FAMILY to "Семье").forEach { (item, label) ->
                    FilterChip(
                        selected = audience == item,
                        onClick = { audience = item },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
        }
        item {
            AppCard(container = SoftLavender) {
                Column(modifier = Modifier.padding(17.dp)) {
                    Text("БЛИЖАЙШАЯ ЦЕЛЬ", fontSize = 10.sp, color = DeepTeal, fontWeight = FontWeight.Bold)
                    val next = state.rewards
                        .filter { it.audience == audience || it.audience == Audience.FAMILY }
                        .filter { it.cost > balance }
                        .minByOrNull { it.cost }
                    if (next != null) {
                        Text(next.title, fontSize = 19.sp, fontWeight = FontWeight.Black, color = WarmText)
                        Text("Осталось ${next.cost - balance} искр", fontSize = 12.sp, color = WarmText)
                        WarmProgress(balance / next.cost.toFloat(), DeepTeal, Modifier.padding(top = 10.dp))
                    } else {
                        Text("Все награды доступны!", fontSize = 18.sp, fontWeight = FontWeight.Black, color = DeepTeal)
                    }
                }
            }
        }
        items(state.rewards.filter { it.audience == audience || it.audience == Audience.FAMILY }) { reward ->
            AppCard(container = if (balance >= reward.cost) SoftTeal else Color.White) {
                Row(modifier = Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(rewardIcon(reward), fontSize = 32.sp)
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text(reward.title, fontWeight = FontWeight.Black, fontSize = 16.sp, color = WarmText)
                        Text("${reward.cost} искр", fontSize = 12.sp, color = Coral, fontWeight = FontWeight.Bold)
                        if (balance >= reward.cost) Text("Можно получить!", fontSize = 10.sp, color = DeepTeal, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        enabled = balance >= reward.cost,
                        onClick = { onRedeem(reward) },
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp)
                    ) { Text("Обменять", fontSize = 11.sp) }
                }
            }
        }
    }
}

@Composable
fun FamilyScreen(
    state: FamilyState,
    member: Member,
    padding: PaddingValues,
    syncing: Boolean,
    syncStatus: String,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit,
    onSaveYandex: (String, String) -> Unit,
    onSync: () -> Unit,
    initialToken: String,
    initialPath: String,
    initialVideoLinks: Pair<String, String>,
    onSaveVideoLink: (String, String) -> Unit,
    fontScale: Float,
    onFontScale: (Float) -> Unit,
    onCheer: (String, String, String) -> Unit
) {
    var token by remember(initialToken) { mutableStateOf(initialToken) }
    var path by remember(initialPath) { mutableStateOf(initialPath) }
    var familyChoresLink by remember(initialVideoLinks.first) { mutableStateOf(initialVideoLinks.first) }
    var familyTogetherLink by remember(initialVideoLinks.second) { mutableStateOf(initialVideoLinks.second) }
    val pending = state.tasks.filter { state.statusOf(it, LocalDate.now()) == TaskStatus.PENDING }
    LazyColumn(
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = padding.calculateTopPadding() + 10.dp,
            bottom = padding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item { ScreenHeading("Наша семья", "Общие дела и забота", state.balance(member.id)) }
        items(state.members) { item ->
            MemberAchievementCard(state, item, onCheer)
        }
        item { SectionTitle("Живая лента", "Похвали друг друга") }
        item { FamilyActivityFeed(state) }
        item { SectionTitle("На проверке у родителей", if (pending.isEmpty()) "Всё проверено" else "${pending.size} задания") }
        if (pending.isEmpty()) {
            item {
                AppCard(container = SoftTeal) {
                    Text("Все задания проверены. Новые искры появятся после следующих дел.", modifier = Modifier.padding(16.dp), color = DeepTeal, fontSize = 12.sp)
                }
            }
        } else {
            items(pending) { task ->
                val child = state.members.first { it.id == task.memberId }
                AppCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(task.title, fontWeight = FontWeight.Bold, color = WarmText)
                        Text("${child.name} · +${task.reward} искр", fontSize = 11.sp, color = Color(0xFF88776C))
                        if (member.role == Role.PARENT) {
                            Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onApprove(task.id) }) { Text("Подтвердить", fontSize = 11.sp) }
                                OutlinedButton(onClick = { onReject(task.id) }) { Text("Вернуть", fontSize = 11.sp) }
                            }
                        } else {
                            Text("Ожидает подтверждения родителя", fontSize = 11.sp, color = Color(0xFF9A6B37), modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }
        item { SectionTitle("Внешний вид", "Текст крупнее или компактнее") }
        item {
            AppCard(container = SoftLavender) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Размер шрифта · ${(fontScale * 100).toInt()}%", fontWeight = FontWeight.Bold, color = WarmText)
                    Slider(value = fontScale, onValueChange = onFontScale, valueRange = 0.95f..1.35f, steps = 3)
                    Text("Настройка сохраняется на этом устройстве.", fontSize = 11.sp, color = WarmText)
                }
            }
        }
        item { SectionTitle("Синхронизация и резервная копия", "Файл на Яндекс Диске") }
        item {
            AppCard(container = SoftTeal) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Один JSON-файл для всей семьи", fontWeight = FontWeight.Bold, color = DeepTeal)
                    Text("Офлайн-операции объединяются без дублей. Токен остаётся только на этом устройстве и не попадает в общий файл.", fontSize = 11.sp, color = WarmText)
                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        label = { Text("OAuth-токен Яндекс Диска") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = path,
                        onValueChange = { path = it },
                        label = { Text("Путь к family-circle.json") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onSaveYandex(token, path) }) { Text("Сохранить", fontSize = 11.sp) }
                        Button(
                            enabled = !syncing && token.isNotBlank() && path.isNotBlank(),
                            onClick = {
                                onSaveYandex(token, path)
                                onSync()
                            }
                        ) { Text(if (syncing) "Синхронизация…" else "Синхронизировать", fontSize = 11.sp) }
                    }
                    Text(syncStatus, fontSize = 11.sp, color = DeepTeal)
                }
            }
        }
        item { SectionTitle("Видео на Яндекс Диске", "Скачать один раз") }
        item {
            AppCard(container = SoftLavender) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Сложи MP4 в папку media рядом с family-circle.json:", fontWeight = FontWeight.Bold, color = WarmText, fontSize = 12.sp)
                    Text("family-chores.mp4\nfamily-together.mp4\nvivi-homework.mp4", color = DeepTeal, fontSize = 11.sp)
                    Text("С OAuth-токеном приложение найдёт файлы само. Можно вместо этого вставить публичные ссылки на два семейных ролика:", fontSize = 11.sp, color = WarmText)
                    OutlinedTextField(
                        value = familyChoresLink,
                        onValueChange = { familyChoresLink = it },
                        label = { Text("Ссылка: Искры за семейные дела") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = familyTogetherLink,
                        onValueChange = { familyTogetherLink = it },
                        label = { Text("Ссылка: Вместе быстрее") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = {
                        onSaveYandex(token, path)
                        onSaveVideoLink("family-chores", familyChoresLink)
                        onSaveVideoLink("family-together", familyTogetherLink)
                    }, modifier = Modifier.fillMaxWidth()) { Text("Сохранить настройки видео") }
                    Text("После первого скачивания ролик открывается из кэша телефона. Видео Виви уже встроено в приложение.", fontSize = 10.sp, color = WarmText)
                }
            }
        }
    }
}


@Composable
private fun MemberAchievementCard(state: FamilyState, member: Member, onCheer: (String, String, String) -> Unit) {
    var expanded by remember(member.id) { mutableStateOf(false) }
    AppCard {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallMemberAvatar(member.id, modifier = Modifier.size(54.dp))
                Column(modifier = Modifier.weight(1f).padding(start = 9.dp)) {
                    Text(member.name, fontWeight = FontWeight.Black, color = WarmText, fontSize = 16.sp)
                    Text("Уровень ${state.level(member.id)} · ${state.earned(member.id)} искр за всё время", fontSize = 11.sp, color = DeepTeal)
                }
                BalancePill(state.balance(member.id))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "Скрыть заслуги" else "Заслуги и история", color = Coral, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { onCheer("Ты молодец!", "${member.name}, команда гордится тобой!", member.id) }) {
                    Text("👏 Похвалить", color = DeepTeal, fontWeight = FontWeight.Bold)
                }
            }
            if (expanded) {
                val entries = state.operations.filter {
                    it.memberId == member.id && (it.type == OperationType.APPROVE || it.type == OperationType.REDEEM)
                }.sortedByDescending { it.createdAt }.take(6)
                if (entries.isEmpty()) Text("Скоро здесь появятся первые достижения.", fontSize = 12.sp, color = WarmText)
                entries.forEach { operation ->
                    FamilyOperationRow(state, operation, showDate = true)
                }
            }
        }
    }
}

@Composable
private fun FamilyActivityFeed(state: FamilyState) {
    val entries = state.operations.filter {
        it.type == OperationType.APPROVE || it.type == OperationType.REDEEM
    }.sortedByDescending { it.createdAt }.take(12)
    AppCard(container = SoftCoral) {
        Column(modifier = Modifier.padding(15.dp)) {
            if (entries.isEmpty()) {
                Text("Здесь будет видно, кто что сделал и какую награду выбрал. Синхронизируйте устройства, чтобы делиться радостью.", fontSize = 12.sp, color = WarmText)
            }
            entries.forEach { operation -> FamilyOperationRow(state, operation, showDate = true) }
        }
    }
}

@Composable
private fun FamilyOperationRow(state: FamilyState, operation: Operation, showDate: Boolean) {
    val person = state.members.firstOrNull { it.id == operation.memberId } ?: return
    val isRedeem = operation.type == OperationType.REDEEM
    val title = if (isRedeem) {
        state.rewards.firstOrNull { it.id == operation.refId }?.title ?: "Награда"
    } else {
        state.tasks.firstOrNull { it.id == operation.refId }?.title ?: "Достижение"
    }
    Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        SmallMemberAvatar(person.id, Modifier.size(38.dp))
        Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
            Text(if (isRedeem) "${person.name} выбрал награду" else "${person.name} — молодец!", fontSize = 11.sp, color = if (isRedeem) Coral else DeepTeal, fontWeight = FontWeight.Bold)
            Text(title, fontSize = 12.sp, color = WarmText)
            if (showDate) {
                val date = java.time.Instant.ofEpochMilli(operation.createdAt).atZone(java.time.ZoneId.systemDefault())
                Text(date.format(DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale("ru"))), fontSize = 9.sp, color = WarmText.copy(alpha = 0.65f))
            }
        }
        Text(if (isRedeem) "−${operation.amount} ✦" else "+${operation.amount} ✦", fontSize = 11.sp, color = if (isRedeem) Coral else DeepTeal, fontWeight = FontWeight.Black)
    }
}


private fun rewardIcon(reward: Reward): String = when {
    reward.id.contains("game") -> "🎮"
    reward.id.contains("movie") || reward.id.contains("cartoon") -> "🎬"
    reward.id.contains("book") -> "📚"
    reward.id.contains("ice-cream") -> "🍦"
    reward.id.contains("park") || reward.id.contains("walk") -> "🌳"
    reward.id.contains("craft") -> "🎨"
    reward.id.contains("coffee") -> "☕"
    reward.id.contains("quiet") || reward.id.contains("hobby") -> "🌿"
    reward.id.contains("sleep") -> "😴"
    reward.id.contains("pizza") -> "🍕"
    reward.id.contains("picnic") -> "🧺"
    reward.id.contains("photo") -> "📸"
    reward.id.contains("friend") -> "🧑‍🤝‍🧑"
    reward.audience == Audience.FAMILY -> "🏡"
    else -> "🎁"
}
