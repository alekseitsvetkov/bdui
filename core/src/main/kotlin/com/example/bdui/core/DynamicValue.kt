package com.example.bdui.core

/**
 * Represents a value that can be:
 * - Static: a fixed value known at parse time
 * - Expression: a string expression to evaluate at runtime
 * - Conditional: an if-then-elseif-else structure
 */
sealed class DynamicValue<out T> {
    data class Static<T>(val value: T) : DynamicValue<T>()
    data class Expression<T>(val expr: String) : DynamicValue<T>()
    
    /**
     * Conditional value with optional elseif branches.
     * 
     * JSON format:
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
 * Represents an elseif branch in a conditional.
 */
data class ElseIfBranch<out T>(
    val condition: String,
    val thenValue: DynamicValue<T>
)
