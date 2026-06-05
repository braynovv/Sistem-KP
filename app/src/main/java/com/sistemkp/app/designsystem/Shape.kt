package com.sistemkp.app.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Material 3 shape scale for the KP app.
 *
 * Spec (design.md § Shape Tokens):
 *   small=8dp, medium=12dp, large=16dp
 *   (rounded corners on Card, Button, TextField)
 */
val KpShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
