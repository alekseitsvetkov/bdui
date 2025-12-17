# BDUI — Backend-Driven UI for Kotlin + Compose

Полнофункциональная библиотека для создания динамического UI, управляемого с сервера. Поддерживает реактивность, анимации, выражения, функции, кастомные компоненты, шаблонизацию и многое другое.

## 📁 Структура проекта

```
bdui/
├── core/           # Ядро BDUI (JVM модуль)
│   └── src/main/kotlin/com/example/bdui/core/
│       ├── Value.kt              # Runtime значения (Bool, Num, Str, Obj, Arr)
│       ├── ExprAst.kt            # AST + 40+ встроенных функций
│       ├── ExpressionParser.kt   # Lexer + Parser с поддержкой . и []
│       ├── DynamicValue.kt       # Static/Expression/Conditional + elseif
│       ├── DynamicEval.kt        # Движок вычислений
│       └── JsonModel.kt          # JSON модели + templates
├── compose/        # Compose рендерер (Android библиотека)
│   └── src/main/kotlin/com/example/bdui/compose/
│       ├── BduiRenderer.kt         # Composable рендерер + lazy списки
│       ├── BduiState.kt            # Реактивный state holder
│       ├── BduiAnimations.kt       # Конфигурация анимаций + infinite
│       ├── BduiComponentRegistry.kt # Регистрация кастомных компонентов
│       └── RenderContext.kt        # Контекст рендеринга + LayoutScope
├── demo-app/       # Демо приложение (Android)
│   └── src/main/kotlin/com/example/bdui/demo/
│       ├── MainActivity.kt       # 13 вкладок с демо
│       └── SampleJsons.kt        # Примеры JSON
└── gradle/
    └── libs.versions.toml        # Version catalog
```

## 🚀 Как запустить

### Требования

- Android Studio Hedgehog (2023.1.1) или новее
- JDK 17+
- Android SDK 35

### Шаги

```bash
# Клонировать и собрать
./gradlew :demo-app:installDebug
```

## ✨ Возможности

### ✅ Реализовано

| Фича                     | Описание                                    |
| ------------------------ | ------------------------------------------- |
| **JSON → UI**            | Парсинг JSON в модели и рендеринг в Compose |
| **Expression Engine**    | Полноценный вычислитель с 20+ операторами   |
| **40+ функций**          | Строки, математика, форматирование, утилиты |
| **Реактивность**         | Автообновление UI при изменении переменных  |
| **Условные значения**    | `if/then/elseif/else` цепочки               |
| **Тернарный оператор**   | `condition ? then : else` в выражениях      |
| **Scoped переменные**    | Иерархические области видимости             |
| **Анимации**             | Цвет, размер, прозрачность, visibility      |
| **Бесконечные анимации** | Пульсация, дыхание и другие циклы           |
| **Lazy списки**          | `lazy_column`, `lazy_row` с data binding    |
| **Реактивные списки**    | Добавление/удаление элементов в runtime     |
| **Объекты и массивы**    | Доступ через `.field` и `[index]`           |
| **Кастомные компоненты** | Регистрация внешних компонентов без форков  |
| **Шаблонизация**         | Переиспользуемые блоки JSON                 |
| **Scoped Modifiers**     | `align`, `weight` внутри Box/Row/Column     |
| **Input компоненты**     | `text_field`, `checkbox`, `switch`          |

### 🧩 Поддерживаемые компоненты

| Компонент      | Описание                         |
| -------------- | -------------------------------- |
| `column`       | Вертикальный layout              |
| `row`          | Горизонтальный layout            |
| `box`          | Box layout с выравниванием       |
| `lazy_column`  | Ленивый вертикальный список      |
| `lazy_row`     | Ленивый горизонтальный список    |
| `text`         | Текст с анимациями               |
| `button`       | Кнопка с actions                 |
| `image`        | Изображение из URL               |
| `spacer`       | Пустое пространство              |
| `animated_box` | Box с полной поддержкой анимаций |
| `template`     | Вызов переиспользуемого шаблона  |
| `text_field`   | Поле ввода текста                |
| `checkbox`     | Чекбокс с меткой                 |
| `switch`       | Переключатель с меткой           |

---

## 🔌 Кастомные компоненты

Расширяйте палитру компонентов без модификации библиотеки:

```kotlin
val registry = BduiComponentRegistry.create {
    register("rating_stars") { node, ctx ->
        val rating = node.props["rating"]?.toDynamicInt()
            ?.evaluate(ctx.engine, ctx.evalContext) { it.asNumber().toInt() } ?: 0

        Row {
            repeat(5) { index ->
                Text(if (index < rating) "★" else "☆")
            }
        }
    }

    register("avatar") { node, ctx ->
        // Ваш Composable код
    }
}

Bdui(
    state = state,
    componentRegistry = registry,
    onAction = { ... }
)
```

```json
{
  "type": "rating_stars",
  "props": { "rating": "@{ userRating }", "maxStars": 5 }
}
```

---

## 📋 Шаблонизация

Определяйте переиспользуемые блоки JSON:

```json
{
  "templates": {
    "UserCard": {
      "type": "row",
      "props": { "padding": 12, "spacing": 8 },
      "children": [
        {
          "type": "text",
          "props": { "text": "@{ name }", "fontWeight": "bold" }
        },
        {
          "type": "text",
          "props": { "text": "@{ role }", "textColor": "#888" }
        }
      ]
    }
  },
  "root": {
    "type": "column",
    "children": [
      {
        "type": "template",
        "props": { "ref": "UserCard", "name": "Иван", "role": "Разработчик" }
      },
      {
        "type": "template",
        "props": { "ref": "UserCard", "name": "Анна", "role": "Дизайнер" }
      }
    ]
  }
}
```

---

## 🎯 Scoped Modifiers

Модификаторы, работающие внутри определённых контейнеров:

### Box + align

```json
{
  "type": "box",
  "props": { "height": 100 },
  "children": [
    { "type": "text", "props": { "text": "TopStart", "align": "topStart" } },
    { "type": "text", "props": { "text": "Center", "align": "center" } },
    { "type": "text", "props": { "text": "BottomEnd", "align": "bottomEnd" } }
  ]
}
```

### Row/Column + weight

```json
{
  "type": "row",
  "children": [
    { "type": "box", "props": { "weight": 1, "backgroundColor": "#FF0000" } },
    { "type": "box", "props": { "weight": 2, "backgroundColor": "#00FF00" } },
    { "type": "box", "props": { "weight": 1, "backgroundColor": "#0000FF" } }
  ]
}
```

| Контейнер  | Prop     | Значения                                         |
| ---------- | -------- | ------------------------------------------------ |
| **Box**    | `align`  | `center`, `topStart`, `topEnd`, `bottomStart`... |
| **Row**    | `align`  | `top`, `center`, `bottom`                        |
| **Row**    | `weight` | Float (пропорция)                                |
| **Column** | `align`  | `start`, `center`, `end`                         |
| **Column** | `weight` | Float (пропорция)                                |

---

## 📝 Input компоненты

Компоненты ввода с двусторонней привязкой к переменным:

### text_field — Текстовое поле

```json
{
  "type": "text_field",
  "props": {
    "value": "@{ userName }",
    "onValueChange": "userName",
    "label": "Имя пользователя",
    "placeholder": "Введите имя",
    "keyboardType": "text"
  }
}
```

| Prop           | Описание                                                   |
| -------------- | ---------------------------------------------------------- |
| `value`        | Текущее значение (выражение)                               |
| `onValueChange`| Имя переменной для обновления                              |
| `label`        | Метка поля                                                 |
| `placeholder`  | Текст-подсказка                                            |
| `enabled`      | Включено ли поле (по умолчанию `true`)                     |
| `singleLine`   | Однострочный режим (по умолчанию `true`)                   |
| `maxLines`     | Максимальное количество строк                              |
| `keyboardType` | `text`, `number`, `decimal`, `email`, `phone`, `password`  |

### checkbox — Чекбокс

```json
{
  "type": "checkbox",
  "props": {
    "checked": "@{ agreedToTerms }",
    "onCheckedChange": "agreedToTerms",
    "label": "Я принимаю условия"
  }
}
```

| Prop             | Описание                                  |
| ---------------- | ----------------------------------------- |
| `checked`        | Состояние (выражение)                     |
| `onCheckedChange`| Имя переменной для переключения           |
| `label`          | Текст метки                               |
| `enabled`        | Включён ли чекбокс                        |
| `checkedColor`   | Цвет в отмеченном состоянии               |

### switch — Переключатель

```json
{
  "type": "switch",
  "props": {
    "checked": "@{ darkMode }",
    "onCheckedChange": "darkMode",
    "label": "Тёмная тема"
  }
}
```

| Prop             | Описание                                  |
| ---------------- | ----------------------------------------- |
| `checked`        | Состояние (выражение)                     |
| `onCheckedChange`| Имя переменной для переключения           |
| `label`          | Текст метки                               |
| `enabled`        | Включён ли переключатель                  |
| `thumbColor`     | Цвет ползунка                             |
| `trackColor`     | Цвет дорожки                              |

### Пример формы

```json
{
  "type": "column",
  "props": { "spacing": 12 },
  "children": [
    {
      "type": "text_field",
      "props": {
        "value": "@{ email }",
        "onValueChange": "email",
        "label": "Email",
        "keyboardType": "email"
      }
    },
    {
      "type": "checkbox",
      "props": {
        "checked": "@{ agreedToTerms }",
        "onCheckedChange": "agreedToTerms",
        "label": "Принимаю условия"
      }
    },
    {
      "type": "button",
      "props": {
        "text": "Отправить",
        "enabled": "@{ agreedToTerms && len(email) > 0 }"
      }
    }
  ]
}
```

---

## 🔢 Expression Engine

### Операторы (по приоритету)

| Приоритет    | Операторы   | Описание                   |
| ------------ | ----------- | -------------------------- |
| 1 (низкий)   | `? :`       | Тернарный оператор         |
| 2            | `\|\|`      | Логическое ИЛИ             |
| 3            | `&&`        | Логическое И               |
| 4            | `== !=`     | Равенство                  |
| 5            | `< > <= >=` | Сравнение                  |
| 6            | `+ -`       | Сложение/вычитание         |
| 7            | `* / %`     | Умножение/деление          |
| 8            | `! -`       | Унарные НЕ и минус         |
| 9            | `.` `[]`    | Доступ к полям/индексам    |
| 10 (высокий) | `()`        | Группировка, вызов функций |

### Примеры выражений

```json
"@{ price * quantity - discount }"
"@{ age >= 18 && hasLicense }"
"@{ score >= 90 ? \"A\" : score >= 70 ? \"B\" : \"C\" }"
"@{ user.name }"
"@{ items[0].title }"
"@{ upper(userName) }"
"@{ formatNumber(price, 2) }"
```

---

## 🎬 Анимации

### Обычные анимации

```json
{
  "type": "animated_box",
  "props": {
    "width": "@{ isExpanded ? 200 : 100 }",
    "backgroundColor": "@{ isActive ? \"#4CAF50\" : \"#9E9E9E\" }"
  },
  "animations": {
    "width": { "duration": 300, "easing": "EASE_OUT" },
    "backgroundColor": { "duration": 500 }
  }
}
```

### Бесконечные анимации

```json
{
  "type": "animated_box",
  "props": { "backgroundColor": "#E91E63" },
  "animations": {
    "alpha": {
      "infinite": {
        "from": 0.3,
        "to": 1.0,
        "duration": 800,
        "repeatMode": "REVERSE"
      }
    }
  }
}
```

| Параметр     | Описание                | По умолчанию |
| ------------ | ----------------------- | ------------ |
| `from`       | Начальное значение      | 0            |
| `to`         | Конечное значение       | 1            |
| `duration`   | Длительность в мс       | 1000         |
| `repeatMode` | `REVERSE` или `RESTART` | REVERSE      |
| `easing`     | Тип сглаживания         | EASE_IN_OUT  |

---

## 📋 Lazy списки

### Data-driven списки

```json
{
  "type": "lazy_column",
  "props": {
    "items": "@{ users }",
    "spacing": 8,
    "maxHeight": 300
  },
  "children": [
    {
      "type": "text",
      "props": { "text": "@{ item.name } (index: @{ index })" }
    }
  ]
}
```

### Реактивные списки

```json
{
  "type": "button",
  "props": {
    "text": "+ Добавить",
    "addToList": "tasks",
    "addToListItem": { "id": "@{ nextId }", "title": "Новая задача" }
  }
}
```

| Action               | Описание                  |
| -------------------- | ------------------------- |
| `addToList`          | Добавить элемент в список |
| `removeFromList`     | Удалить по индексу        |
| `removeLastFromList` | Удалить последний         |
| `clearList`          | Очистить список           |

---

## 🔄 Реактивность

### BduiState

```kotlin
val state = rememberBduiState(document)

// Изменение переменных
state.toggleBoolean("isPremium")
state.setBoolean("isOn", true)
state.setString("userName", "Alex")
state.setNumber("counter", 42.0)

// Работа со списками
state.addToList("items", Value.Str("new item"))
state.removeFromList("items", 0)
state.clearList("items")
```

### Декларативные actions

```json
{
  "type": "button",
  "props": {
    "text": "Toggle",
    "toggleVariable": "isOn"
  }
}

{
  "type": "button",
  "props": {
    "text": "Set Value",
    "setVariable": "count",
    "setVariableValue": "@{ count + 1 }"
  }
}
```

---

## 📚 Встроенные функции

### 📝 Строковые

| Функция                     | Пример                     | Результат |
| --------------------------- | -------------------------- | --------- |
| `len(s)`                    | `len("Hello")`             | `5`       |
| `upper(s)`                  | `upper("hello")`           | `"HELLO"` |
| `lower(s)`                  | `lower("HELLO")`           | `"hello"` |
| `trim(s)`                   | `trim("  hi  ")`           | `"hi"`    |
| `contains(s, sub)`          | `contains("hello", "ell")` | `true`    |
| `substring(s, start, end?)` | `substring("hello", 0, 2)` | `"he"`    |
| `replace(s, old, new)`      | `replace("hi", "i", "ey")` | `"hey"`   |

### 🔢 Математические

| Функция                | Пример               | Результат |
| ---------------------- | -------------------- | --------- |
| `abs(n)`               | `abs(-42)`           | `42`      |
| `round(n)`             | `round(4.6)`         | `5`       |
| `floor(n)`             | `floor(4.9)`         | `4`       |
| `ceil(n)`              | `ceil(4.1)`          | `5`       |
| `min(...)`             | `min(5, 3, 8)`       | `3`       |
| `max(...)`             | `max(5, 3, 8)`       | `8`       |
| `clamp(val, min, max)` | `clamp(150, 0, 100)` | `100`     |

### 🎨 Форматирование

| Функция                 | Пример                      | Результат    |
| ----------------------- | --------------------------- | ------------ |
| `format(tpl, ...)`      | `format("Hi {0}!", "Alex")` | `"Hi Alex!"` |
| `formatNumber(n, dec?)` | `formatNumber(3.14159, 2)`  | `"3.14"`     |

---

## 📊 Демо-приложение

14 вкладок с примерами:

1. **Основное** — базовые компоненты
2. **Выражения** — математика и сравнения
3. **Условия** — if/elseif/else
4. **Реактивность** — интерактивные actions
5. **Области** — scoped переменные
6. **Анимации** — обычные и бесконечные
7. **Функции** — встроенные функции
8. **Списки** — lazy списки с data binding
9. **Реакт.списки** — добавление/удаление элементов
10. **Картинки** — загрузка изображений из сети
11. **Кастомные** — внешние компоненты
12. **Шаблоны** — переиспользуемые блоки
13. **Модификаторы** — align и weight
14. **Input** — text_field, checkbox, switch

---

## 🔧 Использование

```kotlin
// 1. Парсинг JSON
val document = BduiJson.parseDocument(jsonString)

// 2. Создание реестра кастомных компонентов (опционально)
val registry = BduiComponentRegistry.create {
    register("my_component") { node, ctx -> /* ... */ }
}

// 3. Рендеринг
@Composable
fun MyScreen() {
    val state = rememberBduiState(document)

    Bdui(
        state = state,
        componentRegistry = registry,
        onAction = { action ->
            when (action) {
                is BduiAction.Click -> handleClick(action.actionId)
                else -> { /* handled internally */ }
            }
        }
    )
}
```

---

## 📄 Лицензия

MIT
