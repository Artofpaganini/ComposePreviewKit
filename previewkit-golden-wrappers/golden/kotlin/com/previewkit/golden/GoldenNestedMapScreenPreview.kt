package com.previewkit.golden

import androidx.compose.runtime.Composable

@GoldenPhoneSurface
@Composable
private fun GoldenNestedMapScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenNestedMapScreen(
      tonesByTone = mapOf(
        GoldenOuterTone.entries[0] to mapOf(
          GoldenInnerTone.entries[0] to arrayOf("apple", "brave", "cloud")[variant % 3],
          GoldenInnerTone.entries[1] to arrayOf("dream", "eagle", "flame")[variant % 3],
          GoldenInnerTone.entries[2] to arrayOf("grace", "heart", "ivory")[variant % 3],
          GoldenInnerTone.entries[3] to arrayOf("jewel", "karma", "lemon")[variant % 3],
          GoldenInnerTone.entries[4] to arrayOf("magic", "noble", "ocean")[variant % 3],
          GoldenInnerTone.entries[5] to arrayOf("pearl", "quiet", "river")[variant % 3],
          GoldenInnerTone.entries[6] to arrayOf("stone", "tiger", "ultra")[variant % 3],
          GoldenInnerTone.entries[7] to arrayOf("vivid", "water", "xenon")[variant % 3],
        ),
        GoldenOuterTone.entries[1] to mapOf(
          GoldenInnerTone.entries[0] to arrayOf("apple", "brave", "cloud")[variant % 3],
          GoldenInnerTone.entries[1] to arrayOf("dream", "eagle", "flame")[variant % 3],
          GoldenInnerTone.entries[2] to arrayOf("grace", "heart", "ivory")[variant % 3],
          GoldenInnerTone.entries[3] to arrayOf("jewel", "karma", "lemon")[variant % 3],
          GoldenInnerTone.entries[4] to arrayOf("magic", "noble", "ocean")[variant % 3],
          GoldenInnerTone.entries[5] to arrayOf("pearl", "quiet", "river")[variant % 3],
          GoldenInnerTone.entries[6] to arrayOf("stone", "tiger", "ultra")[variant % 3],
          GoldenInnerTone.entries[7] to arrayOf("vivid", "water", "xenon")[variant % 3],
        ),
        GoldenOuterTone.entries[2] to mapOf(
          GoldenInnerTone.entries[0] to arrayOf("apple", "brave", "cloud")[variant % 3],
          GoldenInnerTone.entries[1] to arrayOf("dream", "eagle", "flame")[variant % 3],
          GoldenInnerTone.entries[2] to arrayOf("grace", "heart", "ivory")[variant % 3],
          GoldenInnerTone.entries[3] to arrayOf("jewel", "karma", "lemon")[variant % 3],
          GoldenInnerTone.entries[4] to arrayOf("magic", "noble", "ocean")[variant % 3],
          GoldenInnerTone.entries[5] to arrayOf("pearl", "quiet", "river")[variant % 3],
          GoldenInnerTone.entries[6] to arrayOf("stone", "tiger", "ultra")[variant % 3],
          GoldenInnerTone.entries[7] to arrayOf("vivid", "water", "xenon")[variant % 3],
        ),
        GoldenOuterTone.entries[3] to mapOf(
          GoldenInnerTone.entries[0] to arrayOf("apple", "brave", "cloud")[variant % 3],
          GoldenInnerTone.entries[1] to arrayOf("dream", "eagle", "flame")[variant % 3],
          GoldenInnerTone.entries[2] to arrayOf("grace", "heart", "ivory")[variant % 3],
          GoldenInnerTone.entries[3] to arrayOf("jewel", "karma", "lemon")[variant % 3],
          GoldenInnerTone.entries[4] to arrayOf("magic", "noble", "ocean")[variant % 3],
          GoldenInnerTone.entries[5] to arrayOf("pearl", "quiet", "river")[variant % 3],
          GoldenInnerTone.entries[6] to arrayOf("stone", "tiger", "ultra")[variant % 3],
          GoldenInnerTone.entries[7] to arrayOf("vivid", "water", "xenon")[variant % 3],
        ),
        GoldenOuterTone.entries[4] to mapOf(
          GoldenInnerTone.entries[0] to arrayOf("apple", "brave", "cloud")[variant % 3],
          GoldenInnerTone.entries[1] to arrayOf("dream", "eagle", "flame")[variant % 3],
          GoldenInnerTone.entries[2] to arrayOf("grace", "heart", "ivory")[variant % 3],
          GoldenInnerTone.entries[3] to arrayOf("jewel", "karma", "lemon")[variant % 3],
          GoldenInnerTone.entries[4] to arrayOf("magic", "noble", "ocean")[variant % 3],
          GoldenInnerTone.entries[5] to arrayOf("pearl", "quiet", "river")[variant % 3],
          GoldenInnerTone.entries[6] to arrayOf("stone", "tiger", "ultra")[variant % 3],
          GoldenInnerTone.entries[7] to arrayOf("vivid", "water", "xenon")[variant % 3],
        ),
        GoldenOuterTone.entries[5] to mapOf(
          GoldenInnerTone.entries[0] to arrayOf("apple", "brave", "cloud")[variant % 3],
          GoldenInnerTone.entries[1] to arrayOf("dream", "eagle", "flame")[variant % 3],
          GoldenInnerTone.entries[2] to arrayOf("grace", "heart", "ivory")[variant % 3],
          GoldenInnerTone.entries[3] to arrayOf("jewel", "karma", "lemon")[variant % 3],
          GoldenInnerTone.entries[4] to arrayOf("magic", "noble", "ocean")[variant % 3],
          GoldenInnerTone.entries[5] to arrayOf("pearl", "quiet", "river")[variant % 3],
          GoldenInnerTone.entries[6] to arrayOf("stone", "tiger", "ultra")[variant % 3],
          GoldenInnerTone.entries[7] to arrayOf("vivid", "water", "xenon")[variant % 3],
        ),
        GoldenOuterTone.entries[6] to mapOf(
          GoldenInnerTone.entries[0] to arrayOf("apple", "brave", "cloud")[variant % 3],
          GoldenInnerTone.entries[1] to arrayOf("dream", "eagle", "flame")[variant % 3],
          GoldenInnerTone.entries[2] to arrayOf("grace", "heart", "ivory")[variant % 3],
          GoldenInnerTone.entries[3] to arrayOf("jewel", "karma", "lemon")[variant % 3],
          GoldenInnerTone.entries[4] to arrayOf("magic", "noble", "ocean")[variant % 3],
          GoldenInnerTone.entries[5] to arrayOf("pearl", "quiet", "river")[variant % 3],
          GoldenInnerTone.entries[6] to arrayOf("stone", "tiger", "ultra")[variant % 3],
          GoldenInnerTone.entries[7] to arrayOf("vivid", "water", "xenon")[variant % 3],
        ),
        GoldenOuterTone.entries[7] to mapOf(
          GoldenInnerTone.entries[0] to arrayOf("apple", "brave", "cloud")[variant % 3],
          GoldenInnerTone.entries[1] to arrayOf("dream", "eagle", "flame")[variant % 3],
          GoldenInnerTone.entries[2] to arrayOf("grace", "heart", "ivory")[variant % 3],
          GoldenInnerTone.entries[3] to arrayOf("jewel", "karma", "lemon")[variant % 3],
          GoldenInnerTone.entries[4] to arrayOf("magic", "noble", "ocean")[variant % 3],
          GoldenInnerTone.entries[5] to arrayOf("pearl", "quiet", "river")[variant % 3],
          GoldenInnerTone.entries[6] to arrayOf("stone", "tiger", "ultra")[variant % 3],
          GoldenInnerTone.entries[7] to arrayOf("vivid", "water", "xenon")[variant % 3],
        ),
      ),
      bigTonesByTone = mapOf(
        GoldenBigTone.entries[0] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[1] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[2] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[3] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[4] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[5] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[6] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[7] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[8] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[9] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[10] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[11] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[12] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[13] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[14] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[15] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[16] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[17] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[18] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[19] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[20] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[21] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[22] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[23] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[24] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[25] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[26] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[27] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[28] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[29] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[30] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[31] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[32] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[33] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[34] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[35] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[36] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[37] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[38] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[39] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[40] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[41] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[42] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[43] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[44] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[45] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[46] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
        GoldenBigTone.entries[47] to mapOf(
          previewGoldenBigTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
          previewGoldenBigTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
        ),
      ),
    )
  }
}
