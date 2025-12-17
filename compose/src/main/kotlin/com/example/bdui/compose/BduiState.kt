package com.example.bdui.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import com.example.bdui.core.BduiDocument
import com.example.bdui.core.ExpressionEngine
import com.example.bdui.core.PreparedDocument
import com.example.bdui.core.Value
import com.example.bdui.core.jsonElementToValue
import com.example.bdui.core.prepare

/**
 * Хранит изменяемое состояние для документа BDUI.
 * Переменные можно обновлять во время выполнения, и UI автоматически перекомпозируется.
 * 
 * Документ подготавливается (препроцессинг) при создании состояния:
 * все выражения парсятся в AST один раз, что значительно ускоряет рендеринг.
 */
@Stable
class BduiState(
    document: BduiDocument,
    engine: ExpressionEngine
) {
    /** Исходный документ (для доступа к raw JSON если нужно) */
    val document: BduiDocument = document
    
    /** Подготовленный документ с предварительно распарсенными выражениями */
    val prepared: PreparedDocument = document.prepare(engine)
    
    private val _variables: SnapshotStateMap<String, Value> = mutableStateMapOf()
    
    /**
     * Текущие значения переменных (наблюдаемые).
     */
    val variables: Map<String, Value> get() = _variables
    
    init {
        // Инициализируем переменными документа
        document.variables.forEach { (key, jsonElement) ->
            _variables[key] = jsonElementToValue(jsonElement)
        }
    }
    
    /**
     * Получить значение переменной.
     */
    fun getVariable(name: String): Value = _variables[name] ?: Value.Null
    
    /**
     * Установить значение переменной. Это вызовет рекомпозицию.
     */
    fun setVariable(name: String, value: Value) {
        _variables[name] = value
    }
    
    /**
     * Установить булеву переменную.
     */
    fun setBoolean(name: String, value: Boolean) {
        _variables[name] = Value.Bool(value)
    }
    
    /**
     * Установить строковую переменную.
     */
    fun setString(name: String, value: String) {
        _variables[name] = Value.Str(value)
    }
    
    /**
     * Установить числовую переменную.
     */
    fun setNumber(name: String, value: Double) {
        _variables[name] = Value.Num(value)
    }
    
    /**
     * Переключить булеву переменную.
     */
    fun toggleBoolean(name: String) {
        val current = (_variables[name] as? Value.Bool)?.v ?: false
        _variables[name] = Value.Bool(!current)
    }
    
    /**
     * Увеличить числовую переменную.
     */
    fun incrementNumber(name: String, delta: Double = 1.0) {
        val current = (_variables[name] as? Value.Num)?.v ?: 0.0
        _variables[name] = Value.Num(current + delta)
    }
    
    // ========================================================================
    // Операции со списками
    // ========================================================================
    
    /**
     * Добавить элемент в конец списка.
     */
    fun addToList(listName: String, item: Value) {
        val current = _variables[listName]
        if (current is Value.Arr) {
            _variables[listName] = Value.Arr(current.items + item)
        } else {
            // Создаём новый список с одним элементом
            _variables[listName] = Value.Arr(listOf(item))
        }
    }
    
    /**
     * Удалить элемент из списка по индексу.
     */
    fun removeFromList(listName: String, index: Int) {
        val current = _variables[listName]
        if (current is Value.Arr && index >= 0 && index < current.items.size) {
            _variables[listName] = Value.Arr(current.items.toMutableList().apply { removeAt(index) })
        }
    }
    
    /**
     * Удалить последний элемент из списка.
     */
    fun removeLastFromList(listName: String) {
        val current = _variables[listName]
        if (current is Value.Arr && current.items.isNotEmpty()) {
            _variables[listName] = Value.Arr(current.items.dropLast(1))
        }
    }
    
    /**
     * Обновить элемент в списке по индексу.
     */
    fun updateListItem(listName: String, index: Int, newItem: Value) {
        val current = _variables[listName]
        if (current is Value.Arr && index >= 0 && index < current.items.size) {
            val newList = current.items.toMutableList()
            newList[index] = newItem
            _variables[listName] = Value.Arr(newList)
        }
    }
    
    /**
     * Обновить поле объекта в списке.
     */
    fun updateListItemField(listName: String, index: Int, fieldName: String, fieldValue: Value) {
        val current = _variables[listName]
        if (current is Value.Arr && index >= 0 && index < current.items.size) {
            val item = current.items[index]
            if (item is Value.Obj) {
                val newFields = item.fields.toMutableMap()
                newFields[fieldName] = fieldValue
                val newList = current.items.toMutableList()
                newList[index] = Value.Obj(newFields)
                _variables[listName] = Value.Arr(newList)
            }
        }
    }
    
    /**
     * Очистить список.
     */
    fun clearList(listName: String) {
        _variables[listName] = Value.Arr(emptyList())
    }
    
    /**
     * Получить размер списка.
     */
    fun getListSize(listName: String): Int {
        val current = _variables[listName]
        return if (current is Value.Arr) current.items.size else 0
    }
}

/**
 * Запомнить BduiState для данного документа.
 * 
 * @param document Документ BDUI
 * @param engine Движок выражений (если не указан, создаётся новый)
 */
@Composable
fun rememberBduiState(
    document: BduiDocument,
    engine: ExpressionEngine = remember { ExpressionEngine() }
): BduiState {
    return remember(document, engine) { BduiState(document, engine) }
}

