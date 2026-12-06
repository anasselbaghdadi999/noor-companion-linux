package com.example.ui.theme

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import kotlin.math.abs
import kotlin.math.roundToInt

val LocalAnimationsEnabled = compositionLocalOf { true }

/**
 * Samsung One UI-inspired nonlinear physics curves:
 * responsive initial impulse with an ultra-smooth, floating deceleration tail.
 */
val OneUiSpatialEasing = CubicBezierEasing(0.18f, 0.88f, 0.24f, 1.0f)
val OneUiDecelerateEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
val OneUiFadeEasing = CubicBezierEasing(0.33f, 0.0f, 0.2f, 1.0f)

fun noorFloatSpec(
    enabled: Boolean,
    dampingRatio: Float = 0.82f,
    stiffness: Float = 380f
): AnimationSpec<Float> {
    return if (enabled) {
        spring(dampingRatio = dampingRatio, stiffness = stiffness)
    } else {
        snap()
    }
}

fun noorBouncyFloatSpec(
    enabled: Boolean,
    dampingRatio: Float = 0.62f,
    stiffness: Float = 520f
): AnimationSpec<Float> {
    return if (enabled) {
        spring(dampingRatio = dampingRatio, stiffness = stiffness)
    } else {
        snap()
    }
}

fun noorDpSpec(
    enabled: Boolean,
    durationMs: Int = 280
): AnimationSpec<Dp> {
    return if (enabled) {
        tween(durationMillis = durationMs, easing = OneUiDecelerateEasing)
    } else {
        snap()
    }
}

fun noorColorSpec(
    enabled: Boolean,
    durationMs: Int = 240
): AnimationSpec<Color> {
    return if (enabled) {
        tween(durationMillis = durationMs, easing = OneUiFadeEasing)
    } else {
        snap()
    }
}

fun noorEnter(enabled: Boolean): EnterTransition {
    return if (enabled) {
        fadeIn(tween(260, easing = OneUiFadeEasing)) +
            expandVertically(tween(340, easing = OneUiSpatialEasing)) +
            scaleIn(
                initialScale = 0.96f,
                animationSpec = tween(320, easing = OneUiDecelerateEasing)
            )
    } else {
        EnterTransition.None
    }
}

fun noorExit(enabled: Boolean): ExitTransition {
    return if (enabled) {
        fadeOut(tween(190, easing = OneUiFadeEasing)) +
            shrinkVertically(tween(280, easing = OneUiSpatialEasing)) +
            scaleOut(
                targetScale = 0.97f,
                animationSpec = tween(220, easing = OneUiFadeEasing)
            )
    } else {
        ExitTransition.None
    }
}

fun noorChromeTopEnter(enabled: Boolean): EnterTransition {
    return if (enabled) {
        fadeIn(tween(240, easing = OneUiFadeEasing)) +
            expandVertically(tween(340, easing = OneUiSpatialEasing)) +
            slideInVertically(tween(340, easing = OneUiSpatialEasing)) { -it / 2 }
    } else {
        EnterTransition.None
    }
}

fun noorChromeTopExit(enabled: Boolean): ExitTransition {
    return if (enabled) {
        fadeOut(tween(180, easing = OneUiFadeEasing)) +
            shrinkVertically(tween(280, easing = OneUiSpatialEasing)) +
            slideOutVertically(tween(260, easing = OneUiSpatialEasing)) { -it / 2 }
    } else {
        ExitTransition.None
    }
}

fun noorChromeBottomEnter(enabled: Boolean): EnterTransition {
    return if (enabled) {
        fadeIn(tween(260, easing = OneUiFadeEasing)) +
            expandVertically(tween(360, easing = OneUiSpatialEasing)) +
            slideInVertically(tween(360, easing = OneUiSpatialEasing)) { it / 2 }
    } else {
        EnterTransition.None
    }
}

fun noorChromeBottomExit(enabled: Boolean): ExitTransition {
    return if (enabled) {
        fadeOut(tween(190, easing = OneUiFadeEasing)) +
            shrinkVertically(tween(280, easing = OneUiSpatialEasing)) +
            slideOutVertically(tween(260, easing = OneUiSpatialEasing)) { it / 2 }
    } else {
        ExitTransition.None
    }
}

fun noorFabEnter(enabled: Boolean): EnterTransition {
    return if (enabled) {
        fadeIn(tween(240, easing = OneUiFadeEasing)) +
            scaleIn(
                initialScale = 0.78f,
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = Spring.StiffnessMedium
                )
            )
    } else {
        EnterTransition.None
    }
}

fun noorFabExit(enabled: Boolean): ExitTransition {
    return if (enabled) {
        fadeOut(tween(180, easing = OneUiFadeEasing)) +
            scaleOut(
                targetScale = 0.82f,
                animationSpec = tween(200, easing = OneUiFadeEasing)
            )
    } else {
        ExitTransition.None
    }
}

/**
 * One UI bottom-tab switching: directional horizontal glide (16% width) + scale-settle + crossfade.
 */
fun <T> AnimatedContentTransitionScope<T>.noorTabEnter(
    enabled: Boolean,
    isForward: Boolean
): EnterTransition {
    if (!enabled) return EnterTransition.None
    val direction = if (isForward) {
        AnimatedContentTransitionScope.SlideDirection.Start
    } else {
        AnimatedContentTransitionScope.SlideDirection.End
    }
    return fadeIn(tween(260, easing = OneUiFadeEasing)) +
        slideIntoContainer(
            towards = direction,
            animationSpec = tween(340, easing = OneUiDecelerateEasing),
            initialOffset = { (it * 0.16f).roundToInt() }
        ) +
        scaleIn(
            initialScale = 0.965f,
            animationSpec = tween(340, easing = OneUiDecelerateEasing)
        )
}

fun <T> AnimatedContentTransitionScope<T>.noorTabExit(
    enabled: Boolean,
    isForward: Boolean
): ExitTransition {
    if (!enabled) return ExitTransition.None
    val direction = if (isForward) {
        AnimatedContentTransitionScope.SlideDirection.Start
    } else {
        AnimatedContentTransitionScope.SlideDirection.End
    }
    return fadeOut(tween(190, easing = OneUiFadeEasing)) +
        slideOutOfContainer(
            towards = direction,
            animationSpec = tween(260, easing = OneUiSpatialEasing),
            targetOffset = { (it * 0.10f).roundToInt() }
        ) +
        scaleOut(
            targetScale = 0.975f,
            animationSpec = tween(240, easing = OneUiFadeEasing)
        )
}

/**
 * One UI hierarchical screen push & pop with authentic 28% background parallax + subtle depth scaling.
 */
fun <T> AnimatedContentTransitionScope<T>.noorPushEnter(enabled: Boolean): EnterTransition {
    if (!enabled) return EnterTransition.None
    return fadeIn(tween(260, easing = OneUiFadeEasing)) +
        slideIntoContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Start,
            animationSpec = tween(400, easing = OneUiSpatialEasing)
        ) +
        scaleIn(
            initialScale = 0.985f,
            animationSpec = tween(400, easing = OneUiSpatialEasing)
        )
}

fun <T> AnimatedContentTransitionScope<T>.noorPushExit(enabled: Boolean): ExitTransition {
    if (!enabled) return ExitTransition.None
    return fadeOut(
        animationSpec = tween(320, easing = OneUiFadeEasing),
        targetAlpha = 0.55f
    ) +
        slideOutOfContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Start,
            animationSpec = tween(400, easing = OneUiSpatialEasing),
            targetOffset = { (it * 0.28f).roundToInt() }
        ) +
        scaleOut(
            targetScale = 0.955f,
            animationSpec = tween(400, easing = OneUiSpatialEasing)
        )
}

fun <T> AnimatedContentTransitionScope<T>.noorPopEnter(enabled: Boolean): EnterTransition {
    if (!enabled) return EnterTransition.None
    return fadeIn(
        animationSpec = tween(300, easing = OneUiFadeEasing),
        initialAlpha = 0.55f
    ) +
        slideIntoContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.End,
            animationSpec = tween(380, easing = OneUiSpatialEasing),
            initialOffset = { (it * 0.28f).roundToInt() }
        ) +
        scaleIn(
            initialScale = 0.955f,
            animationSpec = tween(380, easing = OneUiSpatialEasing)
        )
}

fun <T> AnimatedContentTransitionScope<T>.noorPopExit(enabled: Boolean): ExitTransition {
    if (!enabled) return ExitTransition.None
    return fadeOut(tween(230, delayMillis = 60, easing = OneUiFadeEasing)) +
        slideOutOfContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.End,
            animationSpec = tween(380, easing = OneUiSpatialEasing)
        )
}

fun <T> AnimatedContentTransitionScope<T>.noorPushPopTransform(
    isForward: Boolean,
    enabled: Boolean
): ContentTransform {
    return if (!enabled) {
        EnterTransition.None togetherWith ExitTransition.None
    } else if (isForward) {
        noorPushEnter(true) togetherWith noorPushExit(true)
    } else {
        (noorPopEnter(true) togetherWith noorPopExit(true)).apply {
            targetContentZIndex = -1f
        }
    }
}

fun <T> AnimatedContentTransitionScope<T>.noorDirectionalContentTransform(
    enabled: Boolean,
    isForward: Boolean,
    slideDistanceRatio: Float = 0.16f
): ContentTransform {
    if (!enabled) {
        return EnterTransition.None togetherWith ExitTransition.None
    }
    val direction = if (isForward) {
        AnimatedContentTransitionScope.SlideDirection.Start
    } else {
        AnimatedContentTransitionScope.SlideDirection.End
    }
    val ratio = slideDistanceRatio.coerceIn(0.04f, 0.5f)
    val enter = fadeIn(tween(250, easing = OneUiFadeEasing)) +
        slideIntoContainer(
            towards = direction,
            animationSpec = tween(330, easing = OneUiDecelerateEasing),
            initialOffset = { (it * ratio).roundToInt() }
        ) +
        scaleIn(
            initialScale = 0.97f,
            animationSpec = tween(330, easing = OneUiDecelerateEasing)
        )
    val exit = fadeOut(tween(180, easing = OneUiFadeEasing)) +
        slideOutOfContainer(
            towards = direction,
            animationSpec = tween(250, easing = OneUiSpatialEasing),
            targetOffset = { (it * (ratio * 0.65f)).roundToInt() }
        ) +
        scaleOut(
            targetScale = 0.98f,
            animationSpec = tween(220, easing = OneUiFadeEasing)
        )
    return enter togetherWith exit
}

fun <T> AnimatedContentTransitionScope<T>.noorContentTransform(
    enabled: Boolean,
    slideDistanceRatio: Float = 0.12f
): ContentTransform {
    return noorDirectionalContentTransform(
        enabled = enabled,
        isForward = true,
        slideDistanceRatio = slideDistanceRatio
    )
}

/**
 * Tactile One UI touch-down scale bounce without interfering with clicks or LazyList scrolling.
 */
fun Modifier.noorPressFeedback(
    enabled: Boolean = true,
    pressedScale: Float = 0.968f
): Modifier = composed {
    if (!enabled) return@composed this
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1.0f,
        animationSpec = noorBouncyFloatSpec(enabled = true),
        label = "noor_press_feedback"
    )
    this
        .pointerInput(Unit) {
            val touchSlop = viewConfiguration.touchSlop
            awaitEachGesture {
                val down = awaitFirstDown(
                    requireUnconsumed = false,
                    pass = PointerEventPass.Initial
                )
                isPressed = true
                val downPos = down.position
                try {
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val activeChange = event.changes.firstOrNull { it.id == down.id }
                        if (activeChange == null || !activeChange.pressed) {
                            break
                        }
                        val dx = abs(activeChange.position.x - downPos.x)
                        val dy = abs(activeChange.position.y - downPos.y)
                        if (dx > touchSlop || dy > touchSlop) {
                            break
                        }
                    }
                } finally {
                    isPressed = false
                }
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}
