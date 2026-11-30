import SwiftUI
import Combine

public struct EditorUiState {
    public var rawImage: UIImage? = nil
    public var presets: [Preset] = []
    public var selectedPreset: Preset? = nil
    public var editState: EditState = EditState()
    public var canUndo: Bool = false
    public var canRedo: Bool = false
    public var isComparingOriginal: Bool = false
    public var isExporting: Bool = false
    public var exportMessage: String? = nil
    public var exportSucceeded: Bool = true
    public var exportedURL: URL? = nil

    public init() {}
}

@MainActor
public final class EditorViewModel: ObservableObject {

    @Published public private(set) var uiState = EditorUiState()

    private let presetRepository: PresetRepository = PresetRepositoryImpl()
    private var editSession = EditSession()
    private var fullResolutionImage: UIImage? = nil
    private var sourceImageURL: URL? = nil
    private var isSampleSource: Bool = false

    public init() {
        loadPresets()
    }

    public func loadPresets() {
        Task {
            do {
                let presets = try await presetRepository.getPresets()
                self.uiState.presets = presets
            } catch {
                print("Failed to load presets: \(error)")
                PrivacyCompliantAnalyticsService.shared.logError(
                    errorDescription: error.localizedDescription,
                    domain: "PresetRepository"
                )
            }
        }
    }

    public func onImageSelected(_ result: PickedImageResult) {
        cleanupPreviousSourceURL()
        sourceImageURL = result.fileURL
        isSampleSource = false

        let preview: UIImage
        if result.fileURL != nil {
            preview = result.image
            fullResolutionImage = nil
        } else {
            let normalizedFull = ImageIOHelper.downsample(image: result.image, maxDimension: 4096)
            fullResolutionImage = normalizedFull
            preview = ImageIOHelper.downsample(image: normalizedFull, maxDimension: 1440)
        }

        editSession = EditSession()
        uiState.rawImage = preview
        uiState.editState = editSession.currentState
        uiState.selectedPreset = nil
        uiState.canUndo = false
        uiState.canRedo = false
        uiState.isComparingOriginal = false
        uiState.exportMessage = nil
        uiState.exportedURL = nil
    }

    public func onImageSelected(_ image: UIImage) {
        onImageSelected(PickedImageResult(image: image, fileURL: nil))
    }

    public func loadSampleImage(initialPresetId: String? = nil) {
        cleanupPreviousSourceURL()
        sourceImageURL = nil
        fullResolutionImage = nil
        isSampleSource = true

        uiState.isExporting = true
        uiState.exportMessage = "Loading sample photo..."

        let sample = SampleImageGenerator.generateAestheticSampleImage(width: 1080, height: 1350)
        editSession = EditSession()

        let initialPreset = initialPresetId != nil ? uiState.presets.first(where: { $0.id == initialPresetId }) : nil
        if let preset = initialPreset {
            var stateWithPreset = editSession.currentState
            stateWithPreset.selectedPresetId = preset.id
            stateWithPreset.presetIntensity = preset.defaultIntensity
            editSession.pushState(stateWithPreset)
        }

        uiState.rawImage = sample
        uiState.editState = editSession.currentState
        uiState.selectedPreset = initialPreset
        uiState.canUndo = editSession.canUndo
        uiState.canRedo = editSession.canRedo
        uiState.isComparingOriginal = false
        uiState.isExporting = false
        uiState.exportMessage = nil
        uiState.exportedURL = nil
    }

    public func clearImage() {
        cleanupPreviousSourceURL()
        sourceImageURL = nil
        fullResolutionImage = nil
        isSampleSource = false
        editSession = EditSession()

        uiState.rawImage = nil
        uiState.selectedPreset = nil
        uiState.editState = editSession.currentState
        uiState.canUndo = false
        uiState.canRedo = false
        uiState.isComparingOriginal = false
        uiState.exportMessage = nil
        uiState.exportedURL = nil
    }

    public func selectPreset(_ preset: Preset?) {
        var newState = editSession.currentState
        newState.selectedPresetId = preset?.id
        newState.presetIntensity = preset?.defaultIntensity ?? 1.0
        editSession.pushState(newState)

        uiState.editState = newState
        uiState.selectedPreset = preset
        uiState.canUndo = editSession.canUndo
        uiState.canRedo = editSession.canRedo

        if let p = preset {
            PrivacyCompliantAnalyticsService.shared.logPresetSelected(presetId: p.id, isPro: p.isPro)
        }
    }

    public func setPresetIntensity(_ intensity: Float, recordHistory: Bool = true) {
        var newState = uiState.editState
        newState.presetIntensity = intensity
        applyStateChange(newState, recordHistory: recordHistory)
    }

    public func updateAdjustments(_ adjustments: Adjustments, recordHistory: Bool = true) {
        var newState = uiState.editState
        newState.adjustments = adjustments
        applyStateChange(newState, recordHistory: recordHistory)
    }

    public func updateCurves(_ curves: Curves, recordHistory: Bool = true) {
        var newState = uiState.editState
        newState.curves = curves
        applyStateChange(newState, recordHistory: recordHistory)
    }

    public func updateHsl(_ hsl: HslAdjustment, recordHistory: Bool = true) {
        var newState = uiState.editState
        newState.hsl = hsl
        applyStateChange(newState, recordHistory: recordHistory)
    }

    public func updateEffects(_ effects: Effects, recordHistory: Bool = true) {
        var newState = uiState.editState
        newState.effects = effects
        applyStateChange(newState, recordHistory: recordHistory)
    }

    public func updateBorder(_ border: Border, recordHistory: Bool = true) {
        var newState = uiState.editState
        newState.border = border
        applyStateChange(newState, recordHistory: recordHistory)
    }

    public func updateCrop(_ crop: CropTransform, recordHistory: Bool = true) {
        var newState = uiState.editState
        newState.crop = crop
        applyStateChange(newState, recordHistory: recordHistory)
    }

    /// Commits a continuous drag edit as a single clean Undo step.
    public func commitPendingHistory() {
        let previewState = uiState.editState
        if previewState != editSession.currentState {
            editSession.pushState(previewState)
            uiState.canUndo = editSession.canUndo
            uiState.canRedo = editSession.canRedo
        }
    }

    private func applyStateChange(_ newState: EditState, recordHistory: Bool) {
        if recordHistory {
            editSession.pushState(newState)
            uiState.editState = editSession.currentState
            uiState.canUndo = editSession.canUndo
            uiState.canRedo = editSession.canRedo
        } else {
            uiState.editState = newState
        }
    }

    public func undo() {
        if editSession.undo() {
            let state = editSession.currentState
            let preset = uiState.presets.first(where: { $0.id == state.selectedPresetId })
            uiState.editState = state
            uiState.selectedPreset = preset
            uiState.canUndo = editSession.canUndo
            uiState.canRedo = editSession.canRedo
        }
    }

    public func redo() {
        if editSession.redo() {
            let state = editSession.currentState
            let preset = uiState.presets.first(where: { $0.id == state.selectedPresetId })
            uiState.editState = state
            uiState.selectedPreset = preset
            uiState.canUndo = editSession.canUndo
            uiState.canRedo = editSession.canRedo
        }
    }

    public func setComparingOriginal(_ isComparing: Bool) {
        uiState.isComparingOriginal = isComparing
    }

    public func dismissExportMessage() {
        uiState.exportMessage = nil
    }

    public func exportImage(
        format: ExportFormat,
        quality: Float,
        shouldShare: Bool,
        onComplete: @escaping (URL?) -> Void
    ) {
        guard let previewFallback = uiState.rawImage else { return }

        uiState.isExporting = true
        uiState.exportSucceeded = true
        uiState.exportMessage = "Rendering high-resolution image..."

        let startTime = Date()
        PrivacyCompliantAnalyticsService.shared.logExportStarted(
            format: format.label,
            isProFeature: quality >= 1.0
        )

        let state = self.uiState.editState
        let preset = self.uiState.selectedPreset
        let srcURL = self.sourceImageURL
        let storedFullRes = self.fullResolutionImage
        let useSampleHiRes = self.isSampleSource

        Task {
            let sourceForExport: UIImage = await Task.detached(priority: .userInitiated) {
                if useSampleHiRes {
                    return SampleImageGenerator.generateAestheticSampleImage(width: 1600, height: 2000)
                }
                if let stored = storedFullRes {
                    return stored
                }
                if let url = srcURL,
                   let full = ImageIOHelper.decodeFullResolutionImage(from: url, maxExportDimension: 4096) {
                    return full
                }
                return previewFallback
            }.value

            let rendered = await HeadlessImageExporter.renderFullResolution(
                sourceImage: sourceForExport,
                state: state,
                preset: preset
            )

            do {
                let outputURL: URL
                if shouldShare {
                    outputURL = try PhotoLibrarySaver.encodeToTemporaryFile(
                        image: rendered,
                        format: format,
                        quality: quality
                    )
                } else {
                    outputURL = try await PhotoLibrarySaver.saveImageToGallery(
                        image: rendered,
                        format: format,
                        quality: quality
                    )
                }

                let duration = Date().timeIntervalSince(startTime)
                PrivacyCompliantAnalyticsService.shared.logExportCompleted(
                    format: format.label,
                    durationSeconds: duration,
                    success: true
                )

                self.uiState.isExporting = false
                self.uiState.exportedURL = outputURL
                self.uiState.exportSucceeded = true
                self.uiState.exportMessage = shouldShare ? nil : "Saved successfully to Photos!"
                onComplete(outputURL)
            } catch {
                let duration = Date().timeIntervalSince(startTime)
                PrivacyCompliantAnalyticsService.shared.logExportCompleted(
                    format: format.label,
                    durationSeconds: duration,
                    success: false
                )
                PrivacyCompliantAnalyticsService.shared.logError(
                    errorDescription: error.localizedDescription,
                    domain: "PhotoExport"
                )

                self.uiState.isExporting = false
                self.uiState.exportSucceeded = false
                self.uiState.exportMessage = "Export failed: \(error.localizedDescription)"
                onComplete(nil)
            }
        }
    }

    private func cleanupPreviousSourceURL() {
        if let url = sourceImageURL {
            try? FileManager.default.removeItem(at: url)
        }
    }
}
