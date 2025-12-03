package com.example.bdui.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import com.example.bdui.core.BduiDocument
import com.example.bdui.core.Value
import com.example.bdui.core.jsonElementToValue

/**
 * Хранит изменяемое состояние для документа BDUI.
 * Переменные можно обновлять во время выполнения, и UI автоматически перекомпозируется.
 */
@Stable
class BduiState(
    document: BduiDocument
) {
    val document: BduiDocument = document
    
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
}

/**
 * Запомнить BduiState для данного документа.
 */
@Composable
fun rememberBduiState(document: BduiDocument): BduiState {
    return remember(document) { BduiState(document) }
}

