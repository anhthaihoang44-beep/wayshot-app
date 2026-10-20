---
id: ADR-006
title: Asset từ xa qua CDN, cache, fallback offline
status: Accepted
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: [ADR-005]
openQuestion: ""
decisionNote: "Dùng Static CDN với manifest.json, cache đĩa và fallback gói starter kit có sẵn trong app."
history:
  - { date: 2026-10-20, from: null, to: Accepted }
---

## Bối cảnh
Preset, sticker, font chữ aesthetic liên tục thay đổi theo trend. Nếu nhúng toàn bộ vào ứng dụng sẽ khiến app rất nặng (>100MB) và mỗi lần thêm mới phải đợi Apple/Google xét duyệt.

## Quyết định
Đóng gói một bộ starter kit cơ bản trong app. Preset, sticker, font mới được tải từ CDN tĩnh (S3/Cloudflare R2) thông qua file `manifest.json`. Ứng dụng kiểm tra checksum SHA-256 trước khi lưu vào disk cache. Khi mất mạng, tự động dùng cache hoặc bộ đóng gói sẵn.

## Hệ quả
- **Tích cực**: Kích thước app nhẹ (<30MB), cập nhật nội dung tức thời, chi phí hạ tầng tĩnh gần như bằng 0.
- **Thách thức**: Cần xử lý cẩn trọng các trường hợp tải lỗi, mạng chập chờn và kiểm tra bản quyền asset trước khi đưa lên CDN.

## Phương án đã loại
- **Dynamic Backend API**: Bị loại vì phức tạp hoá hạ tầng không cần thiết đối với dữ liệu tĩnh chỉ đọc.
