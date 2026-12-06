package ru.udavkaa.familycircle.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class FamilyRepository(private val context: Context) {
    private val disk = context.getSharedPreferences("family_secrets", Context.MODE_PRIVATE)
    private val diskClient = YandexDiskClient()
    val videos = VideoRepository(context)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<FamilyState> = _state
    val syncStatus = MutableStateFlow("Синхронизация ещё не выполнялась")

    var activeMemberId: String
        get() = disk.getString("active_member", "vivi") ?: "vivi"
        set(value) {
            disk.edit().putString("active_member", value).apply()
        }

    var hasChosenProfile: Boolean
        get() = disk.getBoolean("has_chosen_profile", false)
        set(value) {
            disk.edit().putBoolean("has_chosen_profile", value).apply()
        }

    var yandexToken: String
        get() = disk.getString("yandex_token", "").orEmpty()
        set(value) {
            disk.edit().putString("yandex_token", value.trim()).apply()
        }

    var yandexPath: String
        get() = disk.getString("yandex_path", DEFAULT_REMOTE_PATH).orEmpty()
        set(value) {
            disk.edit().putString("yandex_path", value.trim()).apply()
        }

    var fontScale: Float
        get() = disk.getFloat("font_scale", 1.12f)
        set(value) {
            disk.edit().putFloat("font_scale", value.coerceIn(0.95f, 1.35f)).apply()
        }

    fun videoLink(videoId: String): String = disk.getString("video_link_$videoId", "").orEmpty()

    fun saveVideoLink(videoId: String, link: String) {
        disk.edit().putString("video_link_$videoId", link.trim()).apply()
    }

    fun completeTask(task: FamilyTask, now: Long = System.currentTimeMillis()) {
        val member = _state.value.members.first { it.id == task.memberId }
        val status = _state.value.statusOf(task, java.time.Instant.ofEpochMilli(now).atZone(java.time.ZoneId.systemDefault()).toLocalDate())
        require(status == TaskStatus.NOT_STARTED || status == TaskStatus.REJECTED) { "Задание уже выполнено или ждёт проверки" }
        val operation = Operation(
            id = FamilyState.operationId(),
            type = if (member.role == Role.CHILD) OperationType.SUBMIT else OperationType.APPROVE,
            memberId = member.id,
            refId = task.id,
            amount = task.reward,
            createdAt = now
        )
        update(_state.value.withOperation(operation, now))
    }

    fun approveTask(taskId: String, now: Long = System.currentTimeMillis()) {
        val state = _state.value
        val task = state.tasks.first { it.id == taskId }
        require(state.statusOf(taskId) == TaskStatus.PENDING) { "Задание не ждёт подтверждения" }
        val member = state.members.first { it.id == task.memberId }
        update(state.withOperation(Operation(
            id = FamilyState.operationId(),
            type = OperationType.APPROVE,
            memberId = member.id,
            refId = taskId,
            amount = task.reward,
            createdAt = now
        ), now))
    }

    fun rejectTask(taskId: String, now: Long = System.currentTimeMillis()) {
        val state = _state.value
        val task = state.tasks.first { it.id == taskId }
        require(state.statusOf(taskId) == TaskStatus.PENDING) { "Задание не ждёт подтверждения" }
        update(state.withOperation(Operation(
            id = FamilyState.operationId(),
            type = OperationType.REJECT,
            memberId = task.memberId,
            refId = taskId,
            amount = 0,
            createdAt = now
        ), now))
    }

    fun redeemReward(reward: Reward, member: Member, now: Long = System.currentTimeMillis()) {
        val state = _state.value
        require(state.balance(member.id) >= reward.cost) { "Недостаточно искр" }
        require(reward.audience == Audience.FAMILY ||
            (member.role == Role.CHILD && reward.audience == Audience.CHILDREN) ||
            (member.role == Role.PARENT && reward.audience == Audience.ADULTS)) {
            "Эта награда предназначена для другой группы"
        }
        update(state.withOperation(Operation(
            id = FamilyState.operationId(),
            type = OperationType.REDEEM,
            memberId = member.id,
            refId = reward.id,
            amount = reward.cost,
            createdAt = now
        ), now))
    }

    fun addTask(title: String, category: Category, reward: Int, memberId: String): FamilyTask {
        require(title.isNotBlank()) { "Введите название задания" }
        require(reward in 1..100) { "Стоимость должна быть от 1 до 100 искр" }
        val task = FamilyTask(
            id = "custom-${FamilyState.operationId()}",
            title = title.trim(),
            category = category,
            reward = reward,
            memberId = memberId
        )
        update(_state.value.copy(
            tasks = _state.value.tasks + task,
            revision = _state.value.revision + 1,
            updatedAtEpochMs = System.currentTimeMillis()
        ))
        return task
    }

    fun addTaskFromTemplate(template: FamilyTask): FamilyTask {
        val existing = _state.value.tasks.firstOrNull {
            it.memberId == template.memberId && it.title.equals(template.title, ignoreCase = true)
        }
        if (existing != null) return existing
        return addTask(template.title, template.category, template.reward, template.memberId)
    }

    fun updateSchedule(taskId: String, recurrence: Recurrence, weekDays: List<Int>, monthDay: Int) {
        val current = _state.value
        update(current.copy(
            tasks = current.tasks.map {
                if (it.id == taskId) it.copy(recurrence = recurrence, weekDays = weekDays, monthDay = monthDay) else it
            },
            revision = current.revision + 1,
            updatedAtEpochMs = System.currentTimeMillis()
        ))
    }

    suspend fun synchronize(now: Long = System.currentTimeMillis()) = withContext(Dispatchers.IO) {
        require(yandexToken.isNotBlank()) { "Введите OAuth-токен Яндекс Диска" }
        require(yandexPath.isNotBlank()) { "Введите путь к файлу" }
        syncStatus.value = "Синхронизируем…"
        runCatching {
            val previousIds = _state.value.operations.map { it.id }.toSet()
            val merged = diskClient.sync(yandexToken, yandexPath, _state.value, now)
            update(merged)
            notifyNewPurchases(merged.operations.filter { it.id !in previousIds && it.type == OperationType.REDEEM })
            disk.edit().putLong("last_sync", now).apply()
            syncStatus.value = "Синхронизировано · ${java.text.SimpleDateFormat("HH:mm").format(java.util.Date(now))}"
        }.onFailure {
            syncStatus.value = "Офлайн: ${it.message ?: "ошибка синхронизации"}"
        }
    }

    private fun notifyNewPurchases(purchases: List<Operation>) {
        if (purchases.isEmpty()) return
        if (android.os.Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channel = android.app.NotificationChannel("family_rewards", "Семейные награды", android.app.NotificationManager.IMPORTANCE_DEFAULT)
        manager.createNotificationChannel(channel)
        purchases.filter { it.memberId != activeMemberId }.forEach { purchase ->
            val person = _state.value.members.firstOrNull { it.id == purchase.memberId }?.name ?: "Член семьи"
            val reward = _state.value.rewards.firstOrNull { it.id == purchase.refId }?.title ?: "новая награда"
            val notification = android.app.Notification.Builder(context, "family_rewards")
                .setSmallIcon(ru.udavkaa.familycircle.R.drawable.ic_launcher)
                .setContentTitle("$person обменял искры")
                .setContentText(reward)
                .setStyle(android.app.Notification.BigTextStyle().bigText("$person получил награду: $reward"))
                .setAutoCancel(true)
                .build()
            manager.notify(purchase.id.hashCode(), notification)
        }
    }

    private fun update(newState: FamilyState) {
        _state.value = newState
        save(newState)
    }

    private fun load(): FamilyState {
        val file = context.getFileStreamPath(DATA_FILE)
        return if (file.exists()) {
            runCatching {
                val loaded = FamilyStateJson.parser.decodeFromString(FamilyState.serializer(), file.readText())
                loaded.copy(rewards = (loaded.rewards + FamilyState.defaultState().rewards).distinctBy { it.id })
            }.getOrElse { FamilyState.defaultState() }
        } else {
            FamilyState.defaultState()
        }
    }

    private fun save(state: FamilyState) {
        val text = FamilyStateJson.parser.encodeToString(FamilyState.serializer(), state)
        context.openFileOutput(DATA_FILE, Context.MODE_PRIVATE).use { it.write(text.toByteArray()) }
    }

    companion object {
        private const val DATA_FILE = "family-circle.json"
        const val DEFAULT_REMOTE_PATH = "disk/Приложения/Семейный круг/family-circle.json"
    }
}


class VideoRepository(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    suspend fun resolve(spec: VideoSpec, publicLink: String, token: String, familyPath: String): String =
        withContext<String>(Dispatchers.IO) {
            spec.localResource?.let { resourceName ->
                val resourceId = context.resources.getIdentifier(resourceName, "raw", context.packageName)
                check(resourceId != 0) { "Встроенное видео не найдено: $resourceName" }
                return@withContext "android.resource://${context.packageName}/$resourceId"
            }
            val cached = File(File(context.cacheDir, "family-videos"), "${spec.id}.mp4")
            if (cached.isFile && cached.length() > 1024) return@withContext Uri.fromFile(cached).toString()
            require(publicLink.isNotBlank() || token.isNotBlank()) {
                "Добавьте публичную ссылку или OAuth-токен в разделе «Семья»"
            }
            val source = if (publicLink.isNotBlank()) publicDownloadUrl(publicLink) else {
                val folder = familyPath.substringBeforeLast('/')
                webDavUrl("$folder/media/${spec.remoteFileName}")
            }
            cached.parentFile?.mkdirs()
            val temporary = File(cached.parentFile, "${spec.id}.download")
            val request = Request.Builder().url(source)
            if (publicLink.isBlank()) request.header("Authorization", "OAuth $token")
            client.newCall(request.get().build()).execute().use { response ->
                check(response.isSuccessful) { "Видео не скачалось: HTTP ${response.code}" }
                response.body?.byteStream()?.use { input ->
                    temporary.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Яндекс Диск вернул пустой файл")
            }
            check(temporary.length() > 1024) { "Скачанный видеофайл повреждён" }
            if (cached.exists()) cached.delete()
            check(temporary.renameTo(cached)) { "Не удалось сохранить видео в кэш" }
            Uri.fromFile(cached).toString()
        }

    private fun publicDownloadUrl(publicLink: String): String {
        val endpoint = "https://cloud-api.yandex.net/v1/disk/public/resources/download".toHttpUrl()
            .newBuilder().addQueryParameter("public_key", publicLink.trim()).build()
        client.newCall(Request.Builder().url(endpoint).get().build()).execute().use { response ->
            check(response.isSuccessful) { "Публичная ссылка не открылась: HTTP ${response.code}" }
            return JSONObject(response.body?.string().orEmpty()).getString("href")
        }
    }

    private fun webDavUrl(remotePath: String): String = "https://webdav.yandex.ru".toHttpUrl()
        .newBuilder().addPathSegments(remotePath).build().toString()
}
