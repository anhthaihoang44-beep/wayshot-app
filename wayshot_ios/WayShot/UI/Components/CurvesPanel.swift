import SwiftUI

public enum CurveChannel: String, CaseIterable, Identifiable {
    case rgb = "RGB"
    case red = "Red"
    case green = "Green"
    case blue = "Blue"

    public var id: String { rawValue }

    public var color: Color {
        switch self {
        case .rgb: return .white
        case .red: return Color(hex: "#FF4565")
        case .green: return Color(hex: "#10B981")
        case .blue: return Color(hex: "#3B82F6")
        }
    }
}

public struct CurvesPanel: View {
    @Binding public var curves: Curves
    public let onCommit: () -> Void
    @State private var selectedChannel: CurveChannel = .rgb
    @State private var activePointIndex: Int? = nil

    public init(curves: Binding<Curves>, onCommit: @escaping () -> Void = {}) {
        self._curves = curves
        self.onCommit = onCommit
    }

    public var body: some View {
        VStack(spacing: 8) {
            // Channel Selector & Quick Presets
            HStack {
                HStack(spacing: 6) {
                    ForEach(CurveChannel.allCases) { channel in
                        let isSelected = channel == selectedChannel
                        Button(action: {
                            activePointIndex = nil
                            selectedChannel = channel
                        }) {
                            Text(channel.rawValue)
                                .font(.system(size: 11, weight: isSelected ? .bold : .medium))
                                .foregroundColor(isSelected ? .black : channel.color)
                                .padding(.horizontal, 10)
                                .padding(.vertical, 4)
                                .background(isSelected ? channel.color : ColorTokens.bgSurfaceElevated)
                                .clipShape(Capsule())
                        }
                        .buttonStyle(.plain)
                    }
                }

                Spacer()

                // Quick presets
                HStack(spacing: 6) {
                    Button("S-Curve") {
                        applyPreset(type: .sCurve)
                    }
                    .font(.system(size: 10.5, weight: .bold))
                    .foregroundColor(ColorTokens.cherryPrimary)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(ColorTokens.bgSurfaceElevated)
                    .clipShape(Capsule())
                    .buttonStyle(.plain)

                    Button("Matte") {
                        applyPreset(type: .matte)
                    }
                    .font(.system(size: 10.5, weight: .bold))
                    .foregroundColor(ColorTokens.retroOrange)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(ColorTokens.bgSurfaceElevated)
                    .clipShape(Capsule())
                    .buttonStyle(.plain)

                    Button("Reset") {
                        resetChannel()
                    }
                    .font(.system(size: 10.5, weight: .medium))
                    .foregroundColor(ColorTokens.textMuted)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)

            // Interactive Curve Canvas
            GeometryReader { geo in
                ZStack {
                    ColorTokens.bgSurfaceElevated
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(ColorTokens.borderSubtle, lineWidth: 1))

                    // Responsive Grid lines
                    Path { path in
                        let w = geo.size.width
                        let h = geo.size.height
                        for i in 1...3 {
                            let fraction = CGFloat(i) / 4.0
                            path.move(to: CGPoint(x: fraction * w, y: 0))
                            path.addLine(to: CGPoint(x: fraction * w, y: h))
                            path.move(to: CGPoint(x: 0, y: fraction * h))
                            path.addLine(to: CGPoint(x: w, y: fraction * h))
                        }
                    }
                    .stroke(Color.white.opacity(0.06), lineWidth: 1)

                    // Diagonal reference line
                    Path { path in
                        path.move(to: CGPoint(x: 0, y: geo.size.height))
                        path.addLine(to: CGPoint(x: geo.size.width, y: 0))
                    }
                    .stroke(Color.white.opacity(0.10), style: StrokeStyle(lineWidth: 1, dash: [4, 4]))

                    // The Curve Line
                    CurvePath(points: currentPoints)
                        .stroke(selectedChannel.color, lineWidth: 2.5)

                    // Control point dots
                    ForEach(0..<currentPoints.count, id: \.self) { idx in
                        let pt = currentPoints[idx]
                        let isActive = activePointIndex == idx
                        Circle()
                            .fill(selectedChannel.color)
                            .frame(width: isActive ? 14 : 10, height: isActive ? 14 : 10)
                            .overlay(Circle().stroke(Color.white, lineWidth: 1.5))
                            .position(
                                x: CGFloat(pt.x) * geo.size.width,
                                y: (1.0 - CGFloat(pt.y)) * geo.size.height
                            )
                    }
                }
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 0)
                        .onChanged { gesture in
                            handleCurveDrag(location: gesture.location, size: geo.size)
                        }
                        .onEnded { _ in
                            activePointIndex = nil
                            onCommit()
                        }
                )
            }
            .frame(height: 110)
            .padding(.horizontal, 16)
        }
        .padding(.vertical, 4)
    }

    private var currentPoints: [CurvePoint] {
        switch selectedChannel {
        case .rgb: return curves.rgb
        case .red: return curves.red
        case .green: return curves.green
        case .blue: return curves.blue
        }
    }

    private func handleCurveDrag(location: CGPoint, size: CGSize) {
        let safeW = max(1, size.width)
        let safeH = max(1, size.height)
        let nx = Float(max(0.0, min(1.0, location.x / safeW)))
        let ny = Float(max(0.0, min(1.0, 1.0 - location.y / safeH)))

        var pts = currentPoints.sorted { $0.x < $1.x }
        guard pts.count >= 2 else { return }

        if activePointIndex == nil {
            if let nearestIdx = pts.enumerated().min(by: { abs($0.element.x - nx) < abs($1.element.x - nx) })?.offset,
               abs(pts[nearestIdx].x - nx) < 0.08 {
                activePointIndex = nearestIdx
            } else if pts.count < 5 {
                let inserted = CurvePoint(x: nx, y: ny)
                pts.append(inserted)
                pts.sort { $0.x < $1.x }
                activePointIndex = pts.firstIndex(of: inserted)
            } else if let nearestIdx = pts.enumerated().min(by: { abs($0.element.x - nx) < abs($1.element.x - nx) })?.offset {
                activePointIndex = nearestIdx
            }
        }

        guard let idx = activePointIndex, pts.indices.contains(idx) else { return }
        if idx == 0 {
            pts[idx] = CurvePoint(x: 0.0, y: ny)
        } else if idx == pts.count - 1 {
            pts[idx] = CurvePoint(x: 1.0, y: ny)
        } else {
            let minX = pts[idx - 1].x + 0.04
            let maxX = pts[idx + 1].x - 0.04
            let clampedX = minX <= maxX ? max(minX, min(maxX, nx)) : pts[idx].x
            pts[idx] = CurvePoint(x: clampedX, y: ny)
        }

        updateCurrentChannel(points: pts)
    }

    private enum CurvePresetType {
        case sCurve
        case matte
    }

    private func applyPreset(type: CurvePresetType) {
        activePointIndex = nil
        let newPoints: [CurvePoint]
        switch type {
        case .sCurve:
            newPoints = [
                CurvePoint(x: 0.0, y: 0.0),
                CurvePoint(x: 0.25, y: 0.18),
                CurvePoint(x: 0.75, y: 0.82),
                CurvePoint(x: 1.0, y: 1.0)
            ]
        case .matte:
            newPoints = [
                CurvePoint(x: 0.0, y: 0.10),
                CurvePoint(x: 0.5, y: 0.50),
                CurvePoint(x: 1.0, y: 0.92)
            ]
        }

        updateCurrentChannel(points: newPoints)
        onCommit()
    }

    private func resetChannel() {
        activePointIndex = nil
        let linear = [CurvePoint(x: 0, y: 0), CurvePoint(x: 1, y: 1)]
        updateCurrentChannel(points: linear)
        onCommit()
    }

    private func updateCurrentChannel(points: [CurvePoint]) {
        switch selectedChannel {
        case .rgb: curves.rgb = points
        case .red: curves.red = points
        case .green: curves.green = points
        case .blue: curves.blue = points
        }
    }
}

public struct CurvePath: Shape {
    public let points: [CurvePoint]

    public func path(in rect: CGRect) -> Path {
        var path = Path()
        guard !points.isEmpty else { return path }

        let first = points[0]
        path.move(to: CGPoint(x: CGFloat(first.x) * rect.width, y: (1.0 - CGFloat(first.y)) * rect.height))

        for i in 1..<points.count {
            let pt = points[i]
            path.addLine(to: CGPoint(x: CGFloat(pt.x) * rect.width, y: (1.0 - CGFloat(pt.y)) * rect.height))
        }

        return path
    }
}
