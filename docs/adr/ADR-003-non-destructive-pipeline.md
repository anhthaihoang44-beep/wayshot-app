---
id: ADR-003
title: Pipeline chỉnh ảnh non-destructive
status: Accepted
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: [ADR-001, ADR-004, ADR-009]
openQuestion: ""
decisionNote: "Dùng danh sách thao tác có thứ tự và 2 stack để hỗ trợ hoàn tác Undo/Redo mượt mà."
history:
  - { date: 2026-10-20, from: null, to: Accepted }
---

## Bối cảnh
Người dùng thường xuyên thay đổi các thông số (kéo lại slider độ sáng, đổi filter, xoay crop). Việc ghi đè trực tiếp pixel lên ảnh gốc sẽ làm suy giảm chất lượng và không thể hoàn tác nhiều bước.

## Quyết định
Không ghi đè ảnh gốc. Phiên chỉnh sửa được lưu dưới dạng danh sách thao tác có thứ tự (EditOperation: Crop, Adjustments, Filter LUT, Effects, Overlays, Border). Preview và Export đều render lại từ ảnh gốc và danh sách này. Hỗ trợ Undo/Redo bằng 2 stack trạng thái.

## Hệ quả
- **Tích cực**: Hỗ trợ Undo/Redo nhiều bước, lưu và mở lại project draft dễ dàng, preview và export hoàn toàn nhất quán.
- **Thách thức**: Cần cố định thứ tự áp dụng và cơ chế cache kết quả trung gian để giữ 60fps.

## Phương án đã loại
- **Destructive editing (Ghi đè trực tiếp)**: Bị loại vì làm vỡ hạt điểm ảnh qua nhiều lần lưu và không thể Undo từng thao tác riêng rẽ.
