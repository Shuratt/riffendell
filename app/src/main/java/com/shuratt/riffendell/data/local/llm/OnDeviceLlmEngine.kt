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
    suspend fun generate(modelPath: String, prompt: String): Result<String> = withContext(Dispatchers.Default) {
        runCatching {
            val options = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(modelPath)
                .setMaxTokens(1536)
                .build()

            val inference = LlmInference.createFromOptions(context, options)
            try {
                inference.generateResponse(prompt).trim()
            } finally {
                inference.close()
            }
        }
    }
}
