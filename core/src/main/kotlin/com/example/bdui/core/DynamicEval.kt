package com.example.bdui.core

/**
 * Движок для парсинга и вычисления выражений BDUI.
 */
class ExpressionEngine {
    private val parser = ExpressionParser()

    fun parse(expr: String): Expr = parser.parse(expr)
    
    fun evaluate(expr: String, ctx: EvalContext): Value {
        val ast = parse(expr)
        return ast.eval(ctx)
    }
}

/**
 * Вычисляет DynamicValue в заданном контексте.
 * 
 * @param engine Движок вычисления выражений
 * @param ctx Контекст вычисления с переменными
 * @param converter Функция для преобразования Value в целевой тип
 * @return Вычисленное значение или null, если преобразование не удалось
 */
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
        // Проверяем основное условие
        val condAst = engine.parse(condition)
        val condVal = condAst.eval(ctx)
        
        if (condVal.asBoolean()) {
            // Основное условие истинно
            thenValue.evaluate(engine, ctx, converter)
        } else {
            // Проверяем ветки elseif по порядку
            var result: T? = null
            var found = false
            
            for (branch in elseIfBranches) {
                val branchCondAst = engine.parse(branch.condition)
                val branchCondVal = branchCondAst.eval(ctx)
                
                if (branchCondVal.asBoolean()) {
                    result = branch.thenValue.evaluate(engine, ctx, converter)
                    found = true
                    break
                }
            }
            
            if (!found) {
                // Ни одна ветка elseif не сработала, используем ветку else
                result = elseValue?.evaluate(engine, ctx, converter)
            }
            
            result
        }
    }
}
