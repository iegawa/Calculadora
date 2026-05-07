package com.example.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.calculadora.ui.theme.CalculadoraTheme

/**
 * Atividade principal da Calculadora.
 * É o ponto de entrada do aplicativo.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Habilita o modo de tela cheia (estendendo o conteúdo sob as barras de sistema)
        enableEdgeToEdge()
        // Define o conteúdo da UI usando Jetpack Compose
        setContent {
            CalculadoraTheme {
                // Scaffold fornece uma estrutura básica de layout do Material Design
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Chama a tela principal da calculadora, aplicando o preenchimento das barras de sistema
                    CalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/**
 * Composable que define a estrutura da tela da calculadora.
 * Gerencia o estado da expressão digitada e do resultado.
 */
@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    // Estado que armazena a expressão matemática atual (ex: "5+2*3")
    var expression by remember { mutableStateOf("") }
    // Estado que armazena o resultado do cálculo
    var result by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // --- Área de Exibição (Visor) ---
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                // Exibe a expressão que está sendo digitada
                Text(
                    text = expression,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Exibe o resultado final do cálculo
                Text(
                    text = result,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Layout do Teclado ---
        // Lista de listas representando as linhas e colunas de botões
        val buttons = listOf(
            listOf("CE", "(", ")", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=", "")
        )

        // Itera sobre as linhas de botões
        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Itera sobre cada botão na linha
                row.forEach { label ->
                    if (label.isNotEmpty()) {
                        CalculatorButton(
                            label = label,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                when (label) {
                                    "CE" -> {
                                        // Limpa a expressão e o resultado
                                        expression = ""
                                        result = ""
                                    }
                                    "=" -> {
                                        // Tenta calcular o resultado da expressão
                                        if (expression.isNotEmpty()) {
                                            result = try {
                                                val res = evaluateExpression(expression)
                                                // Formata o resultado: remove .0 se for número inteiro
                                                if (res % 1.0 == 0.0) res.toLong().toString() else res.toString()
                                            } catch (e: Exception) {
                                                "Erro" // Caso a expressão seja inválida
                                            }
                                        }
                                    }
                                    else -> {
                                        // Adiciona o caractere digitado à expressão
                                        expression += label
                                    }
                                }
                            }
                        )
                    } else {
                        // Espaçador vazio para manter o alinhamento quando não há botão
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
 * Componente de botão customizado para a calculadora.
 * Define cores diferentes para números, operadores e o botão de igual.
 */
@Composable
fun CalculatorButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    // Verifica se o botão é um operador ou função especial para aplicar estilo diferente
    val isOperator = label in listOf("/", "*", "-", "+", "=", "(", ")", "CE")

    // Define a cor de fundo do botão com base na sua função
    val containerColor = if (label == "=") {
        MaterialTheme.colorScheme.primary
    } else if (isOperator) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    // Define a cor do texto do botão
    val contentColor = if (label == "=") {
        MaterialTheme.colorScheme.onPrimary
    } else if (isOperator) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Button(
        onClick = onClick,
        modifier = modifier.aspectRatio(1f), // Mantém o botão quadrado
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Lógica para avaliar a expressão matemática.
 * Utiliza um Analisador Sintático Recursivo para lidar com precedência de operadores e parênteses.
 */
fun evaluateExpression(expression: String): Double {
    return object : Any() {
        var pos = -1
        var ch = 0

        // Move para o próximo caractere na String
        fun nextChar() {
            ch = if (++pos < expression.length) expression[pos].code else -1
        }

        // Verifica se o caractere atual é o esperado e avança, ignorando espaços
        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        // Inicia o processo de análise
        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < expression.length) throw RuntimeException("Caractere inesperado: " + ch.toChar())
            return x
        }

        // Lida com Adição e Subtração
        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                if (eat('+'.code)) x += parseTerm()
                else if (eat('-'.code)) x -= parseTerm()
                else return x
            }
        }

        // Lida com Multiplicação e Divisão
        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                if (eat('*'.code)) x *= parseFactor()
                else if (eat('/'.code)) {
                    val divisor = parseFactor()
                    if (divisor == 0.0) throw ArithmeticException("Divisão por zero")
                    x /= divisor
                }
                else return x
            }
        }

        // Lida com números, parênteses e sinais de positivo/negativo
        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor() // Positivo unário
            if (eat('-'.code)) return -parseFactor() // Negativo unário

            val x: Double
            val startPos = pos
            if (eat('('.code)) { // Parênteses
                x = parseExpression()
                eat(')'.code)
            } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) { // Números
                while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                x = expression.substring(startPos, pos).toDouble()
            } else {
                throw RuntimeException("Caractere inesperado: " + ch.toChar())
            }

            return x
        }
    }.parse()
}

/**
 * Pré-visualização da interface no Android Studio.
 */
@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    CalculadoraTheme {
        CalculatorScreen()
    }
}
