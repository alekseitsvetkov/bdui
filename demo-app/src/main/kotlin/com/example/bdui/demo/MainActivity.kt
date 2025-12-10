package com.example.bdui.demo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bdui.compose.Bdui
import com.example.bdui.compose.BduiAction
import com.example.bdui.compose.BduiComponentRegistry
import com.example.bdui.compose.rememberBduiState
import com.example.bdui.core.BduiJson
import com.example.bdui.core.Value
import com.example.bdui.core.evaluate
import com.example.bdui.core.toDynamicInt
import com.example.bdui.core.toDynamicString
import com.example.bdui.demo.ui.theme.BduiDemoTheme
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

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
    val tabs = listOf("Основное", "Выражения", "Условия", "Реактивность", "Области", "Анимации", "Функции", "Списки", "Реакт.списки", "Картинки", "Кастомные", "Шаблоны", "Модификаторы")
    
    // Реестр кастомных компонентов
    val componentRegistry = remember {
        BduiComponentRegistry.create {
            // Компонент рейтинга
            register("rating_stars") { node, ctx ->
                val ratingJson = node.props["rating"]
                val maxStarsJson = node.props["maxStars"]
                val colorJson = node.props["color"]
                
                val ratingDv = ratingJson?.toDynamicInt()
                val rating = ratingDv?.evaluate(ctx.engine, ctx.evalContext) { v: Value -> v.asNumber().toInt() } ?: 0
                val maxStars = maxStarsJson?.jsonPrimitive?.intOrNull ?: 5
                val starColor = colorJson?.jsonPrimitive?.content?.let { 
                    try { Color(android.graphics.Color.parseColor(it)) } catch (e: Exception) { Color(0xFFFFD700) }
                } ?: Color(0xFFFFD700)
                
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(maxStars) { index ->
                        Text(
                            text = if (index < rating) "★" else "☆",
                            fontSize = 24.sp,
                            color = starColor
                        )
                    }
                }
            }
            
            // Компонент аватара с инициалами
            register("avatar") { node, ctx ->
                val nameJson = node.props["name"]
                val sizeJson = node.props["size"]
                val colorJson = node.props["backgroundColor"]
                
                val nameDv = nameJson?.toDynamicString()
                val name = nameDv?.evaluate(ctx.engine, ctx.evalContext) { v: Value -> v.asString() } ?: "?"
                val size = sizeJson?.jsonPrimitive?.intOrNull ?: 48
                val bgColor = colorJson?.jsonPrimitive?.content?.let {
                    try { Color(android.graphics.Color.parseColor(it)) } catch (e: Exception) { Color(0xFF6200EE) }
                } ?: Color(0xFF6200EE)
                
                // Получаем инициалы (первые буквы слов)
                val initials = name.split(" ")
                    .take(2)
                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                    .joinToString("")
                    .ifEmpty { "?" }
                
                Box(
                    modifier = Modifier
                        .size(size.dp)
                        .clip(CircleShape)
                        .background(bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = Color.White,
                        fontSize = (size / 2.5).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            // Компонент разделителя
            register("divider") { node, _ ->
                val colorJson = node.props["color"]
                val thicknessJson = node.props["thickness"]
                
                val color = colorJson?.jsonPrimitive?.content?.let {
                    try { Color(android.graphics.Color.parseColor(it)) } catch (e: Exception) { Color(0xFFCCCCCC) }
                } ?: Color(0xFFCCCCCC)
                val thickness = thicknessJson?.jsonPrimitive?.intOrNull ?: 1
                
                HorizontalDivider(
                    thickness = thickness.dp,
                    color = color
                )
            }
            
            // Компонент бейджа
            register("badge") { node, ctx ->
                val textJson = node.props["text"]
                val colorJson = node.props["color"]
                val textColorJson = node.props["textColor"]
                
                val textDv = textJson?.toDynamicString()
                val text = textDv?.evaluate(ctx.engine, ctx.evalContext) { v: Value -> v.asString() } ?: ""
                val bgColor = colorJson?.jsonPrimitive?.content?.let {
                    try { Color(android.graphics.Color.parseColor(it)) } catch (e: Exception) { Color(0xFFE91E63) }
                } ?: Color(0xFFE91E63)
                val txtColor = textColorJson?.jsonPrimitive?.content?.let {
                    try { Color(android.graphics.Color.parseColor(it)) } catch (e: Exception) { Color.White }
                } ?: Color.White
                
                Box(
                    modifier = Modifier
                        .background(bgColor, shape = MaterialTheme.shapes.small)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = text,
                        color = txtColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
    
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
                    9 -> SampleJsons.IMAGES
                    10 -> SampleJsons.CUSTOM_COMPONENTS
                    11 -> SampleJsons.TEMPLATES
                    else -> SampleJsons.SCOPED_MODIFIERS
                }
                
                // Parse document and create reactive state
                val document = remember(json) { BduiJson.parseDocument(json) }
                val state = rememberBduiState(document)
                
                Bdui(
                    state = state,
                    modifier = Modifier.fillMaxWidth(),
                    componentRegistry = componentRegistry,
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
