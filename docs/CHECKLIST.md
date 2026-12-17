# Checklist giao nộp — IT3180, Nhóm [__] — BlueMoon

Bảng này điền theo mẫu `20261_IT3180_Nhom_XX_Checklist_Template`. Số liệu đếm trên mã nguồn và tài liệu hiện có trong repo ngày 17/12/2026.

**Các cột thành viên (TV1–TV4) để trống có chủ đích.** Mẫu yêu cầu ghi mỗi người làm bao nhiêu và dẫn mã commit. Repo hiện mới có 1 commit khởi tạo, nên nhóm cần tự commit phần việc của từng người (mỗi người commit các file mình phụ trách) rồi điền số và mã commit vào. Không nên điền số liệu không có commit chứng minh.

Thay tên thành viên vào hàng tiêu đề: TV1 = …, TV2 = …, TV3 = …, TV4 = ….

| STT | Đầu mục | Yêu cầu | Đã xong | Tỷ lệ | TV1 | TV2 | TV3 | TV4 | Ghi chú | Link sản phẩm |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Product Vision | 1 | 1 | 100% | | | | | Tầm nhìn, đối tượng, vấn đề, phạm vi v1.0/v2.0, chỉ số thành công | [docs/01_PRODUCT_VISION.md](01_PRODUCT_VISION.md) |
| 2 | Product Backlog | 1 | 1 | 100% | | | | | 24 PBI (23 làm, PBI-24 xuất `.xlsx` để Won't), có ưu tiên MoSCoW, story point, sprint, bảng PBI → lớp | [docs/02_PRODUCT_BACKLOG.md](02_PRODUCT_BACKLOG.md) |
| 3 | Sprint Backlogs | 2 | 2 | 100% | | | | | Sprint 1 (v1.0 lõi) và Sprint 2 (v2.0 mở rộng): bảng công việc, DoD, review, retrospective. T2.10 ghi "Chưa thực hiện", T2.14 ghi "Một phần" | [docs/04_SPRINT_BACKLOG.md](04_SPRINT_BACKLOG.md) |
| 4 | User Stories | 34 | 34 | 100% | | | | | 34 US (US-01..34) trong 8 Epic, mỗi US có tiêu chí chấp nhận | [docs/03_USER_STORIES.md](03_USER_STORIES.md) |
| 5 | Prototype / Wireframe | 24 | 24 | 100% | | | | | 24 màn hình M-01..M-24, kèm 18 ảnh chụp từ ứng dụng chạy thật (không phải bản vẽ) | [docs/07_PROTOTYPE_SCREENS.md](07_PROTOTYPE_SCREENS.md), [docs/screenshots/](screenshots/) |
| 6 | UML Diagrams | 6 loại | 6 | 100% | | | | | Mermaid, hiển thị trực tiếp trên GitHub; đã kiểm tra cú pháp toàn bộ | [docs/diagrams/](diagrams/) |
| | — Use Case | 1 | 1 | 100% | | | | | 3 tác nhân (Trưởng ban, Kế toán, hệ thống) | [use-case.md](diagrams/use-case.md) |
| | — Activity | 6 | 6 | 100% | | | | | Đăng nhập, tạo khoản thu, nộp tiền, huỷ phiếu, biến động, thống kê | [activity.md](diagrams/activity.md) |
| | — Class | 7 | 7 | 100% | | | | | Theo tầng: model, dao, service, view | [class.md](diagrams/class.md) |
| | — Sequence | 5 | 5 | 100% | | | | | Gồm luồng nộp tiền có khoá `GET_LOCK` + `FOR UPDATE` | [sequence.md](diagrams/sequence.md) |
| | — Component | 2 | 2 | 100% | | | | | | [component.md](diagrams/component.md) |
| | — Deployment | 1 | 1 | 100% | | | | | Máy trạm Java 17 + MySQL 8 | [deployment.md](diagrams/deployment.md) |
| 7 | Database ERD | 1 | 1 | 100% | | | | | 12 bảng, khớp `database/01_schema.sql` | [diagrams/erd.md](diagrams/erd.md), [database/](../database/) |
| 8 | Test plan | 1 | 1 | 100% | | | | | Phạm vi, chiến lược, môi trường, tiêu chí dừng | [test/TEST_PLAN.md](test/TEST_PLAN.md) |
| | Functional test case | 115 | 115 | 100% | | | | | 115/138 ca trong TEST_CASES chạy tự động, đều đạt; mỗi ca dẫn tới mã IT tương ứng | [test/TEST_CASES.md](test/TEST_CASES.md) |
| | Unit test (tự động) | 105 | 105 | 100% | | | | | `KiemThuNghiepVu`, không cần CSDL, 12 nhóm | [KiemThuNghiepVu.java](../src/test/java/com/bluemoon/KiemThuNghiepVu.java) |
| | Integration test (tự động) | 272 | 272 | 100% | | | | | `KiemThuTichHop`, chạy trên MySQL thật, gồm nộp tiền đồng thời; đạt 3 lần liên tiếp | [KiemThuTichHop.java](../src/test/java/com/bluemoon/KiemThuTichHop.java) |
| | UI test case | 23 | 0 | 0% | | | | | 23 ca giao diện có kịch bản nhưng **chưa chạy thủ công** | [test/TEST_CASES.md](test/TEST_CASES.md) |
| | Test scenario | 5 | 0 | 0% | | | | | 5 kịch bản đầu-cuối KB-01..05, **chưa chạy** | [test/TEST_SCENARIOS.md](test/TEST_SCENARIOS.md) |
| | Test data | 1 | 1 | 100% | | | | | Dữ liệu mẫu 9 hộ, 15 nhân khẩu, xe, hoá đơn; không chứa thông tin người thật | [test/TEST_DATA.md](test/TEST_DATA.md), [02_du_lieu_mau.sql](../database/02_du_lieu_mau.sql) |
| 9 | Báo cáo kiểm thử | 1 | 1 | 100% | | | | | Lần đầu 250/261 (11 lỗi) → sau sửa 272/272 | [test/TEST_REPORT.md](test/TEST_REPORT.md) |
| | Bug report | 1 | 1 | 100% | | | | | 15 lỗi, tất cả đã sửa (chờ commit); 14 lỗi có ca kiểm thử chứng minh, BUG-13 (rollback) mới kiểm bằng đọc mã | [test/BUG_REPORT.md](test/BUG_REPORT.md) |
| | Evidence | 1 | 1 | 100% | | | | | Log đầu ra của hai bộ kiểm thử | [test/ket_qua/](test/ket_qua/) |
| | Regression checklist | 1 | 1 | 100% | | | | | | [test/REGRESSION_CHECKLIST.md](test/REGRESSION_CHECKLIST.md) |
| 10 | Design pattern | | | | | | | | Chỉ ghi mẫu có thật trong code, kèm tên lớp | [docs/05_DESIGN_PATTERNS.md](05_DESIGN_PATTERNS.md) |
| | — Layered / MVC | 1 | 1 | 100% | | | | | `view → service → dao → MySQL`, SQL chỉ nằm trong `dao` | |
| | — DAO | 12 | 12 | 100% | | | | | 12 lớp `*DAO` | `src/main/java/com/bluemoon/dao/` |
| | — Template Method | 1 | 1 | 100% | | | | | `BangModel<T>` với 12 lớp con | `view/table/` |
| | — Observer | 1 | 1 | 100% | | | | | Listener Swing (đổi tab, chọn dòng) | |
| | — Command | 1 | 1 | 100% | | | | | `ViecNen` + `UiUtil.chayNen` | |
| | — Unit of Work / Transaction | 1 | 1 | 100% | | | | | `DatabaseConnection.giaoDich` | |
| | — Singleton, Simple Factory, Strategy | 3 | 3 | — | | | | | Chỉ là **biến thể** (lớp tĩnh, hàm tạo widget, bảng chọn theo cách tính); tài liệu ghi rõ | |
| 11 | Traceability matrix | 1 | 1 | 100% | | | | | PBI ↔ US ↔ lớp ↔ ca kiểm thử | [docs/09_TRACEABILITY_MATRIX.md](09_TRACEABILITY_MATRIX.md) |
| | Deployment Guide | 1 | 1 | 100% | | | | | Cài JDK/MySQL, nạp CSDL, cấu hình `db.properties`, chạy jar, xử lý lỗi | [docs/06_DEPLOYMENT_GUIDE.md](06_DEPLOYMENT_GUIDE.md) |
| | Source code + Build | 1 | 1 | 100% | | | | | `mvn clean package` ra `target/bluemoon.jar` (gồm driver MySQL) | [pom.xml](../pom.xml) |
| | Môi trường Deploy | 1 | 1 | 100% | | | | | Ứng dụng desktop: chạy trên máy trạm + MySQL 8 cục bộ hoặc trong mạng LAN | [docs/06_DEPLOYMENT_GUIDE.md](06_DEPLOYMENT_GUIDE.md) |
| | DB + account | 1 | 1 | 100% | | | | | Script tạo bảng + dữ liệu mẫu; tài khoản mẫu ghi trong README. **Cần đổi mật khẩu mặc định trước khi dùng thật** | [database/](../database/), [README.md](../README.md) |
| | Link demo + account | 1 | — | Không áp dụng | | | | | Ứng dụng desktop Java Swing, không có bản web để đưa link. Thay bằng video demo (mục 15) | |
| 12 | Hoàn thành theo PBI — Sprint 1 | 18 | 18 | 100% | | | | | PBI-01..07, PBI-09..19 | [04_SPRINT_BACKLOG.md](04_SPRINT_BACKLOG.md) |
| | Hoàn thành theo PBI — Sprint 2 | 5 | 5 | 100% | | | | | PBI-08, PBI-20, PBI-21, PBI-22, PBI-23 | [04_SPRINT_BACKLOG.md](04_SPRINT_BACKLOG.md) |
| 13 | Tổng hợp nhiệm vụ kỹ thuật | | | | | | | | Đếm trên mã nguồn hiện tại | |
| | — Tầng nghiệp vụ (service) + DAO | | | | | | | | 6 service, 12 DAO | `service/`, `dao/` |
| | — Giao diện | 9 tab | 9 | 100% | | | | | 41 file trong `view/` (panel, dialog, table model) | `view/` |
| | — Thiết kế CSDL | 12 bảng | 12 | 100% | | | | | Có khoá ngoại, ràng buộc UNIQUE, CHECK | [01_schema.sql](../database/01_schema.sql) |
| | — Viết tài liệu | | | | | | | | README + 9 tài liệu `docs/` + 7 file sơ đồ + 7 tài liệu kiểm thử | [docs/](.) |
| | — Kiểm thử | 377 | 377 | 100% | | | | | 105 unit + 272 tích hợp, đều đạt | [test/](test/) |
| 14 | Slide trình bày | 1 | 1 | 100% | | | | | 14 slide; điền tên nhóm và thành viên ở slide bìa | (file PDF gửi kèm) |
| 15 | Video demo | 1 | 0 | 0% | | | | | Mới có kịch bản quay; **chưa quay** | [docs/08_VIDEO_DEMO_SCRIPT.md](08_VIDEO_DEMO_SCRIPT.md) |

## Việc nhóm còn phải tự làm

1. Commit theo từng thành viên, rồi điền các cột TV1–TV4 và mã commit.
2. Điền số nhóm, tên thành viên ở đây, trên slide bìa và trong README.
3. Chạy các ca giao diện và 5 kịch bản đầu-cuối, ghi kết quả vào TEST_CASES / TEST_REPORT.
4. Quay video theo kịch bản và gắn link vào mục 15.
5. Đổi mật khẩu mặc định của tài khoản mẫu trước khi demo cho người ngoài nhóm.
