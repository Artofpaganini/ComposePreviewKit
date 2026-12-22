package com.previewkit.golden

import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.State
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.previewkit.annotation.PreviewMock

internal const val GOLDEN_DP_VALUE = 42

fun goldenDp(): Dp = GOLDEN_DP_VALUE.dp

enum class GoldenTone {
    PRIMARY,
    SECONDARY,
}

@PreviewMock
data class GoldenPrimitivesModel(
    val flag: Boolean,
    val count: Int,
    val amount: Long,
    val ratio: Double,
    val scale: Float,
    val title: String,
)

@PreviewMock
data class GoldenComposeModel(
    val tint: Color,
    val size: Dp,
    val fontSize: TextUnit,
    val shape: Shape,
    val brush: Brush,
)

@PreviewMock
data class GoldenGraphicModel(
    val painter: Painter,
    val icon: ImageVector,
)

@PreviewMock
data class GoldenEnumModel(
    val tone: GoldenTone,
)

@PreviewMock
data class GoldenCollectionsModel(
    val titles: List<String>,
    val tones: Map<GoldenTone, String>,
)

@PreviewMock
data class GoldenMapModel(
    val resultsByTone: Map<GoldenTone, GoldenResult>,
    val countsByTitle: Map<String, Int>,
)

enum class GoldenEmptyTone

enum class GoldenMockTone {
    LIGHT,
    DARK,
}

enum class GoldenProvidedTone {
    SOFT,
    BRIGHT,
}

enum class GoldenFactoryTone {
    DEEP,
    SHALLOW,
}

fun goldenFactoryTone(): GoldenFactoryTone = GoldenFactoryTone.DEEP

@PreviewMock
data class GoldenExtensionMapModel(
    val mockTones: Map<GoldenMockTone, String>,
    val providedTones: Map<GoldenProvidedTone, String>,
    val factoryTones: Map<GoldenFactoryTone, String>,
)

@PreviewMock
data class GoldenStateModel(
    val title: State<String>,
    val tones: SnapshotStateList<GoldenTone>,
)

@PreviewMock
sealed class GoldenResult {
    data class Ok(val title: String) : GoldenResult()
    data object Empty : GoldenResult()
}

@JvmInline
value class GoldenId(val raw: Int)

@PreviewMock
data class GoldenValueModel(
    val id: GoldenId,
)

class GoldenUriLike(val raw: String)

class GoldenExternal private constructor() {
    companion object {
        fun mock(): GoldenExternal = GoldenExternal()
    }
}

@PreviewMock
data class GoldenExternalModel(
    val link: GoldenUriLike,
    val external: GoldenExternal,
)

@PreviewMock
data class GoldenAliasModel(
    val title: GoldenTitle,
    val tones: GoldenToneMap,
)

@PreviewMock
data class GoldenResOkModel(
    @DrawableRes val iconId: Int,
    @StringRes val labelId: Int,
    @ColorRes val tintId: Int,
)

data class GoldenResModel(
    @DrawableRes val iconId: Int,
    @StringRes val labelId: Int,
    @ColorRes val tintId: Int,
    @DimenRes val paddingId: Int,
)

@JvmInline
value class GoldenSecretValue private constructor(val raw: Int)

data class GoldenSecretModel private constructor(val title: String)

typealias GoldenTitle = String

typealias GoldenToneMap = Map<GoldenTone, String>
