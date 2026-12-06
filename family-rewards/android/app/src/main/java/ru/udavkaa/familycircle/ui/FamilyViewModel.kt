package ru.udavkaa.familycircle.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import ru.udavkaa.familycircle.data.Category
import ru.udavkaa.familycircle.data.FamilyRepository
import ru.udavkaa.familycircle.data.FamilyTask
import ru.udavkaa.familycircle.data.Member
import ru.udavkaa.familycircle.data.MediaCatalog
import ru.udavkaa.familycircle.data.VideoSpec
import ru.udavkaa.familycircle.data.Reward
import ru.udavkaa.familycircle.data.Role
import ru.udavkaa.familycircle.data.Recurrence

class FamilyViewModel(private val repository: FamilyRepository) : ViewModel() {
    val state = repository.state
    val syncStatus = repository.syncStatus
    val activeMemberId = MutableStateFlow(repository.activeMemberId)
    val profileChosen = MutableStateFlow(repository.hasChosenProfile)
    val activeTab = MutableStateFlow(AppTab.TODAY)
    val showAddTask = MutableStateFlow(false)
    val syncing = MutableStateFlow(false)
    val message = MutableStateFlow<String?>(null)
    val playingVideo = MutableStateFlow<VideoSpec?>(null)
    val fontScale = MutableStateFlow(repository.fontScale)
    val celebration = MutableStateFlow<CelebrationEvent?>(null)

    fun setFontScale(value: Float) {
        repository.fontScale = value
        fontScale.value = repository.fontScale
    }

    fun celebrate(title: String, subtitle: String, memberId: String) {
        celebration.value = CelebrationEvent(title, subtitle, memberId)
    }

    fun dismissCelebration() { celebration.value = null }

    fun updateSchedule(taskId: String, recurrence: Recurrence, weekDays: List<Int>, monthDay: Int) {
        repository.updateSchedule(taskId, recurrence, weekDays, monthDay)
        message.value = "Расписание сохранено"
    }

    fun playVideo(spec: VideoSpec) { playingVideo.value = spec }
    fun closeVideo() { playingVideo.value = null }
    fun videoLink(videoId: String): String = repository.videoLink(videoId)

    fun saveVideoLink(videoId: String, link: String) {
        repository.saveVideoLink(videoId, link)
        message.value = "Ссылка на видео сохранена"
    }

    suspend fun resolveVideo(spec: VideoSpec): String = repository.videos.resolve(
        spec = spec,
        publicLink = repository.videoLink(spec.id),
        token = repository.yandexToken,
        familyPath = repository.yandexPath
    )

    fun selectMember(member: Member) {
        repository.activeMemberId = member.id
        activeMemberId.value = member.id
        activeTab.value = AppTab.TODAY
    }

    fun confirmProfile() {
        repository.hasChosenProfile = true
        profileChosen.value = true
    }

    fun showProfilePicker() {
        repository.hasChosenProfile = false
        profileChosen.value = false
    }

    fun selectTab(tab: AppTab) {
        activeTab.value = tab
    }

    fun completeTask(taskId: String) {
        runCatching {
            val task = state.value.tasks.first { it.id == taskId }
            repository.completeTask(task)
        }.onSuccess {
            val child = state.value.members.first { it.id == activeMemberId.value }.role == Role.CHILD
            message.value = if (child) "Задание отправлено родителям на проверку" else "Искры начислены!"
            celebration.value = CelebrationEvent(
                title = if (child) "Молодец!" else "Ура!",
                subtitle = if (child) "Дело сделано — родители скоро его увидят" else "Искры уже в твоей копилке",
                memberId = activeMemberId.value
            )
        }.onFailure { message.value = it.message }
    }

    fun approveTask(taskId: String) {
        runCatching { repository.approveTask(taskId) }
            .onSuccess {
                message.value = "Выполнение подтверждено, искры начислены"
                val childId = state.value.tasks.first { it.id == taskId }.memberId
                celebration.value = CelebrationEvent("Команда!", "Ты поддержал достижение близкого", childId)
            }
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
            .onSuccess {
                message.value = "Награда получена: ${reward.title}"
                celebration.value = CelebrationEvent("Заслужил!", reward.title, member.id)
            }
            .onFailure { message.value = it.message }
    }

    fun addTask(title: String, category: Category, rewardText: String) {
        runCatching { repository.addTask(title, category, rewardText.toInt(), activeMemberId.value) }
            .onSuccess {
                showAddTask.value = false
                message.value = "Задание добавлено"
            }.onFailure { message.value = it.message }
    }

    fun addTaskFromTemplate(template: FamilyTask) {
        runCatching { repository.addTaskFromTemplate(template) }
            .onSuccess { message.value = "Шаблон добавлен в задания дня" }
            .onFailure { message.value = it.message }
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
