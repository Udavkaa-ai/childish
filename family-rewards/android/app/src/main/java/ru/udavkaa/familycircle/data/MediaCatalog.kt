package ru.udavka.familycircle.data

import androidx.annotation.RawRes
import ru.udavka.familycircle.R

data class VideoSpec(
    val id: String,
    val title: String,
    val description: String,
    val remoteFileName: String,
    val memberId: String? = null,
    @RawRes val localResource: Int? = null
)

object MediaCatalog {
    val familyVideos = listOf(
        VideoSpec(
            id = "family-chores",
            title = "Искры за семейные дела",
            description = "Вся семья завершает дела и отправляется на киновечер",
            remoteFileName = "family-chores.mp4"
        ),
        VideoSpec(
            id = "family-together",
            title = "Вместе быстрее",
            description = "Помощь друг другу превращается в семейную награду",
            remoteFileName = "family-together.mp4"
        )
    )

    val memberVideos = listOf(
        VideoSpec("boom-help", "Папа Бум: дела сделаны", "Персональная искра Бума", "boom-help.mp4", "boom"),
        VideoSpec("mima-care", "Мама Мима: дом сияет", "Персональная искра Мимы", "mima-care.mp4", "mima"),
        VideoSpec(
            id = "vivi-homework",
            title = "Виви: уроки готовы",
            description = "Учебники в рюкзаке — можно получать искорки!",
            remoteFileName = "vivi-homework.mp4",
            memberId = "vivi",
            localResource = R.raw.vivi_homework
        ),
        VideoSpec("pippa-letters", "Пиппа: буквы выучены", "Персональная искра Пиппы", "pippa-letters.mp4", "pippa")
    )

    fun forMember(memberId: String): VideoSpec = memberVideos.first { it.memberId == memberId }
    fun byId(id: String): VideoSpec = (familyVideos + memberVideos).first { it.id == id }
    fun forTask(task: FamilyTask): VideoSpec = forMember(task.memberId)
}
