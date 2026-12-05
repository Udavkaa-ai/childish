package ru.udavkaa.familycircle.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.foundation.text.KeyboardOptions
import ru.udavkaa.familycircle.data.Category
import ru.udavkaa.familycircle.data.Role

@Composable
fun FamilyApp(model: FamilyViewModel) {
    val state by model.state.collectAsState()
    val activeMemberId by model.activeMemberId.collectAsState()
    val activeTab by model.activeTab.collectAsState()
    val showAddTask by model.showAddTask.collectAsState()
    val syncing by model.syncing.collectAsState()
    val syncStatus by model.syncStatus.collectAsState()
    val message by model.message.collectAsState()
    val member = state.members.first { it.id == activeMemberId }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it, duration = SnackbarDuration.Short)
            model.clearMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    val (label, icon) = when (tab) {
                        AppTab.TODAY -> "Сегодня" to "⌂"
                        AppTab.WORLD -> "Домландия" to "⌖"
                        AppTab.REWARDS -> "Награды" to "🎁"
                        AppTab.FAMILY -> "Семья" to "♧"
                    }
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { model.selectTab(tab) },
                        icon = { Text(icon) },
                        label = { Text(label) }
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
                onAddTask = { model.showAddTask.value = true }
            )
            AppTab.WORLD -> WorldScreen(
                state = state,
                member = member,
                padding = padding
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
                initialPath = model.yandexPath()
            )
        }
    }

    if (showAddTask) {
        AddTaskDialog(
            role = member.role,
            onDismiss = { model.showAddTask.value = false },
            onConfirm = model::addTask
        )
    }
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
