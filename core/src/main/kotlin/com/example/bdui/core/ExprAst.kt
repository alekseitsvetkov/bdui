package com.example.bdui.core

/**
 * Abstract Syntax Tree for BDUI expressions.
 */
sealed class Expr {
    data class Literal(val value: Value) : Expr()
    data class Variable(val name: String) : Expr()
    data class Unary(val op: UnaryOp, val expr: Expr) : Expr()
    data class Binary(val left: Expr, val op: BinaryOp, val right: Expr) : Expr()
}

enum class UnaryOp { NOT }

enum class BinaryOp { AND, OR, EQ, NEQ, PLUS }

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
        }
    }
    is Expr.Binary -> {
        val l = left.eval(ctx)
        val r = right.eval(ctx)
        when (op) {
            BinaryOp.AND -> Value.Bool(l.asBoolean() && r.asBoolean())
            BinaryOp.OR -> Value.Bool(l.asBoolean() || r.asBoolean())
            BinaryOp.EQ -> Value.Bool(l.toString() == r.toString())
            BinaryOp.NEQ -> Value.Bool(l.toString() != r.toString())
            BinaryOp.PLUS -> {
                when {
                    l is Value.Num && r is Value.Num -> Value.Num(l.v + r.v)
                    else -> Value.Str(l.toString() + r.toString())
                }
            }
        }
    }
}


