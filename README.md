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

Собрать модуль или запустить `./gradlew :module:generatePreviews` — всё. Результат
публикуется в `build/previewkit/`: mock-фабрики моделей (`previewMyUiModel(variant)`)
в `factories/`, `@Preview`-обёртки под все поверхности проекта и
`MyScreenAllVariantsPreview` со всеми вариантами данных в `wrappers/`.

Реестр поверхностей настраивать не нужно: без `previewToolkit.registry` обёртки строятся
по штатному реестру PreviewKit из коробки — 6 форм-факторов
(`MyScreenCompactPortraitPreview` ... `MyScreenFoldLandscapePreview`) + `MyScreenAllVariantsPreview`.
Свои поверхности — «Свои аннотации поверхностей и бокс проекта»; выбор подмножества поверхностей
одной аннотацией — «Выбор поверхностей (type)».

Что сгенерировано — в отчёте `build/reports/previewkit/generation-{factories,wrappers}.tsv`
(статусы written/updated/unchanged/removed/skipped по каждому файлу). Сводка в консоли
честная: слово «generated» печатается только когда файлы реально записаны, иначе
«no changes» или «nothing to generate» с причиной.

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
    id("io.github.artofpaganini.previewkit") version "0.1.9"
}

import com.previewkit.gradle.PreviewToolkitExtension
configure<PreviewToolkitExtension> {
    enabled.set(true)                            // гейт генерации, default true
    gateArgName.set("previewkit.enabled")        // имя gradle-свойства гейта, default "previewkit.enabled"
    strict.set(false)                            // нерезолвленный реестр = ошибка сборки, default false
    registry.set("...")                          // FQN реестра multipreview-аннотаций
    defaultBox.set("...")                        // бокс для аннотаций без boxFqn
    namePrefix.set("")                           // префикс имён сгенерированных обёрток
    nameSuffixes.set(emptyList())                // суффиксы имён обёрток
    collectionSize.set(2)                        // размер list-хелпера, default 2
    providerVariants.set(3)                      // число вариантов данных, default 3
    unsupportedStub.set(true)                    // TODO-заглушка вместо пропуска обёртки
    typeFactory("android.net.Uri", "com.myproject.preview.previewUri")
    mockProviders(":my-providers")
    kspArg("previewkit.anything", "...")         // escape hatch: произвольный ksp-арг
}
```

Gradle-свойство бьёт DSL: `-Ppreviewkit.enabled=false` выключает генерацию целиком
(имя свойства — `gateArgName`), `-Ppreviewkit.enabled.strict=true` включает strict.
Значение парсится строго: свойство с опечаткой (не `true`/`false`) откатывается к
DSL-значению, а не молча выключает генерацию.

Требования: compose-runtime и tooling-preview в зависимостях модуля. KMP-модуль
(с metadata-компиляцией) поддержан плагином двухраундной схемой без настройки:
metadata-раунд KSP выпускает фабрики (FACTORIES_ONLY), android-раунд — обёртки
(WRAPPERS_ONLY); таски `publishPreviewKitFactories`/`publishPreviewKitWrappers`
публикуют результат в `build/previewkit/{factories,wrappers}`, оттуда его читают
компиляции. Android-only модуль (`com.android.library`/`com.android.application`)
работает без настройки: фабрики и обёртки генерируются в debug-варианте, механика
не менялась. KMP-модуль без android-таргета (jvm/iOS-only) получает только фабрики —
обёртки выпускает android-раунд, без него `generatePreviews` ограничивается
`publishPreviewKitFactories`. Android-таргет в KMP подключается плагином
`com.android.kotlin.multiplatform.library`, применённым до PreviewKit: legacy-стиль
`androidTarget()` и flavors не поддержаны — плагин падает с понятной ошибкой
(таска `kspAndroidMain` нет).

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
    registry.set("com.myproject.ui.preview.MyProjectPreviewRegistry")
    defaultBox.set("com.myproject.ui.preview.MyPreviewBox")
    namePrefix.set("My")                    // опционально: нейминг генерации
}
```

Генератор на каждую `@WithPreview`-функцию выпустит по одной preview-функции
на каждую аннотацию реестра (surface — в своём `boxFqn`, остальные — в
`defaultBox`) + CombinedPreview. Хочешь другой скелет — правишь бокс, код
генерации не меняется.

## Выбор поверхностей (type)

Одна `@WithPreview` может ограничить набор генерируемых поверхностей списком типов —
параметр `type` принимает значения enum `PreviewType`:

```kotlin
@WithPreview(type = [PreviewType.COMPACT_LANDSCAPE, PreviewType.TABLET_LANDSCAPE, PreviewType.FOLD_LANDSCAPE])
@Composable
internal fun MyScreen(
    modifier: Modifier = Modifier,
    uiState: MyUiModel,
)
```

Значения enum `com.previewkit.annotation.PreviewType`: `COMPACT_PORTRAIT`, `COMPACT_LANDSCAPE`,
`TABLET_PORTRAIT`, `TABLET_LANDSCAPE`, `FOLD_PORTRAIT`, `FOLD_LANDSCAPE`.

Семантика:

- `type` пуст (не задан) — полный каталог, как раньше: все аннотации реестра + CombinedPreview.
- `type` непуст — по одной preview-функции на каждую листовую аннотацию выбранных типов, в порядке
  реестра; повторы схлопываются. Составные записи реестра, сурфейсы и CombinedPreview не эмитятся:
  на выбор `[COMPACT_LANDSCAPE, TABLET_LANDSCAPE, FOLD_LANDSCAPE]` — ровно три функции
  `MyScreenCompactLandscapePreview`, `MyScreenTabletLandscapePreview`, `MyScreenFoldLandscapePreview`.
- `MyScreenAllVariantsPreview` генерируется по прежнему условию — один обязательный параметр-модель —
  и от `type` не зависит; фабрики моделей не меняются.

Лист — аннотация реестра, помеченная `@PreviewDevice(<PreviewType>)` и несущая прямой `@Preview`
(так устроены штатные аннотации из коробки). Маркер без `@Preview` — ошибка конфигурации при
strict=true; при strict=false — warning, запись выбрасывается, каталог деградирует.

Не путать: `type` в `@WithPreview` выбирает форм-факторы обёрток (листы реестра), а `typeFactory`
из `previewToolkit` — это мок для типа параметра композабла; они никак не связаны.

### Штатный реестр из коробки

Без `previewToolkit.registry` (пусто/не задан) модуль получает штатный реестр PreviewKit: шесть
листовых аннотаций `com.previewkit.annotation` — `PreviewCompactPortrait` ... `PreviewFoldLandscape`
(+ AllVariants при одном обязательном параметре-модели; CombinedPreview нет — вместо него листы).
`defaultBox` применяется и к штатным листам; `namePrefix` в штатном режиме по умолчанию `Preview`,
поэтому обёртки называются `MyScreenCompactPortraitPreview` ... `MyScreenFoldLandscapePreview`;
явный `previewToolkit.namePrefix` побеждает. В 0.1.8 модуль без реестра получал одну голую
`MyScreenPreview` — см. «Изменения 0.1.9».

Заданный реестр заменяет штатный целиком — проектные поверхности работают как раньше. Штатные
листы публичные: их можно перечислить в своём реестре рядом со своими поверхностями, замена
целиком не нужна:

```kotlin
@PreviewKitAnnotations(
    PreviewCompactPortrait::class,      // штатный лист
    PreviewFoldLandscape::class,        // штатный лист
    PreviewMyPanel::class,              // своя поверхность
)
class MyProjectPreviewRegistry
```

Вернуть для экрана одно превью — свой реестр с одной записью либо `type = [PreviewType.COMPACT_PORTRAIT]`.

### Ошибки значений type

Тип без листовой записи в реестре (в проектном реестре — когда на листах нет маркеров
`@PreviewDevice`):

- `previewkit.strict=true` — ошибка KSP с символом функции («type 'X' has no leaf entry in
  registry» с подсказкой, какой лист дописать); ничего не публикуется, прежний вывод на диске цел;
- `previewkit.strict=false` — warning, тип пропускается, в unsupported-манифест пишется запись
  `unsupported_preview_type` (видна в `previewCoverageReport`).

Если каталог уже degraded (реестр не разрешился), `type` игнорируется с warning, а функция
получает fallback-обёртку (одна голая `@Preview`) — как в 0.1.8.

## Управление

| Действие | Как |
|---|---|
| Включить/выключить превью в модуле | `previewToolkit { enabled = false }` в build.gradle.kts модуля; gradle-свойство `-Ppreviewkit.enabled=false` бьёт DSL |
| Другой вариант данных в обёртке | `@WithPreview(variant = 1)` |
| Особое состояние / свой стейт | рукописное `@Preview` поверх фабрики: `previewMyUiModel().copy(title = "...")` |
| Все варианты данных рядом | автоматически: `MyScreenAllVariantsPreview` (`@PreviewParameter` по провайдеру) — для экранов с одним обязательным model-параметром |
| Модель вне графа параметров | `@PreviewMock` на классе; исключить — `@PreviewMockIgnore` |
| Неподдерживаемый параметр | в обёртке ставится заглушка `param = TODO("PreviewKit: собери это руками: <причина>")` с комментарием-причиной над строкой аргумента; вернуть старый пропуск обёртки — `previewToolkit { unsupportedStub.set(false) }` |
| Отчёт последней генерации | `build/reports/previewkit/generation-{factories,wrappers}.tsv` — статусы written/updated/unchanged/removed/skipped по каждому файлу; пишется последним, служит маркером завершённого коммита |
| Отчёт покрытия превью | `./gradlew previewCoverageReport`: по модулям — сгенерированные обёртки, unsupported-записи (функция.параметр -> причина), private/local-цели и неподдерживаемые значения type (функция -> причина); файл: `build/reports/previewkit-coverage.txt` |
| Форс-переген модуля | `./gradlew :module:generatePreviews` (оба раунда + публикация; plain-Android — `./gradlew :module:previews`) |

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
с причиной в android- и JVM-раундах. В commonMain-раунде KMP эти аннотации видны
процессору только если `androidx.annotation` резолвится в commonMain (по умолчанию не
резолвится — KSP отдаёт error-типы): без резолва параметр остаётся скаляром
`variant + N`, фабрика модели генерируется, поведение не меняется; если резолвится —
Unsupported с рецептом, как в android-мире. В android- и JVM-раундах модель с таким параметром не получает фабрику
(warn в авто-скане; `@PreviewMock` на такой модели — KSP error), обязательный
параметр обёртки получает TODO-заглушку, а при `previewkit.strict=true` — ошибка
сборки. Встроенные `Painter`/`ImageVector`/resId
стоят в цепочке раньше SPI `PreviewArgProvider` — провайдер не увидит эти типы.

Свой тип (например `android.net.Uri`): реализуй `TypeMockProvider`, зарегистрируй в
`META-INF/services` — модуль берёт мок из твоего провайдера.

Тип, который не собрала ни одна ветка выше, попадает в Unsupported — причина в манифесте и
warn-логе содержит рецепт регистрации своего мока (`TypeMockProvider` или `typeFactory`).
Какие типы где собираются в каком мире компиляции — таблица и рецепты в
«Матрица типов по мирам».

Данные детерминированные: `variant: Int` сдвигает все поля (строки — слова из словаря,
коллекции — 2 различающихся элемента). Обёртки зовут `variant = 0`.

## Матрица типов по мирам

Колонки — три мира компиляций: commonMain-раунд KMP (метаданные, из него выходят фабрики
моделей), android-раунд KMP (обёртки), Android-only модуль (debug-вариант):

| Тип параметра | KMP commonMain (фабрики) | KMP android (обёртки) | Android-only |
|---|---|---|---|
| Примитивы, String, коллекции, `State*`/`SnapshotState*` | built-in | built-in | built-in |
| enum / sealed / value class / object / inline data class | built-in | built-in | built-in |
| Модель (`@PreviewMock` или из графа параметров) | сгенерированная фабрика | та же фабрика | та же фабрика |
| `Color`, `Dp`, `TextUnit`, `Shape`, `Brush`, `ImageVector` | built-in | built-in | built-in |
| `Painter` | built-in, если `ColorPainter` резолвится | то же | то же |
| `Int` + `@DrawableRes`/`@StringRes`/`@ColorRes` | скаляр `variant + N` (`android.R` недоступен) | built-in `android.R.*` | built-in `android.R.*` |
| `Int` + другие `androidx.annotation.*Res` | Unsupported + рецепт регистрации, если `androidx.annotation` резолвится в commonMain; иначе скаляр `variant + N` (аннотация процессору не видна) | Unsupported + рецепт регистрации | Unsupported + рецепт регистрации |
| CMP `DrawableResource` / `StringResource` | `typeFactory` (фабрика обязана жить в commonMain) или SPI | тот же override | `typeFactory` или SPI |
| Android-типы (`android.net.Uri`, ...) | - | `typeFactory` или SPI | `typeFactory` или SPI |

SPI-провайдеры (`TypeMockProvider`) стоят в цепочке выше всех override'ов — их мок действует
в любом мире, где classpath провайдера подключён к ksp-конфигурации.

### Заглушки CMP-ресурсов (KMP с compose.resources)

`DrawableResource`/`StringResource` — не built-in: без регистрации параметр остаётся
Unsupported с заглушкой TODO. Рецепт — stub-фабрика, возвращающая настоящий ресурс модуля:
руками конструктор не собрать, он помечен `@InternalResourceApi` во всех актуальных версиях CMP.

```kotlin
// commonMain модуля: ресурс проекта (src/commonMain/composeResources/) + stub-фабрики
package com.myproject.preview

internal fun previewPlaceholderDrawable(): DrawableResource = Res.drawable.preview_placeholder
internal fun previewPlaceholderText(): StringResource = Res.string.preview_placeholder

// build.gradle.kts модуля
previewToolkit {
    typeFactory("org.jetbrains.compose.resources.DrawableResource", "com.myproject.preview.previewPlaceholderDrawable")
    typeFactory("org.jetbrains.compose.resources.StringResource", "com.myproject.preview.previewPlaceholderText")
}
```

Фабрика обязана жить в commonMain: фабрики моделей собирает metadata-раунд, фабрика из
androidMain в commonMain не скомпилируется.

### Своя картинка вместо android.R-плейсхолдера (Android-only)

`@DrawableRes Int` подставляется из коробки (`android.R.drawable.ic_delete` и т.п.). Своя
картинка проекта — точечно через SPI-провайдер с фильтром по `context.parameterAnnotationFqns`:

```kotlin
class DrawableResIntProvider : TypeMockProvider {
    override fun mockCall(typeFqn: String, context: ProviderContext): CodeBlock? {
        if (typeFqn != "kotlin.Int") return null
        if ("androidx.annotation.DrawableRes" !in context.parameterAnnotationFqns) return null
        return CodeBlock.of("%T.drawable.preview_item", ClassName("com.myproject", "R"))
    }
}
```

Регистрация — файл `META-INF/services/com.previewkit.config.TypeMockProvider` с именем класса,
артефакт — через `previewToolkit { mockProviders(":my-providers") }`.

Важно: `typeFactory("kotlin.Int", ...)` бьёт по ВСЕМ `Int` — аннотации параметра в
`typeFactory` не видны. Точечно заменить только resId-Int'ы можно лишь провайдером
с фильтром по `parameterAnnotationFqns`, как выше.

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

- `previewkit.strict=true` (DSL `strict`) — неподдерживаемый тип параметра становится
  ошибкой сборки вместо заглушки; заглушки в этом режиме не применяются. Нерезолвленный
  реестр при strict=true — тоже ошибка сборки (KSP error с FQN и модулем): ничего не
  публикуется, прежний вывод на диске цел. При strict=false — fallback-обёртки с
  warning. Свойство `<gateArgName>.strict` (по умолчанию `previewkit.enabled.strict`)
  бьёт DSL.
- `previewkit.unsupportedStub` (включён по умолчанию; отключение —
  DSL `unsupportedStub.set(false)`) — обёртка генерируется, а для неподдерживаемого
  обязательного параметра ставится заглушка `TODO(...)` вместо пропуска всей обёртки;
  манифест unsupported-записей пишется в обоих режимах. `previewkit.strict=true` старше
  флага: при strict обёртка по-прежнему не генерируется, сборка падает.
- Лямбда с не-Unit возвратом (`() -> X`, в т.ч. suspend и с ресивером) всегда получает
  тело `{ TODO("PreviewKit: собери это руками") }` — пустая лямбда для такого возврата
  не компилируется.
- KSP incremental выключается точечно для двух KSP-тасков PreviewKit (процессор
  агрегирующий — инкрементальность ему не даёт выигрыша, только потерю выходов);
  другие процессоры и обычные сборки не затрагиваются. Ограничение: модуль, который
  делит ksp-таск с другим KSP-процессором, теряет incremental и для него.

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

## Изменения 0.1.9

- **Модули без реестра: пустой registry = штатный реестр** - 6 листовых обёрток (MyScreenCompactPortraitPreview...FoldLandscapePreview) + AllVariants при одном обязательном параметре-модели. В 0.1.8: одна голая MyScreenPreview, strict=true = ошибка.
- Функция `FooPreview` в таких модулях исчезает -> `Foo<Device><Orientation>Preview`; namePrefix по умолчанию Preview.
- **strict=true + пустой реестр больше не ошибка** (остаётся для неразрешимого заданного FQN
  и неразрешимого штатного держателя).
- **type:** при непустом - только листовые выбранных типов; Combined/составные/сурфейсы не эмитятся; AllVariants сохраняется; пустой type = как 0.1.8.
- **Сигнатура @WithPreview:** исходники совместимы; JVM-конструктор `(I)V` -> `(I[PreviewType;)V` бинарно несовместим для скомпилированных вызовов.
- **Расхождение версий:** аннотации 0.1.9 + процессор 0.1.8 = upgrade-ошибка на КАЖДОЙ @WithPreview (KSP 2.3.14 подставляет отсутствующий vararg) - пин одним числом. Процессор 0.1.9 + аннотации 0.1.8 = как раньше. С 0.1.9 upgrade-ошибка только по явно написанному неизвестному аргументу.
- **Новый API annotations:** PreviewType, @PreviewDevice, 6 штатных аннотаций.
- type в проектном реестре требует маркеров на листах; без них strict = «type 'X' has no leaf entry in registry».
- **Манифест v1: новый вид unsupported_preview_type** (non-strict), 7 полей, старые парсеры читают.

## Изменения 0.1.8

- **Выход генерации переехал: `build/generated/ksp` -> `build/previewkit/{factories,wrappers}`.**
  Двухраундная схема KMP стала штатной работой плагина: metadata-раунд KSP выпускает
  фабрики (FACTORIES_ONLY), android-раунд — обёртки (WRAPPERS_ONLY), переключать
  `previewkit.generate` вручную не нужно. Процессор пишет раунды в resource-канал KSP
  (объявленный выход таска — кэшируемый), Gradle-таски
  `publishPreviewKitFactories`/`publishPreviewKitWrappers` публикуют дельту в
  компилируемые каталоги. Компиляции читают `build/previewkit/`.
- **Дельта по содержимому, per-file атомарность.** unchanged-файлы не переписываются
  (mtime цел), removed чистится; каждый файл заменяется атомарно (ATOMIC_MOVE с
  fallback). Упавший раунд оставляет прежний вывод на диске. Параллельные прогоны
  защищены FileLock на модуль+раунд.
- **Отчёт генерации: `build/reports/previewkit/generation-{factories,wrappers}.tsv`**
  (формат `previewkit-generation-v1`, статусы written/updated/unchanged/removed/skipped;
  отсортирован, без дат — детерминирован для кэша). Пишется последним и служит маркером
  завершённого коммита: нет отчёта — коммит не завершён, следующий прогон сходится.
  Сводка в консоли честная: «generated» печатается только когда written+updated > 0,
  «changed» при чистке removed, «no changes» без изменений, «nothing to generate» с
  причиной (`no @WithPreview in module`, `previews disabled by gate`).
- **Миграция 0.1.7 -> 0.1.8 без ручного clean.** Прежний вывод в `build/generated/ksp`
  стирается сам при первом исполнении KSP-таска (KSP очищает свой output-каталог перед
  генерацией), а из build-cache Gradle восстанавливает его по истории исполнений —
  ручной clean не нужен, Duplicate JVM class не возникает.
- **KSP incremental выключается точечно** для двух KSP-тасков PreviewKit (процессор
  агрегирующий, incremental был корнем потери выходов). Ограничение: модуль, который
  делит ksp-таск с другим процессором, потеряет incremental тоже.
- **Strict: нерезолвленный реестр — ошибка сборки** при `strict=true` (раньше —
  молчаливые fallback-обёртки с warning). При `strict=false` fallback-обёртки
  публикуются, и публикация печатает строку `wrappers: degraded: registry not resolved`.
- **Unsupported-манифест v1, поле 2** — теперь относительный путь
  `src/<sourceSet>/kotlin/...` вместо абсолютного (формат 7 полей не менялся).
- **DSL breaking: `previewToolkit.enabled` теперь default true** (в 0.1.7 — false, и
  таск `previews` форсировал гейт). Превью строятся по умолчанию; выключай через
  `enabled = false` или `-P<gateArgName>=false`. DSL расширена до полного набора
  (registry, strict, namePrefix/nameSuffixes, collectionSize, providerVariants,
  unsupportedStub — всё из ksp-аргов теперь конфигурируется свойствами); полный набор
  применяется и в plain-Android модулях. `kspArg` не принимает служебные ключи
  `previewkit.round` / `previewkit.outputRouting` / `previewkit.generate` — плагин
  падает с ошибкой вместо молчаливой поломки генерации.
- **Таск `generatePreviews`** — канонический: оба раунда + публикация. `previews` —
  deprecated алиас (удалён в 0.2.0): печатает deprecation-строку и больше не форсирует
  гейт — то же верно для `previews` в plain-Android модулях. No-op прогон печатает
  агрегированную строку `PreviewKit <module> no changes (N unchanged, M skipped)` —
  её всегда исполняет таск `previewKitSummary` после `generatePreviews`.
  `previewCoverageReport` читает новый расклад.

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
ресурсы снимаются shrinker'ом. Unsupported-манифест (формат v1, 7 полей; поле 2 —
относительный путь `src/<sourceSet>/kotlin/...`) — текстовый файл, в артефакты не
пакуется. Отчёт генерации (`build/reports/previewkit/`) и staging-каталоги живут в
build-каталоге и resource-канале KSP — тоже не в артефактах.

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
- сгенерированный код не гарантированно warning-free (например, неиспользуемая
  локальная `val variant = 0` в обёртке без вариантов): модуль с
  `allWarningsAsErrors = true` может упасть на предупреждениях генерата — на таких
  модулях ослабляй правило или подавляй warnings для `build/previewkit/`.

## IDEA-плагин (Android Studio)

> **Устарел с 0.1.8.** Вывод генерации переехал в `build/previewkit/` — гаттер и
> инспекции плагина 0.1.6 (пути `build/generated/ksp`) НЕ работают. Удалите плагин
> из студии; полноценная поддержка вернётся в 0.2.0, секция ниже — описание 0.1.6.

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
| `previewkit-gradle` | Переносимый плагин `io.github.artofpaganini.previewkit` (DSL `previewToolkit`), двухраундная генерация KMP со staging и публикацией, таски `generatePreviews` / `publishPreviewKitFactories` / `publishPreviewKitWrappers` / `previewCoverageReport` |
| `previewkit-idea` | IDEA/Android Studio плагин: гаттер, Regenerate Previews, инспекции |
| `previewkit-golden-factories` / `-factories-only` / `-wrappers` / `-provider` | Golden-харнесс: фикстуры, тестовый SPI-провайдер, эталоны FACTORIES_AND_WRAPPERS-вывода (JVM, Android debug) и FACTORIES_ONLY-вывода (JVM) |
| `previewkit-golden-kmp` | Golden-харнесс самого плагина: KMP-модуль (android + iOS), эталоны публикации `build/previewkit/{factories,wrappers}` + tsv-отчётов; nested build (`./gradlew :previewkit-golden-kmp:build`) |
| `previewkit-sample` | Standalone KMP-песочница (jvm + iOS, без android-таргета: только фабрики, обёрток нет) |
| `previewkit-sample-android` | Standalone android-only песочница (com.android.library + AndroidX compose, SPI-провайдер через mockProviders) |
