# Healthy — Quản lý 3 Ca, Giấc ngủ Offline, Pure IELTS 6.5, Tập luyện & Tự chủ (Android + PC Web)

Hệ thống đồng bộ gọn nhẹ gồm 2 thành phần trong cùng 1 repository:
1. **Ứng dụng Android Native (`Healthy`, `app/`)** — Kotlin + Jetpack Compose + Material 3 + Room/DataStore + Home-screen Widget tĩnh, nâng cấp đè trực tiếp từ ShiftHealth (`applicationId = com.shifthealth.app` giữ nguyên 100% dữ liệu từ 2023), siêu tiết kiệm pin trên **Xiaomi / Redmi (HyperOS)**.
2. **Trang Web PC Tĩnh (`docs/`)** — Thuần HTML5/CSS3/JS (không React/npm/build), mở trực tiếp qua **GitHub Pages** (`/docs`), đồng bộ 2 chiều theo sự kiện với Android qua **Private GitHub Gist (`healthy-sync.json`)**.

## Tính năng nổi bật

1. **Lộ trình Pure IELTS 6.5 (3 Chặng · 6–7 tháng) & Checklist thích nghi theo Ca (`K1/K2/K3/Nghỉ`):**
   - Theo dõi 3 chặng (`A2→B1+`, `5.0→6.0`, `6.0→Pure 6.5+`) với checkbox tiêu chí tốt nghiệp.
   - Checklist hằng ngày tự thích nghi theo Ca (`K1`, `K2` — tự dời `11:00–14:00` khi hôm qua đi `K3`, `K3` 30p bảo vệ giấc ngủ, `Nghỉ` 3.5–4h) × Chặng × luân phiên **Ngày A (Ngữ pháp + Viết)** ↔ **Ngày B (Đọc + Nói)**.
   - **2 Thư viện Lối tắt & PDF tách biệt hoàn toàn:**
     - **Tiếng Anh (`ENGLISH`):** Anki, DOL English Tự học (Chrome), Study4 (Chrome), Gemini, PDF *English Grammar in Use*, NotebookLM + thêm không giới hạn PDF/Link/App.
     - **Tập luyện (`WORKOUT`):** Giáo án PDF dây kháng lực + lịch tập 4 nhóm bài tại nhà + thêm không giới hạn PDF/Link tập luyện.
   - Trích PDF bền vững bằng `OpenDocument` (`takePersistableUriPermission`) kèm tùy chọn lưu bản sao an toàn trong app (`FileProvider`).

2. **Quản lý 3 ca xoay vòng & Giấc ngủ Offline siêu tiết kiệm pin (0 Foreground Service):**
   - Quy ước `K1` (07:30–15:30), `K2` (15:30–23:30), `K3` (**23:30 hôm trước – 07:30 hôm nay**), `Nghỉ`.
   - **Đã gỡ bỏ hoàn toàn Foreground Service chạy liên tục, cảm biến bước chân và WakeLock.** Theo dõi giấc ngủ Offline (tắt Wi-Fi & 4G) chỉ dùng `AlarmManager` trong đúng cửa sổ giờ ngủ + tự phục hồi phiên ngủ khi mở lại app.
   - Nhắc đi ngủ thông minh tự hủy nếu phát hiện màn hình đã tắt & Offline.

3. **Tri-Skin thẩm mỹ cao (6 bảng màu không xanh dương/cyan/đen tuyền `#000`):**
   - Chuyển đổi 1 chạm giữa **Khu Vườn (`NATURE`)**, **Chiến Binh Phương Đông (`WARRIOR`)**, **Tu Tiên RTOC (`CULTIVATION`)** — mỗi chủ đề lưu chế độ Sáng/Tối/Hệ thống độc lập + tùy chọn tự tối khi vào ca `K3`/giờ ngủ.
   - Cảnh quan Compose Canvas 5 lớp **dừng 100% animation khi ẩn nền/tắt màn hình**, 6 Đồng minh đồng hành, 220 châm ngôn cổ văn (14 nguồn) và **Home-screen Widget 100% tĩnh** đồng bộ cả 6 bảng màu.

4. **Đồng bộ 2 chiều Android ↔ PC Web qua Private GitHub Gist (`healthy-sync.json`):**
   - Nhẹ < 50 KB, chỉ chạy khi bấm đồng bộ (không polling nền). Token chỉ lưu cục bộ trên máy bạn, tuyệt đối không lưu cứng trong mã nguồn hay xuất ra file sao lưu JSON.

---

## Bật Trang Web PC trên GitHub Pages (`/docs`)
1. Vào repository trên GitHub → **Settings → Pages**.
2. Ở mục **Build and deployment**, chọn **Source: Deploy from a branch**, **Branch: `main`**, **Folder: `/docs`** → bấm **Save**.
3. Sau ~1 phút mở trang PC tại `https://trunglc29.github.io/ShiftHealth/`, nhập GitHub Personal Access Token (chỉ cần quyền `gist`) để đồng bộ 2 chiều với ứng dụng **Healthy** trên điện thoại.

## Tải file APK từ GitHub Actions
1. Vào tab **Actions** → chọn workflow **Build ShiftHealth Debug APK**.
2. Mở lần build xanh mới nhất → tải **`ShiftHealth-debug-apk`**, giải nén `app-debug.apk` và cài đè trực tiếp (giữ nguyên toàn bộ dữ liệu cũ).
