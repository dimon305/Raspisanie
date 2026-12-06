# Моё расписание

Android-приложение с настоящим виджетом для главного экрана: показывает только сегодняшний день,
подсвечивает текущий урок, показывает следующий урок, перемены и отсчёт времени до конца урока
или начала следующего. В выходные — «Сегодня уроков нет».

## Технологии

- Kotlin 2.0, Jetpack Compose (интерфейс), Jetpack Glance (виджет)
- Android AppWidget (GlanceAppWidget) с режимами «Компактный» и «Расширенный» (SizeMode.Responsive)
- DataStore (Preferences) для расписания и настроек
- AlarmManager с цепочкой обновлений: каждую минуту во время учебного окна (06:00–17:30),
  вне окна — в 06:00 следующего дня. Обновление после перезагрузки — BOOT_COMPLETED.
- minSdk 26 (Android 8.0), targetSdk 34

## Цветовая палитра

- Фон: кремовый `#FFF1DC`
- Карточки: белые `#FFFFFF`
- Основной текст: тёплый коричневый `#60452D`
- Второстепенный текст: бежевый `#987653`
- Акценты: пастельно-зелёный `#DDECCF`

## Структура

```
app/src/main/java/ru/myschedule/timetable/
  MainActivity.kt                 — единственная Activity, навигация между экранами
  data/Models.kt                  — модели расписания и значения по умолчанию
  data/ScheduleRepository.kt      — DataStore: чтение/запись расписания и настроек
  logic/ScheduleLogic.kt          — чистая логика дня: текущий/следующий урок, перемены, статус
  widget/TimetableWidget.kt       — Glance-виджет (компактный и расширенный режимы)
  widget/TimetableWidgetReceiver.kt — AppWidget receiver
  widget/WidgetUpdater.kt         — цепочка AlarmManager-обновлений
  ui/TodayScreen.kt               — «Сегодня»
  ui/SettingsScreen.kt            — настройки: размер виджета, седьмой урок, время, дни
  ui/DayEditScreen.kt             — редактирование предметов в дне
  ui/theme/Theme.kt               — палитра и тема
```

## Сборка

```bash
./gradlew assembleRelease     # APK: app/build/outputs/apk/release/app-release.apk
./gradlew testDebugUnitTest   # юнит-тесты логики расписания
```

Откройте проект в Android Studio (или выполните `./gradlew` с установленным Android SDK,
путь к SDK задаётся в `local.properties`). После сборки подпишите release-APK или используйте
`assembleDebug` для отладочной сборки.

## Добавление виджета

Долгое нажатие на главном экране → «Виджеты» → «Моё расписание». Размер меняется растягиванием
или в настройках приложения («Размер виджета»: Авто / Компактный / Расширенный).
