package com.metrolist.shared.ui.components

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ToggleButtonShapes
import com.metrolist.shared.ui.player.asStaticShape
import com.metrolist.shared.ui.theme.scaledWithSharpness

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun ToggleButtonShapes.withStaticCorners(): ToggleButtonShapes =
    copy(
        shape = shape.asStaticShape().scaledWithSharpness(),
        pressedShape = pressedShape.asStaticShape().scaledWithSharpness(),
        checkedShape = checkedShape.asStaticShape().scaledWithSharpness(),
    )
