---
id: ADR-004
title: Công nghệ render theo nền tảng
status: Proposed
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: [ADR-001, ADR-005, ADR-009]
openQuestion: "Android: chốt OpenGL ES hay AGSL? minSdk hiện tại là bao nhiêu?"
decisionNote: ""
history:
  - { date: 2026-10-20, from: null, to: Proposed }
---

## Bối cảnh
Xử lý ảnh aesthetic yêu cầu render thời gian thực 60fps khi kéo slider. iOS có Core Image và Metal được tối ưu sâu. Phía Android, RenderScript đã bị deprecated từ Android 12, trong khi AGSL chỉ hỗ trợ API 33+.

## Quyết định
- **iOS**: Dùng Core Image làm chính (CIFilter, CIColorCube cho LUT), kết hợp Metal custom kernel cho effect đặc thù (VHS, prism, chroma), hiển thị qua MTKView.
- **Android**: Đề xuất dùng OpenGL ES với custom GLSL shaders (LUT 3D, curves, HSL, effects). Không dùng RenderScript.

## Hệ quả
- **Tích cực**: Khai thác tối đa GPU phần cứng trên cả 2 nền tảng.
- **Thách thức**: Hai nền tảng dùng 2 engine khác nhau có nguy cơ lệch màu, cần bộ ảnh tham chiếu để so sánh output.

## Phương án đã loại
- **RenderScript trên Android**: Bị loại vì đã bị Google khai tử từ API 31 và gây crash trên các thiết bị mới.
