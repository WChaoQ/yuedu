package com.yuedu.reader.ui.theme

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.IntOffset

/**
 * Material 3 Emphasized motion tokens (fast out, slow stop).
 * Provides unified, reversible, and interruptible transitions across the app.
 */
object YueduMotion {
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    const val ContainerTransformMs = 420
    const val ScreenEnterMs = 360
    const val ScreenExitMs = 220
    const val SharedAxisEnterMs = 300
    const val SharedAxisExitMs = 210
    const val CrossfadeMs = 240
    const val ControlEnterMs = 240
    const val ControlExitMs = 180
    const val ContentStaggerDelayMs = 60

    fun <T> emphasized(durationMs: Int = ContainerTransformMs): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMs, easing = Emphasized)

    fun <T> emphasizedEnter(
        durationMs: Int = ScreenEnterMs,
        delayMs: Int = 0
    ): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMs, delayMillis = delayMs, easing = EmphasizedDecelerate)

    fun <T> emphasizedExit(durationMs: Int = ScreenExitMs): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMs, easing = EmphasizedAccelerate)

    fun slideOffsetEnter(durationMs: Int = ScreenEnterMs): FiniteAnimationSpec<IntOffset> =
        tween(durationMillis = durationMs, easing = EmphasizedDecelerate)

    fun slideOffsetExit(durationMs: Int = ScreenExitMs): FiniteAnimationSpec<IntOffset> =
        tween(durationMillis = durationMs, easing = EmphasizedAccelerate)
}

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
