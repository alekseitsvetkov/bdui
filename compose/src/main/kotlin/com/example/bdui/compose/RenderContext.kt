package com.example.bdui.compose

import com.example.bdui.core.EvalContext
import com.example.bdui.core.ExpressionEngine

/**
 * Context passed through the rendering tree.
 * Contains everything needed to evaluate expressions and render components.
 */
data class RenderContext(
    val evalContext: EvalContext,
    val engine: ExpressionEngine,
    val onAction: (action: BduiAction) -> Unit = {}
)

/**
 * Represents an action triggered by user interaction.
 */
sealed class BduiAction {
    data class Click(val nodeId: String?, val actionId: String?) : BduiAction()
    data class Custom(val nodeId: String?, val type: String, val payload: Map<String, Any?>) : BduiAction()
}


