package com.shuratt.riffendell.data.local.llm

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OnDeviceLlmEngine @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun generateChunks(
        modelPath: String,
        prompts: List<String>,
    ): Result<List<String>> = withContext(Dispatchers.Default) {
        try {
            val options = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(modelPath)
                .setMaxTokens(1024)
                .build()

            val inference = LlmInference.createFromOptions(context, options)
            try {
                val outputs = prompts.map { prompt ->
                    inference.generateResponse(prompt).trim()
                }
                Result.success(outputs)
            } finally {
                inference.close()
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }
}
