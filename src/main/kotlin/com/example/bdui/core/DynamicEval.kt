package com.example.bdui.core

class ExpressionEngine {
    private val parser = ExpressionParser()

    fun parse(expr: String): Expr = parser.parse(expr)
}

fun <T> DynamicValue<T>.evaluate(
    engine: ExpressionEngine,
    ctx: EvalContext,
    converter: (Value) -> T?
): T? = when (this) {
    is DynamicValue.Static -> value
    is DynamicValue.Expression -> {
        val ast = engine.parse(expr)
        val v = ast.eval(ctx)
        converter(v)
    }
    is DynamicValue.Conditional -> {
        val condAst = engine.parse(condition)
        val condVal = condAst.eval(ctx)
        val isTrue = (condVal as? Value.Bool)?.v ?: false
        val branch = if (isTrue) thenValue else elseValue
        branch?.evaluate(engine, ctx, converter)
    }
}
