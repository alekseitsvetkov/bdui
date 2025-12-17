package com.example.bdui.compose

import com.example.bdui.core.EvalContext
import com.example.bdui.core.ExpressionEngine

/**
 * Тип родительского layout scope.
 * Используется для применения scope-зависимых модификаторов (align, weight).
 */
enum class LayoutScope {
    /** Вне контейнера или неизвестный scope */
    NONE,
    /** Внутри Box — доступен Modifier.align(Alignment) */
    BOX,
    /** Внутри Row — доступны Modifier.align(Alignment.Vertical), Modifier.weight() */
    ROW,
    /** Внутри Column — доступны Modifier.align(Alignment.Horizontal), Modifier.weight() */
    COLUMN
}

/**
 * Контекст, передаваемый через дерево рендеринга.
 * Содержит всё необходимое для вычисления выражений и рендеринга компонентов.
 */
data class RenderContext(
    val evalContext: EvalContext,
    val engine: ExpressionEngine,
    val state: BduiState? = null,
    val componentRegistry: BduiComponentRegistry? = null,
    val templates: Map<String, com.example.bdui.core.Node> = emptyMap(),
    /** Подготовленные шаблоны с предварительно распарсенными выражениями */
    val preparedTemplates: Map<String, com.example.bdui.core.PreparedNode> = emptyMap(),
    val layoutScope: LayoutScope = LayoutScope.NONE,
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
    
    // ========================================================================
    // Действия с Input компонентами
    // ========================================================================
    
    /**
     * Текст в поле ввода изменился.
     * @param nodeId ID узла текстового поля
     * @param value Новое значение текста
     */
    data class TextChanged(val nodeId: String?, val value: String) : BduiAction()
    
    /**
     * Состояние чекбокса или переключателя изменилось.
     * @param nodeId ID узла
     * @param checked Новое состояние
     */
    data class CheckedChanged(val nodeId: String?, val checked: Boolean) : BduiAction()
}
