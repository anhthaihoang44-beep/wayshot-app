package com.wayshot.app.data.repository

import android.content.Context
import com.wayshot.app.domain.model.Preset
import com.wayshot.app.domain.repository.PresetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.InputStreamReader

class PresetRepositoryImpl(
    private val context: Context
) : PresetRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private var cachedPresets: List<Preset>? = null

    override suspend fun getPresets(): List<Preset> = withContext(Dispatchers.IO) {
        cachedPresets?.let { return@withContext it }

        try {
            context.assets.open("presets/presets_manifest.json").use { stream ->
                InputStreamReader(stream).use { reader ->
                    val content = reader.readText()
                    val presets = json.decodeFromString<List<Preset>>(content)
                    cachedPresets = presets
                    presets
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getPresetById(id: String): Preset? {
        return getPresets().find { it.id == id }
    }
}
