@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.example.mayuranddhyeyinternshipproject.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateMotion

val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * Safely applies a Compose shared-bounds transition (550ms) when hosted inside a
 * SharedTransitionLayout + NavHost AnimatedVisibilityScope, and is a no-op in isolation/tests.
 */
@Composable
fun Modifier.medMateSharedBounds(key: String): Modifier {
    val sharedScope = LocalSharedTransitionScope.current
    val animatedScope = LocalNavAnimatedVisibilityScope.current
    val reducedMotion = LocalReducedMotion.current
    if (sharedScope == null || animatedScope == null) return this

    val duration = if (reducedMotion) MedMateMotion.REDUCED_FEEDBACK_MS else 500
    return with(sharedScope) {
        this@medMateSharedBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = animatedScope,
            boundsTransform = { _, _ ->
                tween(
                    durationMillis = duration,
                    easing = com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs.SmoothDecel
                )
            }
        )
    }
}
