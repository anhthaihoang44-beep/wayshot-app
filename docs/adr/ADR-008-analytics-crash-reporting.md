---
id: ADR-008
title: Analytics và Crash reporting
status: Accepted
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: [ADR-001, ADR-007]
openQuestion: ""
decisionNote: "Dùng Firebase Analytics & Crashlytics, chỉ gửi sự kiện ẩn danh, tuyệt đối không gửi ảnh và EXIF."
history:
  - { date: 2026-10-20, from: null, to: Accepted }
---

## Bối cảnh
Cần phát hiện sớm các sự cố văng app (crash), lỗi biên dịch shader trên các dòng GPU khác nhau, cũng như đo lường các tính năng được người dùng yêu thích để cải thiện sản phẩm.

## Quyết định
Tích hợp Firebase Analytics và Firebase Crashlytics. Chỉ gửi sự kiện ẩn danh (preset được dùng, export thành công/thất bại, paywall interaction), tuyệt đối không gửi ảnh người dùng, thumbnail hoặc metadata EXIF vị trí.

## Hệ quả
- **Tích cực**: Nắm bắt nhanh lỗi crash trên các thiết bị đặc thù, tuân thủ 100% chính sách quyền riêng tư của Apple và Google.
- **Thách thức**: Cần cấu hình và khai báo cẩn thận mục App Privacy Label và Data Safety.

## Phương án đã loại
- **Tự lưu log trên server riêng**: Bị loại vì phức tạp hoá hạ tầng và không có công cụ phân tích stack trace mạnh như Crashlytics.
