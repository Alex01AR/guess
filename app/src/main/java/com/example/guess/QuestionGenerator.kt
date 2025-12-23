package com.example.guess

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.IOException

data class Question(val text: String, val options: List<String>, val correctAnswer: String)

data class QuestionFile(val comment: String, val questions: List<Question>)

object QuestionGenerator {

    /**
     * Attempts to load questions from a list of possible file paths.
     * It will try each path in order and return the questions from the first valid file it finds.
     * @param context The application context to access assets.
     * @param filePaths An ordered list of file paths to try.
     * @return A list of questions, or an empty list if no valid file is found.
     */
    fun getQuestionsFromFallbacks(context: Context, filePaths: List<String>): List<Question> {
        for (filePath in filePaths) {
            try {
                val jsonString = context.assets.open(filePath).bufferedReader().use { it.readText() }
                val questionFile: QuestionFile = Gson().fromJson(jsonString, object : TypeToken<QuestionFile>() {}.type)
                // If parsing is successful and the file is not empty, return the questions
                if (questionFile.questions.isNotEmpty()) {
                    return questionFile.questions
                }
            } catch (ioException: IOException) {
                // File not found, continue to the next one
                continue
            }
        }
        // Return an empty list if no files were found or all were empty
        return emptyList()
    }
}