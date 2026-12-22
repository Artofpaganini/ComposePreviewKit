package com.previewkit.golden

import androidx.compose.runtime.Composable
import com.previewkit.annotation.WithPreview

@WithPreview
@Composable
internal fun GoldenFactoryScreen(
    primitives: GoldenPrimitivesModel,
    compose: GoldenComposeModel,
    graphic: GoldenGraphicModel,
    enums: GoldenEnumModel,
    collections: GoldenCollectionsModel,
    maps: GoldenMapModel,
    extensionMaps: GoldenExtensionMapModel,
    nestedMaps: GoldenNestedMapModel,
    stateModel: GoldenStateModel,
    results: List<GoldenResult>,
    valueModel: GoldenValueModel,
    external: GoldenExternalModel,
    aliases: GoldenAliasModel,
    resIds: GoldenResModel,
    secretValue: GoldenSecretValue,
    secrets: GoldenSecretModel,
) = Unit

@WithPreview
@Composable
internal fun GoldenEmptyMapScreen(
    labels: Map<GoldenEmptyTone, String>,
) = Unit
