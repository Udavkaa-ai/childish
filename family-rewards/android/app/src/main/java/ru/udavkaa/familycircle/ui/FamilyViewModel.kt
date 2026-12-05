package ru.udavkaa.familycircle.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import ru.udavkaa.familycircle.data.Category
import ru.udavkaa.familycircle.data.FamilyRepository
import ru.udavkaa.familycircle.data.FamilyState
import ru.udavkaa.familycircle.data.Member
import ru.udavkaa.familycircle.data.Reward

class FamilyViewModel(private val repository: FamilyRepository) : ViewModel() {
    val state = repository.state
    val syncStatus = repository.syncStatus
    val activeMemberId = MutableStateFlow("vivi")
    val activeTab = MutableStateFlow(AppTab.TODAY)
    val showAddTask = MutableStateFlow(false)
    val syncing = MutableStateFlow(false)
    val message = MutableStateFlow<String?>(null)

    fun selectMember(member: Member) {
        activeMemberId.value = member.id
        activeTab.value = AppTab.TODAY
    }

    fun selectTab(tab: AppTab) {
        activeTab.value = tab
    }

    fun completeTask(taskId: String) {
        runCatching {
            val task = state.value.tasks.first { it.id == taskId }
            repository.completeTask(task)
        }.onSuccess {
            message.value = if (state.value.members.first { it.id == activeMemberId.value }.role == ru.udavkaa.familycircle.data.Role.CHILD) {
                "Задание отправлено родителям на проверку"
            } else {
                "Искры начислены!"
            }
        }.onFailure { message.value = it.message }
    }

    fun approveTask(taskId: String) {
        runCatching { repository.approveTask(taskId) }
            .onSuccess { message.value = "Выполнение подтверждено, искры начислены" }
            .onFailure { message.value = it.message }
    }

    fun rejectTask(taskId: String) {
        runCatching { repository.rejectTask(taskId) }
            .onSuccess { message.value = "Задание возвращено в работу" }
            .onFailure { message.value = it.message }
    }

    fun redeem(reward: Reward) {
        val member = state.value.members.first { it.id == activeMemberId.value }
        runCatching { repository.redeemReward(reward, member) }
            .onSuccess { message.value = "Награда получена: ${reward.title}" }
            .onFailure { message.value = it.message }
    }

    fun addTask(title: String, category: Category, rewardText: String) {
        runCatching { repository.addTask(title, category, rewardText.toInt(), activeMemberId.value) }
            .onSuccess {
                showAddTask.value = false
                message.value = "Задание добавлено"
            }.onFailure { message.value = it.message }
    }

    fun synchronize() {
        viewModelScope.launch {
            syncing.value = true
            repository.synchronize()
            syncing.value = false
        }
    }

    fun saveYandexSettings(token: String, path: String) {
        repository.yandexToken = token
        repository.yandexPath = path
        message.value = "Настройки Яндекс Диска сохранены на этом устройстве"
    }

    fun yandexToken(): String = repository.yandexToken
    fun yandexPath(): String = repository.yandexPath
    fun clearMessage() { message.value = null }
}

enum class AppTab { TODAY, WORLD, REWARDS, FAMILY }

class FamilyViewModelFactory(private val repository: FamilyRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(FamilyViewModel::class.java))
        return FamilyViewModel(repository) as T
    }
}
