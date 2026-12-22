package com.previewkit.golden

import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.previewkit.annotation.WithPreview

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenPrimitivesScreen(model: GoldenPrimitivesModel) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenComposeScreen(
    tint: Color,
    size: Dp,
    fontSize: TextUnit,
    shape: Shape,
    brush: Brush,
) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenResScreen(
    @DrawableRes iconId: Int,
    @StringRes labelId: Int,
    @ColorRes tintId: Int,
    @DimenRes paddingId: Int,
) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenGraphicScreen(
    painter: Painter,
    icon: ImageVector,
) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenStateScreen(
    title: State<String>,
    tones: SnapshotStateList<GoldenTone>,
) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenCollectionsScreen(
    titles: List<String>,
    tones: Map<GoldenTone, String>,
) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenMapScreen(
    resultsByTone: Map<GoldenTone, GoldenResult>,
    countsByTitle: Map<String, Int>,
) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenEmptyMapScreen(
    labels: Map<GoldenEmptyTone, String>,
) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenExtensionMapScreen(
    mockTones: Map<GoldenMockTone, String>,
    providedTones: Map<GoldenProvidedTone, String>,
    factoryTones: Map<GoldenFactoryTone, String>,
) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenNestedMapScreen(
    tonesByTone: Map<GoldenOuterTone, Map<GoldenInnerTone, String>>,
    bigTonesByTone: Map<GoldenBigTone, Map<GoldenBigTone, String>>,
) = Unit

@WithPreview
@GoldenPhoneSurface
@Composable
internal fun GoldenSecretScreen(
    model: GoldenSecretModel,
    secretValue: GoldenSecretValue,
) = Unit
