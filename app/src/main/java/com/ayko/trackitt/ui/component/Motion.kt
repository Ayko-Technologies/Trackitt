package com.ayko.trackitt.ui.component

import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext

/** The app's one ease-out: quick to start, soft to land. */
val TrackittEaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

/** Banners and notices open into place and fold away, so the screen never jumps. */
val BannerEnter: EnterTransition =
    expandVertically(tween(250, easing = TrackittEaseOut), expandFrom = Alignment.Top) +
        fadeIn(tween(200, delayMillis = 50))

val BannerExit: ExitTransition =
    fadeOut(tween(120)) + shrinkVertically(tween(200, easing = TrackittEaseOut), shrinkTowards = Alignment.Top)

/** True when the user turned animations off, or a screen reader is reading: show things as they are. */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        val animationsOff = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        val screenReader = context.getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled == true
        animationsOff || screenReader
    }
}

/** Short, quiet buzzes. The phone's own "touch feedback" setting still decides whether they play. */
object Haptics {
    /** Something finished well: saved, counted, caught up. */
    fun success(view: View) {
        view.performHapticFeedback(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CONTEXT_CLICK,
        )
    }

    /** Something was removed. */
    fun warning(view: View) {
        view.performHapticFeedback(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS,
        )
    }
}
