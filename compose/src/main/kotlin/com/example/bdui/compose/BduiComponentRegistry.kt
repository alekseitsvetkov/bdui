package com.example.bdui.compose

import androidx.compose.runtime.Composable
import com.example.bdui.core.Node

/**
 * Интерфейс для кастомных BDUI-компонентов.
 * 
 * Позволяет расширять палитру компонентов без модификации библиотеки.
 * 
 * Пример использования:
 * ```kotlin
 * class RatingStarsComponent : BduiComponent {
 *     @Composable
 *     override fun Render(node: Node, ctx: RenderContext) {
 *         val rating = node.props["rating"]?.jsonPrimitive?.floatOrNull ?: 0f
 *         val maxStars = node.props["maxStars"]?.jsonPrimitive?.intOrNull ?: 5
 *         
 *         Row {
 *             repeat(maxStars) { index ->
 *                 Icon(
 *                     imageVector = if (index < rating) Icons.Filled.Star else Icons.Outlined.Star,
 *                     contentDescription = null,
 *                     tint = Color.Yellow
 *                 )
 *             }
 *         }
 *     }
 * }
 * ```
 */
interface BduiComponent {
    /**
     * Рендерит компонент.
     * 
     * @param node Узел с типом, свойствами и дочерними элементами
     * @param ctx Контекст рендеринга с доступом к переменным, движку выражений и actions
     */
    @Composable
    fun Render(node: Node, ctx: RenderContext)
}

/**
 * Функциональный интерфейс для упрощённой регистрации компонентов через лямбды.
 */
fun interface BduiComponentLambda : BduiComponent {
    @Composable
    override fun Render(node: Node, ctx: RenderContext)
}

/**
 * Реестр кастомных компонентов BDUI.
 * 
 * Позволяет регистрировать внешние компоненты, которые будут использоваться
 * при рендеринге JSON-документов.
 * 
 * Пример:
 * ```kotlin
 * val registry = BduiComponentRegistry()
 * 
 * // Регистрация через класс
 * registry.register("rating_stars", RatingStarsComponent())
 * 
 * // Регистрация через лямбду
 * registry.register("custom_divider") { node, ctx ->
 *     val color = node.props["color"]?.jsonPrimitive?.content ?: "#CCCCCC"
 *     Divider(color = parseColor(color))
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
    fun register(type: String, render: @Composable (Node, RenderContext) -> Unit): BduiComponentRegistry {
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

