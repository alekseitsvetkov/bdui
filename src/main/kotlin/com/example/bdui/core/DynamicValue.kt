package com.example.bdui.core

sealed class DynamicValue<out T> {
    data class Static<T>(val value: T) : DynamicValue<T>()
    data class Expression<T>(val expr: String) : DynamicValue<T>()
    data class Conditional<T>(
        val condition: String,
        val thenValue: DynamicValue<T>,
        val elseValue: DynamicValue<T>?
    ) : DynamicValue<T>()
}
