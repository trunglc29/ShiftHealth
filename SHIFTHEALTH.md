# ShiftHealth — Project Context

> Tài liệu ngữ cảnh rút gọn cho hội thoại mới. Đọc file này trước khi sửa mã nguồn.

## 1. Tổng quan ứng dụng & Tech Stack
- **Ứng dụng:** `ShiftHealth` (`com.shifthealth.app`, v2.0.0) — Android Native siêu tiết kiệm pin theo dõi sức khỏe người làm **3 ca xoay vòng (`k1`/`k2`/`k3`/`Nghỉ`)**: tự động xác nhận giấc ngủ qua điều kiện **tắt màn hình + tắt Wi-Fi & 4G (Offline)**, nhắc đi ngủ thông minh chống đánh thức, Luyện tập tại nhà, Tự chủ **Tri-Skin (`NATURE` Khu vườn · `WARRIOR` Chiến binh cổ trang Phương Đông · `CULTIVATION` Tu Tiên RTOC)** có Sáng/Tối riêng + tự chuyển Tối vào ca `K3`/giờ ngủ + 6 Đồng minh đồng hành, kho 220 châm ngôn kinh điển (14 nguồn) + Widget màn hình chính tĩnh đồng bộ 3 skin, tối ưu chạy nền trên Xiaomi/Redmi (HyperOS).
- **Tech stack:** Kotlin `2.0.21`, Jetpack Compose BOM `2024.10.01`, Material 3, Navigation Compose `2.8.3`, AppCompat `1.7.0`, Room `2.6.1` (KSP `2.0.21-1.0.28`, DB version **3**), DataStore Preferences `1.1.1`, Coroutines `1.9.0`.
- **SDK & Build:** `minSdk = 26`, `targetSdk = 34`, `compileSdk = 34`, AGP `8.7.2`, Java 17, Gradle `8.9`.
- **Build & Deploy:** Máy local Windows **không cài Java/Gradle/Git**. Toàn bộ biên dịch chạy trên GitHub Actions (`.github/workflows/build-apk.yml` chạy `gradle assembleDebug --stacktrace`, upload artifact `ShiftHealth-debug-apk`).
- **Repository:** `https://github.com/trunglc29/ShiftHealth` (nhánh `main`).

## 2. Bản đồ thư mục & Các file cốt lõi
- **App Entry & Container:**
  - `MainActivity.kt` — `AppCompatActivity` edge-to-edge đồng bộ Light/Dark status/nav bar theo tổ hợp Chủ đề + Sáng/Tối hiện hành, bắt deep link `EXTRA_OPEN_QUOTE_ID` từ Widget.
  - `ShiftHealthApplication.kt` — `AppContainer` khởi tạo DB, Repository, `SleepAnalyzer`, `BedtimeScheduler`, `BackupManager` (không có cảm biến bước chân).
  - `AndroidManifest.xml` — Quyền tối giản: `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `SCHEDULE_EXACT_ALARM`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `VIBRATE` (**đã gỡ hoàn toàn** `ACTIVITY_RECOGNITION`, `FOREGROUND_SERVICE_HEALTH`, `FOREGROUND_SERVICE_DATA_SYNC`, `WAKE_LOCK`, `stepcounter`).
- **Data (`data/local/`, `data/preferences/`, `data/quotes/`, `data/repository/`):**
  - `ShiftHealthDatabase.kt` — Room DB **v3** (giữ nguyên bảng `daily_steps` cũ không sử dụng để nâng cấp không crash).
  - `SleepSessionEntity.kt` / `SleepSessionDao.kt` — Lưu phiên ngủ kèm `isGoodSleep`, `isConfirmed`.
  - `UserPreferencesRepository.kt` — DataStore lưu lịch ca, giờ nhắc, `workoutWeeklyGoal` (mặc định `4`) & `completedWorkoutDates` (`HomeWorkoutType`), Tri-Skin độc lập (`themeStyle`: `NATURE` | `WARRIOR` | `CULTIVATION`; `natureThemeMode` mặc định `LIGHT`, `warriorThemeMode` mặc định `DARK`, `cultivationThemeMode` mặc định `DARK`, `autoDarkOnK3OrSleep`, `cultivationTrackMode`), ngôn ngữ Quotes, Widget (`AUTO_THEME` mặc định), Recovery Quest, `gardenAnimationsEnabled`.
  - `ScreenStateStore.kt` — SharedPreferences lưu tức thì `idleStartTime`, `wasOfflineAtSleepStart`, `wasOfflineAtWake`, `lastScreenOffTimestamp`.
  - `MedicalQuotes.kt`, `CultivationQuotes.kt`, `PhilosophyQuotes.kt`, `VirtueDestinyQuotes.kt` — 220 câu châm ngôn chuẩn 3 ngôn ngữ (14 nguồn, 3 chủ đề).
- **Domain & Util (`domain/`, `util/`):**
  - `NetworkUtils.kt` — `isCompletelyOffline(context)` dùng `ConnectivityManager` (`ACCESS_NETWORK_STATE`), trả `true` khi không có cả `TRANSPORT_WIFI` lẫn `TRANSPORT_CELLULAR`.
  - `ShiftRotationCalculator.kt` — Giải mã ca làm theo ngày và tính khung giờ làm việc 3 ca.
  - `SleepAnalyzer.kt` — Đánh giá giấc ngủ theo 4 điều kiện đồng thời + tính `SleepStreakStats` (Vầng Trăng Dưỡng Sinh & 4 huy hiệu ngủ).
  - `BedtimeScheduler.kt` — Tính & đặt `AlarmManager.setExactAndAllowWhileIdle()` theo từng ca + chuyển ca đặc biệt (`k1/Off→k3`, `k2→k1`).
  - `DisciplineQuoteRepository.kt` — 14 `QuoteSource`, 3 `QuoteTopic`, bộ lọc đa tiêu chí & yêu thích.
  - `IronWillParser.kt` & `DisciplineMilestone.kt` — Import lịch sử Iron Will (316 mốc từ 2023+) và **9 mốc tiến hóa** (`0–2`, `3–6`, `7–13`, `14–29`, `30–59`, `60–89`, `90–179`, `180–364`, `365+` ngày):
    - `NATURE`: Hạt Mầm → Chồi Non → Trúc Non → Cây Non → Cây Nở Hoa → Khóm Trúc → Cổ Thụ → Linh Thụ → Thế Giới Thụ.
    - `WARRIOR`: Dân Binh → Bộ Binh → Tiên Phong → Hiệu Úy → Tướng Quân → Đại Tướng → Nguyên Soái → Thân Vương → Hoàng Đế.
    - **Mở trần vô hạn (>365 ngày):** Mỗi `+180 ngày` vượt mốc 365 tăng thêm 1 Cảnh giới / Tầng và 1 ngôi sao vàng, thanh tiến độ tiếp tục chạy.
  - `BackupManager.kt` — Xuất/nhập JSON (`SCHEMA_VERSION = 2`), tương thích ngược tuyệt đối: bỏ qua `dailySteps`/`stepGoal` cũ và ánh xạ `themeMode` cũ sang `themeStyle = NATURE`, `natureThemeMode = giá trị cũ`, `warriorThemeMode = DARK`.
- **Service, Receiver & Widget (`service/`, `receiver/`, `widget/`):**
  - `ShiftMonitorService.kt` — Foreground Service siêu nhẹ (`specialUse` — không bị giới hạn 6 giờ như `dataSync` trên Android 14/15), **KHÔNG cảm biến, KHÔNG WakeLock, KHÔNG vòng lặp**, bắt `SCREEN_OFF` / `SCREEN_ON` / `USER_PRESENT` / `DATE_CHANGED`, bảo vệ mốc bắt đầu ngủ qua lần sáng màn hình ngắn/snooze (>= 20p) và tự cứu phiên ngủ bị bỏ lỡ (Orphan Sleep Recovery) khi mở app hoặc khởi động lại.
  - `BedtimeAlarmReceiver.kt` — Bỏ qua nhắc ngay nếu đã bấm "Đi ngủ ngay" (6h), hoặc **màn hình tắt + Offline (`isCompletelyOffline`)**, hoặc DND / `SMART_IDLE`; luôn lên lịch chu kỳ kế tiếp.
  - `BootCompletedReceiver.kt` — Xóa trạng thái màn hình cũ, khôi phục báo thức, service và Widget sau reboot.
  - `QuoteWidgetProvider.kt` & `QuoteWidgetUpdater.kt` — AppWidget co giãn `4x1`–`4x3`, 4 kiểu nền (`DARK_GLASS`, `TRANSPARENT`, `LIGHT_GARDEN`, `WARRIOR_RED`), độ mờ 0–80%, tùy chọn ẩn/hiện số ngày.
- **UI (`ui/`, `ui/screens/`, `ui/components/`, `ui/theme/`):**
  - `OverviewScreen.kt` — Top Bar (đổi ca, đổi chủ đề `NATURE`↔`WARRIOR` 1 chạm, đổi Sáng/Tối riêng của chủ đề hiện hành), Quote Card, Hero 2 cột (`LivingGardenCanvas`/`LivingWarriorCanvas` Crossfade + đồng hồ Tự chủ), hàng 2 ô **Luyện tập hôm nay** (mở BottomSheet tập nhanh) & **Giấc ngủ & Vầng trăng**.
  - `DisciplineScreen.kt` — Khung cảnh 9 mốc toàn cảnh, đồng hồ thực, tỷ lệ sạch 30 ngày, Lá chắn 24h, Nhiệm vụ Tưới mầm, lưới 9 huy hiệu + cảnh giới vô hạn, Calm Mode 4-7-8 (đổi màu theo chủ đề), lịch sử 2023+.
  - `StatisticsScreen.kt` — Biểu đồ Giấc ngủ 7 ngày, Vầng Trăng Dưỡng Sinh + 4 huy hiệu ngủ, thẻ Luyện tập tại nhà 7 ngày, lịch sử ngủ CRUD.
  - `SettingsScreen.kt` — 2 thẻ Chủ đề có thanh 3 nút Sáng/Tối/Hệ thống riêng, Ngôn ngữ, Quotes, Widget, Mục tiêu luyện tập tuần, Ngưỡng ngủ, Lịch ca & Nhắc ngủ, Checklist **3 quyền** (`POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `Battery`), Backup JSON.
  - `LivingGardenCanvas.kt` & `LivingWarriorCanvas.kt` — Thuần Compose `Canvas` (không PNG ngoài), thích ứng riêng Light/Dark, liên kết tiến độ Luyện tập tuần & chuỗi ngủ chuẩn.
- **Resources (`res/`):** `values/strings.xml`, `values-en/strings.xml`, `values-zh-rCN/strings.xml` (**460 khóa đồng bộ 100%**); adaptive icon tông Xanh lá – Hồng – Đỏ – Vàng nâu (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `values/colors.xml`).

## 3. Các quy tắc bắt buộc KHÔNG ĐƯỢC PHÁ VỠ
- **Quy ước công ca `k3`:** Ca `k3` của ngày `D` là **`23:30` ngày `D-1` → `07:30` ngày `D`** (công tính sang ngày mới).
- **Siêu tiết kiệm pin:** Tuyệt đối KHÔNG đăng ký cảm biến `TYPE_STEP_COUNTER`, KHÔNG thêm `ACTIVITY_RECOGNITION`, KHÔNG giữ `WakeLock` hay vòng lặp polling trong Service.
- **Giấc ngủ trọn vẹn & Offline:** Chụp `wasOfflineAtSleepStart` tại `SCREEN_OFF`, chụp `wasOfflineAtWake` tại `SCREEN_ON`, lưu trọn `endMillis - startMillis` tại `USER_PRESENT` (không trừ ngưỡng chờ). Chỉ tự xác nhận khi đạt cả 4 điều kiện (đủ ngưỡng + offline cả 2 đầu + trùng giờ làm <= 20% + trong vùng ngủ tiềm năng); trường hợp còn lại đưa về `PendingConfirmation`.
- **Phong cách `WARRIOR` 100% cổ trang Phương Đông:** Chỉ dùng giáp vảy cá/giáp trụ, mũ trụ chỏm lông/kim quan/mũ bình thiên, kiếm/đại đao/trường thương, chiến kỳ chữ nhật răng cưa, nền đá chiến địa có kiếm cắm tua rua đỏ và đỉnh lửa thấp; **cấm** mô đất tròn giống nấm mồ, thanh chữ T/bia mộ, khiên tròn/kiếm chữ thập phương Tây.
- **Room Migration tường minh:** Giữ nguyên **version 3**. Mọi thay đổi schema sau này phải viết `Migration(3, 4)` tường minh, **TUYỆT ĐỐI KHÔNG** dùng `fallbackToDestructiveMigration()`.
- **Bảo toàn ID Châm ngôn & tương thích ngược JSON:** Không đổi `id` của 220 câu hiện có. Khi đọc JSON trong `BackupManager`, luôn dùng `opt*` và bỏ qua trường cũ không còn dùng.
- **Đa ngôn ngữ sạch:** Mọi chuỗi mới phải thêm đủ 3 file `strings.xml` (VI/EN/ZH-CN), khớp 100% khóa & format specifiers, escape `\'` và `&amp;`.

## 4. Quy trình đẩy code, build & lỗi cần tránh
- **Đẩy code qua GitHub REST API:** Gọi `gh.cmd` (`C:\Users\ADMIN\.gemini\config\plugins\github\skills\github\scripts\gh.cmd`) **trực tiếp ở top-level** trong `run_command` (KHÔNG bọc trong `powershell -File` vì mất `GH_TOKEN`). Tránh ký tự `|` hoặc `==` bên trong `--jq` của `gh.cmd` trên Windows (chỉ dùng biểu thức ngắn như `--jq ".sha"` hoặc parse JSON bằng PowerShell).
- **Xóa file trên GitHub:** Dùng `POST /repos/trunglc29/ShiftHealth/git/trees` với `base_tree` và entry `{ "path": "...", "mode": "100644", "type": "blob", "sha": null }`.
- **Lỗi biên dịch/CI đã từng gặp:**
  - `Intent.ACTION_TIME_CHANGED` trong Kotlin tương ứng `android.intent.action.TIME_SET` trong `AndroidManifest.xml`.
  - Trong `Canvas` (`DrawScope`), luôn import `androidx.compose.ui.unit.dp` khi dùng `.dp.toPx()`.
  - Khi tải log GitHub Actions nếu bị 403 `blob.core.windows.net`, chạy lại lệnh xem log với `BypassSandbox: true`.
- **Luôn cấp link tải APK sau mỗi lần cập nhật:** Sau khi `gh.cmd run watch <runId> -R trunglc29/ShiftHealth --exit-status` thành công, gọi `gh.cmd api repos/trunglc29/ShiftHealth/actions/runs/<runId>/artifacts` để lấy `artifactId` và luôn gửi cả link tải trực tiếp (`https://github.com/trunglc29/ShiftHealth/actions/runs/<runId>/artifacts/<artifactId>`) lẫn link trang Run.
