package br.ufu.pdm.ahptopsis.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Raios de borda do Design System do Figma: 14dp em botões, 16dp em cards, pílula nos chips.
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp), // botões
    large = RoundedCornerShape(16.dp), // cards
    extraLarge = RoundedCornerShape(28.dp)
)
