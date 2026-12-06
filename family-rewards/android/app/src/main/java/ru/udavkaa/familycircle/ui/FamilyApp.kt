package ru.udavkaa.familycircle.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import ru.udavkaa.familycircle.data.Category
import ru.udavkaa.familycircle.data.Role
import ru.udavkaa.familycircle.data.VideoSpec
import ru.udavkaa.familycircle.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.NavigationBarItemDefaults

@Composable
fun FamilyApp(model: FamilyViewModel) {
    val state by model.state.collectAsState()
    val activeMemberId by model.activeMemberId.collectAsState()
    val activeTab by model.activeTab.collectAsState()
    val profileChosen by model.profileChosen.collectAsState()
    val showAddTask by model.showAddTask.collectAsState()
    val syncing by model.syncing.collectAsState()
    val syncStatus by model.syncStatus.collectAsState()
    val message by model.message.collectAsState()
    val playingVideo: VideoSpec? by model.playingVideo.collectAsState()
    val celebration by model.celebration.collectAsState()
    val member = state.members.first { it.id == activeMemberId }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it, duration = SnackbarDuration.Short)
            model.clearMessage()
        }
    }

    if (!profileChosen) {
        ProfilePickerScreen(state, activeMemberId) { selected ->
            model.selectMember(selected)
            model.confirmProfile()
        }
    } else {
        Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                AppTab.entries.forEach { tab ->
                    val label = when (tab) {
                        AppTab.TODAY -> "Сегодня"
                        AppTab.WORLD -> "Домландия"
                        AppTab.REWARDS -> "Награды"
                        AppTab.FAMILY -> "Семья"
                    }
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { model.selectTab(tab) },
                        icon = {
                            Icon(
                                painter = painterResource(navIconResource(tab)),
                                contentDescription = label,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(if (activeTab == tab) 43.dp else 36.dp)
                            )
                        },
                        label = { Text(label, fontSize = 11.sp, fontWeight = if (activeTab == tab) FontWeight.Black else FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Unspecified,
                            unselectedIconColor = Color.Unspecified,
                            selectedTextColor = DeepTeal,
                            unselectedTextColor = WarmText.copy(alpha = 0.65f),
                            indicatorColor = SoftLavender
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (activeTab) {
            AppTab.TODAY -> TodayScreen(
                state = state,
                member = member,
                padding = padding,
                onComplete = model::completeTask,
                onSelectMember = model::selectMember,
                onAddTask = { model.showAddTask.value = true },
                onShowPicker = model::showProfilePicker,
                onAddTemplate = model::addTaskFromTemplate,
                onPlayVideo = model::playVideo,
                onUpdateSchedule = model::updateSchedule
            )
            AppTab.WORLD -> WorldScreen(
                state = state,
                member = member,
                padding = padding,
                onPlayVideo = model::playVideo
            )
            AppTab.REWARDS -> RewardsScreen(
                state = state,
                member = member,
                padding = padding,
                onRedeem = model::redeem
            )
            AppTab.FAMILY -> FamilyScreen(
                state = state,
                member = member,
                padding = padding,
                syncing = syncing,
                syncStatus = syncStatus,
                onApprove = model::approveTask,
                onReject = model::rejectTask,
                onSaveYandex = model::saveYandexSettings,
                onSync = model::synchronize,
                initialToken = model.yandexToken(),
                initialPath = model.yandexPath(),
                initialVideoLinks = model.videoLink("family-chores") to model.videoLink("family-together"),
                onSaveVideoLink = model::saveVideoLink,
                fontScale = model.fontScale.value,
                onFontScale = model::setFontScale,
                onCheer = model::celebrate
            )
        }
    }
}

    if (showAddTask) {
        AddTaskDialog(
            role = member.role,
            onDismiss = { model.showAddTask.value = false },
            onConfirm = model::addTask
        )
    }
    playingVideo?.let { spec: VideoSpec ->
        VideoDialog(spec = spec, resolve = { video: VideoSpec -> model.resolveVideo(video) }, onDismiss = model::closeVideo)
    }
    celebration?.let { event ->
        CelebrationOverlay(event = event, onDismiss = model::dismissCelebration)
    }
}

private fun navIconResource(tab: AppTab): Int = when (tab) {
    AppTab.TODAY -> R.drawable.nav_today
    AppTab.WORLD -> R.drawable.nav_world
    AppTab.REWARDS -> R.drawable.nav_rewards
    AppTab.FAMILY -> R.drawable.nav_family
}

@Composable
private fun AddTaskDialog(
    role: Role,
    onDismiss: () -> Unit,
    onConfirm: (String, Category, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var reward by remember { mutableStateOf("10") }
    var category by remember { mutableStateOf(if (role == Role.CHILD) Category.STUDY else Category.HOME) }
    var categoryExpanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новое задание") },
        text = {
            androidx.compose.foundation.layout.Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Что нужно сделать?") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = reward,
                    onValueChange = { reward = it.filter(Char::isDigit).take(3) },
                    label = { Text("Искр за выполнение") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedButton(onClick = { categoryExpanded = true }) {
                    Text("Категория: ${categoryLabel(category)}")
                }
                DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                    Category.entries.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(categoryLabel(item)) },
                            onClick = {
                                category = item
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(title, category, reward) }) { Text("Добавить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

fun categoryLabel(category: Category): String = when (category) {
    Category.HOME -> "Дом"
    Category.STUDY -> "Учёба"
    Category.CARE -> "Забота"
}

fun categoryIcon(category: Category): String = when (category) {
    Category.HOME -> "🧹"
    Category.STUDY -> "📚"
    Category.CARE -> "🤝"
}
