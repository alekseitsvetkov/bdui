package com.example.bdui.core

/**
 * Represents a value that can be:
 * - Static: a fixed value known at parse time
 * - Expression: a string expression to evaluate at runtime
 * - Conditional: an if-then-else structure
 */
sealed class DynamicValue<out T> {
    data class Static<T>(val value: T) : DynamicValue<T>()
    data class Expression<T>(val expr: String) : DynamicValue<T>()
    data class Conditional<T>(
        val condition: String,
        val thenValue: DynamicValue<T>,
        val elseValue: DynamicValue<T>?
    ) : DynamicValue<T>()
}


