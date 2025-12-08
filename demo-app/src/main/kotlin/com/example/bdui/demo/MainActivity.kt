package com.example.bdui.demo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.bdui.compose.Bdui
import com.example.bdui.compose.BduiAction
import com.example.bdui.compose.rememberBduiState
import com.example.bdui.core.BduiJson
import com.example.bdui.demo.ui.theme.BduiDemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BduiDemoTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Основное", "Выражения", "Условия", "Реактивность", "Области", "Анимации", "Функции", "Списки", "Реакт.списки", "Картинки")
    
    Scaffold(
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                val json = when (selectedTab) {
                    0 -> SampleJsons.BASIC
                    1 -> SampleJsons.EXPRESSIONS
                    2 -> SampleJsons.CONDITIONAL
                    3 -> SampleJsons.INTERACTIVE
                    4 -> SampleJsons.SCOPED
                    5 -> SampleJsons.ANIMATED
                    6 -> SampleJsons.FUNCTIONS
                    7 -> SampleJsons.LISTS
                    8 -> SampleJsons.REACTIVE_LISTS
                    else -> SampleJsons.IMAGES
                }
                
                // Parse document and create reactive state
                val document = remember(json) { BduiJson.parseDocument(json) }
                val state = rememberBduiState(document)
                
                Bdui(
                    state = state,
                    modifier = Modifier.fillMaxWidth(),
                    onAction = { action ->
                        when (action) {
                            is BduiAction.Click -> {
                                // Handle specific actions
                                when (action.actionId) {
                                    "subscription" -> {
                                        // Toggle premium status
                                        state.toggleBoolean("isPremium")
                                        val newStatus = (state.getVariable("isPremium") as? com.example.bdui.core.Value.Bool)?.v ?: false
                                        Toast.makeText(
                                            context,
                                            if (newStatus) "Upgraded to Premium!" else "Downgraded to Free",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    else -> {
                                        Toast.makeText(
                                            context,
                                            "Clicked: ${action.actionId ?: action.nodeId ?: "unknown"}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                            is BduiAction.ToggleVariable -> {
                                Toast.makeText(
                                    context,
                                    "Toggled: ${action.name}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            is BduiAction.SetVariable -> {
                                Toast.makeText(
                                    context,
                                    "Set ${action.name} = ${action.value}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            is BduiAction.Custom -> {
                                Toast.makeText(
                                    context,
                                    "Custom action: ${action.type}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            is BduiAction.AddToList -> {
                                // Handled automatically
                            }
                            is BduiAction.RemoveFromList -> {
                                // Handled automatically
                            }
                            is BduiAction.RemoveLastFromList -> {
                                // Handled automatically
                            }
                            is BduiAction.ClearList -> {
                                // Handled automatically  
                            }
                            is BduiAction.UpdateListItemField -> {
                                // Handled automatically
                            }
                        }
                    }
                )
            }
        }
    }
}
