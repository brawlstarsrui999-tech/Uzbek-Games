# Uzbek Games
Нативный Android-проект Kotlin/Compose на основе ChineseGames (ветка `arena/01a0cef8-chinesegames`). JDK 17, SDK 35, `./gradlew assembleDebug`. Ручная сборка в GitHub Actions: Android debug APK. Для Google и платежей нужна отдельная конфигурация приложения com.uzbekgames.app.

## Данные
`python3 tools/check.py` проверяет структуру курса, уникальность латинских форм и сборку фраз. Поля исходного шаблона hanzi и pinyin теперь означают узбекскую кириллицу и латиницу.

`python3 tools/course.py uzbeksko_russkoy_slovar.txt uzbek_corpus.txt` — генерация из [оцифровки словаря 1988 года](https://github.com/kaharjan/uzbek-russian-dictionary) и [корпуса](https://github.com/elmurod1202/Uzbek-Corpus-Sample). После вводного блока используется оценка частоты с поправкой на длину и словоформы. CEFR — ориентиры, не утверждённые списки. Возможны ошибки OCR, устаревшие значения и неоднозначная транслитерация. Перед публикацией необходимы редактура и проверка прав на материалы.
