# Место для OpenArt-видео

Этот каталог зарезервирован для коротких роликов раздела **«Семейные истории»**. Сейчас здесь только спецификация и манифест: готовые видео ещё не генерировались.

## Какие видео нужны

- вступление к главе — 5–8 секунд;
- финал главы и семейный праздник — 5–8 секунд;
- редкое сюжетное событие — до 10 секунд.

Обычные нажатия, выполнение заданий и смена настроения остаются векторными анимациями. Это уменьшает размер APK и не делает приложение зависимым от загрузки роликов.

## Формат

- MP4 / H.264, 16:9;
- рабочий размер 1280 × 720;
- 24 fps;
- без встроенного текста и логотипов;
- звук необязателен: важная информация дублируется текстом в приложении;
- у каждого эпизода есть отдельный постер, чтобы карточка выглядела законченной до загрузки видео.

`video-manifest.json` содержит зарезервированные идентификаторы эпизодов. Статус `reserved` означает, что файл ещё не создан.

## Сохранение персонажей

Перед видео сначала подготавливаются референсные изображения:

- `design/characters/boom.png` — Бум;
- `design/characters/mima.png` — Мима;
- `design/characters/vivi.png` — Виви;
- `design/characters/pippa.png` — Пиппа;
- `design/characters/iskriki-family.png` — вся семья и цветовые отношения.

Для каждого ролика используются одни и те же референсы. Нельзя полагаться только на имя персонажа в текстовом промпте.

## Общий стилевой промпт

```text
Warm 2D animated family fantasy, soft rounded monster characters, dark warm-brown outlines, subtle soft gradients, large expressive glossy eyes, cream bellies with a glowing four-point spark emblem without a central circle, cozy handcrafted home-adventure world, coral / deep teal / powder pink / warm lavender palette, gentle cinematic lighting, clean simple shapes, full-body character acting, expressive but physically believable motion, family-friendly, no text, no logos, no extra limbs, no photorealism.
```

## Первый зарезервированный эпизод

**`domlandia_intro` — «Искрики просыпаются»**

```text
Use the supplied character reference images and preserve each silhouette, face, color and accessory exactly. Inside a cozy miniature house at sunrise, Boom stretches his wide arms, Mima lights a small warm lantern, Vivi eagerly unrolls a tiny adventure map, and Pippa hops in place with her mint antenna bouncing. A golden spark travels around the family and lights a path toward the first adventure beacon. Slow gentle camera push-in, warm joyful mood, 6 seconds, stable character design throughout, no morphing, no additional characters, no text.
```

## Второй зарезервированный эпизод

**`kitchen_volcano_intro` — «Тайна Кухонного вулкана»**

```text
Use the supplied character reference images and preserve all four character designs exactly. The family enters a whimsical kitchen landscape where a tiny cardboard volcano glows with harmless golden sparks. Vivi points toward the path, Boom shields the group with a big wooden spoon, Mima calmly guides the spark, and Pippa laughs as her antenna bounces. Playful teamwork rather than danger, one continuous shot, 6–8 seconds, no morphing, no extra limbs, no text, no logos.
```

После утверждения персонажей следующий производственный шаг — сделать в OpenArt эталонные групповые изображения в 3–4 позах, выбрать лучшие и только затем запускать image-to-video.
