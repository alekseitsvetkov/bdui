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
    val tabs = listOf("Basic", "Expressions", "Conditional")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BDUI Prototype") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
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
                    else -> SampleJsons.CONDITIONAL
                }
                
                val document = remember(json) { BduiJson.parseDocument(json) }
                
                Bdui(
                    document = document,
                    modifier = Modifier.fillMaxWidth(),
                    onAction = { action ->
                        when (action) {
                            is BduiAction.Click -> {
                                Toast.makeText(
                                    context,
                                    "Clicked: ${action.actionId ?: action.nodeId ?: "unknown"}",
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
                        }
                    }
                )
            }
        }
    }
}


