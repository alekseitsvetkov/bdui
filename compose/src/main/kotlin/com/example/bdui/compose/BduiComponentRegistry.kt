package com.example.bdui.compose

import androidx.compose.runtime.Composable
import com.example.bdui.core.Node
import com.example.bdui.core.PreparedNode
import com.example.bdui.core.PreparedProp
import com.example.bdui.core.evaluateBoolean
import com.example.bdui.core.evaluateDouble
import com.example.bdui.core.evaluateInt
import com.example.bdui.core.evaluateString
import com.example.bdui.core.staticBooleanOrNull
import com.example.bdui.core.staticIntOrNull
import com.example.bdui.core.staticStringOrNull

/**
 * Интерфейс для кастомных BDUI-компонентов.
 * 
 * Работает с PreparedNode — узлами с предварительно распарсенными выражениями.
 * 
 * Пример использования:
 * ```kotlin
 * registry.register("rating_stars") { node, ctx ->
 *     val rating = node.evalInt("rating", ctx) ?: 0
 *     val maxStars = node.staticInt("maxStars") ?: 5
 *     
 *     Row {
 *         repeat(maxStars) { index ->
 *             Text(if (index < rating) "★" else "☆")
 *         }
 *     }
 * }
 * ```
 */
interface BduiComponent {
    /**
     * Рендерит компонент.
     * 
     * @param node Подготовленный узел с типом, свойствами и дочерними элементами
     * @param ctx Контекст рендеринга с доступом к переменным и actions
     */
    @Composable
    fun Render(node: PreparedNode, ctx: RenderContext)
}

/**
 * Функциональный интерфейс для упрощённой регистрации компонентов через лямбды.
 */
fun interface BduiComponentLambda : BduiComponent {
    @Composable
    override fun Render(node: PreparedNode, ctx: RenderContext)
}

// ============================================================================
// Extension-функции для удобного доступа к свойствам PreparedNode
// ============================================================================

/** Получить свойство по имени */
fun PreparedNode.prop(name: String): PreparedProp? = props[name]

/** Получить статическое Int значение (без вычисления) */
fun PreparedNode.staticInt(name: String): Int? = prop(name)?.staticIntOrNull()

/** Получить статическое Int значение с дефолтом (без вычисления) */
fun PreparedNode.staticInt(name: String, default: Int): Int = staticInt(name) ?: default

/** Получить статическую строку (без вычисления) */
fun PreparedNode.staticString(name: String): String? = prop(name)?.staticStringOrNull()

/** Получить статический Boolean (без вычисления) */
fun PreparedNode.staticBoolean(name: String): Boolean? = prop(name)?.staticBooleanOrNull()

/** Получить статический Boolean с дефолтом (без вычисления) */
fun PreparedNode.staticBoolean(name: String, default: Boolean): Boolean = staticBoolean(name) ?: default

/** Вычислить Int свойство с учётом выражений */
fun PreparedNode.evalInt(name: String, ctx: RenderContext): Int? =
    prop(name)?.evaluateInt(ctx.evalContext)

/** Вычислить строку с учётом выражений */
fun PreparedNode.evalString(name: String, ctx: RenderContext): String? =
    prop(name)?.evaluateString(ctx.evalContext)

/** Вычислить Boolean с учётом выражений */
fun PreparedNode.evalBoolean(name: String, ctx: RenderContext): Boolean? =
    prop(name)?.evaluateBoolean(ctx.evalContext)

/** Вычислить Double с учётом выражений */
fun PreparedNode.evalDouble(name: String, ctx: RenderContext): Double? =
    prop(name)?.evaluateDouble(ctx.evalContext)

/**
 * Реестр кастомных компонентов BDUI.
 * 
 * Позволяет регистрировать внешние компоненты, которые будут использоваться
 * при рендеринге JSON-документов.
 * 
 * Пример:
 * ```kotlin
 * val registry = BduiComponentRegistry.create {
 *     // Регистрация через лямбду с удобными хелперами
 *     register("rating_stars") { node, ctx ->
 *         val rating = node.evalInt("rating", ctx) ?: 0
 *         val maxStars = node.staticInt("maxStars") ?: 5
 *         val color = node.staticString("color") ?: "#FFD700"
 *         
 *         Row {
 *             repeat(maxStars) { index ->
 *                 Text(if (index < rating) "★" else "☆")
 *             }
 *         }
 *     }
 * }
 * 
 * // Использование
 * Bdui(
 *     state = state,
 *     componentRegistry = registry,
 *     onAction = { ... }
 * )
 * ```
 */
class BduiComponentRegistry {
    private val components = mutableMapOf<String, BduiComponent>()
    
    /**
     * Регистрирует компонент по типу.
     * 
     * @param type Тип компонента, как он указан в JSON (например, "rating_stars")
     * @param component Реализация компонента
     */
    fun register(type: String, component: BduiComponent): BduiComponentRegistry {
        components[type] = component
        return this
    }
    
    /**
     * Регистрирует компонент через лямбду.
     * 
     * @param type Тип компонента
     * @param render Composable-функция рендеринга
     */
    fun register(type: String, render: @Composable (PreparedNode, RenderContext) -> Unit): BduiComponentRegistry {
        components[type] = BduiComponentLambda { node, ctx -> render(node, ctx) }
        return this
    }
    
    /**
     * Получает компонент по типу.
     * 
     * @param type Тип компонента
     * @return Компонент или null, если не зарегистрирован
     */
    fun get(type: String): BduiComponent? = components[type]
    
    /**
     * Проверяет, зарегистрирован ли компонент.
     */
    fun contains(type: String): Boolean = type in components
    
    /**
     * Возвращает список всех зарегистрированных типов.
     */
    fun registeredTypes(): Set<String> = components.keys.toSet()
    
    /**
     * Удаляет компонент из реестра.
     */
    fun unregister(type: String): BduiComponentRegistry {
        components.remove(type)
        return this
    }
    
    /**
     * Очищает реестр.
     */
    fun clear() {
        components.clear()
    }
    
    companion object {
        /**
         * Создаёт реестр с предустановленными компонентами.
         */
        fun create(init: BduiComponentRegistry.() -> Unit): BduiComponentRegistry {
            return BduiComponentRegistry().apply(init)
        }
    }
}

