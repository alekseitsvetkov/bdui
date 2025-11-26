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
 * Holds the mutable state for a BDUI document.
 * Variables can be updated at runtime and the UI will automatically recompose.
 */
@Stable
class BduiState(
    document: BduiDocument
) {
    val document: BduiDocument = document
    
    private val _variables: SnapshotStateMap<String, Value> = mutableStateMapOf()
    
    /**
     * Current variable values (observable).
     */
    val variables: Map<String, Value> get() = _variables
    
    init {
        // Initialize with document variables
        document.variables.forEach { (key, jsonElement) ->
            _variables[key] = jsonElementToValue(jsonElement)
        }
    }
    
    /**
     * Get a variable value.
     */
    fun getVariable(name: String): Value = _variables[name] ?: Value.Null
    
    /**
     * Set a variable value. This will trigger recomposition.
     */
    fun setVariable(name: String, value: Value) {
        _variables[name] = value
    }
    
    /**
     * Set a boolean variable.
     */
    fun setBoolean(name: String, value: Boolean) {
        _variables[name] = Value.Bool(value)
    }
    
    /**
     * Set a string variable.
     */
    fun setString(name: String, value: String) {
        _variables[name] = Value.Str(value)
    }
    
    /**
     * Set a number variable.
     */
    fun setNumber(name: String, value: Double) {
        _variables[name] = Value.Num(value)
    }
    
    /**
     * Toggle a boolean variable.
     */
    fun toggleBoolean(name: String) {
        val current = (_variables[name] as? Value.Bool)?.v ?: false
        _variables[name] = Value.Bool(!current)
    }
    
    /**
     * Increment a numeric variable.
     */
    fun incrementNumber(name: String, delta: Double = 1.0) {
        val current = (_variables[name] as? Value.Num)?.v ?: 0.0
        _variables[name] = Value.Num(current + delta)
    }
}

/**
 * Remember a BduiState for the given document.
 */
@Composable
fun rememberBduiState(document: BduiDocument): BduiState {
    return remember(document) { BduiState(document) }
}

