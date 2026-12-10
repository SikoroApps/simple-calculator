package com.sikoro.simplecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.material3.Switch
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalculatorApp() }
    }
}

private val DarkBackground = Color(0xFF101318)
private val DarkSurface = Color(0xFF202630)
private val Accent = Color(0xFF8AB4F8)
private val Operator = Color(0xFF303B4A)

@Composable
fun CalculatorApp() {
    val context = LocalContext.current
    val systemDarkMode = androidx.compose.foundation.isSystemInDarkTheme()
    var darkMode by remember {
        mutableStateOf(context.getSharedPreferences("calculator_settings", 0)
            .getBoolean("dark_mode", systemDarkMode))
    }
    val colors = if (darkMode) darkColorScheme(
        background = DarkBackground, surface = DarkSurface, onSurface = Color(0xFFF2F4F8),
        onBackground = Color(0xFFF2F4F8), primary = Accent
    ) else lightColorScheme(
        background = Color(0xFFF5F7FC), surface = Color.White,
        onSurface = Color(0xFF18202B), onBackground = Color(0xFF18202B),
        primary = Color(0xFF245DB5)
    )
    MaterialTheme(colorScheme = colors) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            CalculatorScreen(darkMode = darkMode, onDarkModeChange = { enabled ->
                darkMode = enabled
                context.getSharedPreferences("calculator_settings", 0)
                    .edit().putBoolean("dark_mode", enabled).apply()
            })
        }
    }
}

@Composable
private fun CalculatorScreen(darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf<String?>(null) }
    var justEvaluated by remember { mutableStateOf(false) }

    fun press(key: String) {
        error = null
        when (key) {
            "AC" -> { expression = ""; result = "0"; justEvaluated = false }
            "⌫" -> {
                if (expression.isNotEmpty()) expression = expression.dropLast(1)
                justEvaluated = false
            }
            "=" -> {
                if (expression.isNotBlank()) {
                    try {
                        result = CalculatorEngine.evaluate(expression)
                        expression = result
                        justEvaluated = true
                    } catch (e: Exception) {
                        error = e.message ?: "Invalid expression"
                    }
                }
            }
            "+/−" -> {
                if (result != "0" && justEvaluated) {
                    expression = if (result.startsWith("-")) result.drop(1) else "-$result"
                    result = expression
                } else if (expression.isNotEmpty()) {
                    expression = if (expression.startsWith("-")) expression.drop(1) else "-($expression)"
                }
                justEvaluated = false
            }
            else -> {
                if (justEvaluated && (key.firstOrNull()?.isDigit() == true || key == ".")) {
                    expression = ""
                }
                val last = expression.lastOrNull()
                val isOperator = key in listOf("+", "−", "×", "÷")
                expression = when {
                    key == "." && (expression.substringAfterLast("+").substringAfterLast("−").substringAfterLast("×").substringAfterLast("÷").substringAfterLast("(").contains('.')) -> expression
                    isOperator && expression.isEmpty() && key != "−" -> expression
                    isOperator && last in listOf('+', '−', '×', '÷') -> expression.dropLast(1) + key
                    else -> expression + key
                }
                justEvaluated = false
            }
        }
    }

    val rows = listOf(
        listOf("AC", "+/−", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("⌫", "0", ".", "=")
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("SIMPLE", color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("CALCULATOR", color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (darkMode) "Dark" else "Light", color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 13.sp)
                Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = expression.ifEmpty { "0" },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
            fontSize = 27.sp, textAlign = TextAlign.End, maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = error ?: result,
            modifier = Modifier.fillMaxWidth(),
            color = if (error != null) Color(0xFFE57373) else MaterialTheme.colorScheme.onBackground,
            fontSize = if (error != null) 22.sp else 48.sp,
            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(12.dp))
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { key ->
                    val isEquals = key == "="
                    val isOperator = key in listOf("÷", "×", "−", "+", "%")
                    KeyButton(
                        label = key,
                        modifier = Modifier.weight(1f).height(68.dp),
                        background = when {
                            isEquals -> MaterialTheme.colorScheme.primary
                            isOperator -> if (darkMode) Operator else Color(0xFFE5ECF7)
                            key == "AC" -> Color(0xFF68434A)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        foreground = if (isEquals) Color.White else MaterialTheme.colorScheme.onSurface,
                        onClick = { press(key) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyButton(
    label: String,
    modifier: Modifier,
    background: Color,
    foreground: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier.background(background, RoundedCornerShape(22.dp)).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = foreground, fontSize = 24.sp, fontWeight = FontWeight.Medium)
    }
}
