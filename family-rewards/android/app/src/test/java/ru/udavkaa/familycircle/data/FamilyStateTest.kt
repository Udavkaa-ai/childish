package ru.udavkaa.familycircle.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FamilyStateTest {
    @Test
    fun childTaskRequiresApprovalBeforeBalance() {
        var state = FamilyState.defaultState()
        val task = state.tasks.first { it.id == "vivi-reading" }
        state = state.withOperation(Operation("submit-1", OperationType.SUBMIT, "vivi", task.id, task.reward, 1), 1)
        assertEquals(TaskStatus.PENDING, state.statusOf(task.id))
        assertEquals(0, state.balance("vivi"))
        state = state.withOperation(Operation("approve-1", OperationType.APPROVE, "vivi", task.id, task.reward, 2), 2)
        assertEquals(TaskStatus.APPROVED, state.statusOf(task.id))
        assertEquals(15, state.balance("vivi"))
        assertEquals(1, state.level("vivi"))
    }

    @Test
    fun rewardRedeemDecreasesBalance() {
        var state = FamilyState.defaultState()
        state = state.withOperation(Operation("approve-1", OperationType.APPROVE, "vivi", "vivi-reading", 100, 1), 1)
        state = state.withOperation(Operation("redeem-1", OperationType.REDEEM, "vivi", "games-30", 60, 2), 2)
        assertEquals(40, state.balance("vivi"))
        assertEquals(100, state.totalEarned())
    }

    @Test
    fun mergeDeduplicatesOfflineOperations() {
        val local = FamilyState.defaultState().withOperation(
            Operation("shared-id", OperationType.APPROVE, "vivi", "vivi-reading", 15, 1), 1
        )
        val remote = local.withOperation(
            Operation("remote-id", OperationType.APPROVE, "boom", "boom-dishes", 10, 2), 2
        )
        val merged = local.mergedWith(remote, 3)
        assertEquals(2, merged.operations.size)
        assertEquals(1, merged.operations.count { it.id == "shared-id" })
        assertEquals(25, merged.totalEarned())
        assertEquals(15, merged.balance("vivi"))
        assertEquals(10, merged.balance("boom"))
    }

    @Test
    fun rejectedTaskCanBeSubmittedAgain() {
        var state = FamilyState.defaultState()
        state = state.withOperation(Operation("submit-1", OperationType.SUBMIT, "vivi", "vivi-reading", 15, 1), 1)
        state = state.withOperation(Operation("reject-1", OperationType.REJECT, "vivi", "vivi-reading", 0, 2), 2)
        assertEquals(TaskStatus.REJECTED, state.statusOf("vivi-reading"))
        state = state.withOperation(Operation("submit-2", OperationType.SUBMIT, "vivi", "vivi-reading", 15, 3), 3)
        assertEquals(TaskStatus.PENDING, state.statusOf("vivi-reading"))
        assertEquals(0, state.balance("vivi"))
    }

    @Test
    fun recurringTasksResetAndFollowSchedule() {
        val monday = java.time.LocalDate.of(2026, 12, 7)
        val task = FamilyTask("weekly", "Уборка", Category.HOME, 10, "vivi", Recurrence.WEEKLY, listOf(1, 3), 1)
        assert(task.isScheduledOn(monday))
        assert(!task.isScheduledOn(monday.plusDays(1)))
        var state = FamilyState.defaultState().copy(tasks = listOf(task))
        val timestamp = monday.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        state = state.withOperation(Operation("approve", OperationType.APPROVE, "vivi", task.id, 10, timestamp), timestamp)
        assertEquals(TaskStatus.APPROVED, state.statusOf(task, monday))
        assertEquals(TaskStatus.NOT_STARTED, state.statusOf(task, monday.plusDays(2)))
        assertEquals(10, state.earnedOn("vivi", monday))
        assertEquals(1, state.completedOn("vivi", monday))
    }

    @Test
    fun rewardCatalogHasChoicesForEveryAudience() {
        val rewards = FamilyState.defaultState().rewards
        assert(rewards.size >= 21)
        Audience.entries.forEach { audience ->
            assert(rewards.count { it.audience == audience } >= 6)
        }
    }

    @Test
    fun mediaCatalogKeepsViviOfflineAndFamilyVideosRemote() {
        val viviVideo = MediaCatalog.forMember("vivi")
        assertEquals("vivi-homework", viviVideo.id)
        assert(viviVideo.localResource != null)
        assertEquals(2, MediaCatalog.familyVideos.size)
        assert(MediaCatalog.familyVideos.all { it.localResource == null })
        assert(MediaCatalog.familyVideos.all { it.remoteFileName.endsWith(".mp4") })
        assertEquals("pippa-letters", MediaCatalog.forMember("pippa").id)
    }

    @Test
    fun templatesCoverEverydayFamilyTasks() {
        val boom = TaskTemplates.forMember("boom")
        assert(boom.any { it.title.contains("Почитать книгу") })
        assert(boom.any { it.title.contains("Приготовить ужин") })
        assert(boom.any { it.title.contains("Погладить") })
        assert(boom.any { it.title.contains("магазин") })
        assert(boom.any { it.title.contains("Загрузить посудомойку") })
        assert(boom.any { it.title.contains("Разгрузить посудомойку") })
        assert(boom.any { it.title.contains("Вымыть посуду") })
        assert(boom.any { it.title.contains("Развесить бельё") })
        assert(boom.any { it.title.contains("Отвезти ребёнка") })
        assert(TaskTemplates.forMember("vivi").isNotEmpty())
        assert(TaskTemplates.forMember("pippa").isNotEmpty())
    }
}
