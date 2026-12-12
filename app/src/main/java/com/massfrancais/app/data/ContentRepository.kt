package com.massfrancais.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

class ContentRepository(context: Context) {

    private val appContext = context.applicationContext

    fun loadLevels(): List<LevelContent> {
        val raw = appContext.assets.open("fr_content.json").bufferedReader().use { it.readText() }
        return parseLevels(raw)
    }

    companion object {
        const val PASS_SCORE = 70

        fun parseLevels(raw: String): List<LevelContent> {
            val root = JSONObject(raw)
            val levelsArray = root.getJSONArray("levels")
            val levels = ArrayList<LevelContent>(levelsArray.length())
            for (li in 0 until levelsArray.length()) {
                val levelObject = levelsArray.getJSONObject(li)
                val stepsArray = levelObject.getJSONArray("steps")
                val allVocab = ArrayList<Pair<String, String>>()
                for (si in 0 until stepsArray.length()) {
                    val vocabArray = stepsArray.getJSONObject(si).getJSONArray("vocab")
                    for (vi in 0 until vocabArray.length()) {
                        val entry = vocabArray.getJSONArray(vi)
                        allVocab.add(entry.getString(0) to entry.getString(1))
                    }
                }

                val steps = ArrayList<StepContent>(stepsArray.length())
                for (si in 0 until stepsArray.length()) {
                    steps.add(parseStep(stepsArray.getJSONObject(si), allVocab))
                }
                levels.add(
                    LevelContent(
                        id = levelObject.getString("id"),
                        name = levelObject.getString("name"),
                        description = levelObject.getString("description"),
                        steps = steps
                    )
                )
            }
            return levels
        }

        private fun parseStep(stepObject: JSONObject, levelVocab: List<Pair<String, String>>): StepContent {
            val title = stepObject.getString("title")
            val vocab = ArrayList<Pair<String, String>>()
            val vocabArray = stepObject.getJSONArray("vocab")
            for (vi in 0 until vocabArray.length()) {
                val entry = vocabArray.getJSONArray(vi)
                vocab.add(entry.getString(0) to entry.getString(1))
            }

            val exercises = ArrayList<Exercise>()

            val questionsArray = stepObject.getJSONArray("questions")
            for (qi in 0 until questionsArray.length()) {
                val q = questionsArray.getJSONArray(qi)
                exercises.add(
                    Exercise.Choice(
                        prompt = q.getString(0),
                        options = toStringList(q.getJSONArray(1)),
                        answerIndex = q.getInt(2),
                        explanation = q.optString(3, "").ifEmpty { null }
                    )
                )
            }

            for (chunkStart in vocab.indices step 3) {
                val chunk = vocab.subList(chunkStart, minOf(chunkStart + 3, vocab.size))
                if (chunk.size >= 2) {
                    exercises.add(
                        Exercise.Match(
                            prompt = "Associez chaque mot à sa définition",
                            pairs = chunk.map { Exercise.Match.Pair(it.first, it.second) }
                        )
                    )
                }
            }

            val sentencesArray = stepObject.getJSONArray("sentences")
            for (fi in 0 until sentencesArray.length()) {
                val s = sentencesArray.getJSONArray(fi)
                val before = s.getString(0)
                val after = s.getString(1)
                val answer = s.getString(2)
                val distractors = toStringList(s.getJSONArray(3))
                val options = (distractors + answer).shuffled(Random(stepObject.optString("title", "").hashCode() + fi))
                exercises.add(
                    Exercise.Choice(
                        prompt = "Complétez : « $before___$after »",
                        options = options,
                        answerIndex = options.indexOf(answer),
                        explanation = s.optString(4, "").ifEmpty { null }
                    )
                )
            }

            val autoQcmCount = minOf(3, vocab.size)
            for (vi in 0 until autoQcmCount) {
                val (word, hint) = vocab[vi]
                val distractorHints = levelVocab
                    .filter { it.first != word && it.second != hint }
                    .map { it.second }
                    .distinct()
                    .shuffled(Random(word.hashCode()))
                    .take(3)
                if (distractorHints.size < 3) continue
                val options = (distractorHints + hint).shuffled(Random(word.hashCode() + 31))
                exercises.add(
                    Exercise.Choice(
                        prompt = "Que veut dire « $word » ?",
                        options = options,
                        answerIndex = options.indexOf(hint),
                        explanation = "« $word » : $hint"
                    )
                )
            }

            return StepContent(title = title, exercises = exercises)
        }

        private fun toStringList(array: JSONArray): List<String> {
            val list = ArrayList<String>(array.length())
            for (i in 0 until array.length()) list.add(array.getString(i))
            return list
        }
    }
}
