package com.example.bdui.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
data class BduiDocument(
    val variables: Map<String, JsonElement> = emptyMap(),
    val root: Node
)

@Serializable
data class Node(
    val id: String? = null,
    val type: String,
    val props: Map<String, JsonElement> = emptyMap(),
    val children: List<Node> = emptyList()
)

object BduiJson {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    fun parseDocument(raw: String): BduiDocument =
        json.decodeFromString(BduiDocument.serializer(), raw)
}

// Helpers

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
    else -> Value.Str(el.toString())
}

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
            val cond = this["if"]!!.jsonPrimitive.content
            val thenVal = this["then"]!!.toDynamicString()
            val elseVal = this["else"]?.toDynamicString()
            DynamicValue.Conditional(cond, thenVal, elseVal)
        } else {
            DynamicValue.Static(this.toString())
        }
    }
    else -> DynamicValue.Static(this.toString())
}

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
            val cond = this["if"]!!.jsonPrimitive.content
            val thenVal = this["then"]!!.toDynamicBoolean()
            val elseVal = this["else"]?.toDynamicBoolean()
            DynamicValue.Conditional(cond, thenVal, elseVal)
        } else {
            DynamicValue.Static(false)
        }
    }
    else -> DynamicValue.Static(false)
}
