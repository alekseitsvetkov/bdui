package com.example.bdui.compose

import com.example.bdui.core.EvalContext
import com.example.bdui.core.ExpressionEngine

/**
 * Контекст, передаваемый через дерево рендеринга.
 * Содержит всё необходимое для вычисления выражений и рендеринга компонентов.
 */
data class RenderContext(
    val evalContext: EvalContext,
    val engine: ExpressionEngine,
    val state: BduiState? = null,
    val onAction: (BduiAction) -> Unit = {}
)

/**
 * Представляет действие, вызванное взаимодействием пользователя.
 */
sealed class BduiAction {
    /**
     * Действие клика на компоненте.
     * @param nodeId ID узла, по которому кликнули
     * @param actionId Опциональный идентификатор действия из JSON
     */
    data class Click(val nodeId: String?, val actionId: String?) : BduiAction()
    
    /**
     * Пользовательское действие с произвольными данными.
     */
    data class Custom(val nodeId: String?, val type: String, val payload: Map<String, Any?>) : BduiAction()
    
    /**
     * Действие для установки значения переменной.
     */
    data class SetVariable(val name: String, val value: Any?) : BduiAction()
    
    /**
     * Действие для переключения булевой переменной.
     */
    data class ToggleVariable(val name: String) : BduiAction()
}
