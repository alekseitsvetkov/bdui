# BDUI Prototype (Kotlin + Compose)

Прототип библиотечного решения для Backend-Driven UI на Kotlin + Jetpack Compose.

## 📁 Структура проекта

```
bdui/
├── core/           # Ядро BDUI (JVM модуль)
│   └── src/main/kotlin/com/example/bdui/core/
│       ├── Value.kt              # Runtime значения
│       ├── ExprAst.kt            # AST для выражений
│       ├── ExpressionParser.kt   # Lexer + Parser
│       ├── DynamicValue.kt       # Static/Expression/Conditional
│       ├── DynamicEval.kt        # Движок вычислений
│       └── JsonModel.kt          # JSON модели
├── compose/        # Compose рендерер (Android библиотека)
│   └── src/main/kotlin/com/example/bdui/compose/
│       ├── BduiRenderer.kt       # Composable рендерер
│       └── RenderContext.kt      # Контекст рендеринга
├── demo-app/       # Демо приложение (Android)
│   └── src/main/kotlin/com/example/bdui/demo/
│       ├── MainActivity.kt       # Главный экран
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

1. Откройте проект в Android Studio
2. Дождитесь синхронизации Gradle
3. Запустите `demo-app` на эмуляторе или устройстве

```bash
./gradlew :demo-app:installDebug
```

## ✨ Возможности

### Реализовано

- ✅ Парсинг JSON в модели (`BduiDocument`, `Node`)
- ✅ Expression Engine (Lexer → Parser → AST → Eval)
- ✅ Динамические значения: `@{ expression }`
- ✅ Условные значения: `{ "if": ..., "then": ..., "else": ... }`
- ✅ Глобальные переменные
- ✅ Compose рендерер с базовыми компонентами

### Поддерживаемые компоненты

| Компонент | Описание              |
| --------- | --------------------- |
| `column`  | Вертикальный layout   |
| `row`     | Горизонтальный layout |
| `box`     | Box layout            |
| `text`    | Текст                 |
| `button`  | Кнопка                |
| `spacer`  | Пустое пространство   |

### Поддерживаемые операторы в выражениях

| Оператор | Описание                |
| -------- | ----------------------- |
| `!`      | Логическое НЕ           |
| `&&`     | Логическое И            |
| `\|\|`   | Логическое ИЛИ          |
| `==`     | Равенство               |
| `!=`     | Неравенство             |
| `+`      | Сложение / конкатенация |

## 📝 Пример JSON

```json
{
  "variables": {
    "userName": "Alex",
    "isPremium": true
  },
  "root": {
    "type": "column",
    "props": {
      "padding": 16,
      "spacing": 12
    },
    "children": [
      {
        "type": "text",
        "props": {
          "text": "@{ \"Hello, \" + userName + \"!\" }",
          "textSize": 20
        }
      },
      {
        "type": "text",
        "props": {
          "text": {
            "if": "@{ isPremium }",
            "then": "Premium Member ⭐",
            "else": "Free Account"
          }
        }
      },
      {
        "type": "button",
        "props": {
          "text": "Click me",
          "actionId": "my_action"
        }
      }
    ]
  }
}
```

## 🔧 Использование в своём проекте

```kotlin
// 1. Парсинг JSON
val document = BduiJson.parseDocument(jsonString)

// 2. Рендеринг
@Composable
fun MyScreen() {
    Bdui(
        document = document,
        onAction = { action ->
            when (action) {
                is BduiAction.Click -> handleClick(action.actionId)
                is BduiAction.Custom -> handleCustom(action)
            }
        }
    )
}
```

## 🚧 TODO (Roadmap)

- [ ] Вложенные переменные со scope
- [ ] Больше операторов (`-`, `*`, `/`, `>`, `<`, `>=`, `<=`)
- [ ] Тернарный оператор (`? :`)
- [ ] elseif цепочки
- [ ] Анимации
- [ ] Больше UI компонентов (Image, Input, List)
- [ ] Поддержка action handlers
- [ ] Юнит тесты для Expression Engine

## 📄 Лицензия

MIT
