# WayShot: Architecture Decision Records (ADR)

Tập hợp các quyết định kiến trúc cốt lõi cho ứng dụng **WayShot: Aesthetic Photo Editor** (iOS & Android).

| Mã ADR | Tiêu đề | Trạng thái | Nền tảng áp dụng |
| :--- | :--- | :--- | :--- |
| [ADR-001](ADR-001-on-device-image-processing.md) | Xử lý ảnh 100% on-device | **Accepted** | iOS / Android |
| [ADR-002](ADR-002-mvvm-clean-architecture.md) | MVVM + Clean Architecture | **Accepted** (Chờ xác nhận UI Toolkit) | iOS / Android |
| [ADR-003](ADR-003-non-destructive-pipeline.md) | Pipeline chỉnh ảnh non-destructive & Undo/Redo | **Accepted** | iOS / Android |
| [ADR-004](ADR-004-platform-rendering-engine.md) | Công nghệ render theo nền tảng (Core Image/Metal vs OpenGL ES) | **Accepted** (iOS) / **Cần xác nhận** (Android) | iOS / Android |
| [ADR-005](ADR-005-shared-preset-format.md) | Định dạng preset dùng chung (JSON + LUT 3D) | **Accepted** (Chờ chốt format LUT) | iOS / Android |
| [ADR-006](ADR-006-remote-assets-cdn-cache-offline.md) | Quản lý Asset từ xa qua CDN, Cache cục bộ & Fallback offline | **Accepted** | iOS / Android |
| [ADR-007](ADR-007-in-app-purchase-pro-tier.md) | Thanh toán và gói Pro (RevenueCat vs Native StoreKit/Billing) | **Proposed / Cần xác nhận** | iOS / Android |
| [ADR-008](ADR-008-analytics-crash-reporting.md) | Analytics & Crash Reporting (Firebase) | **Accepted** | iOS / Android |
| [ADR-009](ADR-009-preview-export-memory-strategy.md) | Chiến lược Preview, Export độ phân giải cao & Quản lý bộ nhớ | **Accepted** | iOS / Android |

---

### Quy tắc chuyển trạng thái ADR
- Không viết code tính năng cho đến khi các ADR đều ở trạng thái **Accepted**.
- Các điểm đánh dấu **[Cần xác nhận]** cần được đối chiếu thực tế và được Product Owner / Tech Lead phê duyệt.
