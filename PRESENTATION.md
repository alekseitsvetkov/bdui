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
  "variables": {
    "userName": "Алексей",
    "isPremium": false
  },
  "root": {
    "type": "column",
    "props": { "padding": 16 },
    "children": [
      {
        "type": "text",
        "props": { "text": "@{ \"Привет, \" + userName }" }
      }
    ]
  }
}
```

---

## Expression Engine — ключевая часть

### Поток

```
"@{ price * 2 }"  →  Lexer  →  Parser  →  AST  →  eval()  →  Value
```

### Что поддерживается

| Категория  | Примеры                                      |
| ---------- | -------------------------------------------- |
| Арифметика | `+`, `-`, `*`, `/`, `%`                      |
| Сравнение  | `==`, `!=`, `<`, `>`, `<=`, `>=`             |
| Логика     | `&&`, `\|\|`, `!`                            |
| Тернарный  | `a ? b : c`                                  |
| Доступ     | `item.name`, `arr[0]`                        |
| Функции    | `upper()`, `len()`, `format()`, `round()`... |

### Пример вычисления

```kotlin
// Вход: "@{ price * quantity }"
// Контекст: { price: 99.99, quantity: 3 }

Lexer  → [IDENT(price), STAR, IDENT(quantity)]
Parser → Binary(Variable("price"), MUL, Variable("quantity"))
eval() → 99.99 * 3 = 299.97
```

---

## Три способа задания значений

```json
// 1. Static — фиксированное
{ "text": "Привет" }

// 2. Expression — вычисляемое
{ "text": "@{ \"Цена: $\" + price }" }

// 3. Conditional — условное
{
  "text": {
    "if": "@{ isPremium }",
    "then": "Премиум",
    "else": "Бесплатный"
  }
}
```

---

## Реактивность

```kotlin
class BduiState {
    private val _variables = mutableStateMapOf<String, Value>()

    fun setVariable(name: String, value: Value) {
        _variables[name] = value  // → автоматическая рекомпозиция
    }
}
```

Кнопка меняет переменную → UI обновляется автоматически.

---

## Компоненты

| Тип                       | Описание               |
| ------------------------- | ---------------------- |
| `column`, `row`           | Контейнеры             |
| `text`                    | Текст                  |
| `button`                  | Кнопка с действиями    |
| `image`                   | Изображение по URL     |
| `lazy_column`, `lazy_row` | Ленивые списки         |
| `animated_box`            | Контейнер с анимациями |

---

## Файлы проекта

### Core (6 файлов)

| Файл                  | Назначение                               |
| --------------------- | ---------------------------------------- |
| `Value.kt`            | Типы: `Bool`, `Num`, `Str`, `Obj`, `Arr` |
| `ExpressionParser.kt` | Lexer + Parser                           |
| `ExprAst.kt`          | AST + `eval()` + функции                 |
| `DynamicValue.kt`     | Static / Expression / Conditional        |
| `DynamicEval.kt`      | Вычисление DynamicValue                  |
| `JsonModel.kt`        | Модели `BduiDocument`, `Node`            |

### Compose (4 файла)

| Файл                | Назначение            |
| ------------------- | --------------------- |
| `BduiState.kt`      | Реактивное состояние  |
| `RenderContext.kt`  | Контекст + действия   |
| `BduiAnimations.kt` | Конфигурация анимаций |
| `BduiRenderer.kt`   | Рендерер компонентов  |

---

## Поток данных

```
1. JSON → парсинг в BduiDocument
2. Инициализация BduiState из variables
3. Рендеринг дерева Node → Compose UI
4. Действие пользователя → изменение State → рекомпозиция (п.3)
```
