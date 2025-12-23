package com.example.guess

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView

class QuestionActivity : AppCompatActivity() {

    // Views
    private lateinit var questionCounter: TextView
    private lateinit var wrongAnswersCounter: TextView
    private lateinit var questionTextView: TextView
    private lateinit var optionsContainer: LinearLayout
    private lateinit var adView: AdView

    // Game State
    private lateinit var questions: List<Question>
    private var currentQuestionIndex = 0
    private var correctAnswers = 0
    private var wrongAnswers = 0

    private lateinit var interstitialAdManager: InterstitialAdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_question)

        interstitialAdManager = (application as MyApplication).interstitialAdManager

        // Load the banner ad
        adView = findViewById(R.id.adViewQuestion)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        initializeViews()
        setupGame()
        startGame()
    }

    private fun initializeViews() {
        questionCounter = findViewById(R.id.questionCounter)
        wrongAnswersCounter = findViewById(R.id.wrongAnswersCounter)
        questionTextView = findViewById(R.id.questionText)
        optionsContainer = findViewById(R.id.optionsContainer)
    }

    private fun setupGame() {
        val category = intent.getStringExtra("category")
        val difficulty = intent.getStringExtra("difficulty")

        val filePaths = getFilePathsFor(category, difficulty)
        questions = QuestionGenerator.getQuestionsFromFallbacks(this, filePaths).shuffled()

        if (questions.isEmpty()) {
            endGame(false)
            return
        }

        wrongAnswersCounter.visibility = View.VISIBLE
    }

    private fun getFilePathsFor(category: String?, difficulty: String?): List<String> {
        if (category == "Random") {
            return listOf("questions/allinone.json")
        }

        val categoryLower = category?.lowercase() ?: ""
        val easyPath = "questions/${categoryLower}.json"
        val normalPath = "normal/${categoryLower}Normal.json"
        val hardPath = "hard/${categoryLower}Hard.json"

        return when (difficulty) {
            "hard" -> listOf(hardPath, normalPath, easyPath)
            "normal" -> listOf(normalPath, easyPath)
            else -> listOf(easyPath)
        }
    }

    private fun startGame() {
        if (questions.isNotEmpty()) {
            loadNextQuestion()
        }
    }

    private fun loadNextQuestion() {
        if (currentQuestionIndex >= questions.size) {
            endGame(false)
            return
        }

        val question = questions[currentQuestionIndex]
        questionCounter.text = "Question ${currentQuestionIndex + 1}"
        questionTextView.text = question.text
        displayOptions(question.options, question.correctAnswer)
    }

    private fun displayOptions(options: List<String>, correctAnswer: String) {
        optionsContainer.removeAllViews()
        for (optionText in options) {
            val button = Button(this).apply {
                text = optionText
                textSize = 18f
                background = ContextCompat.getDrawable(this@QuestionActivity, R.drawable.option_background_bordered)
                setTextColor(Color.BLACK)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 24
                }
                setOnClickListener { handleAnswer(this, correctAnswer) }
            }
            optionsContainer.addView(button)
        }
    }

    private fun handleAnswer(selectedButton: Button, correctAnswer: String) {
        disableOptionButtons()

        if (selectedButton.text == correctAnswer) {
            handleCorrectAnswer(selectedButton)
        } else {
            handleIncorrectAnswer(selectedButton, correctAnswer)
        }

        if (wrongAnswers < 3) {
            Handler(Looper.getMainLooper()).postDelayed({
                currentQuestionIndex++
                loadNextQuestion()
            }, 500)
        } else {
            endGame(true)
        }
    }

    private fun disableOptionButtons() {
        for (i in 0 until optionsContainer.childCount) {
            optionsContainer.getChildAt(i).isEnabled = false
        }
    }

    private fun handleCorrectAnswer(selectedButton: Button) {
        correctAnswers++
        selectedButton.background = ContextCompat.getDrawable(this, R.drawable.option_background_correct)
        selectedButton.setTextColor(Color.WHITE)
    }

    private fun handleIncorrectAnswer(selectedButton: Button, correctAnswer: String) {
        wrongAnswers++
        wrongAnswersCounter.text = "Wrong: $wrongAnswers/3"
        selectedButton.background = ContextCompat.getDrawable(this, R.drawable.option_background_incorrect)
        selectedButton.setTextColor(Color.WHITE)

        highlightCorrectAnswer(correctAnswer)
    }

    private fun highlightCorrectAnswer(correctAnswer: String) {
        for (i in 0 until optionsContainer.childCount) {
            val button = optionsContainer.getChildAt(i) as Button
            if (button.text == correctAnswer) {
                button.background = ContextCompat.getDrawable(this, R.drawable.option_background_correct)
                button.setTextColor(Color.WHITE)
            }
        }
    }

    private fun endGame(triggeredByWrongAnswers: Boolean) {
        val delay = if (triggeredByWrongAnswers) 1000L else 0L
        Handler(Looper.getMainLooper()).postDelayed({
            interstitialAdManager.showAdIfAvailable(this) {
                val intent = Intent(this, ResultActivity::class.java)
                intent.putExtra("extra_correct_answers", correctAnswers)
                intent.putExtra("extra_wrong_answers", wrongAnswers)
                startActivity(intent)
                finish()
            }
        }, delay)
    }

    override fun onPause() {
        adView.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        adView.resume()
    }

    override fun onDestroy() {
        adView.destroy()
        super.onDestroy()
    }
}
