package com.example.bdui.core

sealed class Expr {
    data class Literal(val value: Value) : Expr()
    data class Variable(val name: String) : Expr()
    data class Unary(val op: UnaryOp, val expr: Expr) : Expr()
    data class Binary(val left: Expr, val op: BinaryOp, val right: Expr) : Expr()
}

enum class UnaryOp { NOT }

enum class BinaryOp { AND, OR, EQ, NEQ, PLUS }

class EvalContext(
    private val variables: Map<String, Value>
) {
    fun resolve(name: String): Value = variables[name] ?: Value.Null
}

fun Expr.eval(ctx: EvalContext): Value = when (this) {
    is Expr.Literal -> value
    is Expr.Variable -> ctx.resolve(name)
    is Expr.Unary -> {
        val v = expr.eval(ctx)
        when (op) {
            UnaryOp.NOT -> Value.Bool(!(v as? Value.Bool)?.v ?: false)
        }
    }
    is Expr.Binary -> {
        val l = left.eval(ctx)
        val r = right.eval(ctx)
        when (op) {
            BinaryOp.AND -> Value.Bool((l as? Value.Bool)?.v == true && (r as? Value.Bool)?.v == true)
            BinaryOp.OR -> Value.Bool((l as? Value.Bool)?.v == true || (r as? Value.Bool)?.v == true)
            BinaryOp.EQ -> Value.Bool(l.toString() == r.toString())
            BinaryOp.NEQ -> Value.Bool(l.toString() != r.toString())
            BinaryOp.PLUS -> {
                // Простая конкатенация строк / сложение чисел
                when {
                    l is Value.Num && r is Value.Num -> Value.Num(l.v + r.v)
                    else -> Value.Str(l.toString() + r.toString())
                }
            }
        }
    }
}
