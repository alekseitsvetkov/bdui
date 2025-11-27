package com.example.bdui.core

/**
 * Abstract Syntax Tree for BDUI expressions.
 */
sealed class Expr {
    data class Literal(val value: Value) : Expr()
    data class Variable(val name: String) : Expr()
    data class Unary(val op: UnaryOp, val expr: Expr) : Expr()
    data class Binary(val left: Expr, val op: BinaryOp, val right: Expr) : Expr()
    
    /**
     * Ternary conditional expression: condition ? thenExpr : elseExpr
     */
    data class Ternary(val condition: Expr, val thenExpr: Expr, val elseExpr: Expr) : Expr()
}

enum class UnaryOp { 
    NOT,    // !
    MINUS   // - (unary negation)
}

enum class BinaryOp { 
    // Logical
    AND,    // &&
    OR,     // ||
    
    // Equality
    EQ,     // ==
    NEQ,    // !=
    
    // Comparison
    LT,     // <
    GT,     // >
    LTE,    // <=
    GTE,    // >=
    
    // Arithmetic
    PLUS,   // +
    MINUS,  // -
    MUL,    // *
    DIV,    // /
    MOD     // %
}

/**
 * Evaluation context that holds variable values.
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
 * Evaluates an expression AST against a given context.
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
            // Logical
            BinaryOp.AND -> Value.Bool(l.asBoolean() && r.asBoolean())
            BinaryOp.OR -> Value.Bool(l.asBoolean() || r.asBoolean())
            
            // Equality
            BinaryOp.EQ -> Value.Bool(valuesEqual(l, r))
            BinaryOp.NEQ -> Value.Bool(!valuesEqual(l, r))
            
            // Comparison
            BinaryOp.LT -> Value.Bool(compareValues(l, r) < 0)
            BinaryOp.GT -> Value.Bool(compareValues(l, r) > 0)
            BinaryOp.LTE -> Value.Bool(compareValues(l, r) <= 0)
            BinaryOp.GTE -> Value.Bool(compareValues(l, r) >= 0)
            
            // Arithmetic
            BinaryOp.PLUS -> {
                when {
                    l is Value.Num && r is Value.Num -> Value.Num(l.v + r.v)
                    else -> Value.Str(l.toString() + r.toString())
                }
            }
            BinaryOp.MINUS -> Value.Num(l.asNumber() - r.asNumber())
            BinaryOp.MUL -> Value.Num(l.asNumber() * r.asNumber())
            // Division follows IEEE 754: x/0 = ±Infinity, 0/0 = NaN
            BinaryOp.DIV -> Value.Num(l.asNumber() / r.asNumber())
            // Modulo follows IEEE 754: x%0 = NaN
            BinaryOp.MOD -> Value.Num(l.asNumber() % r.asNumber())
        }
    }
    is Expr.Ternary -> {
        // Short-circuit evaluation: only evaluate the branch that's taken
        val condValue = condition.eval(ctx)
        if (condValue.asBoolean()) {
            thenExpr.eval(ctx)
        } else {
            elseExpr.eval(ctx)
        }
    }
}

/**
 * Compares two values for equality.
 * Numbers are compared numerically, strings are compared lexicographically.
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
 * Compares two values for ordering.
 * Returns negative if l < r, positive if l > r, zero if equal.
 */
private fun compareValues(l: Value, r: Value): Int {
    return when {
        l is Value.Num && r is Value.Num -> l.v.compareTo(r.v)
        l is Value.Str && r is Value.Str -> l.v.compareTo(r.v)
        else -> l.asNumber().compareTo(r.asNumber())
    }
}
