package com.example.bdui.core

/**
 * Represents a runtime value in the BDUI expression system.
 * 
 * Note: We don't use data classes here because they generate their own toString()
 * which would override our custom implementation.
 */
sealed class Value {
    class Bool(val v: Boolean) : Value() {
        override fun equals(other: Any?): Boolean = other is Bool && v == other.v
        override fun hashCode(): Int = v.hashCode()
    }
    
    class Num(val v: Double) : Value() {
        override fun equals(other: Any?): Boolean = other is Num && v == other.v
        override fun hashCode(): Int = v.hashCode()
    }
    
    class Str(val v: String) : Value() {
        override fun equals(other: Any?): Boolean = other is Str && v == other.v
        override fun hashCode(): Int = v.hashCode()
    }
    
    data object Null : Value()

    override fun toString(): String = when (this) {
        is Bool -> v.toString()
        is Num -> if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
        is Str -> v
        Null -> "null"
    }
    
    fun asBoolean(): Boolean = when (this) {
        is Bool -> v
        is Num -> v != 0.0
        is Str -> v.isNotEmpty()
        Null -> false
    }
    
    fun asString(): String = toString()
    
    fun asNumber(): Double = when (this) {
        is Num -> v
        is Str -> v.toDoubleOrNull() ?: 0.0
        is Bool -> if (v) 1.0 else 0.0
        Null -> 0.0
    }
}
