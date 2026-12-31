# ShiftHealth — Quản lý 3 ca, Giấc ngủ Offline, Luyện tập & Tự chủ (VI / EN / 中文)

Ứng dụng Android Native (**Kotlin + Jetpack Compose + Material 3**, siêu tiết kiệm pin, đa ngôn ngữ **Tiếng Việt / English / 简体中文**) dành cho người làm việc **3 ca xoay vòng (`k1`, `k2`, `k3`, `Nghỉ`)**, tối ưu chạy nền bền bỉ trên **Xiaomi / Redmi (HyperOS / MIUI)**.

## Tính năng chính

1. **Quản lý 3 ca xoay vòng (`k1`, `k2`, `k3`, `Nghỉ`)**:
   - `k1`: 07:30 – 15:30 | `k2`: 15:30 – 23:30 | `k3`: **23:30 hôm trước – 07:30 hôm nay** (công tính sang ngày mới) | `Nghỉ`.
   - Đổi nhanh ca Hôm nay / Ngày mai ngay trên Thanh tiêu đề Trang chủ hoặc bật chế độ tự động xoay vòng theo lịch ca.

2. **Theo dõi giấc ngủ thông minh qua tín hiệu Offline (Siêu tiết kiệm pin)**:
   - **Không dùng cảm biến bước chân, không GPS, không WakeLock, không vòng lặp nền.**
   - Tự động xác nhận giấc ngủ trọn vẹn khi thỏa đồng thời 4 điều kiện: tắt màn hình đủ ngưỡng tùy chỉnh (2–5 giờ), **đã tắt cả Wi-Fi lẫn 4G/dữ liệu di động (Offline)** lúc đi ngủ lẫn lúc mở máy, không trùng giờ làm ca, và nằm trong **Khung giờ ngủ tiềm năng** của cặp ca (hỗ trợ ngủ bù ban ngày sau `k3`, giấc đệm `k1→k3`, xoay gấp `k2→k1`).
   - Hỗ trợ **Vầng Trăng Dưỡng Sinh**, 4 huy hiệu giấc ngủ, biểu đồ 7 ngày, xác nhận nhanh phiên chờ duyệt và Thêm / Sửa / Xóa thủ công.

3. **Nhắc đi ngủ thông minh chống đánh thức**:
   - Dùng `AlarmManager.setExactAndAllowWhileIdle()` xuyên chế độ ngủ sâu (Doze), tùy chỉnh giờ riêng cho từng ca và chuyển ca đặc biệt.
   - **Tự động hủy nhắc lập tức** nếu tới giờ hẹn mà màn hình đang tắt & đã Offline (tức bạn đã lên giường đi ngủ), tránh đánh thức giữa giấc; hỗ trợ nút *"Đi ngủ ngay"* (tạm hoãn 6 giờ) và tôn trọng chế độ Không làm phiền (DND).

4. **Luyện tập tại nhà gọn nhẹ**:
   - 4 nhóm bài tập nhanh tại nhà (**Đẩy & Kéo**, **Chân & Cốt lõi**, **Giãn cơ & Linh hoạt**, **Cardio nhanh**), theo dõi tiến độ tuần trên Trang chủ & Thống kê, tùy chỉnh mục tiêu buổi/tuần và liên kết trực tiếp với ánh sáng/hoa trên khung cảnh.

5. **Tự chủ 9 mốc tiến hóa + Trần vô hạn & 2 Chủ đề có Sáng/Tối riêng**:
   - Hai chủ đề chuyển đổi 1 chạm trên Top Bar, mỗi chủ đề lưu **chế độ Sáng / Tối / Hệ thống độc lập**:
     - **Khu vườn thiên nhiên (`NATURE`)** *(Ban mai / Đêm trăng)*: 9 cấp tiến hóa *Hạt Mầm → Chồi Non → Trúc Non → Cây Non → Cây Nở Hoa → Khóm Trúc → Cổ Thụ → Linh Thụ → Thế Giới Thụ*.
     - **Chiến binh Phương Đông (`WARRIOR`)** *(Sa trường bình minh / Đêm huyết chiến)*: 100% tạo hình cổ trang Á Đông thuần Compose `Canvas` qua 9 cấp *Dân Binh → Bộ Binh → Tiên Phong → Hiệu Úy → Tướng Quân → Đại Tướng → Nguyên Soái → Thân Vương → Hoàng Đế*.
   - **Mở trần vô hạn (>365 ngày):** Cứ mỗi `+180 ngày` vượt mốc 365 tự động nâng Cảnh giới / Tầng và thêm ngôi sao vàng.
   - Đầy đủ công cụ đồng hành: đồng hồ thời gian thực, tỷ lệ sạch 30 ngày, **Lá chắn 24 giờ** chống tái phạm dây chuyền, **Nhiệm vụ Tưới mầm**, chế độ **Định tâm 4-7-8**, **Nhập lịch sử hàng loạt (Bulk Import)** từ Iron Will (316+ mốc từ 2023) kèm tìm kiếm/lọc theo năm.

6. **Kho 220 Châm ngôn kinh điển & Widget màn hình chính**:
   - **220 câu châm ngôn** tuyển chọn từ **14 nguồn cổ thư & danh y** (*Hoàng Đế Nội Kinh*, *Thọ Khang Bảo Giám*, *Dục Hải Hồi Cuồng*, *Liễu Phàm Tứ Huấn*, *Bị Cấp Thiên Kim Yếu Phương*, *Tăng Quốc Phiên*, *Tư Mã Ý*, v.v.) phân theo **3 chủ đề**, hỗ trợ **ngôn ngữ Châm ngôn độc lập** (VI / EN / ZH) và đối chiếu song ngữ.
   - **Widget Châm ngôn** co giãn (`4x1`–`4x3`) với **4 phong cách nền** (*Kính tối*, *Trong suốt*, *Vườn sáng*, *Chiến binh Đỏ*), chỉnh độ mờ 0–80% và ẩn/hiện số ngày.

7. **Đa ngôn ngữ tức thì & Sao lưu JSON tương thích ngược**:
   - Chuyển đổi trực tiếp giữa **Tiếng Việt**, **English**, **中文 (简体)** (đồng bộ 460 chuỗi giao diện).
   - Room Database Migration an toàn + **Xuất / Khôi phục toàn bộ dữ liệu ra file JSON** (tương thích ngược với các file sao lưu cũ).

---

## Tải file APK từ GitHub Actions
1. Vào tab **Actions** trên repository GitHub → chọn workflow **Build ShiftHealth Debug APK**.
2. Mở lần build thành công mới nhất (dấu tích xanh) → cuộn xuống mục **Artifacts** → tải **`ShiftHealth-debug-apk`**.
3. Giải nén file `.zip`, chép `app-debug.apk` sang điện thoại Xiaomi/Redmi và cài đặt.

## Lưu ý cấu hình trên Xiaomi / Redmi (HyperOS)
Vào tab **Cài đặt → Kiểm tra quyền hoạt động** để bật đủ **3 quyền cốt lõi**:
1. **Thông báo** (thanh trạng thái nền siêu nhẹ & chuông nhắc đi ngủ).
2. **Báo thức chính xác** (nhắc ngủ đúng phút xuyên chế độ Doze).
3. **Bỏ tối ưu hóa pin** → chọn **Không hạn chế**.
4. Bật **Tự khởi chạy (Autostart)** và **Khóa đa nhiệm** (nhấn giữ thẻ ShiftHealth trong Ứng dụng gần đây → bấm biểu tượng Ổ khóa).
