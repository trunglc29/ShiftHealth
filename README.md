# ShiftHealth — Quản lý 3 ca, Bước chân, Giấc ngủ & Tự chủ (VI / EN / 中文)

Ứng dụng Android Native (**Kotlin + Jetpack Compose + Material 3**, Dark Mode dịu mắt, đa ngôn ngữ **Tiếng Việt / English / 简体中文**) dành cho người làm việc 3 ca xoay vòng (`k1`, `k2`, `k3`, `Nghỉ`), tối ưu chạy nền bền bỉ trên **Xiaomi / Redmi (HyperOS / MIUI)**.

## Tính năng chính
1. **Quản lý 3 ca xoay vòng (`k1`, `k2`, `k3`, `Nghỉ`)**:
   - `k1`: 07:30 – 15:30 | `k2`: 15:30 – 23:30 | `k3`: 23:30 – 07:30 (vắt qua hôm sau) | `Nghỉ`.
   - Chọn nhanh ca Hôm nay / Ngày mai trên màn hình chính hoặc bật chế độ tự động xoay 3 ngày/ca.
2. **Đếm bước chân phần cứng (không dùng GPS)**:
   - Dùng `Sensor.TYPE_STEP_COUNTER` tiết kiệm pin tối đa, tự xử lý mốc 00:00 và khôi phục an toàn sau khi khởi động lại máy (`BOOT_COMPLETED`).
3. **Theo dõi giấc ngủ thông minh 24/7**:
   - Nhận diện phiên tắt màn hình liên tục (ngưỡng tùy chỉnh 2–5 giờ), **tự động loại trừ khung giờ ca làm việc**, hỗ trợ ngủ bù ban ngày sau ca `k3`, cho phép Thêm / Sửa / Xóa thủ công.
4. **Nhắc nhở đi ngủ chuẩn giờ theo ca**:
   - Sử dụng `AlarmManager.setExactAndAllowWhileIdle()` xuyên chế độ ngủ sâu (Doze), cài giờ riêng cho từng ca.
5. **Tab Tự chủ (Discipline / 自律)**:
   - Bộ đếm thời gian thực (`Ngày : Giờ : Phút : Giây`), cho phép sửa mốc bắt đầu bất cứ lúc nào.
   - Chế độ **Định tâm (Calm Mode)** với vòng tròn hít thở 4-7-8 (60 giây) và kho **38 câu châm ngôn cổ thư & YHCT** đa ngôn ngữ (*Thọ Khang Bảo Giám*, *Dục Hải Hồi Cuồng*, *Hoàng Đế Nội Kinh*, *Bị Cấp Thiên Kim Yếu Phương* & cổ nhân).
   - Hệ thống **12 mốc thành tích** (1 ngày → 1000 ngày) phân biệt rõ mốc đạt ở chuỗi hiện tại và mốc đã từng chinh phục trong lịch sử.
   - Hỗ trợ **Nhập lịch sử nhanh (Bulk Import)** từ Iron Will (dán văn bản hoặc chọn file `.txt`, hỗ trợ tự nạp `assets/iron_will_history.txt` nếu có), tìm kiếm & lọc theo năm, Thêm / Sửa / Xóa bản ghi.
6. **Đa ngôn ngữ tức thì & Sao lưu JSON**:
   - Chuyển đổi trực tiếp giữa **Tiếng Việt**, **English**, **中文 (简体)** trong Cài đặt.
   - Room Database Migration an toàn (`v1 → v2`) + **Xuất / Khôi phục toàn bộ dữ liệu ra file JSON** qua Storage Access Framework.

---

## Tải file APK từ GitHub Actions
1. Vào tab **Actions** trên repository GitHub → chọn workflow **Build ShiftHealth Debug APK**.
2. Mở lần build thành công mới nhất (dấu tích xanh) → cuộn xuống mục **Artifacts** → tải **`ShiftHealth-debug-apk`**.
3. Giải nén file `.zip`, chép `app-debug.apk` sang điện thoại Xiaomi/Redmi và cài đặt.

## Lưu ý cấu hình trên Xiaomi / Redmi (HyperOS)
Vào tab **Cài đặt → Kiểm tra quyền hoạt động** để bật đủ:
1. **Hoạt động thể chất** (đếm bước phần cứng).
2. **Thông báo** (thanh trạng thái & chuông nhắc ngủ).
3. **Báo thức chính xác** (nhắc ngủ đúng phút).
4. **Bỏ tối ưu hóa pin** → chọn **Không hạn chế**.
5. Bật **Tự khởi chạy (Autostart)** và **Khóa đa nhiệm** (nhấn giữ thẻ ShiftHealth trong Ứng dụng gần đây → bấm biểu tượng Ổ khóa).
