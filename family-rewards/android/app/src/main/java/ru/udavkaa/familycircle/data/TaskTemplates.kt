package ru.udavkaa.familycircle.data

object TaskTemplates {
    private fun task(id: String, title: String, category: Category, reward: Int, memberId: String) =
        FamilyTask("template-$id", title, category, reward, memberId)

    fun forMember(memberId: String): List<FamilyTask> = when (memberId) {
        "boom" -> listOf(
            task("boom-read", "Почитать книгу 20 минут", Category.STUDY, 15, memberId),
            task("boom-breakfast", "Приготовить завтрак", Category.HOME, 15, memberId),
            task("boom-dinner", "Приготовить ужин", Category.HOME, 20, memberId),
            task("boom-kitchen", "Убрать кухню", Category.HOME, 20, memberId),
            task("boom-vacuum", "Пропылесосить комнату", Category.HOME, 15, memberId),
            task("boom-bathroom", "Убрать ванную", Category.HOME, 20, memberId),
            task("boom-dust", "Протереть пыль", Category.HOME, 20, memberId),
            task("boom-iron", "Погладить одежду", Category.HOME, 20, memberId),
            task("boom-shop", "Сходить в магазин за продуктами", Category.HOME, 20, memberId),
            task("boom-load-dishwasher", "Загрузить посудомойку", Category.HOME, 10, memberId),
            task("boom-unload-dishwasher", "Разгрузить посудомойку", Category.HOME, 10, memberId),
            task("boom-dishes", "Вымыть посуду вручную", Category.HOME, 15, memberId),
            task("boom-hang-laundry", "Развесить бельё", Category.HOME, 15, memberId),
            task("boom-fold-laundry", "Сложить бельё", Category.HOME, 15, memberId),
            task("boom-laundry", "Загрузить стирку", Category.HOME, 10, memberId),
            task("boom-school-drive", "Отвезти ребёнка по делам", Category.CARE, 15, memberId),
            task("boom-child-appointment", "Съездить с ребёнком на встречу", Category.CARE, 20, memberId),
            task("boom-work", "Сделать рабочую задачу", Category.STUDY, 25, memberId),
            task("boom-exercise", "Сделать зарядку 15 минут", Category.CARE, 15, memberId),
            task("boom-call-parents", "Позвонить родителям", Category.CARE, 10, memberId),
            task("boom-week-plan", "Составить план семьи на неделю", Category.CARE, 15, memberId),
            task("boom-repair", "Сделать небольшой ремонт по дому", Category.HOME, 25, memberId),
            task("boom-plants", "Полить цветы", Category.HOME, 5, memberId),
            task("boom-trash", "Вынести мусор", Category.HOME, 5, memberId),
            task("boom-bed", "Заправить кровать", Category.HOME, 5, memberId),
            task("boom-fridge", "Разобрать холодильник", Category.HOME, 25, memberId),
            task("boom-mail", "Разобрать письма и документы", Category.HOME, 10, memberId),
            task("boom-bills", "Оплатить счета", Category.HOME, 15, memberId),
            task("boom-walk", "Пройтись с семьёй", Category.CARE, 15, memberId)
        )
        "mima" -> listOf(
            task("mima-read", "Почитать книгу 20 минут", Category.STUDY, 15, memberId),
            task("mima-breakfast", "Приготовить завтрак", Category.HOME, 15, memberId),
            task("mima-dinner", "Приготовить ужин", Category.HOME, 20, memberId),
            task("mima-kitchen", "Убрать кухню", Category.HOME, 20, memberId),
            task("mima-vacuum", "Пропылесосить комнату", Category.HOME, 15, memberId),
            task("mima-bathroom", "Убрать ванную", Category.HOME, 20, memberId),
            task("mima-dust", "Протереть пыль", Category.HOME, 20, memberId),
            task("mima-iron", "Погладить одежду", Category.HOME, 20, memberId),
            task("mima-shop", "Сходить в магазин за продуктами", Category.HOME, 20, memberId),
            task("mima-load-dishwasher", "Загрузить посудомойку", Category.HOME, 10, memberId),
            task("mima-unload-dishwasher", "Разгрузить посудомойку", Category.HOME, 10, memberId),
            task("mima-dishes", "Вымыть посуду вручную", Category.HOME, 15, memberId),
            task("mima-hang-laundry", "Развесить бельё", Category.HOME, 15, memberId),
            task("mima-fold-laundry", "Сложить бельё", Category.HOME, 15, memberId),
            task("mima-laundry", "Загрузить стирку", Category.HOME, 10, memberId),
            task("mima-school-drive", "Отвезти ребёнка по делам", Category.CARE, 15, memberId),
            task("mima-child-appointment", "Съездить с ребёнком на встречу", Category.CARE, 20, memberId),
            task("mima-work", "Сделать рабочую задачу", Category.STUDY, 25, memberId),
            task("mima-exercise", "Сделать зарядку 15 минут", Category.CARE, 15, memberId),
            task("mima-call-parents", "Позвонить родителям", Category.CARE, 10, memberId),
            task("mima-week-plan", "Составить план семьи на неделю", Category.CARE, 15, memberId),
            task("mima-repair", "Организовать небольшой ремонт", Category.HOME, 25, memberId),
            task("mima-plants", "Полить цветы", Category.HOME, 5, memberId),
            task("mima-trash", "Вынести мусор", Category.HOME, 5, memberId),
            task("mima-bed", "Заправить кровать", Category.HOME, 5, memberId),
            task("mima-fridge", "Разобрать холодильник", Category.HOME, 25, memberId),
            task("mima-mail", "Разобрать письма и документы", Category.HOME, 10, memberId),
            task("mima-bills", "Оплатить счета", Category.HOME, 15, memberId),
            task("mima-walk", "Пройтись с семьёй", Category.CARE, 15, memberId)
        )
        "vivi" -> listOf(
            task("vivi-homework", "Сделать домашнее задание", Category.STUDY, 20, memberId),
            task("vivi-read", "Прочитать 20 минут", Category.STUDY, 15, memberId),
            task("vivi-english", "Выучить 5 английских слов", Category.STUDY, 10, memberId),
            task("vivi-math", "Решить 5 примеров", Category.STUDY, 15, memberId),
            task("vivi-schoolbag", "Собрать школьный рюкзак", Category.HOME, 5, memberId),
            task("vivi-bed", "Заправить кровать", Category.HOME, 5, memberId),
            task("vivi-toys", "Убрать игрушки", Category.HOME, 10, memberId),
            task("vivi-dishes", "Помочь с посудой", Category.HOME, 10, memberId),
            task("vivi-table", "Накрыть на стол", Category.HOME, 10, memberId),
            task("vivi-plants", "Полить цветы", Category.HOME, 5, memberId),
            task("vivi-pet", "Покормить питомца", Category.CARE, 5, memberId),
            task("vivi-sibling", "Помочь младшей сестре", Category.CARE, 10, memberId),
            task("vivi-clothes", "Сложить свою одежду", Category.HOME, 10, memberId),
            task("vivi-drawing", "Нарисовать рисунок", Category.STUDY, 10, memberId),
            task("vivi-music", "Позаниматься музыкой 15 минут", Category.STUDY, 15, memberId),
            task("vivi-sport", "Сделать зарядку", Category.CARE, 10, memberId),
            task("vivi-gratitude", "Сказать спасибо близкому", Category.CARE, 5, memberId)
        )
        "pippa" -> listOf(
            task("pippa-book", "Посмотреть книжку с картинками", Category.STUDY, 5, memberId),
            task("pippa-count", "Посчитать игрушки до 10", Category.STUDY, 5, memberId),
            task("pippa-drawing", "Нарисовать рисунок", Category.STUDY, 5, memberId),
            task("pippa-letters", "Повторить 3 буквы", Category.STUDY, 5, memberId),
            task("pippa-english", "Повторить 5 английских слов", Category.STUDY, 5, memberId),
            task("pippa-toys", "Собрать игрушки", Category.HOME, 5, memberId),
            task("pippa-books", "Поставить книжки на полку", Category.HOME, 5, memberId),
            task("pippa-table", "Помочь накрыть на стол", Category.HOME, 5, memberId),
            task("pippa-wipe", "Протереть столик", Category.HOME, 5, memberId),
            task("pippa-plants", "Полить цветок со взрослым", Category.HOME, 5, memberId),
            task("pippa-clothes", "Сложить маленькие вещи", Category.HOME, 5, memberId),
            task("pippa-hug", "Обнять близкого", Category.CARE, 3, memberId),
            task("pippa-thanks", "Сказать спасибо", Category.CARE, 3, memberId),
            task("pippa-share", "Поделиться игрушкой", Category.CARE, 5, memberId),
            task("pippa-teeth", "Почистить зубы", Category.CARE, 5, memberId),
            task("pippa-dress", "Одеться самостоятельно", Category.CARE, 5, memberId)
        )
        else -> emptyList()
    }
}
