package com.example.bdui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    val backgroundColor = node.props["backgroundColor"]?.let { parseColor(it.jsonPrimitive.content) }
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

@Composable
private fun RenderSpacer(node: Node, ctx: RenderContext) {
    val heightJson = node.props["height"]
    val widthJson = node.props["width"]
    
    // Support dynamic height/width via expressions
    val height = heightJson?.let { json ->
        val dv = json.toDynamicInt()
        dv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    }
    
    val width = widthJson?.let { json ->
        val dv = json.toDynamicInt()
        dv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    }
    
    Spacer(
        modifier = Modifier
            .then(if (height != null) Modifier.height(height.dp) else Modifier)
            .then(if (width != null) Modifier.width(width.dp) else Modifier)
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
    
    val textDv = textJson.toDynamicString()
    val visibleDv = visibleJson?.toDynamicBoolean()
    val textColorDv = textColorJson?.toDynamicString()

    // Evaluate dynamically - NO remember() so it recalculates on state change
    val text = textDv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() } ?: ""
    val visible = visibleDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    val textColor = textColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }
        ?.let { parseColor(it) } ?: Color.Unspecified

    if (!visible) return

    val textSize = node.props["textSize"]?.jsonPrimitive?.intOrNull ?: 14
    val fontWeight = when (node.props["fontWeight"]?.jsonPrimitive?.content) {
        "bold" -> androidx.compose.ui.text.font.FontWeight.Bold
        "medium" -> androidx.compose.ui.text.font.FontWeight.Medium
        "light" -> androidx.compose.ui.text.font.FontWeight.Light
        else -> null
    }

    Text(
        text = text,
        fontSize = textSize.sp,
        color = textColor,
        fontWeight = fontWeight
    )
}

@Composable
private fun RenderButton(node: Node, ctx: RenderContext) {
    val textJson = node.props["text"] ?: return
    val enabledJson = node.props["enabled"]
    val backgroundColorJson = node.props["backgroundColor"]
    
    val textDv = textJson.toDynamicString()
    val enabledDv = enabledJson?.toDynamicBoolean()
    val backgroundColorDv = backgroundColorJson?.toDynamicString()

    // Evaluate dynamically - NO remember() so it recalculates on state change
    val text = textDv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() } ?: ""
    val enabled = enabledDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    val backgroundColor = backgroundColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }
        ?.let { parseColor(it) }
    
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
