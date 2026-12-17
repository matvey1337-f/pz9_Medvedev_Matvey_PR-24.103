package com.example.pz9_medvedev_matvey_pr_24103

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pz9_medvedev_matvey_pr_24103.ui.theme.Pz9_Medvedev_Matvey_PR24103Theme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Pz9_Medvedev_Matvey_PR24103Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        CalculatorScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableDoubleStateOf(0.0) }
    var operation by remember { mutableStateOf("") }
    var isNewNumber by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    fun inputNumber(number: String) {
        errorMessage = ""
        if (isNewNumber) {
            display = if (number == ".") "0." else number
            isNewNumber = false
        } else {
            if (number == "." && display.contains(".")) return
            if (display.length > 12) return
            display += number
        }
    }

    fun selectOperation(op: String) {
        errorMessage = ""
        firstNumber = display.toDoubleOrNull() ?: 0.0
        operation = op
        isNewNumber = true
    }

    fun percent() {
        errorMessage = ""
        val value = display.toDoubleOrNull()
        if (value == null) {
            errorMessage = "Некорректное число"
            return
        }
        display = formatResult(value / 100.0)
        isNewNumber = true
    }

    fun calculate() {
        val secondNumber = display.toDoubleOrNull()
        if (secondNumber == null) {
            errorMessage = "Ошибка ввода"
            return
        }
        val result = when (operation) {
            "+" -> firstNumber + secondNumber
            "-" -> firstNumber - secondNumber
            "*" -> firstNumber * secondNumber
            "/" -> {
                if (secondNumber == 0.0) {
                    errorMessage = "Деление на ноль"
                    display = "Ошибка"
                    operation = ""
                    isNewNumber = true
                    return
                }
                firstNumber / secondNumber
            }
            else -> secondNumber
        }
        display = formatResult(result)
        operation = ""
        isNewNumber = true
    }

    fun clear() {
        display = "0"
        firstNumber = 0.0
        operation = ""
        isNewNumber = true
        errorMessage = ""
    }

    val rows = listOf(
        listOf("7", "8", "9", "/"),
        listOf("4", "5", "6", "*"),
        listOf("1", "2", "3", "-"),
        listOf("0", ".", "=", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Калькулятор",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.weight(1f))

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }

        Text(
            text = display,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            fontSize = 40.sp,
            textAlign = TextAlign.End,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { clear() },
                modifier = Modifier.weight(1f).height(60.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Text("C", fontSize = 24.sp)
            }
            Button(
                onClick = { percent() },
                modifier = Modifier.weight(1f).height(60.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("%", fontSize = 24.sp)
            }
        }

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    CalculatorButton(
                        text = symbol,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (symbol) {
                                "+", "-", "*", "/" -> selectOperation(symbol)
                                "=" -> calculate()
                                "." -> inputNumber(".")
                                else -> inputNumber(symbol)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isOperator = text in listOf("+", "-", "*", "/", "=")
    Button(
        onClick = onClick,
        modifier = modifier.height(65.dp),
        shape = RoundedCornerShape(12.dp),
        colors = if (isOperator) {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    ) {
        Text(text = text, fontSize = 24.sp)
    }
}

fun formatResult(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
    }
}