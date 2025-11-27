package com.example.bdui.core

/**
 * Engine for parsing and evaluating BDUI expressions.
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
 * Evaluates a DynamicValue against the given context.
 * 
 * @param engine Expression evaluation engine
 * @param ctx Evaluation context with variables
 * @param converter Function to convert Value to the target type
 * @return The evaluated value or null if conversion fails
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
        // Check main condition
        val condAst = engine.parse(condition)
        val condVal = condAst.eval(ctx)
        
        if (condVal.asBoolean()) {
            // Main condition is true
            thenValue.evaluate(engine, ctx, converter)
        } else {
            // Check elseif branches in order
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
                // No elseif matched, use else branch
                result = elseValue?.evaluate(engine, ctx, converter)
            }
            
            result
        }
    }
}
