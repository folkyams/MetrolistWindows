/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.constants.ThumbnailCornerRadius
import com.metrolist.shared.settings.Settings

private data class ScaledCornerSize(
    private val delegate: CornerSize,
    private val scale: Float,
) : CornerSize {
    override fun toPx(
        shapeSize: Size,
        density: Density,
    ): Float = delegate.toPx(shapeSize, density) * scale
}

fun cornerRoundnessScale(): Float =
    if (Settings.shared.sharperCornersEnabled) {
        1f - Settings.shared.cornerSharpness.coerceIn(0f, 1f)
    } else {
        1f
    }

fun scaledCornerDp(base: Dp): Dp = (base.value * cornerRoundnessScale()).dp

fun scaledRoundedCornerShape(base: Dp): RoundedCornerShape = RoundedCornerShape(scaledCornerDp(base))

fun scaledRoundedCornerShape(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
): RoundedCornerShape =
    RoundedCornerShape(
        topStart = scaledCornerDp(topStart),
        topEnd = scaledCornerDp(topEnd),
        bottomEnd = scaledCornerDp(bottomEnd),
        bottomStart = scaledCornerDp(bottomStart),
    )

fun CornerBasedShape.scaledWithSharpness(): CornerBasedShape {
    if (!Settings.shared.sharperCornersEnabled) return this
    val scale = cornerRoundnessScale()
    return copy(
        topStart = ScaledCornerSize(topStart, scale),
        topEnd = ScaledCornerSize(topEnd, scale),
        bottomEnd = ScaledCornerSize(bottomEnd, scale),
        bottomStart = ScaledCornerSize(bottomStart, scale),
    )
}

fun Shape.scaledWithSharpness(): Shape =
    if (this is CornerBasedShape && Settings.shared.sharperCornersEnabled) {
        scaledWithSharpness()
    } else {
        this
    }

fun scaledMetrolistShapes(): Shapes =
    Shapes(
        extraSmall = scaledRoundedCornerShape(16.dp),
        small = scaledRoundedCornerShape(20.dp),
        medium = scaledRoundedCornerShape(24.dp),
        large = scaledRoundedCornerShape(28.dp),
        extraLarge = scaledRoundedCornerShape(32.dp),
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun adaptiveButtonShapes(baseCorner: Dp = 20.dp): ButtonShapes =
    if (Settings.shared.sharperCornersEnabled) {
        ButtonDefaults.shapes(
            shape = scaledRoundedCornerShape(baseCorner),
            pressedShape = scaledRoundedCornerShape(baseCorner * 0.6f),
        )
    } else {
        ButtonDefaults.shapes()
    }

val MetrolistShapes =
    Shapes(
        extraSmall = RoundedCornerShape(16.dp),
        small = RoundedCornerShape(20.dp),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

object ComponentShapes {
    val CardShape get() = scaledRoundedCornerShape(20.dp)
    val BottomSheetShape get() = scaledRoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    val SmallThumbnailShape get() = scaledRoundedCornerShape(uiEnhanced(4.dp, 8.dp))
    val ThumbnailShape get() = scaledRoundedCornerShape(uiEnhanced(6.dp, 12.dp))
    val AlbumArtShape get() = scaledRoundedCornerShape(uiEnhanced(16.dp, 32.dp))
    val MenuExteriorShape get() = scaledRoundedCornerShape(28.dp)
    val MenuGroupShape get() = scaledRoundedCornerShape(20.dp)
    val MenuItemShape get() = scaledRoundedCornerShape(8.dp)
    val SearchExteriorCornerRadius get() = scaledCornerDp(24.dp)
    val SearchItemCornerRadius get() = scaledCornerDp(6.dp)
}

fun <T> uiEnhanced(
    legacy: T,
    enhanced: T,
): T = if (Settings.shared.uiEnhancements) enhanced else legacy

fun gridCellShape(): RoundedCornerShape = scaledRoundedCornerShape(uiEnhanced(ThumbnailCornerRadius, 12.dp))

fun gridCellInset(): Dp = uiEnhanced(1.dp, 4.dp)
