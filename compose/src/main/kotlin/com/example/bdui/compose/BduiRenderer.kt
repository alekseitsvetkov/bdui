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
 * Main entry point for rendering a BDUI document.
 * 
 * @param document The parsed BDUI document
 * @param onAction Callback for handling user actions
 */
@Composable
fun Bdui(
    document: BduiDocument,
    modifier: Modifier = Modifier,
    onAction: (BduiAction) -> Unit = {}
) {
    val engine = remember { ExpressionEngine() }
    val vars = remember(document) {
        document.variables.mapValues { (_, v) -> jsonElementToValue(v) }
    }
    val ctx = remember(vars, onAction) {
        RenderContext(
            evalContext = EvalContext(vars),
            engine = engine,
            onAction = onAction
        )
    }
    
    Box(modifier = modifier) {
        RenderNode(document.root, ctx)
    }
}

/**
 * Renders a single Node based on its type.
 */
@Composable
fun RenderNode(node: Node, ctx: RenderContext) {
    when (node.type) {
        "column" -> RenderColumn(node, ctx)
        "row" -> RenderRow(node, ctx)
        "box" -> RenderBox(node, ctx)
        "text" -> RenderText(node, ctx)
        "button" -> RenderButton(node, ctx)
        "spacer" -> RenderSpacer(node)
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
private fun RenderSpacer(node: Node) {
    val height = node.props["height"]?.jsonPrimitive?.intOrNull
    val width = node.props["width"]?.jsonPrimitive?.intOrNull
    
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

    val text = remember(node.id, ctx.evalContext) {
        textDv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() } ?: ""
    }

    val visible = remember(node.id, ctx.evalContext) {
        visibleDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    }
    
    val textColor = remember(node.id, ctx.evalContext) {
        textColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }?.let { parseColor(it) } ?: Color.Unspecified
    }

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

    val text = remember(node.id, ctx.evalContext) {
        textDv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() } ?: ""
    }

    val enabled = remember(node.id, ctx.evalContext) {
        enabledDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    }
    
    val backgroundColor = remember(node.id, ctx.evalContext) {
        backgroundColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }?.let { parseColor(it) }
    }
    
    val actionId = node.props["actionId"]?.jsonPrimitive?.content

    Button(
        onClick = { 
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

