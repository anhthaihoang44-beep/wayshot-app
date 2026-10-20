---
id: ADR-009
title: Chiến lược preview, export và bộ nhớ
status: Accepted
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: [ADR-001, ADR-003, ADR-004]
openQuestion: ""
decisionNote: "Dùng Dual-Pipeline (Preview 1080p 60fps và Full-res export), giải phóng bitmap/texture ngay lập tức."
history:
  - { date: 2026-10-20, from: null, to: Accepted }
---

## Bối cảnh
Camera điện thoại chụp ảnh kích thước lớn (12MP, 48MP, 108MP). Một ảnh 12MP chiếm gần 50MB RAM; nếu xử lý liên tục nhiều layer trên ảnh gốc khi kéo slider sẽ gây lag và crash OOM trên các máy Android tầm trung.

## Quyết định
- **Preview**: Render trên ảnh downsample (cạnh dài 1080px–1440px) để giữ vững 60fps khi kéo thanh slider.
- **Export**: Render lại toàn bộ pipeline trên ảnh gốc với đầy đủ độ phân giải; chia tile rendering nếu ảnh quá lớn.
- **Bộ nhớ**: Giải phóng texture và bitmap trung gian ngay khi render xong.
- **Quyền truy cập**: Dùng `PHPickerViewController` (iOS) và `Android Photo Picker` (Android) để không cần xin quyền đọc toàn bộ thư viện ảnh.

## Hệ quả
- **Tích cực**: Preview siêu mượt 60fps, phòng chống 99% nguy cơ crash OOM, xin quyền tối thiểu thân thiện với người dùng.
- **Thách thức**: Một số hiệu ứng hạt (Grain, Sharpen, Blur) phụ thuộc mật độ pixel cần được nhân tỉ lệ scale tương ứng giữa bản preview và export.

## Phương án đã loại
- **Render trực tiếp trên ảnh gốc khi preview**: Bị loại vì gây sụt giảm khung hình nghiêm trọng và tràn bộ nhớ trên máy tầm trung.
