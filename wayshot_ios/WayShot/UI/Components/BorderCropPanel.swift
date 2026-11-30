import SwiftUI

public struct BorderCropPanel: View {
    @Binding public var crop: CropTransform
    @Binding public var border: Border
    public let onCommit: () -> Void

    public init(
        crop: Binding<CropTransform>,
        border: Binding<Border>,
        onCommit: @escaping () -> Void = {}
    ) {
        self._crop = crop
        self._border = border
        self.onCommit = onCommit
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            // Aspect Ratio & Transform Header
            HStack {
                Text("ASPECT RATIO")
                    .font(.system(size: 10.5, weight: .bold))
                    .tracking(1)
                    .foregroundColor(ColorTokens.textMuted)

                Spacer()

                HStack(spacing: 8) {
                    Button(action: {
                        crop.rotationDegrees = (crop.rotationDegrees + 90) % 360
                        onCommit()
                    }) {
                        HStack(spacing: 4) {
                            Image(systemName: "rotate.right")
                                .font(.system(size: 11, weight: .bold))
                            Text("Rotate")
                                .font(.system(size: 10.5, weight: .semibold))
                        }
                        .foregroundColor(crop.rotationDegrees != 0 ? ColorTokens.cherryPrimary : ColorTokens.textSecondary)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 4)
                        .background(ColorTokens.bgSurfaceElevated)
                        .clipShape(Capsule())
                        .overlay(Capsule().stroke(ColorTokens.borderSubtle, lineWidth: 1))
                    }
                    .buttonStyle(.plain)

                    Button(action: {
                        crop.flipHorizontal.toggle()
                        onCommit()
                    }) {
                        HStack(spacing: 4) {
                            Image(systemName: "arrow.left.and.right.righttriangle.left.righttriangle.right")
                                .font(.system(size: 10.5, weight: .bold))
                            Text("Flip")
                                .font(.system(size: 10.5, weight: .semibold))
                        }
                        .foregroundColor(crop.flipHorizontal ? ColorTokens.cherryPrimary : ColorTokens.textSecondary)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 4)
                        .background(ColorTokens.bgSurfaceElevated)
                        .clipShape(Capsule())
                        .overlay(Capsule().stroke(ColorTokens.borderSubtle, lineWidth: 1))
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(AspectRatio.allCases) { ratio in
                        let isSelected = crop.aspectRatio == ratio

                        Button(action: {
                            withAnimation(.easeInOut(duration: 0.15)) {
                                crop.aspectRatio = ratio
                            }
                            onCommit()
                        }) {
                            HStack(spacing: 6) {
                                miniRatioBox(ratio: ratio, isSelected: isSelected)

                                Text(ratio.label)
                                    .font(.system(size: 11.5, weight: isSelected ? .bold : .medium))
                                    .foregroundColor(isSelected ? .white : ColorTokens.textSecondary)
                            }
                            .padding(.horizontal, 12)
                            .padding(.vertical, 6)
                            .background(isSelected ? ColorTokens.cherryPrimary : ColorTokens.bgSurfaceElevated)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                            .overlay(
                                RoundedRectangle(cornerRadius: 12)
                                    .stroke(isSelected ? ColorTokens.cherryPrimary : ColorTokens.borderSubtle, lineWidth: 1)
                            )
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 2)
            }

            // Vintage Frames Section
            Text("VINTAGE FRAMES")
                .font(.system(size: 10.5, weight: .bold))
                .tracking(1)
                .foregroundColor(ColorTokens.textMuted)
                .padding(.horizontal, 16)
                .padding(.top, 4)

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(BorderType.allCases) { bType in
                        let isSelected = border.type == bType

                        Button(action: {
                            withAnimation(.easeInOut(duration: 0.15)) {
                                border.type = bType
                            }
                            onCommit()
                        }) {
                            Text(bType.label)
                                .font(.system(size: 11.5, weight: isSelected ? .bold : .medium))
                                .foregroundColor(isSelected ? .white : ColorTokens.textSecondary)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 6)
                                .background(isSelected ? ColorTokens.cherryPrimary : ColorTokens.bgSurfaceElevated)
                                .clipShape(RoundedRectangle(cornerRadius: 12))
                                .overlay(
                                    RoundedRectangle(cornerRadius: 12)
                                        .stroke(isSelected ? ColorTokens.cherryPrimary : ColorTokens.borderSubtle, lineWidth: 1)
                                )
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 2)
            }

            if border.type != .none {
                AestheticSlider(
                    label: "Frame Thickness",
                    value: $border.widthPercent,
                    range: 0.02...0.15,
                    defaultValue: 0.05,
                    isPercentage: true,
                    onEditingChanged: { if !$0 { onCommit() } }
                )
                .padding(.top, 2)
            }
        }
    }

    @ViewBuilder
    private func miniRatioBox(ratio: AspectRatio, isSelected: Bool) -> some View {
        let borderColor = isSelected ? Color.white : ColorTokens.textMuted
        switch ratio {
        case .original, .ratio1_1:
            RoundedRectangle(cornerRadius: 2)
                .stroke(borderColor, lineWidth: 1)
                .frame(width: 13, height: 13)
        case .ratio4_5, .ratio3_4:
            RoundedRectangle(cornerRadius: 2)
                .stroke(borderColor, lineWidth: 1)
                .frame(width: 10, height: 13)
        case .ratio9_16:
            RoundedRectangle(cornerRadius: 2)
                .stroke(borderColor, lineWidth: 1)
                .frame(width: 8, height: 14)
        case .ratio16_9:
            RoundedRectangle(cornerRadius: 2)
                .stroke(borderColor, lineWidth: 1)
                .frame(width: 14, height: 8)
        case .ratioFacebook:
            RoundedRectangle(cornerRadius: 2)
                .stroke(borderColor, lineWidth: 1)
                .frame(width: 15, height: 8)
        }
    }
}
