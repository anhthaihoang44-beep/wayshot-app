# WayShot iOS: Aesthetic DigiCam & Film Photo Editor

Bản iOS của **WayShot** được xây dựng đồng bộ 1:1 với bản Android (`wayshot_android`), tuân thủ chặt chẽ các Kiến trúc Quyết định (ADR):

- **Clean Architecture + MVVM** ([ADR-002](../../docs/adr/ADR-002-mvvm-clean-architecture.md)): Phân tách 3 tầng rõ ràng: `Domain`, `Data`, `UI`.
- **Pipeline Non-Destructive + Undo/Redo** ([ADR-003](../../docs/adr/ADR-003-non-destructive-pipeline.md)): `EditSession` lưu trữ chuỗi thao tác và stack lịch sử 30 bước hoàn tác.
- **Render Engine Đỉnh Cao** ([ADR-004](../../docs/adr/ADR-004-platform-rendering-engine.md)): Kết hợp **Metal Shaders** (`WayShotShaders.metal`) & **CoreImage Pipeline** (`WayShotCoreImagePipeline.swift`) cho hiệu ứng thời gian thực 60fps và headless export độ phân giải cao.
- **Định dạng Preset Dùng Chung** ([ADR-005](../../docs/adr/ADR-005-shared-preset-format.md)): Dùng chung 100% `presets_manifest.json` với bản Android.
- **Chiến lược Bộ nhớ & Quyền riêng tư** ([ADR-009](../../docs/adr/ADR-009-preview-export-memory-strategy.md)): Downsample preview (1080p–1440p) chống tràn RAM và dùng `PHPickerViewController` không yêu cầu quyền đọc toàn bộ thư viện ảnh.

---

## 📁 Cấu trúc Thư mục Đối chiếu với Android

| Thành phần | Android (`wayshot_android`) | iOS (`wayshot_ios`) | Chức năng |
| :--- | :--- | :--- | :--- |
| **App Entry** | `MainActivity.kt`, `WayShotApplication.kt` | `WayShotApp.swift` | Điểm khởi chạy ứng dụng |
| **Domain Models** | `Adjustments.kt` | `Adjustments.swift` | Brightness, Contrast, Saturation, Warmth, Sharpen, Highlights, Shadows |
| | `CropTransform.kt` | `CropTransform.swift` | AspectRatio (Original, 1:1, 4:5, 3:4, 9:16, 16:9, 1.91:1) & Vintage Frames |
| | `Curves.swift`, `HslAdjustment.swift` | `Curves.swift`, `HslAdjustment.swift` | Tone curves & Color channels |
| | `Effects.kt` | `Effects.swift` | Grain, Dust, Leaks, Glow, Chroma Prism, VHS |
| | `EditSession.kt` | `EditSession.swift` | Non-destructive Undo/Redo stack (30 bước) |
| | `Preset.kt` | `Preset.swift` | Model filter máy ảnh cổ điển |
| **Data Layer** | `PresetRepositoryImpl.kt` | `PresetRepositoryImpl.swift` | Nạp `presets_manifest.json` |
| | `SampleImageGenerator.kt` | `SampleImageGenerator.swift` | Sinh ảnh mẫu hoàng hôn aesthetic |
| | `ImageDecoderHelper.kt` | `ImageIOHelper.swift` | Downsampling preview & full-res decoding |
| | `MediaStoreSaver.kt` | `PhotoLibrarySaver.swift` | Lưu ảnh vào Album "WayShot" |
| **Shader & Render** | `Shaders.kt` (OpenGL ES) | `WayShotShaders.metal` & `WayShotCoreImagePipeline.swift` | Thuật toán Chroma, Hạt Film, VHS, Màu sắc khớp 100% |
| | `HeadlessGLExporter.kt` | `HeadlessImageExporter.swift` | Render FBO xuất ảnh gốc độ phân giải cao |
| **UI Components** | `TopActionBar.kt` | `TopActionBar.swift` | Header Pro Studio, Undo/Redo, Split, RAW, Export |
| | `AestheticSlider.kt` | `AestheticSlider.swift` | Slider thẩm mỹ có badge chạm để reset |
| | `PresetStrip.kt` | `PresetStrip.swift` | Thanh filter máy ảnh có vòng mô phỏng ống kính & badge PRO |
| | `AdjustmentsPanel.kt` | `AdjustmentsPanel.swift` | Bảng chỉnh thông số ánh sáng, màu sắc |
| | `EffectsPanel.kt` | `EffectsPanel.swift` | Bảng hiệu ứng hoài cổ Grain, VHS, Chroma |
| | `BorderCropPanel.kt` | `BorderCropPanel.swift` | Khung ảnh Polaroid, Film Strip, Khung tối giản |
| | `ToolNavigationBar.kt` | `ToolNavigationBar.swift` | Thanh điều hướng công cụ dưới cùng |
| | `ExportDialog.kt` | `ExportDialog.swift` | Hộp thoại chọn format (JPEG/PNG) & chất lượng |
| **Screens** | `EditorScreen.kt` | `EditorView.swift` | Màn hình Canvas chỉnh ảnh, Split Before/After, LED Date Stamp |
| | `StudioHomeScreen` | `StudioHomeView.swift` | Màn hình Studio Home khi chưa chọn ảnh |
| **Theme** | `Color.kt`, `Theme.kt` | `ColorTokens.swift`, `TypographyTokens.swift` | Bảng màu Cherry Crimson, Cyber Y2K, Dark Mode |

---

## 🚀 Hướng Dẫn Mở Dự Án

### 1. Mở bằng Xcode
Double click vào `WayShot.xcodeproj` để mở dự án trực tiếp trong Xcode:
```bash
open wayshot_ios/WayShot.xcodeproj
```

### 2. Sử dụng Swift Package Manager (SPM)
Dự án có sẵn `Package.swift`, có thể build hoặc chạy unit tests độc lập:
```bash
cd wayshot_ios
swift test
```
