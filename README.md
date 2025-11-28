# BDUI — Backend-Driven UI for Kotlin + Compose

Полнофункциональная библиотека для создания динамического UI, управляемого с сервера. Поддерживает реактивность, анимации, выражения, функции и многое другое.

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
│       └── JsonModel.kt          # JSON модели с scoped переменными
├── compose/        # Compose рендерер (Android библиотека)
│   └── src/main/kotlin/com/example/bdui/compose/
│       ├── BduiRenderer.kt       # Composable рендерер + lazy списки
│       ├── BduiState.kt          # Реактивный state holder
│       ├── BduiAnimations.kt     # Конфигурация анимаций
│       └── RenderContext.kt      # Контекст рендеринга
├── demo-app/       # Демо приложение (Android)
│   └── src/main/kotlin/com/example/bdui/demo/
│       ├── MainActivity.kt       # 8 вкладок с демо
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

| Фича                   | Описание                                    |
| ---------------------- | ------------------------------------------- |
| **JSON → UI**          | Парсинг JSON в модели и рендеринг в Compose |
| **Expression Engine**  | Полноценный вычислитель с 20+ операторами   |
| **40+ функций**        | Строки, математика, форматирование, утилиты |
| **Реактивность**       | Автообновление UI при изменении переменных  |
| **Условные значения**  | `if/then/elseif/else` цепочки               |
| **Тернарный оператор** | `condition ? then : else` в выражениях      |
| **Scoped переменные**  | Иерархические области видимости             |
| **Анимации**           | Цвет, размер, прозрачность, visibility      |
| **Lazy списки**        | `lazy_column`, `lazy_row` с data binding    |
| **Объекты и массивы**  | Доступ через `.field` и `[index]`           |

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
// Арифметика
"@{ price * quantity - discount }"

// Сравнения
"@{ age >= 18 && hasLicense }"

// Тернарный
"@{ score >= 90 ? \"A\" : score >= 70 ? \"B\" : \"C\" }"

// Доступ к объектам
"@{ user.name }"
"@{ items[0].title }"

// Функции
"@{ upper(userName) }"
"@{ formatNumber(price, 2) }"
```

---

## 📚 Встроенные функции

### 📝 Строковые

| Функция                     | Пример                      | Результат  |
| --------------------------- | --------------------------- | ---------- |
| `len(s)`                    | `len("Hello")`              | `5`        |
| `upper(s)`                  | `upper("hello")`            | `"HELLO"`  |
| `lower(s)`                  | `lower("HELLO")`            | `"hello"`  |
| `trim(s)`                   | `trim("  hi  ")`            | `"hi"`     |
| `contains(s, sub)`          | `contains("hello", "ell")`  | `true`     |
| `startsWith(s, prefix)`     | `startsWith("hello", "he")` | `true`     |
| `endsWith(s, suffix)`       | `endsWith("hello", "lo")`   | `true`     |
| `substring(s, start, end?)` | `substring("hello", 0, 2)`  | `"he"`     |
| `replace(s, old, new)`      | `replace("hi", "i", "ey")`  | `"hey"`    |
| `indexOf(s, sub)`           | `indexOf("hello", "l")`     | `2`        |
| `concat(...)`               | `concat("a", "b")`          | `"ab"`     |
| `repeat(s, n)`              | `repeat("ab", 3)`           | `"ababab"` |
| `padStart(s, len, char?)`   | `padStart("5", 3, "0")`     | `"005"`    |
| `padEnd(s, len, char?)`     | `padEnd("5", 3, "0")`       | `"500"`    |

### 🔢 Математические

| Функция                | Пример               | Результат  |
| ---------------------- | -------------------- | ---------- |
| `abs(n)`               | `abs(-42)`           | `42`       |
| `round(n)`             | `round(4.6)`         | `5`        |
| `floor(n)`             | `floor(4.9)`         | `4`        |
| `ceil(n)`              | `ceil(4.1)`          | `5`        |
| `min(...)`             | `min(5, 3, 8)`       | `3`        |
| `max(...)`             | `max(5, 3, 8)`       | `8`        |
| `sqrt(n)`              | `sqrt(16)`           | `4`        |
| `pow(base, exp)`       | `pow(2, 8)`          | `256`      |
| `clamp(val, min, max)` | `clamp(150, 0, 100)` | `100`      |
| `sin`, `cos`, `tan`    | Тригонометрия        | —          |
| `log`, `log10`, `exp`  | Логарифмы            | —          |
| `random()`             | `random()`           | `0.0..1.0` |

### 🎨 Форматирование

| Функция                 | Пример                      | Результат    |
| ----------------------- | --------------------------- | ------------ |
| `format(tpl, ...)`      | `format("Hi {0}!", "Alex")` | `"Hi Alex!"` |
| `formatNumber(n, dec?)` | `formatNumber(3.14159, 2)`  | `"3.14"`     |
| `toString(v)`           | `toString(42)`              | `"42"`       |
| `toNumber(v)`           | `toNumber("42")`            | `42`         |

### 🛠️ Утилиты

| Функция                  | Пример                      | Результат |
| ------------------------ | --------------------------- | --------- |
| `if(cond, then, else)`   | `if(x > 5, "big", "small")` | условно   |
| `default(val, fallback)` | `default("", "N/A")`        | `"N/A"`   |
| `isNull(v)`              | `isNull("")`                | `true`    |

---

## 🎬 Анимации

### Конфигурация

```json
{
  "type": "animated_box",
  "props": {
    "width": "@{ isExpanded ? 200 : 100 }",
    "backgroundColor": "@{ isActive ? \"#4CAF50\" : \"#9E9E9E\" }",
    "visible": "@{ showContent }"
  },
  "animations": {
    "width": { "duration": 300, "easing": "EASE_OUT" },
    "backgroundColor": { "duration": 500 },
    "visible": { "enter": "FADE_IN", "exit": "FADE_OUT", "duration": 300 }
  }
}
```

### Анимируемые свойства

| Свойство          | Тип        | Описание               |
| ----------------- | ---------- | ---------------------- |
| `width`, `height` | Dp         | Размеры                |
| `padding`         | Dp         | Отступы                |
| `backgroundColor` | Color      | Цвет фона              |
| `textColor`       | Color      | Цвет текста            |
| `alpha`           | Float      | Прозрачность           |
| `visible`         | Visibility | Появление/исчезновение |

### Типы easing

`LINEAR`, `EASE_IN`, `EASE_OUT`, `EASE_IN_OUT`, `SPRING`

### Типы visibility анимаций

| Enter                   | Exit                     |
| ----------------------- | ------------------------ |
| `FADE_IN`               | `FADE_OUT`               |
| `SLIDE_IN_VERTICALLY`   | `SLIDE_OUT_VERTICALLY`   |
| `SLIDE_IN_HORIZONTALLY` | `SLIDE_OUT_HORIZONTALLY` |
| `SCALE_IN`              | `SCALE_OUT`              |
| `EXPAND_VERTICALLY`     | `SHRINK_VERTICALLY`      |
| `EXPAND_HORIZONTALLY`   | `SHRINK_HORIZONTALLY`    |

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
      "props": {
        "text": "@{ item.name } (index: @{ index })"
      }
    }
  ]
}
```

### Свойства lazy списков

| Свойство          | Тип              | Описание                               |
| ----------------- | ---------------- | -------------------------------------- |
| `items`           | Array/Expression | Массив данных для итерации             |
| `spacing`         | Int              | Отступ между элементами                |
| `height`          | Int              | Фиксированная высота                   |
| `maxHeight`       | Int              | Максимальная высота (по умолчанию 300) |
| `padding`         | Int              | Внутренний отступ                      |
| `backgroundColor` | Color            | Цвет фона                              |

### Переменные в шаблоне

| Переменная | Описание                              |
| ---------- | ------------------------------------- |
| `item`     | Текущий элемент (объект или значение) |
| `index`    | Индекс элемента (начиная с 0)         |

### Доступ к полям объекта

```json
"@{ item.name }"
"@{ item.price }"
"@{ item.active ? \"✅\" : \"❌\" }"
```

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
    "setVariableValue": 10
  }
}
```

---

## 🌳 Scoped переменные

```json
{
  "variables": { "color": "red" },
  "root": {
    "type": "column",
    "children": [
      {
        "type": "column",
        "variables": { "color": "blue" },
        "children": [
          {
            "type": "text",
            "props": { "text": "@{ color }" }
          }
        ]
      },
      {
        "type": "text",
        "props": { "text": "@{ color }" }
      }
    ]
  }
}
```

Результат: первый текст — `"blue"`, второй — `"red"`.

---

## 📝 Условные значения

### if/then/else

```json
{
  "text": {
    "if": "@{ isPremium }",
    "then": "VIP ⭐",
    "else": "Guest"
  }
}
```

### elseif цепочки

```json
{
  "text": {
    "if": "@{ role == \"admin\" }",
    "then": "👑 Admin",
    "elseif": [{ "if": "@{ role == \"mod\" }", "then": "🛡️ Moderator" }],
    "else": "👤 User"
  }
}
```

---

## 🔧 Использование

```kotlin
// 1. Парсинг JSON
val document = BduiJson.parseDocument(jsonString)

// 2. Рендеринг с реактивностью
@Composable
fun MyScreen() {
    val state = rememberBduiState(document)

    Bdui(
        state = state,
        onAction = { action ->
            when (action) {
                is BduiAction.Click -> handleClick(action.actionId)
                is BduiAction.ToggleVariable -> { /* handled internally */ }
                is BduiAction.SetVariable -> { /* handled internally */ }
            }
        }
    )
}
```

---

## 🖼️ Image компонент

### Базовое использование

```json
{
  "type": "image",
  "props": {
    "src": "https://example.com/photo.jpg",
    "width": 200,
    "height": 150,
    "contentScale": "crop",
    "cornerRadius": 12
  }
}
```

### Свойства

| Свойство             | Тип     | Описание                                                                                  |
| -------------------- | ------- | ----------------------------------------------------------------------------------------- |
| `src`                | String  | URL изображения (поддерживает выражения)                                                  |
| `width`              | Int     | Ширина в dp                                                                               |
| `height`             | Int     | Высота в dp                                                                               |
| `contentScale`       | String  | Масштабирование: `crop`, `fit`, `fillBounds`, `fillWidth`, `fillHeight`, `inside`, `none` |
| `cornerRadius`       | Int     | Радиус скругления углов в dp                                                              |
| `alpha`              | Float   | Прозрачность 0.0-1.0                                                                      |
| `visible`            | Boolean | Видимость                                                                                 |
| `placeholder`        | String  | Текст при загрузке                                                                        |
| `contentDescription` | String  | Описание для accessibility                                                                |

### Динамические изображения

```json
{
  "type": "image",
  "props": {
    "src": "@{ \"https://api.example.com/images/\" + item.id }",
    "visible": "@{ showImages }",
    "alpha": "@{ imageOpacity }"
  },
  "animations": {
    "alpha": { "duration": 300 }
  }
}
```

### В галерее (LazyRow)

```json
{
  "type": "lazy_row",
  "props": {
    "items": "@{ photos }",
    "spacing": 8
  },
  "children": [
    {
      "type": "image",
      "props": {
        "src": "@{ item.url }",
        "width": 120,
        "height": 90,
        "contentScale": "crop",
        "cornerRadius": 8
      }
    }
  ]
}
```

---

## 📊 Демо-приложение

9 вкладок с примерами:

1. **Basic** — базовые компоненты
2. **Expressions** — математика и сравнения
3. **Conditional** — if/elseif/else
4. **Interactive** — реактивность и actions
5. **Scoped** — области видимости переменных
6. **Animated** — анимации
7. **Functions** — встроенные функции
8. **Lists** — lazy списки с data binding
9. **Images** — загрузка изображений из сети

---

## 📄 Лицензия

MIT
