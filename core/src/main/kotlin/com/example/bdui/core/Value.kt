package com.example.bdui.core

/**
 * Представляет значение времени выполнения в системе выражений BDUI.
 * 
 * Примечание: Мы не используем data-классы, потому что они генерируют свой toString(),
 * который переопределил бы нашу пользовательскую реализацию.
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
    
    /**
     * Объектное значение - словарь строковых ключей и экземпляров Value.
     * Поддерживает доступ через точечную нотацию в выражениях: item.name, item.price
     */
    class Obj(val fields: Map<String, Value>) : Value() {
        override fun equals(other: Any?): Boolean = other is Obj && fields == other.fields
        override fun hashCode(): Int = fields.hashCode()
        
        fun get(key: String): Value = fields[key] ?: Null
    }
    
    /**
     * Массив значений - список экземпляров Value.
     * Полезен для привязки данных к спискам.
     */
    class Arr(val items: List<Value>) : Value() {
        override fun equals(other: Any?): Boolean = other is Arr && items == other.items
        override fun hashCode(): Int = items.hashCode()
        
        fun get(index: Int): Value = items.getOrNull(index) ?: Null
        val size: Int get() = items.size
    }
    
    data object Null : Value()

    override fun toString(): String = when (this) {
        is Bool -> v.toString()
        is Num -> if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
        is Str -> v
        is Obj -> fields.entries.joinToString(", ", "{", "}") { "${it.key}: ${it.value}" }
        is Arr -> items.joinToString(", ", "[", "]") { it.toString() }
        Null -> "null"
    }
    
    fun asBoolean(): Boolean = when (this) {
        is Bool -> v
        is Num -> v != 0.0
        is Str -> v.isNotEmpty()
        is Obj -> fields.isNotEmpty()
        is Arr -> items.isNotEmpty()
        Null -> false
    }
    
    fun asString(): String = toString()
    
    fun asNumber(): Double = when (this) {
        is Num -> v
        is Str -> v.toDoubleOrNull() ?: 0.0
        is Bool -> if (v) 1.0 else 0.0
        is Obj -> 0.0
        is Arr -> items.size.toDouble()
        Null -> 0.0
    }
}
