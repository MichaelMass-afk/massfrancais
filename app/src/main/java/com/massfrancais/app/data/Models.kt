package com.massfrancais.app.data

sealed interface Exercise {
    val prompt: String
    val explanation: String?

    data class Choice(
        override val prompt: String,
        val options: List<String>,
        val answerIndex: Int,
        override val explanation: String?
    ) : Exercise

    data class Match(
        override val prompt: String,
        val pairs: List<Pair>
    ) : Exercise {
        data class Pair(val left: String, val right: String)
        override val explanation: String? get() = null
    }
}

data class StepContent(
    val title: String,
    val exercises: List<Exercise>
)

data class LevelContent(
    val id: String,
    val name: String,
    val description: String,
    val steps: List<StepContent>
)
