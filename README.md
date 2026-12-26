# Лабораторная работа 4. Создание списков

Дисциплина: «Разработка мобильных приложений»  
Учебное заведение: Кемеровский государственный университет (КемГУ)  
Выполнил: Вовк Глеб Алексеевич, группа ПИз-241  
Год: 2026

## Цель работы

Изучить возможности создания прокручиваемых списков в Jetpack Compose. В
репозитории два самостоятельных приложения:

- **«Аффирмации»** (`Affirmations`) — практическая часть: вертикальный ленивый
  список карточек с изображениями и позитивными утверждениями;
- **«Курсы»** (`Courses`) — контрольное задание для самопроверки:
  двухколоночная ленивая сетка карточек учебных тем с обложкой, названием и
  количеством курсов.

Пользовательские строки и подписи в приложениях переведены на русский язык.
Имена проектов, пакетов, ресурсов и API сохранены как программные
идентификаторы.

## Средства разработки

- Язык Kotlin, декларативный интерфейс Jetpack Compose Material 3.
- Compose BOM `2026.09.00`, `activity-compose 1.13.0`, `core-ktx 1.19.1`,
  плагин компилятора `org.jetbrains.kotlin.plugin.compose` версии `2.5.0`.
- Android Gradle Plugin `9.5.3`, Gradle `9.6.0` (в каждом проекте есть Wrapper).
- `compileSdk = 37`, `targetSdk = 34`, `minSdk = 24` (Android 7.0+).
- Сборка выполнена на JDK из Android Studio, приложения проверены на эмуляторе
  Android 8.0.0 (API 26), экран 1080×1920, плотность 420 dpi.

## Состав репозитория

| Папка | Приложение | Назначение |
|---|---|---|
| `Affirmations/` | Аффирмации | `LazyColumn`, `items(list)`, `Card`, `Image`, `Text`; 10 русских утверждений и 10 иллюстраций |
| `Courses/` | Курсы | `LazyVerticalGrid`, `GridCells.Fixed(2)`, `Arrangement.spacedBy(8.dp)`, карточка темы; 24 русские темы и 24 обложки |
| `docs/screenshots/` | — | Скриншоты приложений с эмулятора Android 8.0 |

Каждый каталог — самостоятельный проект Android Studio с Gradle Wrapper.
Исходный код разделён по пакетам `model`, `data` и корневому пакету приложения.

## 1. «Аффирмации» (проект `Affirmations`) — практическая часть

### Модель и источник данных

В `model/Affirmation.kt` создан data-класс с двумя свойствами-идентификаторами
ресурсов и аннотациями `@StringRes`, `@DrawableRes`:

```kotlin
data class Affirmation(
    @StringRes val stringResourceId: Int,
    @DrawableRes val imageResourceId: Int
)
```

Класс `Datasource` в пакете `data` возвращает методом
`loadAffirmations(): List<Affirmation>` десять объектов. Каждому элементу
сопоставлены русские строки `affirmation1`…`affirmation10` (от «Я сильный.»
до «Я буду присутствовать в каждом моменте этого дня.») и изображения
`R.drawable.image1`…`image10`. Все тексты находятся в
`app/src/main/res/values/strings.xml`.

### Лента карточек

`AffirmationsApp()` получает `LocalLayoutDirection.current`, вычисляет
безопасные отступы через `WindowInsets.safeDrawing.asPaddingValues()` и
передаёт их начала/конца в `Surface`. Затем вызывается
`AffirmationList(Datasource().loadAffirmations())`.

`AffirmationList` использует `LazyColumn`, а `items(affirmationList)` создаёт
элементы по мере прокрутки:

```kotlin
LazyColumn(modifier = modifier) {
    items(affirmationList) { affirmation ->
        AffirmationCard(
            affirmation = affirmation,
            modifier = Modifier.padding(8.dp)
        )
    }
}
```

Каждая карточка `AffirmationCard` состоит из `Card` → `Column` → `Image` +
`Text`:

- изображение растянуто по ширине (`fillMaxWidth()`), высота `194.dp`,
  масштаб `ContentScale.Crop`;
- `contentDescription` совпадает с текстом утверждения;
- подпись имеет отступ `16.dp` со всех сторон и стиль
  `MaterialTheme.typography.headlineSmall`.

Изображения занимают верхнюю часть карточки, текст расположен под ними.
Между карточками остаётся отступ за счёт `Modifier.padding(8.dp)`.

<img src="docs/screenshots/Affirmations.png" width="300" alt="Аффирмации: верхняя часть прокручиваемого списка — «Я сильный.» и «Я верю в себя.»">

Список проверен прокруткой до последнего элемента. Ниже — промежуточное
положение (утверждения № 3 и 4) и конец списка (фрагмент № 8, а также № 9 и 10):

<img src="docs/screenshots/Affirmations_scrolled.png" width="300" alt="Аффирмации: список прокручен, видны утверждения 3 и 4"> <img src="docs/screenshots/Affirmations_bottom.png" width="300" alt="Аффирмации: нижняя часть списка, последние русские утверждения">

При последовательной прокрутке через `uiautomator dump` подтверждено наличие
всех десяти текстов: от «Я сильный.» до
«Я буду присутствовать в каждом моменте этого дня.»

## 2. «Курсы» (проект `Courses`) — контрольное задание для самопроверки

### Модель и данные

В `model/Topic.kt` создан data-класс:

```kotlin
data class Topic(
    @StringRes val name: Int,
    val availableCourses: Int,
    @DrawableRes val imageRes: Int
)
```

Объект `DataSource` содержит 24 темы. Это полный набор с рисунка 5.17:
14 тем из перечня задания (архитектура, ремёсла, бизнес, кулинария, дизайн,
мода, кино, игры, рисование, образ жизни, музыка, живопись, фотография,
технологии) и ещё 10 тем, показанных на ожидаемом экране: автомобили,
биология, экология, инженерия, финансы, геология, история, пресса, право,
физика.

| Тема | Курсов | Тема | Курсов | Тема | Курсов |
|---|---:|---|---:|---|---:|
| Архитектура | 58 | Автомобили | 30 | Биология | 90 |
| Ремёсла | 121 | Бизнес | 78 | Кулинария | 118 |
| Дизайн | 423 | Экология | 28 | Инженерия | 67 |
| Мода | 92 | Финансы | 100 | Кино | 165 |
| Игры | 37 | Геология | 290 | Рисование | 326 |
| История | 189 | Пресса | 96 | Право | 58 |
| Образ жизни | 305 | Музыка | 212 | Живопись | 172 |
| Фотография | 321 | Физика | 41 | Технологии | 118 |

Названия тем вынесены в строковые ресурсы `strings.xml` и отображаются
по-русски, обложки находятся в `res/drawable`. Соответствие темы, числа
курсов и изображения задаётся в `data/DataSource.kt`.

### Сетка и карточка темы

`TopicGrid` использует `LazyVerticalGrid` с фиксированными двумя столбцами:

```kotlin
LazyVerticalGrid(
    columns = GridCells.Fixed(2),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = modifier
) {
    items(DataSource.topics) { topic ->
        TopicCard(topic = topic)
    }
}
```

Внешний отступ сетки от краёв экрана — `8.dp`, расстояния между столбцами и
рядами — также `8.dp`. Карточка `TopicCard` устроена как `Card` → `Row`:

- слева квадратная обложка `68.dp × 68.dp`, `ContentScale.Crop`;
- справа `Column` с названием темы стилем `bodyMedium`; отступы названия:
  `16.dp` слева, сверху и справа, `8.dp` снизу;
- под названием расположен `Row` с иконкой `ic_grain` (отступ слева `16.dp`)
  и числом доступных курсов стилем `labelMedium` (отступ слева `8.dp`).

Иконка из точек и число находятся на одной строке, выравнивание —
`Alignment.CenterVertically`.

<img src="docs/screenshots/Courses.png" width="300" alt="Курсы: двухколоночная сетка карточек тем с обложками, русскими названиями и числом курсов">

<img src="docs/screenshots/Courses_bottom.png" width="300" alt="Курсы: нижняя часть сетки — «Образ жизни», «Музыка», «Живопись», «Фотография», «Физика», «Технологии»">

При прокрутке сетки через `uiautomator dump` подтверждены все 24 названия
тем и значения количества курсов из `DataSource`.

## Сборка

Требуются Android SDK с платформой 37 и build-tools 36.0.0 и JDK 17 или новее.
Если `JAVA_HOME` и `ANDROID_HOME` настроены, из корня репозитория в Windows:

```powershell
foreach ($project in "Affirmations", "Courses") {
    Push-Location $project
    .\gradlew.bat assembleDebug --console=plain
    Pop-Location
}
```

В Linux / macOS используется `./gradlew assembleDebug`. Готовый APK
появляется в `<Проект>/app/build/outputs/apk/debug/app-debug.apk`.
Оба проекта также открываются в Android Studio через «Файл → Открыть».

## Установка и запуск

```powershell
adb install -r Affirmations\app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.example.affirmations/.MainActivity

adb install -r Courses\app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.example.courses/.MainActivity
```

## Результаты проверки

| Проверка | Результат |
|---|---|
| `Affirmations: assembleDebug` | BUILD SUCCESSFUL |
| `Courses: assembleDebug` | BUILD SUCCESSFUL |
| `aapt dump badging` | У обоих APK: `sdkVersion:'24'`, `targetSdkVersion:'34'`, `compileSdkVersion='37'` |
| «Аффирмации» на эмуляторе Android 8.0 | Карточки содержат фото и русский текст; прокрутка открывает все 10 утверждений |
| «Курсы» на эмуляторе Android 8.0 | Сетка из двух столбцов; все 24 русские темы и количества курсов доступны прокруткой |

Скриншоты в `docs/screenshots` сняты с эмулятора Android 8.0.0 (API 26) после
установки итоговых сборок. Источники учебных изображений перечислены в
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
