# Healthy — Tài liệu ngữ cảnh dự án (Handoff ngắn gọn)

> **Đọc file này đầu tiên ở mọi hội thoại mới** để nắm trọn kiến trúc, quy tắc bắt buộc và trạng thái mới nhất của **Healthy** mà không cần đọc tràn lan mã nguồn.

---

## 1. Tổng quan & Thông tin Repo / Triển khai
- **Tên hiển thị:** **Healthy** (đồng bộ icon lá-tim nền `#244532` ở `ic_launcher_foreground.png` & `docs/favicon.png`).
- **Package / Data ID (CẤM ĐỔI):** `applicationId = "com.shifthealth.app"` · Room DB `shifthealth.db` (v3) · DataStore `shifthealth_preferences` (giữ nguyên tuyệt đối để cài đè APK không mất dữ liệu từ 2023).
- **GitHub Repo:** `https://github.com/trunglc29/Healthy` (nhánh `main`)
  - **Thư mục local:** `C:\Users\ADMIN\.gemini\antigravity\scratch\ShiftHealth`
  - **Web PC (GitHub Pages `/docs`):** `https://trunglc29.github.io/Healthy/`
  - **Secret Gist đồng bộ (`healthy-sync.json`):** Gist ID `1400f39c1e771ce34b82697bb51a378e` *(Token chỉ lưu cục bộ trong DataStore / `localStorage`, KHÔNG bao giờ ghi cứng vào code hoặc Backup JSON)*.
- **Trạng thái mới nhất (2027-01-02):**
  - Commit `main`: `7fb10f2cfa944eff7991e4a0586c5eba8e771bba` · Tree SHA: `333f79ad97b2a7f165f99925fbf4cf9c74310929`
  - APK mới nhất đã build xanh: Run `#53269825189` · Artifact `18454218205`
  - Web PC cache-buster hiện tại: `?v=4.6` (`docs/index.html`) · **740 khóa đa ngôn ngữ** đồng bộ 100% ở `values/strings.xml` (VI), `values-en/strings.xml` (EN), `values-zh-rCN/strings.xml` (ZH-CN).
- **Tech Stack & Môi trường build:**
  - **Android (`app/`):** Kotlin `2.0.21`, Jetpack Compose BOM `2024.10.01`, Material 3, Navigation Compose `2.8.3`, AppCompat `1.7.0`, Room `2.6.1` (KSP), DataStore `1.1.1`, Coroutines `1.9.0`, `minSdk = 26`, `targetSdk/compileSdk = 34`, AGP `8.7.2`, JDK 17, Gradle `8.9`.
  - **Web PC (`docs/`):** Thuần tĩnh `docs/index.html`, `docs/styles.css`, `docs/app.js`, `docs/quotes.js` (220 châm ngôn 14 nguồn), `docs/.nojekyll`, `docs/favicon.png` — không React/npm/build step; hỗ trợ IndexedDB lưu PDF cục bộ trên PC.
  - **Máy local Windows:** Có `Node v22` & `gh.cmd`, **không cài Java/Gradle/Git**. Toàn bộ build APK chạy trên GitHub Actions (`.github/workflows/build-apk.yml`).

---

## 2. Kiến trúc 5 trụ cột tính năng đang ổn định

### A. Lịch xoay ca & Quy ước ca K3 (BẮT BUỘC GIỮ ĐÚNG)
- **Quy ước giờ làm (`ShiftRotationCalculator.workIntervalFor`):**
  - `K1` ngày D: `07:30 – 15:30` ngày D
  - `K2` ngày D: `15:30 – 23:30` ngày D
  - **`K3` ngày D: `23:30` tối D-1 → `07:30` sáng ngày D** (tính sang ngày mới D)
  - `OFF` ngày D: nghỉ cả ngày
- **Nhắc ngủ thông minh (`BedtimeScheduler.kt` + `BedtimeAlarmReceiver.kt`):**
  - `OFF/K1 → K3`: tự hủy chuông tối, thay bằng **ngủ đệm trước ca đêm (`bufferK3Bedtime`, mặc định `18:00`)**.
  - `K2 → K1`: tự chuyển sang **xoay gấp (`tightK2ToK1Bedtime`, mặc định `00:05`)**.
  - `K3` ngày D: nhắc **ngủ bù ban ngày (`08:45`)** + nếu mai là `K1` nhắc `k1Bedtime` tối nay; nếu mai là `K2`/`OFF` nhắc thêm `offBedtime` tối nay.
  - **Smart Offline Guard:** Đến giờ nhắc mà màn hình đang tắt + tắt cả Wi-Fi & 4G → bỏ qua chuông ngay (vẫn hẹn chu kỳ sau).

### B. Theo dõi Giấc ngủ Offline — 0 Foreground Service, siêu tiết kiệm pin
- **Đã gỡ bỏ hoàn toàn:** `Sensor.TYPE_STEP_COUNTER` (đếm bước chân), `ACTIVITY_RECOGNITION`, `FOREGROUND_SERVICE`, `ShiftMonitorService`, `WAKE_LOCK`.
- **Cơ chế hiện tại (`SleepWindowScheduler.kt`, `SleepWindowAlarmReceiver.kt`, `ScreenStateStore.kt`, `SleepAnalyzer.kt`):**
  - Chỉ hẹn `AlarmManager` nhẹ **mỗi 20 phút bên trong khung giờ ngủ tiềm năng** của cặp ca *Hôm nay → Ngày mai* (0 chạy nền ngoài giờ ngủ).
  - Ghi nhịp tim offline qua đêm (`recordOfflineAsleepHeartbeat`: `lastVerifiedOfflineAsleepMillis` + `offlineAsleepCheckCount`) để khi sáng dậy mở máy & **bật Wi-Fi/4G lại trước khi mở app**, nếu đêm qua có ≥ 2 nhịp tắt màn + offline liên tục vẫn **tự xác nhận Giấc ngủ chính thức** và chốt giờ dậy chính xác (không cộng lố giờ nếu trưa mới mở app).
  - `MainActivity.onResume` gọi `SleepWindowScheduler.evaluatePendingSleepIfUnlocked` + tự lập lịch lại.

### C. Lộ trình Pure IELTS 6.5 (A2 → 6.5) & Tập luyện tách biệt (`Study & Fit`)
- **File chính:** `IeltsRoadmapEngine.kt`, `StudyWorkoutScreen.kt`, `ShortcutLauncher.kt`, `docs/app.js`.
- **Mục tiêu thực chiến:** `Listening 7.0 · Reading 7.0 · Writing 6.0 · Speaking 6.0` (3 Chặng, 6–7 tháng):
  - **Chặng 1 (A2 → B1+, Tuần 1–8):** IPA & âm cuối (`-s/-ed`), Anki `15–25 từ mới/ngày` Book 1 + `01. Error Log`, PDF *English Grammar in Use* (4 nhóm cốt lõi), DOL English chép chính tả tăng dần `A2→B1` + Shadowing 10p, Gemini sửa đoạn 60–80 từ khóa band B1+.
  - **Chặng 2 (5.0 → 6.0, Tuần 9–16):** Anki Book 2–3 + Collocations 10 chủ đề, Ngữ pháp nâng cao, DOL/Study4 tách phần, Gemini Task 1/2 + Speaking Part 1–2.
  - **Chặng 3 (6.0 → Pure 6.5+, Tuần 17–28):** Anki duy trì `0 từ mới sách` (chỉ nạp paraphrase/lỗi đề), 12–15 Full Test Cambridge trên Study4/DOL, Gemini chấm chặt 4 tiêu chí + Gemini Live Part 1–2–3.
- **Thích nghi ca làm:** `K1` (`16:30–21:00`), `K2` (`08:30–14:00`, sau `K3` tự dời `11:00–14:00`), **`K3` (30p nhẹ bảo vệ giấc ngủ, 0 từ mới)**, `OFF` (`3,5–4h` chia 2 phiên Sáng/Tối, ẩn thanh `Đổi Ngày A ↔ B` vì không chia lẻ).
- **Bộ Prompt Gemini 1 chạm (theo đúng Chặng 1/2/3):** 3 mẫu *(Writing khóa Band + tạo thẻ Anki · Speaking 1-1 Live · Giải phẫu bẫy Paraphrase)* — 1 chạm chép & mở thẳng Gemini trên cả Android & Web PC.
- **Lối tắt & PDF tách biệt 2 mảng (`ENGLISH` / `WORKOUT`):** Lưới 3 cột trên đầu màn hình + BottomSheet Quản lý / nhấn giữ. Mở PDF qua `OpenDocument` + `takePersistableUriPermission` + bản sao an toàn `FileProvider` (`files/pdfs/`). **Lưu ý:** Slot PDF mặc định (`eng-egu-pdf`, `wo-band-pdf`) có `title = ""` để tự dịch đa ngôn ngữ — `decodeShortcuts` & `BackupManager.jsonToShortcuts` **chỉ lọc `id.isNotBlank()`**, tuyệt đối không lọc `title.isNotBlank()`. **Không thêm DailyDictation.**

### D. Tri-Skin (`NATURE` · `WARRIOR` · `CULTIVATION`) & Garden / 220 Quotes
- **6 bảng màu chuẩn (CẤM xanh dương / xanh biển / cyan / đen tuyền `#000`):**
  1. `NATURE`: Khu Vườn Ban Mai (`#F4F7F0` / `#2E7D52`) & Rừng Rêu Đêm (`#182920` / `#72C496`) — trồng cây trên mô đất cỏ có hoa dại hồng pastel `#F497B0` & san hô `#EF8585` (CẤM chậu cây cô lập).
  2. `WARRIOR`: Sa Trường Bình Minh (`#FAF3EF` / `#B71C1C`) & Đêm Huyết Chiến (`#241416` / `#E04844` / `#E5A94C`) — **100% cổ trang Phương Đông** (cấm mộ phần, bia chữ T, khiên/giáp hiệp sĩ phương Tây).
  3. `CULTIVATION` (RTOC): Thanh Vân Ngọc Giản (`#F5F2E9` / `#2C7A5B` / `#C68B2C`) & Tử Khí Tu Di (`#231A29` / `#D6A85C` / `#66B58B`) — Tu Di Sơn, đình đá, đạo bào sáng nổi bật, Phi Kiếm & Hoa Ưu Đàm Ba La (CẤM Luân Hồi Bàn, lò luyện đan, phất trần).
- **Sáng/Tối độc lập cho 3 skin:** `themeStyle` + `natureThemeMode` + `warriorThemeMode` + `cultivationThemeMode` (`LIGHT` | `DARK` | `SYSTEM`) + `autoDarkOnK3OrSleep` (`K3` hoặc `22:00–06:00`) — **đồng bộ 2 chiều Android ↔ PC Web** (PC theo `prefers-color-scheme` khi ở `SYSTEM`).
- **Đã loại bỏ hoàn toàn mục Allies (6 Đồng minh)** khỏi cả Home, Garden trên Android lẫn Web PC.
- **Tiến hóa & Mở trần vô hạn:** 9 mốc cho `NATURE`/`WARRIOR`; 2 mạch Hán-Việt cho `CULTIVATION` (Võ Đạo đến **Võ Cực** & 17 bậc Tiên Đạo đến **Chân Đế**); sau 365 ngày cứ `+180 ngày` tăng 1 Cảnh `★`.
- **220 Châm ngôn (14 nguồn) + Widget màn hình chính 100% tĩnh** (đồng bộ cả 6 bảng màu, 0 animation). Animation Canvas lớp 5 trong app dừng 100% khi `!RESUMED` hoặc `motionEnabled = false`.
- **Lịch sử & Bulk Import (`IronWillParser.kt` + `docs/app.js`):** Hiển thị `YYYY-MM-DD HH:mm` (kèm ngày/giờ/phút), hỗ trợ dòng mở `start ->` / `-> Hiện tại / Now`, tự chống nhầm ngày tương lai `DD/MM` vs `MM/DD` (`healFutureStreakStart`).

### E. Đồng bộ 2 chiều Private GitHub Gist (`healthy-sync.json`)
- **Cơ chế không hao pin nền:** Event-driven (kéo khi mở app/tab nếu cách lần trước ≥ 45s; đẩy gộp 2.5s sau thao tác; bỏ qua im lặng khi offline).
- **Khối dữ liệu trong `healthy-sync.json` (`schemaVersion = 1`):**
  - `shifts` (`todayDate`, `todayShift`, `tomorrowShift`, `yesterdayShift`, `updatedAt`, `calendarOverrides`)
  - `roadmap` (`currentStage`, `dayTypeOverride`, `checkedMilestones`, `updatedAt`)
  - `dailyLogs` (theo ngày ISO: `englishDoneIds`, `workoutDoneIds`, `sleepMinutes`, `sleepStatus`, `updatedAt` — **Android luôn tạo wrapper sleep với `updatedAt = 0L`** để không đè checklist PC)
  - `streak` & `garden` (`startDate`, `currentStartMillis`, `streaksHistory` 320+ mốc từ 2023, `recoveryQuest`, `cultivationTrackMode`, `goodSleepStreak`, `updatedAt` — Android luôn lưu `stampGardenUpdatedAt(remoteGardenUpdated)` sau khi kéo)
  - `quotes` (`languageMode`, `showTranslation`, `favoriteIds`, `updatedAt`)
  - `theme` (`themeStyle`, `natureThemeMode`, `warriorThemeMode`, `cultivationThemeMode`, `autoDarkOnK3OrSleep`, `updatedAt`)

---

## 3. Quy trình Push, Build & Lưu ý kỹ thuật bắt buộc
1. **Kiểm tra trước khi push:** Chạy `node --check docs/app.js` + script kiểm tra DOM ID, khớp khóa 3 file `strings.xml` (escape `\'` và `&amp;`) và cân bằng dấu `{}` Kotlin. Nhớ tăng `?v=4.x` trong `docs/index.html` mỗi khi sửa Web.
2. **Đẩy code qua GitHub REST API (tránh dùng Git local vì máy chưa cài):**
   - Gọi `gh.cmd` **trực tiếp ở top-level** trong `run_command` (KHÔNG bọc trong `powershell -File`, KHÔNG dùng `|` hoặc `==` trong `--jq`, KHÔNG dùng `&&` trong PowerShell 5.1).
   - Quy trình 3 bước chuẩn: `POST repos/trunglc29/Healthy/git/trees` (truyền `base_tree`) → `POST repos/trunglc29/Healthy/git/commits` (truyền `parents[]`) → `PATCH repos/trunglc29/Healthy/git/refs/heads/main`.
3. **Theo dõi build & luôn gửi link tải APK sau mỗi lần cập nhật Android:**
   - Theo dõi `Build ShiftHealth Debug APK` & `pages build and deployment` bằng `gh.cmd run watch <runId> -R trunglc29/Healthy --exit-status`.
   - Lấy `artifactId` từ `gh.cmd api repos/trunglc29/Healthy/actions/runs/<runId>/artifacts --jq ".artifacts[0].id"` và gửi đủ: link tải trực tiếp APK + link Actions Run + link Web PC.
   - Nếu `gh.cmd run view --log-failed` gặp lỗi 403 `blob.core.windows.net`, chạy lại lệnh xem log với `BypassSandbox: true`.
