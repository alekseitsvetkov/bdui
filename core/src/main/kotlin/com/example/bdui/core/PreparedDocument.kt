package com.example.bdui.core

import kotlinx.serialization.json.*

/**
 * Подготовленный документ BDUI с предварительно распарсенными выражениями.
 * 
 * Использование PreparedDocument вместо BduiDocument позволяет избежать
 * повторного парсинга выражений при каждой рекомпозиции UI.
 * 
 * Процесс:
 * 1. JSON → BduiDocument (парсинг JSON)
 * 2. BduiDocument → PreparedDocument (парсинг выражений в AST)
 * 3. Рендеринг использует PreparedDocument (только eval, без парсинга)
 */
data class PreparedDocument(
    val variables: Map<String, JsonElement>,
    val templates: Map<String, PreparedNode>,
    val root: PreparedNode
)

/**
 * Подготовленный узел с предварительно распарсенными свойствами.
 */
data class PreparedNode(
    val id: String?,
    val type: String,
    val props: Map<String, PreparedProp>,
    val variables: Map<String, JsonElement>,
    val animations: Map<String, JsonElement>,
    val children: List<PreparedNode>
)

/**
 * Подготовленное свойство — выражение уже распарсено в AST.
 * 
 * Варианты:
 * - Static: фиксированное значение (строка, число, объект и т.д.)
 * - Dynamic: выражение с уже распарсенным AST
 * - Conditional: условное значение с распарсенными условиями
 */
sealed class PreparedProp {
    /**
     * Статическое значение, не требующее вычисления.
     */
    data class Static(val value: JsonElement) : PreparedProp()
    
    /**
     * Динамическое выражение с предварительно распарсенным AST.
     * @param expr Исходная строка выражения (для отладки)
     * @param ast Распарсенное AST-дерево
     */
    data class Dynamic(val expr: String, val ast: Expr) : PreparedProp()
    
    /**
     * Условное значение с распарсенными условиями.
     */
    data class Conditional(
        val conditionAst: Expr,
        val thenProp: PreparedProp,
        val elseIfBranches: List<PreparedElseIfBranch>,
        val elseProp: PreparedProp?
    ) : PreparedProp()
}

/**
 * Ветка elseif с предварительно распарсенным условием.
 */
data class PreparedElseIfBranch(
    val conditionAst: Expr,
    val thenProp: PreparedProp
)

// ============================================================================
// Функции подготовки документа
// ============================================================================

/**
 * Подготавливает документ, парся все выражения в AST.
 * Вызывается ОДИН раз при загрузке документа.
 */
fun BduiDocument.prepare(engine: ExpressionEngine): PreparedDocument {
    return PreparedDocument(
        variables = variables,
        templates = templates.mapValues { (_, node) -> node.prepareNode(engine) },
        root = root.prepareNode(engine)
    )
}

/**
 * Подготавливает узел, рекурсивно обрабатывая все свойства и детей.
 */
private fun Node.prepareNode(engine: ExpressionEngine): PreparedNode {
    return PreparedNode(
        id = id,
        type = type,
        props = props.mapValues { (_, json) -> json.prepareProp(engine) },
        variables = variables,
        animations = animations,
        children = children.map { it.prepareNode(engine) }
    )
}

/**
 * Подготавливает свойство, парся выражения в AST.
 */
private fun JsonElement.prepareProp(engine: ExpressionEngine): PreparedProp {
    return when (this) {
        is JsonPrimitive -> {
            if (isString) {
                val content = content
                if (content.startsWith("@{") && content.endsWith("}")) {
                    // Это выражение — парсим в AST
                    val expr = content.removePrefix("@{").removeSuffix("}").trim()
                    PreparedProp.Dynamic(expr, engine.parse(expr))
                } else {
                    PreparedProp.Static(this)
                }
            } else {
                PreparedProp.Static(this)
            }
        }
        is JsonObject -> {
            if ("if" in this) {
                // Условное значение
                val condRaw = this["if"]!!.jsonPrimitive.content
                val condExpr = extractExpression(condRaw)
                val condAst = engine.parse(condExpr)
                
                val thenProp = this["then"]!!.prepareProp(engine)
                
                val elseIfBranches = this["elseif"]?.jsonArray?.mapNotNull { element ->
                    if (element is JsonObject && "if" in element && "then" in element) {
                        val branchCondRaw = element["if"]!!.jsonPrimitive.content
                        val branchCondExpr = extractExpression(branchCondRaw)
                        val branchCondAst = engine.parse(branchCondExpr)
                        val branchThenProp = element["then"]!!.prepareProp(engine)
                        PreparedElseIfBranch(branchCondAst, branchThenProp)
                    } else null
                } ?: emptyList()
                
                val elseProp = this["else"]?.prepareProp(engine)
                
                PreparedProp.Conditional(condAst, thenProp, elseIfBranches, elseProp)
            } else {
                // Обычный объект — рекурсивно обрабатываем поля
                PreparedProp.Static(this)
            }
        }
        is JsonArray -> PreparedProp.Static(this)
        else -> PreparedProp.Static(JsonNull)
    }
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

// ============================================================================
// Функции вычисления подготовленных свойств
// ============================================================================

/**
 * Вычисляет подготовленное свойство в заданном контексте.
 * Не требует парсинга — AST уже готов!
 * 
 * Для Static-объектов рекурсивно вычисляет выражения внутри них.
 */
fun PreparedProp.evaluate(ctx: EvalContext): Value {
    return when (this) {
        is PreparedProp.Static -> evaluateJsonElementDeep(value, ctx)
        is PreparedProp.Dynamic -> ast.eval(ctx)  // Только eval, без парсинга!
        is PreparedProp.Conditional -> {
            if (conditionAst.eval(ctx).asBoolean()) {
                thenProp.evaluate(ctx)
            } else {
                // Проверяем ветки elseif
                for (branch in elseIfBranches) {
                    if (branch.conditionAst.eval(ctx).asBoolean()) {
                        return branch.thenProp.evaluate(ctx)
                    }
                }
                // Иначе — ветка else
                elseProp?.evaluate(ctx) ?: Value.Null
            }
        }
    }
}

/**
 * Рекурсивно вычисляет JsonElement, обрабатывая выражения внутри строк.
 * Это нужно для объектов типа addToListItem, где внутри могут быть выражения.
 */
private fun evaluateJsonElementDeep(element: JsonElement, ctx: EvalContext): Value {
    return when (element) {
        is JsonPrimitive -> {
            if (element.isString) {
                val content = element.content
                if (content.startsWith("@{") && content.endsWith("}")) {
                    // Это выражение — вычисляем (используем кэш через парсинг)
                    val expr = content.removePrefix("@{").removeSuffix("}").trim()
                    // Парсим и вычисляем (парсер кэширует AST)
                    val parser = ExpressionParser()
                    val ast = parser.parse(expr)
                    ast.eval(ctx)
                } else {
                    Value.Str(content)
                }
            } else {
                // Число, boolean и т.д.
                element.booleanOrNull?.let { Value.Bool(it) }
                    ?: element.doubleOrNull?.let { Value.Num(it) }
                    ?: Value.Null
            }
        }
        is JsonObject -> {
            // Рекурсивно вычисляем каждое поле
            val fields = element.entries.associate { (key, value) ->
                key to evaluateJsonElementDeep(value, ctx)
            }
            Value.Obj(fields)
        }
        is JsonArray -> {
            Value.Arr(element.map { evaluateJsonElementDeep(it, ctx) })
        }
        else -> Value.Null
    }
}

/**
 * Вычисляет свойство и преобразует в строку.
 */
fun PreparedProp.evaluateString(ctx: EvalContext): String? {
    return when (this) {
        is PreparedProp.Static -> {
            when (value) {
                is JsonPrimitive -> value.content
                else -> value.toString()
            }
        }
        is PreparedProp.Dynamic -> ast.eval(ctx).asString()
        is PreparedProp.Conditional -> evaluate(ctx).asString()
    }
}

/**
 * Вычисляет свойство и преобразует в Int.
 */
fun PreparedProp.evaluateInt(ctx: EvalContext): Int? {
    return when (this) {
        is PreparedProp.Static -> {
            when (value) {
                is JsonPrimitive -> value.intOrNull
                else -> null
            }
        }
        is PreparedProp.Dynamic -> ast.eval(ctx).asNumber().toInt()
        is PreparedProp.Conditional -> evaluate(ctx).asNumber().toInt()
    }
}

/**
 * Вычисляет свойство и преобразует в Double.
 */
fun PreparedProp.evaluateDouble(ctx: EvalContext): Double? {
    return when (this) {
        is PreparedProp.Static -> {
            when (value) {
                is JsonPrimitive -> value.doubleOrNull
                else -> null
            }
        }
        is PreparedProp.Dynamic -> ast.eval(ctx).asNumber()
        is PreparedProp.Conditional -> evaluate(ctx).asNumber()
    }
}

/**
 * Вычисляет свойство и преобразует в Boolean.
 */
fun PreparedProp.evaluateBoolean(ctx: EvalContext): Boolean? {
    return when (this) {
        is PreparedProp.Static -> {
            when (value) {
                is JsonPrimitive -> value.booleanOrNull ?: value.content.toBooleanStrictOrNull()
                else -> null
            }
        }
        is PreparedProp.Dynamic -> ast.eval(ctx).asBoolean()
        is PreparedProp.Conditional -> evaluate(ctx).asBoolean()
    }
}

/**
 * Получает статическое значение строки без вычисления.
 * Возвращает null если это динамическое выражение.
 */
fun PreparedProp.staticStringOrNull(): String? {
    return when (this) {
        is PreparedProp.Static -> (value as? JsonPrimitive)?.content
        else -> null
    }
}

/**
 * Получает статическое значение Int без вычисления.
 */
fun PreparedProp.staticIntOrNull(): Int? {
    return when (this) {
        is PreparedProp.Static -> (value as? JsonPrimitive)?.intOrNull
        else -> null
    }
}

/**
 * Получает статическое значение Boolean без вычисления.
 */
fun PreparedProp.staticBooleanOrNull(): Boolean? {
    return when (this) {
        is PreparedProp.Static -> (value as? JsonPrimitive)?.booleanOrNull
        else -> null
    }
}

/**
 * Проверяет, является ли свойство статическим (не требует вычисления).
 */
fun PreparedProp.isStatic(): Boolean = this is PreparedProp.Static

