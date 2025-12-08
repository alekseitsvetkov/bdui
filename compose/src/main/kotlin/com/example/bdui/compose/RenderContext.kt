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
    
    // ========================================================================
    // Действия со списками
    // ========================================================================
    
    /**
     * Добавить элемент в список.
     * @param listName Имя переменной-списка
     * @param item Элемент для добавления (Value или Map для объекта)
     */
    data class AddToList(val listName: String, val item: Any?) : BduiAction()
    
    /**
     * Удалить элемент из списка по индексу.
     */
    data class RemoveFromList(val listName: String, val index: Int) : BduiAction()
    
    /**
     * Удалить последний элемент из списка.
     */
    data class RemoveLastFromList(val listName: String) : BduiAction()
    
    /**
     * Очистить список.
     */
    data class ClearList(val listName: String) : BduiAction()
    
    /**
     * Обновить поле элемента в списке.
     * @param listName Имя списка
     * @param index Индекс элемента
     * @param fieldName Имя поля для обновления
     * @param fieldValue Новое значение
     */
    data class UpdateListItemField(
        val listName: String,
        val index: Int,
        val fieldName: String,
        val fieldValue: Any?
    ) : BduiAction()
}
