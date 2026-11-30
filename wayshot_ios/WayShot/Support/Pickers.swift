import SwiftUI
import UIKit
import PhotosUI
import UniformTypeIdentifiers

public struct PickedImageResult {
    public let image: UIImage
    public let fileURL: URL?

    public init(image: UIImage, fileURL: URL? = nil) {
        self.image = image
        self.fileURL = fileURL
    }
}

public struct CameraPickerView: UIViewControllerRepresentable {
    @Binding public var isPresented: Bool
    public let onImageCaptured: (PickedImageResult) -> Void

    public init(isPresented: Binding<Bool>, onImageCaptured: @escaping (PickedImageResult) -> Void) {
        self._isPresented = isPresented
        self.onImageCaptured = onImageCaptured
    }

    public func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }

    public func makeUIViewController(context: Context) -> UIImagePickerController {
        let picker = UIImagePickerController()
        if UIImagePickerController.isSourceTypeAvailable(.camera) {
            picker.sourceType = .camera
        } else {
            picker.sourceType = .photoLibrary
        }
        picker.delegate = context.coordinator
        return picker
    }

    public func updateUIViewController(_ uiViewController: UIImagePickerController, context: Context) {}

    public class Coordinator: NSObject, UIImagePickerControllerDelegate, UINavigationControllerDelegate {
        let parent: CameraPickerView

        init(_ parent: CameraPickerView) {
            self.parent = parent
        }

        public func imagePickerController(
            _ picker: UIImagePickerController,
            didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey: Any]
        ) {
            if let image = info[.originalImage] as? UIImage {
                let normalized = ImageIOHelper.normalizedUpOrientation(image)
                parent.onImageCaptured(PickedImageResult(image: normalized, fileURL: nil))
            }
            parent.isPresented = false
        }

        public func imagePickerControllerDidCancel(_ picker: UIImagePickerController) {
            parent.isPresented = false
        }
    }
}

public struct PhotoPickerView: UIViewControllerRepresentable {
    @Binding public var isPresented: Bool
    public let onImageSelected: (PickedImageResult) -> Void

    public init(isPresented: Binding<Bool>, onImageSelected: @escaping (PickedImageResult) -> Void) {
        self._isPresented = isPresented
        self.onImageSelected = onImageSelected
    }

    public func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }

    public func makeUIViewController(context: Context) -> PHPickerViewController {
        var configuration = PHPickerConfiguration()
        configuration.filter = .images
        configuration.selectionLimit = 1

        let picker = PHPickerViewController(configuration: configuration)
        picker.delegate = context.coordinator
        return picker
    }

    public func updateUIViewController(_ uiViewController: PHPickerViewController, context: Context) {}

    public class Coordinator: NSObject, PHPickerViewControllerDelegate {
        let parent: PhotoPickerView

        init(_ parent: PhotoPickerView) {
            self.parent = parent
        }

        public func picker(_ picker: PHPickerViewController, didFinishPicking results: [PHPickerResult]) {
            parent.isPresented = false
            guard let provider = results.first?.itemProvider else { return }

            if provider.hasItemConformingToTypeIdentifier(UTType.image.identifier) {
                provider.loadFileRepresentation(forTypeIdentifier: UTType.image.identifier) { url, _ in
                    if let sourceURL = url {
                        let tempURL = FileManager.default.temporaryDirectory
                            .appendingPathComponent("wayshot_src_\(UUID().uuidString)")
                            .appendingPathExtension(sourceURL.pathExtension.isEmpty ? "jpg" : sourceURL.pathExtension)
                        do {
                            try FileManager.default.copyItem(at: sourceURL, to: tempURL)
                            if let preview = ImageIOHelper.decodeDownsampledImage(from: tempURL, maxDimension: 1440) {
                                DispatchQueue.main.async {
                                    self.parent.onImageSelected(PickedImageResult(image: preview, fileURL: tempURL))
                                }
                                return
                            }
                        } catch {
                            // Fall through to loadObject fallback below
                        }
                    }
                    self.loadViaUIImageFallback(provider: provider)
                }
            } else {
                loadViaUIImageFallback(provider: provider)
            }
        }

        private func loadViaUIImageFallback(provider: NSItemProvider) {
            guard provider.canLoadObject(ofClass: UIImage.self) else { return }
            provider.loadObject(ofClass: UIImage.self) { image, _ in
                if let uiImage = image as? UIImage {
                    let normalized = ImageIOHelper.normalizedUpOrientation(uiImage)
                    DispatchQueue.main.async {
                        self.parent.onImageSelected(PickedImageResult(image: normalized, fileURL: nil))
                    }
                }
            }
        }
    }
}
