---
id: ADR-005
title: Định dạng preset dùng chung (JSON + LUT)
status: Proposed
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: [ADR-004, ADR-006]
openQuestion: "LUT dùng PNG strip hay .cube? Kích thước chuẩn là bao nhiêu?"
decisionNote: ""
history:
  - { date: 2026-10-20, from: null, to: Proposed }
---

## Bối cảnh
Cần cơ chế mô tả filter aesthetic để một preset có thể dùng chung 100% giữa iOS và Android mà không phải viết lại code shader thủ công.

## Quyết định
Mỗi preset là một file JSON: `{ id, name, category, isPro, lutFile, defaultIntensity, adjustments: {...}, effects: [...] }` kèm theo file LUT 3D. Mỗi asset có version và checksum SHA-256 để kiểm tra tính toàn vẹn.

## Hệ quả
- **Tích cực**: Thêm filter mới không cần phát hành lại bản cập nhật app, 2 nền tảng dùng chung 1 nguồn tài nguyên.
- **Thách thức**: Cần quy ước chặt chẽ về color space (sRGB) và công thức blend intensity để 2 nền tảng hiển thị màu sắc trùng khớp.

## Phương án đã loại
- **Hardcode giá trị filter trong mã nguồn từng platform**: Bị loại vì không thể cập nhật từ xa và tốn gấp đôi công sức maintain.
