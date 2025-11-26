package com.example.bdui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bdui.core.*

data class RenderContext(
    val evalContext: EvalContext,
    val engine: ExpressionEngine
)

@Composable
fun Bdui(document: BduiDocument) {
    val engine = remember { ExpressionEngine() }
    val vars = remember(document) {
        document.variables.mapValues { (_, v) -> jsonElementToValue(v) }
    }
    val ctx = remember(vars) {
        RenderContext(EvalContext(vars), engine)
    }
    RenderNode(document.root, ctx)
}

@Composable
fun RenderNode(node: Node, ctx: RenderContext) {
    when (node.type) {
        "column" -> RenderColumn(node, ctx)
        "row" -> RenderRow(node, ctx)
        "text" -> RenderText(node, ctx)
        "button" -> RenderButton(node, ctx)
        else -> {
            // unknown type - ignore for now
        }
    }
}

@Composable
private fun RenderColumn(node: Node, ctx: RenderContext) {
    val padding = (node.props["padding"]?.jsonPrimitive?.intOrNull ?: 0).dp
    Column(modifier = Modifier.padding(padding)) {
        node.children.forEach { child ->
            RenderNode(child, ctx)
        }
    }
}

@Composable
private fun RenderRow(node: Node, ctx: RenderContext) {
    val spacing = (node.props["spacing"]?.jsonPrimitive?.intOrNull ?: 0).dp
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        modifier = Modifier.fillMaxWidth()
    ) {
        node.children.forEach { child ->
            RenderNode(child, ctx)
        }
    }
}

@Composable
private fun RenderText(node: Node, ctx: RenderContext) {
    val textJson = node.props["text"] ?: return
    val visibleJson = node.props["visible"]
    val textDv = textJson.toDynamicString()
    val visibleDv = visibleJson?.toDynamicBoolean()

    val text = remember(node.id, ctx.evalContext) {
        textDv.evaluate(ctx.engine, ctx.evalContext) { v ->
            when (v) {
                is Value.Str -> v.v
                is Value.Num -> v.v.toString()
                is Value.Bool -> v.v.toString()
                Value.Null -> ""
            }
        } ?: ""
    }

    val visible = remember(node.id, ctx.evalContext) {
        visibleDv?.evaluate(ctx.engine, ctx.evalContext) { v ->
            (v as? Value.Bool)?.v ?: true
        } ?: true
    }

    if (!visible) return

    val textSize = (node.props["textSize"]?.jsonPrimitive?.intOrNull ?: 14).sp

    Text(
        text = text,
        fontSize = textSize
    )
}

@Composable
private fun RenderButton(node: Node, ctx: RenderContext) {
    val textJson = node.props["text"] ?: return
    val enabledJson = node.props["enabled"]
    val textDv = textJson.toDynamicString()
    val enabledDv = enabledJson?.toDynamicBoolean()

    val text = remember(node.id, ctx.evalContext) {
        textDv.evaluate(ctx.engine, ctx.evalContext) { v ->
            when (v) {
                is Value.Str -> v.v
                is Value.Num -> v.v.toString()
                is Value.Bool -> v.v.toString()
                Value.Null -> ""
            }
        } ?: ""
    }

    val enabled = remember(node.id, ctx.evalContext) {
        enabledDv?.evaluate(ctx.engine, ctx.evalContext) { v ->
            (v as? Value.Bool)?.v ?: true
        } ?: true
    }

    Button(
        onClick = { /* TODO: hook events later */ },
        enabled = enabled
    ) {
        Text(text)
    }
}
