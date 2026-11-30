import UIKit
import ImageIO

public enum ImageIOHelper {

    /// Normalizes any UIImage orientation (.right, .left, .down, mirrored) to canonical .up sRGB pixels.
    public static func normalizedUpOrientation(_ image: UIImage) -> UIImage {
        if image.imageOrientation == .up, image.cgImage != nil {
            return image
        }
        let size = image.size
        guard size.width > 0, size.height > 0 else { return image }

        let format = UIGraphicsImageRendererFormat()
        format.scale = 1.0
        format.opaque = false
        let renderer = UIGraphicsImageRenderer(size: size, format: format)
        return renderer.image { _ in
            image.draw(in: CGRect(origin: .zero, size: size))
        }
    }

    /// Decodes a downsampled preview image (max side 1080 - 1440px) with EXIF transform baked in (ADR-009).
    public static func decodeDownsampledImage(from url: URL, maxDimension: CGFloat = 1440) -> UIImage? {
        let sourceOptions = [kCGImageSourceShouldCache: false] as CFDictionary
        guard let source = CGImageSourceCreateWithURL(url as CFURL, sourceOptions) else {
            if let fallback = UIImage(contentsOfFile: url.path) {
                return downsample(image: fallback, maxDimension: maxDimension)
            }
            return nil
        }

        let downsampleOptions = [
            kCGImageSourceCreateThumbnailFromImageAlways: true,
            kCGImageSourceShouldCacheImmediately: true,
            kCGImageSourceCreateThumbnailWithTransform: true,
            kCGImageSourceThumbnailMaxPixelSize: maxDimension
        ] as [CFString: Any] as CFDictionary

        guard let downsampledImage = CGImageSourceCreateThumbnailAtIndex(source, 0, downsampleOptions) else {
            if let fallback = UIImage(contentsOfFile: url.path) {
                return downsample(image: fallback, maxDimension: maxDimension)
            }
            return nil
        }

        return UIImage(cgImage: downsampledImage, scale: 1.0, orientation: .up)
    }

    /// Decodes a downsampled preview image from UIImage, always normalizing orientation to .up.
    public static func downsample(image: UIImage, maxDimension: CGFloat = 1440) -> UIImage {
        let size = image.size
        let maxSide = max(size.width, size.height)
        guard maxSide > 0 else { return image }

        guard maxSide > maxDimension else {
            return normalizedUpOrientation(image)
        }

        let scale = maxDimension / maxSide
        let targetSize = CGSize(width: max(1, round(size.width * scale)), height: max(1, round(size.height * scale)))

        let format = UIGraphicsImageRendererFormat()
        format.scale = 1.0
        format.opaque = false
        let renderer = UIGraphicsImageRenderer(size: targetSize, format: format)
        return renderer.image { _ in
            image.draw(in: CGRect(origin: .zero, size: targetSize))
        }
    }

    /// Decodes a full-resolution image for export with EXIF orientation baked in (ADR-009),
    /// safely capping ultra-high dimensions to Metal's max safe texture size (4096px) to avoid OOM on mobile.
    public static func decodeFullResolutionImage(from url: URL, maxExportDimension: CGFloat = 4096) -> UIImage? {
        let sourceOptions = [kCGImageSourceShouldCache: false] as CFDictionary
        guard let source = CGImageSourceCreateWithURL(url as CFURL, sourceOptions) else {
            if let fallback = UIImage(contentsOfFile: url.path) {
                return downsample(image: fallback, maxDimension: maxExportDimension)
            }
            return nil
        }

        let options = [
            kCGImageSourceCreateThumbnailFromImageAlways: true,
            kCGImageSourceShouldCacheImmediately: true,
            kCGImageSourceCreateThumbnailWithTransform: true,
            kCGImageSourceThumbnailMaxPixelSize: maxExportDimension
        ] as [CFString: Any] as CFDictionary

        if let oriented = CGImageSourceCreateThumbnailAtIndex(source, 0, options) {
            return UIImage(cgImage: oriented, scale: 1.0, orientation: .up)
        }

        if let fallback = UIImage(contentsOfFile: url.path) {
            return downsample(image: fallback, maxDimension: maxExportDimension)
        }
        return nil
    }
}
