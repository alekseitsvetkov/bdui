package com.example.bdui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bdui.core.*
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * Main entry point for rendering a BDUI document with reactive state.
 * 
 * @param state The reactive state holder for the document
 * @param onAction Callback for handling user actions
 */
@Composable
fun Bdui(
    state: BduiState,
    modifier: Modifier = Modifier,
    onAction: (BduiAction) -> Unit = {}
) {
    val engine = remember { ExpressionEngine() }
    
    // Create EvalContext from reactive state - this will recompose when variables change
    val evalContext = EvalContext(state.variables)
    
    val ctx = RenderContext(
        evalContext = evalContext,
        engine = engine,
        state = state,
        onAction = { action ->
            // Handle built-in actions
            when (action) {
                is BduiAction.SetVariable -> {
                    when (val value = action.value) {
                        is Boolean -> state.setBoolean(action.name, value)
                        is Number -> state.setNumber(action.name, value.toDouble())
                        is String -> state.setString(action.name, value)
                        else -> {}
                    }
                }
                is BduiAction.ToggleVariable -> {
                    state.toggleBoolean(action.name)
                }
                else -> {}
            }
            // Always forward to user callback
            onAction(action)
        }
    )
    
    Box(modifier = modifier) {
        RenderNode(state.document.root, ctx)
    }
}

/**
 * Convenience overload that creates a BduiState internally.
 * Use this for simple cases where you don't need to control state externally.
 */
@Composable
fun Bdui(
    document: BduiDocument,
    modifier: Modifier = Modifier,
    onAction: (BduiAction) -> Unit = {}
) {
    val state = rememberBduiState(document)
    Bdui(state = state, modifier = modifier, onAction = onAction)
}

/**
 * Creates a new RenderContext with scoped variables from a node.
 * Local variables shadow parent variables with the same name.
 */
private fun RenderContext.withScopedVariables(node: Node): RenderContext {
    if (node.variables.isEmpty()) {
        return this
    }
    
    // Convert node's local variables to Values
    val localVars = node.variables.mapValues { (_, v) -> jsonElementToValue(v) }
    
    // Create new EvalContext that extends parent with local variables
    val scopedEvalContext = evalContext.withAdditional(localVars)
    
    return copy(evalContext = scopedEvalContext)
}

/**
 * Renders a single Node based on its type.
 * If the node has local variables, they are scoped to this node and its children.
 */
@Composable
fun RenderNode(node: Node, ctx: RenderContext) {
    // Apply scoped variables if present
    val scopedCtx = ctx.withScopedVariables(node)
    
    when (node.type) {
        "column" -> RenderColumn(node, scopedCtx)
        "row" -> RenderRow(node, scopedCtx)
        "box" -> RenderBox(node, scopedCtx)
        "text" -> RenderText(node, scopedCtx)
        "button" -> RenderButton(node, scopedCtx)
        "spacer" -> RenderSpacer(node, scopedCtx)
        "animated_box" -> RenderAnimatedBox(node, scopedCtx)
        else -> {
            // Unknown type - render nothing but could log a warning
        }
    }
}

// ============================================================================
// Layout Components
// ============================================================================

@Composable
private fun RenderColumn(node: Node, ctx: RenderContext) {
    val padding = node.props["padding"]?.jsonPrimitive?.intOrNull ?: 0
    val spacing = node.props["spacing"]?.jsonPrimitive?.intOrNull ?: 0
    val horizontalAlignment = when (node.props["horizontalAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.CenterHorizontally
        "end" -> Alignment.End
        else -> Alignment.Start
    }
    
    val backgroundColor = node.props["backgroundColor"]?.let { parseColor(it.jsonPrimitive.content) }
    
    Column(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.dp),
        horizontalAlignment = horizontalAlignment
    ) {
        node.children.forEach { child ->
            RenderNode(child, ctx)
        }
    }
}

@Composable
private fun RenderRow(node: Node, ctx: RenderContext) {
    val padding = node.props["padding"]?.jsonPrimitive?.intOrNull ?: 0
    val spacing = node.props["spacing"]?.jsonPrimitive?.intOrNull ?: 0
    val verticalAlignment = when (node.props["verticalAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.CenterVertically
        "bottom" -> Alignment.Bottom
        else -> Alignment.Top
    }
    val horizontalArrangement = when (node.props["horizontalArrangement"]?.jsonPrimitive?.content) {
        "center" -> Arrangement.Center
        "end" -> Arrangement.End
        "spaceBetween" -> Arrangement.SpaceBetween
        "spaceAround" -> Arrangement.SpaceAround
        "spaceEvenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.spacedBy(spacing.dp)
    }
    
    val backgroundColor = node.props["backgroundColor"]?.let { parseColor(it.jsonPrimitive.content) }
    
    Row(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .fillMaxWidth(),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment
    ) {
        node.children.forEach { child ->
            RenderNode(child, ctx)
        }
    }
}

@Composable
private fun RenderBox(node: Node, ctx: RenderContext) {
    val padding = node.props["padding"]?.jsonPrimitive?.intOrNull ?: 0
    val backgroundColorJson = node.props["backgroundColor"]
    val contentAlignment = when (node.props["contentAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.Center
        "topStart" -> Alignment.TopStart
        "topCenter" -> Alignment.TopCenter
        "topEnd" -> Alignment.TopEnd
        "centerStart" -> Alignment.CenterStart
        "centerEnd" -> Alignment.CenterEnd
        "bottomStart" -> Alignment.BottomStart
        "bottomCenter" -> Alignment.BottomCenter
        "bottomEnd" -> Alignment.BottomEnd
        else -> Alignment.TopStart
    }
    
    // Support dynamic and animated background color
    val backgroundColorDv = backgroundColorJson?.toDynamicString()
    val rawColor = backgroundColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }
        ?.let { parseColor(it) }
    
    // Check for animation config
    val colorAnimConfig = parseAnimationConfig(node.animations["backgroundColor"])
    val backgroundColor = if (rawColor != null && colorAnimConfig != null) {
        animateColorValue(rawColor, colorAnimConfig).value
    } else {
        rawColor
    }
    
    Box(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp),
        contentAlignment = contentAlignment
    ) {
        node.children.forEach { child ->
            RenderNode(child, ctx)
        }
    }
}

/**
 * Animated Box with support for visibility, size, and color animations.
 */
@Composable
private fun RenderAnimatedBox(node: Node, ctx: RenderContext) {
    val paddingJson = node.props["padding"]
    val widthJson = node.props["width"]
    val heightJson = node.props["height"]
    val backgroundColorJson = node.props["backgroundColor"]
    val visibleJson = node.props["visible"]
    val alphaJson = node.props["alpha"]
    
    // Evaluate dynamic values
    val paddingDv = paddingJson?.toDynamicInt()
    val widthDv = widthJson?.toDynamicInt()
    val heightDv = heightJson?.toDynamicInt()
    val backgroundColorDv = backgroundColorJson?.toDynamicString()
    val visibleDv = visibleJson?.toDynamicBoolean()
    val alphaDv = alphaJson?.toDynamicDouble()
    
    val rawPadding = paddingDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() } ?: 0
    val rawWidth = widthDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    val rawHeight = heightDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    val rawColor = backgroundColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }?.let { parseColor(it) }
    val visible = visibleDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    val rawAlpha = (alphaDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber() } ?: 1.0).toFloat()
    
    // Get animation configs
    val paddingAnimConfig = parseAnimationConfig(node.animations["padding"])
    val widthAnimConfig = parseAnimationConfig(node.animations["width"])
    val heightAnimConfig = parseAnimationConfig(node.animations["height"])
    val colorAnimConfig = parseAnimationConfig(node.animations["backgroundColor"])
    val visibilityAnimConfig = parseVisibilityAnimationConfig(node.animations["visible"])
    val alphaAnimConfig = parseAnimationConfig(node.animations["alpha"])
    
    // Apply animations
    val animatedPadding = animateDpValue(rawPadding.dp, paddingAnimConfig).value
    val animatedWidth = rawWidth?.let { animateDpValue(it.dp, widthAnimConfig).value }
    val animatedHeight = rawHeight?.let { animateDpValue(it.dp, heightAnimConfig).value }
    val animatedColor = rawColor?.let { animateColorValue(it, colorAnimConfig).value }
    val animatedAlpha = animateFloatValue(rawAlpha, alphaAnimConfig).value
    
    val contentAlignment = when (node.props["contentAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.Center
        "topStart" -> Alignment.TopStart
        "topCenter" -> Alignment.TopCenter
        "topEnd" -> Alignment.TopEnd
        "centerStart" -> Alignment.CenterStart
        "centerEnd" -> Alignment.CenterEnd
        "bottomStart" -> Alignment.BottomStart
        "bottomCenter" -> Alignment.BottomCenter
        "bottomEnd" -> Alignment.BottomEnd
        else -> Alignment.TopStart
    }
    
    // Handle visibility animation
    if (visibilityAnimConfig != null) {
        AnimatedVisibility(
            visible = visible,
            enter = visibilityAnimConfig.toEnterTransition(),
            exit = visibilityAnimConfig.toExitTransition()
        ) {
            BoxContent(
                animatedPadding, animatedWidth, animatedHeight,
                animatedColor, animatedAlpha, contentAlignment, node, ctx
            )
        }
    } else if (visible) {
        BoxContent(
            animatedPadding, animatedWidth, animatedHeight,
            animatedColor, animatedAlpha, contentAlignment, node, ctx
        )
    }
}

@Composable
private fun BoxContent(
    padding: androidx.compose.ui.unit.Dp,
    width: androidx.compose.ui.unit.Dp?,
    height: androidx.compose.ui.unit.Dp?,
    backgroundColor: Color?,
    alpha: Float,
    contentAlignment: Alignment,
    node: Node,
    ctx: RenderContext
) {
    Box(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .then(if (width != null) Modifier.width(width) else Modifier)
            .then(if (height != null) Modifier.height(height) else Modifier)
            .padding(padding)
            .alpha(alpha),
        contentAlignment = contentAlignment
    ) {
        node.children.forEach { child ->
            RenderNode(child, ctx)
        }
    }
}

@Composable
private fun RenderSpacer(node: Node, ctx: RenderContext) {
    val heightJson = node.props["height"]
    val widthJson = node.props["width"]
    
    // Support dynamic height/width via expressions
    val heightDv = heightJson?.toDynamicInt()
    val widthDv = widthJson?.toDynamicInt()
    
    val rawHeight = heightDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    val rawWidth = widthDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    
    // Get animation configs
    val heightAnimConfig = parseAnimationConfig(node.animations["height"])
    val widthAnimConfig = parseAnimationConfig(node.animations["width"])
    
    // Apply animations
    val height = rawHeight?.let { animateDpValue(it.dp, heightAnimConfig).value }
    val width = rawWidth?.let { animateDpValue(it.dp, widthAnimConfig).value }
    
    Spacer(
        modifier = Modifier
            .then(if (height != null) Modifier.height(height) else Modifier)
            .then(if (width != null) Modifier.width(width) else Modifier)
    )
}

// ============================================================================
// Content Components
// ============================================================================

@Composable
private fun RenderText(node: Node, ctx: RenderContext) {
    val textJson = node.props["text"] ?: return
    val visibleJson = node.props["visible"]
    val textColorJson = node.props["textColor"]
    val textSizeJson = node.props["textSize"]
    val alphaJson = node.props["alpha"]
    
    val textDv = textJson.toDynamicString()
    val visibleDv = visibleJson?.toDynamicBoolean()
    val textColorDv = textColorJson?.toDynamicString()
    val textSizeDv = textSizeJson?.toDynamicInt()
    val alphaDv = alphaJson?.toDynamicDouble()

    // Evaluate dynamically
    val text = textDv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() } ?: ""
    val visible = visibleDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    val rawTextColor = textColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }
        ?.let { parseColor(it) } ?: Color.Unspecified
    val rawTextSize = textSizeDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() } ?: 14
    val rawAlpha = (alphaDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber() } ?: 1.0).toFloat()

    // Get animation configs
    val colorAnimConfig = parseAnimationConfig(node.animations["textColor"])
    val sizeAnimConfig = parseAnimationConfig(node.animations["textSize"])
    val alphaAnimConfig = parseAnimationConfig(node.animations["alpha"])
    val visibilityAnimConfig = parseVisibilityAnimationConfig(node.animations["visible"])
    
    // Apply animations
    val textColor = if (rawTextColor != Color.Unspecified && colorAnimConfig != null) {
        animateColorValue(rawTextColor, colorAnimConfig).value
    } else {
        rawTextColor
    }
    val textSize = animateIntValue(rawTextSize, sizeAnimConfig).value
    val alpha = animateFloatValue(rawAlpha, alphaAnimConfig).value
    
    val fontWeight = when (node.props["fontWeight"]?.jsonPrimitive?.content) {
        "bold" -> androidx.compose.ui.text.font.FontWeight.Bold
        "medium" -> androidx.compose.ui.text.font.FontWeight.Medium
        "light" -> androidx.compose.ui.text.font.FontWeight.Light
        else -> null
    }

    // Handle visibility animation
    if (visibilityAnimConfig != null) {
        AnimatedVisibility(
            visible = visible,
            enter = visibilityAnimConfig.toEnterTransition(),
            exit = visibilityAnimConfig.toExitTransition()
        ) {
            Text(
                text = text,
                fontSize = textSize.sp,
                color = textColor,
                fontWeight = fontWeight,
                modifier = Modifier.alpha(alpha)
            )
        }
    } else if (visible) {
        Text(
            text = text,
            fontSize = textSize.sp,
            color = textColor,
            fontWeight = fontWeight,
            modifier = Modifier.alpha(alpha)
        )
    }
}

@Composable
private fun RenderButton(node: Node, ctx: RenderContext) {
    val textJson = node.props["text"] ?: return
    val enabledJson = node.props["enabled"]
    val backgroundColorJson = node.props["backgroundColor"]
    
    val textDv = textJson.toDynamicString()
    val enabledDv = enabledJson?.toDynamicBoolean()
    val backgroundColorDv = backgroundColorJson?.toDynamicString()

    // Evaluate dynamically
    val text = textDv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() } ?: ""
    val enabled = enabledDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    val rawBackgroundColor = backgroundColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }
        ?.let { parseColor(it) }
    
    // Get animation config
    val colorAnimConfig = parseAnimationConfig(node.animations["backgroundColor"])
    
    // Apply animation
    val backgroundColor = rawBackgroundColor?.let {
        if (colorAnimConfig != null) {
            animateColorValue(it, colorAnimConfig).value
        } else {
            it
        }
    }
    
    val actionId = node.props["actionId"]?.jsonPrimitive?.content
    
    // Check for special actions in props
    val toggleVar = node.props["toggleVariable"]?.jsonPrimitive?.content
    val setVar = node.props["setVariable"]?.jsonPrimitive?.content
    val setVarValue = node.props["setVariableValue"]

    Button(
        onClick = { 
            // Handle special variable actions
            toggleVar?.let { 
                ctx.onAction(BduiAction.ToggleVariable(it))
            }
            setVar?.let { varName ->
                val value = setVarValue?.let { jsonElementToValue(it) }
                when (value) {
                    is Value.Bool -> ctx.onAction(BduiAction.SetVariable(varName, value.v))
                    is Value.Num -> ctx.onAction(BduiAction.SetVariable(varName, value.v))
                    is Value.Str -> ctx.onAction(BduiAction.SetVariable(varName, value.v))
                    else -> {}
                }
            }
            // Always fire click action
            ctx.onAction(BduiAction.Click(node.id, actionId))
        },
        enabled = enabled,
        colors = if (backgroundColor != null) {
            ButtonDefaults.buttonColors(containerColor = backgroundColor)
        } else {
            ButtonDefaults.buttonColors()
        }
    ) {
        Text(text)
    }
}

// ============================================================================
// Utilities
// ============================================================================

/**
 * Parses a color string in hex format (#RRGGBB or #AARRGGBB).
 */
private fun parseColor(colorString: String): Color? {
    if (!colorString.startsWith("#")) return null
    return try {
        val colorLong = colorString.removePrefix("#").toLong(16)
        when (colorString.length) {
            7 -> Color(0xFF000000 or colorLong) // #RRGGBB
            9 -> Color(colorLong) // #AARRGGBB
            else -> null
        }
    } catch (e: Exception) {
        null
    }
}
