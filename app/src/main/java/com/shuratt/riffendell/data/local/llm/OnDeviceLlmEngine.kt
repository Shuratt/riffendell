package com.shuratt.riffendell.data.local.llm

import android.content.Context
import android.util.Log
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
        val backends = listOf(LlmInference.Backend.DEFAULT, LlmInference.Backend.CPU)
        var lastError: Throwable? = null

        for (backend in backends) {
            try {
                val options = LlmInference.LlmInferenceOptions.builder()
                    .setModelPath(modelPath)
                    .setMaxTokens(1024)
                    .setPreferredBackend(backend)
                    .build()

                val inference = LlmInference.createFromOptions(context, options)
                try {
                    val outputs = mutableListOf<String>()
                    var chunkFailure: Throwable? = null

                    for ((index, prompt) in prompts.withIndex()) {
                        try {
                            outputs += inference.generateResponse(prompt).trim()
                        } catch (t: Throwable) {
                            Log.w(TAG, "Chunk $index failed on backend=$backend", t)
                            chunkFailure = t
                        }
                    }

                    if (outputs.isNotEmpty()) {
                        return@withContext Result.success(outputs)
                    }
                    lastError = chunkFailure ?: IllegalStateException("Nessuna risposta generata dal modello ($backend)")
                } finally {
                    inference.close()
                }
            } catch (t: Throwable) {
                Log.w(TAG, "LlmInference failed on backend=$backend for $modelPath", t)
                lastError = t
            }
        }

        Result.failure(lastError ?: IllegalStateException("Inizializzazione LLM fallita"))
    }

    private companion object {
        const val TAG = "OnDeviceLlmEngine"
    }
}
