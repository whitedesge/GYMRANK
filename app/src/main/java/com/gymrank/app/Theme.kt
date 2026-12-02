package com.gymrank.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Lime = Color(0xFFC6FF3D)

private val Scheme = darkColorScheme(
    primary = Lime, onPrimary = Color(0xFF0B0F14),
    secondary = Color(0xFF38BDF8),
    background = Color(0xFF0B0F14), onBackground = Color(0xFFF2F5F8),
    surface = Color(0xFF141A22), onSurface = Color(0xFFF2F5F8),
    surfaceVariant = Color(0xFF1C2430), onSurfaceVariant = Color(0xFF8A97A8),
    primaryContainer = Color(0xFF263311), onPrimaryContainer = Lime
)

@Composable
fun GymRankTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = Scheme, content = content)
