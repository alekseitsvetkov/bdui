package com.example.bdui.core

/**
 * Представляет значение, которое может быть:
 * - Static: фиксированное значение, известное на этапе парсинга
 * - Expression: строковое выражение для вычисления во время выполнения
 * - Conditional: структура if-then-elseif-else
 */
sealed class DynamicValue<out T> {
    data class Static<T>(val value: T) : DynamicValue<T>()
    data class Expression<T>(val expr: String) : DynamicValue<T>()
    
    /**
     * Условное значение с опциональными ветками elseif.
     * 
     * Формат JSON:
     * ```json
     * {
     *   "if": "@{ condition1 }",
     *   "then": "value1",
     *   "elseif": [
     *     { "if": "@{ condition2 }", "then": "value2" },
     *     { "if": "@{ condition3 }", "then": "value3" }
     *   ],
     *   "else": "defaultValue"
     * }
     * ```
     */
    data class Conditional<T>(
        val condition: String,
        val thenValue: DynamicValue<T>,
        val elseIfBranches: List<ElseIfBranch<T>> = emptyList(),
        val elseValue: DynamicValue<T>?
    ) : DynamicValue<T>()
}

/**
 * Представляет ветку elseif в условном выражении.
 */
data class ElseIfBranch<out T>(
    val condition: String,
    val thenValue: DynamicValue<T>
)
