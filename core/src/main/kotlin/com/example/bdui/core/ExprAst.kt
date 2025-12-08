package com.example.bdui.core

/**
 * Абстрактное синтаксическое дерево для выражений BDUI.
 */
sealed class Expr {
    data class Literal(val value: Value) : Expr()
    data class Variable(val name: String) : Expr()
    data class Unary(val op: UnaryOp, val expr: Expr) : Expr()
    data class Binary(val left: Expr, val op: BinaryOp, val right: Expr) : Expr()
    
    /**
     * Тернарное условное выражение: condition ? thenExpr : elseExpr
     */
    data class Ternary(val condition: Expr, val thenExpr: Expr, val elseExpr: Expr) : Expr()
    
    /**
     * Выражение вызова функции: functionName(arg1, arg2, ...)
     */
    data class FunctionCall(val name: String, val args: List<Expr>) : Expr()
    
    /**
     * Выражение доступа к члену объекта: object.field или object["field"]
     */
    data class MemberAccess(val obj: Expr, val member: String) : Expr()
    
    /**
     * Выражение доступа по индексу: array[index]
     */
    data class IndexAccess(val obj: Expr, val index: Expr) : Expr()
}

enum class UnaryOp { 
    NOT,    // !
    MINUS   // - (унарное отрицание)
}

enum class BinaryOp { 
    // Логические
    AND,    // &&
    OR,     // ||
    
    // Равенство
    EQ,     // ==
    NEQ,    // !=
    
    // Сравнение
    LT,     // <
    GT,     // >
    LTE,    // <=
    GTE,    // >=
    
    // Арифметические
    PLUS,   // +
    MINUS,  // -
    MUL,    // *
    DIV,    // /
    MOD     // %
}

/**
 * Контекст вычисления, содержащий значения переменных.
 */
class EvalContext(
    private val variables: Map<String, Value>
) {
    fun resolve(name: String): Value = variables[name] ?: Value.Null
    
    fun withAdditional(extra: Map<String, Value>): EvalContext {
        return EvalContext(variables + extra)
    }
}

/**
 * Вычисляет AST выражения в заданном контексте.
 */
fun Expr.eval(ctx: EvalContext): Value = when (this) {
    is Expr.Literal -> value
    is Expr.Variable -> ctx.resolve(name)
    is Expr.Unary -> {
        val v = expr.eval(ctx)
        when (op) {
            UnaryOp.NOT -> Value.Bool(!v.asBoolean())
            UnaryOp.MINUS -> Value.Num(-v.asNumber())
        }
    }
    is Expr.Binary -> {
        val l = left.eval(ctx)
        val r = right.eval(ctx)
        when (op) {
            // Логические
            BinaryOp.AND -> Value.Bool(l.asBoolean() && r.asBoolean())
            BinaryOp.OR -> Value.Bool(l.asBoolean() || r.asBoolean())
            
            // Равенство
            BinaryOp.EQ -> Value.Bool(valuesEqual(l, r))
            BinaryOp.NEQ -> Value.Bool(!valuesEqual(l, r))
            
            // Сравнение
            BinaryOp.LT -> Value.Bool(compareValues(l, r) < 0)
            BinaryOp.GT -> Value.Bool(compareValues(l, r) > 0)
            BinaryOp.LTE -> Value.Bool(compareValues(l, r) <= 0)
            BinaryOp.GTE -> Value.Bool(compareValues(l, r) >= 0)
            
            // Арифметические
            BinaryOp.PLUS -> {
                when {
                    l is Value.Num && r is Value.Num -> Value.Num(l.v + r.v)
                    else -> Value.Str(l.toString() + r.toString())
                }
            }
            BinaryOp.MINUS -> Value.Num(l.asNumber() - r.asNumber())
            BinaryOp.MUL -> Value.Num(l.asNumber() * r.asNumber())
            // Деление по IEEE 754: x/0 = ±Infinity, 0/0 = NaN
            BinaryOp.DIV -> Value.Num(l.asNumber() / r.asNumber())
            // Остаток от деления по IEEE 754: x%0 = NaN
            BinaryOp.MOD -> Value.Num(l.asNumber() % r.asNumber())
        }
    }
    is Expr.Ternary -> {
        // Ленивое вычисление: вычисляем только ту ветку, которая выполняется
        val condValue = condition.eval(ctx)
        if (condValue.asBoolean()) {
            thenExpr.eval(ctx)
        } else {
            elseExpr.eval(ctx)
        }
    }
    is Expr.FunctionCall -> {
        val evaluatedArgs = args.map { it.eval(ctx) }
        evaluateBuiltinFunction(name, evaluatedArgs)
    }
    is Expr.MemberAccess -> {
        val objValue = obj.eval(ctx)
        when (objValue) {
            is Value.Obj -> objValue.get(member)
            is Value.Str -> {
                // Свойства строки
                when (member) {
                    "length" -> Value.Num(objValue.v.length.toDouble())
                    else -> Value.Null
                }
            }
            is Value.Arr -> {
                // Свойства массива
                when (member) {
                    "length", "size" -> Value.Num(objValue.size.toDouble())
                    "first" -> objValue.get(0)
                    "last" -> objValue.get(objValue.size - 1)
                    else -> Value.Null
                }
            }
            else -> Value.Null
        }
    }
    is Expr.IndexAccess -> {
        val objValue = obj.eval(ctx)
        val indexValue = index.eval(ctx)
        when (objValue) {
            is Value.Arr -> objValue.get(indexValue.asNumber().toInt())
            is Value.Obj -> {
                // Поддержка синтаксиса obj["field"]
                objValue.get(indexValue.asString())
            }
            is Value.Str -> {
                // Индексация строки
                val idx = indexValue.asNumber().toInt()
                if (idx >= 0 && idx < objValue.v.length) {
                    Value.Str(objValue.v[idx].toString())
                } else {
                    Value.Null
                }
            }
            else -> Value.Null
        }
    }
}

/**
 * Вычисляет встроенную функцию с заданными аргументами.
 */
private fun evaluateBuiltinFunction(name: String, args: List<Value>): Value {
    return when (name.lowercase()) {
        // Строковые функции
        "len", "length" -> {
            require(args.size == 1) { "len() requires 1 argument" }
            val arg = args[0]
            val length = when (arg) {
                is Value.Arr -> arg.items.size
                is Value.Str -> arg.v.length
                is Value.Obj -> arg.fields.size
                else -> arg.asString().length
            }
            Value.Num(length.toDouble())
        }
        "upper", "toupper", "uppercase" -> {
            require(args.size == 1) { "upper() requires 1 argument" }
            Value.Str(args[0].asString().uppercase())
        }
        "lower", "tolower", "lowercase" -> {
            require(args.size == 1) { "lower() requires 1 argument" }
            Value.Str(args[0].asString().lowercase())
        }
        "trim" -> {
            require(args.size == 1) { "trim() requires 1 argument" }
            Value.Str(args[0].asString().trim())
        }
        "contains" -> {
            require(args.size == 2) { "contains() requires 2 arguments" }
            Value.Bool(args[0].asString().contains(args[1].asString()))
        }
        "startswith" -> {
            require(args.size == 2) { "startsWith() requires 2 arguments" }
            Value.Bool(args[0].asString().startsWith(args[1].asString()))
        }
        "endswith" -> {
            require(args.size == 2) { "endsWith() requires 2 arguments" }
            Value.Bool(args[0].asString().endsWith(args[1].asString()))
        }
        "substring", "substr" -> {
            require(args.size in 2..3) { "substring() requires 2 or 3 arguments" }
            val str = args[0].asString()
            val start = args[1].asNumber().toInt().coerceIn(0, str.length)
            val end = if (args.size == 3) {
                args[2].asNumber().toInt().coerceIn(start, str.length)
            } else {
                str.length
            }
            Value.Str(str.substring(start, end))
        }
        "replace" -> {
            require(args.size == 3) { "replace() requires 3 arguments" }
            Value.Str(args[0].asString().replace(args[1].asString(), args[2].asString()))
        }
        "split" -> {
            require(args.size == 2) { "split() requires 2 arguments (string, delimiter)" }
            // Пока возвращаем строку с разделителями-запятыми (массивы ещё не поддерживаются)
            Value.Str(args[0].asString().split(args[1].asString()).joinToString(","))
        }
        "indexof" -> {
            require(args.size == 2) { "indexOf() requires 2 arguments" }
            Value.Num(args[0].asString().indexOf(args[1].asString()).toDouble())
        }
        "concat" -> {
            Value.Str(args.joinToString("") { it.asString() })
        }
        "repeat" -> {
            require(args.size == 2) { "repeat() requires 2 arguments" }
            Value.Str(args[0].asString().repeat(args[1].asNumber().toInt().coerceAtLeast(0)))
        }
        "padstart", "padleft" -> {
            require(args.size in 2..3) { "padStart() requires 2 or 3 arguments" }
            val str = args[0].asString()
            val len = args[1].asNumber().toInt()
            val padChar = if (args.size == 3) args[2].asString().firstOrNull() ?: ' ' else ' '
            Value.Str(str.padStart(len, padChar))
        }
        "padend", "padright" -> {
            require(args.size in 2..3) { "padEnd() requires 2 or 3 arguments" }
            val str = args[0].asString()
            val len = args[1].asNumber().toInt()
            val padChar = if (args.size == 3) args[2].asString().firstOrNull() ?: ' ' else ' '
            Value.Str(str.padEnd(len, padChar))
        }
        
        // Математические функции
        "abs" -> {
            require(args.size == 1) { "abs() requires 1 argument" }
            Value.Num(kotlin.math.abs(args[0].asNumber()))
        }
        "round" -> {
            require(args.size == 1) { "round() requires 1 argument" }
            Value.Num(kotlin.math.round(args[0].asNumber()))
        }
        "floor" -> {
            require(args.size == 1) { "floor() requires 1 argument" }
            Value.Num(kotlin.math.floor(args[0].asNumber()))
        }
        "ceil" -> {
            require(args.size == 1) { "ceil() requires 1 argument" }
            Value.Num(kotlin.math.ceil(args[0].asNumber()))
        }
        "min" -> {
            require(args.isNotEmpty()) { "min() requires at least 1 argument" }
            Value.Num(args.minOf { it.asNumber() })
        }
        "max" -> {
            require(args.isNotEmpty()) { "max() requires at least 1 argument" }
            Value.Num(args.maxOf { it.asNumber() })
        }
        "sqrt" -> {
            require(args.size == 1) { "sqrt() requires 1 argument" }
            Value.Num(kotlin.math.sqrt(args[0].asNumber()))
        }
        "pow" -> {
            require(args.size == 2) { "pow() requires 2 arguments" }
            val base = args[0].asNumber()
            val exponent = args[1].asNumber()
            Value.Num(Math.pow(base, exponent))
        }
        "sin" -> {
            require(args.size == 1) { "sin() requires 1 argument" }
            Value.Num(kotlin.math.sin(args[0].asNumber()))
        }
        "cos" -> {
            require(args.size == 1) { "cos() requires 1 argument" }
            Value.Num(kotlin.math.cos(args[0].asNumber()))
        }
        "tan" -> {
            require(args.size == 1) { "tan() requires 1 argument" }
            Value.Num(kotlin.math.tan(args[0].asNumber()))
        }
        "log" -> {
            require(args.size == 1) { "log() requires 1 argument" }
            Value.Num(kotlin.math.ln(args[0].asNumber()))
        }
        "log10" -> {
            require(args.size == 1) { "log10() requires 1 argument" }
            Value.Num(kotlin.math.log10(args[0].asNumber()))
        }
        "exp" -> {
            require(args.size == 1) { "exp() requires 1 argument" }
            Value.Num(kotlin.math.exp(args[0].asNumber()))
        }
        "random" -> {
            require(args.isEmpty()) { "random() takes no arguments" }
            Value.Num(kotlin.random.Random.nextDouble())
        }
        "clamp" -> {
            require(args.size == 3) { "clamp() requires 3 arguments (value, min, max)" }
            val value = args[0].asNumber()
            val min = args[1].asNumber()
            val max = args[2].asNumber()
            Value.Num(value.coerceIn(min, max))
        }
        
        // Преобразование типов
        "tostring", "str" -> {
            require(args.size == 1) { "toString() requires 1 argument" }
            Value.Str(args[0].toString())
        }
        "tonumber", "num", "toint", "todouble" -> {
            require(args.size == 1) { "toNumber() requires 1 argument" }
            Value.Num(args[0].asNumber())
        }
        "tobool", "toboolean" -> {
            require(args.size == 1) { "toBool() requires 1 argument" }
            Value.Bool(args[0].asBoolean())
        }
        
        // Служебные функции
        "isnull", "isempty" -> {
            require(args.size == 1) { "isNull() requires 1 argument" }
            val arg = args[0]
            Value.Bool(arg is Value.Null || (arg is Value.Str && arg.v.isEmpty()))
        }
        "default", "coalesce" -> {
            require(args.size == 2) { "default() requires 2 arguments" }
            val value = args[0]
            val defaultValue = args[1]
            if (value is Value.Null || (value is Value.Str && value.v.isEmpty())) {
                defaultValue
            } else {
                value
            }
        }
        "if" -> {
            require(args.size == 3) { "if() requires 3 arguments (condition, thenValue, elseValue)" }
            if (args[0].asBoolean()) args[1] else args[2]
        }
        
        // Форматирование
        "format" -> {
            require(args.isNotEmpty()) { "format() requires at least 1 argument" }
            val template = args[0].asString()
            val formatArgs = args.drop(1)
            var result = template
            // Первый проход: заменяем нумерованные плейсхолдеры {0}, {1} и т.д.
            formatArgs.forEachIndexed { index, value ->
                result = result.replace("{$index}", value.toString())
            }
            // Второй проход: последовательно заменяем пустые плейсхолдеры {}
            formatArgs.forEach { value ->
                result = result.replaceFirst("{}", value.toString())
            }
            Value.Str(result)
        }
        "formatnumber" -> {
            require(args.size in 1..2) { "formatNumber() requires 1 or 2 arguments" }
            val number = args[0].asNumber()
            val decimals = if (args.size == 2) args[1].asNumber().toInt() else 2
            Value.Str(String.format("%.${decimals}f", number))
        }
        
        else -> throw RuntimeException("Unknown function: $name")
    }
}

/**
 * Сравнивает два значения на равенство.
 * Числа сравниваются численно, строки — лексикографически.
 */
private fun valuesEqual(l: Value, r: Value): Boolean {
    return when {
        l is Value.Num && r is Value.Num -> l.v == r.v
        l is Value.Bool && r is Value.Bool -> l.v == r.v
        l is Value.Null && r is Value.Null -> true
        else -> l.toString() == r.toString()
    }
}

/**
 * Сравнивает два значения для упорядочивания.
 * Возвращает отрицательное значение если l < r, положительное если l > r, ноль если равны.
 */
private fun compareValues(l: Value, r: Value): Int {
    return when {
        l is Value.Num && r is Value.Num -> l.v.compareTo(r.v)
        l is Value.Str && r is Value.Str -> l.v.compareTo(r.v)
        else -> l.asNumber().compareTo(r.asNumber())
    }
}
