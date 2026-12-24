package com.previewkit.golden

import androidx.compose.runtime.Composable
import com.previewkit.`annotation`.PreviewCompactLandscape
import com.previewkit.`annotation`.PreviewCompactPortrait
import com.previewkit.`annotation`.PreviewFoldLandscape
import com.previewkit.`annotation`.PreviewFoldPortrait
import com.previewkit.`annotation`.PreviewTabletLandscape
import com.previewkit.`annotation`.PreviewTabletPortrait

@PreviewCompactPortrait
@Composable
private fun GoldenFactoryScreenCompactPortraitPreview() {
  val variant = 0
  GoldenFactoryScreen(
    primitives = previewGoldenPrimitivesModel(variant = variant),
    compose = previewGoldenComposeModel(variant = variant),
    graphic = previewGoldenGraphicModel(variant = variant),
    enums = previewGoldenEnumModel(variant = variant),
    collections = previewGoldenCollectionsModel(variant = variant),
    maps = previewGoldenMapModel(variant = variant),
    extensionMaps = previewGoldenExtensionMapModel(variant = variant),
    nestedMaps = previewGoldenNestedMapModel(variant = variant),
    stateModel = previewGoldenStateModel(variant = variant),
    results = listOf(
      previewGoldenResult(variant = variant),
      previewGoldenResult(variant = (variant + 1)),
    ),
    valueModel = previewGoldenValueModel(variant = variant),
    `external` = previewGoldenExternalModel(variant = variant),
    aliases = previewGoldenAliasModel(variant = variant),
    // PreviewKit: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory("<fqn>", "<functionFqn>") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)
    resIds = TODO("PreviewKit: собери это руками: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory(\"<fqn>\", \"<functionFqn>\") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)"),
    // PreviewKit: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE
    secretValue = TODO("PreviewKit: собери это руками: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE"),
    // PreviewKit: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE
    secrets = TODO("PreviewKit: собери это руками: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE"),
  )
}

@PreviewCompactLandscape
@Composable
private fun GoldenFactoryScreenCompactLandscapePreview() {
  val variant = 0
  GoldenFactoryScreen(
    primitives = previewGoldenPrimitivesModel(variant = variant),
    compose = previewGoldenComposeModel(variant = variant),
    graphic = previewGoldenGraphicModel(variant = variant),
    enums = previewGoldenEnumModel(variant = variant),
    collections = previewGoldenCollectionsModel(variant = variant),
    maps = previewGoldenMapModel(variant = variant),
    extensionMaps = previewGoldenExtensionMapModel(variant = variant),
    nestedMaps = previewGoldenNestedMapModel(variant = variant),
    stateModel = previewGoldenStateModel(variant = variant),
    results = listOf(
      previewGoldenResult(variant = variant),
      previewGoldenResult(variant = (variant + 1)),
    ),
    valueModel = previewGoldenValueModel(variant = variant),
    `external` = previewGoldenExternalModel(variant = variant),
    aliases = previewGoldenAliasModel(variant = variant),
    // PreviewKit: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory("<fqn>", "<functionFqn>") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)
    resIds = TODO("PreviewKit: собери это руками: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory(\"<fqn>\", \"<functionFqn>\") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)"),
    // PreviewKit: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE
    secretValue = TODO("PreviewKit: собери это руками: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE"),
    // PreviewKit: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE
    secrets = TODO("PreviewKit: собери это руками: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE"),
  )
}

@PreviewTabletPortrait
@Composable
private fun GoldenFactoryScreenTabletPortraitPreview() {
  val variant = 0
  GoldenFactoryScreen(
    primitives = previewGoldenPrimitivesModel(variant = variant),
    compose = previewGoldenComposeModel(variant = variant),
    graphic = previewGoldenGraphicModel(variant = variant),
    enums = previewGoldenEnumModel(variant = variant),
    collections = previewGoldenCollectionsModel(variant = variant),
    maps = previewGoldenMapModel(variant = variant),
    extensionMaps = previewGoldenExtensionMapModel(variant = variant),
    nestedMaps = previewGoldenNestedMapModel(variant = variant),
    stateModel = previewGoldenStateModel(variant = variant),
    results = listOf(
      previewGoldenResult(variant = variant),
      previewGoldenResult(variant = (variant + 1)),
    ),
    valueModel = previewGoldenValueModel(variant = variant),
    `external` = previewGoldenExternalModel(variant = variant),
    aliases = previewGoldenAliasModel(variant = variant),
    // PreviewKit: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory("<fqn>", "<functionFqn>") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)
    resIds = TODO("PreviewKit: собери это руками: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory(\"<fqn>\", \"<functionFqn>\") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)"),
    // PreviewKit: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE
    secretValue = TODO("PreviewKit: собери это руками: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE"),
    // PreviewKit: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE
    secrets = TODO("PreviewKit: собери это руками: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE"),
  )
}

@PreviewTabletLandscape
@Composable
private fun GoldenFactoryScreenTabletLandscapePreview() {
  val variant = 0
  GoldenFactoryScreen(
    primitives = previewGoldenPrimitivesModel(variant = variant),
    compose = previewGoldenComposeModel(variant = variant),
    graphic = previewGoldenGraphicModel(variant = variant),
    enums = previewGoldenEnumModel(variant = variant),
    collections = previewGoldenCollectionsModel(variant = variant),
    maps = previewGoldenMapModel(variant = variant),
    extensionMaps = previewGoldenExtensionMapModel(variant = variant),
    nestedMaps = previewGoldenNestedMapModel(variant = variant),
    stateModel = previewGoldenStateModel(variant = variant),
    results = listOf(
      previewGoldenResult(variant = variant),
      previewGoldenResult(variant = (variant + 1)),
    ),
    valueModel = previewGoldenValueModel(variant = variant),
    `external` = previewGoldenExternalModel(variant = variant),
    aliases = previewGoldenAliasModel(variant = variant),
    // PreviewKit: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory("<fqn>", "<functionFqn>") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)
    resIds = TODO("PreviewKit: собери это руками: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory(\"<fqn>\", \"<functionFqn>\") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)"),
    // PreviewKit: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE
    secretValue = TODO("PreviewKit: собери это руками: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE"),
    // PreviewKit: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE
    secrets = TODO("PreviewKit: собери это руками: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE"),
  )
}

@PreviewFoldPortrait
@Composable
private fun GoldenFactoryScreenFoldPortraitPreview() {
  val variant = 0
  GoldenFactoryScreen(
    primitives = previewGoldenPrimitivesModel(variant = variant),
    compose = previewGoldenComposeModel(variant = variant),
    graphic = previewGoldenGraphicModel(variant = variant),
    enums = previewGoldenEnumModel(variant = variant),
    collections = previewGoldenCollectionsModel(variant = variant),
    maps = previewGoldenMapModel(variant = variant),
    extensionMaps = previewGoldenExtensionMapModel(variant = variant),
    nestedMaps = previewGoldenNestedMapModel(variant = variant),
    stateModel = previewGoldenStateModel(variant = variant),
    results = listOf(
      previewGoldenResult(variant = variant),
      previewGoldenResult(variant = (variant + 1)),
    ),
    valueModel = previewGoldenValueModel(variant = variant),
    `external` = previewGoldenExternalModel(variant = variant),
    aliases = previewGoldenAliasModel(variant = variant),
    // PreviewKit: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory("<fqn>", "<functionFqn>") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)
    resIds = TODO("PreviewKit: собери это руками: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory(\"<fqn>\", \"<functionFqn>\") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)"),
    // PreviewKit: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE
    secretValue = TODO("PreviewKit: собери это руками: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE"),
    // PreviewKit: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE
    secrets = TODO("PreviewKit: собери это руками: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE"),
  )
}

@PreviewFoldLandscape
@Composable
private fun GoldenFactoryScreenFoldLandscapePreview() {
  val variant = 0
  GoldenFactoryScreen(
    primitives = previewGoldenPrimitivesModel(variant = variant),
    compose = previewGoldenComposeModel(variant = variant),
    graphic = previewGoldenGraphicModel(variant = variant),
    enums = previewGoldenEnumModel(variant = variant),
    collections = previewGoldenCollectionsModel(variant = variant),
    maps = previewGoldenMapModel(variant = variant),
    extensionMaps = previewGoldenExtensionMapModel(variant = variant),
    nestedMaps = previewGoldenNestedMapModel(variant = variant),
    stateModel = previewGoldenStateModel(variant = variant),
    results = listOf(
      previewGoldenResult(variant = variant),
      previewGoldenResult(variant = (variant + 1)),
    ),
    valueModel = previewGoldenValueModel(variant = variant),
    `external` = previewGoldenExternalModel(variant = variant),
    aliases = previewGoldenAliasModel(variant = variant),
    // PreviewKit: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory("<fqn>", "<functionFqn>") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)
    resIds = TODO("PreviewKit: собери это руками: unsupported param 'paddingId' in com.previewkit.golden.GoldenResModel: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory(\"<fqn>\", \"<functionFqn>\") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)"),
    // PreviewKit: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE
    secretValue = TODO("PreviewKit: собери это руками: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE"),
    // PreviewKit: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE
    secrets = TODO("PreviewKit: собери это руками: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE"),
  )
}
