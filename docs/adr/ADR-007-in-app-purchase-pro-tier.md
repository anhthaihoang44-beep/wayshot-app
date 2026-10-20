---
id: ADR-007
title: Thanh toán và gói Pro
status: Proposed
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: [ADR-005, ADR-008]
openQuestion: "Dùng RevenueCat hay tự tích hợp StoreKit 2 + Google Play Billing?"
decisionNote: ""
history:
  - { date: 2026-10-20, from: null, to: Proposed }
---

## Bối cảnh
WayShot kinh doanh theo mô hình Freemium (mở khoá Pro presets, curves, HSL không giới hạn, export full-resolution). Cần giải pháp xử lý In-App Purchase trên cả iOS và Android kèm đồng bộ quyền lợi.

## Quyết định
Đề xuất sử dụng RevenueCat SDK để bọc StoreKit 2 và Google Play Billing, tự động xác thực receipt trên server an toàn và hỗ trợ đồng bộ trạng thái thuê bao đa nền tảng.

## Hệ quả
- **Tích cực**: Tiết kiệm thời gian xây dựng backend xác thực receipt, đồng nhất code giữa 2 nền tảng, có dashboard theo dõi chỉ số MRR.
- **Thách thức**: Thêm dependency bên thứ 3 và phát sinh phí dịch vụ khi doanh thu vượt ngưỡng miễn phí của RevenueCat.

## Phương án đã loại
- **Tự dựng backend xác thực receipt**: Bị loại vì chi phí duy trì server và rủi ro bảo mật cao đối với app quy mô nhỏ đến vừa.
