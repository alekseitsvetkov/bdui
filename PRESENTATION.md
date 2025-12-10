# BDUI — Backend-Driven UI

## Архитектура

```
JSON Document  →  Core (парсинг + выражения)  →  Compose (рендеринг)  →  UI
```

**Два модуля:**

- `core/` — чистый Kotlin, без Android-зависимостей
- `compose/` — Jetpack Compose рендерер

---

## Структура JSON

```json
{
  "variables": { "userName": "Алексей", "isPremium": false },
  "templates": { "Card": { "type": "row", ... } },
  "root": {
    "type": "column",
    "children": [
      { "type": "text", "props": { "text": "@{ \"Привет, \" + userName }" } },
      { "type": "template", "props": { "ref": "Card", "title": "..." } }
    ]
  }
}
```

---

## Expression Engine

```
"@{ price * 2 }"  →  Lexer  →  Parser  →  AST  →  eval()  →  Value
```

| Категория  | Примеры                                      |
| ---------- | -------------------------------------------- |
| Арифметика | `+`, `-`, `*`, `/`, `%`                      |
| Сравнение  | `==`, `!=`, `<`, `>`, `<=`, `>=`             |
| Логика     | `&&`, `\|\|`, `!`                            |
| Тернарный  | `a ? b : c`                                  |
| Доступ     | `item.name`, `arr[0]`                        |
| Функции    | `upper()`, `len()`, `format()`, `round()`... |

---

## Три способа задания значений

```json
// 1. Static
{ "text": "Привет" }

// 2. Expression
{ "text": "@{ \"Цена: $\" + price }" }

// 3. Conditional
{ "text": { "if": "@{ isPremium }", "then": "VIP", "else": "Guest" } }
```

---

## Ключевые возможности

### 1. Реактивность

```kotlin
state.toggleBoolean("isOn")  // → UI обновляется автоматически
```

### 2. Кастомные компоненты

```kotlin
registry.register("rating_stars") { node, ctx ->
    // Любой Composable код
}
```

### 3. Шаблонизация

```json
{ "type": "template", "props": { "ref": "UserCard", "name": "Иван" } }
```

### 4. Scoped Modifiers

```json
{ "type": "box", "props": { "weight": 2, "align": "center" } }
```

### 5. Бесконечные анимации

```json
{
  "animations": {
    "alpha": { "infinite": { "from": 0.3, "to": 1.0, "duration": 800 } }
  }
}
```

### 6. Реактивные списки

```json
{ "addToList": "tasks", "addToListItem": { "title": "@{ newTitle }" } }
```

---

## Компоненты

| Тип                       | Описание               |
| ------------------------- | ---------------------- |
| `column`, `row`, `box`    | Контейнеры             |
| `text`, `button`          | Базовые элементы       |
| `image`                   | Изображение по URL     |
| `lazy_column`, `lazy_row` | Ленивые списки         |
| `animated_box`            | Контейнер с анимациями |
| `template`                | Вызов шаблона          |

---

## Файлы проекта

### Core (6 файлов)

| Файл                  | Назначение                               |
| --------------------- | ---------------------------------------- |
| `Value.kt`            | Типы: `Bool`, `Num`, `Str`, `Obj`, `Arr` |
| `ExpressionParser.kt` | Lexer + Parser                           |
| `ExprAst.kt`          | AST + `eval()` + 40+ функций             |
| `DynamicValue.kt`     | Static / Expression / Conditional        |
| `DynamicEval.kt`      | Вычисление DynamicValue                  |
| `JsonModel.kt`        | `BduiDocument`, `Node`, templates        |

### Compose (5 файлов)

| Файл                       | Назначение                     |
| -------------------------- | ------------------------------ |
| `BduiState.kt`             | Реактивное состояние           |
| `RenderContext.kt`         | Контекст + LayoutScope         |
| `BduiAnimations.kt`        | Анимации + infinite            |
| `BduiComponentRegistry.kt` | Регистрация кастом-компонентов |
| `BduiRenderer.kt`          | Рендерер всех компонентов      |

---

## Демо: 13 вкладок

1. Основное
2. Выражения
3. Условия
4. Реактивность
5. Области видимости
6. Анимации (+ бесконечные)
7. Функции
8. Списки
9. Реактивные списки
10. Картинки
11. **Кастомные компоненты**
12. **Шаблоны**
13. **Scoped Modifiers**

---

## Итог: покрыто всё ТЗ

✅ Динамические property (примитивы + объекты)  
✅ Анимации (значения + visibility + infinite)  
✅ Кастомные компоненты (без форков)  
✅ Шаблонизация (переиспользование JSON)  
✅ Продвинутые выражения (40+ функций, лямбды, scoped env)  
✅ Actions (click, toggle, set, списки)  
✅ Scoped Modifiers (align, weight)  
✅ Lazy списки (+ реактивные)
