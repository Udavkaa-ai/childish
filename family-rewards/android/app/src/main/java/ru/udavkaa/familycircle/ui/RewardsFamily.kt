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
            AppCard {
                Row(modifier = Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(reward.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = WarmText)
                        Text("${reward.cost} искр", fontSize = 11.sp, color = Coral, fontWeight = FontWeight.Bold)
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
    onSaveVideoLink: (String, String) -> Unit
) {
    var token by remember(initialToken) { mutableStateOf(initialToken) }
    var path by remember(initialPath) { mutableStateOf(initialPath) }
    var familyChoresLink by remember(initialVideoLinks.first) { mutableStateOf(initialVideoLinks.first) }
    var familyTogetherLink by remember(initialVideoLinks.second) { mutableStateOf(initialVideoLinks.second) }
    val pending = state.tasks.filter { state.statusOf(it.id) == TaskStatus.PENDING }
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
            AppCard {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    MemberAvatar(item.id, modifier = Modifier.size(48.dp))
                    Column(modifier = Modifier
                        .weight(1f)
                        .padding(start = 11.dp)) {
                        Text(item.name, fontWeight = FontWeight.Bold, color = WarmText)
                        Text("Уровень ${state.level(item.id)} · заработано ${state.earned(item.id)} искр", fontSize = 11.sp, color = Color(0xFF857269))
                    }
                    BalancePill(state.balance(item.id))
                }
            }
        }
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
        item { SectionTitle("Синхронизация", "Файл на Яндекс Диске") }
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
