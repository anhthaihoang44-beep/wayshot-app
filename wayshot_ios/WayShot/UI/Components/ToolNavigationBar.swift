import SwiftUI

public enum ToolTab: String, CaseIterable, Identifiable {
    case filters = "Filters"
    case adjust = "Adjust"
    case effects = "Effects"
    case borderCrop = "Frames"

    public var id: String { rawValue }

    public var systemIcon: String {
        switch self {
        case .filters: return "camera.filters"
        case .adjust: return "slider.vertical.3"
        case .effects: return "sparkles"
        case .borderCrop: return "crop"
        }
    }
}

public struct ToolNavigationBar: View {
    public let selectedTab: ToolTab
    public let onTabSelected: (ToolTab) -> Void

    public init(selectedTab: ToolTab, onTabSelected: @escaping (ToolTab) -> Void) {
        self.selectedTab = selectedTab
        self.onTabSelected = onTabSelected
    }

    public var body: some View {
        VStack(spacing: 0) {
            // Top thin separator
            Divider()
                .background(ColorTokens.borderSubtle)

            HStack {
                ForEach(ToolTab.allCases) { tab in
                    let isSelected = tab == selectedTab

                    Button(action: { onTabSelected(tab) }) {
                        VStack(spacing: 3) {
                            ZStack {
                                RoundedRectangle(cornerRadius: 12)
                                    .fill(isSelected ? ColorTokens.cherryPrimary.opacity(0.16) : Color.clear)
                                    .frame(width: 44, height: 28)

                                Image(systemName: tab.systemIcon)
                                    .font(.system(size: 16, weight: .semibold))
                                    .foregroundColor(isSelected ? ColorTokens.cherryPrimary : ColorTokens.textMuted)
                            }

                            Text(tab.rawValue)
                                .font(.system(size: 10.5, weight: isSelected ? .bold : .medium))
                                .foregroundColor(isSelected ? .white : ColorTokens.textSecondary)

                            // Active dot indicator
                            Circle()
                                .fill(isSelected ? ColorTokens.cherryPrimary : Color.clear)
                                .frame(width: 3, height: 3)
                        }
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 6)
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 8)
            .background(ColorTokens.bgDark)
        }
    }
}
