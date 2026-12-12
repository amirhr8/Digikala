package ir.truelearn.digikala.core.session

import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalSession = staticCompositionLocalOf { SessionState() }
