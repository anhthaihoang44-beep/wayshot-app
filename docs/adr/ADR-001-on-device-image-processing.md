---
id: ADR-001
title: Xử lý ảnh 100% on-device
status: Accepted
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: [ADR-003, ADR-004, ADR-009]
openQuestion: ""
decisionNote: "Quyết định xử lý on-device để đảm bảo quyền riêng tư và loại bỏ chi phí máy chủ."
history:
  - { date: 2026-10-20, from: null, to: Accepted }
---

## Bối cảnh
Filter, chỉnh màu, effect, crop, text, sticker đều là các thao tác xử lý đồ hoạ 2D, GPU điện thoại hiện nay hoàn toàn đáp ứng được real-time ở 60fps. Đồng thời ảnh người dùng mang tính riêng tư cao, việc tải ảnh lên máy chủ sẽ tốn chi phí băng thông và tiềm ẩn rủi ro lộ thông tin cá nhân.

## Quyết định
Mọi thao tác xử lý ảnh, áp bộ lọc, hiệu ứng và xuất file đều chạy 100% cục bộ trên phần cứng của thiết bị (On-Device). Ảnh gốc và ảnh đã chỉnh sửa không bao giờ rời khỏi máy.

## Hệ quả
- **Tích cực**: Không tốn chi phí máy chủ xử lý, app hoạt động hoàn toàn offline, cam kết bảo mật quyền riêng tư tuyệt đối cho người dùng.
- **Thách thức**: Hiệu năng phụ thuộc vào phần cứng từng thiết bị, đòi hỏi tối ưu hoá bộ nhớ chặt chẽ khi xử lý ảnh kích thước lớn.

## Phương án đã loại
- **Xử lý trên Cloud (Server-side rendering)**: Bị loại bỏ do tốn băng thông, độ trễ mạng cao và nguy cơ vi phạm quyền riêng tư của người dùng.
