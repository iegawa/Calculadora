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
        enableEdgeToEdge()
        setContent {
            CalculadoraTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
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
    // TO DO
    // Definir estado que armazena a expressão matemática atual (ex: "5+2*3")
    // Definir estado que armazena o resultado do cálculo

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

        // TO DO:
        // --- Layout do Teclado ---
        // Lista de listas representando as linhas e colunas de botões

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
