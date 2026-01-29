package com.example.calculator20

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator20.ui.theme.Calculator20Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Calculator20Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorUI(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorUI(modifier: Modifier = Modifier) {
    var display by remember { mutableStateOf("") }

    val pastelPink = Color(0xFFFFE4E8)
    val darkPink = Color(0xFFE91E63)

    Box(
        modifier = modifier
            .background(pastelPink)
            .padding(16.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(200.dp))

            // Display
            Text(
                text = if (display.isEmpty()) "0" else display,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                fontSize = 34.sp,
                textAlign = TextAlign.End,
                fontWeight = FontWeight.Bold
            )

            // Buttons
            CalculatorRow(listOf("C", "%", "⌫", "÷"), display) { display = it }
            CalculatorRow(listOf("7", "8", "9", "×"), display) { display = it }
            CalculatorRow(listOf("4", "5", "6", "−"), display) { display = it }
            CalculatorRow(listOf("1", "2", "3", "+"), display) { display = it }
            CalculatorRow(listOf("00", "0", ".", "="), display, equalsColor = darkPink) { display = it }
        }
    }
}

@Composable
fun CalculatorRow(
    buttons: List<String>,
    display: String,
    equalsColor: Color = Color.White,
    onUpdate: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        buttons.forEach { label ->
            CalculatorButton(
                text = label,
                backgroundColor = if (label == "=") equalsColor else Color.White
            ) {
                when (label) {
                    "C" -> onUpdate("")
                    "⌫" -> onUpdate(display.dropLast(1))
                    "=" -> onUpdate(evaluateExpression(display))
                    else -> onUpdate(display + label)
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(80.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = if (backgroundColor == Color.White) Color.Black else Color.White
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun evaluateExpression(expr: String): String {
    return try {
        val expression = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("%", "*0.01") // optional percentage

        val result = eval(expression)
        if (result % 1 == 0.0) result.toInt().toString() else result.toString()
    } catch (e: Exception) {
        "Error"
    }
}

fun eval(expr: String): Double {
    val tokens = expr.split("(?<=[-+*/])|(?=[-+*/])".toRegex()).map { it.trim() }.filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return 0.0

    var result = tokens[0].toDouble()
    var i = 1
    while (i < tokens.size) {
        val op = tokens[i]
        val num = tokens[i + 1].toDouble()
        when (op) {
            "+" -> result += num
            "-" -> result -= num
            "*" -> result *= num
            "/" -> result /= num
        }
        i += 2
    }
    return result
}
