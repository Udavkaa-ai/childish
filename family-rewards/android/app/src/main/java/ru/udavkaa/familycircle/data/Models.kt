package ru.udavkaa.familycircle.data

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class Role { PARENT, CHILD }

@Serializable
enum class Category { HOME, STUDY, CARE }

@Serializable
enum class Audience { CHILDREN, ADULTS, FAMILY }

@Serializable
enum class OperationType { SUBMIT, APPROVE, REJECT, REDEEM }

enum class TaskStatus { NOT_STARTED, PENDING, APPROVED, REJECTED }

@Serializable
data class Member(
    val id: String,
    val name: String,
    val role: Role,
    val age: Int,
    val avatar: String
)

@Serializable
data class FamilyTask(
    val id: String,
    val title: String,
    val category: Category,
    val reward: Int,
    val memberId: String
)

@Serializable
data class Reward(
    val id: String,
    val title: String,
    val cost: Int,
    val audience: Audience
)

@Serializable
data class Operation(
    val id: String,
    val type: OperationType,
    val memberId: String,
    val refId: String,
    val amount: Int,
    val createdAt: Long
)

@Serializable
data class Episode(
    val id: String,
    val title: String,
    val status: String = "reserved",
    val videoUrl: String? = null,
    val posterName: String? = null,
    val durationSec: Int = 8
)

@Serializable
data class FamilyState(
    val schemaVersion: Int = 1,
    val members: List<Member>,
    val tasks: List<FamilyTask>,
    val rewards: List<Reward>,
    val operations: List<Operation> = emptyList(),
    val episodes: List<Episode>,
    val revision: Long = 0,
    val updatedAtEpochMs: Long = 0
) {
    fun statusOf(taskId: String): TaskStatus {
        val latest = operations
            .filter { it.refId == taskId && it.type != OperationType.REDEEM }
            .maxWithOrNull(compareBy<Operation> { it.createdAt }.thenBy { it.id })
        return when (latest?.type) {
            OperationType.SUBMIT -> TaskStatus.PENDING
            OperationType.APPROVE -> TaskStatus.APPROVED
            OperationType.REJECT -> TaskStatus.REJECTED
            else -> TaskStatus.NOT_STARTED
        }
    }

    fun earned(memberId: String): Int = operations
        .filter { it.memberId == memberId && it.type == OperationType.APPROVE }
        .sumOf { it.amount }

    fun balance(memberId: String): Int = earned(memberId) - operations
        .filter { it.memberId == memberId && it.type == OperationType.REDEEM }
        .sumOf { it.amount }

    fun totalEarned(): Int = operations
        .filter { it.type == OperationType.APPROVE }
        .sumOf { it.amount }

    fun level(memberId: String): Int = earned(memberId) / 100 + 1

    fun withOperation(operation: Operation, now: Long): FamilyState = copy(
        operations = operations + operation,
        revision = revision + 1,
        updatedAtEpochMs = now
    )

    fun mergedWith(remote: FamilyState, now: Long): FamilyState {
        val mergedOperations = (operations + remote.operations).distinctBy { it.id }
        val newestBase = if (remote.revision > revision) remote else this
        return newestBase.copy(
            operations = mergedOperations,
            revision = maxOf(revision, remote.revision) + 1,
            updatedAtEpochMs = now
        )
    }

    companion object {
        fun operationId(): String = UUID.randomUUID().toString()

        fun defaultState(): FamilyState {
            val boom = Member("boom", "Папа Бум", Role.PARENT, 40, "boom")
            val mima = Member("mima", "Мама Мима", Role.PARENT, 39, "mima")
            val vivi = Member("vivi", "Виви", Role.CHILD, 10, "vivi")
            val pippa = Member("pippa", "Пиппа", Role.CHILD, 5, "pippa")
            val members = listOf(boom, mima, vivi, pippa)
            return FamilyState(
                members = members,
                tasks = listOf(
                    FamilyTask("boom-dishes", "Разобрать посудомойку", Category.HOME, 10, boom.id),
                    FamilyTask("boom-lessons", "Помочь с уроками", Category.CARE, 15, boom.id),
                    FamilyTask("boom-dust", "Протереть пыль", Category.HOME, 20, boom.id),
                    FamilyTask("mima-dinner", "Приготовить ужин", Category.HOME, 20, mima.id),
                    FamilyTask("mima-plants", "Полить цветы", Category.HOME, 5, mima.id),
                    FamilyTask("mima-laundry", "Разобрать бельё", Category.HOME, 15, mima.id),
                    FamilyTask("vivi-reading", "Прочитать 20 минут", Category.STUDY, 15, vivi.id),
                    FamilyTask("vivi-toys", "Убрать игрушки", Category.HOME, 10, vivi.id),
                    FamilyTask("vivi-help", "Помочь с ужином", Category.CARE, 15, vivi.id),
                    FamilyTask("pippa-toys", "Собрать 5 игрушек", Category.HOME, 5, pippa.id),
                    FamilyTask("pippa-words", "Повторить 5 английских слов", Category.STUDY, 5, pippa.id),
                    FamilyTask("pippa-hug", "Обнять близкого", Category.CARE, 3, pippa.id)
                ),
                rewards = listOf(
                    Reward("games-30", "30 минут игр", 60, Audience.CHILDREN),
                    Reward("ice-cream", "Любимое мороженое", 80, Audience.CHILDREN),
                    Reward("new-book", "Новая книга", 250, Audience.CHILDREN),
                    Reward("quiet-hour", "Час для себя", 120, Audience.ADULTS),
                    Reward("no-cooking", "Вечер без готовки", 200, Audience.ADULTS),
                    Reward("family-movie", "Выбрать семейный фильм", 150, Audience.FAMILY)
                ),
                episodes = listOf(
                    Episode("kitchen-volcano-intro", "Тайна Кухонного вулкана"),
                    Episode("domlandia-intro", "Искрики просыпаются")
                )
            )
        }
    }
}


data class VideoSpec(
    val id: String,
    val title: String,
    val description: String,
    val remoteFileName: String,
    val memberId: String? = null,
    val localResource: String? = null
)

object MediaCatalog {
    val familyVideos = listOf(
        VideoSpec("family-chores", "Искры за семейные дела", "Вся семья завершает дела и отправляется на киновечер", "family-chores.mp4"),
        VideoSpec("family-together", "Вместе быстрее", "Помощь друг другу превращается в семейную награду", "family-together.mp4")
    )

    val memberVideos = listOf(
        VideoSpec("boom-help", "Папа Бум: дела сделаны", "Персональная искра Бума", "boom-help.mp4", "boom"),
        VideoSpec("mima-care", "Мама Мима: дом сияет", "Персональная искра Мимы", "mima-care.mp4", "mima"),
        VideoSpec("vivi-homework", "Виви: уроки готовы", "Учебники в рюкзаке — можно получать искорки!", "vivi-homework.mp4", "vivi", "vivi_homework"),
        VideoSpec("pippa-letters", "Пиппа: буквы выучены", "Персональная искра Пиппы", "pippa-letters.mp4", "pippa")
    )

    fun forMember(memberId: String): VideoSpec = memberVideos.first { it.memberId == memberId }
    fun byId(id: String): VideoSpec = (familyVideos + memberVideos).first { it.id == id }
}
