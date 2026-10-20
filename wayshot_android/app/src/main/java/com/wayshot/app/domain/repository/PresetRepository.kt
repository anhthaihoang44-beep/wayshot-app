package com.wayshot.app.domain.repository

import com.wayshot.app.domain.model.Preset

interface PresetRepository {
    suspend fun getPresets(): List<Preset>
    suspend fun getPresetById(id: String): Preset?
}
