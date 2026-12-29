# ShiftHealth — Theo dõi bước chân, giấc ngủ & nhắc ngủ cho người làm 3 ca

Ứng dụng Android Native (**Kotlin + Jetpack Compose + Material 3**, giao diện Dark Mode tiếng Việt) thiết kế riêng cho người làm việc 3 ca xoay vòng (`k1`, `k2`, `k3`, `Nghỉ`), tối ưu chạy nền bền bỉ trên **Xiaomi / Redmi (HyperOS / MIUI)**.

## Tính năng chính
- **Quản lý 3 ca xoay vòng**:
  - `k1`: 07:30 – 15:30
  - `k2`: 15:30 – 23:30
  - `k3`: 23:30 – 07:30 (vắt qua ngày hôm sau)
  - `Nghỉ` (Off)
  - Chọn nhanh ca Hôm nay / Ngày mai ngay trên màn hình chính, hoặc bật chế độ tự xoay 3 ngày/ca.
- **Đếm bước chân phần cứng (không dùng GPS)**:
  - Đọc trực tiếp từ cảm biến `Sensor.TYPE_STEP_COUNTER` siêu tiết kiệm pin.
  - Tự xử lý mốc 00:00 mỗi ngày và khôi phục số bước an toàn sau khi khởi động lại máy (`BOOT_COMPLETED`), không bao giờ âm hay mất bước.
- **Ước lượng giấc ngủ thông minh 24/7**:
  - Dịch vụ nền siêu nhẹ ghi nhận các phiên tắt màn hình kéo dài từ 3 giờ trở lên (tùy chỉnh 2–5 giờ).
  - **Loại trừ giờ làm việc**: tự động bỏ qua khoảng thời gian trùng khung giờ ca `k1`, `k2`, `k3` (tránh tính nhầm lúc cất điện thoại trong tủ/túi đi làm).
  - Hỗ trợ ngủ bù ban ngày sau ca đêm `k3`, cho phép **Thêm / Sửa / Xóa** phiên ngủ thủ công.
- **Nhắc nhở đi ngủ theo từng ca**:
  - Sử dụng `AlarmManager.setExactAndAllowWhileIdle()` báo chuẩn giờ ngay cả trong chế độ ngủ sâu (Doze).
  - Cài đặt giờ riêng cho từng ca (mặc định: chuẩn bị `k1` lúc `22:30`, sau `k2` lúc `00:30`, sau `k3` lúc `08:45`, ngày `Nghỉ` lúc `23:00`).

---

## Cách đẩy code lên GitHub và tải file APK về điện thoại

Bạn **không cần cài Android Studio** trên máy tính. GitHub Actions sẽ tự động biên dịch file `.apk` cho bạn.

### Bước 1: Tạo repository trên GitHub
1. Truy cập [github.com/new](https://github.com/new) và tạo một repository mới tên là `ShiftHealth` (để **Private** hoặc **Public** đều được).
2. Không cần tích chọn thêm README hay `.gitignore` vì thư mục dự án đã có sẵn.

### Bước 2: Đẩy mã nguồn lên nhánh `main`
Mở PowerShell / Terminal ngay trong thư mục `ShiftHealth` và chạy lần lượt các lệnh sau (thay `<TEN_GITHUB>` bằng username GitHub của bạn):

```bash
git init
git add .
git commit -m "Khoi tao ung dung ShiftHealth"
git branch -M main
git remote add origin https://github.com/<TEN_GITHUB>/ShiftHealth.git
git push -u origin main
```

### Bước 3: Tải file APK từ GitHub Actions
1. Vào repository trên GitHub → chọn tab **Actions**.
2. Chọn workflow **Build ShiftHealth Debug APK** vừa chạy (mất khoảng 2–4 phút cho lần đầu).
3. Khi thấy dấu tích xanh thành công, cuộn xuống mục **Artifacts** ở cuối trang và bấm tải **`ShiftHealth-debug-apk`**.
4. Giải nén file `.zip` vừa tải để lấy file `app-debug.apk`, chép sang điện thoại Xiaomi/Redmi và cài đặt (cho phép cài từ nguồn không xác định nếu máy hỏi).

*(Bạn cũng có thể vào tab **Actions → Build ShiftHealth Debug APK → Run workflow** bất cứ lúc nào để build lại thủ công.)*

---

## Lưu ý cấu hình lần đầu trên Xiaomi / Redmi (HyperOS)
Sau khi cài ứng dụng, vào tab **Cài đặt → Kiểm tra quyền hoạt động** trong ShiftHealth và bật đủ:
1. **Hoạt động thể chất** (đếm bước chân phần cứng).
2. **Thông báo** (hiển thị thanh trạng thái & chuông nhắc ngủ).
3. **Báo thức chính xác** (nhắc đúng giờ khi máy ngủ sâu).
4. **Bỏ tối ưu hóa pin** → chọn **Không hạn chế**.
5. Bật **Tự khởi chạy (Autostart)** và **Khóa đa nhiệm** (nhấn giữ thẻ ShiftHealth ở màn hình ứng dụng gần đây → bấm biểu tượng Ổ khóa) để HyperOS không tự tắt dịch vụ theo dõi nền.
