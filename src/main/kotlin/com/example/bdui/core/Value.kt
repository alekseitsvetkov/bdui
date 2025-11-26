package com.example.bdui.core

sealed class Value {
    data class Bool(val v: Boolean) : Value()
    data class Num(val v: Double) : Value()
    data class Str(val v: String) : Value()
    object Null : Value()

    override fun toString(): String = when (this) {
        is Bool -> v.toString()
        is Num -> v.toString()
        is Str -> v
        Null -> "null"
    }
}
