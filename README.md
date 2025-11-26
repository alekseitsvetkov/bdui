# BDUI Prototype (Kotlin + Compose)

Этот репозиторий содержит:

- минимальное ядро BDUI (`com.example.bdui.core`):
  - JSON-модели (`BduiDocument`, `Node`)
  - движок выражений (`ExpressionParser`, AST, `EvalContext`)
  - `DynamicValue<T>` (static / expression / if-then-else)
- слой рендера для Compose (`com.example.bdui.compose`):
  - `@Composable fun Bdui(document: BduiDocument)`
  - поддержка типов: `column`, `row`, `text`, `button`
- пример экрана `SampleBduiScreen`, который рендерит документ из JSON-строки.

## Как использовать

1. Скопируй папку `src/main/kotlin/com/example/bdui` в свой Kotlin/Compose проект.
2. Добавь зависимости (пример для Gradle):

```kotlin
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    // Для Compose (вариант зависит от того, используешь ли ты Android или Compose Multiplatform)
    implementation("androidx.compose.runtime:runtime:1.7.0")
    implementation("androidx.compose.foundation:foundation:1.7.0")
    implementation("androidx.compose.material3:material3:1.3.0")
}
```

3. В нужном месте приложения вызови:

```kotlin
@Composable
fun MyScreen() {
    SampleBduiScreen()
}
```

или создай свой JSON и парси его через:

```kotlin
val document = BduiJson.parseDocument(jsonString)
Bdui(document)
```

## Ограничения прототипа

- Язык выражений минималистичный:
  - переменные: `isPremium`, `userName`
  - литералы: строки `"text"`, числа `123`, `true` / `false`
  - операторы: `!`, `&&`, `||`, `==`, `!=`, `+`
  - круглые скобки.
- Поддерживается только глобальный scope переменных (из `document.variables`).
- Анимации пока не реализованы (место под них можно добавить поверх текущего API).

Это рабочий скелет, который можно дальше развивать внутри одного репозитория.
