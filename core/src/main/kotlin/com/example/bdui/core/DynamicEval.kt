package com.example.bdui.core

/**
 * Движок для парсинга и вычисления выражений BDUI.
 * 
 * Использует кэширование AST для избежания повторного парсинга одинаковых выражений.
 */
class ExpressionEngine {
    private val parser = ExpressionParser()
    
    /**
     * Кэш распарсенных AST. Ключ — строка выражения, значение — AST.
     * Потокобезопасен через ConcurrentHashMap (если нужно) или synchronized.
     */
    private val astCache = mutableMapOf<String, Expr>()

    /**
     * Парсит выражение с кэшированием.
     * При повторном вызове с тем же выражением возвращает закэшированный AST.
     */
    fun parse(expr: String): Expr = astCache.getOrPut(expr) {
        parser.parse(expr)
    }
    
    /**
     * Вычисляет выражение в заданном контексте.
     * AST кэшируется, так что повторные вызовы с тем же выражением не требуют парсинга.
     */
    fun evaluate(expr: String, ctx: EvalContext): Value {
        val ast = parse(expr)
        return ast.eval(ctx)
    }
    
    /**
     * Очищает кэш AST. Используется при смене документа или для освобождения памяти.
     */
    fun clearCache() {
        astCache.clear()
    }
    
    /**
     * Возвращает размер кэша (для отладки/мониторинга).
     */
    fun cacheSize(): Int = astCache.size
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
