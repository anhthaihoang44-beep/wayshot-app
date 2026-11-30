import SwiftUI
import Metal

private struct ShareFileItem: Identifiable {
    let id = UUID()
    let url: URL
}

public struct EditorView: View {
    @StateObject private var viewModel = EditorViewModel()

    @State private var selectedToolTab: ToolTab = .filters
    @State private var isExportDialogOpen: Bool = false
    @State private var isSplitActive: Bool = false
    @State private var splitPosition: Float = 0.5

    @State private var isCameraPresented: Bool = false
    @State private var isPhotoPickerPresented: Bool = false
    @State private var isPaywallPresented: Bool = false
    @State private var shareItem: ShareFileItem? = nil

    private let hasMetalDevice = MTLCreateSystemDefaultDevice() != nil

    public init() {}

    public var body: some View {
        let uiState = viewModel.uiState

        ZStack {
            ColorTokens.bgDark
                .ignoresSafeArea()

            VStack(spacing: 0) {
                // Top Action Bar
                TopActionBar(
                    canUndo: uiState.canUndo,
                    canRedo: uiState.canRedo,
                    hasImage: uiState.rawImage != nil,
                    isSplitActive: isSplitActive,
                    onCloseImage: {
                        isSplitActive = false
                        viewModel.clearImage()
                    },
                    onUndo: { viewModel.undo() },
                    onRedo: { viewModel.redo() },
                    onToggleSplit: {
                        isSplitActive.toggle()
                        if isSplitActive { splitPosition = 0.5 }
                    },
                    onCompareChange: { isComparing in
                        viewModel.setComparingOriginal(isComparing)
                    },
                    onExportClick: {
                        isExportDialogOpen = true
                    },
                    onOpenPaywall: {
                        isPaywallPresented = true
                    }
                )

                if let rawImage = uiState.rawImage {
                    // Photo Editing Canvas Area (60fps Metal GPU Pipeline)
                    GeometryReader { geometry in
                        let cropLayout = WayShotMetalRenderer.cropLayout(
                            for: rawImage.size,
                            crop: uiState.editState.crop
                        )
                        let imageAspect = max(0.01, cropLayout.outputSize.width / max(1, cropLayout.outputSize.height))
                        let containerWidth = max(1, geometry.size.width)
                        let containerHeight = max(1, geometry.size.height)

                        let fittedSize: CGSize = {
                            let containerAspect = containerWidth / containerHeight
                            if imageAspect > containerAspect {
                                let w = containerWidth
                                let h = containerWidth / imageAspect
                                return CGSize(width: w, height: h)
                            } else {
                                let h = containerHeight
                                let w = containerHeight * imageAspect
                                return CGSize(width: w, height: h)
                            }
                        }()

                        ZStack {
                            ColorTokens.bgCanvas

                            ZStack {
                                if hasMetalDevice {
                                    MetalPreviewView(
                                        sourceImage: rawImage,
                                        editState: uiState.editState,
                                        preset: uiState.selectedPreset,
                                        isComparingOriginal: uiState.isComparingOriginal,
                                        splitPosition: (isSplitActive && !uiState.isComparingOriginal) ? splitPosition : -1.0
                                    )
                                    .frame(width: fittedSize.width, height: fittedSize.height)
                                } else {
                                    Image(uiImage: rawImage)
                                        .resizable()
                                        .scaledToFit()
                                        .frame(width: fittedSize.width, height: fittedSize.height)
                                }

                                // Interactive Draggable Split Slider (full canvas drag area)
                                if isSplitActive && !uiState.isComparingOriginal {
                                    InteractiveSplitSlider(
                                        splitPosition: $splitPosition,
                                        canvasWidth: fittedSize.width,
                                        canvasHeight: fittedSize.height
                                    )
                                }

                                // Comparing RAW indicator
                                if uiState.isComparingOriginal {
                                    VStack {
                                        HStack(spacing: 6) {
                                            Circle()
                                                .fill(ColorTokens.cherryPrimary)
                                                .frame(width: 6, height: 6)

                                            Text("VIEWING RAW ORIGINAL")
                                                .font(.system(size: 11, weight: .bold))
                                                .tracking(1)
                                                .foregroundColor(.white)
                                        }
                                        .padding(.horizontal, 14)
                                        .padding(.vertical, 6)
                                        .background(Color.black.opacity(0.85))
                                        .clipShape(RoundedRectangle(cornerRadius: 20))
                                        .overlay(RoundedRectangle(cornerRadius: 20).stroke(ColorTokens.borderSubtle, lineWidth: 1))
                                        .padding(.top, 16)

                                        Spacer()
                                    }
                                    .allowsHitTesting(false)
                                }

                                // Retro LED Date Stamp Simulation in Bottom Right
                                VStack {
                                    Spacer()
                                    HStack {
                                        Spacer()
                                        Text("'26 10 21")
                                            .font(TypographyTokens.monospacedDate)
                                            .foregroundColor(ColorTokens.retroOrange.opacity(0.85))
                                            .tracking(2)
                                            .padding(.trailing, 16)
                                            .padding(.bottom, 12)
                                    }
                                }
                                .allowsHitTesting(false)

                                // Exporting loading spinner
                                if uiState.isExporting {
                                    ZStack {
                                        Color.black.opacity(0.75)
                                        VStack(spacing: 14) {
                                            ProgressView()
                                                .progressViewStyle(CircularProgressViewStyle(tint: ColorTokens.cherryPrimary))
                                                .scaleEffect(1.2)

                                            Text(uiState.exportMessage ?? "Exporting...")
                                                .font(.system(size: 13.5, weight: .semibold))
                                                .foregroundColor(ColorTokens.textPrimary)
                                        }
                                    }
                                }
                            }
                            .frame(width: fittedSize.width, height: fittedSize.height)
                            .clipped()

                            // Floating Export / Status Toast Banner
                            if let message = uiState.exportMessage, !uiState.isExporting {
                                VStack {
                                    Spacer()
                                    HStack(spacing: 8) {
                                        Image(systemName: uiState.exportSucceeded ? "checkmark.circle.fill" : "exclamationmark.triangle.fill")
                                            .font(.system(size: 14, weight: .bold))
                                            .foregroundColor(uiState.exportSucceeded ? Color(hex: "#10B981") : ColorTokens.retroOrange)

                                        Text(message)
                                            .font(.system(size: 12.5, weight: .semibold))
                                            .foregroundColor(.white)
                                            .lineLimit(2)
                                    }
                                    .padding(.horizontal, 14)
                                    .padding(.vertical, 10)
                                    .background(ColorTokens.bgSurfaceElevated.opacity(0.95))
                                    .clipShape(RoundedRectangle(cornerRadius: 14))
                                    .overlay(RoundedRectangle(cornerRadius: 14).stroke(ColorTokens.borderMedium, lineWidth: 1))
                                    .shadow(color: .black.opacity(0.45), radius: 10, y: 4)
                                    .padding(.horizontal, 20)
                                    .padding(.bottom, 14)
                                }
                                .transition(.move(edge: .bottom).combined(with: .opacity))
                                .onTapGesture {
                                    viewModel.dismissExportMessage()
                                }
                            }
                        }
                    }

                    // Bottom Editing Controls
                    VStack(spacing: 0) {
                        Group {
                            switch selectedToolTab {
                            case .filters:
                                PresetStrip(
                                    presets: uiState.presets,
                                    selectedPresetId: uiState.editState.selectedPresetId,
                                    presetIntensity: uiState.editState.presetIntensity,
                                    onSelectPreset: { viewModel.selectPreset($0) },
                                    onIntensityChange: { viewModel.setPresetIntensity($0, recordHistory: false) },
                                    onCommitIntensity: { viewModel.commitPendingHistory() }
                                )
                            case .adjust:
                                AdjustmentsPanel(
                                    adjustments: Binding(
                                        get: { uiState.editState.adjustments },
                                        set: { viewModel.updateAdjustments($0, recordHistory: false) }
                                    ),
                                    onCommit: { viewModel.commitPendingHistory() }
                                )
                            case .curves:
                                CurvesPanel(
                                    curves: Binding(
                                        get: { uiState.editState.curves },
                                        set: { viewModel.updateCurves($0, recordHistory: false) }
                                    ),
                                    onCommit: { viewModel.commitPendingHistory() }
                                )
                            case .hsl:
                                HslPanel(
                                    hsl: Binding(
                                        get: { uiState.editState.hsl },
                                        set: { viewModel.updateHsl($0, recordHistory: false) }
                                    ),
                                    onCommit: { viewModel.commitPendingHistory() }
                                )
                            case .effects:
                                EffectsPanel(
                                    effects: Binding(
                                        get: { uiState.editState.effects },
                                        set: { viewModel.updateEffects($0, recordHistory: false) }
                                    ),
                                    onCommit: { viewModel.commitPendingHistory() }
                                )
                            case .borderCrop:
                                BorderCropPanel(
                                    crop: Binding(
                                        get: { uiState.editState.crop },
                                        set: { viewModel.updateCrop($0, recordHistory: false) }
                                    ),
                                    border: Binding(
                                        get: { uiState.editState.border },
                                        set: { viewModel.updateBorder($0, recordHistory: false) }
                                    ),
                                    onCommit: { viewModel.commitPendingHistory() }
                                )
                            }
                        }
                        .padding(.vertical, 4)
                        .background(ColorTokens.bgDark)

                        // Bottom Navigation Bar
                        ToolNavigationBar(
                            selectedTab: selectedToolTab,
                            onTabSelected: { selectedToolTab = $0 }
                        )
                    }
                } else {
                    // Studio Home Screen
                    StudioHomeView(
                        presets: uiState.presets,
                        isExporting: uiState.isExporting,
                        exportMessage: uiState.exportMessage,
                        onTakePhoto: { isCameraPresented = true },
                        onPickImage: { isPhotoPickerPresented = true },
                        onTrySample: { presetId in
                            viewModel.loadSampleImage(initialPresetId: presetId)
                        }
                    )
                }
            }
        }
        // Auto-dismiss export feedback toast after 3 seconds
        .task(id: uiState.exportMessage) {
            guard uiState.exportMessage != nil, !uiState.isExporting else { return }
            try? await Task.sleep(nanoseconds: 3_000_000_000)
            if !Task.isCancelled {
                viewModel.dismissExportMessage()
            }
        }
        // Export Dialog
        .overlay(
            ExportDialog(
                isPresented: isExportDialogOpen,
                onDismiss: { isExportDialogOpen = false },
                onConfirmExport: { format, quality, shouldShare in
                    viewModel.exportImage(format: format, quality: quality, shouldShare: shouldShare) { savedURL in
                        if shouldShare, let url = savedURL {
                            self.shareItem = ShareFileItem(url: url)
                        }
                    }
                }
            )
        )
        // Camera full screen cover (prevents sheet layout glitch on iOS)
        .fullScreenCover(isPresented: $isCameraPresented) {
            CameraPickerView(isPresented: $isCameraPresented) { result in
                viewModel.onImageSelected(result)
            }
            .ignoresSafeArea()
        }
        // Photo Picker sheet
        .sheet(isPresented: $isPhotoPickerPresented) {
            PhotoPickerView(isPresented: $isPhotoPickerPresented) { result in
                viewModel.onImageSelected(result)
            }
        }
        // Share sheet using identifiable item so URL is always ready
        .sheet(item: $shareItem) { item in
            ShareSheet(activityItems: [item.url])
        }
        // Pro Paywall sheet (ADR-007)
        .sheet(isPresented: $isPaywallPresented) {
            ProPaywallView(sourceTrigger: "editor_upgrade")
        }
    }
}

public struct ShareSheet: UIViewControllerRepresentable {
    public let activityItems: [Any]

    public func makeUIViewController(context: Context) -> UIActivityViewController {
        UIActivityViewController(activityItems: activityItems, applicationActivities: nil)
    }

    public func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {}
}
