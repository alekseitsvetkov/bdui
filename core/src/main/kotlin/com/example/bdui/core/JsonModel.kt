package com.example.bdui.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

/**
 * Корневой документ для экрана/виджета BDUI.
 * 
 * @param variables Глобальные переменные, доступные всем выражениям
 * @param templates Переиспользуемые шаблоны компонентов
 * @param root Корневой UI-узел
 */
@Serializable
data class BduiDocument(
    val variables: Map<String, JsonElement> = emptyMap(),
    val templates: Map<String, Node> = emptyMap(),
    val root: Node
)

/**
 * Представляет узел UI-компонента.
 * 
 * @param id Опциональный уникальный идентификатор узла
 * @param type Тип компонента (например, "column", "row", "text", "button")
 * @param props Свойства компонента (могут быть статическими или динамическими)
 * @param variables Локальные переменные, доступные этому узлу и его потомкам
 * @param animations Конфигурации анимаций для свойств
 * @param children Дочерние узлы
 */
@Serializable
data class Node(
    val id: String? = null,
    val type: String,
    val props: Map<String, JsonElement> = emptyMap(),
    val variables: Map<String, JsonElement> = emptyMap(),
    val animations: Map<String, JsonElement> = emptyMap(),
    val children: List<Node> = emptyList()
)

/**
 * JSON-парсер для документов BDUI.
 */
object BduiJson {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parseDocument(raw: String): BduiDocument =
        json.decodeFromString(BduiDocument.serializer(), raw)
}

// ============================================================================
// Вспомогательные функции для преобразования JSON в типы времени выполнения
// ============================================================================

/**
 * Преобразует JsonElement в значение Value времени выполнения.
 * Поддерживает примитивы, объекты и массивы.
 */
fun jsonElementToValue(el: JsonElement): Value = when (el) {
    is JsonPrimitive -> {
        if (el.isString) {
            Value.Str(el.content)
        } else {
            el.booleanOrNull?.let { Value.Bool(it) }
                ?: el.doubleOrNull?.let { Value.Num(it) }
                ?: Value.Null
        }
    }
    is JsonObject -> {
        Value.Obj(el.mapValues { (_, v) -> jsonElementToValue(v) })
    }
    is JsonArray -> {
        Value.Arr(el.map { jsonElementToValue(it) })
    }
    else -> Value.Null
}

/**
 * Извлекает выражение из строки, удаляя обёртку @{ }, если она присутствует.
 */
private fun extractExpression(raw: String): String {
    return if (raw.startsWith("@{") && raw.endsWith("}")) {
        raw.removePrefix("@{").removeSuffix("}").trim()
    } else {
        raw
    }
}

/**
 * Парсит ветки elseif из JsonArray.
 */
private fun <T> parseElseIfBranches(
    elseIfArray: JsonArray,
    valueParser: (JsonElement) -> DynamicValue<T>
): List<ElseIfBranch<T>> {
    return elseIfArray.mapNotNull { element ->
        if (element is JsonObject && "if" in element && "then" in element) {
            val condRaw = element["if"]!!.jsonPrimitive.content
            val cond = extractExpression(condRaw)
            val thenVal = valueParser(element["then"]!!)
            ElseIfBranch(cond, thenVal)
        } else {
            null
        }
    }
}

/**
 * Преобразует JsonElement в DynamicValue<String>.
 * Поддерживает:
 * - Обычные строки
 * - Строки-выражения, начинающиеся с "@{" и заканчивающиеся на "}"
 * - Условные объекты с ключами "if", "then", "elseif", "else"
 */
fun JsonElement.toDynamicString(): DynamicValue<String> = when (this) {
    is JsonPrimitive -> {
        val content = content
        if (isString && content.startsWith("@{") && content.endsWith("}")) {
            DynamicValue.Expression(content.removePrefix("@{").removeSuffix("}").trim())
        } else {
            DynamicValue.Static(content)
        }
    }
    is JsonObject -> {
        if ("if" in this) {
            val condRaw = this["if"]!!.jsonPrimitive.content
            val cond = extractExpression(condRaw)
            val thenVal = this["then"]!!.toDynamicString()
            val elseIfBranches = this["elseif"]?.jsonArray?.let { 
                parseElseIfBranches(it) { el -> el.toDynamicString() }
            } ?: emptyList()
            val elseVal = this["else"]?.toDynamicString()
            DynamicValue.Conditional(cond, thenVal, elseIfBranches, elseVal)
        } else {
            DynamicValue.Static(this.toString())
        }
    }
    else -> DynamicValue.Static(this.toString())
}

/**
 * Преобразует JsonElement в DynamicValue<Boolean>.
 */
fun JsonElement.toDynamicBoolean(): DynamicValue<Boolean> = when (this) {
    is JsonPrimitive -> {
        if (isString) {
            val content = content
            if (content.startsWith("@{") && content.endsWith("}")) {
                DynamicValue.Expression(content.removePrefix("@{").removeSuffix("}").trim())
            } else {
                DynamicValue.Static(content.toBooleanStrictOrNull() ?: false)
            }
        } else {
            DynamicValue.Static(booleanOrNull ?: false)
        }
    }
    is JsonObject -> {
        if ("if" in this) {
            val condRaw = this["if"]!!.jsonPrimitive.content
            val cond = extractExpression(condRaw)
            val thenVal = this["then"]!!.toDynamicBoolean()
            val elseIfBranches = this["elseif"]?.jsonArray?.let {
                parseElseIfBranches(it) { el -> el.toDynamicBoolean() }
            } ?: emptyList()
            val elseVal = this["else"]?.toDynamicBoolean()
            DynamicValue.Conditional(cond, thenVal, elseIfBranches, elseVal)
        } else {
            DynamicValue.Static(false)
        }
    }
    else -> DynamicValue.Static(false)
}

/**
 * Преобразует JsonElement в DynamicValue<Int>.
 */
fun JsonElement.toDynamicInt(): DynamicValue<Int> = when (this) {
    is JsonPrimitive -> {
        if (isString) {
            val content = content
            if (content.startsWith("@{") && content.endsWith("}")) {
                DynamicValue.Expression(content.removePrefix("@{").removeSuffix("}").trim())
            } else {
                DynamicValue.Static(content.toIntOrNull() ?: 0)
            }
        } else {
            DynamicValue.Static(intOrNull ?: 0)
        }
    }
    is JsonObject -> {
        if ("if" in this) {
            val condRaw = this["if"]!!.jsonPrimitive.content
            val cond = extractExpression(condRaw)
            val thenVal = this["then"]!!.toDynamicInt()
            val elseIfBranches = this["elseif"]?.jsonArray?.let {
                parseElseIfBranches(it) { el -> el.toDynamicInt() }
            } ?: emptyList()
            val elseVal = this["else"]?.toDynamicInt()
            DynamicValue.Conditional(cond, thenVal, elseIfBranches, elseVal)
        } else {
            DynamicValue.Static(0)
        }
    }
    else -> DynamicValue.Static(0)
}

/**
 * Преобразует JsonElement в DynamicValue<Double>.
 */
fun JsonElement.toDynamicDouble(): DynamicValue<Double> = when (this) {
    is JsonPrimitive -> {
        if (isString) {
            val content = content
            if (content.startsWith("@{") && content.endsWith("}")) {
                DynamicValue.Expression(content.removePrefix("@{").removeSuffix("}").trim())
            } else {
                DynamicValue.Static(content.toDoubleOrNull() ?: 0.0)
            }
        } else {
            DynamicValue.Static(doubleOrNull ?: 0.0)
        }
    }
    is JsonObject -> {
        if ("if" in this) {
            val condRaw = this["if"]!!.jsonPrimitive.content
            val cond = extractExpression(condRaw)
            val thenVal = this["then"]!!.toDynamicDouble()
            val elseIfBranches = this["elseif"]?.jsonArray?.let {
                parseElseIfBranches(it) { el -> el.toDynamicDouble() }
            } ?: emptyList()
            val elseVal = this["else"]?.toDynamicDouble()
            DynamicValue.Conditional(cond, thenVal, elseIfBranches, elseVal)
        } else {
            DynamicValue.Static(0.0)
        }
    }
    else -> DynamicValue.Static(0.0)
}
