# PreviewKit

Автогенерация Compose-превью для KMP/Android-модулей: помечаешь content-composable
аннотацией `@WithPreview` — при сборке KSP строит mock-фабрики для всех моделей из его
параметров и `@Preview`-обёртки под все поверхности проекта. Ноль ручных sample-классов.

## Быстрый старт

```kotlin
@WithPreview
@Composable
internal fun MyScreen(
    modifier: Modifier = Modifier,
    uiState: MyUiModel,
    onAction: (MyAction) -> Unit,
)
```

Собрать модуль — всё. В `build/generated/ksp` появятся mock-фабрики моделей
(`previewMyUiModel(variant)`), `@Preview`-обёртки под все поверхности проекта
и `MyScreenAllVariantsPreview` со всеми вариантами данных.

## Подключение

```kotlin
// settings.gradle.kts
pluginManagement { repositories { mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google { ... }; mavenCentral() } }

// build.gradle.kts модуля (обычно через convention-плагин проекта)
plugins {
    id("org.jetbrains.kotlin.multiplatform") version "..."
    id("org.jetbrains.kotlin.plugin.compose") version "..."
    id("org.jetbrains.compose") version "..."
    id("io.github.artofpaganini.previewkit") version "0.1.7"
}

import com.previewkit.gradle.PreviewToolkitExtension
configure<PreviewToolkitExtension> {
    enabled.set(true)
    defaultBox.set("...")                       // опционально
    kspArg("previewkit.registry", "...")        // реестр multipreview-аннотаций
}
```

Требования: compose-runtime и tooling-preview в зависимостях модуля. KMP-модуль
(с metadata-компиляцией) поддержан из коробки: по умолчанию в metadata/commonMain
генерируются фабрики и обёртки; явный `previewkit.generate=AUTO` — двухраундная
схема с фабриками без обёрток в metadata (подробности и ограничения в
«Изменения 0.1.6»). Android-only модуль (`com.android.library`/
`com.android.application`) тоже работает без настройки: фабрики и обёртки
генерируются в debug-варианте.

## Свои аннотации поверхностей и бокс проекта

Во что заворачивается превью экрана — регулируется реестром: скелет обёртки
генерируется по аннотациям реестра, каждая поверхность несёт свой `boxFqn`
(тема/бокс твоего проекта):

```kotlin
// 1. Реестр поверхностей проекта - class с @PreviewKitAnnotations,
//    внутри - мультипревью-аннотации; поверхности помечены @PreviewSurface
@PreviewKitAnnotations
class MyProjectPreviewRegistry {

    @Target(AnnotationTarget.FUNCTION)
    @PreviewSurface(id = "panel", boxFqn = "com.myproject.ui.preview.MyPreviewBox")
    @Preview(name = "My Panel", showBackground = true)
    annotation class PreviewMyPanel

    @Target(AnnotationTarget.FUNCTION)
    @Preview(name = "My Item", showBackground = true)
    annotation class PreviewMyItem          // не-surface: завернётся в defaultBox
}

// 2. Wiring - FQN реестра + бокс по умолчанию для не-surface аннотаций
configure<PreviewToolkitExtension> {
    kspArg("previewkit.registry", "com.myproject.ui.preview.MyProjectPreviewRegistry")
    kspArg("previewkit.defaultBox", "com.myproject.ui.preview.MyPreviewBox")
    kspArg("previewkit.namePrefix", "My")   // опционально: нейминг генерации
}
```

Генератор на каждую `@WithPreview`-функцию выпустит по одной preview-функции
на каждую аннотацию реестра (surface — в своём `boxFqn`, остальные — в
`defaultBox`) + CombinedPreview. Хочешь другой скелет — правишь бокс, код
генерации не меняется.

## Управление

| Действие | Как |
|---|---|
| Включить/выключить превью в модуле | `previews { enabled = false }` в build.gradle.kts модуля |
| Другой вариант данных в обёртке | `@WithPreview(variant = 1)` |
| Особое состояние / свой стейт | рукописное `@Preview` поверх фабрики: `previewMyUiModel().copy(title = "...")` |
| Все варианты данных рядом | автоматически: `MyScreenAllVariantsPreview` (`@PreviewParameter` по провайдеру) — для экранов с одним обязательным model-параметром |
| Модель вне графа параметров | `@PreviewMock` на классе; исключить — `@PreviewMockIgnore` |
| Неподдерживаемый параметр | в обёртке ставится заглушка `param = TODO("PreviewKit: собери это руками: <причина>")` с комментарием-причиной над строкой аргумента; вернуть старый пропуск обёртки — `previewkit.unsupportedStub=false` |
| Отчёт покрытия превью | `./gradlew previewCoverageReport`: по модулям — сгенерированные обёртки, unsupported-записи (функция.параметр -> причина) и private/local-цели; файл: `build/reports/previewkit-coverage.txt` |
| Форс-переген модуля | кнопкой Regenerate Previews в IDE или `./gradlew :module:kspAndroidMain` |

## Моки по типам

Порядок разрешения: SPI `TypeMockProvider` -> `previewMock.factories` (DSL
`typeFactory`) -> встроенные типы (`Color`, `Dp`, `TextUnit`, `Shape`, `Brush`,
`Painter`, `ImageVector`, Int с `@DrawableRes`/`@StringRes`/`@ColorRes`) ->
сгенерированные фабрики -> SPI `PreviewArgProvider` -> примитивы/коллекции/enum/sealed/value
class -> inline-сбор data class. Явные фабрики проекта бьют встроенные подстановки:
с 0.1.5 `typeFactory` для `Color`/`Dp` перекрывает built-in значение (в 0.1.4
побеждал built-in — behavior change). Enum-ключ `Map` при отсутствии занятости
явными расширениями (`TypeMockProvider`/`typeFactory`/`PreviewArgProvider`)
разворачивается в полное покрытие entries — семантика и ограничения в
«Изменения 0.1.6».

Встроенные подстановки для графиков: `Painter` -> `ColorPainter(Color.Magenta)`,
`ImageVector` -> видимая фигура через `ImageVector.Builder` (треугольник в
viewport 24). Int с `@DrawableRes`/`@StringRes`/`@ColorRes` получает плейсхолдеры
`android.R.drawable.ic_delete` / `android.R.string.ok` / `android.R.color.holo_blue_bright`
— только в android- и JVM-раундах; в commonMain-компиляциях KMP `android.R` не
разрешается, guard проваливает цепочку дальше и тот же параметр остаётся скаляром
`variant + N` — слепой `android.R.*` в commonMain не пишется. Int с нераспознанной
`androidx.annotation.*Res`-аннотацией (`@DimenRes`, `@LayoutRes`, ...) — Unsupported
с причиной в android- и JVM-раундах. В commonMain-раунде KMP аннотации
`androidx.annotation.*Res` процессору не видны (KSP отдаёт их как error-типы):
параметр остаётся скаляром `variant + N`, фабрика модели генерируется, поведение
не меняется. В android- и JVM-раундах модель с таким параметром не получает фабрику
(warn в авто-скане; `@PreviewMock` на такой модели — KSP error), обязательный
параметр обёртки получает TODO-заглушку, а при `previewkit.strict=true` — ошибка
сборки. Встроенные `Painter`/`ImageVector`/resId
стоят в цепочке раньше SPI `PreviewArgProvider` — провайдер не увидит эти типы.

Свой тип (например `android.net.Uri`): реализуй `TypeMockProvider`, зарегистрируй в
`META-INF/services` — модуль берёт мок из твоего провайдера.

Данные детерминированные: `variant: Int` сдвигает все поля (строки — слова из словаря,
коллекции — 2 различающихся элемента). Обёртки зовут `variant = 0`.

## SPI-провайдеры: подключение и mockProviders

classpath артефакта с провайдерами обязан попасть в **ksp-конфигурацию**
процессора, а не в `implementation` — процессор видит только classpath ksp-задачи.
Ручная зависимость (`kspDebug(project(":my-providers"))`,
`kspCommonMainMetadata(...)` и т.п.) работает на старом KSP; на AGP 9.5.3 +
KSP 2.3.14 процессорный classpath — отдельные `ksp<Variant>...ProcessorClasspath`
конфигурации, используй DSL. В не-KMP модулях DSL кладёт артефакт в те же
конфигурации, что и процессор (debug-варианты android); в KMP — во ВСЕ
ksp*-конфигурации, кроме `ksp` (deprecated в KMP) и служебных `kspPlugin*`:

```kotlin
previewToolkit {
    mockProviders(":my-providers")                          // project-артефакт
    mockProviders("com.example:preview-providers:1.0")      // или maven-координаты
}
```

Провайдеры загружаются через ServiceLoader: файл
`META-INF/services/com.previewkit.config.TypeMockProvider` (или
`...PreviewArgProvider`) с FQN класса провайдера. Найденные провайдеры логируются
в info-логе KSP (`PreviewKit: SPI TypeMockProvider(s): ...`). Провайдер может
вызываться дважды на один тип (probe занятости enum-ключа `Map` + прежний цикл
генерации) — провайдер обязан быть чистой функцией без побочных эффектов.

`typeFactory` — escape hatch без SPI-модуля: точечная фабрика для типа:

```kotlin
previewToolkit {
    typeFactory("androidx.compose.ui.unit.Dp", "com.myproject.preview.previewDp")
    typeFactory("android.net.Uri", "com.myproject.preview.previewUri")
}
```

Фабрика — обычная top-level функция, возвращающая тип; вызов подставляется на место
параметра. Приоритет: SPI `TypeMockProvider` -> `typeFactory` -> встроенные типы.

## Кастомные провайдеры: typeArgumentFqns и StateFlow

Движок не знает про `StateFlow` и другие generic-холдеры — но провайдер может добавить их сам.
Каждый SPI-провайдер получает `ProviderContext.typeArgumentFqns` — FQN type-arguments типа,
который разрешается прямо сейчас: для `StateFlow<User>` это `["<пакет>.User"]`, у не-generic
типов список пустой. Свойство имеет тело по умолчанию (`emptyList()`), поэтому провайдеры,
написанные под 0.1.3, работают без изменений.

Пример — поддержка `StateFlow` внешним `TypeMockProvider`:

```kotlin
class StateFlowMockProvider : TypeMockProvider {
    override fun mockCall(typeFqn: String, context: ProviderContext): CodeBlock? {
        if (typeFqn != "kotlinx.coroutines.flow.StateFlow") return null
        val elementFqn = context.typeArgumentFqns.firstOrNull() ?: return null
        val elementFactory = context.factoryFor(elementFqn) ?: return null
        return CodeBlock.of(
            "%M { %M(%M(variant = " + context.variantExpr + ")) }",
            MemberName("androidx.compose.runtime", "remember"),
            MemberName("kotlinx.coroutines.flow", "MutableStateFlow"),
            elementFactory,
        )
    }
}
```

Имена `remember`/`MutableStateFlow` передаются через `%M` (`MemberName`) — KotlinPoet сам добавит
импорты в сгенерированный файл; сырой текст в шаблоне импортов не даёт.

Регистрация — файл `META-INF/services/com.previewkit.config.TypeMockProvider` с именем класса
провайдера. Встроенная ветка StateFlow в движок не добавлялась сознательно: мок-значение элемента
проектного типа знает только проект, поэтому холдер собирается его провайдером. `PreviewArgProvider`
получает тот же контекст при разрешении каждого параметра.

Важно про область применения: провайдер вызывается и когда холдер — **поле собираемой модели**.
Фабрика модели — плоская (не-composable) функция: `remember` в ней невалиден, такой код падает с
`@Composable invocation error` уже без диагностики KSP. Поэтому StateFlow-провайдер надёжен только
для **параметров композаблов** — обёртки всегда генерируются в composable-контексте. Различение
контекста на стороне `ProviderContext` (чтобы провайдер сам мог вернуть `null` для полей моделей) —
отдельное решение по API, сейчас его нет.

## Режимы

- `previewkit.strict=true` — неподдерживаемый тип параметра становится ошибкой сборки
  вместо заглушки; заглушки в этом режиме не применяются.
- `previewkit.unsupportedStub` (включён по умолчанию; отключение —
  `previewkit.unsupportedStub=false`) — обёртка генерируется, а для неподдерживаемого
  обязательного параметра ставится заглушка `TODO(...)` вместо пропуска всей обёртки;
  манифест unsupported-записей пишется в обоих режимах. `previewkit.strict=true` старше
  флага: при strict обёртка по-прежнему не генерируется, сборка падает.
- Лямбда с не-Unit возвратом (`() -> X`, в т.ч. suspend и с ресивером) всегда получает
  тело `{ TODO("PreviewKit: собери это руками") }` — пустая лямбда для такого возврата
  не компилируется.

## Breaking changes 0.1.5

Без правок с твоей стороны сгенерированный вывод для тех же моделей меняется:

1. **Приоритет override'ов:** `previewMock.factories` (DSL `typeFactory`) теперь
   бьют built-ins — параметр `Color`/`Dp`/`TextUnit`/`Shape`/`Brush` с
   зарегистрированной фабрикой получает фабрику вместо `Color.Magenta`/`16.dp`.
2. **resId-Int'ы в android-раундах:** `@DrawableRes`/`@StringRes`/`@ColorRes` Int
   теперь получает `android.R.*` плейсхолдер вместо `variant + N`.
3. **Нераспознанные `androidx.annotation.*Res`** (`@DimenRes`, ...) в android- и
   JVM-раундах: вместо мусорного `variant + N` — Unsupported. Обёртка получает
   TODO-заглушку, модель не получает фабрику; `@PreviewMock` на такой модели —
   KSP error, и `previewkit.strict=true` тоже делает это ошибкой сборки. В
   commonMain-раунде KMP без изменений (скаляр `variant + N`).
4. **Painter/ImageVector:** вместо TODO-заглушек — `ColorPainter(Color.Magenta)`
   и иконка через `ImageVector.Builder`.

## Изменения 0.1.7

- Библиотечный код не менялся с 0.1.6 — релиз несёт инфраструктурные изменения:
  CI-воркфлоу (Build, Publish, Release IDE plugin) переведены с macOS-раннеров
  на ubuntu-latest (hosted macOS-раннеры не выдавали машину и умирали в очереди,
  actions/runner#4833), добавлен гейт `publish-local-check` — `publishToMavenLocal`
  на linux с проверкой, что Apple-варианты попали в module-метаданные и klib'ы.
- Фикс IDEA-плагина: ожидаемые пути сгенерированных превью строятся от каталога
  Gradle-модуля, а не от content roots (KMP source-set модули имеют
  content root `src/<sourceSet>`).

## Изменения 0.1.6

- **`previewkit.generate` без значения — FACTORIES_AND_WRAPPERS, как в 0.1.5.**
  AUTO остаётся явным режимом two-round-схемы: metadata/JVM/iOS-раунды ->
  FACTORIES_ONLY, android-раунды -> WRAPPERS_ONLY. Известное ограничение:
  per-target android-раунды KMP-модулей процессором не подключаются (KMP
  генерирует только в metadata-раунде) — подключение в бэклоге 0.1.6.
  Android-only модулям явный AUTO не включать: единственный debug-раунд там
  даст обёртки без фабрик — такому модулю подходит дефолт FACTORIES_AND_WRAPPERS.
  Обёртки в metadata/commonMain KMP-модуля нужны прямо сейчас — задай
  `previewkit.generate=FACTORIES_AND_WRAPPERS` явно (аргумент применяется ко
  всем раундам модуля). Неизвестное значение аргумента по-прежнему даёт
  FACTORIES_AND_WRAPPERS.
- **Golden-харнесс:** `previewkit-golden-factories` — эталон полного
  FACTORIES_AND_WRAPPERS-вывода JVM-раунда (фабрики + обёртка + unsupported-
  манифест). Регрессионный замок FACTORIES_ONLY-вывода — отдельный модуль
  `previewkit-golden-factories-only` с явным `previewkit.generate=FACTORIES_ONLY`
  и своей директорией эталонов (только фабрики, без обёртки и манифеста);
  фикстуры он шарит с `previewkit-golden-factories`. Обёртки и манифест
  android-раунда — под эталонами `previewkit-golden-wrappers`
  (FACTORIES_AND_WRAPPERS, Android debug).
- **`Map` с enum-ключом — полное покрытие entries.** `Map<EnumType, V>` в
  свободном состоянии разворачивается в `mapOf(EnumType.entries[0] to ...,
  EnumType.entries[1] to ...)` — по одной записи на каждый entry вместо
  `collectionSize` случайных записей; значения варьируются по индексу entry.
  Потребитель с `map.getValue(entry)` перестаёт падать `NoSuchElementException`
  в превью. Приоритет расширений сохранён: если ключ занят SPI
  `TypeMockProvider`, `previewMock.factories` (DSL `typeFactory`) или SPI
  `PreviewArgProvider`, работает прежний цикл `collectionSize`-записей;
  собственная сгенерированная фабрика enum занятостью не считается. Ограничения:
  enum без entries — прежний Unsupported (`Map key[0]: enum 'X' has no entries`);
  enum больше 64 entries — прежний цикл (потолок против `MethodTooLargeException`;
  суммарный бюджет вложенных `Map` по цепочке — 512 пар, сверх — прежний цикл). Действует
  для `mapOf`, `mutableStateMapOf` и typealias-ключей.

## Изменения 0.1.5

- **Новая цепочка приоритетов override'ов:** SPI `TypeMockProvider` ->
  `previewMock.factories` (DSL `typeFactory`) -> встроенные типы —
  behavior change вынесен в блок Breaking changes выше; эталоны вывода
  зафиксированы golden-тестами.
- **Новые built-ins:** `Painter` -> `ColorPainter(Color.Magenta)`,
  `ImageVector` -> видимая фигура через `ImageVector.Builder`, Int с
  `@DrawableRes`/`@StringRes`/`@ColorRes` -> валидные `android.R.*` плейсхолдеры.
  Android-плейсхолдеры эмитятся только при разрешимом `android.R` в текущей
  компиляции: в commonMain-компиляциях KMP — fall through (scalar Int), в
  android-компиляциях — реальный ресурс. `ColorPainter` лежит в
  `androidx.compose.ui.graphics.painter`; если класс не разрешается,
  `Painter` деградирует в Unsupported-заглушку, а не ломает сборку.
- **Int с нераспознанной `androidx.annotation.*Res`-аннотацией** (`@DimenRes`,
  `@LayoutRes`, ...) — Unsupported с причиной в любом раунде; подробности
  strict/@PreviewMock — в блоке Breaking changes выше (раньше молча печатался
  мусор `variant + N` — ловушка из ревью).
- **DSL `previewToolkit.mockProviders(...)`** — явное добавление артефакта(ов)
  SPI-провайдеров в процессорные ksp-конфигурации модуля, те же, что и у процессора
  (project-путь или `group:artifact:version`). Classpath провайдера обязан быть в
  ksp-конфигурации, не в `implementation`. Найденные ServiceLoader-провайдеры
  логируются при прогоне процессора.
- **Android-only модули поддержаны из коробки:** `com.android.library`/
  `com.android.application` без KMP генерируют фабрики и обёртки в debug — раньше
  такой модуль не конфигурировался вовсе: плагин требовал конфигурацию
  `kspCommonMainMetadata`, существующую только в KMP.
- **KMP: per-target ksp-задачи** (`kspKotlinJvm`, `kspKotlinIosSimulatorArm64`,
  `kspDebugKotlin`) получают зависимость от metadata-генерации — раньше
  multi-target KMP-модуль падал с implicit-dependency валидацией Gradle.
- **Samples в CI:** `previewkit-sample` (KMP, jvm+iOS) починен под актуальный id
  плагина, добавлен `previewkit-sample-android` (com.android.library, AndroidX
  compose без CMP-артефактов; CI-проверка dependency-отчётом, что CMP не
  притянулся). Оба собираются в `build.yml`.
- **Golden-харнесс:** `previewkit-golden-factories` (JVM) и
  `previewkit-golden-wrappers` (com.android.library) — детерминированная сетка
  эталонов сгенерированного вывода (фабрики, обёртки, unsupported-манифест) на
  всю цепочку приоритетов; `./gradlew build` в CI диффит вывод против эталонов.
- Версия 0.1.5.

## Изменения 0.1.4

- `ProviderContext.typeArgumentFqns: List<String>` — FQN type-arguments первого уровня типа,
  который движок разрешает сейчас (для `State<List<Int>>` у провайдера `State` —
  `["kotlin.collections.List"]`); type-alias разворачивается до реального типа. Тело по умолчанию
  сохраняет бинарную совместимость с провайдерами 0.1.3. Встроенной ветки
  StateFlow в движке нет — generic-холдер добавляется внешним провайдером (см. секцию выше).
- Value class с private/protected конструктором больше не собирается (Unsupported; internal
  в своём модуле — собирается), симметрично data class с 0.1.3: раньше вместо фабрики
  печатался код, который не компилировался.
- Внутренний рефакторинг генератора: контекст вложенности `TypeScope` вместо пучка параметров
  и таблица типов вместо трёх `when` в разрешении аргументов. Вывод для существующих типов
  не изменился — сверено диффом сгенерированного кода на регресс-фикстурах.

## Изменения 0.1.3

- `@WithPreview` на member- и extension-функциях, а также на повторяющихся целях в одном
  пакете (перегрузки), скипается с записью в манифест (`skipped_function`) — раньше такие
  цели печатали сломанные обёртки (вызов без ресивера) или валили KSP-прогон
  (`FileAlreadyExistsException`).
- Несобираемая модель больше не тянет за собой некомпилирующийся код: её фабрика не
  генерируется, параметр обёртки получает заглушку `TODO(...)` с причиной и запись в
  манифесте — как для обычного unsupported-параметра. Sealed-модель скипается целиком,
  если хоть один concrete не собирается.
- Data class с private/protected конструктором не собирается (Unsupported);
  internal-конструктор в своём модуле — собирается.
- Параметр-typealias разворачивается до реального типа (важно под KSP2), аргументы
  подставляются по именам параметров алиаса (`StringMap<T> = Map<String, T>` работает).
- Gradle-плагин резолвит свои артефакты по опубликованным координатам
  `io.github.artofpaganini:previewkit-annotations|previewkit-ksp:<версия сборки>` —
  раньше указывал на несуществующую группу и захардкоженную 0.1.0.

## Release

Сгенерированное превью недостижимо из production-кода — R8 вырезает его из release,
ресурсы снимаются shrinker'ом. Манифест unsupported-записей — текстовый файл в
`build/generated`, в артефакты не пакуется.

## Ограничения

Генератор строит фейковые данные для: data class, enum, sealed interface/class
(перебор наследников), value class, object, коллекции, лямбды, примитивы/String,
compose-типы и аннотированные ресурсы.

Не собирает (фабрика модели не генерируется, параметр обёртки получает заглушку
`TODO(...)` с причиной; запись в манифесте подсвечивает IDE-плагин, причина также в
warn-логе KSP):
- обычный class, который нельзя создать конструктором (билдер/фабрика) — превью
  пишется руками;
- data class с private/protected конструктором (internal в своём модуле — собирается);
- value class с private/protected конструктором (internal в своём модуле — собирается);
- тип с неразрешимым/неподдерживаемым полем — скип каскадом: не собирается и модель,
  которая держит это поле в обязательном параметре.

Граф моделей собирается на глубину 15: типы глубже фабрик не получают — параметр
с таким типом превратится в заглушку и попадёт в манифест.

- рендер превью — только Android (Android Studio); iOS generated-код не видит.

## IDEA-плагин (Android Studio)

`previewkit-idea` — плагин под Android Studio **2024.3+** (IntelliJ Platform 243-линейка):

- гаттер-иконка у `@WithPreview`-composable -> переход к сгенерированному
  `<Name>Preview.kt` (ищется в `build/generated/ksp/android/androidMain/kotlin` и
  `build/generated/ksp/metadata/commonMain/kotlin` модуля; нет файла — уведомление);
- правый клик по модулю/папке в Project view или по коду -> **Regenerate Previews**:
  перегенерирует только выбранный модуль (`./gradlew :module:kspAndroidMain` от корня
  его билда; plain-Android — каскадом `kspDebugKotlin`, если `kspAndroidMain` в модуле
  нет); соседние модули не запускаются; по завершении — уведомление (успех; при ошибке —
  реальный блок "What went wrong" из вывода gradle); повторный клик во время выполнения
  безопасен (single-flight, "уже выполняется");
- правый клик (Project view/редактор) -> **Preview Coverage Report** — запускает отчёт
  покрытия (`previewCoverageReport`) и открывает результат в редакторе;
- инспекция: неподдерживаемый параметр подсвечивается по манифесту последней генерации,
  quick-fix **Remove @WithPreview**; `@WithPreview` на private-функции — предупреждение;
- шорткаты: `Ctrl+Alt+P` — Regenerate Previews, `Ctrl+Alt+Shift+P` — Preview Coverage
  Report;
- включённые/standalone-билды (`includeBuild`) поддерживаются: действие запускается от
  корня своего билда (walk-up до `settings.gradle[.kts]` от каталога модуля);
- запуск тасков — всегда прямой вызов `./gradlew` от корня билда (на любой
  поддерживаемой версии студии).

### Установка и обновление

1. **Из диска** (ручной): скачать zip из
   [Releases](https://github.com/Artofpaganini/ComposePreviewKit/releases)
   или собрать `./gradlew :previewkit-idea:buildPlugin` -> Install Plugin from Disk.
2. **Полуавтомат (рекомендуется)**: в AS один раз — Settings -> Plugins -> шестерёнка ->
   **Manage Plugin Repositories** -> добавить
   `https://raw.githubusercontent.com/Artofpaganini/ComposePreviewKit/master/previewkit-updatePlugins.xml`
   -> плагин появляется во вкладке Marketplace и обновляется из студии.
3. Релиз: тег `plugin-v*` (или кнопка workflow) — CI собирает zip и прикладывает к
   Release; для update-репозитория перезаписать `releases/previewkit-idea-*.zip` одним
   коммитом.

## Состав

| Модуль | Назначение |
|---|---|
| `previewkit-annotations` | `@WithPreview`, `@PreviewMock`, `@PreviewMockIgnore`, `@ConsiderForPreviewMock`, `@PreviewSurface`, `@PreviewKitAnnotations` |
| `previewkit-ksp` | KSP-процессор: сбор моделей, генерация mock-фабрик, `@Preview`-обёрток и манифеста unsupported-записей |
| `previewkit-config-api` | SPI-контракты: `TypeMockProvider`, `PreviewArgProvider`, `FakerSource` |
| `previewkit-gradle` | Переносимый плагин `io.github.artofpaganini.previewkit` (DSL `previewToolkit`) + таск `previewCoverageReport` |
| `previewkit-idea` | IDEA/Android Studio плагин: гаттер, Regenerate Previews, инспекции |
| `previewkit-golden-factories` / `-factories-only` / `-wrappers` / `-provider` | Golden-харнесс: фикстуры, тестовый SPI-провайдер, эталоны FACTORIES_AND_WRAPPERS-вывода (JVM, Android debug) и FACTORIES_ONLY-вывода (JVM) |
| `previewkit-sample` | Standalone KMP-песочница (jvm + iOS) |
| `previewkit-sample-android` | Standalone android-only песочница (com.android.library + AndroidX compose, SPI-провайдер через mockProviders) |
