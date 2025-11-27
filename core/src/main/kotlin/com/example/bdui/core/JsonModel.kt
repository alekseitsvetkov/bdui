package com.example.bdui.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

/**
 * Root document for a BDUI screen/widget.
 * 
 * @param variables Global variables available to all expressions
 * @param root The root UI node
 */
@Serializable
data class BduiDocument(
    val variables: Map<String, JsonElement> = emptyMap(),
    val root: Node
)

/**
 * Represents a UI component node.
 * 
 * @param id Optional unique identifier for the node
 * @param type Component type (e.g., "column", "row", "text", "button")
 * @param props Component properties (can be static or dynamic)
 * @param variables Local variables scoped to this node and its children
 * @param animations Animation configurations for properties
 * @param children Child nodes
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
 * JSON parser for BDUI documents.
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
// Helper functions for converting JSON to runtime types
// ============================================================================

/**
 * Converts a JsonElement to a runtime Value.
 * Supports primitives, objects, and arrays.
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
 * Extracts the expression from a string, removing @{ } wrapper if present.
 */
private fun extractExpression(raw: String): String {
    return if (raw.startsWith("@{") && raw.endsWith("}")) {
        raw.removePrefix("@{").removeSuffix("}").trim()
    } else {
        raw
    }
}

/**
 * Parses elseif branches from a JsonArray.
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
 * Converts a JsonElement to a DynamicValue<String>.
 * Supports:
 * - Plain strings
 * - Expression strings starting with "@{" and ending with "}"
 * - Conditional objects with "if", "then", "elseif", "else" keys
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
 * Converts a JsonElement to a DynamicValue<Boolean>.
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
 * Converts a JsonElement to a DynamicValue<Int>.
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
 * Converts a JsonElement to a DynamicValue<Double>.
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
