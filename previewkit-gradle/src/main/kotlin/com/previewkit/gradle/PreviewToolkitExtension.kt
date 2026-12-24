package com.previewkit.gradle

import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property

/**
 * DSL-конфиг плагина PreviewKit. Значения маппятся в ksp-аргументы процессора.
 *
 * - enabled - гейт wrapper-фазы. Градл-свойство <gateArgName> при явном задании побеждает DSL.
 * - gateArgName - имя ksp-арга гейта, если проект хочет своё вместо previewkit.enabled.
 * - strict - строгий режим процессора; свойство <gateArgName>.strict побеждает DSL.
 *   Неизвестное значение type: strict=true - ошибка сборки, strict=false - warning и запись
 *   в unsupported-манифест.
 * - registry - FQN @PreviewKitAnnotations-держателя реестра мультипревью; пусто/не задан =
 *   штатный реестр PreviewKit (6 форм-факторов), заданный реестр заменяет штатный целиком.
 * - defaultBox - FQN box-обёртки для маркеров с пустым boxFqn.
 * - namePrefix / nameSuffixes - префикс и суффиксы имён сгенерированных обёрток; namePrefix
 *   по умолчанию Preview в штатном режиме (registry не задан) и пустой при заданном реестре,
 *   явное значение побеждает дефолт.
 * - collectionSize / providerVariants - размер list-хелпера и число вариантов значений.
 * - unsupportedStub - эмитить заглушку для неподдерживаемых параметров.
 * - typeFactory / kspArg - escape hatch: проброс типовых фабрик и произвольных ksp-аргов без SPI-модуля.
 * - mockProviders - артефакт(ы) SPI-провайдеров (":module" или "group:artifact:version"),
 *   добавляются во все ksp-конфигурации модуля; classpath провайдера обязан быть в ksp-конфигурации,
 *   не в implementation.
 */
abstract class PreviewToolkitExtension {

    abstract val enabled: Property<Boolean>

    abstract val gateArgName: Property<String>

    abstract val strict: Property<Boolean>

    abstract val registry: Property<String>

    abstract val defaultBox: Property<String>

    abstract val namePrefix: Property<String>

    abstract val nameSuffixes: ListProperty<String>

    abstract val collectionSize: Property<Int>

    abstract val providerVariants: Property<Int>

    abstract val unsupportedStub: Property<Boolean>

    abstract val typeFactories: MapProperty<String, String>

    abstract val mockProviders: ListProperty<String>

    abstract val extraArgs: MapProperty<String, String>

    fun typeFactory(typeFqn: String, factoryFqn: String) {
        typeFactories.put(typeFqn, factoryFqn)
    }

    fun mockProviders(vararg notations: String) {
        mockProviders.addAll(notations.toList())
    }

    fun kspArg(key: String, value: String) {
        extraArgs.put(key, value)
    }
}
