---
id: ADR-002
title: MVVM + Clean Architecture
status: Accepted
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: [ADR-003]
openQuestion: "Repo hiện tại đang dùng UIKit/XML hay SwiftUI/Compose; nếu khác thì quyết định migrate hay giữ nguyên?"
decisionNote: "Thống nhất áp dụng Clean Architecture 3 lớp: Domain, Data, Presentation cho cả 2 nền tảng."
history:
  - { date: 2026-10-20, from: null, to: Accepted }
---

## Bối cảnh
Dự án cần phát triển song song trên iOS và Android với logic xử lý chỉnh ảnh, pipeline thao tác và business logic tương đương. Cần kiến trúc mạch lạc để dễ bảo trì và viết Unit Test cho pipeline và ViewModel.

## Quyết định
Chia 3 tầng kiến trúc:
1. **Domain**: Chứa Entity, Use Case, Repository Interface; hoàn toàn độc lập với framework nền tảng.
2. **Data**: Triển khai Repository, xử lý nạp/lưu cache CDN và Billing.
3. **Presentation**: ViewModel quản lý state (StateFlow/Observable), kết hợp UI khai báo.

## Hệ quả
- **Tích cực**: Dễ viết Unit Test độc lập cho pipeline và ViewModel; 2 nền tảng cùng tư duy cấu trúc code.
- **Thách thức**: Cần viết nhiều boilerplate code hơn so với cấu trúc MVC truyền thống.

## Phương án đã loại
- **MVC truyền thống**: Bị loại vì dễ dẫn đến hiện tượng Massive View Controller / Massive Activity, khó test và khó bảo trì lâu dài.
