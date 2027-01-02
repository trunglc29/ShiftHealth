# Healthy (ShiftHealth) — Project Context

> Tài liệu ngữ cảnh rút gọn cho hội thoại mới. Đọc file này trước khi sửa mã nguồn.

## 1. Tổng quan ứng dụng & Tech Stack
- **Ứng dụng hiển thị:** **Healthy** (`applicationId = "com.shifthealth.app"` giữ nguyên tuyệt đối để cập nhật đè không mất dữ liệu, **v3.0.0**, `versionCode = 3`).
- **2 thành phần đồng bộ trong cùng 1 repo (`https://github.com/trunglc29/Healthy`, nhánh `main`, GitHub Pages `https://trunglc29.github.io/Healthy/`):**
  1. **Android Native (`app/`)**: Kotlin `2.0.21`, Jetpack Compose BOM `2024.10.01`, Material 3, Navigation Compose `2.8.3`, AppCompat `1.7.0`, Room `2.6.1` (KSP `2.0.21-1.0.28`, DB version **3**), DataStore Preferences `1.1.1`, Coroutines `1.9.0`, Lifecycle `2.8.7`. SDK: `minSdk = 26`, `targetSdk = 34`, `compileSdk = 34`, AGP `8.7.2`, Java 17, Gradle `8.9`.
  2. **Trang Web PC Tĩnh (`docs/`)**: `docs/index.html`, `docs/styles.css`, `docs/app.js`, `docs/.nojekyll` — thuần HTML5/CSS3/JS (không React/npm/build step), deploy thẳng qua GitHub Pages từ `/docs`, đồng bộ 2 chiều với Android qua **Private GitHub Gist (`healthy-sync.json`)**.
- **Build & Deploy:** Máy local Windows **không cài Java/Gradle/Git**. Toàn bộ biên dịch chạy trên GitHub Actions (`.github/workflows/build-apk.yml` chạy `gradle assembleDebug --stacktrace`, upload artifact `ShiftHealth-debug-apk`).

## 2. Tính năng cốt lõi & Bản đồ thư mục
- **App Entry & Container:**
  - `MainActivity.kt` — `AppCompatActivity` edge-to-edge đồng bộ Light/Dark status/nav bar, nhận deep link `EXTRA_OPEN_QUOTE_ID` từ Widget, gắn Screen receiver nhẹ trong tiến trình & tự kiểm tra/khôi phục giấc ngủ (`SleepWindowScheduler.evaluatePendingSleepIfUnlocked`) trong `onResume`.
  - `ShiftHealthApplication.kt` — `AppContainer` khởi tạo DB, Repository, `SleepAnalyzer`, `BedtimeScheduler`, `SleepWindowScheduler`, `BackupManager`, `GistSyncManager`.
  - `AndroidManifest.xml` — Quyền tối giản: `ACCESS_NETWORK_STATE`, `INTERNET` (cho Gist Sync), `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `SCHEDULE_EXACT_ALARM`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `VIBRATE`. **ĐÃ GỠ HOÀN TOÀN** `FOREGROUND_SERVICE` / `ShiftMonitorService` / cảm biến bước chân / `WAKE_LOCK`. Khai báo đầy đủ `<queries>` (`com.ichi2.anki`, `com.android.chrome`, `com.google.android.apps.bard`, `ACTION_MAIN/LAUNCHER`, `ACTION_VIEW` pdf/https) và `FileProvider` (`${applicationId}.fileprovider` → `res/xml/file_paths.xml`).
- **Tối ưu pin nền tuyệt đối & Giấc ngủ Offline (`domain/SleepWindowScheduler.kt`, `receiver/SleepWindowAlarmReceiver.kt`):**
  - Không còn Foreground Service chạy liên tục. Chỉ dùng `AlarmManager` đặt mốc kiểm tra nhẹ đúng trong cửa sổ giờ ngủ (mỗi 20p bên trong khung ngủ tiềm năng, tự dừng ngay khi đã xác nhận ngủ hoặc hết cửa sổ), kết hợp `ScreenStateStore` (bảo vệ mốc ngủ qua lần sáng màn hình ngắn/snooze >= 20p + Orphan Sleep Recovery khi mở app).
  - Animation lớp 5 trên tất cả Compose Canvas dùng `rememberIsAppResumed()` (`ui/components/LifecycleMotion.kt`): **dừng 100%** khi Activity không ở `Lifecycle.State.RESUMED` hoặc khi `motionEnabled = false`.
- **Lộ trình Pure IELTS 6.5 (3 Chặng) & Lối tắt tách biệt 2 mảng (`ENGLISH` / `WORKOUT`):**
  - `model/HealthyRoadmapModels.kt`, `domain/IeltsRoadmapEngine.kt`, `util/ShortcutLauncher.kt`, `ui/screens/StudyWorkoutScreen.kt`.
  - 3 chặng (`Chặng 1: A2→B1+`, `Chặng 2: 5.0→6.0`, `Chặng 3: 6.0→Pure 6.5+`) với checklist tiêu chí tốt nghiệp + checklist ngày tự thích nghi theo Ca (`K1`, `K2`, `K3→K2` dời `11:00–14:00`, `K3` 30p bảo vệ giấc ngủ, `OFF` 3.5–4h) × Chặng × Ngày A/B.
  - 2 thư viện lối tắt & PDF tách biệt (`ShortcutCategory.ENGLISH` & `ShortcutCategory.WORKOUT`): mở Chrome ưu tiên (`com.android.chrome`), chọn app cài sẵn, trích PDF bền vững (`OpenDocument` + `takePersistableUriPermission`) + tùy chọn lưu bản sao an toàn qua `FileProvider` (`files/pdfs/`). **Không có DailyDictation.**
- **Tri-Skin nâng tầm (6 bảng màu — CẤM xanh dương / cyan / đen tuyền `#000`):**
  - `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `LivingGardenCanvas.kt`, `LivingWarriorCanvas.kt`, `LivingCultivationCanvas.kt`, `SleepMoonCard.kt`, `QuoteWidgetUpdater.kt`.
  - 3 chủ đề có Sáng/Tối riêng (`NATURE`: Khu Vườn Ban Mai / Rừng Rêu Đêm; `WARRIOR`: Sa Trường Bình Minh / Đêm Huyết Chiến đỏ nâu gỗ gụ; `CULTIVATION`: Thanh Vân Ngọc Giản / Tử Khí Tu Di tím mận-vàng kim-ngọc bích) + tự tối vào ca `K3`/giờ ngủ + 6 Đồng minh đồng hành + Widget màn hình chính **100% tĩnh** tự đồng bộ 6 bảng màu.
  - `NATURE` & `WARRIOR`: giữ nguyên 9 mốc tiến hóa + mở trần vô hạn sau 365 ngày.
  - `CULTIVATION` (RTOC): 2 mạch chuẩn Hán-Việt (Võ Đạo/Tâm Đạo đến **Võ Cực** & 17 Cảnh giới Tiên Đạo đến **Chân Đế**), mở trần vô hạn.
- **Đồng bộ Private GitHub Gist (`domain/GistSyncManager.kt`):**
  - Đồng bộ 2 chiều Android ↔ PC Web App qua 1 file `healthy-sync.json` (`schemaVersion = 1`) trên Secret Gist, chỉ chạy khi người dùng bấm đồng bộ (không polling nền). Token chỉ lưu cục bộ (DataStore / `localStorage`), **tuyệt đối không lưu cứng trong mã nguồn và không xuất ra file Backup JSON**.
- **Data & Resources:**
  - `ShiftHealthDatabase.kt` (Room **v3** giữ nguyên), `UserPreferencesRepository.kt` (DataStore `shifthealth_preferences` giữ nguyên, bổ sung `roadmap`, `dailyLogs`, `shortcuts`, `gistSync`), `BackupManager.kt` (tương thích ngược tuyệt đối với JSON cũ), 220 châm ngôn (14 nguồn), **626 khóa đồng bộ 100%** trên `values/strings.xml`, `values-en/strings.xml`, `values-zh-rCN/strings.xml`.

## 3. Các quy tắc bắt buộc KHÔNG ĐƯỢC PHÁ VỠ
- **KHÔNG ĐỔI `applicationId` (`com.shifthealth.app`)**, Room DB v3 (`shifthealth.db`), hoặc DataStore name (`shifthealth_preferences`). Mọi thay đổi Room sau này phải viết `Migration(3, 4)` tường minh, **TUYỆT ĐỐI KHÔNG** dùng `fallbackToDestructiveMigration()`.
- **Quy ước công ca `k3`:** Ca `k3` của ngày `D` là **`23:30` ngày `D-1` → `07:30` ngày `D`**.
- **Pin nền cực thấp:** Không khôi phục Foreground Service chạy liên tục, không cảm biến bước chân, không WakeLock, không polling Gist nền, luôn dừng Canvas animation khi không `RESUMED`.
- **Bảo mật & sạch sẽ:** Tuyệt đối không hardcode GitHub Token, không xuất Token ra Backup JSON, không thêm DailyDictation.
- **Thẩm mỹ 6 bảng màu:** Tuyệt đối không dùng xanh dương/cyan/đen tuyền `#000`; `NATURE` không vẽ chậu cây cô lập; `WARRIOR` 100% cổ trang Phương Đông (cấm mộ phần/bia chữ T/khiên phương Tây); `CULTIVATION` chuẩn RTOC (cấm Luân Hồi Bàn/lò luyện đan/phất trần).
- **Đa ngôn ngữ sạch:** Mọi chuỗi mới phải thêm đủ 3 file `strings.xml` (VI/EN/ZH-CN), khớp 100% khóa & format specifiers, escape `\'` và `&amp;`.

## 4. Quy trình đẩy code, build & lỗi cần tránh
- **Đẩy code qua GitHub REST API:** Gọi `gh.cmd` (`C:\Users\ADMIN\.gemini\config\plugins\github\skills\github\scripts\gh.cmd`) **trực tiếp ở top-level** trong `run_command` (KHÔNG bọc trong `powershell -File`). Không dùng `|` hoặc `==` trong `--jq` của `gh.cmd`.
- **Xóa file trên GitHub:** Dùng `POST /repos/trunglc29/ShiftHealth/git/trees` với `base_tree` và entry `{ "path": "...", "mode": "100644", "type": "blob", "sha": null }`.
- **CI log 403 workaround:** Nếu `gh.cmd run view --log-failed` bị 403 `blob.core.windows.net`, chạy lại lệnh xem log với `BypassSandbox: true`.
- **Luôn cấp link tải APK sau mỗi lần cập nhật:** Lấy `artifactId` từ `repos/trunglc29/ShiftHealth/actions/runs/<runId>/artifacts` và gửi cả link tải trực tiếp lẫn link Run.
