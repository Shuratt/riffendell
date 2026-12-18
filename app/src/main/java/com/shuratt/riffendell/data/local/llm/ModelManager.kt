package com.shuratt.riffendell.data.local.llm

import android.content.Context
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ModelState {
    data object NotInstalled : ModelState
    data class Importing(val progress: Float? = null) : ModelState
    data class Ready(val modelPath: String, val fileName: String) : ModelState
    data class Error(val message: String) : ModelState
}

@Singleton
class ModelManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val modelsDir = File(context.filesDir, "models").apply { mkdirs() }
    private val extractionMutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow<ModelState>(scanExistingModel())
    val state: StateFlow<ModelState> = _state.asStateFlow()

    init {
        if (_state.value !is ModelState.Ready) {
            scope.launch { ensureBundledModelExtracted() }
        }
    }

    fun refresh() {
        _state.value = scanExistingModel()
    }

    fun getReadyModelPath(): String? = (state.value as? ModelState.Ready)?.modelPath

    suspend fun ensureBundledModelExtracted(): String? = extractionMutex.withLock {
        (scanExistingModel() as? ModelState.Ready)?.let { ready ->
            _state.value = ready
            return@withLock ready.modelPath
        }

        val assetName = runCatching {
            context.assets.list("models")
                ?.firstOrNull { it.endsWith(".task") || it.endsWith(".bin") }
        }.getOrNull() ?: return@withLock null

        return@withLock withContext(Dispatchers.IO) {
            runCatching {
                _state.value = ModelState.Importing(null)
                val targetFile = File(modelsDir, assetName)
                val tmpFile = File(modelsDir, "$assetName.tmp")
                tmpFile.delete()

                context.assets.open("models/$assetName").use { input ->
                    tmpFile.outputStream().use { output ->
                        input.copyTo(output, bufferSize = 64 * 1024)
                    }
                }
                if (tmpFile.length() == 0L) {
                    tmpFile.delete()
                    error("Il file modello estratto è vuoto.")
                }
                targetFile.delete()
                if (!tmpFile.renameTo(targetFile)) {
                    tmpFile.delete()
                    error("Impossibile finalizzare il file modello.")
                }
                Log.d(TAG, "Bundled model extracted: ${targetFile.absolutePath} (${targetFile.length()} bytes)")
                _state.value = ModelState.Ready(targetFile.absolutePath, targetFile.name)
                targetFile.absolutePath
            }.onFailure { err ->
                Log.e(TAG, "Failed to extract bundled model", err)
                _state.value = ModelState.Error(err.message ?: "Errore estrazione modello integrato")
            }.getOrNull()
        }
    }

    suspend fun importModelFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            _state.value = ModelState.Importing(null)
            val targetFile = File(modelsDir, "riffendell_llm.task")
            val tmpFile = File(modelsDir, "riffendell_llm.task.tmp")
            tmpFile.delete()

            context.contentResolver.openInputStream(uri)?.use { input ->
                tmpFile.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            } ?: error("Impossibile aprire il file modello selezionato.")

            if (tmpFile.length() == 0L) {
                tmpFile.delete()
                error("Il file modello selezionato è vuoto.")
            }

            targetFile.delete()
            if (!tmpFile.renameTo(targetFile)) {
                tmpFile.delete()
                error("Impossibile finalizzare il file modello importato.")
            }

            _state.value = ModelState.Ready(targetFile.absolutePath, targetFile.name)
            targetFile.absolutePath
        }.onFailure { err ->
            Log.e(TAG, "Failed to import model from URI", err)
            _state.value = ModelState.Error(err.message ?: "Errore importazione modello")
        }
    }

    fun deleteModel() {
        modelsDir.listFiles()?.forEach { it.delete() }
        _state.value = ModelState.NotInstalled
    }

    private fun scanExistingModel(): ModelState {
        val file = modelsDir.listFiles()
            ?.firstOrNull { it.isFile && it.length() > 0L && (it.name.endsWith(".task") || it.name.endsWith(".bin")) }
        return if (file != null) {
            ModelState.Ready(file.absolutePath, file.name)
        } else {
            ModelState.NotInstalled
        }
    }

    private companion object {
        const val TAG = "ModelManager"
    }
}
