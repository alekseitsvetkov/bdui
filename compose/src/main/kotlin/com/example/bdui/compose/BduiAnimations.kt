package com.example.bdui.compose

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.serialization.json.*

/**
 * Конфигурация анимации, распарсенная из JSON.
 */
data class AnimationConfig(
    val duration: Int = 300,
    val easing: EasingType = EasingType.EASE_IN_OUT,
    val delay: Int = 0
)

enum class EasingType {
    LINEAR,
    EASE_IN,
    EASE_OUT,
    EASE_IN_OUT,
    SPRING;
    
    fun toEasing(): Easing = when (this) {
        LINEAR -> LinearEasing
        EASE_IN -> FastOutSlowInEasing
        EASE_OUT -> LinearOutSlowInEasing
        EASE_IN_OUT -> FastOutSlowInEasing
        SPRING -> FastOutSlowInEasing // Spring обрабатывается отдельно
    }
}

/**
 * Конфигурация анимации видимости.
 */
data class VisibilityAnimationConfig(
    val enter: EnterTransitionType = EnterTransitionType.FADE_IN,
    val exit: ExitTransitionType = ExitTransitionType.FADE_OUT,
    val duration: Int = 300
)

enum class EnterTransitionType {
    FADE_IN,
    SLIDE_IN_VERTICALLY,
    SLIDE_IN_HORIZONTALLY,
    SCALE_IN,
    EXPAND_VERTICALLY,
    EXPAND_HORIZONTALLY
}

enum class ExitTransitionType {
    FADE_OUT,
    SLIDE_OUT_VERTICALLY,
    SLIDE_OUT_HORIZONTALLY,
    SCALE_OUT,
    SHRINK_VERTICALLY,
    SHRINK_HORIZONTALLY
}

/**
 * Парсит конфигурацию анимации из JSON.
 */
fun parseAnimationConfig(json: JsonElement?): AnimationConfig? {
    if (json == null) return null
    
    return when (json) {
        is JsonPrimitive -> {
            // Простая длительность: "animations": { "color": 300 }
            AnimationConfig(duration = json.intOrNull ?: 300)
        }
        is JsonObject -> {
            val duration = json["duration"]?.jsonPrimitive?.intOrNull ?: 300
            val delay = json["delay"]?.jsonPrimitive?.intOrNull ?: 0
            val easingStr = json["easing"]?.jsonPrimitive?.content?.uppercase() ?: "EASE_IN_OUT"
            val easing = try {
                EasingType.valueOf(easingStr.replace("-", "_").replace(" ", "_"))
            } catch (e: Exception) {
                EasingType.EASE_IN_OUT
            }
            AnimationConfig(duration, easing, delay)
        }
        else -> null
    }
}

/**
 * Парсит конфигурацию анимации видимости из JSON.
 */
fun parseVisibilityAnimationConfig(json: JsonElement?): VisibilityAnimationConfig? {
    if (json == null) return null
    
    return when (json) {
        is JsonPrimitive -> {
            VisibilityAnimationConfig(duration = json.intOrNull ?: 300)
        }
        is JsonObject -> {
            val duration = json["duration"]?.jsonPrimitive?.intOrNull ?: 300
            val enterStr = json["enter"]?.jsonPrimitive?.content?.uppercase() ?: "FADE_IN"
            val exitStr = json["exit"]?.jsonPrimitive?.content?.uppercase() ?: "FADE_OUT"
            
            val enter = try {
                EnterTransitionType.valueOf(enterStr.replace("-", "_").replace(" ", "_"))
            } catch (e: Exception) {
                EnterTransitionType.FADE_IN
            }
            
            val exit = try {
                ExitTransitionType.valueOf(exitStr.replace("-", "_").replace(" ", "_"))
            } catch (e: Exception) {
                ExitTransitionType.FADE_OUT
            }
            
            VisibilityAnimationConfig(enter, exit, duration)
        }
        else -> null
    }
}

/**
 * Создаёт enter-переход из конфигурации.
 */
fun VisibilityAnimationConfig.toEnterTransition(): EnterTransition {
    val spec = tween<Float>(durationMillis = duration)
    val offsetSpec = tween<IntOffset>(durationMillis = duration)
    val sizeSpec = tween<IntSize>(durationMillis = duration)
    
    return when (enter) {
        EnterTransitionType.FADE_IN -> fadeIn(spec)
        EnterTransitionType.SLIDE_IN_VERTICALLY -> slideInVertically(offsetSpec) { -it }
        EnterTransitionType.SLIDE_IN_HORIZONTALLY -> slideInHorizontally(offsetSpec) { -it }
        EnterTransitionType.SCALE_IN -> scaleIn(spec)
        EnterTransitionType.EXPAND_VERTICALLY -> expandVertically(sizeSpec)
        EnterTransitionType.EXPAND_HORIZONTALLY -> expandHorizontally(sizeSpec)
    }
}

/**
 * Создаёт exit-переход из конфигурации.
 */
fun VisibilityAnimationConfig.toExitTransition(): ExitTransition {
    val spec = tween<Float>(durationMillis = duration)
    val offsetSpec = tween<IntOffset>(durationMillis = duration)
    val sizeSpec = tween<IntSize>(durationMillis = duration)
    
    return when (exit) {
        ExitTransitionType.FADE_OUT -> fadeOut(spec)
        ExitTransitionType.SLIDE_OUT_VERTICALLY -> slideOutVertically(offsetSpec) { it }
        ExitTransitionType.SLIDE_OUT_HORIZONTALLY -> slideOutHorizontally(offsetSpec) { it }
        ExitTransitionType.SCALE_OUT -> scaleOut(spec)
        ExitTransitionType.SHRINK_VERTICALLY -> shrinkVertically(sizeSpec)
        ExitTransitionType.SHRINK_HORIZONTALLY -> shrinkHorizontally(sizeSpec)
    }
}

/**
 * Анимирует значение Color.
 */
@Composable
fun animateColorValue(
    targetValue: Color,
    config: AnimationConfig?
): State<Color> {
    return if (config != null) {
        val spec = if (config.easing == EasingType.SPRING) {
            spring<Color>()
        } else {
            tween<Color>(
                durationMillis = config.duration,
                delayMillis = config.delay,
                easing = config.easing.toEasing()
            )
        }
        animateColorAsState(
            targetValue = targetValue,
            animationSpec = spec,
            label = "colorAnimation"
        )
    } else {
        animateColorAsState(targetValue = targetValue, label = "colorAnimation")
    }
}

/**
 * Анимирует значение Dp.
 */
@Composable
fun animateDpValue(
    targetValue: Dp,
    config: AnimationConfig?
): State<Dp> {
    return if (config != null) {
        val spec = if (config.easing == EasingType.SPRING) {
            spring<Dp>()
        } else {
            tween<Dp>(
                durationMillis = config.duration,
                delayMillis = config.delay,
                easing = config.easing.toEasing()
            )
        }
        animateDpAsState(
            targetValue = targetValue,
            animationSpec = spec,
            label = "dpAnimation"
        )
    } else {
        animateDpAsState(targetValue = targetValue, label = "dpAnimation")
    }
}

/**
 * Анимирует значение Float.
 */
@Composable
fun animateFloatValue(
    targetValue: Float,
    config: AnimationConfig?
): State<Float> {
    return if (config != null) {
        val spec = if (config.easing == EasingType.SPRING) {
            spring<Float>()
        } else {
            tween<Float>(
                durationMillis = config.duration,
                delayMillis = config.delay,
                easing = config.easing.toEasing()
            )
        }
        animateFloatAsState(
            targetValue = targetValue,
            animationSpec = spec,
            label = "floatAnimation"
        )
    } else {
        animateFloatAsState(targetValue = targetValue, label = "floatAnimation")
    }
}

/**
 * Анимирует значение Int.
 */
@Composable
fun animateIntValue(
    targetValue: Int,
    config: AnimationConfig?
): State<Int> {
    return if (config != null) {
        val spec = if (config.easing == EasingType.SPRING) {
            spring<Int>()
        } else {
            tween<Int>(
                durationMillis = config.duration,
                delayMillis = config.delay,
                easing = config.easing.toEasing()
            )
        }
        animateIntAsState(
            targetValue = targetValue,
            animationSpec = spec,
            label = "intAnimation"
        )
    } else {
        animateIntAsState(targetValue = targetValue, label = "intAnimation")
    }
}

