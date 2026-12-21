package com.previewkit.golden

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(showBackground = true)
@Composable
private fun GoldenFactoryScreenPreview() {
  val variant = 0
  GoldenFactoryScreen(
    primitives = previewGoldenPrimitivesModel(variant = variant),
    compose = previewGoldenComposeModel(variant = variant),
    enums = previewGoldenEnumModel(variant = variant),
    collections = previewGoldenCollectionsModel(variant = variant),
    stateModel = previewGoldenStateModel(variant = variant),
    results = listOf(
      previewGoldenResult(variant = variant),
      previewGoldenResult(variant = (variant + 1)),
    ),
    valueModel = previewGoldenValueModel(variant = variant),
    `external` = previewGoldenExternalModel(variant = variant),
    aliases = previewGoldenAliasModel(variant = variant),
    resIds = previewGoldenResModel(variant = variant),
    // PreviewKit: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE
    secretValue = TODO("PreviewKit: собери это руками: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE"),
    // PreviewKit: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE
    secrets = TODO("PreviewKit: собери это руками: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE"),
  )
}
