# ShiftHealth — Project Context

> Tài liệu ngữ cảnh rút gọn cho hội thoại mới. Đọc file này trước khi sửa mã nguồn.

## 1. Tổng quan ứng dụng & Tech Stack
- **Ứng dụng:** `ShiftHealth` (`com.shifthealth.app`, v2.0.0) — Android Native siêu tiết kiệm pin theo dõi sức khỏe người làm **3 ca xoay vòng (k1/k2/k3/Nghỉ)**: ước lượng giấc ngủ thông minh qua điều kiện **tắt màn hình + tắt Wi-Fi & 4G (Offline)**, nhắc đi ngủ chống đánh thức, Luyện tập tại nhà, và theo dõi kỷ luật tự chủ (2 chủ đề `NATURE` Khu vườn & `WARRIOR` Chiến binh cổ trang Phương Đông, 9 mốc + trần vô hạn) + 220 châm ngôn kinh điển, tối ưu chạy nền trên Xiaomi/Redmi (HyperOS).
- **Tech stack:** Kotlin `2.0.21`, Jetpack Compose BOM `2024.10.01`, Material 3, Navigation Compose `2.8.3`, AppCompat `1.7.0`, Room `2.6.1` (KSP `2.0.21-1.0.28`, DB version **3** — giữ nguyên bảng cũ để tương thích ngược tuyệt đối), DataStore Preferences `1.1.1`, Coroutines `1.9.0`.
- **SDK & Build:** `minSdk = 26`, `targetSdk = 34`, `compileSdk = 34`, AGP `8.7.2`, Java 17, Gradle `8.9`.
- **Build & Deploy:** Máy local Windows **không cài Java/Gradle/Git**. Toàn bộ biên dịch thực hiện qua GitHub Actions (`.github/workflows/build-apk.yml` chạy `gradle assembleDebug --stacktrace`, upload artifact `ShiftHealth-debug-apk`).
- **Repository:** `https://github.com/trunglc29/ShiftHealth` (nhánh `main`).

## 2. Bản đồ thư mục & Các file quan trọng nhất
- **App Entry & Container:**
  - `MainActivity.kt` — `AppCompatActivity` edge-to-edge đồng bộ Light/Dark status/nav bar theo chủ đề đang hoạt động, bắt deep link `EXTRA_OPEN_QUOTE_ID` từ Widget.
  - `ShiftHealthApplication.kt` — `AppContainer` khởi tạo DB, Repository, `SleepAnalyzer`, `BedtimeScheduler`, `BackupManager` (không còn cảm biến bước chân).
- **Data (`data/local/`, `data/preferences/`, `data/quotes/`, `data/repository/`):**
  - `ShiftHealthDatabase.kt` — Room DB **v3** (giữ nguyên schema v3 để nâng cấp không crash, không dùng `daily_steps` nữa).
  - `SleepSessionEntity.kt` / `SleepSessionDao.kt` — Lưu phiên ngủ kèm cờ `isGoodSleep`, `isConfirmed`.
  - `UserPreferencesRepository.kt` — DataStore cấu hình (lịch ca, giờ nhắc, mục tiêu & ngày hoàn thành Luyện tập tại nhà, 3 khóa theme `themeStyle` / `natureThemeMode` / `warriorThemeMode`, ngôn ngữ Quotes, Widget, Recovery Quest, `gardenAnimationsEnabled`).
  - `ScreenStateStore.kt` — SharedPreferences đồng bộ tức thì `idleStartTime`, `wasOfflineAtSleepStart`, `wasOfflineAtWake`, `lastScreenOffTimestamp` cho `ShiftMonitorService` & `BedtimeAlarmReceiver`.
  - `MedicalQuotes.kt`, `CultivationQuotes.kt`, `PhilosophyQuotes.kt`, `VirtueDestinyQuotes.kt` — 220 câu châm ngôn chuẩn 3 ngôn ngữ (14 nguồn, 3 chủ đề).
- **Domain & Util (`domain/`, `util/`):**
  - `NetworkUtils.kt` — `isCompletelyOffline(context)` dùng `ConnectivityManager` + quyền thường `ACCESS_NETWORK_STATE` (trả `true` khi tắt cả `TRANSPORT_WIFI` lẫn `TRANSPORT_CELLULAR`).
  - `ShiftRotationCalculator.kt` — Giải mã ca làm theo ngày và tính khung giờ làm việc 3 ca.
  - `SleepAnalyzer.kt` — Đánh giá giấc ngủ theo 4 điều kiện đồng thời (thời lượng trọn vẹn >= ngưỡng, chắc chắn Offline cả lúc tắt màn hình & lúc bật màn hình, không trùng giờ làm ca, nằm trong Khung giờ ngủ tiềm năng) + `SleepStreakStats`.
  - `BedtimeScheduler.kt` — Tính & đặt `AlarmManager.setExactAndAllowWhileIdle()` theo từng ca + chuyển ca đặc biệt (`k1/Off→k3`, `k2→k1`).
  - `DisciplineQuoteRepository.kt` — 14 `QuoteSource`, 3 `QuoteTopic`, bộ lọc đa tiêu chí.
  - `IronWillParser.kt` & `DisciplineMilestone.kt` — Import lịch sử từ Iron Will (2023+) và 9 mốc tiến hóa (`1/3/7/14/30/60/90/180/365` ngày) + trần vô hạn (+180 ngày/sao vàng sau 365 ngày).
  - `BackupManager.kt` — Xuất/nhập JSON (tương thích ngược: tự bỏ qua `dailySteps`/`stepGoal` trong file JSON cũ và tự chuyển `themeMode` cũ sang `natureThemeMode`).
- **Service, Receiver & Widget (`service/`, `receiver/`, `widget/`):**
  - `ShiftMonitorService.kt` — Foreground Service siêu nhẹ (`dataSync`), **KHÔNG cảm biến, KHÔNG WakeLock, KHÔNG vòng lặp**, chỉ bắt `SCREEN_OFF`/`SCREEN_ON`/`USER_PRESENT`/`DATE_CHANGED`.
  - `BedtimeAlarmReceiver.kt` — Kiểm tra "Đi ngủ ngay", **màn hình tắt + Offline (`isCompletelyOffline`) → hủy nhắc ngay lập tức**, DND, `SMART_IDLE`, và luôn lên lịch lại chu kỳ kế tiếp.
  - `BootCompletedReceiver.kt` — Xóa trạng thái màn hình cũ, khôi phục báo thức, service và Widget sau reboot.
  - `QuoteWidgetProvider.kt` & `QuoteWidgetUpdater.kt` — AppWidget 4 kiểu nền (`DARK_GLASS` / `TRANSPARENT` / `LIGHT_GARDEN` / `WARRIOR_RED`).
- **UI (`ui/`, `ui/screens/`, `ui/components/`, `ui/theme/`):**
  - `OverviewScreen.kt` — Top Bar (đổi ca, đổi chủ đề `NATURE`↔`WARRIOR`, đổi Sáng/Tối riêng), Quote Card, Hero 2 cột (`LivingGardenCanvas`/`LivingWarriorCanvas` Crossfade + đồng hồ Tự chủ), hàng 2 ô **Luyện tập hôm nay** (mở BottomSheet tập nhanh) & **Giấc ngủ & Vầng trăng**.
  - `DisciplineScreen.kt` — Khung cảnh 9 mốc toàn cảnh, đồng hồ thực, tỷ lệ sạch 30 ngày, Lá chắn 24h, Nhiệm vụ Tưới mầm, lưới 9 huy hiệu + cảnh giới vô hạn, lịch sử 2023+.
  - `StatisticsScreen.kt` — Biểu đồ Giấc ngủ 7 ngày, Vầng Trăng Dưỡng Sinh + 4 huy hiệu ngủ, thẻ Luyện tập tại nhà 7 ngày, lịch sử ngủ CRUD.
  - `SettingsScreen.kt` — 2 thẻ Chủ đề có độ sáng riêng, Ngôn ngữ, Quotes, Widget, Mục tiêu luyện tập tuần, Ngưỡng ngủ, Lịch ca & Nhắc ngủ, Checklist 3 quyền (`POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `Battery`, đã bỏ `ACTIVITY_RECOGNITION`), Backup JSON.
  - `LivingGardenCanvas.kt` & `LivingWarriorCanvas.kt` — Thuần `Canvas` (không PNG ngoài), 9 mốc tiến hóa (`Hạt Mầm→Thế Giới Thụ` & `Dân Binh→Hoàng Đế` 100% cổ trang Phương Đông), liên kết tiến độ Luyện tập tuần & chuỗi ngủ chuẩn.
- **Resources (`res/`):** `values/strings.xml`, `values-en/strings.xml`, `values-zh-rCN/strings.xml` — đồng bộ 100% 3 ngôn ngữ; icon ứng dụng tông Xanh lá – Hồng – Đỏ – Vàng nâu.

## 3. Các quy tắc bắt buộc KHÔNG ĐƯỢC PHÁ VỠ
- **Quy ước công ca k3:** Ca `k3` của ngày `D` là **`23:30` ngày `D-1` → `07:30` ngày `D`** (công tính sang ngày mới).
- **Siêu tiết kiệm pin:** Tuyệt đối KHÔNG đăng ký cảm biến `TYPE_STEP_COUNTER`, không dùng `ACTIVITY_RECOGNITION`, không giữ `WakeLock` hay vòng lặp polling trong Service.
- **Thời lượng ngủ trọn vẹn & Offline:** Chụp `wasOfflineAtSleepStart` tại `SCREEN_OFF`, chụp `wasOfflineAtWake` tại `SCREEN_ON`, lưu trọn `endMillis - startMillis` tại `USER_PRESENT` (không trừ ngưỡng chờ).
- **Room Migration tường minh:** Giữ nguyên **version 3**. Mọi thay đổi schema sau này phải viết `Migration(3, 4)` tường minh, **TUYỆT ĐỐI KHÔNG** dùng `fallbackToDestructiveMigration()`.
- **Bảo toàn ID Châm ngôn & tương thích ngược JSON:** Không đổi `id` của 220 câu hiện có. Khi đọc JSON trong `BackupManager`, luôn dùng `opt*` và bỏ qua trường cũ không còn dùng.
- **Đa ngôn ngữ & Theme sạch:** Mọi chuỗi mới phải thêm đủ 3 file `strings.xml` (VI/EN/ZH-CN), khớp 100% khóa & format specifiers, escape `\'` và `&amp;`.

## 4. Quy trình đẩy code & build trên GitHub Actions
- **Đẩy code lên GitHub:** Dùng `gh.cmd` (`C:\Users\ADMIN\.gemini\config\plugins\github\skills\github\scripts\gh.cmd`) gọi **trực tiếp** ở lệnh top-level trong `run_command` (KHÔNG bọc trong script con `powershell -File`, vì script con bị mất `GH_TOKEN`).
- **Khi có xóa file Kotlin cũ:** Tạo Git tree mới **không truyền `base_tree`** (liệt kê toàn bộ file dự án) để GitHub xóa sạch file cũ, tránh lỗi biên dịch.
- **Luôn gửi link tải APK sau mỗi lần build xong:** Sau khi `gh.cmd run watch <runId> -R trunglc29/ShiftHealth --exit-status` thành công, gọi `gh.cmd api repos/trunglc29/ShiftHealth/actions/runs/<runId>/artifacts` để lấy `artifactId` và gửi kèm cả link tải trực tiếp (`https://github.com/trunglc29/ShiftHealth/actions/runs/<runId>/artifacts/<artifactId>`) lẫn link trang Run cho người dùng.
