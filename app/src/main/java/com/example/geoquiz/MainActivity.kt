package com.example.geoquiz

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.geoquiz.ui.theme.GeoQuizTheme

// Вопрос: текст утверждения и правильный ответ
data class Question(
    val text: String,
    val answer: Boolean
)

// Банк вопросов
private val questionBank = listOf(
    Question("Canberra is the capital of Australia.", true),
    Question("The Pacific Ocean is larger than the Atlantic Ocean.", true),
    Question("The Suez Canal connects the Red Sea and the Indian Ocean.", false),
    Question("The source of the Nile River is in Egypt.", false),
    Question("The Amazon River is the longest river in the Americas.", true),
    Question("Lake Baikal is the world's oldest and deepest freshwater lake.", true)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GeoQuizTheme {
                GeoQuizScreen()
            }
        }
    }
}

@Composable
fun GeoQuizScreen() {
    // Индекс текущего вопроса
    var currentIndex by remember { mutableStateOf(0) }
    // Отвечен ли текущий вопрос
    var answered by remember { mutableStateOf(false) }
    // Количество правильных ответов
    var correctAnswers by remember { mutableStateOf(0) }
    // Показывать ли результат
    var showResult by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val currentQuestion = questionBank[currentIndex]
    // Текущий вопрос — последний?
    val isLastQuestion = currentIndex == questionBank.lastIndex

    // Проверка ответа
    fun checkAnswer(userAnswer: Boolean) {
        if (answered) return
        answered = true
        if (userAnswer == currentQuestion.answer) {
            correctAnswers++
            Toast.makeText(context, "Правильно", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Неправильно", Toast.LENGTH_SHORT).show()
        }
        // После ответа на последний вопрос показываем результат
        if (isLastQuestion) {
            showResult = true
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = currentQuestion.text,
                fontSize = 24.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Кнопки True/False скрываются после ответа на текущий вопрос
            if (!answered) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(onClick = { checkAnswer(true) }) { Text("True") }
                    Button(onClick = { checkAnswer(false) }) { Text("False") }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Кнопка Next: блокируется и скрывается после ответа на последний вопрос
            if (!(answered && isLastQuestion)) {
                Button(
                    onClick = {
                        if (!isLastQuestion) {
                            currentIndex++
                            answered = false
                        }
                    }
                ) {
                    Text("Next")
                }
            }
        }
    }

    // Результат на всплывающей панели после последнего вопроса
    if (showResult) {
        AlertDialog(
            onDismissRequest = { showResult = false },
            title = { Text("Результат") },
            text = { Text("Правильных ответов: $correctAnswers из ${questionBank.size}") },
            confirmButton = {
                TextButton(onClick = { showResult = false }) { Text("OK") }
            }
        )
    }
}
