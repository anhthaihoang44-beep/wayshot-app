import Foundation

public final class PresetRepositoryImpl: PresetRepository {

    public init() {}

    public func getPresets() async throws -> [Preset] {
        // Try loading from Bundle
        if let url = Bundle.main.url(forResource: "presets_manifest", withExtension: "json", subdirectory: "Presets") ??
                     Bundle.main.url(forResource: "presets_manifest", withExtension: "json") {
            do {
                let data = try Data(contentsOf: url)
                let presets = try JSONDecoder().decode([Preset].self, from: data)
                return presets
            } catch {
                print("Failed to decode presets from bundle: \(error)")
            }
        }

        // Fallback default presets identical to manifest
        return defaultBuiltinPresets()
    }

    private func defaultBuiltinPresets() -> [Preset] {
        return [
            Preset(
                id: "digicam_01",
                name: "DIGI-CAM 2000",
                category: "DigiCam",
                isPro: false,
                defaultIntensity: 0.9,
                saturation: 14.0,
                contrast: 18.0,
                warmth: 8.0,
                fade: 0.04,
                shadowTint: [0.04, 0.02, 0.06],
                highlightTint: [0.10, 0.08, 0.05],
                grain: 12.0
            ),
            Preset(
                id: "portra_01",
                name: "PORTRA 400",
                category: "Film",
                isPro: false,
                defaultIntensity: 0.95,
                saturation: 8.0,
                contrast: 10.0,
                warmth: 12.0,
                fade: 0.06,
                shadowTint: [0.03, 0.04, 0.05],
                highlightTint: [0.08, 0.06, 0.03],
                grain: 24.0
            ),
            Preset(
                id: "dispo_01",
                name: "DISPO 35mm",
                category: "Vintage",
                isPro: false,
                defaultIntensity: 0.88,
                saturation: 18.0,
                contrast: 22.0,
                warmth: 20.0,
                fade: 0.08,
                shadowTint: [0.06, 0.03, 0.08],
                highlightTint: [0.14, 0.10, 0.04],
                grain: 32.0
            ),
            Preset(
                id: "flash_01",
                name: "NIGHT FLASH",
                category: "DigiCam",
                isPro: true,
                defaultIntensity: 0.9,
                saturation: 20.0,
                contrast: 26.0,
                warmth: -4.0,
                fade: 0.02,
                shadowTint: [0.02, 0.02, 0.06],
                highlightTint: [0.15, 0.12, 0.10],
                grain: 16.0
            ),
            Preset(
                id: "golden_01",
                name: "GOLDEN '70s",
                category: "Retro",
                isPro: false,
                defaultIntensity: 0.9,
                saturation: -10.0,
                contrast: 14.0,
                warmth: 32.0,
                fade: 0.12,
                shadowTint: [0.10, 0.06, 0.02],
                highlightTint: [0.14, 0.10, 0.03],
                grain: 26.0
            ),
            Preset(
                id: "cyber_01",
                name: "CYBER Y2K",
                category: "Y2K",
                isPro: true,
                defaultIntensity: 0.92,
                saturation: 28.0,
                contrast: 20.0,
                warmth: -12.0,
                fade: 0.05,
                shadowTint: [0.08, 0.0, 0.14],
                highlightTint: [0.12, 0.02, 0.12],
                grain: 14.0
            ),
            Preset(
                id: "noir_01",
                name: "NOIR CLASSIC",
                category: "Minimal",
                isPro: false,
                defaultIntensity: 1.0,
                saturation: -100.0,
                contrast: 22.0,
                warmth: 0.0,
                fade: 0.02,
                shadowTint: [0.0, 0.0, 0.0],
                highlightTint: [0.02, 0.02, 0.02],
                grain: 18.0
            )
        ]
    }
}
