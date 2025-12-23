package com.example.guess

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView

class ResultActivity : AppCompatActivity() {

    private lateinit var adView: AdView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // Load the banner ad
        adView = findViewById(R.id.adViewResult)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        val correctAnswers = intent.getIntExtra("extra_correct_answers", 0)
        val wrongAnswers = intent.getIntExtra("extra_wrong_answers", 0)

        val scoreTextView = findViewById<TextView>(R.id.scoreTextView)
        val correctAnswersTextView = findViewById<TextView>(R.id.correctAnswersTextView)
        val wrongAnswersTextView = findViewById<TextView>(R.id.wrongAnswersTextView)
        val restartButton = findViewById<Button>(R.id.restartButton)

        scoreTextView.text = "Your Score: $correctAnswers"
        correctAnswersTextView.text = "Correct Answers: $correctAnswers"
        wrongAnswersTextView.text = "Wrong Answers: $wrongAnswers"

        restartButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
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
