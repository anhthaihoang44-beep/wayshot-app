import UIKit
import Photos

public enum PhotoLibrarySaver {

    public enum SaveError: LocalizedError {
        case permissionDenied
        case failedToCreateAsset
        case saveFailed(String)

        public var errorDescription: String? {
            switch self {
            case .permissionDenied:
                return "Photo library access permission denied. Enable Photos access in Settings."
            case .failedToCreateAsset:
                return "Could not create photo asset in library"
            case .saveFailed(let msg):
                return msg
            }
        }
    }

    public static func encodeToTemporaryFile(
        image: UIImage,
        format: ExportFormat = .jpeg,
        quality: Float = 0.95
    ) throws -> URL {
        let ext = format == .png ? "png" : "jpg"
        let tempDir = FileManager.default.temporaryDirectory
        let fileURL = tempDir.appendingPathComponent("WAYSHOT_\(Int(Date().timeIntervalSince1970))_\(UUID().uuidString.prefix(4)).\(ext)")

        let normalized = ImageIOHelper.normalizedUpOrientation(image)
        let data: Data?
        if format == .png {
            data = normalized.pngData()
        } else {
            data = normalized.jpegData(compressionQuality: CGFloat(quality))
        }

        guard let fileData = data else {
            throw SaveError.saveFailed("Failed to encode image data")
        }

        try fileData.write(to: fileURL, options: .atomic)
        return fileURL
    }

    public static func saveImageToGallery(
        image: UIImage,
        format: ExportFormat = .jpeg,
        quality: Float = 0.95
    ) async throws -> URL {
        let status = await PHPhotoLibrary.requestAuthorization(for: .addOnly)
        guard status == .authorized || status == .limited else {
            throw SaveError.permissionDenied
        }

        let fileURL = try encodeToTemporaryFile(image: image, format: format, quality: quality)

        try await PHPhotoLibrary.shared().performChanges {
            let request = PHAssetCreationRequest.forAsset()
            request.addResource(with: .photo, fileURL: fileURL, options: nil)
        }

        return fileURL
    }
}

public enum ExportFormat: String, CaseIterable, Identifiable {
    case jpeg = "JPEG"
    case png = "PNG"

    public var id: String { rawValue }
    public var label: String { rawValue }
    public var subtitle: String {
        switch self {
        case .jpeg: return "Standard"
        case .png: return "Lossless"
        }
    }
}
