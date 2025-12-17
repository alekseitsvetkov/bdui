package com.example.bdui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.bdui.core.*
import kotlinx.serialization.json.*

// ============================================================================
// Типы псевдонимов для удобства
// ============================================================================

/** Псевдоним для подготовленного узла */
private typealias PNode = PreparedNode

/** Псевдоним для подготовленного свойства */
private typealias PProp = PreparedProp

/**
 * Главная точка входа для рендеринга документа BDUI с реактивным состоянием.
 * 
 * Использует PreparedDocument для оптимизированного рендеринга без парсинга
 * выражений при каждой рекомпозиции.
 * 
 * @param state Реактивный держатель состояния для документа
 * @param componentRegistry Опциональный реестр кастомных компонентов
 * @param onAction Callback для обработки действий пользователя
 */
@Composable
fun Bdui(
    state: BduiState,
    modifier: Modifier = Modifier,
    componentRegistry: BduiComponentRegistry? = null,
    onAction: (BduiAction) -> Unit = {}
) {
    val engine = remember { ExpressionEngine() }
    
    // Создаём EvalContext из реактивного состояния - будет рекомпозиция при изменении переменных
    val evalContext = EvalContext(state.variables)
    
    val ctx = RenderContext(
        evalContext = evalContext,
        engine = engine,
        state = state,
        componentRegistry = componentRegistry,
        templates = state.document.templates,
        preparedTemplates = state.prepared.templates,
        onAction = { action ->
            // Обрабатываем встроенные действия
            when (action) {
                is BduiAction.SetVariable -> {
                    when (val value = action.value) {
                        is Boolean -> state.setBoolean(action.name, value)
                        is Number -> state.setNumber(action.name, value.toDouble())
                        is String -> state.setString(action.name, value)
                        else -> {}
                    }
                }
                is BduiAction.ToggleVariable -> {
                    state.toggleBoolean(action.name)
                }
                // Действия со списками
                is BduiAction.AddToList -> {
                    val item = convertToValue(action.item)
                    state.addToList(action.listName, item)
                }
                is BduiAction.RemoveFromList -> {
                    state.removeFromList(action.listName, action.index)
                }
                is BduiAction.RemoveLastFromList -> {
                    state.removeLastFromList(action.listName)
                }
                is BduiAction.ClearList -> {
                    state.clearList(action.listName)
                }
                is BduiAction.UpdateListItemField -> {
                    val fieldValue = convertToValue(action.fieldValue)
                    state.updateListItemField(action.listName, action.index, action.fieldName, fieldValue)
                }
                else -> {}
            }
            // Всегда передаём в пользовательский callback
            onAction(action)
        }
    )
    
    Box(modifier = modifier) {
        // Используем подготовленный документ для рендеринга
        RenderPreparedNode(state.prepared.root, ctx)
    }
}

/**
 * Удобная перегрузка, создающая BduiState внутри.
 * Используйте для простых случаев, когда не нужно управлять состоянием извне.
 */
@Composable
fun Bdui(
    document: BduiDocument,
    modifier: Modifier = Modifier,
    componentRegistry: BduiComponentRegistry? = null,
    onAction: (BduiAction) -> Unit = {}
) {
    val engine = remember { ExpressionEngine() }
    val state = rememberBduiState(document, engine)
    Bdui(state = state, modifier = modifier, componentRegistry = componentRegistry, onAction = onAction)
}

// ============================================================================
// Оптимизированный рендеринг с PreparedNode
// ============================================================================

/**
 * Создаёт новый RenderContext с локальными переменными из узла.
 */
private fun RenderContext.withScopedVariables(node: PNode): RenderContext {
    if (node.variables.isEmpty()) {
        return this
    }
    val localVars = node.variables.mapValues { (_, v) -> jsonElementToValue(v) }
    val scopedEvalContext = evalContext.withAdditional(localVars)
    return copy(evalContext = scopedEvalContext)
}

/**
 * Рендерит подготовленный узел (PreparedNode) на основе его типа.
 * Не требует парсинга выражений — всё уже распарсено!
 */
@Composable
fun RenderPreparedNode(node: PNode, ctx: RenderContext) {
    val scopedCtx = ctx.withScopedVariables(node)
    
    when (node.type) {
        "column" -> RenderColumnP(node, scopedCtx)
        "row" -> RenderRowP(node, scopedCtx)
        "box" -> RenderBoxP(node, scopedCtx)
        "text" -> RenderTextP(node, scopedCtx)
        "button" -> RenderButtonP(node, scopedCtx)
        "spacer" -> RenderSpacerP(node, scopedCtx)
        "image" -> RenderImageP(node, scopedCtx)
        "animated_box" -> RenderAnimatedBoxP(node, scopedCtx)
        "lazy_column" -> RenderLazyColumnP(node, scopedCtx)
        "lazy_row" -> RenderLazyRowP(node, scopedCtx)
        "template" -> RenderTemplateP(node, scopedCtx)
        // Input компоненты
        "text_field" -> RenderTextFieldP(node, scopedCtx)
        "checkbox" -> RenderCheckboxP(node, scopedCtx)
        "switch" -> RenderSwitchP(node, scopedCtx)
        else -> {
            // Кастомные компоненты из реестра
            val customComponent = scopedCtx.componentRegistry?.get(node.type)
            if (customComponent != null) {
                customComponent.Render(node, scopedCtx)
            }
            // Если компонент не найден — ничего не рендерим
        }
    }
}

/**
 * Создаёт новый RenderContext с локальными переменными из узла.
 * Локальные переменные перекрывают родительские переменные с тем же именем.
 */
private fun RenderContext.withScopedVariables(node: Node): RenderContext {
    if (node.variables.isEmpty()) {
        return this
    }
    
    // Преобразуем локальные переменные узла в Values
    val localVars = node.variables.mapValues { (_, v) -> jsonElementToValue(v) }
    
    // Создаём новый EvalContext, расширяющий родительский локальными переменными
    val scopedEvalContext = evalContext.withAdditional(localVars)
    
    return copy(evalContext = scopedEvalContext)
}

/**
 * Рендерит отдельный узел на основе его типа.
 * Если у узла есть локальные переменные, они доступны этому узлу и его потомкам.
 * 
 * Порядок разрешения типа:
 * 1. Встроенные компоненты (column, row, box, text, button, и т.д.)
 * 2. Кастомные компоненты из реестра
 */
@Composable
fun RenderNode(node: Node, ctx: RenderContext) {
    // Применяем локальные переменные, если есть
    val scopedCtx = ctx.withScopedVariables(node)
    
    when (node.type) {
        // Встроенные компоненты
        "column" -> RenderColumn(node, scopedCtx)
        "row" -> RenderRow(node, scopedCtx)
        "box" -> RenderBox(node, scopedCtx)
        "text" -> RenderText(node, scopedCtx)
        "button" -> RenderButton(node, scopedCtx)
        "spacer" -> RenderSpacer(node, scopedCtx)
        "image" -> RenderImage(node, scopedCtx)
        "animated_box" -> RenderAnimatedBox(node, scopedCtx)
        "lazy_column" -> RenderLazyColumn(node, scopedCtx)
        "lazy_row" -> RenderLazyRow(node, scopedCtx)
        "template" -> RenderTemplate(node, scopedCtx)
        else -> {
            // Неизвестный тип — ничего не рендерим
            // Кастомные компоненты поддерживаются только через RenderPreparedNode
        }
    }
}

// ============================================================================
// Шаблоны
// ============================================================================

/**
 * Рендерит шаблон из документа.
 * 
 * Шаблоны позволяют переиспользовать блоки JSON без дублирования.
 * Все props узла template передаются как локальные переменные в шаблон.
 * 
 * Пример JSON:
 * ```json
 * {
 *   "templates": {
 *     "UserCard": {
 *       "type": "row",
 *       "props": { "padding": 8 },
 *       "children": [
 *         { "type": "text", "props": { "text": "@{ name }" } }
 *       ]
 *     }
 *   },
 *   "root": {
 *     "type": "column",
 *     "children": [
 *       { "type": "template", "props": { "ref": "UserCard", "name": "Иван" } },
 *       { "type": "template", "props": { "ref": "UserCard", "name": "Мария" } }
 *     ]
 *   }
 * }
 * ```
 */
@Composable
private fun RenderTemplate(node: Node, ctx: RenderContext) {
    // Получаем имя шаблона
    val templateRef = node.props["ref"]?.jsonPrimitive?.content ?: return
    
    // Находим шаблон в реестре
    val template = ctx.templates[templateRef] ?: return
    
    // Все остальные props (кроме "ref") становятся локальными переменными шаблона
    val templateVars = node.props
        .filterKeys { it != "ref" }
        .mapValues { (_, v) -> 
            // Вычисляем выражения в props перед передачей в шаблон
            evaluateJsonElement(v, ctx)
        }
    
    // Создаём новый контекст с локальными переменными шаблона
    val templateCtx = ctx.copy(
        evalContext = ctx.evalContext.withAdditional(templateVars)
    )
    
    // Рендерим шаблон
    RenderNode(template, templateCtx)
}

// ============================================================================
// Компоненты разметки
// ============================================================================

@Composable
private fun RenderColumn(node: Node, ctx: RenderContext) {
    val padding = node.props["padding"]?.jsonPrimitive?.intOrNull ?: 0
    val spacing = node.props["spacing"]?.jsonPrimitive?.intOrNull ?: 0
    val horizontalAlignment = when (node.props["horizontalAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.CenterHorizontally
        "end" -> Alignment.End
        else -> Alignment.Start
    }
    
    // Поддержка динамических выражений backgroundColor
    val backgroundColorJson = node.props["backgroundColor"]
    val backgroundColor = backgroundColorJson?.let {
        val dv = it.toDynamicString()
        dv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }?.let { colorStr -> parseColor(colorStr) }
    }
    
    val fillWidth = node.props["fillMaxWidth"]?.jsonPrimitive?.booleanOrNull ?: true
    
    // Контекст со scope для дочерних элементов
    val childCtx = ctx.copy(layoutScope = LayoutScope.COLUMN)
    
    Column(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier),
        verticalArrangement = Arrangement.spacedBy(spacing.dp),
        horizontalAlignment = horizontalAlignment
    ) {
        node.children.forEach { child ->
            // Применяем scope-specific модификаторы для Column
            val childModifier = buildColumnChildModifier(child, childCtx)
            Box(modifier = childModifier) {
                RenderNode(child, childCtx)
            }
        }
    }
}

/**
 * Строит модификатор для дочернего элемента внутри Column.
 * Поддерживает: align (горизонтальное), weight.
 */
@Composable
private fun ColumnScope.buildColumnChildModifier(node: Node, ctx: RenderContext): Modifier {
    var modifier: Modifier = Modifier
    var hasWeight = false
    
    // weight - пропорциональный размер
    node.props["weight"]?.let { weightJson ->
        val weightDv = weightJson.toDynamicDouble()
        val weight = weightDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber() }?.toFloat()
        if (weight != null && weight > 0f) {
            modifier = modifier.weight(weight)
            hasWeight = true
        }
    }
    
    // Если есть weight, заполняем всю ширину чтобы контент мог использовать пространство
    if (hasWeight) {
        modifier = modifier.fillMaxWidth()
    }
    
    // align - горизонтальное выравнивание внутри Column
    node.props["align"]?.jsonPrimitive?.content?.let { alignStr ->
        val alignment = when (alignStr) {
            "start" -> Alignment.Start
            "center" -> Alignment.CenterHorizontally
            "end" -> Alignment.End
            else -> null
        }
        alignment?.let { modifier = modifier.align(it) }
    }
    
    return modifier
}

@Composable
private fun RenderRow(node: Node, ctx: RenderContext) {
    val padding = node.props["padding"]?.jsonPrimitive?.intOrNull ?: 0
    val spacing = node.props["spacing"]?.jsonPrimitive?.intOrNull ?: 0
    val verticalAlignment = when (node.props["verticalAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.CenterVertically
        "bottom" -> Alignment.Bottom
        else -> Alignment.Top
    }
    val horizontalArrangement = when (node.props["horizontalArrangement"]?.jsonPrimitive?.content) {
        "center" -> Arrangement.spacedBy(spacing.dp, Alignment.CenterHorizontally)
        "end" -> Arrangement.spacedBy(spacing.dp, Alignment.End)
        "spaceBetween" -> Arrangement.SpaceBetween
        "spaceAround" -> Arrangement.SpaceAround
        "spaceEvenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.spacedBy(spacing.dp)
    }
    
    // Поддержка динамических выражений backgroundColor
    val backgroundColorJson = node.props["backgroundColor"]
    val backgroundColor = backgroundColorJson?.let {
        val dv = it.toDynamicString()
        dv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }?.let { colorStr -> parseColor(colorStr) }
    }
    
    val fillWidth = node.props["fillMaxWidth"]?.jsonPrimitive?.booleanOrNull ?: true
    
    // Контекст со scope для дочерних элементов
    val childCtx = ctx.copy(layoutScope = LayoutScope.ROW)
    
    Row(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment
    ) {
        node.children.forEach { child ->
            // Применяем scope-specific модификаторы для Row
            val childModifier = buildRowChildModifier(child, childCtx)
            Box(modifier = childModifier) {
                RenderNode(child, childCtx)
            }
        }
    }
}

/**
 * Строит модификатор для дочернего элемента внутри Row.
 * Поддерживает: align (вертикальное), weight.
 */
@Composable
private fun RowScope.buildRowChildModifier(node: Node, ctx: RenderContext): Modifier {
    var modifier: Modifier = Modifier
    var hasWeight = false
    
    // weight - пропорциональный размер
    node.props["weight"]?.let { weightJson ->
        val weightDv = weightJson.toDynamicDouble()
        val weight = weightDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber() }?.toFloat()
        if (weight != null && weight > 0f) {
            modifier = modifier.weight(weight)
            hasWeight = true
        }
    }
    
    // Если есть weight, заполняем всю высоту чтобы контент мог использовать пространство
    if (hasWeight) {
        modifier = modifier.fillMaxHeight()
    }
    
    // align - вертикальное выравнивание внутри Row
    node.props["align"]?.jsonPrimitive?.content?.let { alignStr ->
        val alignment = when (alignStr) {
            "top" -> Alignment.Top
            "center" -> Alignment.CenterVertically
            "bottom" -> Alignment.Bottom
            else -> null
        }
        alignment?.let { modifier = modifier.align(it) }
    }
    
    return modifier
}

/**
 * Рендерит LazyColumn с одним из вариантов:
 * - Статические дочерние элементы (рендерит все элементы лениво)
 * - Элементы на основе данных (использует проп "items" с дочерним шаблоном)
 * 
 * Пример на основе данных:
 * ```json
 * {
 *   "type": "lazy_column",
 *   "props": {
 *     "items": "@{ users }",  // или прямой массив: [{"name": "A"}, {"name": "B"}]
 *     "spacing": 8
 *   },
 *   "children": [{
 *     "type": "text",
 *     "props": { "text": "@{ item.name } (index: @{ index })" }
 *   }]
 * }
 * ```
 */
@Composable
private fun RenderLazyColumn(node: Node, ctx: RenderContext) {
    val padding = node.props["padding"]?.jsonPrimitive?.intOrNull ?: 0
    val spacing = node.props["spacing"]?.jsonPrimitive?.intOrNull ?: 0
    val height = node.props["height"]?.jsonPrimitive?.intOrNull
    val maxHeight = node.props["maxHeight"]?.jsonPrimitive?.intOrNull ?: 300 // Максимальная высота по умолчанию
    val backgroundColor = node.props["backgroundColor"]?.let { parseColor(it.jsonPrimitive.content) }
    val horizontalAlignment = when (node.props["horizontalAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.CenterHorizontally
        "end" -> Alignment.End
        else -> Alignment.Start
    }
    
    // Проверяем, это режим на основе данных (есть проп "items") или статические дочерние элементы
    val itemsJson = node.props["items"]
    
    LazyColumn(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .fillMaxWidth()
            // Должна быть ограниченная высота - используем явную высоту или ограничение maxHeight
            .then(if (height != null) Modifier.height(height.dp) else Modifier.heightIn(max = maxHeight.dp)),
        verticalArrangement = Arrangement.spacedBy(spacing.dp),
        horizontalAlignment = horizontalAlignment
    ) {
        if (itemsJson != null && node.children.isNotEmpty()) {
            // Режим на основе данных: рендерим шаблон для каждого элемента
            val items = resolveItemsArray(itemsJson, ctx)
            val template = node.children.first() // Используем первый дочерний элемент как шаблон
            
            itemsIndexed(items) { index, itemData ->
                // Создаём контекст с переменными item и index
                val itemVars = mapOf(
                    "item" to itemData,
                    "index" to Value.Num(index.toDouble())
                )
                val itemCtx = ctx.copy(evalContext = ctx.evalContext.withAdditional(itemVars))
                RenderNode(template, itemCtx)
            }
        } else {
            // Статический режим: рендерим дочерние элементы лениво
            items(node.children.size) { index ->
                RenderNode(node.children[index], ctx)
            }
        }
    }
}

/**
 * Рендерит LazyRow со статическими дочерними элементами или элементами на основе данных.
 */
@Composable
private fun RenderLazyRow(node: Node, ctx: RenderContext) {
    val padding = node.props["padding"]?.jsonPrimitive?.intOrNull ?: 0
    val spacing = node.props["spacing"]?.jsonPrimitive?.intOrNull ?: 0
    val backgroundColor = node.props["backgroundColor"]?.let { parseColor(it.jsonPrimitive.content) }
    val verticalAlignment = when (node.props["verticalAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.CenterVertically
        "bottom" -> Alignment.Bottom
        else -> Alignment.Top
    }
    
    val itemsJson = node.props["items"]
    
    LazyRow(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.dp),
        verticalAlignment = verticalAlignment
    ) {
        if (itemsJson != null && node.children.isNotEmpty()) {
            val items = resolveItemsArray(itemsJson, ctx)
            val template = node.children.first()
            
            itemsIndexed(items) { index, itemData ->
                val itemVars = mapOf(
                    "item" to itemData,
                    "index" to Value.Num(index.toDouble())
                )
                val itemCtx = ctx.copy(evalContext = ctx.evalContext.withAdditional(itemVars))
                RenderNode(template, itemCtx)
            }
        } else {
            items(node.children.size) { index ->
                RenderNode(node.children[index], ctx)
            }
        }
    }
}

/**
 * Разрешает массив элементов из JSON - может быть прямым массивом или выражением, ссылающимся на переменную.
 */
private fun resolveItemsArray(itemsJson: JsonElement, ctx: RenderContext): List<Value> {
    return when (itemsJson) {
        is JsonArray -> {
            // Прямой массив в JSON
            itemsJson.map { element ->
                jsonElementToValue(element)
            }
        }
        is JsonPrimitive -> {
            // Может быть выражением вида "@{ users }"
            val content = itemsJson.content
            if (content.startsWith("@{") && content.endsWith("}")) {
                val expr = content.removePrefix("@{").removeSuffix("}").trim()
                val result = ctx.engine.evaluate(expr, ctx.evalContext)
                when (result) {
                    is Value.Arr -> result.items
                    is Value.Str -> result.v.split(",").map { Value.Str(it.trim()) }
                    else -> listOf(result)
                }
            } else {
                // Простое имя переменной
                val value = ctx.evalContext.resolve(content)
                when (value) {
                    is Value.Arr -> value.items
                    is Value.Str -> value.v.split(",").map { Value.Str(it.trim()) }
                    else -> listOf(value)
                }
            }
        }
        is JsonObject -> {
            // Может быть более сложной структурой - пока обрабатываем как один элемент
            listOf(jsonElementToValue(itemsJson))
        }
        else -> emptyList()
    }
}

@Composable
private fun RenderBox(node: Node, ctx: RenderContext) {
    val padding = node.props["padding"]?.jsonPrimitive?.intOrNull ?: 0
    val widthJson = node.props["width"]
    val heightJson = node.props["height"]
    // Автоматически fillMaxWidth если есть weight (значит мы в Row/Column с пропорциональным размером)
    val hasWeight = node.props["weight"] != null
    val fillMaxWidth = node.props["fillMaxWidth"]?.jsonPrimitive?.booleanOrNull 
        ?: (hasWeight && ctx.layoutScope == LayoutScope.ROW)
    val fillMaxHeight = node.props["fillMaxHeight"]?.jsonPrimitive?.booleanOrNull 
        ?: (hasWeight && ctx.layoutScope == LayoutScope.COLUMN)
    val backgroundColorJson = node.props["backgroundColor"]
    val contentAlignment = when (node.props["contentAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.Center
        "topStart" -> Alignment.TopStart
        "topCenter" -> Alignment.TopCenter
        "topEnd" -> Alignment.TopEnd
        "centerStart" -> Alignment.CenterStart
        "centerEnd" -> Alignment.CenterEnd
        "bottomStart" -> Alignment.BottomStart
        "bottomCenter" -> Alignment.BottomCenter
        "bottomEnd" -> Alignment.BottomEnd
        else -> Alignment.TopStart
    }
    
    // Поддержка динамического и анимированного цвета фона
    val backgroundColorDv = backgroundColorJson?.toDynamicString()
    val rawColor = backgroundColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }
        ?.let { parseColor(it) }
    
    // Проверяем конфигурацию анимации
    val colorAnimConfig = parseAnimationConfig(node.animations["backgroundColor"])
    val backgroundColor = if (rawColor != null && colorAnimConfig != null) {
        animateColorValue(rawColor, colorAnimConfig).value
    } else {
        rawColor
    }
    
    // Размеры
    val width = widthJson?.jsonPrimitive?.intOrNull
    val height = heightJson?.jsonPrimitive?.intOrNull
    
    // Контекст со scope для дочерних элементов
    val childCtx = ctx.copy(layoutScope = LayoutScope.BOX)
    
    Box(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .then(if (fillMaxHeight) Modifier.fillMaxHeight() else Modifier)
            .then(if (width != null) Modifier.width(width.dp) else Modifier)
            .then(if (height != null) Modifier.height(height.dp) else Modifier)
            .padding(padding.dp),
        contentAlignment = contentAlignment
    ) {
        node.children.forEach { child ->
            // Применяем scope-specific модификаторы для Box
            val childModifier = buildBoxChildModifier(child)
            Box(modifier = childModifier) {
                RenderNode(child, childCtx)
            }
        }
    }
}

/**
 * Строит модификатор для дочернего элемента внутри Box.
 * Поддерживает: align (позиционирование в 2D).
 */
@Composable
private fun BoxScope.buildBoxChildModifier(node: Node): Modifier {
    var modifier: Modifier = Modifier
    
    // align - позиционирование внутри Box
    node.props["align"]?.jsonPrimitive?.content?.let { alignStr ->
        val alignment = when (alignStr) {
            "center" -> Alignment.Center
            "topStart" -> Alignment.TopStart
            "topCenter" -> Alignment.TopCenter
            "topEnd" -> Alignment.TopEnd
            "centerStart" -> Alignment.CenterStart
            "centerEnd" -> Alignment.CenterEnd
            "bottomStart" -> Alignment.BottomStart
            "bottomCenter" -> Alignment.BottomCenter
            "bottomEnd" -> Alignment.BottomEnd
            else -> null
        }
        alignment?.let { modifier = modifier.align(it) }
    }
    
    return modifier
}

/**
 * Анимированный Box с поддержкой анимаций видимости, размера и цвета.
 */
@Composable
private fun RenderAnimatedBox(node: Node, ctx: RenderContext) {
    val paddingJson = node.props["padding"]
    val widthJson = node.props["width"]
    val heightJson = node.props["height"]
    val backgroundColorJson = node.props["backgroundColor"]
    val visibleJson = node.props["visible"]
    val alphaJson = node.props["alpha"]
    
    // Вычисляем динамические значения
    val paddingDv = paddingJson?.toDynamicInt()
    val widthDv = widthJson?.toDynamicInt()
    val heightDv = heightJson?.toDynamicInt()
    val backgroundColorDv = backgroundColorJson?.toDynamicString()
    val visibleDv = visibleJson?.toDynamicBoolean()
    val alphaDv = alphaJson?.toDynamicDouble()
    
    val rawPadding = paddingDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() } ?: 0
    val rawWidth = widthDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    val rawHeight = heightDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    val rawColor = backgroundColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }?.let { parseColor(it) }
    val visible = visibleDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    val rawAlpha = (alphaDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber() } ?: 1.0).toFloat()
    
    // Получаем конфигурации анимаций
    val paddingAnimConfig = parseAnimationConfig(node.animations["padding"])
    val widthAnimConfig = parseAnimationConfig(node.animations["width"])
    val heightAnimConfig = parseAnimationConfig(node.animations["height"])
    val colorAnimConfig = parseAnimationConfig(node.animations["backgroundColor"])
    val visibilityAnimConfig = parseVisibilityAnimationConfig(node.animations["visible"])
    val alphaAnimConfig = parseAnimationConfig(node.animations["alpha"])
    
    // Проверяем бесконечные анимации
    val alphaInfiniteConfig = parseInfiniteAnimationConfig(node.animations["alpha"])
    val widthInfiniteConfig = parseInfiniteAnimationConfig(node.animations["width"])
    val heightInfiniteConfig = parseInfiniteAnimationConfig(node.animations["height"])
    
    // Применяем анимации (бесконечные имеют приоритет)
    val animatedPadding = animateDpValue(rawPadding.dp, paddingAnimConfig).value
    
    val animatedWidth = when {
        widthInfiniteConfig != null -> infiniteDpAnimation(widthInfiniteConfig).value
        rawWidth != null -> animateDpValue(rawWidth.dp, widthAnimConfig).value
        else -> null
    }
    
    val animatedHeight = when {
        heightInfiniteConfig != null -> infiniteDpAnimation(heightInfiniteConfig).value
        rawHeight != null -> animateDpValue(rawHeight.dp, heightAnimConfig).value
        else -> null
    }
    
    val animatedColor = rawColor?.let { animateColorValue(it, colorAnimConfig).value }
    
    val animatedAlpha = when {
        alphaInfiniteConfig != null -> infiniteFloatAnimation(alphaInfiniteConfig).value
        else -> animateFloatValue(rawAlpha, alphaAnimConfig).value
    }
    
    val contentAlignment = when (node.props["contentAlignment"]?.jsonPrimitive?.content) {
        "center" -> Alignment.Center
        "topStart" -> Alignment.TopStart
        "topCenter" -> Alignment.TopCenter
        "topEnd" -> Alignment.TopEnd
        "centerStart" -> Alignment.CenterStart
        "centerEnd" -> Alignment.CenterEnd
        "bottomStart" -> Alignment.BottomStart
        "bottomCenter" -> Alignment.BottomCenter
        "bottomEnd" -> Alignment.BottomEnd
        else -> Alignment.TopStart
    }
    
    // Handle visibility animation
    if (visibilityAnimConfig != null) {
        val visibleState = remember { androidx.compose.animation.core.MutableTransitionState(visible) }
        visibleState.targetState = visible
        
        AnimatedVisibility(
            visibleState = visibleState,
            enter = visibilityAnimConfig.toEnterTransition(),
            exit = visibilityAnimConfig.toExitTransition()
        ) {
            BoxContent(
                animatedPadding, animatedWidth, animatedHeight,
                animatedColor, animatedAlpha, contentAlignment, node, ctx
            )
        }
    } else if (visible) {
        BoxContent(
            animatedPadding, animatedWidth, animatedHeight,
            animatedColor, animatedAlpha, contentAlignment, node, ctx
        )
    }
}

@Composable
private fun BoxContent(
    padding: androidx.compose.ui.unit.Dp,
    width: androidx.compose.ui.unit.Dp?,
    height: androidx.compose.ui.unit.Dp?,
    backgroundColor: Color?,
    alpha: Float,
    contentAlignment: Alignment,
    node: Node,
    ctx: RenderContext
) {
    Box(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .then(if (width != null) Modifier.width(width) else Modifier)
            .then(if (height != null) Modifier.height(height) else Modifier)
            .padding(padding)
            .alpha(alpha),
        contentAlignment = contentAlignment
    ) {
        node.children.forEach { child ->
            RenderNode(child, ctx)
        }
    }
}

@Composable
private fun RenderSpacer(node: Node, ctx: RenderContext) {
    val heightJson = node.props["height"]
    val widthJson = node.props["width"]
    
    // Поддержка динамической высоты/ширины через выражения
    val heightDv = heightJson?.toDynamicInt()
    val widthDv = widthJson?.toDynamicInt()
    
    val rawHeight = heightDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    val rawWidth = widthDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    
    // Получаем конфигурации анимаций
    val heightAnimConfig = parseAnimationConfig(node.animations["height"])
    val widthAnimConfig = parseAnimationConfig(node.animations["width"])
    
    // Применяем анимации
    val height = rawHeight?.let { animateDpValue(it.dp, heightAnimConfig).value }
    val width = rawWidth?.let { animateDpValue(it.dp, widthAnimConfig).value }
    
    Spacer(
        modifier = Modifier
            .then(if (height != null) Modifier.height(height) else Modifier)
            .then(if (width != null) Modifier.width(width) else Modifier)
    )
}

// ============================================================================
// Контентные компоненты
// ============================================================================

/**
 * Рендерит изображение по URL с состояниями загрузки и ошибки.
 * 
 * Свойства:
 * - src: URL изображения (обязательно, поддерживает выражения)
 * - width: Ширина в dp (опционально)
 * - height: Высота в dp (опционально)
 * - contentScale: "crop", "fit", "fillWidth", "fillHeight", "inside", "none" (по умолчанию: "fit")
 * - cornerRadius: Радиус скругления углов в dp (опционально)
 * - placeholder: Текст-заглушка при загрузке (опционально)
 * - alpha: Прозрачность 0.0-1.0 (опционально, поддерживает выражения)
 * - visible: Видимость (опционально, поддерживает выражения)
 */
@Composable
private fun RenderImage(node: Node, ctx: RenderContext) {
    val srcJson = node.props["src"] ?: return
    val widthJson = node.props["width"]
    val heightJson = node.props["height"]
    val visibleJson = node.props["visible"]
    val alphaJson = node.props["alpha"]
    val cornerRadiusJson = node.props["cornerRadius"]
    
    // Вычисляем динамические значения
    val srcDv = srcJson.toDynamicString()
    val widthDv = widthJson?.toDynamicInt()
    val heightDv = heightJson?.toDynamicInt()
    val visibleDv = visibleJson?.toDynamicBoolean()
    val alphaDv = alphaJson?.toDynamicDouble()
    val cornerRadiusDv = cornerRadiusJson?.toDynamicInt()
    
    val src = srcDv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() } ?: return
    val width = widthDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    val height = heightDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() }
    val visible = visibleDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    val alpha = (alphaDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber() } ?: 1.0).toFloat()
    val cornerRadius = cornerRadiusDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() } ?: 0
    
    // Парсим масштабирование контента
    val contentScale = when (node.props["contentScale"]?.jsonPrimitive?.content) {
        "crop" -> ContentScale.Crop
        "fit" -> ContentScale.Fit
        "fillWidth" -> ContentScale.FillWidth
        "fillHeight" -> ContentScale.FillHeight
        "inside" -> ContentScale.Inside
        "none" -> ContentScale.None
        "fillBounds" -> ContentScale.FillBounds
        else -> ContentScale.Fit
    }
    
    val placeholderText = node.props["placeholder"]?.jsonPrimitive?.content
    
    if (!visible) return
    
    // Конфигурации анимаций
    val alphaAnimConfig = parseAnimationConfig(node.animations["alpha"])
    val animatedAlpha = animateFloatValue(alpha, alphaAnimConfig).value
    
    // Размер по умолчанию для состояний загрузки/ошибки, когда размеры не указаны
    val defaultSize = 48
    val effectiveWidth = width ?: defaultSize
    val effectiveHeight = height ?: defaultSize
    
    SubcomposeAsyncImage(
        model = src,
        contentDescription = node.props["contentDescription"]?.jsonPrimitive?.content,
        contentScale = contentScale,
        modifier = Modifier
            .then(if (width != null) Modifier.width(width.dp) else Modifier)
            .then(if (height != null) Modifier.height(height.dp) else Modifier)
            .then(if (cornerRadius > 0) Modifier.clip(RoundedCornerShape(cornerRadius.dp)) else Modifier)
            .alpha(animatedAlpha),
        loading = {
            Box(
                modifier = Modifier
                    .width(effectiveWidth.dp)
                    .height(effectiveHeight.dp),
                contentAlignment = Alignment.Center
            ) {
                if (placeholderText != null) {
                    Text(text = placeholderText, color = Color.Gray)
                } else {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .width(effectiveWidth.dp)
                    .height(effectiveHeight.dp)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "⚠️", fontSize = 24.sp)
            }
        }
    )
}

@Composable
private fun RenderText(node: Node, ctx: RenderContext) {
    val textJson = node.props["text"] ?: return
    val visibleJson = node.props["visible"]
    val textColorJson = node.props["textColor"]
    val textSizeJson = node.props["textSize"]
    val alphaJson = node.props["alpha"]
    
    val textDv = textJson.toDynamicString()
    val visibleDv = visibleJson?.toDynamicBoolean()
    val textColorDv = textColorJson?.toDynamicString()
    val textSizeDv = textSizeJson?.toDynamicInt()
    val alphaDv = alphaJson?.toDynamicDouble()

    // Вычисляем динамически
    val text = textDv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() } ?: ""
    val visible = visibleDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    val rawTextColor = textColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }
        ?.let { parseColor(it) } ?: Color.Unspecified
    val rawTextSize = textSizeDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() } ?: 14
    val rawAlpha = (alphaDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber() } ?: 1.0).toFloat()

    // Получаем конфигурации анимаций
    val colorAnimConfig = parseAnimationConfig(node.animations["textColor"])
    val sizeAnimConfig = parseAnimationConfig(node.animations["textSize"])
    val alphaAnimConfig = parseAnimationConfig(node.animations["alpha"])
    val visibilityAnimConfig = parseVisibilityAnimationConfig(node.animations["visible"])
    
    // Применяем анимации
    val textColor = if (rawTextColor != Color.Unspecified && colorAnimConfig != null) {
        animateColorValue(rawTextColor, colorAnimConfig).value
    } else {
        rawTextColor
    }
    val textSize = animateIntValue(rawTextSize, sizeAnimConfig).value
    val alpha = animateFloatValue(rawAlpha, alphaAnimConfig).value
    
    val fontWeight = when (node.props["fontWeight"]?.jsonPrimitive?.content) {
        "bold" -> androidx.compose.ui.text.font.FontWeight.Bold
        "medium" -> androidx.compose.ui.text.font.FontWeight.Medium
        "light" -> androidx.compose.ui.text.font.FontWeight.Light
        else -> null
    }

    // Обрабатываем анимацию видимости
    if (visibilityAnimConfig != null) {
        val visibleState = remember { androidx.compose.animation.core.MutableTransitionState(visible) }
        visibleState.targetState = visible
        
        AnimatedVisibility(
            visibleState = visibleState,
            enter = visibilityAnimConfig.toEnterTransition(),
            exit = visibilityAnimConfig.toExitTransition()
        ) {
            Text(
                text = text,
                fontSize = textSize.sp,
                color = textColor,
                fontWeight = fontWeight,
                modifier = Modifier.alpha(alpha)
            )
        }
    } else if (visible) {
        Text(
            text = text,
            fontSize = textSize.sp,
            color = textColor,
            fontWeight = fontWeight,
            modifier = Modifier.alpha(alpha)
        )
    }
}

@Composable
private fun RenderButton(node: Node, ctx: RenderContext) {
    val textJson = node.props["text"] ?: return
    val enabledJson = node.props["enabled"]
    val backgroundColorJson = node.props["backgroundColor"]
    
    val textDv = textJson.toDynamicString()
    val enabledDv = enabledJson?.toDynamicBoolean()
    val backgroundColorDv = backgroundColorJson?.toDynamicString()

    // Вычисляем динамически
    val text = textDv.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() } ?: ""
    val enabled = enabledDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asBoolean() } ?: true
    val rawBackgroundColor = backgroundColorDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asString() }
        ?.let { parseColor(it) }
    
    // Получаем конфигурацию анимации
    val colorAnimConfig = parseAnimationConfig(node.animations["backgroundColor"])
    
    // Применяем анимацию
    val backgroundColor = rawBackgroundColor?.let {
        if (colorAnimConfig != null) {
            animateColorValue(it, colorAnimConfig).value
        } else {
            it
        }
    }
    
    val actionId = node.props["actionId"]?.jsonPrimitive?.content
    
    // Проверяем специальные действия в пропсах
    val toggleVar = node.props["toggleVariable"]?.jsonPrimitive?.content
    val setVar = node.props["setVariable"]?.jsonPrimitive?.content
    val setVarValue = node.props["setVariableValue"]
    
    // Действия со списками
    val addToList = node.props["addToList"]?.jsonPrimitive?.content
    val addToListItem = node.props["addToListItem"]
    val removeFromList = node.props["removeFromList"]?.jsonPrimitive?.content
    val removeIndexJson = node.props["removeIndex"]
    val removeLastFromList = node.props["removeLastFromList"]?.jsonPrimitive?.content
    val clearList = node.props["clearList"]?.jsonPrimitive?.content

    Button(
        onClick = { 
            // Обрабатываем специальные действия с переменными
            toggleVar?.let { 
                ctx.onAction(BduiAction.ToggleVariable(it))
            }
            setVar?.let { varName ->
                val value = setVarValue?.let { evaluateJsonElement(it, ctx) }
                when (value) {
                    is Value.Bool -> ctx.onAction(BduiAction.SetVariable(varName, value.v))
                    is Value.Num -> ctx.onAction(BduiAction.SetVariable(varName, value.v))
                    is Value.Str -> ctx.onAction(BduiAction.SetVariable(varName, value.v))
                    else -> {}
                }
            }
            
            // Обрабатываем действия со списками
            addToList?.let { listName ->
                val item = addToListItem?.let { evaluateJsonElement(it, ctx) } ?: Value.Null
                ctx.onAction(BduiAction.AddToList(listName, item))
            }
            removeFromList?.let { listName ->
                // Индекс может быть выражением
                val indexDv = removeIndexJson?.toDynamicInt()
                val index = indexDv?.evaluate(ctx.engine, ctx.evalContext) { v -> v.asNumber().toInt() } ?: 0
                ctx.onAction(BduiAction.RemoveFromList(listName, index))
            }
            removeLastFromList?.let { listName ->
                ctx.onAction(BduiAction.RemoveLastFromList(listName))
            }
            clearList?.let { listName ->
                ctx.onAction(BduiAction.ClearList(listName))
            }
            
            // Всегда вызываем действие клика
            ctx.onAction(BduiAction.Click(node.id, actionId))
        },
        enabled = enabled,
        colors = if (backgroundColor != null) {
            ButtonDefaults.buttonColors(containerColor = backgroundColor)
        } else {
            ButtonDefaults.buttonColors()
        }
    ) {
        Text(text)
    }
}

// ============================================================================
// Утилиты
// ============================================================================

/**
 * Вычисляет JsonElement, рекурсивно обрабатывая выражения.
 */
private fun evaluateJsonElement(element: JsonElement, ctx: RenderContext): Value {
    return when (element) {
        is JsonPrimitive -> {
            if (element.isString) {
                val content = element.content
                if (content.startsWith("@{") && content.endsWith("}")) {
                    // Это выражение — вычисляем
                    val expr = content.removePrefix("@{").removeSuffix("}").trim()
                    ctx.engine.evaluate(expr, ctx.evalContext)
                } else {
                    Value.Str(content)
                }
            } else {
                jsonElementToValue(element)
            }
        }
        is JsonObject -> {
            // Рекурсивно вычисляем каждое поле
            val fields = element.entries.associate { (key, value) ->
                key to evaluateJsonElement(value, ctx)
            }
            Value.Obj(fields)
        }
        is JsonArray -> {
            Value.Arr(element.map { evaluateJsonElement(it, ctx) })
        }
        else -> Value.Null
    }
}

/**
 * Конвертирует произвольное значение в Value.
 */
private fun convertToValue(value: Any?): Value {
    return when (value) {
        null -> Value.Null
        is Value -> value
        is Boolean -> Value.Bool(value)
        is Number -> Value.Num(value.toDouble())
        is String -> Value.Str(value)
        is Map<*, *> -> {
            @Suppress("UNCHECKED_CAST")
            val map = value as Map<String, Any?>
            Value.Obj(map.mapValues { convertToValue(it.value) })
        }
        is List<*> -> Value.Arr(value.map { convertToValue(it) })
        is JsonElement -> jsonElementToValue(value)
        else -> Value.Str(value.toString())
    }
}

/**
 * Парсит строку цвета в hex-формате (#RRGGBB или #AARRGGBB).
 */
private fun parseColor(colorString: String): Color? {
    if (!colorString.startsWith("#")) return null
    return try {
        val colorLong = colorString.removePrefix("#").toLong(16)
        when (colorString.length) {
            7 -> Color(0xFF000000 or colorLong) // #RRGGBB
            9 -> Color(colorLong) // #AARRGGBB
            else -> null
        }
    } catch (e: Exception) {
        null
    }
}

// ============================================================================
// Оптимизированные компоненты (используют PreparedNode)
// Хелперы для доступа к свойствам находятся в BduiComponentRegistry.kt
// ============================================================================

@Composable
private fun RenderColumnP(node: PNode, ctx: RenderContext) {
    val padding = node.staticInt("padding", 0)
    val spacing = node.staticInt("spacing", 0)
    val horizontalAlignment = when (node.staticString("horizontalAlignment")) {
        "center" -> Alignment.CenterHorizontally
        "end" -> Alignment.End
        else -> Alignment.Start
    }
    
    val backgroundColor = node.prop("backgroundColor")?.evaluateString(ctx.evalContext)?.let { parseColor(it) }
    val fillWidth = node.staticBoolean("fillMaxWidth", true)
    
    val childCtx = ctx.copy(layoutScope = LayoutScope.COLUMN)
    
    Column(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier),
        verticalArrangement = Arrangement.spacedBy(spacing.dp),
        horizontalAlignment = horizontalAlignment
    ) {
        node.children.forEach { child ->
            val childModifier = buildColumnChildModifierP(child, childCtx)
            Box(modifier = childModifier) {
                RenderPreparedNode(child, childCtx)
            }
        }
    }
}

@Composable
private fun ColumnScope.buildColumnChildModifierP(node: PNode, ctx: RenderContext): Modifier {
    var modifier: Modifier = Modifier
    var hasWeight = false
    
    node.prop("weight")?.let { weightProp ->
        val weight = weightProp.evaluateDouble(ctx.evalContext)?.toFloat()
        if (weight != null && weight > 0f) {
            modifier = modifier.weight(weight)
            hasWeight = true
        }
    }
    
    if (hasWeight) {
        modifier = modifier.fillMaxWidth()
    }
    
    node.staticString("align")?.let { alignStr ->
        val alignment = when (alignStr) {
            "start" -> Alignment.Start
            "center" -> Alignment.CenterHorizontally
            "end" -> Alignment.End
            else -> null
        }
        alignment?.let { modifier = modifier.align(it) }
    }
    
    return modifier
}

@Composable
private fun RenderRowP(node: PNode, ctx: RenderContext) {
    val padding = node.staticInt("padding", 0)
    val spacing = node.staticInt("spacing", 0)
    val verticalAlignment = when (node.staticString("verticalAlignment")) {
        "center" -> Alignment.CenterVertically
        "bottom" -> Alignment.Bottom
        else -> Alignment.Top
    }
    val horizontalArrangement = when (node.staticString("horizontalArrangement")) {
        "center" -> Arrangement.spacedBy(spacing.dp, Alignment.CenterHorizontally)
        "end" -> Arrangement.spacedBy(spacing.dp, Alignment.End)
        "spaceBetween" -> Arrangement.SpaceBetween
        "spaceAround" -> Arrangement.SpaceAround
        "spaceEvenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.spacedBy(spacing.dp)
    }
    
    val backgroundColor = node.prop("backgroundColor")?.evaluateString(ctx.evalContext)?.let { parseColor(it) }
    val fillWidth = node.staticBoolean("fillMaxWidth", true)
    
    val childCtx = ctx.copy(layoutScope = LayoutScope.ROW)
    
    Row(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment
    ) {
        node.children.forEach { child ->
            val childModifier = buildRowChildModifierP(child, childCtx)
            Box(modifier = childModifier) {
                RenderPreparedNode(child, childCtx)
            }
        }
    }
}

@Composable
private fun RowScope.buildRowChildModifierP(node: PNode, ctx: RenderContext): Modifier {
    var modifier: Modifier = Modifier
    var hasWeight = false
    
    node.prop("weight")?.let { weightProp ->
        val weight = weightProp.evaluateDouble(ctx.evalContext)?.toFloat()
        if (weight != null && weight > 0f) {
            modifier = modifier.weight(weight)
            hasWeight = true
        }
    }
    
    if (hasWeight) {
        modifier = modifier.fillMaxHeight()
    }
    
    node.staticString("align")?.let { alignStr ->
        val alignment = when (alignStr) {
            "top" -> Alignment.Top
            "center" -> Alignment.CenterVertically
            "bottom" -> Alignment.Bottom
            else -> null
        }
        alignment?.let { modifier = modifier.align(it) }
    }
    
    return modifier
}

@Composable
private fun RenderBoxP(node: PNode, ctx: RenderContext) {
    val padding = node.staticInt("padding", 0)
    val width = node.prop("width")?.evaluateInt(ctx.evalContext)
    val height = node.prop("height")?.evaluateInt(ctx.evalContext)
    
    val hasWeight = node.prop("weight") != null
    val fillMaxWidth = node.staticBoolean("fillMaxWidth", hasWeight && ctx.layoutScope == LayoutScope.ROW)
    val fillMaxHeight = node.staticBoolean("fillMaxHeight", hasWeight && ctx.layoutScope == LayoutScope.COLUMN)
    
    val backgroundColor = node.prop("backgroundColor")?.evaluateString(ctx.evalContext)?.let { parseColor(it) }
    
    val contentAlignment = when (node.staticString("contentAlignment")) {
        "center" -> Alignment.Center
        "topStart" -> Alignment.TopStart
        "topCenter" -> Alignment.TopCenter
        "topEnd" -> Alignment.TopEnd
        "centerStart" -> Alignment.CenterStart
        "centerEnd" -> Alignment.CenterEnd
        "bottomStart" -> Alignment.BottomStart
        "bottomCenter" -> Alignment.BottomCenter
        "bottomEnd" -> Alignment.BottomEnd
        else -> Alignment.TopStart
    }
    
    val colorAnimConfig = parseAnimationConfig(node.animations["backgroundColor"])
    val animatedBackgroundColor = if (backgroundColor != null && colorAnimConfig != null) {
        animateColorValue(backgroundColor, colorAnimConfig).value
    } else {
        backgroundColor
    }
    
    val childCtx = ctx.copy(layoutScope = LayoutScope.BOX)
    
    Box(
        modifier = Modifier
            .then(if (animatedBackgroundColor != null) Modifier.background(animatedBackgroundColor) else Modifier)
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .then(if (fillMaxHeight) Modifier.fillMaxHeight() else Modifier)
            .then(if (width != null) Modifier.width(width.dp) else Modifier)
            .then(if (height != null) Modifier.height(height.dp) else Modifier)
            .padding(padding.dp),
        contentAlignment = contentAlignment
    ) {
        node.children.forEach { child ->
            val childModifier = buildBoxChildModifierP(child)
            Box(modifier = childModifier) {
                RenderPreparedNode(child, childCtx)
            }
        }
    }
}

@Composable
private fun BoxScope.buildBoxChildModifierP(node: PNode): Modifier {
    var modifier: Modifier = Modifier
    
    node.staticString("align")?.let { alignStr ->
        val alignment = when (alignStr) {
            "center" -> Alignment.Center
            "topStart" -> Alignment.TopStart
            "topCenter" -> Alignment.TopCenter
            "topEnd" -> Alignment.TopEnd
            "centerStart" -> Alignment.CenterStart
            "centerEnd" -> Alignment.CenterEnd
            "bottomStart" -> Alignment.BottomStart
            "bottomCenter" -> Alignment.BottomCenter
            "bottomEnd" -> Alignment.BottomEnd
            else -> null
        }
        alignment?.let { modifier = modifier.align(it) }
    }
    
    return modifier
}

@Composable
private fun RenderTextP(node: PNode, ctx: RenderContext) {
    val textProp = node.prop("text") ?: return
    val text = textProp.evaluateString(ctx.evalContext) ?: ""
    val visible = node.prop("visible")?.evaluateBoolean(ctx.evalContext) ?: true
    
    val rawTextColor = node.prop("textColor")?.evaluateString(ctx.evalContext)?.let { parseColor(it) } ?: Color.Unspecified
    val rawTextSize = node.prop("textSize")?.evaluateInt(ctx.evalContext) ?: 14
    val rawAlpha = node.prop("alpha")?.evaluateDouble(ctx.evalContext)?.toFloat() ?: 1f
    
    // Анимации
    val colorAnimConfig = parseAnimationConfig(node.animations["textColor"])
    val sizeAnimConfig = parseAnimationConfig(node.animations["textSize"])
    val alphaAnimConfig = parseAnimationConfig(node.animations["alpha"])
    val visibilityAnimConfig = parseVisibilityAnimationConfig(node.animations["visible"])
    
    val textColor = if (rawTextColor != Color.Unspecified && colorAnimConfig != null) {
        animateColorValue(rawTextColor, colorAnimConfig).value
    } else {
        rawTextColor
    }
    val textSize = animateIntValue(rawTextSize, sizeAnimConfig).value
    val alpha = animateFloatValue(rawAlpha, alphaAnimConfig).value
    
    val fontWeight = when (node.staticString("fontWeight")) {
        "bold" -> androidx.compose.ui.text.font.FontWeight.Bold
        "medium" -> androidx.compose.ui.text.font.FontWeight.Medium
        "light" -> androidx.compose.ui.text.font.FontWeight.Light
        else -> null
    }
    
    if (visibilityAnimConfig != null) {
        val visibleState = remember { androidx.compose.animation.core.MutableTransitionState(visible) }
        visibleState.targetState = visible
        
        AnimatedVisibility(
            visibleState = visibleState,
            enter = visibilityAnimConfig.toEnterTransition(),
            exit = visibilityAnimConfig.toExitTransition()
        ) {
            Text(
                text = text,
                fontSize = textSize.sp,
                color = textColor,
                fontWeight = fontWeight,
                modifier = Modifier.alpha(alpha)
            )
        }
    } else if (visible) {
        Text(
            text = text,
            fontSize = textSize.sp,
            color = textColor,
            fontWeight = fontWeight,
            modifier = Modifier.alpha(alpha)
        )
    }
}

@Composable
private fun RenderButtonP(node: PNode, ctx: RenderContext) {
    val textProp = node.prop("text") ?: return
    val text = textProp.evaluateString(ctx.evalContext) ?: ""
    val enabled = node.prop("enabled")?.evaluateBoolean(ctx.evalContext) ?: true
    val rawBackgroundColor = node.prop("backgroundColor")?.evaluateString(ctx.evalContext)?.let { parseColor(it) }
    
    val colorAnimConfig = parseAnimationConfig(node.animations["backgroundColor"])
    val backgroundColor = rawBackgroundColor?.let {
        if (colorAnimConfig != null) animateColorValue(it, colorAnimConfig).value else it
    }
    
    val actionId = node.staticString("actionId")
    val toggleVar = node.staticString("toggleVariable")
    val setVar = node.staticString("setVariable")
    val setVarValueProp = node.prop("setVariableValue")
    
    // Действия со списками
    val addToList = node.staticString("addToList")
    val addToListItemProp = node.prop("addToListItem")
    val removeFromList = node.staticString("removeFromList")
    val removeIndexProp = node.prop("removeIndex")
    val removeLastFromList = node.staticString("removeLastFromList")
    val clearList = node.staticString("clearList")
    
    Button(
        onClick = {
            toggleVar?.let { ctx.onAction(BduiAction.ToggleVariable(it)) }
            
            setVar?.let { varName ->
                val value = setVarValueProp?.evaluate(ctx.evalContext)
                when (value) {
                    is Value.Bool -> ctx.onAction(BduiAction.SetVariable(varName, value.v))
                    is Value.Num -> ctx.onAction(BduiAction.SetVariable(varName, value.v))
                    is Value.Str -> ctx.onAction(BduiAction.SetVariable(varName, value.v))
                    else -> {}
                }
            }
            
            addToList?.let { listName ->
                val item = addToListItemProp?.evaluate(ctx.evalContext) ?: Value.Null
                ctx.onAction(BduiAction.AddToList(listName, item))
            }
            removeFromList?.let { listName ->
                val index = removeIndexProp?.evaluateInt(ctx.evalContext) ?: 0
                ctx.onAction(BduiAction.RemoveFromList(listName, index))
            }
            removeLastFromList?.let { listName ->
                ctx.onAction(BduiAction.RemoveLastFromList(listName))
            }
            clearList?.let { listName ->
                ctx.onAction(BduiAction.ClearList(listName))
            }
            
            ctx.onAction(BduiAction.Click(node.id, actionId))
        },
        enabled = enabled,
        colors = if (backgroundColor != null) {
            ButtonDefaults.buttonColors(containerColor = backgroundColor)
        } else {
            ButtonDefaults.buttonColors()
        }
    ) {
        Text(text)
    }
}

@Composable
private fun RenderSpacerP(node: PNode, ctx: RenderContext) {
    val rawHeight = node.prop("height")?.evaluateInt(ctx.evalContext)
    val rawWidth = node.prop("width")?.evaluateInt(ctx.evalContext)
    
    val heightAnimConfig = parseAnimationConfig(node.animations["height"])
    val widthAnimConfig = parseAnimationConfig(node.animations["width"])
    
    val height = rawHeight?.let { animateDpValue(it.dp, heightAnimConfig).value }
    val width = rawWidth?.let { animateDpValue(it.dp, widthAnimConfig).value }
    
    Spacer(
        modifier = Modifier
            .then(if (height != null) Modifier.height(height) else Modifier)
            .then(if (width != null) Modifier.width(width) else Modifier)
    )
}

@Composable
private fun RenderImageP(node: PNode, ctx: RenderContext) {
    val srcProp = node.prop("src") ?: return
    val src = srcProp.evaluateString(ctx.evalContext) ?: return
    
    val width = node.prop("width")?.evaluateInt(ctx.evalContext)
    val height = node.prop("height")?.evaluateInt(ctx.evalContext)
    val visible = node.prop("visible")?.evaluateBoolean(ctx.evalContext) ?: true
    val alpha = node.prop("alpha")?.evaluateDouble(ctx.evalContext)?.toFloat() ?: 1f
    val cornerRadius = node.prop("cornerRadius")?.evaluateInt(ctx.evalContext) ?: 0
    
    val contentScale = when (node.staticString("contentScale")) {
        "crop" -> ContentScale.Crop
        "fit" -> ContentScale.Fit
        "fillWidth" -> ContentScale.FillWidth
        "fillHeight" -> ContentScale.FillHeight
        "inside" -> ContentScale.Inside
        "none" -> ContentScale.None
        "fillBounds" -> ContentScale.FillBounds
        else -> ContentScale.Fit
    }
    
    val placeholderText = node.staticString("placeholder")
    
    if (!visible) return
    
    val alphaAnimConfig = parseAnimationConfig(node.animations["alpha"])
    val animatedAlpha = animateFloatValue(alpha, alphaAnimConfig).value
    
    val defaultSize = 48
    val effectiveWidth = width ?: defaultSize
    val effectiveHeight = height ?: defaultSize
    
    SubcomposeAsyncImage(
        model = src,
        contentDescription = node.staticString("contentDescription"),
        contentScale = contentScale,
        modifier = Modifier
            .then(if (width != null) Modifier.width(width.dp) else Modifier)
            .then(if (height != null) Modifier.height(height.dp) else Modifier)
            .then(if (cornerRadius > 0) Modifier.clip(RoundedCornerShape(cornerRadius.dp)) else Modifier)
            .alpha(animatedAlpha),
        loading = {
            Box(
                modifier = Modifier.width(effectiveWidth.dp).height(effectiveHeight.dp),
                contentAlignment = Alignment.Center
            ) {
                if (placeholderText != null) {
                    Text(text = placeholderText, color = Color.Gray)
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }
            }
        },
        error = {
            Box(
                modifier = Modifier.width(effectiveWidth.dp).height(effectiveHeight.dp).background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "⚠️", fontSize = 24.sp)
            }
        }
    )
}

@Composable
private fun RenderAnimatedBoxP(node: PNode, ctx: RenderContext) {
    val rawPadding = node.prop("padding")?.evaluateInt(ctx.evalContext) ?: 0
    val rawWidth = node.prop("width")?.evaluateInt(ctx.evalContext)
    val rawHeight = node.prop("height")?.evaluateInt(ctx.evalContext)
    val rawColor = node.prop("backgroundColor")?.evaluateString(ctx.evalContext)?.let { parseColor(it) }
    val visible = node.prop("visible")?.evaluateBoolean(ctx.evalContext) ?: true
    val rawAlpha = node.prop("alpha")?.evaluateDouble(ctx.evalContext)?.toFloat() ?: 1f
    
    // Конфигурации анимаций
    val paddingAnimConfig = parseAnimationConfig(node.animations["padding"])
    val widthAnimConfig = parseAnimationConfig(node.animations["width"])
    val heightAnimConfig = parseAnimationConfig(node.animations["height"])
    val colorAnimConfig = parseAnimationConfig(node.animations["backgroundColor"])
    val visibilityAnimConfig = parseVisibilityAnimationConfig(node.animations["visible"])
    val alphaAnimConfig = parseAnimationConfig(node.animations["alpha"])
    
    // Бесконечные анимации
    val alphaInfiniteConfig = parseInfiniteAnimationConfig(node.animations["alpha"])
    val widthInfiniteConfig = parseInfiniteAnimationConfig(node.animations["width"])
    val heightInfiniteConfig = parseInfiniteAnimationConfig(node.animations["height"])
    
    val animatedPadding = animateDpValue(rawPadding.dp, paddingAnimConfig).value
    
    val animatedWidth = when {
        widthInfiniteConfig != null -> infiniteDpAnimation(widthInfiniteConfig).value
        rawWidth != null -> animateDpValue(rawWidth.dp, widthAnimConfig).value
        else -> null
    }
    
    val animatedHeight = when {
        heightInfiniteConfig != null -> infiniteDpAnimation(heightInfiniteConfig).value
        rawHeight != null -> animateDpValue(rawHeight.dp, heightAnimConfig).value
        else -> null
    }
    
    val animatedColor = rawColor?.let { animateColorValue(it, colorAnimConfig).value }
    
    val animatedAlpha = when {
        alphaInfiniteConfig != null -> infiniteFloatAnimation(alphaInfiniteConfig).value
        else -> animateFloatValue(rawAlpha, alphaAnimConfig).value
    }
    
    val contentAlignment = when (node.staticString("contentAlignment")) {
        "center" -> Alignment.Center
        "topStart" -> Alignment.TopStart
        "topCenter" -> Alignment.TopCenter
        "topEnd" -> Alignment.TopEnd
        "centerStart" -> Alignment.CenterStart
        "centerEnd" -> Alignment.CenterEnd
        "bottomStart" -> Alignment.BottomStart
        "bottomCenter" -> Alignment.BottomCenter
        "bottomEnd" -> Alignment.BottomEnd
        else -> Alignment.TopStart
    }
    
    if (visibilityAnimConfig != null) {
        val visibleState = remember { androidx.compose.animation.core.MutableTransitionState(visible) }
        visibleState.targetState = visible
        
        AnimatedVisibility(
            visibleState = visibleState,
            enter = visibilityAnimConfig.toEnterTransition(),
            exit = visibilityAnimConfig.toExitTransition()
        ) {
            BoxContentP(animatedPadding, animatedWidth, animatedHeight, animatedColor, animatedAlpha, contentAlignment, node, ctx)
        }
    } else if (visible) {
        BoxContentP(animatedPadding, animatedWidth, animatedHeight, animatedColor, animatedAlpha, contentAlignment, node, ctx)
    }
}

@Composable
private fun BoxContentP(
    padding: androidx.compose.ui.unit.Dp,
    width: androidx.compose.ui.unit.Dp?,
    height: androidx.compose.ui.unit.Dp?,
    backgroundColor: Color?,
    alpha: Float,
    contentAlignment: Alignment,
    node: PNode,
    ctx: RenderContext
) {
    Box(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .then(if (width != null) Modifier.width(width) else Modifier)
            .then(if (height != null) Modifier.height(height) else Modifier)
            .padding(padding)
            .alpha(alpha),
        contentAlignment = contentAlignment
    ) {
        node.children.forEach { child ->
            RenderPreparedNode(child, ctx)
        }
    }
}

@Composable
private fun RenderLazyColumnP(node: PNode, ctx: RenderContext) {
    val padding = node.staticInt("padding", 0)
    val spacing = node.staticInt("spacing", 0)
    val height = node.staticInt("height")?.takeIf { it > 0 }
    val maxHeight = node.staticInt("maxHeight")?.takeIf { it > 0 } ?: 300
    val backgroundColor = node.staticString("backgroundColor")?.let { parseColor(it) }
    val horizontalAlignment = when (node.staticString("horizontalAlignment")) {
        "center" -> Alignment.CenterHorizontally
        "end" -> Alignment.End
        else -> Alignment.Start
    }
    
    val itemsProp = node.prop("items")
    
    LazyColumn(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .fillMaxWidth()
            .then(if (height != null) Modifier.height(height.dp) else Modifier.heightIn(max = maxHeight.dp)),
        verticalArrangement = Arrangement.spacedBy(spacing.dp),
        horizontalAlignment = horizontalAlignment
    ) {
        if (itemsProp != null && node.children.isNotEmpty()) {
            val items = resolveItemsArrayP(itemsProp, ctx)
            val template = node.children.first()
            
            itemsIndexed(items) { index, itemData ->
                val itemVars = mapOf(
                    "item" to itemData,
                    "index" to Value.Num(index.toDouble())
                )
                val itemCtx = ctx.copy(evalContext = ctx.evalContext.withAdditional(itemVars))
                RenderPreparedNode(template, itemCtx)
            }
        } else {
            items(node.children.size) { index ->
                RenderPreparedNode(node.children[index], ctx)
            }
        }
    }
}

@Composable
private fun RenderLazyRowP(node: PNode, ctx: RenderContext) {
    val padding = node.staticInt("padding", 0)
    val spacing = node.staticInt("spacing", 0)
    val backgroundColor = node.staticString("backgroundColor")?.let { parseColor(it) }
    val verticalAlignment = when (node.staticString("verticalAlignment")) {
        "center" -> Alignment.CenterVertically
        "bottom" -> Alignment.Bottom
        else -> Alignment.Top
    }
    
    val itemsProp = node.prop("items")
    
    LazyRow(
        modifier = Modifier
            .then(if (backgroundColor != null) Modifier.background(backgroundColor) else Modifier)
            .padding(padding.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.dp),
        verticalAlignment = verticalAlignment
    ) {
        if (itemsProp != null && node.children.isNotEmpty()) {
            val items = resolveItemsArrayP(itemsProp, ctx)
            val template = node.children.first()
            
            itemsIndexed(items) { index, itemData ->
                val itemVars = mapOf(
                    "item" to itemData,
                    "index" to Value.Num(index.toDouble())
                )
                val itemCtx = ctx.copy(evalContext = ctx.evalContext.withAdditional(itemVars))
                RenderPreparedNode(template, itemCtx)
            }
        } else {
            items(node.children.size) { index ->
                RenderPreparedNode(node.children[index], ctx)
            }
        }
    }
}

private fun resolveItemsArrayP(itemsProp: PreparedProp, ctx: RenderContext): List<Value> {
    return when (itemsProp) {
        is PreparedProp.Static -> {
            when (val el = itemsProp.value) {
                is JsonArray -> el.map { jsonElementToValue(it) }
                is JsonPrimitive -> {
                    val content = el.content
                    // Простое имя переменной
                    val value = ctx.evalContext.resolve(content)
                    when (value) {
                        is Value.Arr -> value.items
                        is Value.Str -> value.v.split(",").map { Value.Str(it.trim()) }
                        else -> listOf(value)
                    }
                }
                else -> emptyList()
            }
        }
        is PreparedProp.Dynamic -> {
            when (val result = itemsProp.ast.eval(ctx.evalContext)) {
                is Value.Arr -> result.items
                is Value.Str -> result.v.split(",").map { Value.Str(it.trim()) }
                else -> listOf(result)
            }
        }
        is PreparedProp.Conditional -> {
            when (val result = itemsProp.evaluate(ctx.evalContext)) {
                is Value.Arr -> result.items
                else -> emptyList()
            }
        }
    }
}

@Composable
private fun RenderTemplateP(node: PNode, ctx: RenderContext) {
    val templateRef = node.staticString("ref") ?: return
    val template = ctx.preparedTemplates[templateRef] ?: return
    
    // Все остальные props становятся локальными переменными шаблона
    val templateVars = node.props
        .filterKeys { it != "ref" }
        .mapValues { (_, prop) -> prop.evaluate(ctx.evalContext) }
    
    val templateCtx = ctx.copy(
        evalContext = ctx.evalContext.withAdditional(templateVars)
    )
    
    RenderPreparedNode(template, templateCtx)
}

// ============================================================================
// Input компоненты
// ============================================================================

/**
 * Рендерит текстовое поле ввода.
 * 
 * Свойства:
 * - value: Текущее значение (поддерживает выражения)
 * - onValueChange: Имя переменной для обновления при изменении
 * - placeholder: Текст-подсказка
 * - label: Метка поля
 * - enabled: Включено ли поле (по умолчанию true)
 * - singleLine: Однострочный режим (по умолчанию true)
 * - maxLines: Максимальное количество строк
 * - keyboardType: Тип клавиатуры ("text", "number", "email", "phone", "password")
 * - textColor: Цвет текста
 * - backgroundColor: Цвет фона
 * 
 * Пример JSON:
 * ```json
 * {
 *   "type": "text_field",
 *   "props": {
 *     "value": "@{ userName }",
 *     "onValueChange": "userName",
 *     "label": "Имя пользователя",
 *     "placeholder": "Введите имя"
 *   }
 * }
 * ```
 */
@Composable
private fun RenderTextFieldP(node: PNode, ctx: RenderContext) {
    val value = node.prop("value")?.evaluateString(ctx.evalContext) ?: ""
    val variableName = node.staticString("onValueChange")
    val placeholder = node.prop("placeholder")?.evaluateString(ctx.evalContext)
    val label = node.prop("label")?.evaluateString(ctx.evalContext)
    val enabled = node.prop("enabled")?.evaluateBoolean(ctx.evalContext) ?: true
    val singleLine = node.staticBoolean("singleLine", true)
    val maxLines = node.staticInt("maxLines") ?: if (singleLine) 1 else Int.MAX_VALUE
    val keyboardType = node.staticString("keyboardType") ?: "text"
    val textColor = node.prop("textColor")?.evaluateString(ctx.evalContext)?.let { parseColor(it) }
    val fillWidth = node.staticBoolean("fillMaxWidth", true)
    
    val keyboard = when (keyboardType) {
        "number" -> KeyboardType.Number
        "decimal" -> KeyboardType.Decimal
        "email" -> KeyboardType.Email
        "phone" -> KeyboardType.Phone
        "uri" -> KeyboardType.Uri
        else -> KeyboardType.Text
    }
    
    val isPassword = keyboardType == "password"
    val visualTransformation = if (isPassword) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }
    
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            variableName?.let { varName ->
                ctx.onAction(BduiAction.SetVariable(varName, newValue))
            }
            ctx.onAction(BduiAction.TextChanged(node.id, newValue))
        },
        modifier = Modifier.then(if (fillWidth) Modifier.fillMaxWidth() else Modifier),
        enabled = enabled,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = visualTransformation,
        colors = if (textColor != null) {
            TextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor
            )
        } else {
            TextFieldDefaults.colors()
        }
    )
}

/**
 * Рендерит чекбокс.
 * 
 * Свойства:
 * - checked: Состояние чекбокса (поддерживает выражения)
 * - onCheckedChange: Имя переменной для переключения
 * - label: Текст метки рядом с чекбоксом
 * - enabled: Включён ли чекбокс (по умолчанию true)
 * - checkedColor: Цвет в отмеченном состоянии
 * - uncheckedColor: Цвет в не отмеченном состоянии
 * 
 * Пример JSON:
 * ```json
 * {
 *   "type": "checkbox",
 *   "props": {
 *     "checked": "@{ agreedToTerms }",
 *     "onCheckedChange": "agreedToTerms",
 *     "label": "Я принимаю условия"
 *   }
 * }
 * ```
 */
@Composable
private fun RenderCheckboxP(node: PNode, ctx: RenderContext) {
    val checked = node.prop("checked")?.evaluateBoolean(ctx.evalContext) ?: false
    val variableName = node.staticString("onCheckedChange")
    val label = node.prop("label")?.evaluateString(ctx.evalContext)
    val enabled = node.prop("enabled")?.evaluateBoolean(ctx.evalContext) ?: true
    val checkedColor = node.staticString("checkedColor")?.let { parseColor(it) }
    val uncheckedColor = node.staticString("uncheckedColor")?.let { parseColor(it) }
    
    val colors = if (checkedColor != null || uncheckedColor != null) {
        CheckboxDefaults.colors(
            checkedColor = checkedColor ?: CheckboxDefaults.colors().checkedBoxColor,
            uncheckedColor = uncheckedColor ?: CheckboxDefaults.colors().uncheckedBoxColor
        )
    } else {
        CheckboxDefaults.colors()
    }
    
    if (label != null) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { newValue ->
                    variableName?.let { varName ->
                        ctx.onAction(BduiAction.SetVariable(varName, newValue))
                    }
                    ctx.onAction(BduiAction.CheckedChanged(node.id, newValue))
                },
                enabled = enabled,
                colors = colors
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label)
        }
    } else {
        Checkbox(
            checked = checked,
            onCheckedChange = { newValue ->
                variableName?.let { varName ->
                    ctx.onAction(BduiAction.SetVariable(varName, newValue))
                }
                ctx.onAction(BduiAction.CheckedChanged(node.id, newValue))
            },
            enabled = enabled,
            colors = colors
        )
    }
}

/**
 * Рендерит переключатель (switch).
 * 
 * Свойства:
 * - checked: Состояние переключателя (поддерживает выражения)
 * - onCheckedChange: Имя переменной для переключения
 * - label: Текст метки рядом с переключателем
 * - enabled: Включён ли переключатель (по умолчанию true)
 * - thumbColor: Цвет ползунка
 * - trackColor: Цвет дорожки
 * 
 * Пример JSON:
 * ```json
 * {
 *   "type": "switch",
 *   "props": {
 *     "checked": "@{ darkMode }",
 *     "onCheckedChange": "darkMode",
 *     "label": "Тёмная тема"
 *   }
 * }
 * ```
 */
@Composable
private fun RenderSwitchP(node: PNode, ctx: RenderContext) {
    val checked = node.prop("checked")?.evaluateBoolean(ctx.evalContext) ?: false
    val variableName = node.staticString("onCheckedChange")
    val label = node.prop("label")?.evaluateString(ctx.evalContext)
    val enabled = node.prop("enabled")?.evaluateBoolean(ctx.evalContext) ?: true
    val thumbColor = node.staticString("thumbColor")?.let { parseColor(it) }
    val trackColor = node.staticString("trackColor")?.let { parseColor(it) }
    
    val colors = if (thumbColor != null || trackColor != null) {
        SwitchDefaults.colors(
            checkedThumbColor = thumbColor ?: SwitchDefaults.colors().checkedThumbColor,
            checkedTrackColor = trackColor ?: SwitchDefaults.colors().checkedTrackColor
        )
    } else {
        SwitchDefaults.colors()
    }
    
    if (label != null) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = label)
            Switch(
                checked = checked,
                onCheckedChange = { newValue ->
                    variableName?.let { varName ->
                        ctx.onAction(BduiAction.SetVariable(varName, newValue))
                    }
                    ctx.onAction(BduiAction.CheckedChanged(node.id, newValue))
                },
                enabled = enabled,
                colors = colors
            )
        }
    } else {
        Switch(
            checked = checked,
            onCheckedChange = { newValue ->
                variableName?.let { varName ->
                    ctx.onAction(BduiAction.SetVariable(varName, newValue))
                }
                ctx.onAction(BduiAction.CheckedChanged(node.id, newValue))
            },
            enabled = enabled,
            colors = colors
        )
    }
}
