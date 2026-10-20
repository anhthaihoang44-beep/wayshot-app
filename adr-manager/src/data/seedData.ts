import { parseADR } from './parser.ts';
import { ADRDocument } from '../domain/types.ts';

export const SEED_RAW_FILES: Record<string, string> = {
  'ADR-001-on-device-image-processing.md': `---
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
`,

  'ADR-002-mvvm-clean-architecture.md': `---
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
`,

  'ADR-003-non-destructive-pipeline.md': `---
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
`,

  'ADR-004-platform-rendering-engine.md': `---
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
`,

  'ADR-005-shared-preset-format.md': `---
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
Mỗi preset là một file JSON: \`{ id, name, category, isPro, lutFile, defaultIntensity, adjustments: {...}, effects: [...] }\` kèm theo file LUT 3D. Mỗi asset có version và checksum SHA-256 để kiểm tra tính toàn vẹn.

## Hệ quả
- **Tích cực**: Thêm filter mới không cần phát hành lại bản cập nhật app, 2 nền tảng dùng chung 1 nguồn tài nguyên.
- **Thách thức**: Cần quy ước chặt chẽ về color space (sRGB) và công thức blend intensity để 2 nền tảng hiển thị màu sắc trùng khớp.

## Phương án đã loại
- **Hardcode giá trị filter trong mã nguồn từng platform**: Bị loại vì không thể cập nhật từ xa và tốn gấp đôi công sức maintain.
`,

  'ADR-006-remote-assets-cdn-cache-offline.md': `---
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
Đóng gói một bộ starter kit cơ bản trong app. Preset, sticker, font mới được tải từ CDN tĩnh (S3/Cloudflare R2) thông qua file \`manifest.json\`. Ứng dụng kiểm tra checksum SHA-256 trước khi lưu vào disk cache. Khi mất mạng, tự động dùng cache hoặc bộ đóng gói sẵn.

## Hệ quả
- **Tích cực**: Kích thước app nhẹ (<30MB), cập nhật nội dung tức thời, chi phí hạ tầng tĩnh gần như bằng 0.
- **Thách thức**: Cần xử lý cẩn trọng các trường hợp tải lỗi, mạng chập chờn và kiểm tra bản quyền asset trước khi đưa lên CDN.

## Phương án đã loại
- **Dynamic Backend API**: Bị loại vì phức tạp hoá hạ tầng không cần thiết đối với dữ liệu tĩnh chỉ đọc.
`,

  'ADR-007-in-app-purchase-pro-tier.md': `---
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
`,

  'ADR-008-analytics-crash-reporting.md': `---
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
`,

  'ADR-009-preview-export-memory-strategy.md': `---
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
- **Quyền truy cập**: Dùng \`PHPickerViewController\` (iOS) và \`Android Photo Picker\` (Android) để không cần xin quyền đọc toàn bộ thư viện ảnh.

## Hệ quả
- **Tích cực**: Preview siêu mượt 60fps, phòng chống 99% nguy cơ crash OOM, xin quyền tối thiểu thân thiện với người dùng.
- **Thách thức**: Một số hiệu ứng hạt (Grain, Sharpen, Blur) phụ thuộc mật độ pixel cần được nhân tỉ lệ scale tương ứng giữa bản preview và export.

## Phương án đã loại
- **Render trực tiếp trên ảnh gốc khi preview**: Bị loại vì gây sụt giảm khung hình nghiêm trọng và tràn bộ nhớ trên máy tầm trung.
`,
};

export function getSeedADRs(): ADRDocument[] {
  return Object.entries(SEED_RAW_FILES).map(([filename, raw]) => parseADR(raw, filename));
}
