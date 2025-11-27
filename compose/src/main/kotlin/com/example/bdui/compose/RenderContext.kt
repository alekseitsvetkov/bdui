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
    val state: BduiState? = null,
    val onAction: (BduiAction) -> Unit = {}
)

/**
 * Represents an action triggered by user interaction.
 */
sealed class BduiAction {
    /**
     * A click action on a component.
     * @param nodeId The ID of the node that was clicked
     * @param actionId Optional action identifier from the JSON
     */
    data class Click(val nodeId: String?, val actionId: String?) : BduiAction()
    
    /**
     * A custom action with arbitrary payload.
     */
    data class Custom(val nodeId: String?, val type: String, val payload: Map<String, Any?>) : BduiAction()
    
    /**
     * Action to set a variable value.
     */
    data class SetVariable(val name: String, val value: Any?) : BduiAction()
    
    /**
     * Action to toggle a boolean variable.
     */
    data class ToggleVariable(val name: String) : BduiAction()
}
