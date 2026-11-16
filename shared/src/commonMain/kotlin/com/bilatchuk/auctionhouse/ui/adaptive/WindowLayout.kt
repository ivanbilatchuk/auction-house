package com.bilatchuk.auctionhouse.ui.adaptive

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND

enum class ScreenLayout { Compact, Expanded, Landscape }

fun WindowSizeClass.toScreenLayout(): ScreenLayout = when {
    !isHeightAtLeastBreakpoint(HEIGHT_DP_MEDIUM_LOWER_BOUND) &&
        isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND) -> ScreenLayout.Landscape
    isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND) -> ScreenLayout.Expanded
    else -> ScreenLayout.Compact
}

@Composable
fun currentScreenLayout(): ScreenLayout = currentWindowAdaptiveInfoV2().windowSizeClass.toScreenLayout()
