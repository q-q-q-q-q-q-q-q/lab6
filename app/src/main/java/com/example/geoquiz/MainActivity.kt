package com.example.geoquiz

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.geoquiz.ui.theme.GeoQuizTheme

// Цвета оформления
private val BackgroundGray = Color(0xFFE0E0E0)
private val PurpleDark = Color(0xFF3D04C3)
private val PurpleBright = Color(0xFF6B04FF)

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
    ) {
        // Заголовок с градиентом
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to PurpleDark,
                            0.45f to PurpleBright,
                            1.0f to PurpleBright
                        )
                    )
                )
                .statusBarsPadding()
                .padding(vertical = 20.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Text(
                text = "GeoQuiz",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(textAlign = TextAlign.Left)
            )
        }

        // Тело: вопрос и кнопки
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = currentQuestion.text,
                color = Color.Black,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Кнопки True/False скрываются после ответа на текущий вопрос
            if (!answered) {
                Row(horizontalArrangement = Arrangement.spacedBy(86.dp)) {
                    QuizButton("True") { checkAnswer(true) }
                    QuizButton("False") { checkAnswer(false) }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Кнопка Next: блокируется и скрывается после ответа на последний вопрос
            if (!(answered && isLastQuestion)) {
                QuizButton("Next") {
                    if (!isLastQuestion) {
                        currentIndex++
                        answered = false
                    }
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

@Composable
fun QuizButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PurpleBright,
            contentColor = Color.White
        )
    ) {
        Text(
            text = text,
            fontSize = 18.sp
        )
    }
}
