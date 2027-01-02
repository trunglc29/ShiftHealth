(() => {
  const SYNC_FILE = "healthy-sync.json";
  const STORAGE_STATE = "healthy_pc_state_v1";
  const STORAGE_THEME = "healthy_pc_theme_v1";
  const STORAGE_GIST = "healthy_pc_gist_v1";
  const STORAGE_UI = "healthy_pc_ui_v2";
  const STORAGE_SHORTCUTS = "healthy_pc_shortcuts_v2";

  const QUOTES = Array.isArray(window.HEALTHY_QUOTES) ? window.HEALTHY_QUOTES : [];

  // ==================== IndexedDB Local PDF Storage ====================
  const PDF_DB_NAME = "healthy_pc_pdfs_v1";
  const PDF_STORE = "pdfs";

  function openPdfDb() {
    return new Promise((resolve, reject) => {
      const req = indexedDB.open(PDF_DB_NAME, 1);
      req.onupgradeneeded = () => {
        if (!req.result.objectStoreNames.contains(PDF_STORE)) {
          req.result.createObjectStore(PDF_STORE);
        }
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
  }

  async function savePdfBlob(id, file) {
    const db = await openPdfDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(PDF_STORE, "readwrite");
      tx.objectStore(PDF_STORE).put({ blob: file, name: file.name, savedAt: Date.now() }, id);
      tx.oncomplete = () => resolve(file.name);
      tx.onerror = () => reject(tx.error);
    });
  }

  async function getPdfRecord(id) {
    const db = await openPdfDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(PDF_STORE, "readonly");
      const req = tx.objectStore(PDF_STORE).get(id);
      req.onsuccess = () => resolve(req.result || null);
      req.onerror = () => reject(req.error);
    });
  }

  async function deletePdfBlob(id) {
    try {
      const db = await openPdfDb();
      const tx = db.transaction(PDF_STORE, "readwrite");
      tx.objectStore(PDF_STORE).delete(id);
    } catch {}
  }

  // ==================== 100% VI / EN / ZH Dictionary ====================
  const MILESTONE_DAYS = [0, 3, 7, 14, 30, 60, 90, 180, 365];
  const MARTIAL_DAYS = [0, 1, 3, 7, 14, 21, 30, 45, 60, 90, 135, 180, 270, 365];
  const IMMORTAL_DAYS = [0, 3, 7, 14, 21, 30, 45, 60, 75, 90, 120, 150, 180, 225, 270, 315, 365];

  const I18N = {
    vi: {
      locale: "vi-VN",
      pageTitle: "Healthy — Pure IELTS 6.5, Khu Vườn, Châm Ngôn & Tập Luyện (PC)",
      todayShift: "Hôm nay:",
      tomorrowShift: "Ngày mai:",
      shiftFull: { K1: "Ca 1 (K1) · 07:30 – 15:30", K2: "Ca 2 (K2) · 15:30 – 23:30", K3: "Ca 3 (K3) · 23:30 – 07:30", OFF: "Ngày nghỉ (OFF)" },
      shiftOptions: { K1: "K1 (07:30–15:30)", K2: "K2 (15:30–23:30)", K3: "K3 (23:30–07:30)", OFF: "OFF (Nghỉ)" },
      skinNames: { NATURE: "Khu vườn", WARRIOR: "Chiến binh", CULTIVATION: "Tu tiên", FIRE: "Lửa" },
      gardenTabNames: { NATURE: "Khu vườn", WARRIOR: "Chiến trường", CULTIVATION: "Tu tiên", FIRE: "Lửa" },
      modeLight: "Sáng",
      modeDark: "Tối",
      modeSystem: "Hệ thống",
      autoDarkK3Label: "Tự động chuyển Tối theo ca K3 / giờ ngủ (22:00 – 06:00)",
      bulkSyncClockLabel: "Đồng bộ bộ đếm giờ theo mốc mới nhất trong dữ liệu nhập",
      syncBtn: "Đồng bộ",
      syncingBtn: "Đang sync...",
      gistBtn: "Gist",
      quoteOfDay: "Châm ngôn hôm nay",
      openQuotesBtn: "Kho 220",
      statStreak: "Chuỗi Kỷ Luật",
      statSleep: "Giấc Ngủ Hôm Nay",
      statEnglish: "Tiếng Anh Hôm Nay",
      statWorkout: "Tập Luyện Hôm Nay",
      daysUnit: n => `${n} ngày`,
      bestRecord: n => `Kỷ lục: ${n} ngày`,
      sleepNone: "Chưa ghi nhận",
      sleepFromPhone: "Đồng bộ từ điện thoại",
      sleepGood: "Đạt giấc chuẩn ✓",
      sleepShort: "Chưa đủ giấc",
      sleepFmt: (h, m) => `${h}g ${m}p`,
      stageDayMeta: (s, d) => `Chặng ${s} • Ngày ${d}`,
      notSynced: "Chưa đồng bộ Gist",
      syncedAt: t => `Đồng bộ: ${t}`,
      tabEnglish: "Tiếng Anh",
      tabWorkout: "Tập luyện",
      tabQuotes: "Châm ngôn",
      quickTitle: "Lối tắt mở nhanh (1 chạm mở ngay)",
      manageBtn: "Quản lý",
      tileAdd: "Thêm",
      pdfTapPick: "Chạm chọn PDF",
      pdfReady: "PDF sẵn sàng ✓",
      roadmapTitle: "Lộ trình Pure IELTS 6.5",
      roadmapTarget: "Mục tiêu thực tế: Nghe 7.0 • Đọc 7.0 • Viết 6.0 • Nói 6.0 (6–7 tháng)",
      stageChip: n => `Chặng ${n}`,
      criteriaTitle: "Tiêu chí hoàn thành Chặng",
      collapsedSummary: (s, done, tot) => `Chặng ${s} • Đã xong ${done}/${tot} tiêu chí`,
      checklistEngTitle: "Danh sách học Tiếng Anh hôm nay",
      dayALabel: "Đang học: Ngày A (Ngữ pháp + Viết)",
      dayBLabel: "Đang học: Ngày B (Đọc + Nói)",
      swapAB: "Đổi Ngày A ↔ B",
      openAction: name => `Mở ${name} →`,
      history7dTitle: "Nhật ký 7 ngày gần nhất (Android ↔ PC)",
      history7dSub: "Giấc ngủ · Tiếng Anh · Tập luyện",
      workoutTitle: "Lịch tập Dây kháng lực hôm nay",
      workoutHintK3: "Ca K3 (23:30–07:30) • Giãn cơ nhẹ bảo vệ giấc ngủ bù",
      workoutHintReg: "Tách biệt hoàn toàn với khu Tiếng Anh • Đồng bộ ngày tập sang điện thoại",
      clkLabels: ["Ngày", "Giờ", "Phút", "Giây"],
      startFrom: d => `Bắt đầu từ ${d}`,
      nextGoal: (name, rem) => `Mốc tiếp theo: ${name} (còn ${rem} ngày)`,
      maxGoal: (name, tier, rem) => `${name} • Cảnh ${tier} (còn ${rem} ngày lên Cảnh ${tier + 1})`,
      calmBtn: "Định tâm 4-7-8",
      editStartBtn: "Sửa mốc bắt đầu",
      bulkImportBtn: "Nhập hàng loạt",
      resetBtn: "Đặt lại chuỗi",
      bulkTitle: "Nhập hàng loạt lịch sử (Iron Will)",
      bulkDesc: "Mỗi dòng 1 mốc: YYYY-MM-DD HH:mm -> YYYY-MM-DD HH:mm | ghi chú. Dòng chỉ có 1 mốc thời gian sẽ cập nhật chuỗi đang chạy. Tự chống trùng lặp & đồng bộ về điện thoại.",
      bulkPickFile: "Chọn file .txt",
      bulkTextareaLabel: "Hoặc dán nội dung trực tiếp",
      bulkRunBtn: "Nhập & Đồng bộ ngay",
      bulkSummary: (add, dup, inv, startStr) => `Đã nhập ${add} mốc mới · Bỏ qua trùng: ${dup}${inv ? ` · Lỗi dòng: ${inv}` : ""}${startStr ? ` · Bộ đếm đặt từ: ${startStr}` : ""} ✓`,
      bulkEmpty: "Hãy chọn file .txt hoặc dán dữ liệu trước khi nhập",
      shieldTitle: "🛡 Lá chắn 24 giờ đang kích hoạt",
      shieldDesc: "24 giờ đầu sau vấp ngã là thời điểm dễ tái phạm dây chuyền nhất — giữ tâm bình tĩnh và bảo vệ hạt mầm mới.",
      recoveryTitle: "🌱 Nhiệm vụ Tưới mầm hồi phục",
      recoverySub: "Hoàn thành 3 bước nhỏ để ổn định thân tâm ngay lập tức",
      rqSteps: [
        "Uống 1 ly nước đầy & hít thở sâu 4-7-8",
        "Rời khỏi phòng / thay đổi môi trường hiện tại 10 phút",
        "Chuyển năng lượng sang việc có ích (tập nhẹ, đọc sách hoặc đi ngủ sớm)"
      ],
      dismissBtn: "Ẩn",
      clean30: "Tỷ lệ sạch 30 ngày",
      cleanAll: "Tỷ lệ sạch toàn hành trình",
      bestStreak: "Kỷ lục dài nhất",
      goodSleepStreak: "Chuỗi ngủ dưỡng sinh",
      clean30Sub: (c, t) => `${c}/${t} ngày sạch`,
      sinceDate: d => `Từ ${d}`,
      recordsCount: n => `${n} cột mốc lịch sử`,
      nightsUnit: n => `${n} đêm`,
      totalGoodSleeps: n => `Tổng: ${n} giấc chuẩn`,
      milestonesTitle: "9 Mốc Tiến Hóa & Trần Vô Hạn",
      milestonesSub: "Sau 365 ngày, cứ mỗi +180 ngày tự động tăng thêm 1 Cảnh giới ★",
      cultivationTitle: "Cảnh Giới Tu Tiên (RTOC)",
      trackMartial: "Võ Đạo",
      trackImmortal: "Tiên Đạo",
      streakHistTitle: "Lịch sử hành trình Tự chủ (2023+)",
      streakHistSub: "Đồng bộ đầy đủ các mốc lịch sử từ điện thoại",
      allYears: "Tất cả năm",
      searchNotesPh: "Tìm ghi chú...",
      noHistory: "Chưa có lịch sử — bấm Đồng bộ Gist để kéo 316+ mốc từ điện thoại.",
      quotesLibTitle: "Kho 220 Châm Ngôn Kinh Điển (14 Nguồn)",
      quotesLibSub: "Tìm kiếm, lọc chủ đề/nguồn, đối chiếu song ngữ & đồng bộ ♥ với điện thoại",
      showTrans: "Hiện đối chiếu song ngữ",
      searchQuotesPh: "Tìm từ khóa (tinh khí, nhẫn, dục, an tĩnh...)...",
      allSources: "Tất cả 14 nguồn",
      topics: { ALL: "Tất cả", FAV: "♥ Yêu thích", SELF_MASTERY: "Tiết Dục · Dưỡng Sinh", MIND_CULTIVATION: "Tu Tâm · Đạo Học", DESTINY_VIRTUE: "Tích Phước · Cải Mệnh" },
      quotesCount: (n, fav) => `Hiển thị ${n} / ${QUOTES.length} câu • Đã yêu thích: ${fav}`,
      copiedQuote: "Đã chép câu châm ngôn ✓",
      calmTitle: "Định tâm — Thở 4-7-8",
      calmGuide: "Hít sâu qua mũi 4 giây · Giữ hơi 7 giây · Thở ra chậm rãi 8 giây",
      calmPhases: ["Hít vào", "Giữ hơi", "Thở ra"],
      resetTitle: "Đặt lại chuỗi Tự chủ",
      resetDesc: "Đừng tự trách bản thân. Chuỗi hiện tại sẽ được lưu vào lịch sử và mở nhiệm vụ Tưới mầm hồi phục.",
      resetNoteLabel: "Bài học rút ra / Ghi chú (tùy chọn)",
      resetConfirm: "Xác nhận đặt lại",
      resetDoneToast: "Đã lưu chuỗi cũ & khởi đầu hạt mầm mới 🌱",
      editStartTitle: "Chỉnh sửa mốc bắt đầu chuỗi",
      editStartLabel: "Ngày & giờ bắt đầu",
      editStartSaved: "Đã cập nhật mốc bắt đầu ✓",
      manageTitle: "Quản lý lối tắt",
      manageSub: "Sắp xếp thứ tự, đổi tên, gắn file PDF cục bộ hoặc đổi đường dẫn.",
      addFromManage: "+ Thêm lối tắt mới",
      closeBtn: "Đóng",
      cancelBtn: "Hủy",
      saveBtn: "Lưu",
      editorAddTitle: "Thêm lối tắt mới",
      editorEditTitle: "Chỉnh sửa lối tắt",
      editorName: "Tên hiển thị",
      editorType: "Loại lối tắt",
      editorUrl: "Đường dẫn URL",
      editorPdf: "File PDF trên máy tính (lưu trong trình duyệt)",
      pickPdfBtn: "Chọn file PDF",
      pdfNotChosen: "Chưa chọn file PDF",
      syncTitle: "Đồng bộ Private GitHub Gist",
      syncDesc: "Đồng bộ 2 chiều Ca làm, Lộ trình IELTS, Tập luyện, Khu vườn/Chuỗi kỷ luật & Châm ngôn qua healthy-sync.json.",
      tokenLabel: "GitHub Token (chỉ cần quyền gist)",
      gistIdLabel: "Gist ID (để trống để tự tạo Secret Gist mới)",
      autoSyncLabel: "Tự động đồng bộ thông minh (mở trang tự kéo + sau thao tác 2,5s tự đẩy)",
      exportJson: "Xuất JSON",
      importJson: "Nhập JSON",
      saveAndSync: "Lưu & Đồng bộ ngay",
      syncing: "Đang đồng bộ...",
      syncOk: id => `Đồng bộ thành công! Gist ID: ${id}`,
      syncToast: "Đã đồng bộ 2 chiều healthy-sync.json ✓",
      syncErr: "Lỗi đồng bộ Gist",
      pdfSavedToast: name => `Đã gắn file PDF: ${name} ✓`,
      jsonImported: "Đã nhập dữ liệu JSON ✓",
      jsonInvalid: "File JSON không hợp lệ",
      defaultEguPdf: "PDF Ngữ pháp",
      defaultWoPdf: "PDF Dây kháng lực",
      stages: [
        {
          stage: 1, name: "Chặng 1 — Dựng nền", level: "A2 → B1+", weeks: "Tuần 1–8",
          focus: "Chuẩn âm IPA & âm cuối (-s/-ed), Anki (15–25 từ mới/ngày Book 1 + Sổ lỗi), Sách PDF English Grammar in Use (4 nhóm cốt lõi: Thì, Mạo từ, Mệnh đề quan hệ, Bị động/Modals), DOL English (chép chính tả tăng dần A2→B1 + Shadowing), Gemini (sửa đoạn 60–80 từ khóa band B1+ & nói 1 phút).",
          milestones: [
            { id: "s1-book1", label: "Hoàn thành 4000 Words Book 1 & nắm vững IPA / âm cuối" },
            { id: "s1-egu", label: "Hoàn thành 4 nhóm cốt lõi Sách Ngữ pháp (EGU)" },
            { id: "s1-dictation", label: "Chép chính tả A2→B1 đạt ≥ 85% trên DOL English" },
            { id: "s1-entry50", label: "Bài kiểm tra thử đầu chặng 2 đạt ~5.0" }
          ]
        },
        {
          stage: 2, name: "Chặng 2 — Vào khuôn IELTS", level: "5.0 → 6.0", weeks: "Tuần 9–16",
          focus: "Anki (Book 2–3 + Collocations 10 chủ đề + Sổ lỗi), Ngữ pháp nâng cao (câu phức, điều kiện, rút gọn mệnh đề, so sánh số liệu Task 1), DOL / Study4 (từng Passage Reading & Section Listening), Gemini (Task 1/2 tách khung + Speaking Part 1–2).",
          milestones: [
            { id: "s2-lr65", label: "Đọc / Nghe tách phần trung bình đạt ≥ 65%" },
            { id: "s2-writing10", label: "Viết trọn vẹn ≥ 10 Task 1 & ≥ 10 Task 2 đúng bố cục" },
            { id: "s2-speak2m", label: "Nói Part 2 liên tục 2 phút không đứng hình" }
          ]
        },
        {
          stage: 3, name: "Chặng 3 — Luyện đề & Siết lỗi", level: "6.0 → Pure 6.5+", weeks: "Tuần 17–28",
          focus: "Anki (ôn duy trì 0 từ mới sách, chỉ nạp paraphrase & lỗi lặp từ đề), Study4 / DOL (12–15 Full Test Cambridge 10–19 bấm giờ thật + chữa sâu 100% câu sai), Gemini (chấm Full Writing 20p/40p theo 4 tiêu chí + phỏng vấn Speaking Part 1–2–3 trên Gemini Live).",
          milestones: [
            { id: "s3-cam3", label: "3 đề Cambridge liên tiếp đạt Reading & Listening ≥ 6.5–7.0" },
            { id: "s3-ws60", label: "Writing & Speaking chấm chặt ổn định 6.0–6.5" }
          ]
        }
      ],
      hints: {
        K1: "Ca K1 (07:30–15:30) • Gợi ý: 16:30 – 21:00",
        K2: "Ca K2 (15:30–23:30) • Gợi ý: 08:30 – 14:00",
        K2_AFTER_K3: "Ca K2 sau K3 • Tự dời: 11:00 – 14:00 (sau ngủ bù)",
        K3: "Ca K3 (23:30–07:30) • Chế độ Bảo vệ giấc ngủ",
        OFF: "Ngày nghỉ (OFF) • Chia 2 phiên Sáng & Tối"
      },
      totals: { H2: "2 giờ (2 phiên)", M30: "30 phút nhẹ", OFF: "3,5 – 4 giờ" },
      durs: { m5: "5 phút", m10: "10 phút", m20: "20 phút", m30: "30 phút", m60: "60 phút", h2: "2 giờ", h15: "1,5 – 2 giờ" },
      tasks: {
        k3Anki: ["Anki duy trì (Hôm nay = 0 từ mới)", "Chỉ dọn thẻ đến hạn + Sổ lỗi — không nạp từ mới để bảo vệ não ca đêm"],
        k3Listen: ["Nghe thả lỏng nhẹ nhàng", "Nghe lại bài cũ hoặc audio ngắn thư giãn trên DOL trước/sau giờ nghỉ"],
        offMorning: ["Phiên Sáng — Anki + Luyện chuyên sâu", [
          "Anki 30 phút + Học sâu 2 Unit EGU & chép chính tả/viết đoạn hoàn chỉnh",
          "Anki 30 phút + Làm 1 Passage Reading + 2 Section Listening bấm giờ & viết 1 bài Task 1/2",
          "Anki 30 phút (0 từ mới sách) + Làm Full Test Reading/Listening Cambridge bấm giờ thật"
        ]],
        offEvening: ["Phiên Tối — Chữa 100% lỗi sai + Speaking Live", "Chữa sâu mọi câu sai nạp vào Sổ lỗi + Phỏng vấn Speaking 20–30 phút trên Gemini Live"],
        k12Anki: ["Phiên 1 — Anki (Từ vựng & Sổ lỗi)", [
          "Dọn Sổ lỗi + thẻ ôn trước + 15–25 từ mới Book 1 (giữ ≤ 30p tránh dồn thẻ)",
          "Dọn Sổ lỗi + thẻ ôn + 20–25 từ mới Book 2–3 / Collocations 10 chủ đề",
          "Ôn duy trì 0 từ mới sách — chỉ nạp paraphrase & lỗi lặp từ đề Cambridge"
        ]],
        k12Listen: [
          ["Phiên 2a — IPA / Chép chính tả A2→B1 + Shadowing", "Chép chính tả từ A2 lên B1 trên DOL English rồi Shadowing 10p rõ âm cuối (-s/-ed)"],
          ["Phiên 2a — 1–2 Section Listening + Chữa lỗi", "Làm Section Listening trên DOL / Study4 và chép kỹ chỗ nghe sót"],
          ["Phiên 2a — Listening Full Test + Bẫy Paraphrase", "Làm đề Listening Cambridge bấm giờ trên Study4 / DOL + soi bẫy paraphrase"]
        ],
        k12BlockA: ["Phiên 2b (Ngày A) — Ngữ pháp + Viết với Gemini", [
          "Học 1 Unit PDF Ngữ pháp (4 nhóm cốt lõi) → Viết đoạn 60–80 từ gửi Gemini sửa → nạp lỗi vào Anki",
          "Ngữ pháp nâng cao (câu phức/so sánh số liệu) → Viết Task 1/2 tách khung gửi Gemini chấm",
          "Viết Full Task 1 (20p) hoặc Task 2 (40p) → Gemini chấm 4 tiêu chí → nạp lỗi vào Sổ lỗi"
        ]],
        k12BlockB: ["Phiên 2b (Ngày B) — Đọc + Nói trên Gemini Live", [
          "Đọc 1 bài ngắn trên DOL rút từ hay → Luyện nói tự do 1–15 phút cùng Gemini Live",
          "Làm 1 Passage Reading trên DOL/Study4 → Luyện Speaking Part 1–2 cùng Gemini Live (15–20p)",
          "Làm Reading Cambridge bấm giờ trên Study4 → Phỏng vấn Speaking Part 1–2–3 qua Gemini Live"
        ]],
        woK3: [
          ["Giãn cơ cổ vai gáy & mở ngực (Ca K3)", "Xoay khớp nhẹ 5 phút + kéo dây kháng lực mở lưng trên giải tỏa mỏi ca đêm"],
          ["Thở sâu & thả lỏng thắt lưng", "Tư thế Mèo–Bò + giãn gân kheo nhẹ giúp dễ vào giấc ngủ bù ban ngày"]
        ],
        woReg: [
          ["Khởi động khớp & Dây kháng lực thân trên", "3 hiệp kéo dây ngang vai (Band Pull-Apart) + kéo lưng / đẩy ngực theo giáo án PDF"],
          ["Dây kháng lực thân dưới & Cơ lõi", "3 hiệp Squat dây kháng lực / Cầu mông + Plank giữ 45–60 giây"],
          ["Giãn cơ hồi phục sau buổi tập", "Giãn vai, lưng dưới và gân kheo — tích hoàn thành buổi tập hôm nay"]
        ]
      },
      ranks: {
        NATURE: ["Hạt Mầm", "Chồi Non", "Trúc Non", "Cây Non", "Cây Nở Hoa", "Khóm Trúc", "Cổ Thụ", "Linh Thụ", "Thế Giới Thụ"],
        WARRIOR: ["Dân Binh", "Bộ Binh", "Tiên Phong", "Hiệu Úy", "Tướng Quân", "Đại Tướng", "Nguyên Soái", "Thân Vương", "Hoàng Đế"],
        FIRE: ["Đốm Lửa Nhỏ", "Tia Lửa Ấm", "Bếp Lửa Trại", "Lửa Hồng Rực", "Ánh Hỏa Thung Lũng", "Ngọn Lửa Ráng Chiều", "Hồng Viêm Tỏa Sáng", "Thánh Hỏa Bừng Cháy", "Bất Diệt Hồng Viêm"],
        MARTIAL: ["Tam Lưu", "Nhị Lưu", "Nhất Lưu", "Tuyệt Đỉnh", "Tam Hoa Tụ Đỉnh", "Ngũ Khí Triều Nguyên", "Đăng Phong Tạo Cực", "Việt Đạo Nhập Thiên", "Việt Đạo Đạp Thiên", "Việt Đạo Toái Thiên", "Đệ Nhất Bộ", "Đệ Nhị Bộ", "Đệ Tam Bộ", "Võ Cực"],
        IMMORTAL: ["Luyện Khí", "Trúc Khí", "Kết Đan", "Nguyên Anh", "Thiên Tượng", "Tứ Trục", "Hợp Thể", "Toái Tinh", "Thánh Khí", "Nhập Niết", "Thi Giải Tiên", "Thượng Tiên", "Đại La Tiên", "Tiên Quân / Thiên Vương", "Tối Thượng Thần", "Thiên Tôn", "Chân Đế"]
      },
      tierLabel: t => `Cảnh ${t}`,
      geminiBtn: "Prompt Gemini",
      geminiTitle: s => `Bộ Prompt Gemini chuẩn Chặng ${s}`,
      geminiSub: "Khóa đúng Band mục tiêu (không sửa lố từ C2 khó nhớ) & tự tạo thẻ Sổ lỗi Anki",
      geminiCopyOnly: "Chép Prompt",
      geminiCopyOpen: "Chép & Mở Gemini →",
      geminiCopied: "Đã chép Prompt vào bộ nhớ tạm ✓",
      geminiPrompts: {
        titles: [
          "1. Chấm & Sửa Writing + Tạo thẻ Anki",
          "2. Luyện Speaking 1-1 (Gemini Live)",
          "3. Giải phẫu Bẫy Reading / Listening"
        ],
        writing: [
          "Mình đang ở trình độ A2 hướng lên B1+ (mục tiêu IELTS 6.5). Hãy sửa đoạn văn 60–80 từ dưới đây: 1) Chỉ rõ từng lỗi ngữ pháp (Thì, Mạo từ, Số ít/nhiều, Mệnh đề); 2) Viết lại bản chuẩn B1+ tự nhiên, dễ nhớ (TUYỆT ĐỐI KHÔNG dùng từ vựng C2 hoa mỹ); 3) Xuất 3 thẻ Anki ngắn dạng [Câu sai -> Câu đúng | Giải thích 1 dòng] để mình nạp vào Sổ lỗi:\n\n[Dán đoạn văn vào đây]",
          "Đóng vai giám khảo IELTS, chấm bài Writing (mục tiêu Band 6.0 vững) theo 4 tiêu chí TR/TA, CC, LR, GRA: 1) Chỉ ra các lỗi làm tụt điểm xuống 5.0–5.5; 2) Nâng cấp từng câu sang Band 6.0–6.5 rõ ý, tự nhiên (không dùng từ C2 sáo rỗng); 3) Trích 5 thẻ Anki [Lỗi của mình -> Cách diễn đạt Band 6.5]:\n\n[Dán đề & bài viết vào đây]",
          "Đóng vai giám khảo IELTS chấm khắt khe bài Full Writing này (mục tiêu Pure 6.5+): 1) Chấm điểm chi tiết 4 tiêu chí & chỉ rõ câu nào đang kéo điểm xuống dưới 6.0; 2) Viết lại các câu yếu lên chuẩn Band 6.5–7.0 học thuật tự nhiên; 3) Liệt kê 5 lỗi lặp/Collocation cần đưa ngay vào 01. Error Log trên Anki:\n\n[Dán đề & bài viết vào đây]"
        ],
        speaking: [
          "Mình đang ở trình độ A2–B1 luyện lên IELTS 6.5. Hãy trò chuyện tiếng Anh chậm rãi với mình về chủ đề quen thuộc từng câu một. Sau mỗi câu mình nói, hãy sửa ngắn gọn lỗi ngữ pháp/âm cuối rồi gợi ý 1 cách nói B1+ tự nhiên hơn trước khi hỏi câu tiếp theo.",
          "Hãy đóng vai người hướng dẫn IELTS Speaking (mục tiêu Band 6.0). Hỏi mình 4 câu Part 1 rồi cho 1 đề Cue Card Part 2 để mình nói liên tục 2 phút. Sau khi mình trả lời xong, hãy nhận xét cách mở rộng ý (Idea expansion) và sửa 3 lỗi diễn đạt sang cụm từ Band 6.0–6.5 dễ dùng.",
          "Hãy đóng vai giám khảo thi thử Full IELTS Speaking Part 1, Part 2 và Part 3 (hỏi liền mạch đúng phong cách phòng thi, không nhắc bài giữa chừng). Kết thúc buổi thi, hãy chấm điểm chặt 4 tiêu chí (FC, LR, GRA, P) và chỉ ra 5 câu mình nói chưa tự nhiên kèm bản nâng cấp Band 6.5+."
        ],
        trap: "Mình vừa làm sai câu IELTS Reading/Listening này. Hãy giải thích ngắn gọn: 1) Cặp từ Paraphrase giữa Câu hỏi và Bài đọc/Transcript; 2) Tại sao đáp án mình chọn là bẫy (Distractor); 3) Tạo 1 thẻ Anki [Cụm từ trong câu hỏi = Cụm đồng nghĩa trong bài] để mình ôn:\n\n[Dán câu hỏi + đoạn văn/transcript + đáp án bạn chọn]"
      }
    },

    en: {
      locale: "en-US",
      pageTitle: "Healthy — Pure IELTS 6.5, Garden, Quotes & Workout (PC)",
      todayShift: "Today:",
      tomorrowShift: "Tomorrow:",
      shiftFull: { K1: "Shift 1 (K1) · 07:30 – 15:30", K2: "Shift 2 (K2) · 15:30 – 23:30", K3: "Shift 3 (K3) · 23:30 – 07:30", OFF: "Day Off (OFF)" },
      shiftOptions: { K1: "K1 (07:30–15:30)", K2: "K2 (15:30–23:30)", K3: "K3 (23:30–07:30)", OFF: "OFF (Rest)" },
      skinNames: { NATURE: "Nature", WARRIOR: "Warrior", CULTIVATION: "Cultivation", FIRE: "Flame" },
      gardenTabNames: { NATURE: "Garden", WARRIOR: "Battlefield", CULTIVATION: "Cultivation", FIRE: "Flame" },
      modeLight: "Light",
      modeDark: "Dark",
      modeSystem: "System",
      autoDarkK3Label: "Auto-Dark on Shift K3 or Night Hours (22:00 – 06:00)",
      bulkSyncClockLabel: "Sync live streak timer to the latest imported timestamp",
      syncBtn: "Sync",
      syncingBtn: "Syncing...",
      gistBtn: "Gist",
      quoteOfDay: "Quote of the Day",
      openQuotesBtn: "220 Quotes",
      statStreak: "Discipline Streak",
      statSleep: "Today's Sleep",
      statEnglish: "Today's English",
      statWorkout: "Today's Workout",
      daysUnit: n => `${n} days`,
      bestRecord: n => `Best: ${n} days`,
      sleepNone: "Not recorded",
      sleepFromPhone: "Synced from phone",
      sleepGood: "Good sleep ✓",
      sleepShort: "Short sleep",
      sleepFmt: (h, m) => `${h}h ${m}m`,
      stageDayMeta: (s, d) => `Stage ${s} • Day ${d}`,
      notSynced: "Not synced yet",
      syncedAt: t => `Synced: ${t}`,
      tabEnglish: "English",
      tabWorkout: "Workout",
      tabQuotes: "Quotes",
      quickTitle: "Quick Shortcuts (1-Tap Launch)",
      manageBtn: "Manage",
      tileAdd: "Add",
      pdfTapPick: "Click to pick PDF",
      pdfReady: "PDF ready ✓",
      roadmapTitle: "Pure IELTS 6.5 Roadmap",
      roadmapTarget: "Practical target: L 7.0 • R 7.0 • W 6.0 • S 6.0 (6–7 months)",
      stageChip: n => `Stage ${n}`,
      criteriaTitle: "Stage Graduation Criteria",
      collapsedSummary: (s, done, tot) => `Stage ${s} • ${done}/${tot} criteria done`,
      checklistEngTitle: "Today's English Checklist",
      dayALabel: "Active: Day A (Grammar + Writing)",
      dayBLabel: "Active: Day B (Reading + Speaking)",
      swapAB: "Swap Day A ↔ B",
      openAction: name => `Open ${name} →`,
      history7dTitle: "Last 7 Days Activity (Android ↔ PC)",
      history7dSub: "Sleep · English · Workout",
      workoutTitle: "Today's Resistance Band Workout",
      workoutHintK3: "Shift K3 (23:30–07:30) • Light mobility to protect recovery sleep",
      workoutHintReg: "Strictly separate from English • Syncs directly with phone",
      clkLabels: ["Days", "Hrs", "Min", "Sec"],
      startFrom: d => `Started ${d}`,
      nextGoal: (name, rem) => `Next: ${name} (${rem}d left)`,
      maxGoal: (name, tier, rem) => `${name} • Tier ${tier} (${rem}d to Tier ${tier + 1})`,
      calmBtn: "Calm 4-7-8",
      editStartBtn: "Edit Start",
      bulkImportBtn: "Bulk Import",
      resetBtn: "Reset Streak",
      bulkTitle: "Bulk Import History (Iron Will)",
      bulkDesc: "One record per line: YYYY-MM-DD HH:mm -> YYYY-MM-DD HH:mm | note. A single-timestamp line updates your active running streak. Auto-deduplicated & synced to Android.",
      bulkPickFile: "Pick .txt File",
      bulkTextareaLabel: "Or paste text directly",
      bulkRunBtn: "Import & Sync Now",
      bulkSummary: (add, dup, inv, startStr) => `Imported ${add} new · Skipped duplicates: ${dup}${inv ? ` · Invalid: ${inv}` : ""}${startStr ? ` · Timer set from: ${startStr}` : ""} ✓`,
      bulkEmpty: "Please select a .txt file or paste text first",
      shieldTitle: "🛡 24-Hour Shield Active",
      shieldDesc: "The first 24 hours after a slip are the most vulnerable — stay calm and protect your new seed.",
      recoveryTitle: "🌱 Recovery Sprout Quest",
      recoverySub: "Complete 3 quick steps to steady mind & body immediately",
      rqSteps: [
        "Drink a full glass of water & do 4-7-8 breathing",
        "Step away / change your environment for 10 minutes",
        "Channel energy into a positive action (stretch, read, or sleep early)"
      ],
      dismissBtn: "Hide",
      clean30: "30-Day Clean Rate",
      cleanAll: "All-Time Clean Rate",
      bestStreak: "Longest Streak",
      goodSleepStreak: "Healing Sleep Streak",
      clean30Sub: (c, t) => `${c}/${t} clean days`,
      sinceDate: d => `Since ${d}`,
      recordsCount: n => `${n} historical logs`,
      nightsUnit: n => `${n} nights`,
      totalGoodSleeps: n => `Total: ${n} good sleeps`,
      milestonesTitle: "9 Evolution Milestones & Infinite Tiers",
      milestonesSub: "After 365 days, every +180 days unlocks a new Tier ★",
      cultivationTitle: "Cultivation Realms (RTOC)",
      trackMartial: "Martial Dao",
      trackImmortal: "Immortal Dao",
      streakHistTitle: "Discipline History (2023+)",
      streakHistSub: "Full history synced seamlessly from your phone",
      allYears: "All years",
      searchNotesPh: "Search notes...",
      noHistory: "No history yet — click Sync to pull your 2023+ streaks from Android.",
      quotesLibTitle: "220 Classical Quotes (14 Sources)",
      quotesLibSub: "Search, filter by topic/source, bilingual toggle & 2-way ♥ sync",
      showTrans: "Show bilingual translation",
      searchQuotesPh: "Search keywords (qi, calm, virtue, essence...)...",
      allSources: "All 14 sources",
      topics: { ALL: "All", FAV: "♥ Favorites", SELF_MASTERY: "Vitality & Restraint", MIND_CULTIVATION: "Mind & Dao", DESTINY_VIRTUE: "Virtue & Destiny" },
      quotesCount: (n, fav) => `Showing ${n} / ${QUOTES.length} quotes • Favorites: ${fav}`,
      copiedQuote: "Quote copied ✓",
      calmTitle: "Calm Mode — 4-7-8 Breathing",
      calmGuide: "Inhale 4s · Hold 7s · Exhale slowly 8s",
      calmPhases: ["Inhale", "Hold", "Exhale"],
      resetTitle: "Reset Discipline Streak",
      resetDesc: "No self-blame. Your current streak will be archived in history and Recovery Quest will open.",
      resetNoteLabel: "Lesson learned / Note (optional)",
      resetConfirm: "Confirm Reset",
      resetDoneToast: "Archived streak & planted a fresh seed 🌱",
      editStartTitle: "Edit Streak Start Time",
      editStartLabel: "Start date & time",
      editStartSaved: "Start time updated ✓",
      manageTitle: "Manage Shortcuts",
      manageSub: "Reorder, rename, attach a local PDF, or update URLs.",
      addFromManage: "+ Add New Shortcut",
      closeBtn: "Close",
      cancelBtn: "Cancel",
      saveBtn: "Save",
      editorAddTitle: "Add Shortcut",
      editorEditTitle: "Edit Shortcut",
      editorName: "Display Title",
      editorType: "Shortcut Type",
      editorUrl: "URL",
      editorPdf: "Local PC PDF file (stored safely in browser IndexedDB)",
      pickPdfBtn: "Pick PDF File",
      pdfNotChosen: "No PDF selected",
      syncTitle: "Private GitHub Gist Sync",
      syncDesc: "2-way sync of Shifts, IELTS Roadmap, Workouts, Garden/Streaks & Quotes via healthy-sync.json.",
      tokenLabel: "GitHub Token (gist scope only)",
      gistIdLabel: "Gist ID (leave blank to auto-create Secret Gist)",
      autoSyncLabel: "Smart Auto-Sync (auto-pull on open + auto-push 2.5s after edits)",
      exportJson: "Export JSON",
      importJson: "Import JSON",
      saveAndSync: "Save & Sync Now",
      syncing: "Syncing...",
      syncOk: id => `Synced successfully! Gist ID: ${id}`,
      syncToast: "2-way sync healthy-sync.json succeeded ✓",
      syncErr: "Gist sync failed",
      pdfSavedToast: name => `PDF attached: ${name} ✓`,
      jsonImported: "JSON imported ✓",
      jsonInvalid: "Invalid JSON file",
      defaultEguPdf: "Grammar PDF",
      defaultWoPdf: "Band Guide PDF",
      stages: [
        {
          stage: 1, name: "Stage 1 — Foundation", level: "A2 → B1+", weeks: "Weeks 1–8",
          focus: "IPA & ending sounds (-s/-ed), Anki (15–25 new Book 1 words/day + Error Log), English Grammar in Use PDF (4 core groups: Tenses, Articles, Relative Clauses, Passive/Modals), DOL English (graduated A2→B1 dictation + shadowing), Gemini (B1+ locked 60–80w feedback & 1-min speaking).",
          milestones: [
            { id: "s1-book1", label: "Finish 4000 Words Book 1 & master IPA / ending sounds" },
            { id: "s1-egu", label: "Finish 4 core groups in English Grammar in Use" },
            { id: "s1-dictation", label: "Reach ≥ 85% accuracy on A2→B1 dictation on DOL English" },
            { id: "s1-entry50", label: "Score ~5.0 on Stage 2 entry placement test" }
          ]
        },
        {
          stage: 2, name: "Stage 2 — IELTS Structure", level: "5.0 → 6.0", weeks: "Weeks 9–16",
          focus: "Anki (Books 2–3 + 10-topic Collocations + Error Log), Advanced Grammar (complex sentences, conditionals, reduced clauses, Task 1 comparisons), DOL / Study4 (individual Reading Passages & Listening Sections), Gemini (Task 1/2 outlines + Speaking Parts 1–2).",
          milestones: [
            { id: "s2-lr65", label: "Average ≥ 65% on sectional Reading & Listening" },
            { id: "s2-writing10", label: "Complete ≥ 10 Task 1 & ≥ 10 Task 2 essays with clear structure" },
            { id: "s2-speak2m", label: "Speak Part 2 continuously for 2 minutes without freezing" }
          ]
        },
        {
          stage: 3, name: "Stage 3 — Full Tests & Error Tightening", level: "6.0 → Pure 6.5+", weeks: "Weeks 17–28",
          focus: "Anki (maintenance only: 0 new book words, log paraphrases & test mistakes), Study4 / DOL (12–15 timed Cambridge 10–19 Full Tests + 100% deep review), Gemini (strict 4-criteria grading for timed Writing + full Part 1–2–3 Speaking mock on Gemini Live).",
          milestones: [
            { id: "s3-cam3", label: "3 consecutive Cambridge tests with R & L ≥ 6.5–7.0" },
            { id: "s3-ws60", label: "Stable 6.0–6.5 on strict Writing & Speaking reviews" }
          ]
        }
      ],
      hints: {
        K1: "Shift K1 (07:30–15:30) • Suggested: 16:30 – 21:00",
        K2: "Shift K2 (15:30–23:30) • Suggested: 08:30 – 14:00",
        K2_AFTER_K3: "Shift K2 after K3 • Shifted to 11:00 – 14:00 (post-sleep)",
        K3: "Shift K3 (23:30–07:30) • Sleep Protection Mode",
        OFF: "Day Off (OFF) • 2 sessions (Morning & Evening)"
      },
      totals: { H2: "2 hrs (2 sessions)", M30: "30 min light", OFF: "3.5 – 4 hrs" },
      durs: { m5: "5 min", m10: "10 min", m20: "20 min", m30: "30 min", m60: "60 min", h2: "2 hrs", h15: "1.5 – 2 hrs" },
      tasks: {
        k3Anki: ["Anki Maintenance (Today = 0 new words)", "Clear due reviews + Error Log only — no new cards to protect night-shift recovery"],
        k3Listen: ["Relaxed Light Listening", "Replay a familiar clip or short audio on DOL before/after rest"],
        offMorning: ["Morning Session — Anki + Deep Practice", [
          "Anki 30 min + Study 2 EGU Units deeply & complete dictation/paragraph writing",
          "Anki 30 min + Timed 1 Reading Passage + 2 Listening Sections & 1 Task 1/2 essay",
          "Anki 30 min (0 new book words) + Timed Cambridge Reading/Listening Full Test"
        ]],
        offEvening: ["Evening Session — 100% Error Review + Speaking Live", "Review every mistake into Error Log + 20–30 min Speaking mock on Gemini Live"],
        k12Anki: ["Session 1 — Anki (Vocab & Error Log)", [
          "Clear Error Log + due reviews first + 15–25 new Book 1 words (cap ≤ 30m to avoid review pile-up)",
          "Clear Error Log + due reviews + 20–25 new Book 2–3 / 10-topic Collocations",
          "Maintenance only (0 new book words) — add paraphrases & Cambridge mistakes"
        ]],
        k12Listen: [
          ["Session 2a — IPA / A2→B1 Dictation + Shadowing", "Graduated A2→B1 dictation on DOL English then 10m shadowing focusing on ending sounds"],
          ["Session 2a — 1–2 Listening Sections + Review", "Do Listening sections on DOL / Study4 and transcribe missed spots"],
          ["Session 2a — Full Listening Test + Paraphrase Traps", "Timed Cambridge Listening on Study4 / DOL + analyze paraphrase traps"]
        ],
        k12BlockA: ["Session 2b (Day A) — Grammar + Writing with Gemini", [
          "Study 1 Grammar PDF Unit → Write 60–80 words for Gemini feedback → log mistakes in Anki",
          "Advanced grammar (complex/comparisons) → Write structured Task 1/2 for Gemini review",
          "Timed Full Task 1 (20m) or Task 2 (40m) → Gemini 4-criteria grading → add to Error Log"
        ]],
        k12BlockB: ["Session 2b (Day B) — Reading + Speaking on Gemini Live", [
          "Read 1 short passage on DOL to mine vocabulary → 1–15 min free speaking on Gemini Live",
          "Do 1 Reading Passage on DOL/Study4 → Practice Speaking Parts 1–2 on Gemini Live (15–20m)",
          "Timed Cambridge Reading on Study4 → Full Speaking Part 1–2–3 interview on Gemini Live"
        ]],
        woK3: [
          ["Neck/Shoulder Mobility & Chest Opener (Shift K3)", "5 min gentle joint warm-up + light band pull-aparts to ease night-shift tension"],
          ["Deep Breathing & Lower Back Release", "Cat–Cow + light hamstring stretch to transition smoothly into daytime recovery sleep"]
        ],
        woReg: [
          ["Joint Warm-up & Upper Body Resistance Band", "3 sets Band Pull-Apart + Band Row / Chest Press following your PDF guide"],
          ["Lower Body Resistance Band & Core", "3 sets Band Squat / Glute Bridge + 45–60s Plank hold"],
          ["Post-Workout Recovery Stretch", "Stretch shoulders, lower back & hamstrings — check off today's workout"]
        ]
      },
      ranks: {
        NATURE: ["Seedling", "Sprout", "Young Bamboo", "Sapling", "Blooming Tree", "Bamboo Grove", "Ancient Tree", "Spirit Tree", "World Tree"],
        WARRIOR: ["Militia", "Foot Soldier", "Vanguard", "Captain", "General", "Grand General", "Marshal", "Prince", "Emperor"],
        FIRE: ["Tiny Spark", "Warm Ember", "Hearth Flame", "Blazing Hearth", "Valley Bonfire", "Dusk Inferno", "Radiant Blaze", "Sacred Phoenix Fire", "Undying Crimson Flame"],
        MARTIAL: ["3rd-Rate", "2nd-Rate", "1st-Rate", "Peak", "Three Flowers", "Five Qi", "Pinnacle", "Entering Heaven", "Treading Heaven", "Shattering Heaven", "First Step", "Second Step", "Third Step", "Martial Apex"],
        IMMORTAL: ["Qi Refining", "Qi Building", "Core Formation", "Nascent Soul", "Heavenly Being", "Four-Axis", "Integration", "Star Shattering", "Sacred Vessel", "Entering Nirvana", "Corpse-Release", "True Immortal", "Daluo Immortal", "Immortal Lord", "Supreme Deity", "Heavenly Venerable", "True Emperor"]
      },
      tierLabel: t => `Tier ${t}`,
      geminiBtn: "Gemini Prompts",
      geminiTitle: s => `Stage ${s} Gemini IELTS Prompts`,
      geminiSub: "Band-locked feedback (no unnatural C2 fluff) & ready-to-paste Anki Error Log cards",
      geminiCopyOnly: "Copy Prompt",
      geminiCopyOpen: "Copy & Open Gemini →",
      geminiCopied: "Prompt copied to clipboard ✓",
      geminiPrompts: {
        titles: [
          "1. Writing Correction + Anki Cards",
          "2. 1-on-1 Speaking Coach (Gemini Live)",
          "3. Reading / Listening Trap Decoder"
        ],
        writing: [
          "I am at A2 building toward B1+ (target IELTS 6.5). Please check my 60–80 word paragraph below: 1) Point out grammar errors (tenses, articles, singular/plural, clauses); 2) Rewrite a clean, natural B1+ version (DO NOT use flowery C2 words); 3) Output 3 short Anki cards [Wrong -> Right | 1-line rule] for my Error Log:\n\n[Paste paragraph here]",
          "Act as an IELTS examiner and review my Writing (target solid Band 6.0) across TR/TA, CC, LR, GRA: 1) Highlight mistakes pulling me down to 5.0–5.5; 2) Upgrade sentences to clear, reproducible Band 6.0–6.5 English (no memorized C2 clichés); 3) Extract 5 Anki cards [My mistake -> Band 6.5 phrasing]:\n\n[Paste prompt & essay here]",
          "Act as a strict IELTS examiner grading this timed Full Writing (target Pure 6.5+): 1) Score all 4 criteria strictly & pinpoint sentences dropping below 6.0; 2) Rewrite weak sentences to natural academic Band 6.5–7.0; 3) Output 5 recurring error/collocation cards for my Anki 01. Error Log:\n\n[Paste prompt & essay here]"
        ],
        speaking: [
          "I am at A2–B1 preparing for IELTS 6.5. Let's practice everyday English one question at a time at a clear pace. After each answer, briefly fix my grammar/ending sounds and suggest 1 natural B1+ phrasing before asking the next question.",
          "Act as an IELTS Speaking coach (target Band 6.0). Ask me 4 Part 1 questions, then give me 1 Part 2 Cue Card for a 2-minute talk. Afterward, coach my idea expansion and upgrade 3 awkward phrases into natural Band 6.0–6.5 expressions.",
          "Act as a strict IELTS Speaking examiner for a full mock test (Part 1, Part 2, and Part 3 uninterrupted). At the end, score all 4 criteria (FC, LR, GRA, P) strictly and show 5 upgrades from my actual answers to Band 6.5+."
        ],
        trap: "I got this IELTS Reading/Listening question wrong. Explain concisely: 1) Exact paraphrase mapping between Question and Passage/Transcript; 2) Why my chosen option is a distractor trap; 3) One Anki card [Question phrase = Passage synonym]:\n\n[Paste question + passage/transcript + your answer]"
      }
    },

    zh: {
      locale: "zh-CN",
      pageTitle: "Healthy — Pure IELTS 6.5、花园、箴言与锻炼 (PC)",
      todayShift: "今日：",
      tomorrowShift: "明日：",
      shiftFull: { K1: "早班 (K1) · 07:30 – 15:30", K2: "中班 (K2) · 15:30 – 23:30", K3: "夜班 (K3) · 23:30 – 07:30", OFF: "休息日 (OFF)" },
      shiftOptions: { K1: "K1 (07:30–15:30)", K2: "K2 (15:30–23:30)", K3: "K3 (23:30–07:30)", OFF: "OFF (休)" },
      skinNames: { NATURE: "花园", WARRIOR: "战将", CULTIVATION: "修仙", FIRE: "烈焰" },
      gardenTabNames: { NATURE: "花园", WARRIOR: "战场", CULTIVATION: "修仙", FIRE: "烈焰" },
      modeLight: "浅色",
      modeDark: "深色",
      modeSystem: "跟随系统",
      autoDarkK3Label: "K3 夜班或夜间时段 (22:00 – 06:00) 自动切换深色",
      bulkSyncClockLabel: "按导入数据的最新时间自动同步当前计时器",
      syncBtn: "同步",
      syncingBtn: "同步中...",
      gistBtn: "Gist",
      quoteOfDay: "每日箴言",
      openQuotesBtn: "220条",
      statStreak: "自律连胜",
      statSleep: "今日睡眠",
      statEnglish: "今日英语",
      statWorkout: "今日锻炼",
      daysUnit: n => `${n} 天`,
      bestRecord: n => `最高：${n} 天`,
      sleepNone: "暂无记录",
      sleepFromPhone: "从手机同步",
      sleepGood: "睡眠达标 ✓",
      sleepShort: "睡眠偏短",
      sleepFmt: (h, m) => `${h}时${m}分`,
      stageDayMeta: (s, d) => `第 ${s} 阶段 • ${d}日`,
      notSynced: "尚未同步 Gist",
      syncedAt: t => `同步：${t}`,
      tabEnglish: "英语",
      tabWorkout: "锻炼",
      tabQuotes: "箴言",
      quickTitle: "快捷入口（一键直达）",
      manageBtn: "管理",
      tileAdd: "添加",
      pdfTapPick: "点击选择 PDF",
      pdfReady: "PDF 就绪 ✓",
      roadmapTitle: "Pure IELTS 6.5 路线图",
      roadmapTarget: "实战目标：听 7.0 • 读 7.0 • 写 6.0 • 说 6.0（6–7个月）",
      stageChip: n => `第 ${n} 阶段`,
      criteriaTitle: "阶段通关标准",
      collapsedSummary: (s, done, tot) => `第 ${s} 阶段 • 已完成 ${done}/${tot} 项`,
      checklistEngTitle: "今日英语学习清单",
      dayALabel: "当前：A日（语法 + 写作）",
      dayBLabel: "当前：B日（阅读 + 口语）",
      swapAB: "切换 A ↔ B 日",
      openAction: name => `打开 ${name} →`,
      history7dTitle: "近 7 天记录（Android ↔ PC 同步）",
      history7dSub: "睡眠 · 英语 · 锻炼",
      workoutTitle: "今日弹力带训练清单",
      workoutHintK3: "K3 夜班 (23:30–07:30) • 轻度拉伸护眠",
      workoutHintReg: "与英语区完全独立 • 打卡直接同步至手机",
      clkLabels: ["天", "时", "分", "秒"],
      startFrom: d => `起始于 ${d}`,
      nextGoal: (name, rem) => `下一里程碑：${name}（还差 ${rem} 天）`,
      maxGoal: (name, tier, rem) => `${name} • 第 ${tier} 境（距下境还差 ${rem} 天）`,
      calmBtn: "定心 4-7-8",
      editStartBtn: "修改起点",
      bulkImportBtn: "批量导入",
      resetBtn: "重置连胜",
      bulkTitle: "批量导入历程 (Iron Will)",
      bulkDesc: "每行一条：YYYY-MM-DD HH:mm -> YYYY-MM-DD HH:mm | 备注。仅含单个时间点的行会更新当前连胜起点。自动去重并同步至手机。",
      bulkPickFile: "选择 .txt 文件",
      bulkTextareaLabel: "或直接粘贴文本",
      bulkRunBtn: "导入并立即同步",
      bulkSummary: (add, dup, inv, startStr) => `已导入 ${add} 条新记录 · 跳过重复：${dup}${inv ? ` · 无效行：${inv}` : ""}${startStr ? ` · 计时起点：${startStr}` : ""} ✓`,
      bulkEmpty: "请先选择 .txt 文件或粘贴内容",
      shieldTitle: "🛡 24 小时护盾已激活",
      shieldDesc: "重启后的前 24 小时最易连续破功——保持平静，守护新芽。",
      recoveryTitle: "🌱 浇芽恢复任务",
      recoverySub: "完成 3 个小步骤，立刻稳住身心",
      rqSteps: ["喝一杯温水并做 4-7-8 深呼吸", "离开当前房间/环境 10 分钟", "转向有益行动（轻运动、阅读或早睡）"],
      dismissBtn: "隐藏",
      clean30: "30天清净率",
      cleanAll: "全程清净率",
      bestStreak: "历史最长",
      goodSleepStreak: "养生好眠连胜",
      clean30Sub: (c, t) => `${c}/${t} 天达标`,
      sinceDate: d => `始于 ${d}`,
      recordsCount: n => `${n} 条历史记录`,
      nightsUnit: n => `${n} 晚`,
      totalGoodSleeps: n => `累计：${n} 次达标眠`,
      milestonesTitle: "9 重进阶与无限境界",
      milestonesSub: "超过 365 天后，每满 +180 天自动晋升 1 境 ★",
      cultivationTitle: "修仙境界（RTOC）",
      trackMartial: "武道",
      trackImmortal: "仙道",
      streakHistTitle: "自律历程记录 (2023+)",
      streakHistSub: "与手机端完整同步全部历史里程碑",
      allYears: "全部年份",
      searchNotesPh: "搜索备注...",
      noHistory: "暂无历史记录——点击同步即可拉取手机端的 2023+ 历程。",
      quotesLibTitle: "220 条经典箴言库（14 部典籍）",
      quotesLibSub: "支持关键词搜索、主题/典籍筛选、双语对照与收藏 ♥ 双向同步",
      showTrans: "显示双语对照",
      searchQuotesPh: "搜索关键词（精气、静、欲、养...）...",
      allSources: "全部 14 部典籍",
      topics: { ALL: "全部", FAV: "♥ 收藏", SELF_MASTERY: "节欲 · 养生", MIND_CULTIVATION: "修心 · 道学", DESTINY_VIRTUE: "积福 · 改命" },
      quotesCount: (n, fav) => `显示 ${n} / ${QUOTES.length} 条 • 已收藏：${fav}`,
      copiedQuote: "已复制箴言 ✓",
      calmTitle: "定心 — 4-7-8 呼吸法",
      calmGuide: "吸气 4 秒 · 屏息 7 秒 · 缓缓呼气 8 秒",
      calmPhases: ["吸气", "屏息", "呼气"],
      resetTitle: "重置自律连胜",
      resetDesc: "不必自责。当前连胜将归档至历史并开启浇芽恢复任务。",
      resetNoteLabel: "复盘反思 / 备注（选填）",
      resetConfirm: "确认重置",
      resetDoneToast: "已归档旧连胜并种下新芽 🌱",
      editStartTitle: "修改连胜起点",
      editStartLabel: "开始日期与时间",
      editStartSaved: "起点已更新 ✓",
      manageTitle: "管理快捷入口",
      manageSub: "调整顺序、修改名称、绑定本地 PDF 或更改网址。",
      addFromManage: "+ 添加快捷入口",
      closeBtn: "关闭",
      cancelBtn: "取消",
      saveBtn: "保存",
      editorAddTitle: "添加快捷入口",
      editorEditTitle: "编辑快捷入口",
      editorName: "显示名称",
      editorType: "入口类型",
      editorUrl: "网址 URL",
      editorPdf: "电脑本地 PDF（通过 IndexedDB 保存在浏览器）",
      pickPdfBtn: "选择 PDF 文件",
      pdfNotChosen: "未选择 PDF 文件",
      syncTitle: "Private GitHub Gist 同步",
      syncDesc: "通过 healthy-sync.json 双向同步排班、雅思路线、锻炼、花园连胜与箴言。",
      tokenLabel: "GitHub Token（仅需 gist 权限）",
      gistIdLabel: "Gist ID（留空则自动新建私密 Gist）",
      autoSyncLabel: "智能自动同步（打开页面自动拉取 + 操作后 2.5 秒自动推送）",
      exportJson: "导出 JSON",
      importJson: "导入 JSON",
      saveAndSync: "保存并立即同步",
      syncing: "同步中...",
      syncOk: id => `同步成功！Gist ID: ${id}`,
      syncToast: "已完成 healthy-sync.json 双向同步 ✓",
      syncErr: "Gist 同步失败",
      pdfSavedToast: name => `已绑定 PDF：${name} ✓`,
      jsonImported: "已导入 JSON 数据 ✓",
      jsonInvalid: "JSON 文件格式无效",
      defaultEguPdf: "语法 PDF",
      defaultWoPdf: "弹力带 PDF",
      stages: [
        {
          stage: 1, name: "第 1 阶段 — 夯实基础", level: "A2 → B1+", weeks: "第 1–8 周",
          focus: "IPA 音标与词尾音 (-s/-ed)、Anki（每日 15–25 个 Book 1 新词 + 错题本）、English Grammar in Use PDF（四大核心：时态、冠词、定语从句、被动/情态）、DOL English（A2→B1 循序听写 + 跟读）、Gemini（锁定 B1+ 批改 60–80 词短文与 1 分钟口语）。",
          milestones: [
            { id: "s1-book1", label: "完成 Anki 4000 Words Book 1 并掌握音标与尾音" },
            { id: "s1-egu", label: "学完 English Grammar in Use 四大核心模块" },
            { id: "s1-dictation", label: "DOL English A2→B1 听写正确率达到 ≥ 85%" },
            { id: "s1-entry50", label: "进入第 2 阶段摸底测试达到约 5.0 分" }
          ]
        },
        {
          stage: 2, name: "第 2 阶段 — 进入雅思框架", level: "5.0 → 6.0", weeks: "第 9–16 周",
          focus: "Anki（Book 2–3 + 十大主题搭配 + 错题本）、进阶语法（复杂句、条件句、简化从句、小作文数据对比）、DOL / Study4（单篇阅读与分节听力）、Gemini（大小作文搭框架 + 口语 Part 1–2）。",
          milestones: [
            { id: "s2-lr65", label: "分篇阅读与分节听力平均正确率 ≥ 65%" },
            { id: "s2-writing10", label: "完成 ≥ 10 篇小作文与 ≥ 10 篇大作文结构训练" },
            { id: "s2-speak2m", label: "口语 Part 2 连续流畅表达 2 分钟不卡壳" }
          ]
        },
        {
          stage: 3, name: "第 3 阶段 — 模考冲刺与收紧错题", level: "6.0 → Pure 6.5+", weeks: "第 17–28 周",
          focus: "Anki（仅维持复习：0 新书词，专注收录同义替换与真题错题）、Study4 / DOL（12–15 套剑桥 10–19 限时全真模考 + 100% 精改）、Gemini（四项标准严格批改限时写作 + Gemini Live 全真口语 Part 1–2–3 模拟）。",
          milestones: [
            { id: "s3-cam3", label: "连续 3 套剑桥真题阅读与听力均 ≥ 6.5–7.0" },
            { id: "s3-ws60", label: "写作与口语从严评估稳定达到 6.0–6.5" }
          ]
        }
      ],
      hints: {
        K1: "K1 早班 (07:30–15:30) • 建议：16:30 – 21:00",
        K2: "K2 中班 (15:30–23:30) • 建议：08:30 – 14:00",
        K2_AFTER_K3: "K3 后接 K2 • 自动顺延：11:00 – 14:00（补觉后）",
        K3: "K3 夜班 (23:30–07:30) • 护眠模式（仅轻度维持）",
        OFF: "休息日 (OFF) • 分早晚两节避免疲劳"
      },
      totals: { H2: "2 小时（2 节）", M30: "轻度 30 分钟", OFF: "3.5 – 4 小时" },
      durs: { m5: "5 分钟", m10: "10 分钟", m20: "20 分钟", m30: "30 分钟", m60: "60 分钟", h2: "2 小时", h15: "1.5 – 2 小时" },
      tasks: {
        k3Anki: ["Anki 维持复习（今日 0 新词）", "仅清理到期卡片与错题本——不学新词，保护夜班大脑恢复"],
        k3Listen: ["轻度放松听力", "在 DOL 回听旧材料或短音频放松"],
        offMorning: ["上午场 — Anki + 深度专项训练", [
          "Anki 30 分钟 + 精学 2 个 EGU 单元并完成听写/短文写作",
          "Anki 30 分钟 + 限时 1 篇阅读 + 2 节听力并写 1 篇大小作文",
          "Anki 30 分钟（0 新书词）+ 限时完成剑桥阅读/听力整套真题"
        ]],
        offEvening: ["晚间场 — 100% 错题复盘 + 口语对练", "彻底复盘错题入错题本 + 在 Gemini Live 进行 20–30 分钟口语模拟"],
        k12Anki: ["第 1 节 — Anki（词汇与错题本）", [
          "先清错题本与到期卡 + 15–25 个 Book 1 新词（控制在 ≤ 30 分钟防堆积）",
          "清理错题本 + 到期复习 + 20–25 个 Book 2–3 / 十大主题搭配新词",
          "仅维持复习（0 新书词）——只录入剑桥真题同义替换与高频错题"
        ]],
        k12Listen: [
          ["第 2a 节 — 音标 / A2→B1 听写 + 10 分钟跟读", "在 DOL English 由 A2 过渡到 B1 听写并跟读，注意词尾辅音与连读"],
          ["第 2a 节 — 1–2 节听力 + 精改漏听", "在 DOL / Study4 完成听力分节练习并细查漏听词句"],
          ["第 2a 节 — 听力整套模考 + 同义替换陷阱", "在 Study4 / DOL 限时刷剑桥听力真题并总结同义替换陷阱"]
        ],
        k12BlockA: ["第 2b 节（A日）— 语法 + Gemini 写作批改", [
          "学 1 个语法 PDF 单元 → 写 60–80 词交 Gemini 批改 → 错题入 Anki",
          "进阶语法（复杂句/数据对比）→ 按框架写 Task 1/2 交 Gemini 评分",
          "限时写完整 Task 1（20分）或 Task 2（40分）→ Gemini 四维批改 → 入错题本"
        ]],
        k12BlockB: ["第 2b 节（B日）— 阅读 + Gemini Live 口语", [
          "在 DOL 精读 1 篇短文积累表达 → 与 Gemini Live 自由口语 1–15 分钟",
          "在 DOL/Study4 完成 1 篇阅读 → 与 Gemini Live 练习 Part 1–2（15–20分钟）",
          "在 Study4 限时做剑桥阅读 → 通过 Gemini Live 模拟 Part 1–2–3 面试"
        ]],
        woK3: [
          ["肩颈拉伸与开胸放松（K3 夜班）", "轻柔活动关节 5 分钟 + 弹力带面拉打开上背，缓解夜班僵硬"],
          ["深呼吸与下背放松", "猫牛式 + 轻度腘绳肌拉伸，帮助下班后顺利进入补觉"]
        ],
        woReg: [
          ["关节热身与上肢弹力带训练", "按 PDF 教案完成 3 组弹力带水平拉 + 划船 / 推胸"],
          ["下肢弹力带与核心训练", "3 组弹力带深蹲 / 臀桥 + 平板支撑 45–60 秒"],
          ["训练后恢复拉伸", "拉伸肩部、下背与腿后侧——打卡完成今日训练"]
        ]
      },
      ranks: {
        NATURE: ["种子", "嫩芽", "青竹", "幼树", "花树", "竹林", "古树", "灵树", "世界树"],
        WARRIOR: ["民兵", "步兵", "先锋", "校尉", "将军", "大将", "元帅", "亲王", "皇帝"],
        FIRE: ["微弱星火", "初燃暖焰", "山谷篝火", "炽红跃焰", "映谷明火", "晚霞赤炎", "璀璨红炎", "不息圣焰", "不灭红炎"],
        MARTIAL: ["三流", "二流", "一流", "绝顶", "三花聚顶", "五气朝元", "登峰造极", "越道入天", "越道踏天", "越道碎天", "第一步", "第二步", "第三步", "武极"],
        IMMORTAL: ["炼气", "筑气", "结丹", "元婴", "天象", "四轴", "合体", "碎星", "圣气", "入涅", "尸解仙", "上仙", "大罗仙", "仙君 / 天王", "至上神", "天尊", "真帝"]
      },
      tierLabel: t => `第 ${t} 境`,
      geminiBtn: "Gemini 提示词",
      geminiTitle: s => `第 ${s} 阶段 Gemini 雅思提示词`,
      geminiSub: "锁定目标分数段（拒绝难背的 C2 浮夸词）并自动生成 Anki 错题卡",
      geminiCopyOnly: "复制提示词",
      geminiCopyOpen: "复制并打开 Gemini →",
      geminiCopied: "提示词已复制到剪贴板 ✓",
      geminiPrompts: {
        titles: [
          "1. 写作批改 + 生成 Anki 错题卡",
          "2. 1对1 口语陪练 (Gemini Live)",
          "3. 阅读 / 听力同义替换陷阱解析"
        ],
        writing: [
          "我目前是 A2 向 B1+ 进阶（目标雅思 6.5）。请批改下面这段 60–80 词短文：1) 指出语法错误（时态、冠词、单复数、从句）；2) 改写为自然好记的 B1+ 表达（严禁使用浮夸的 C2 词汇）；3) 生成 3 张简短 Anki 卡片 [原错句 -> 正确句 | 一句话解析] 供我录入错题本：\n\n[在此粘贴短文]",
          "请扮演雅思考官，按四项标准批改我的写作（目标稳拿 6.0）：1) 指出导致掉到 5.0–5.5 的错误；2) 将句子升级为清晰易复用的 6.0–6.5 表达（不用死记硬背的模板大词）；3) 提取 5 张 Anki 卡片 [我的错误 -> 6.5 自然表达]：\n\n[在此粘贴题目与作文]",
          "请扮演严格雅思考官批改这篇限时大小作文（目标 Pure 6.5+）：1) 四项标准严格打分并指出拉低到 6.0 以下的句子；2) 将薄弱句改写为自然学术的 6.5–7.0 表达；3) 列出 5 张高频错误/搭配卡供我录入 Anki 01. Error Log：\n\n[在此粘贴题目与作文]"
        ],
        speaking: [
          "我目前是 A2–B1 备考雅思 6.5。请用清晰适中的语速与我逐题练习日常英语。每次我回答后，请简短纠正语法与尾音，并给 1 个更自然的 B1+ 说法，再问下一题。",
          "请扮演雅思口语教练（目标 6.0）。先问我 4 道 Part 1，再给 1 张 Part 2 话题卡让我连续说 2 分钟。结束后请点评我的观点展开方式，并将 3 处生硬表达升级为好记的 6.0–6.5 地道句型。",
          "请扮演严格雅思考官进行 Part 1、Part 2、Part 3 全真连贯模考（中途不提示）。结束后按 FC、LR、GRA、P 四项严格打分，并针对我刚才的回答给出 5 个升级到 6.5+ 的地道改写。"
        ],
        trap: "这道雅思阅读/听力题我做错了。请简明解析：1) 题干与原文/录音之间的同义替换对应；2) 我选的错误选项属于什么干扰陷阱（Distractor）；3) 生成 1 张 Anki 卡片 [题干表达 = 原文同义替换]：\n\n[粘贴题目 + 原文片段 + 你的选项]"
      }
    }
  };

  function defaultShortcuts() {
    return [
      { id: "eng-anki", category: "ENGLISH", title: "AnkiWeb", type: "CHROME_URL", url: "https://ankiweb.net", pdfName: "" },
      { id: "eng-dol", category: "ENGLISH", title: "DOL English", type: "CHROME_URL", url: "https://tuhocielts.dolenglish.vn", pdfName: "" },
      { id: "eng-study4", category: "ENGLISH", title: "Study4 IELTS", type: "CHROME_URL", url: "https://study4.com", pdfName: "" },
      { id: "eng-gemini", category: "ENGLISH", title: "Gemini AI", type: "CHROME_URL", url: "https://gemini.google.com", pdfName: "" },
      { id: "eng-egu-pdf", category: "ENGLISH", title: "", type: "LOCAL_PDF", url: "", pdfName: "" },
      { id: "eng-notebooklm", category: "ENGLISH", title: "NotebookLM", type: "CHROME_URL", url: "https://notebooklm.google.com", pdfName: "" },
      { id: "wo-band-pdf", category: "WORKOUT", title: "", type: "LOCAL_PDF", url: "", pdfName: "" }
    ];
  }

  function localDateIso(d = new Date()) {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${y}-${m}-${day}`;
  }

  function formatDateTimeExact(ms) {
    const d = new Date(ms);
    if (isNaN(d.getTime())) return "—";
    const pad = n => String(n).padStart(2, "0");
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }

  function defaultState() {
    const today = localDateIso();
    return {
      schemaVersion: 1,
      updatedAt: 0,
      shifts: { todayDate: today, todayShift: "K1", tomorrowShift: "K1", yesterdayShift: "OFF", updatedAt: 0, calendarOverrides: {} },
      roadmap: { currentStage: 1, dayTypeOverride: null, checkedMilestones: [], updatedAt: 0 },
      dailyLogs: {},
      streak: {
        startDate: "2023-04-18",
        currentStartMillis: 0,
        currentDays: 0,
        longestDays: 0,
        cleanRate30Percent: 100,
        cleanDays30: 30,
        totalDays30: 30,
        cleanRateAllPercent: 100,
        updatedAt: 0
      },
      garden: {
        themeStyle: "NATURE",
        cultivationTrackMode: "MARTIAL_HEART",
        goodSleepStreak: 0,
        totalGoodSleeps: 0,
        hasGoodK3Sleep: false,
        recoveryQuest: { isActive: false, step1BodyDone: false, step2EnvDone: false, step3EnergyDone: false, triggeredAtMillis: 0 },
        streaksHistory: [],
        updatedAt: 0
      },
      quotes: {
        languageMode: "FOLLOW_APP",
        showTranslation: true,
        favoriteIds: [],
        updatedAt: 0
      },
      theme: {
        themeStyle: "NATURE",
        natureThemeMode: "LIGHT",
        warriorThemeMode: "DARK",
        cultivationThemeMode: "DARK",
        fireThemeMode: "DARK",
        autoDarkOnK3OrSleep: false,
        updatedAt: 0
      }
    };
  }

  function normalizeMode(m, fallback) {
    return m === "LIGHT" || m === "DARK" || m === "SYSTEM" ? m : fallback;
  }

  function normalizeSkin(s) {
    return s === "WARRIOR" || s === "CULTIVATION" || s === "FIRE" ? s : "NATURE";
  }

  function normalizeState(raw) {
    const base = defaultState();
    const s = raw && typeof raw === "object" ? raw : {};
    const shifts = s.shifts && typeof s.shifts === "object" ? s.shifts : {};
    const roadmap = s.roadmap && typeof s.roadmap === "object" ? s.roadmap : {};
    const streak = s.streak && typeof s.streak === "object" ? s.streak : {};
    const garden = s.garden && typeof s.garden === "object" ? s.garden : {};
    const rq = garden.recoveryQuest && typeof garden.recoveryQuest === "object" ? garden.recoveryQuest : {};
    const quotes = s.quotes && typeof s.quotes === "object" ? s.quotes : {};
    const th = s.theme && typeof s.theme === "object" ? s.theme : {};
    const dailyLogs = s.dailyLogs && typeof s.dailyLogs === "object" ? s.dailyLogs : {};
    return {
      schemaVersion: 1,
      updatedAt: Number(s.updatedAt) || 0,
      shifts: {
        todayDate: shifts.todayDate || base.shifts.todayDate,
        todayShift: shifts.todayShift || "K1",
        tomorrowShift: shifts.tomorrowShift || "K1",
        yesterdayShift: shifts.yesterdayShift || "OFF",
        updatedAt: Number(shifts.updatedAt) || 0,
        calendarOverrides: shifts.calendarOverrides && typeof shifts.calendarOverrides === "object" ? shifts.calendarOverrides : {}
      },
      roadmap: {
        currentStage: Number(roadmap.currentStage) || 1,
        dayTypeOverride: roadmap.dayTypeOverride === "A" || roadmap.dayTypeOverride === "B" ? roadmap.dayTypeOverride : null,
        checkedMilestones: Array.isArray(roadmap.checkedMilestones) ? roadmap.checkedMilestones : [],
        updatedAt: Number(roadmap.updatedAt) || 0
      },
      dailyLogs,
      streak: {
        startDate: streak.startDate || "2023-04-18",
        currentStartMillis: Number(streak.currentStartMillis) || 0,
        currentDays: Number(streak.currentDays) || 0,
        longestDays: Number(streak.longestDays) || 0,
        cleanRate30Percent: streak.cleanRate30Percent != null ? Number(streak.cleanRate30Percent) : 100,
        cleanDays30: streak.cleanDays30 != null ? Number(streak.cleanDays30) : 30,
        totalDays30: streak.totalDays30 != null ? Number(streak.totalDays30) : 30,
        cleanRateAllPercent: streak.cleanRateAllPercent != null ? Number(streak.cleanRateAllPercent) : 100,
        updatedAt: Number(streak.updatedAt) || 0
      },
      garden: {
        themeStyle: normalizeSkin(garden.themeStyle || th.themeStyle),
        cultivationTrackMode: garden.cultivationTrackMode === "IMMORTAL_DAO" ? "IMMORTAL_DAO" : "MARTIAL_HEART",
        goodSleepStreak: Number(garden.goodSleepStreak) || 0,
        totalGoodSleeps: Number(garden.totalGoodSleeps) || 0,
        hasGoodK3Sleep: !!garden.hasGoodK3Sleep,
        recoveryQuest: {
          isActive: !!rq.isActive,
          step1BodyDone: !!rq.step1BodyDone,
          step2EnvDone: !!rq.step2EnvDone,
          step3EnergyDone: !!rq.step3EnergyDone,
          triggeredAtMillis: Number(rq.triggeredAtMillis) || 0
        },
        streaksHistory: Array.isArray(garden.streaksHistory) ? garden.streaksHistory : [],
        updatedAt: Number(garden.updatedAt) || 0
      },
      quotes: {
        languageMode: ["FOLLOW_APP", "VI", "EN", "ZH"].includes(quotes.languageMode) ? quotes.languageMode : "FOLLOW_APP",
        showTranslation: quotes.showTranslation !== false,
        favoriteIds: Array.isArray(quotes.favoriteIds) ? quotes.favoriteIds : [],
        updatedAt: Number(quotes.updatedAt) || 0
      },
      theme: {
        themeStyle: normalizeSkin(th.themeStyle || garden.themeStyle),
        natureThemeMode: normalizeMode(th.natureThemeMode, "LIGHT"),
        warriorThemeMode: normalizeMode(th.warriorThemeMode, "DARK"),
        cultivationThemeMode: normalizeMode(th.cultivationThemeMode, "DARK"),
        fireThemeMode: normalizeMode(th.fireThemeMode, "DARK"),
        autoDarkOnK3OrSleep: !!th.autoDarkOnK3OrSleep,
        updatedAt: Number(th.updatedAt) || 0
      }
    };
  }

  function loadJson(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  }

  let state = normalizeState(loadJson(STORAGE_STATE, null));
  let legacyTheme = loadJson(STORAGE_THEME, null);
  if (legacyTheme && typeof legacyTheme === "object" && state.theme.updatedAt === 0) {
    if (legacyTheme.skin) state.theme.themeStyle = normalizeSkin(legacyTheme.skin);
    if (legacyTheme.modes) {
      if (legacyTheme.modes.NATURE) state.theme.natureThemeMode = normalizeMode(legacyTheme.modes.NATURE, "LIGHT");
      if (legacyTheme.modes.WARRIOR) state.theme.warriorThemeMode = normalizeMode(legacyTheme.modes.WARRIOR, "DARK");
      if (legacyTheme.modes.CULTIVATION) state.theme.cultivationThemeMode = normalizeMode(legacyTheme.modes.CULTIVATION, "DARK");
      if (legacyTheme.modes.FIRE) state.theme.fireThemeMode = normalizeMode(legacyTheme.modes.FIRE, "DARK");
    }
  }
  const prefersDarkMedia = typeof window.matchMedia === "function"
    ? window.matchMedia("(prefers-color-scheme: dark)")
    : { matches: false, addEventListener: null };
  let gistConfig = loadJson(STORAGE_GIST, { token: "", gistId: "", lastSyncMillis: 0, autoSync: true });
  if (!gistConfig || typeof gistConfig !== "object") gistConfig = { token: "", gistId: "", lastSyncMillis: 0, autoSync: true };
  if (typeof gistConfig.autoSync !== "boolean") gistConfig.autoSync = true;
  let uiPrefs = loadJson(STORAGE_UI, { lang: "vi", area: "ENGLISH", roadmapCollapsed: false });
  if (!uiPrefs || typeof uiPrefs !== "object") uiPrefs = { lang: "vi", area: "ENGLISH", roadmapCollapsed: false };
  let shortcuts = loadJson(STORAGE_SHORTCUTS, defaultShortcuts());
  if (!Array.isArray(shortcuts) || shortcuts.length === 0) shortcuts = defaultShortcuts();

  let pendingPdfShortcutId = null;
  let editingShortcutId = null;
  let pendingEditorPdfFile = null;
  let activeQuote = null;
  let quoteTopicFilter = "ALL";
  let quoteSourceFilter = "ALL";
  let quoteSearchQuery = "";
  let streakYearFilter = "ALL";
  let streakSearchQuery = "";
  let autoSyncTimer = null;
  let isSyncInFlight = false;
  let lastAutoPullMillis = 0;
  let calmTimer = null;

  function t() { return I18N[uiPrefs.lang] || I18N.vi; }

  function saveState(schedulePush = true) {
    state.updatedAt = Date.now();
    localStorage.setItem(STORAGE_STATE, JSON.stringify(state));
    if (schedulePush) scheduleDebouncedAutoSync();
  }

  function saveUi() { localStorage.setItem(STORAGE_UI, JSON.stringify(uiPrefs)); }
  function saveShortcuts() { localStorage.setItem(STORAGE_SHORTCUTS, JSON.stringify(shortcuts)); }

  function showToast(msg) {
    const el = document.getElementById("toast");
    if (!el) return;
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(showToast._t);
    showToast._t = setTimeout(() => el.classList.remove("show"), 2600);
  }

  // ==================== Smart Event-Driven Auto-Sync (0% idle polling) ====================
  function scheduleDebouncedAutoSync() {
    if (!gistConfig.autoSync || !gistConfig.token || !gistConfig.gistId) return;
    clearTimeout(autoSyncTimer);
    autoSyncTimer = setTimeout(() => {
      if (navigator.onLine !== false) {
        syncWithGist(true);
      }
    }, 2500);
  }

  function autoPullIfDue() {
    if (!gistConfig.autoSync || !gistConfig.token || !gistConfig.gistId) return;
    if (navigator.onLine === false) return;
    const now = Date.now();
    if (now - lastAutoPullMillis < 45000) return;
    lastAutoPullMillis = now;
    syncWithGist(true);
  }

  // ==================== Quotes Helpers ====================
  function getQuoteOfDay() {
    if (!QUOTES.length) return null;
    const epochDay = Math.floor(Date.now() / 86400000);
    const idx = ((epochDay % QUOTES.length) + QUOTES.length) % QUOTES.length;
    return QUOTES[idx];
  }

  function resolveQuoteLang() {
    const mode = state.quotes.languageMode || "FOLLOW_APP";
    if (mode === "VI" || mode === "EN" || mode === "ZH") return mode;
    return (uiPrefs.lang || "vi").toUpperCase();
  }

  function quoteTextFor(q, langCode) {
    if (!q) return "";
    if (langCode === "EN") return q.textEn || q.textVi;
    if (langCode === "ZH") return q.textZh || q.textVi;
    return q.textVi;
  }

  function quoteSourceFor(q, langCode) {
    if (!q) return "";
    if (langCode === "EN") return q.sourceEn || q.sourceVi;
    if (langCode === "ZH") return q.sourceZh || q.sourceVi;
    return q.sourceVi;
  }

  function toggleFavoriteQuote(quoteId) {
    const favs = state.quotes.favoriteIds;
    const idx = favs.indexOf(quoteId);
    if (idx >= 0) favs.splice(idx, 1);
    else favs.push(quoteId);
    state.quotes.updatedAt = Date.now();
    saveState(true);
    render();
  }

  // ==================== Streak & Rank Helpers ====================
  function getLatestHistoryEndMillis() {
    const hist = state.garden && Array.isArray(state.garden.streaksHistory) ? state.garden.streaksHistory : [];
    let latest = 0;
    for (const item of hist) {
      const e = Number(item && item.e) || 0;
      if (e > latest) latest = e;
    }
    return latest;
  }

  function getEffectiveStartMillis() {
    if (state.streak.currentStartMillis > 0) return state.streak.currentStartMillis;
    const latestEnd = getLatestHistoryEndMillis();
    if (latestEnd > 0) return latestEnd;
    if (state.streak.currentDays > 0) return Date.now() - state.streak.currentDays * 86400000;
    return Date.now();
  }

  function getLiveElapsedDays() {
    return Math.max(0, Math.floor((Date.now() - getEffectiveStartMillis()) / 86400000));
  }

  function getSkinMode(skin) {
    if (skin === "WARRIOR") return state.theme.warriorThemeMode || "DARK";
    if (skin === "CULTIVATION") return state.theme.cultivationThemeMode || "DARK";
    if (skin === "FIRE") return state.theme.fireThemeMode || "DARK";
    return state.theme.natureThemeMode || "LIGHT";
  }

  function setSkinMode(skin, mode) {
    if (skin === "WARRIOR") state.theme.warriorThemeMode = mode;
    else if (skin === "CULTIVATION") state.theme.cultivationThemeMode = mode;
    else if (skin === "FIRE") state.theme.fireThemeMode = mode;
    else state.theme.natureThemeMode = mode;
  }

  function resolveEffectiveIsDark(skin) {
    const mode = getSkinMode(skin);
    const hour = new Date().getHours();
    const isNightHour = hour >= 22 || hour < 6;
    const isK3 = (state.shifts && state.shifts.todayShift) === "K3";
    if (state.theme.autoDarkOnK3OrSleep && (isK3 || isNightHour)) return true;
    if (mode === "DARK") return true;
    if (mode === "LIGHT") return false;
    // SYSTEM mode: follows OS prefers-color-scheme, and also respects night hours if OS doesn't advertise dark preference
    return !!(prefersDarkMedia && prefersDarkMedia.matches);
  }

  function resolveProgression(days) {
    const dict = t();
    const skin = state.theme.themeStyle || "NATURE";
    let cuts = MILESTONE_DAYS;
    let names = dict.ranks.NATURE;
    if (skin === "WARRIOR") {
      cuts = MILESTONE_DAYS;
      names = dict.ranks.WARRIOR;
    } else if (skin === "FIRE") {
      cuts = MILESTONE_DAYS;
      names = dict.ranks.FIRE;
    } else if (skin === "CULTIVATION") {
      if (state.garden.cultivationTrackMode === "IMMORTAL_DAO") {
        cuts = IMMORTAL_DAYS;
        names = dict.ranks.IMMORTAL;
      } else {
        cuts = MARTIAL_DAYS;
        names = dict.ranks.MARTIAL;
      }
    }
    let idx = 0;
    for (let i = 0; i < cuts.length; i++) {
      if (days >= cuts[i]) idx = i;
    }
    const baseName = names[idx] || names[0];
    if (days >= 365) {
      const tier = Math.floor((days - 365) / 180) + 1;
      const tierStart = 365 + (tier - 1) * 180;
      const tierEnd = tierStart + 180;
      const pct = Math.min(100, Math.round(((days - tierStart) / 180) * 100));
      const label = tier > 1 ? `${baseName} • ${dict.tierLabel(tier)} ★` : baseName;
      return { idx, cuts, names, label, baseName, tier, pct, remDays: Math.max(1, tierEnd - days), isMax: true };
    }
    const nextIdx = Math.min(cuts.length - 1, idx + 1);
    const span = Math.max(1, cuts[nextIdx] - cuts[idx]);
    const pct = Math.min(100, Math.round(((days - cuts[idx]) / span) * 100));
    return {
      idx, cuts, names,
      label: baseName,
      baseName,
      tier: 1,
      pct,
      nextName: names[nextIdx],
      remDays: Math.max(1, cuts[nextIdx] - days),
      isMax: false
    };
  }

  // ==================== Tri-Skin Garden HTML5 Canvas (ZERO blue/cyan/pure #000) ====================
  function drawGardenCanvas(days, stageIdx) {
    const canvas = document.getElementById("gardenCanvas");
    if (!canvas) return;
    const ctx = canvas.getContext("2d");
    const w = canvas.width;
    const h = canvas.height;
    const skin = state.theme.themeStyle || "NATURE";
    const isDark = resolveEffectiveIsDark(skin);

    ctx.clearRect(0, 0, w, h);

    if (skin === "NATURE") {
      // Sky
      const sky = ctx.createLinearGradient(0, 0, 0, h);
      sky.addColorStop(0, isDark ? "#1A2E24" : "#E6F4E4");
      sky.addColorStop(1, isDark ? "#253F31" : "#FFF8E5");
      ctx.fillStyle = sky;
      ctx.fillRect(0, 0, w, h);

      // Sun / Moon
      ctx.beginPath();
      ctx.arc(w * 0.82, h * 0.24, isDark ? 22 : 26, 0, Math.PI * 2);
      ctx.fillStyle = isDark ? "#F5E2A8" : "#FCE29A";
      ctx.fill();

      // Back hill
      ctx.beginPath();
      ctx.moveTo(0, h * 0.72);
      ctx.quadraticCurveTo(w * 0.3, h * 0.56, w * 0.65, h * 0.68);
      ctx.quadraticCurveTo(w * 0.85, h * 0.74, w, h * 0.64);
      ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath();
      ctx.fillStyle = isDark ? "#233E2F" : "#C4E8C9";
      ctx.fill();

      // Foreground grassy mound (NO isolated pot!)
      ctx.beginPath();
      ctx.moveTo(0, h * 0.78);
      ctx.quadraticCurveTo(w * 0.5, h * 0.67, w, h * 0.8);
      ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath();
      ctx.fillStyle = isDark ? "#1D3528" : "#A1DAAC";
      ctx.fill();

      // Evolving tree (9 stages)
      const growth = Math.min(1, 0.22 + (stageIdx / 8) * 0.78);
      const baseX = w * 0.5;
      const baseY = h * 0.76;
      const trunkH = 38 + growth * 92;
      const trunkW = 6 + growth * 18;

      if (days >= 180) {
        const aura = ctx.createRadialGradient(baseX, baseY - trunkH * 0.85, 10, baseX, baseY - trunkH * 0.85, 95);
        aura.addColorStop(0, isDark ? "rgba(229,190,103,0.28)" : "rgba(244,195,105,0.32)");
        aura.addColorStop(1, "rgba(229,190,103,0)");
        ctx.fillStyle = aura;
        ctx.beginPath(); ctx.arc(baseX, baseY - trunkH * 0.85, 95, 0, Math.PI * 2); ctx.fill();
      }

      ctx.fillStyle = isDark ? "#5E4534" : "#7A553A";
      ctx.beginPath();
      ctx.moveTo(baseX - trunkW * 0.65, baseY);
      ctx.lineTo(baseX - trunkW * 0.35, baseY - trunkH);
      ctx.lineTo(baseX + trunkW * 0.35, baseY - trunkH);
      ctx.lineTo(baseX + trunkW * 0.65, baseY);
      ctx.closePath();
      ctx.fill();

      const canopyR = 20 + growth * 54;
      const blobs = [
        [0, -trunkH - canopyR * 0.2, canopyR * 0.92],
        [-canopyR * 0.62, -trunkH + canopyR * 0.1, canopyR * 0.68],
        [canopyR * 0.62, -trunkH + canopyR * 0.1, canopyR * 0.68]
      ];
      ctx.fillStyle = isDark ? "#4D9E72" : "#3E9162";
      blobs.forEach(([dx, dy, r]) => {
        ctx.beginPath(); ctx.arc(baseX + dx, baseY + dy, r, 0, Math.PI * 2); ctx.fill();
      });

      // Pastel pink & coral wildflowers on grass + blossoms on canopy
      const flowerColors = ["#F497B0", "#EF8585", "#F8C87A"];
      for (let i = 0; i < Math.min(18, 4 + stageIdx * 2); i++) {
        const fx = w * (0.14 + ((i * 37) % 72) / 100);
        const fy = h * (0.81 + ((i * 19) % 13) / 100);
        ctx.fillStyle = flowerColors[i % flowerColors.length];
        ctx.beginPath(); ctx.arc(fx, fy, 3.2, 0, Math.PI * 2); ctx.fill();
      }
      if (stageIdx >= 3) {
        for (let i = 0; i < stageIdx * 2; i++) {
          const ang = (i / (stageIdx * 2)) * Math.PI * 2;
          const bx = baseX + Math.cos(ang) * canopyR * 0.65;
          const by = baseY - trunkH + Math.sin(ang) * canopyR * 0.45;
          ctx.fillStyle = i % 2 === 0 ? "#F497B0" : "#EF8585";
          ctx.beginPath(); ctx.arc(bx, by, 4, 0, Math.PI * 2); ctx.fill();
        }
      }
    } else if (skin === "WARRIOR") {
      // Eastern Battlefield (100% Eastern, zero mounds/graves/crosses)
      const sky = ctx.createLinearGradient(0, 0, 0, h);
      sky.addColorStop(0, isDark ? "#2B1418" : "#FCE9E0");
      sky.addColorStop(1, isDark ? "#471A1F" : "#F4C8B8");
      ctx.fillStyle = sky;
      ctx.fillRect(0, 0, w, h);

      // Crimson Moon / Dawn Sun
      const orbG = ctx.createRadialGradient(w * 0.5, h * 0.34, 8, w * 0.5, h * 0.34, 82);
      orbG.addColorStop(0, isDark ? "rgba(224,72,68,0.65)" : "rgba(216,67,21,0.55)");
      orbG.addColorStop(1, "rgba(224,72,68,0)");
      ctx.fillStyle = orbG;
      ctx.beginPath(); ctx.arc(w * 0.5, h * 0.34, 82, 0, Math.PI * 2); ctx.fill();

      // Jagged Eastern mountain peaks
      ctx.fillStyle = isDark ? "#381B1F" : "#D4A394";
      ctx.beginPath();
      ctx.moveTo(0, h * 0.78);
      ctx.lineTo(w * 0.16, h * 0.48);
      ctx.lineTo(w * 0.34, h * 0.68);
      ctx.lineTo(w * 0.55, h * 0.42);
      ctx.lineTo(w * 0.76, h * 0.66);
      ctx.lineTo(w * 0.92, h * 0.5);
      ctx.lineTo(w, h * 0.72);
      ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath();
      ctx.fill();

      // Craggy battlefield stone ridge
      ctx.fillStyle = isDark ? "#251316" : "#7A4C44";
      ctx.beginPath();
      ctx.moveTo(0, h * 0.8);
      ctx.lineTo(w * 0.25, h * 0.74);
      ctx.lineTo(w * 0.5, h * 0.77);
      ctx.lineTo(w * 0.78, h * 0.73);
      ctx.lineTo(w, h * 0.81);
      ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath();
      ctx.fill();

      // 3 Planted Eastern swords with crimson tassels
      [[w * 0.22, h * 0.78, -0.22], [w * 0.78, h * 0.77, 0.2], [w * 0.86, h * 0.8, 0.3]].forEach(([sx, sy, rot]) => {
        ctx.save();
        ctx.translate(sx, sy);
        ctx.rotate(rot);
        ctx.strokeStyle = isDark ? "#D9C7C4" : "#F5ECEA";
        ctx.lineWidth = 3;
        ctx.beginPath(); ctx.moveTo(0, 8); ctx.lineTo(0, -34); ctx.stroke();
        ctx.fillStyle = "#E5A94C";
        ctx.fillRect(-5, -24, 10, 3);
        ctx.strokeStyle = "#E04844";
        ctx.lineWidth = 2;
        ctx.beginPath(); ctx.moveTo(0, -34); ctx.quadraticCurveTo(9, -28, 13, -18); ctx.stroke();
        ctx.restore();
      });

      // Central Eastern Warrior silhouette with red cape & golden aura
      const wx = w * 0.5;
      const wy = h * 0.77;
      if (stageIdx >= 5) {
        // War banner behind back
        ctx.strokeStyle = "#E5A94C"; ctx.lineWidth = 2.5;
        ctx.beginPath(); ctx.moveTo(wx - 16, wy - 12); ctx.lineTo(wx - 28, wy - 92); ctx.stroke();
        ctx.fillStyle = "#C62828";
        ctx.beginPath(); ctx.moveTo(wx - 28, wy - 92); ctx.lineTo(wx - 70, wy - 84); ctx.lineTo(wx - 62, wy - 56); ctx.lineTo(wx - 25, wy - 64); ctx.closePath(); ctx.fill();
      }
      // Flowing crimson cloak
      if (stageIdx >= 2) {
        ctx.fillStyle = "#B71C1C";
        ctx.beginPath(); ctx.moveTo(wx - 8, wy - 56); ctx.quadraticCurveTo(wx + 34, wy - 36, wx + 46, wy - 6); ctx.lineTo(wx + 4, wy - 8); ctx.closePath(); ctx.fill();
      }
      // Armored torso & plumed Eastern helm
      ctx.fillStyle = stageIdx >= 5 ? "#D49B3D" : (isDark ? "#5A3034" : "#3E2225");
      ctx.fillRect(wx - 12, wy - 56, 24, 34);
      ctx.fillRect(wx - 10, wy - 22, 8, 22);
      ctx.fillRect(wx + 2, wy - 22, 8, 22);
      ctx.beginPath(); ctx.arc(wx, wy - 66, 10, 0, Math.PI * 2); ctx.fill();
      // Red plume
      ctx.strokeStyle = "#E04844"; ctx.lineWidth = 3;
      ctx.beginPath(); ctx.moveTo(wx, wy - 76); ctx.quadraticCurveTo(wx + 12, wy - 88, wx + 22, wy - 74); ctx.stroke();
      // Long Jian sword
      ctx.strokeStyle = stageIdx >= 6 ? "#FFE2B6" : "#E5D5D2"; ctx.lineWidth = 3;
      ctx.beginPath(); ctx.moveTo(wx + 12, wy - 42); ctx.lineTo(wx + 44, wy - 84); ctx.stroke();
    } else if (skin === "CULTIVATION") {
      // CULTIVATION (5-Layer RTOC: Thanh Vân Ngọc Giản / Tử Khí Tu Di — ZERO blue / cyan / pure black)
      // Layer 1: Sky gradient, Tử Khí nebula mist, stars/clouds, crisp upper-right moon/sun
      const sky = ctx.createLinearGradient(0, 0, 0, h);
      if (isDark) {
        sky.addColorStop(0, "#1E1526");
        sky.addColorStop(0.55, "#2C1F38");
        sky.addColorStop(1, "#3F2A3C");
      } else {
        sky.addColorStop(0, "#F7F1E1");
        sky.addColorStop(0.58, "#EFF2E7");
        sky.addColorStop(1, "#E2EFE6");
      }
      ctx.fillStyle = sky;
      ctx.fillRect(0, 0, w, h);

      // Diagonal Tử Khí / Dawn Mist band
      ctx.save();
      const band = ctx.createLinearGradient(0, h * 0.12, w, h * 0.52);
      band.addColorStop(0, "rgba(214,168,92,0)");
      band.addColorStop(0.45, isDark ? "rgba(185,132,196,0.16)" : "rgba(198,139,44,0.12)");
      band.addColorStop(0.7, isDark ? "rgba(214,168,92,0.14)" : "rgba(102,181,139,0.14)");
      band.addColorStop(1, "rgba(214,168,92,0)");
      ctx.fillStyle = band;
      ctx.beginPath();
      ctx.moveTo(0, h * 0.08);
      ctx.quadraticCurveTo(w * 0.48, h * 0.28, w, h * 0.14);
      ctx.lineTo(w, h * 0.46);
      ctx.quadraticCurveTo(w * 0.52, h * 0.54, 0, h * 0.34);
      ctx.closePath();
      ctx.fill();
      ctx.restore();

      if (isDark) {
        // Subtle warm-ivory & plum-gold starfield
        const stars = [
          [0.08, 0.13, 1.3], [0.15, 0.22, 1.0], [0.23, 0.11, 1.6], [0.31, 0.19, 1.1],
          [0.41, 0.10, 1.4], [0.54, 0.15, 1.0], [0.63, 0.09, 1.5], [0.71, 0.18, 1.1],
          [0.91, 0.14, 1.3], [0.94, 0.28, 1.0], [0.12, 0.33, 1.0], [0.67, 0.28, 1.2]
        ];
        stars.forEach(([sx, sy, sr], idx) => {
          ctx.fillStyle = idx % 3 === 0 ? "rgba(246,215,148,0.75)" : "rgba(242,237,230,0.62)";
          ctx.beginPath();
          ctx.arc(w * sx, h * sy, sr, 0, Math.PI * 2);
          ctx.fill();
        });
      }

      // Upper-right Moon (Dark) or Warm Sun (Light) — cleanly separated from cultivator
      const orbX = w * 0.83;
      const orbY = h * 0.21;
      const orbHalo = ctx.createRadialGradient(orbX, orbY, 6, orbX, orbY, 64);
      orbHalo.addColorStop(0, isDark ? "rgba(246,215,148,0.34)" : "rgba(245,204,116,0.42)");
      orbHalo.addColorStop(1, "rgba(246,215,148,0)");
      ctx.fillStyle = orbHalo;
      ctx.beginPath(); ctx.arc(orbX, orbY, 64, 0, Math.PI * 2); ctx.fill();

      if (isDark) {
        // True transparent crescent moon (never leaves a dark eclipse disc over the halo)
        ctx.save();
        ctx.translate(orbX, orbY);
        ctx.rotate(-0.35);
        ctx.fillStyle = "#F7E5B7";
        ctx.beginPath();
        ctx.arc(0, 0, 19, -Math.PI * 0.62, Math.PI * 0.62, false);
        ctx.quadraticCurveTo(6, 0, Math.cos(-Math.PI * 0.62) * 19, Math.sin(-Math.PI * 0.62) * 19);
        ctx.closePath();
        ctx.fill();
        ctx.restore();
      } else {
        ctx.fillStyle = "#FBE09B";
        ctx.beginPath(); ctx.arc(orbX, orbY, 22, 0, Math.PI * 2); ctx.fill();
      }

      // Layer 2: Layered Mount Sumeru (Tu Di Sơn) Cloud Peaks + Classical Stone Pavilion
      // Far mountain silhouettes
      ctx.fillStyle = isDark ? "#33243E" : "#C9DEC9";
      ctx.beginPath();
      ctx.moveTo(0, h * 0.72);
      ctx.lineTo(w * 0.08, h * 0.46);
      ctx.quadraticCurveTo(w * 0.16, h * 0.34, w * 0.24, h * 0.50);
      ctx.lineTo(w * 0.36, h * 0.64);
      ctx.lineTo(w * 0.46, h * 0.42);
      ctx.quadraticCurveTo(w * 0.52, h * 0.33, w * 0.59, h * 0.48);
      ctx.lineTo(w * 0.73, h * 0.62);
      ctx.lineTo(w * 0.86, h * 0.38);
      ctx.quadraticCurveTo(w * 0.93, h * 0.32, w, h * 0.54);
      ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath();
      ctx.fill();

      // Valley cloud sea ribbon between far & mid peaks
      const valleyMist = ctx.createLinearGradient(0, h * 0.50, 0, h * 0.74);
      valleyMist.addColorStop(0, isDark ? "rgba(214,168,92,0)" : "rgba(255,253,245,0)");
      valleyMist.addColorStop(0.55, isDark ? "rgba(185,132,196,0.14)" : "rgba(255,253,246,0.68)");
      valleyMist.addColorStop(1, isDark ? "rgba(42,29,51,0)" : "rgba(255,253,245,0)");
      ctx.fillStyle = valleyMist;
      ctx.fillRect(0, h * 0.50, w, h * 0.24);

      // Mid mountain ridges (left cliff & right spire)
      ctx.fillStyle = isDark ? "#281C32" : "#9EC4B2";
      ctx.beginPath();
      ctx.moveTo(0, h * 0.58);
      ctx.lineTo(w * 0.12, h * 0.53);
      ctx.lineTo(w * 0.26, h * 0.62);
      ctx.lineTo(w * 0.38, h * 0.74);
      ctx.lineTo(w * 0.66, h * 0.73);
      ctx.lineTo(w * 0.82, h * 0.57);
      ctx.lineTo(w, h * 0.65);
      ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath();
      ctx.fill();

      // Classical Eastern Stone Pavilion (Đình đá) on the left cliff
      const px = w * 0.155;
      const py = h * 0.55;
      ctx.fillStyle = isDark ? "#1C1324" : "#3E6354";
      // Base & slender pillars
      ctx.fillRect(px - 18, py + 4, 36, 4);
      ctx.fillRect(px - 12, py - 12, 2.5, 16);
      ctx.fillRect(px + 9.5, py - 12, 2.5, 16);
      ctx.fillRect(px - 1.2, py - 12, 2.4, 16);
      // Lower curved eave
      ctx.beginPath();
      ctx.moveTo(px - 24, py - 11);
      ctx.quadraticCurveTo(px, py - 16, px + 24, py - 11);
      ctx.lineTo(px + 18, py - 18);
      ctx.quadraticCurveTo(px, py - 21, px - 18, py - 18);
      ctx.closePath(); ctx.fill();
      // Upper roof spire
      ctx.beginPath();
      ctx.moveTo(px - 16, py - 20);
      ctx.quadraticCurveTo(px, py - 23, px + 16, py - 20);
      ctx.lineTo(px, py - 33);
      ctx.closePath(); ctx.fill();

      // Soft drifting cloud wisps
      ctx.fillStyle = isDark ? "rgba(214,168,92,0.09)" : "rgba(255,254,248,0.62)";
      [[0.26, 0.67, 68, 9], [0.74, 0.66, 76, 10], [0.50, 0.72, 92, 8]].forEach(([cxp, cyp, rx, ry]) => {
        ctx.beginPath();
        ctx.ellipse(w * cxp, h * cyp, rx, ry, 0, 0, Math.PI * 2);
        ctx.fill();
      });

      // Layer 3: Sculpted Ancient Mossy Stone Terrace + Perspective Constellation Rune Array
      const cx = w * 0.5;
      const terraceY = h * 0.78;
      // Front cliff face
      ctx.fillStyle = isDark ? "#23192C" : "#4A6D5D";
      ctx.beginPath();
      ctx.moveTo(0, h * 0.85);
      ctx.lineTo(w * 0.19, terraceY + 8);
      ctx.lineTo(w * 0.34, terraceY);
      ctx.lineTo(w * 0.66, terraceY);
      ctx.lineTo(w * 0.81, terraceY + 8);
      ctx.lineTo(w, h * 0.85);
      ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath();
      ctx.fill();
      // Top illuminated stone slab facet
      ctx.fillStyle = isDark ? "#382A44" : "#6D9381";
      ctx.beginPath();
      ctx.moveTo(w * 0.22, terraceY + 8);
      ctx.lineTo(w * 0.34, terraceY - 3);
      ctx.lineTo(w * 0.66, terraceY - 3);
      ctx.lineTo(w * 0.78, terraceY + 8);
      ctx.lineTo(w * 0.68, terraceY + 18);
      ctx.lineTo(w * 0.32, terraceY + 18);
      ctx.closePath();
      ctx.fill();
      // Jade moss trim along stone edge
      ctx.strokeStyle = isDark ? "rgba(102,181,139,0.45)" : "rgba(155,212,182,0.75)";
      ctx.lineWidth = 2.5;
      ctx.beginPath();
      ctx.moveTo(w * 0.27, terraceY + 10);
      ctx.quadraticCurveTo(cx, terraceY + 19, w * 0.73, terraceY + 10);
      ctx.stroke();

      // Perspective Văn Trận Tinh Tú (Starlight Rune Array on terrace floor)
      ctx.save();
      ctx.strokeStyle = isDark ? "rgba(214,168,92,0.55)" : "rgba(198,139,44,0.55)";
      ctx.lineWidth = 1.6;
      ctx.beginPath();
      ctx.ellipse(cx, terraceY + 6, 86, 15, 0, 0, Math.PI * 2);
      ctx.stroke();
      ctx.setLineDash([5, 6]);
      ctx.strokeStyle = isDark ? "rgba(102,181,139,0.65)" : "rgba(44,122,91,0.55)";
      ctx.beginPath();
      ctx.ellipse(cx, terraceY + 6, 62, 10, 0, 0, Math.PI * 2);
      ctx.stroke();
      ctx.setLineDash([]);
      ctx.restore();

      // Layer 4: Seated RTOC Cultivator + Stage-Progressive Dao Halo, Flying Swords & Udumbara Lotus
      const figY = terraceY + 4;
      const glowR = 56 + Math.min(40, stageIdx * 5);
      const figAura = ctx.createRadialGradient(cx, figY - 46, 6, cx, figY - 46, glowR);
      figAura.addColorStop(0, isDark ? "rgba(214,168,92,0.28)" : "rgba(198,139,44,0.24)");
      figAura.addColorStop(0.55, isDark ? "rgba(102,181,139,0.14)" : "rgba(44,122,91,0.12)");
      figAura.addColorStop(1, "rgba(214,168,92,0)");
      ctx.fillStyle = figAura;
      ctx.beginPath(); ctx.arc(cx, figY - 46, glowR, 0, Math.PI * 2); ctx.fill();

      // Thin celestial Dao halo ring behind shoulders (cleanly centered behind torso/head, NOT muddying face)
      const haloR = 44 + Math.min(18, stageIdx * 2);
      ctx.strokeStyle = isDark ? "rgba(214,168,92,0.45)" : "rgba(198,139,44,0.45)";
      ctx.lineWidth = 1.5;
      ctx.beginPath(); ctx.arc(cx, figY - 52, haloR, 0, Math.PI * 2); ctx.stroke();

      // Upper realms: Udumbara Golden Lotus (Hoa Ưu Đàm Ba La) subtle petals behind halo
      if (stageIdx >= 4) {
        ctx.save();
        ctx.translate(cx, figY - 52);
        const petals = 8;
        ctx.strokeStyle = isDark ? "rgba(246,215,148,0.42)" : "rgba(198,139,44,0.45)";
        ctx.lineWidth = 1.2;
        for (let p = 0; p < petals; p++) {
          const ang = (p / petals) * Math.PI * 2 - Math.PI / 2;
          ctx.save();
          ctx.rotate(ang);
          ctx.beginPath();
          ctx.moveTo(0, -haloR + 3);
          ctx.quadraticCurveTo(8, -haloR - 10, 0, -haloR - 18);
          ctx.quadraticCurveTo(-8, -haloR - 10, 0, -haloR + 3);
          ctx.stroke();
          ctx.restore();
        }
        ctx.restore();
      }

      // Symmetrical hovering Phi Kiếm (Flying Sword Qi Blades) arranged in a clean fan arc
      const bladeCount = Math.min(7, 1 + Math.floor((stageIdx + 1) / 1.4));
      const drawJian = (bx, by, rot, len) => {
        ctx.save();
        ctx.translate(bx, by);
        ctx.rotate(rot);
        // Subtle sword aura
        ctx.strokeStyle = isDark ? "rgba(102,181,139,0.45)" : "rgba(44,122,91,0.35)";
        ctx.lineWidth = 4.5;
        ctx.beginPath(); ctx.moveTo(0, len * 0.4); ctx.lineTo(0, -len * 0.55); ctx.stroke();
        // Sharp tapered blade
        ctx.fillStyle = isDark ? "#FBF0D6" : "#FFFDF7";
        ctx.beginPath();
        ctx.moveTo(0, -len * 0.6);
        ctx.lineTo(2.4, len * 0.35);
        ctx.lineTo(0, len * 0.42);
        ctx.lineTo(-2.4, len * 0.35);
        ctx.closePath();
        ctx.fill();
        // Gold crossguard & hilt
        ctx.fillStyle = "#D6A85C";
        ctx.fillRect(-5.5, len * 0.34, 11, 2.4);
        ctx.fillRect(-1.3, len * 0.36, 2.6, 8);
        ctx.restore();
      };
      if (bladeCount === 1) {
        drawJian(cx + 58, figY - 62, 0.25, 42);
      } else {
        for (let i = 0; i < bladeCount; i++) {
          const frac = bladeCount === 1 ? 0 : (i / (bladeCount - 1)) * 2 - 1; // -1..1
          const ang = frac * 1.08;
          const dist = haloR + 24;
          const bx = cx + Math.sin(ang) * dist;
          const by = (figY - 46) - Math.cos(ang) * (dist * 0.72);
          drawJian(bx, by, ang * 0.7, 36 + (1 - Math.abs(frac)) * 10);
        }
      }

      // Seated RTOC Cultivator in Layered Classical Robes (High-contrast moonlit ivory in Dark, deep jade in Light)
      const robeOuter = isDark ? "#E5DCCB" : "#215A44";
      const robeShade = isDark ? "#CFC3AE" : "#184634";
      const robeInner = isDark ? "#FBF6EC" : "#F8F3E6";
      const robeTrim = isDark ? "#D6A85C" : "#D49B3D";
      const robeAccent = isDark ? "#4EA17A" : "#56B087";

      // Soft ground shadow beneath seated lotus legs for crisp depth separation
      ctx.fillStyle = isDark ? "rgba(18,12,24,0.62)" : "rgba(26,46,38,0.28)";
      ctx.beginPath();
      ctx.ellipse(cx, figY + 6, 40, 7.5, 0, 0, Math.PI * 2);
      ctx.fill();

      // Crossed lotus legs & wide draped robe hem (high contrast + clear knee silhouette & gold border)
      const hemGrad = ctx.createLinearGradient(cx, figY - 20, cx, figY + 7);
      hemGrad.addColorStop(0, robeOuter);
      hemGrad.addColorStop(1, robeShade);
      ctx.fillStyle = hemGrad;
      ctx.beginPath();
      ctx.moveTo(cx - 38, figY + 3);
      ctx.quadraticCurveTo(cx - 40, figY - 12, cx - 22, figY - 18);
      ctx.lineTo(cx + 22, figY - 18);
      ctx.quadraticCurveTo(cx + 40, figY - 12, cx + 38, figY + 3);
      ctx.quadraticCurveTo(cx, figY + 10, cx - 38, figY + 3);
      ctx.closePath();
      ctx.fill();
      ctx.strokeStyle = robeTrim;
      ctx.lineWidth = 1.6;
      ctx.stroke();

      // Sculpted crossed-knee & draped-fold lines so the lotus posture reads clearly
      ctx.strokeStyle = isDark ? "rgba(78,161,122,0.72)" : "rgba(248,243,230,0.45)";
      ctx.lineWidth = 1.5;
      ctx.beginPath();
      ctx.moveTo(cx - 30, figY + 1);
      ctx.quadraticCurveTo(cx - 10, figY - 9, cx + 10, figY + 2);
      ctx.moveTo(cx + 30, figY + 1);
      ctx.quadraticCurveTo(cx + 12, figY - 8, cx - 6, figY + 4);
      ctx.stroke();

      // Upper torso & wide flowing sleeves
      ctx.fillStyle = robeOuter;
      ctx.beginPath();
      ctx.moveTo(cx - 22, figY - 14);
      ctx.quadraticCurveTo(cx - 21, figY - 44, cx - 11, figY - 52);
      ctx.lineTo(cx + 11, figY - 52);
      ctx.quadraticCurveTo(cx + 21, figY - 44, cx + 22, figY - 14);
      ctx.closePath();
      ctx.fill();

      // Robe outer gold trim contour
      ctx.strokeStyle = robeTrim;
      ctx.lineWidth = 1.6;
      ctx.stroke();

      // Flowing jade outer collar & diagonal crossed lapel (Giao lĩnh cổ trang)
      ctx.fillStyle = robeInner;
      ctx.beginPath();
      ctx.moveTo(cx - 7, figY - 52);
      ctx.lineTo(cx + 7, figY - 52);
      ctx.lineTo(cx + 1, figY - 31);
      ctx.closePath();
      ctx.fill();
      ctx.strokeStyle = robeAccent;
      ctx.lineWidth = 2.2;
      ctx.beginPath();
      ctx.moveTo(cx - 8, figY - 51);
      ctx.lineTo(cx + 6, figY - 28);
      ctx.moveTo(cx + 8, figY - 51);
      ctx.lineTo(cx + 1, figY - 38);
      ctx.stroke();

      // Waist sash (Đai lưng vàng kim + ngọc bội xanh ngọc)
      ctx.fillStyle = robeTrim;
      ctx.fillRect(cx - 13, figY - 24, 26, 4.5);
      ctx.fillStyle = robeAccent;
      ctx.beginPath(); ctx.arc(cx, figY - 18.5, 3.4, 0, Math.PI * 2); ctx.fill();

      // Hands folded calmly in meditation mudra on lap
      ctx.fillStyle = isDark ? "#F5E7D6" : "#F3DEC8";
      ctx.strokeStyle = robeTrim;
      ctx.lineWidth = 1;
      ctx.beginPath(); ctx.ellipse(cx, figY - 12, 9, 4.2, 0, 0, Math.PI * 2); ctx.fill(); ctx.stroke();

      // Head, topknot hair bun & golden hairpin (Trâm vàng)
      ctx.fillStyle = isDark ? "#F0E4D7" : "#F3DEC8";
      ctx.beginPath(); ctx.arc(cx, figY - 62, 9.5, 0, Math.PI * 2); ctx.fill();
      // Hair cap & topknot
      ctx.fillStyle = isDark ? "#1C1424" : "#26211C";
      ctx.beginPath(); ctx.arc(cx, figY - 64, 9.6, Math.PI * 1.05, Math.PI * 1.95); ctx.fill();
      ctx.beginPath(); ctx.arc(cx, figY - 74, 4.4, 0, Math.PI * 2); ctx.fill();
      // Horizontal gold hairpin
      ctx.strokeStyle = "#E5BE67";
      ctx.lineWidth = 1.8;
      ctx.beginPath(); ctx.moveTo(cx - 10, figY - 74); ctx.lineTo(cx + 10, figY - 74); ctx.stroke();

      // Layer 5: Floating Golden & Jade Spirit Motes
      const motes = [
        [0.24, 0.44, 2.2], [0.32, 0.62, 1.8], [0.39, 0.34, 2.0], [0.61, 0.36, 2.1],
        [0.68, 0.56, 1.9], [0.76, 0.42, 2.2], [0.45, 0.25, 1.6], [0.56, 0.24, 1.7],
        [0.29, 0.72, 1.5], [0.71, 0.71, 1.6], [0.42, 0.64, 1.8], [0.58, 0.63, 1.8]
      ];
      motes.forEach(([mx, my, mr], idx) => {
        ctx.fillStyle = idx % 2 === 0
          ? (isDark ? "rgba(246,215,148,0.72)" : "rgba(198,139,44,0.58)")
          : (isDark ? "rgba(102,181,139,0.68)" : "rgba(44,122,91,0.52)");
        ctx.beginPath();
        ctx.arc(w * mx, h * my, mr, 0, Math.PI * 2);
        ctx.fill();
      });
    } else {
      // FIRE (5-Layer Campfire Valley: Ráng Chiều Hồng Hỏa Light / Đêm Lửa Trại Hồng Dark — ZERO blue / cyan / pure black)
      const cx = w * 0.5;
      const hearthY = h * 0.78;
      const growth = Math.min(1, 0.24 + (stageIdx / 8) * 0.76);

      // Layer 1: Warm Sunset / Crimson Campfire Night Sky
      const sky = ctx.createLinearGradient(0, 0, 0, h);
      sky.addColorStop(0, isDark ? "#30181C" : "#FFE2D6");
      sky.addColorStop(1, isDark ? "#522329" : "#FFF1DE");
      ctx.fillStyle = sky;
      ctx.fillRect(0, 0, w, h);

      const horizonGlow = ctx.createRadialGradient(cx, h * 0.62, 14, cx, h * 0.62, w * 0.58);
      horizonGlow.addColorStop(0, isDark ? "rgba(255,107,87,0.28)" : "rgba(240,138,60,0.24)");
      horizonGlow.addColorStop(0.55, isDark ? "rgba(244,138,154,0.14)" : "rgba(232,111,130,0.12)");
      horizonGlow.addColorStop(1, "rgba(255,107,87,0)");
      ctx.fillStyle = horizonGlow;
      ctx.fillRect(0, 0, w, h);

      // Celestial Body (Upper-right peach-orange sun or peach crescent moon + warm stars)
      const orbX = w * 0.82;
      const orbY = h * 0.21;
      const orbGlow = ctx.createRadialGradient(orbX, orbY, 6, orbX, orbY, 62);
      orbGlow.addColorStop(0, isDark ? "rgba(255,199,166,0.38)" : "rgba(255,183,107,0.44)");
      orbGlow.addColorStop(1, "rgba(255,199,166,0)");
      ctx.fillStyle = orbGlow;
      ctx.beginPath(); ctx.arc(orbX, orbY, 62, 0, Math.PI * 2); ctx.fill();

      if (isDark) {
        ctx.fillStyle = "#FFDFC4";
        ctx.beginPath(); ctx.arc(orbX, orbY, 19, 0, Math.PI * 2); ctx.fill();
        ctx.fillStyle = "#30181C";
        ctx.beginPath(); ctx.arc(orbX + 7, orbY - 3, 16, 0, Math.PI * 2); ctx.fill();
        [[0.11, 0.14, 1.5], [0.22, 0.22, 1.1], [0.33, 0.11, 1.6], [0.46, 0.16, 1.2], [0.60, 0.12, 1.5], [0.69, 0.20, 1.1], [0.92, 0.15, 1.4]].forEach(([sx, sy, sr], idx) => {
          ctx.fillStyle = idx % 2 === 0 ? "rgba(255,216,168,0.78)" : "rgba(255,184,194,0.65)";
          ctx.beginPath(); ctx.arc(w * sx, h * sy, sr, 0, Math.PI * 2); ctx.fill();
        });
      } else {
        ctx.fillStyle = "#FFC57A";
        ctx.beginPath(); ctx.arc(orbX, orbY, 22, 0, Math.PI * 2); ctx.fill();
        ctx.fillStyle = "#FFE7BA";
        ctx.beginPath(); ctx.arc(orbX - 3, orbY - 2, 14, 0, Math.PI * 2); ctx.fill();
      }

      // Layer 2: Soft Clouds & Layered Rose-Coral / Deep Crimson Hills
      ctx.fillStyle = isDark ? "rgba(125,59,68,0.34)" : "rgba(255,245,236,0.70)";
      [[0.22, 0.23, 56, 12], [0.64, 0.29, 48, 10]].forEach(([cxp, cyp, rx, ry]) => {
        ctx.beginPath(); ctx.ellipse(w * cxp, h * cyp, rx, ry, 0, 0, Math.PI * 2); ctx.fill();
      });

      ctx.fillStyle = isDark ? "#3F1F24" : "#F4B8A8";
      ctx.beginPath();
      ctx.moveTo(0, h * 0.64);
      ctx.quadraticCurveTo(w * 0.18, h * 0.44, w * 0.38, h * 0.58);
      ctx.quadraticCurveTo(w * 0.56, h * 0.46, w * 0.76, h * 0.56);
      ctx.quadraticCurveTo(w * 0.90, h * 0.48, w, h * 0.58);
      ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath();
      ctx.fill();

      ctx.fillStyle = isDark ? "#31181C" : "#E5988B";
      ctx.beginPath();
      ctx.moveTo(0, h * 0.70);
      ctx.quadraticCurveTo(w * 0.24, h * 0.56, w * 0.48, h * 0.66);
      ctx.quadraticCurveTo(w * 0.74, h * 0.54, w, h * 0.68);
      ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath();
      ctx.fill();

      // Layer 3: Meadow, Stream Reflection, Maple/Blossom Trees & Warm Flowers
      const meadow = ctx.createLinearGradient(0, h * 0.68, 0, h);
      meadow.addColorStop(0, isDark ? "#3A1E21" : "#EFA596");
      meadow.addColorStop(1, isDark ? "#281518" : "#D68478");
      ctx.fillStyle = meadow;
      ctx.beginPath(); ctx.ellipse(cx, h * 0.96, w * 0.65, h * 0.28, 0, 0, Math.PI * 2); ctx.fill();

      if (stageIdx >= 3) {
        const sg = ctx.createLinearGradient(w * 0.12, 0, w * 0.90, 0);
        sg.addColorStop(0, isDark ? "#5A2A32" : "#F6C2B5");
        sg.addColorStop(0.5, isDark ? "#CC584B" : "#FFA87D");
        sg.addColorStop(1, isDark ? "#6A3039" : "#F4B6AA");
        ctx.fillStyle = sg;
        ctx.beginPath();
        ctx.moveTo(w * 0.10, h * 0.68);
        ctx.quadraticCurveTo(w * 0.34, h * 0.64, w * 0.54, h * 0.69);
        ctx.quadraticCurveTo(w * 0.76, h * 0.73, w * 0.94, h * 0.67);
        ctx.lineTo(w * 0.96, h * 0.72);
        ctx.quadraticCurveTo(w * 0.74, h * 0.77, w * 0.52, h * 0.73);
        ctx.quadraticCurveTo(w * 0.30, h * 0.69, w * 0.08, h * 0.72);
        ctx.closePath();
        ctx.fill();
      }

      if (stageIdx >= 2) {
        const drawTree = (tx, ty, sc, blossom) => {
          ctx.strokeStyle = isDark ? "#4A282B" : "#7D4B43";
          ctx.lineWidth = 6 * sc; ctx.lineCap = "round";
          ctx.beginPath(); ctx.moveTo(tx, ty); ctx.lineTo(tx, ty - 46 * sc); ctx.stroke();
          const c1 = blossom ? (isDark ? "#B54B60" : "#E86F82") : (isDark ? "#BF4438" : "#D9483B");
          const c2 = blossom ? (isDark ? "#F48A9A" : "#FFA5B4") : (isDark ? "#FF8F4D" : "#F08A3C");
          const topY = ty - 52 * sc; const r = 24 * sc;
          ctx.fillStyle = c1;
          ctx.beginPath(); ctx.arc(tx - r * 0.62, topY + r * 0.3, r * 0.82, 0, Math.PI * 2); ctx.fill();
          ctx.beginPath(); ctx.arc(tx + r * 0.62, topY + r * 0.3, r * 0.82, 0, Math.PI * 2); ctx.fill();
          ctx.fillStyle = c2;
          ctx.beginPath(); ctx.arc(tx, topY, r, 0, Math.PI * 2); ctx.fill();
        };
        const sc = Math.min(1.15, 0.75 + (stageIdx - 2) * 0.06);
        drawTree(w * 0.14, h * 0.77, sc, false);
        drawTree(w * 0.86, h * 0.77, sc, true);
      }

      const fColors = ["#FF9FB0", "#FFB76B", "#E86F82", "#FFD6A5"];
      for (let i = 0; i < 6 + stageIdx * 2; i++) {
        const side = i % 2 === 0 ? -1 : 1;
        const fx = cx + side * w * (0.16 + ((i * 23) % 30) / 100);
        const fy = h * (0.80 + ((i * 17) % 14) / 100);
        ctx.fillStyle = fColors[i % fColors.length];
        ctx.beginPath(); ctx.arc(fx, fy, 3.2, 0, Math.PI * 2); ctx.fill();
      }

      // Layer 4: Stone Ring, Crossed Firewood Logs, Glowing Embers & Multi-Layered 9-Stage Flame
      const ringRx = (54 + growth * 22);
      const ringRy = ringRx * 0.28;
      const drawLog = (lx, ly, len, thick, deg) => {
        ctx.save();
        ctx.translate(lx, ly);
        ctx.rotate((deg * Math.PI) / 180);
        ctx.fillStyle = isDark ? "#5B332A" : "#7A4436";
        ctx.beginPath(); ctx.roundRect(-len / 2, -thick / 2, len, thick, thick * 0.45); ctx.fill();
        ctx.fillStyle = isDark ? "#8C5242" : "#A66350";
        ctx.beginPath(); ctx.roundRect(-len * 0.42, -thick * 0.3, len * 0.84, thick * 0.28, 3); ctx.fill();
        ctx.restore();
      };

      // Back stones
      ctx.fillStyle = isDark ? "#4F3438" : "#9C7B76";
      for (let i = 0; i <= 4; i++) {
        const ang = Math.PI + (i / 4) * Math.PI;
        ctx.beginPath(); ctx.ellipse(cx + Math.cos(ang) * ringRx, hearthY + Math.sin(ang) * ringRy, 9, 5, 0, 0, Math.PI * 2); ctx.fill();
      }

      drawLog(cx, hearthY - 2, ringRx * 1.4, 11, -16);
      drawLog(cx, hearthY - 2, ringRx * 1.4, 11, 16);
      if (stageIdx >= 2) {
        drawLog(cx - ringRx * 0.14, hearthY - 6, ringRx * 1.2, 10, -32);
        drawLog(cx + ringRx * 0.14, hearthY - 6, ringRx * 1.2, 10, 32);
      }

      const flameBaseY = hearthY - 8;
      const flameH = h * 0.48 * (0.28 + growth * 0.72);
      const flameW = ringRx * (0.60 + growth * 0.75);

      const halo = ctx.createRadialGradient(cx, flameBaseY - flameH * 0.42, 8, cx, flameBaseY - flameH * 0.42, Math.max(flameH, flameW) * 1.25);
      halo.addColorStop(0, "rgba(255,138,101,0.42)");
      halo.addColorStop(0.55, "rgba(244,138,154,0.22)");
      halo.addColorStop(1, "rgba(244,138,154,0)");
      ctx.fillStyle = halo;
      ctx.beginPath(); ctx.arc(cx, flameBaseY - flameH * 0.42, Math.max(flameH, flameW) * 1.25, 0, Math.PI * 2); ctx.fill();

      const drawTongue = (bx, by, fw, fh, tilt, topC, botC) => {
        const g = ctx.createLinearGradient(bx, by - fh, bx, by);
        g.addColorStop(0, topC);
        g.addColorStop(1, botC);
        ctx.fillStyle = g;
        ctx.beginPath();
        ctx.moveTo(bx, by);
        ctx.bezierCurveTo(bx - fw * 0.6, by - fh * 0.15, bx - fw * 0.48, by - fh * 0.62, bx + tilt, by - fh);
        ctx.bezierCurveTo(bx + fw * 0.48, by - fh * 0.62, bx + fw * 0.6, by - fh * 0.15, bx, by);
        ctx.closePath();
        ctx.fill();
      };

      if (stageIdx >= 3) {
        drawTongue(cx - flameW * 0.34, flameBaseY, flameW * 0.56, flameH * 0.68, -flameW * 0.2, "#F48A9A", "#D9483B");
        drawTongue(cx + flameW * 0.34, flameBaseY, flameW * 0.56, flameH * 0.66, flameW * 0.2, "#F48A9A", "#D9483B");
      }
      drawTongue(cx, flameBaseY, flameW, flameH, 0, "#FF8A7A", "#D9483B");
      drawTongue(cx, flameBaseY - 2, flameW * 0.68, flameH * 0.76, flameW * 0.04, "#FFB76B", "#F08A3C");
      drawTongue(cx, flameBaseY - 4, flameW * 0.38, flameH * 0.48, 0, "#FFF4DF", "#FFB35C");

      // Front stones
      for (let i = 0; i <= 5; i++) {
        const ang = (i / 5) * Math.PI;
        const sx = cx + Math.cos(ang) * ringRx;
        const sy = hearthY + Math.sin(ang) * ringRy + 3;
        ctx.fillStyle = isDark ? "#4F3438" : "#9C7B76";
        ctx.beginPath(); ctx.ellipse(sx, sy, 10, 5.5, 0, 0, Math.PI * 2); ctx.fill();
        ctx.fillStyle = isDark ? "#7B5458" : "#C5A39D";
        ctx.beginPath(); ctx.ellipse(sx - 1.5, sy - 1.2, 6, 2.8, 0, 0, Math.PI * 2); ctx.fill();
      }

      // Layer 5: Floating Warm Orange & Coral Embers
      [[0.44, 0.40, 2.4], [0.56, 0.34, 2.2], [0.39, 0.52, 1.8], [0.61, 0.48, 2.0], [0.49, 0.24, 2.1], [0.53, 0.18, 1.7], [0.42, 0.29, 1.9], [0.59, 0.27, 1.8]].forEach(([ex, ey, er], idx) => {
        ctx.fillStyle = idx % 3 === 0 ? "rgba(255,197,122,0.82)" : idx % 3 === 1 ? "rgba(255,138,101,0.78)" : "rgba(244,138,154,0.74)";
        ctx.beginPath(); ctx.arc(w * ex, h * ey, er, 0, Math.PI * 2); ctx.fill();
      });
    }
  }

  // ==================== Theme & Live Clock (Synced 2-Way with Android + OS System & Time-of-Day) ====================
  function applyTheme() {
    const dict = t();
    const skin = state.theme.themeStyle || "NATURE";
    const prefMode = getSkinMode(skin);
    const isDark = resolveEffectiveIsDark(skin);
    const effectiveMode = isDark ? "DARK" : "LIGHT";

    document.documentElement.setAttribute("data-skin", skin);
    document.documentElement.setAttribute("data-mode", effectiveMode);
    document.documentElement.setAttribute("lang", uiPrefs.lang);

    const icons = { NATURE: "🌿", WARRIOR: "⚔", CULTIVATION: "✦", FIRE: "🔥" };
    document.getElementById("skinIcon").textContent = icons[skin] || "🌿";
    document.getElementById("skinLabel").textContent = dict.skinNames[skin] || skin;
    document.getElementById("tabGardenIcon").textContent = icons[skin] || "🌿";
    document.getElementById("tabGardenText").textContent = dict.gardenTabNames[skin] || dict.skinNames[skin];

    if (prefMode === "SYSTEM") {
      document.getElementById("modeIcon").textContent = "◐";
      document.getElementById("modeLabel").textContent = dict.modeSystem;
    } else if (prefMode === "DARK") {
      document.getElementById("modeIcon").textContent = "☾";
      document.getElementById("modeLabel").textContent = dict.modeDark;
    } else {
      document.getElementById("modeIcon").textContent = "☀";
      document.getElementById("modeLabel").textContent = dict.modeLight;
    }

    localStorage.setItem(STORAGE_THEME, JSON.stringify({
      skin,
      modes: {
        NATURE: state.theme.natureThemeMode,
        WARRIOR: state.theme.warriorThemeMode,
        CULTIVATION: state.theme.cultivationThemeMode,
        FIRE: state.theme.fireThemeMode
      },
      autoDarkOnK3OrSleep: state.theme.autoDarkOnK3OrSleep
    }));
  }

  function updateLiveClock() {
    const elapsedMs = Math.max(0, Date.now() - getEffectiveStartMillis());
    const totalSec = Math.floor(elapsedMs / 1000);
    const d = Math.floor(totalSec / 86400);
    const h = Math.floor((totalSec % 86400) / 3600);
    const m = Math.floor((totalSec % 3600) / 60);
    const s = totalSec % 60;
    const pad = n => String(n).padStart(2, "0");
    document.getElementById("clkDays").textContent = String(d);
    document.getElementById("clkHours").textContent = pad(h);
    document.getElementById("clkMins").textContent = pad(m);
    document.getElementById("clkSecs").textContent = pad(s);
  }

  // ==================== Plan Builders ====================
  function resolveDayType(dateIso, override) {
    if (override === "A" || override === "B") return override;
    const epochDay = Math.floor(new Date(dateIso + "T00:00:00").getTime() / 86400000);
    return epochDay % 2 === 0 ? "A" : "B";
  }

  function buildEnglishPlan(todayShift, yesterdayShift, stage, dayType) {
    const dict = t();
    const stIdx = Math.min(2, Math.max(0, stage - 1));
    if (todayShift === "K3") {
      return {
        windowHint: dict.hints.K3, duration: dict.totals.M30, isSleepGuard: true,
        tasks: [
          { id: "eng-anki", title: dict.tasks.k3Anki[0], sub: dict.tasks.k3Anki[1], dur: dict.durs.m20, primaryId: "eng-anki" },
          { id: "eng-listen", title: dict.tasks.k3Listen[0], sub: dict.tasks.k3Listen[1], dur: dict.durs.m10, primaryId: "eng-dol" }
        ]
      };
    }
    if (todayShift === "OFF") {
      return {
        windowHint: dict.hints.OFF, duration: dict.totals.OFF, isSleepGuard: false,
        tasks: [
          { id: "eng-off-morning", title: dict.tasks.offMorning[0], sub: dict.tasks.offMorning[1][stIdx], dur: dict.durs.h2, primaryId: stage === 1 ? "eng-egu-pdf" : "eng-study4", secondaryId: "eng-anki" },
          { id: "eng-off-evening", title: dict.tasks.offEvening[0], sub: dict.tasks.offEvening[1], dur: dict.durs.h15, primaryId: "eng-gemini", secondaryId: "eng-anki" }
        ]
      };
    }
    const windowHint = todayShift === "K1" ? dict.hints.K1 : yesterdayShift === "K3" ? dict.hints.K2_AFTER_K3 : dict.hints.K2;
    const listen = dict.tasks.k12Listen[stIdx];
    const blockTask = dayType === "A"
      ? { id: "eng-block", title: dict.tasks.k12BlockA[0], sub: dict.tasks.k12BlockA[1][stIdx], dur: dict.durs.m60, primaryId: "eng-egu-pdf", secondaryId: "eng-gemini" }
      : { id: "eng-block", title: dict.tasks.k12BlockB[0], sub: dict.tasks.k12BlockB[1][stIdx], dur: dict.durs.m60, primaryId: stage === 3 ? "eng-study4" : "eng-dol", secondaryId: "eng-gemini" };
    return {
      windowHint, duration: dict.totals.H2, isSleepGuard: false,
      tasks: [
        { id: "eng-anki", title: dict.tasks.k12Anki[0], sub: dict.tasks.k12Anki[1][stIdx], dur: dict.durs.m30, primaryId: "eng-anki" },
        { id: "eng-listen", title: listen[0], sub: listen[1], dur: dict.durs.m30, primaryId: stage === 3 ? "eng-study4" : "eng-dol" },
        blockTask
      ]
    };
  }

  function buildWorkoutTasks(todayShift) {
    const dict = t();
    if (todayShift === "K3") {
      return [
        { id: "wo-band-1", title: dict.tasks.woK3[0][0], sub: dict.tasks.woK3[0][1], dur: dict.durs.m10, primaryId: "wo-band-pdf" },
        { id: "wo-band-2", title: dict.tasks.woK3[1][0], sub: dict.tasks.woK3[1][1], dur: dict.durs.m5, primaryId: "wo-band-pdf" }
      ];
    }
    return [
      { id: "wo-band-1", title: dict.tasks.woReg[0][0], sub: dict.tasks.woReg[0][1], dur: dict.durs.m10, primaryId: "wo-band-pdf" },
      { id: "wo-band-2", title: dict.tasks.woReg[1][0], sub: dict.tasks.woReg[1][1], dur: dict.durs.m10, primaryId: "wo-band-pdf" },
      { id: "wo-band-3", title: dict.tasks.woReg[2][0], sub: dict.tasks.woReg[2][1], dur: dict.durs.m5, primaryId: "wo-band-pdf" }
    ];
  }

  function getTodayLog() {
    const today = localDateIso();
    const cur = state.dailyLogs[today];
    if (!cur || typeof cur !== "object") {
      state.dailyLogs[today] = { englishDoneIds: [], workoutDoneIds: [], sleepMinutes: 0, sleepStatus: "NONE", updatedAt: 0 };
    } else {
      if (!Array.isArray(cur.englishDoneIds)) cur.englishDoneIds = [];
      if (!Array.isArray(cur.workoutDoneIds)) cur.workoutDoneIds = [];
      if (typeof cur.sleepMinutes !== "number") cur.sleepMinutes = Number(cur.sleepMinutes) || 0;
      if (!cur.sleepStatus) cur.sleepStatus = "NONE";
    }
    return state.dailyLogs[today];
  }

  function resolveShortcutTitle(sc) {
    const dict = t();
    if (sc.title && sc.title.trim()) return sc.title.trim();
    if (sc.id === "eng-egu-pdf") return dict.defaultEguPdf;
    if (sc.id === "wo-band-pdf") return dict.defaultWoPdf;
    return sc.type === "LOCAL_PDF" ? "PDF" : "Link";
  }

  async function launchShortcut(sc) {
    if (!sc) return;
    if (sc.type === "LOCAL_PDF") {
      const rec = await getPdfRecord(sc.id);
      if (rec && rec.blob) {
        window.open(URL.createObjectURL(rec.blob), "_blank", "noopener");
        return;
      }
      if (sc.url && sc.url.trim()) {
        window.open(sc.url.trim(), "_blank", "noopener");
        return;
      }
      pendingPdfShortcutId = sc.id;
      const inp = document.getElementById("hiddenPdfFileInput");
      inp.value = "";
      inp.click();
      return;
    }
    if (sc.url && sc.url.trim()) window.open(sc.url.trim(), "_blank", "noopener");
  }

  function shortcutIconSvg(sc) {
    if (sc.id === "eng-anki") return `<svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="4" y="4" width="16" height="16" rx="2"/><path d="M9 9h6M9 13h6M9 17h4"/></svg>`;
    if (sc.id === "eng-gemini") return `<svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m12 3 2.5 6.5L21 12l-6.5 2.5L12 21l-2.5-6.5L3 12l6.5-2.5z"/></svg>`;
    if (sc.type === "LOCAL_PDF") return `<svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="9" y1="15" x2="15" y2="15"/></svg>`;
    return `<svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg>`;
  }

  function shortcutToneClass(sc, idx) {
    if (sc.id === "eng-anki") return "tone-primary";
    if (sc.id === "eng-gemini" || sc.type === "LOCAL_PDF") return "tone-tertiary";
    return idx % 2 === 0 ? "tone-primary" : "tone-secondary";
  }

  // ==================== Main Render ====================
  function render() {
    const dict = t();
    const today = localDateIso();
    document.title = dict.pageTitle;
    applyTheme();

    // Header & static labels
    document.getElementById("lblTodayShift").textContent = dict.todayShift;
    document.getElementById("lblTomorrowShift").textContent = dict.tomorrowShift;
    document.getElementById("btnSyncNow").textContent = isSyncInFlight ? dict.syncingBtn : dict.syncBtn;
    document.getElementById("btnOpenSyncModal").textContent = dict.gistBtn;
    document.getElementById("quoteOfDayLabel").textContent = dict.quoteOfDay;
    document.getElementById("btnOpenQuotesTab").textContent = dict.openQuotesBtn;
    document.getElementById("lblStatStreak").textContent = dict.statStreak;
    document.getElementById("lblStatSleep").textContent = dict.statSleep;
    document.getElementById("lblStatEnglish").textContent = dict.statEnglish;
    document.getElementById("lblStatWorkout").textContent = dict.statWorkout;
    document.getElementById("tabEnglishText").textContent = dict.tabEnglish;
    document.getElementById("tabWorkoutText").textContent = dict.tabWorkout;
    document.getElementById("tabQuotesText").textContent = dict.tabQuotes;
    document.getElementById("quickShortcutsTitle").textContent = dict.quickTitle;
    document.getElementById("btnManageText").textContent = dict.manageBtn;
    document.getElementById("roadmapTitle").textContent = dict.roadmapTitle;
    document.getElementById("roadmapTargetSub").textContent = dict.roadmapTarget;
    document.getElementById("milestoneCriteriaLabel").textContent = dict.criteriaTitle;
    document.getElementById("englishChecklistTitle").textContent = dict.checklistEngTitle;
    document.getElementById("btnSwapDayAB").textContent = dict.swapAB;
    document.getElementById("history7dTitle").textContent = dict.history7dTitle;
    document.getElementById("history7dSub").textContent = dict.history7dSub;
    document.getElementById("workoutChecklistTitle").textContent = dict.workoutTitle;
    document.getElementById("manageModalTitle").textContent = dict.manageTitle;
    document.getElementById("manageModalSub").textContent = dict.manageSub;
    document.getElementById("btnAddFromManage").textContent = dict.addFromManage;
    document.getElementById("btnCloseManageModal").textContent = dict.closeBtn;
    document.getElementById("btnCloseEditorModal").textContent = dict.cancelBtn;
    document.getElementById("btnSaveShortcut").textContent = dict.saveBtn;
    document.getElementById("lblEditorName").textContent = dict.editorName;
    document.getElementById("lblEditorType").textContent = dict.editorType;
    document.getElementById("lblEditorUrl").textContent = dict.editorUrl;
    document.getElementById("lblEditorPdf").textContent = dict.editorPdf;
    document.getElementById("btnPickEditorPdf").textContent = dict.pickPdfBtn;
    document.getElementById("syncModalTitle").textContent = dict.syncTitle;
    document.getElementById("syncModalDesc").textContent = dict.syncDesc;
    document.getElementById("lblGistToken").textContent = dict.tokenLabel;
    document.getElementById("lblGistId").textContent = dict.gistIdLabel;
    document.getElementById("lblAutoSync").textContent = dict.autoSyncLabel;
    document.getElementById("lblAutoDarkK3").textContent = dict.autoDarkK3Label;
    document.getElementById("btnExportJson").textContent = dict.exportJson;
    document.getElementById("btnCloseSyncModal").textContent = dict.closeBtn;
    document.getElementById("btnSaveAndSync").textContent = dict.saveAndSync;
    const importBtn = document.getElementById("lblImportJson");
    importBtn.childNodes[0].textContent = dict.importJson + " ";

    document.getElementById("langSelect").value = uiPrefs.lang;
    document.getElementById("todayDateLabel").textContent =
      new Date().toLocaleDateString(dict.locale, { weekday: "long", day: "2-digit", month: "2-digit", year: "numeric" });

    // Shifts
    const todayShiftSel = document.getElementById("todayShiftSelect");
    Array.from(todayShiftSel.options).forEach(opt => { opt.textContent = dict.shiftOptions[opt.value] || opt.value; });
    const activeShift = state.shifts.todayShift || "K1";
    const tomorrowShift = state.shifts.tomorrowShift || "K1";
    const yestDate = new Date(); yestDate.setDate(yestDate.getDate() - 1);
    const yestShift = (state.shifts.calendarOverrides && state.shifts.calendarOverrides[localDateIso(yestDate)]) || state.shifts.yesterdayShift || "OFF";
    todayShiftSel.value = activeShift;
    document.getElementById("tomorrowShiftSelect").value = tomorrowShift;
    document.getElementById("headerShiftPill").textContent = dict.shiftFull[activeShift] || activeShift;

    // Daily Quote Banner
    if (!activeQuote) activeQuote = getQuoteOfDay();
    const qLang = resolveQuoteLang();
    const appLangCode = (uiPrefs.lang || "vi").toUpperCase();
    document.querySelectorAll("#quoteLangPills .q-pill").forEach(b => {
      b.classList.toggle("active", b.dataset.qlang === state.quotes.languageMode);
    });
    if (activeQuote) {
      document.getElementById("dailyQuoteText").textContent = `“${quoteTextFor(activeQuote, qLang)}”`;
      document.getElementById("quoteSourceMeta").textContent = `— ${quoteSourceFor(activeQuote, qLang)}`;
      const transEl = document.getElementById("dailyQuoteTranslation");
      if (state.quotes.showTranslation && qLang !== appLangCode) {
        transEl.textContent = `${quoteTextFor(activeQuote, appLangCode)} — ${quoteSourceFor(activeQuote, appLangCode)}`;
        transEl.classList.remove("hidden");
      } else {
        transEl.classList.add("hidden");
      }
      const isFav = state.quotes.favoriteIds.includes(activeQuote.id);
      const favBtn = document.getElementById("btnToggleQuoteFav");
      favBtn.textContent = isFav ? "♥" : "♡";
      favBtn.classList.toggle("fav-on", isFav);
    }

    // Tabs visibility
    const activeArea = uiPrefs.area || "ENGLISH";
    ["ENGLISH", "WORKOUT", "GARDEN", "QUOTES"].forEach(area => {
      const btnId = area === "ENGLISH" ? "tabEnglish" : area === "WORKOUT" ? "tabWorkout" : area === "GARDEN" ? "tabGarden" : "tabQuotes";
      const secId = area === "ENGLISH" ? "areaEnglish" : area === "WORKOUT" ? "areaWorkout" : area === "GARDEN" ? "areaGarden" : "areaQuotes";
      document.getElementById(btnId).classList.toggle("active", activeArea === area);
      document.getElementById(secId).classList.toggle("hidden", activeArea !== area);
    });
    document.getElementById("quickShortcutsSection").classList.toggle("hidden", activeArea !== "ENGLISH" && activeArea !== "WORKOUT");

    // Stats & Progress
    const log = getTodayLog();
    const stage = Math.min(3, Math.max(1, state.roadmap.currentStage || 1));
    const dayType = resolveDayType(today, state.roadmap.dayTypeOverride);
    const engPlan = buildEnglishPlan(activeShift, yestShift, stage, dayType);
    const woTasks = buildWorkoutTasks(activeShift);

    const liveDays = (state.streak.currentStartMillis > 0 || getLatestHistoryEndMillis() > 0)
      ? getLiveElapsedDays()
      : (state.streak.currentDays || 0);
    const bestDays = Math.max(liveDays, state.streak.longestDays || 0);
    const prog = resolveProgression(liveDays);
    document.getElementById("streakDaysVal").textContent = dict.daysUnit(liveDays);
    document.getElementById("streakMetaVal").textContent = `${prog.label} · ${dict.bestRecord(bestDays)}`;

    if (log.sleepMinutes > 0) {
      document.getElementById("sleepVal").textContent = dict.sleepFmt(Math.floor(log.sleepMinutes / 60), log.sleepMinutes % 60);
      document.getElementById("sleepStatusVal").textContent = log.sleepStatus === "ENOUGH" ? dict.sleepGood : dict.sleepShort;
    } else {
      document.getElementById("sleepVal").textContent = dict.sleepNone;
      document.getElementById("sleepStatusVal").textContent = dict.sleepFromPhone;
    }

    const engDoneCount = engPlan.tasks.filter(x => log.englishDoneIds.includes(x.id)).length;
    const woDoneCount = woTasks.filter(x => log.workoutDoneIds.includes(x.id)).length;
    document.getElementById("engProgressVal").textContent = `${engDoneCount} / ${engPlan.tasks.length}`;
    document.getElementById("engWindowShort").textContent = dict.stageDayMeta(stage, dayType);
    document.getElementById("woProgressVal").textContent = `${woDoneCount} / ${woTasks.length}`;
    document.getElementById("syncTimeVal").textContent = gistConfig.lastSyncMillis
      ? dict.syncedAt(new Date(gistConfig.lastSyncMillis).toLocaleTimeString(dict.locale, { hour: "2-digit", minute: "2-digit" }))
      : dict.notSynced;

    // Quick Shortcuts Grid (for ENGLISH / WORKOUT)
    if (activeArea === "ENGLISH" || activeArea === "WORKOUT") {
      const areaItems = shortcuts.filter(s => s.category === activeArea);
      const grid = document.getElementById("quickShortcutsGrid");
      grid.innerHTML = "";
      areaItems.forEach((sc, idx) => {
        const tile = document.createElement("button");
        tile.type = "button";
        tile.className = `quick-tile ${shortcutToneClass(sc, idx)}`;
        const title = resolveShortcutTitle(sc);
        const pdfSub = sc.type === "LOCAL_PDF" ? `<span class="quick-tile-sub">${sc.pdfName ? dict.pdfReady : dict.pdfTapPick}</span>` : "";
        tile.innerHTML = `<span class="quick-tile-ico-wrap">${shortcutIconSvg(sc)}</span><span class="quick-tile-label">${title}</span>${pdfSub}`;
        tile.addEventListener("click", () => launchShortcut(sc));
        grid.appendChild(tile);
      });
      const addTile = document.createElement("button");
      addTile.type = "button";
      addTile.className = "quick-tile tone-add";
      addTile.innerHTML = `<span class="quick-tile-ico-wrap"><svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg></span><span class="quick-tile-label">${dict.tileAdd}</span>`;
      addTile.addEventListener("click", () => openShortcutEditor(null));
      grid.appendChild(addTile);
    }

    // Roadmap
    const stDef = dict.stages.find(s => s.stage === stage) || dict.stages[0];
    document.getElementById("stageRangePill").textContent = `${stDef.level} • ${stDef.weeks}`;
    [1, 2, 3].forEach(n => {
      const b = document.getElementById(`stageBtn${n}`);
      b.textContent = dict.stageChip(n);
      b.classList.toggle("active", n === stage);
    });
    document.getElementById("stageDetailBox").innerHTML = `<strong>${stDef.name}</strong><p>${stDef.focus}</p>`;
    const mDone = stDef.milestones.filter(m => state.roadmap.checkedMilestones.includes(m.id)).length;
    const mPct = Math.round((mDone / stDef.milestones.length) * 100);
    document.getElementById("milestoneCountLabel").textContent = `${mDone}/${stDef.milestones.length}`;
    document.getElementById("milestoneProgressBar").style.width = `${mPct}%`;
    const isCol = !!uiPrefs.roadmapCollapsed;
    document.getElementById("btnToggleRoadmap").textContent = isCol ? "▼" : "▲";
    document.getElementById("roadmapCollapsedView").classList.toggle("hidden", !isCol);
    document.getElementById("roadmapExpandedView").classList.toggle("hidden", isCol);
    document.getElementById("roadmapCollapsedText").textContent = dict.collapsedSummary(stage, mDone, stDef.milestones.length);
    document.getElementById("roadmapCollapsedPct").textContent = `${mPct}%`;
    document.getElementById("roadmapCollapsedBar").style.width = `${mPct}%`;

    const mList = document.getElementById("milestoneList");
    mList.innerHTML = "";
    stDef.milestones.forEach(m => {
      const checked = state.roadmap.checkedMilestones.includes(m.id);
      const row = document.createElement("label");
      row.className = `milestone-row${checked ? " checked" : ""}`;
      row.innerHTML = `<input type="checkbox" ${checked ? "checked" : ""} /><span>${m.label}</span>`;
      row.querySelector("input").addEventListener("change", () => {
        const idx = state.roadmap.checkedMilestones.indexOf(m.id);
        if (idx >= 0) state.roadmap.checkedMilestones.splice(idx, 1);
        else state.roadmap.checkedMilestones.push(m.id);
        state.roadmap.updatedAt = Date.now();
        saveState(true);
        render();
      });
      mList.appendChild(row);
    });

    // English Checklist
    const hintEl = document.getElementById("englishWindowHint");
    hintEl.textContent = engPlan.windowHint;
    hintEl.className = engPlan.isSleepGuard ? "muted window-hint warn" : "muted window-hint";
    const durPill = document.getElementById("englishDurationPill");
    durPill.textContent = engPlan.duration;
    durPill.className = engPlan.isSleepGuard ? "pill warn" : "pill";
    const showDayAbToggle = !engPlan.isSleepGuard && activeShift !== "OFF";
    document.getElementById("dayAbLabel").classList.toggle("hidden", !showDayAbToggle);
    document.getElementById("btnSwapDayAB").classList.toggle("hidden", !showDayAbToggle);
    document.getElementById("dayAbLabel").textContent = dayType === "A" ? dict.dayALabel : dict.dayBLabel;
    document.getElementById("lblGeminiPromptsBtn").textContent = dict.geminiBtn;

    const engList = document.getElementById("englishTaskList");
    engList.innerHTML = "";
    engPlan.tasks.forEach(task => {
      const done = log.englishDoneIds.includes(task.id);
      const primarySc = shortcuts.find(s => s.id === task.primaryId);
      const secondarySc = task.secondaryId ? shortcuts.find(s => s.id === task.secondaryId) : null;
      const item = document.createElement("div");
      item.className = `task-item${done ? " done" : ""}`;
      item.innerHTML = `<div class="task-top"><label class="task-left"><input type="checkbox" ${done ? "checked" : ""} /><div><div class="task-title">${task.title}</div><div class="task-sub">${task.sub}</div></div></label><span class="dur-badge">${task.dur}</span></div><div class="task-actions"></div>`;
      item.querySelector("input").addEventListener("change", () => {
        const idx = log.englishDoneIds.indexOf(task.id);
        if (idx >= 0) log.englishDoneIds.splice(idx, 1);
        else log.englishDoneIds.push(task.id);
        log.updatedAt = Date.now();
        saveState(true);
        render();
      });
      const actRow = item.querySelector(".task-actions");
      if (secondarySc) {
        const b2 = document.createElement("button");
        b2.type = "button"; b2.className = "task-link secondary";
        b2.textContent = dict.openAction(resolveShortcutTitle(secondarySc));
        b2.addEventListener("click", () => launchShortcut(secondarySc));
        actRow.appendChild(b2);
      }
      if (primarySc) {
        const b1 = document.createElement("button");
        b1.type = "button"; b1.className = "task-link";
        b1.textContent = dict.openAction(resolveShortcutTitle(primarySc));
        b1.addEventListener("click", () => launchShortcut(primarySc));
        actRow.appendChild(b1);
      }
      engList.appendChild(item);
    });

    // 7-Day History Strip
    const strip = document.getElementById("historyStrip");
    strip.innerHTML = "";
    for (let i = 6; i >= 0; i--) {
      const d = new Date(); d.setDate(d.getDate() - i);
      const iso = localDateIso(d);
      const entry = state.dailyLogs[iso];
      const sleepTxt = entry && entry.sleepMinutes > 0 ? dict.sleepFmt(Math.floor(entry.sleepMinutes / 60), entry.sleepMinutes % 60) : "—";
      const engCnt = entry && Array.isArray(entry.englishDoneIds) ? entry.englishDoneIds.length : 0;
      const woCnt = entry && Array.isArray(entry.workoutDoneIds) ? entry.workoutDoneIds.length : 0;
      const box = document.createElement("div");
      box.className = `history-day${i === 0 ? " today" : ""}`;
      box.innerHTML = `<span class="hd-label">${d.toLocaleDateString(dict.locale, { weekday: "short" })}</span><span class="${entry && entry.sleepStatus === "ENOUGH" ? "hd-ok" : "hd-val"}">☾ ${sleepTxt}</span><span class="${engCnt > 0 ? "hd-ok" : "hd-val"}">📖 ${engCnt} · 🏋 ${woCnt}</span>`;
      strip.appendChild(box);
    }

    // Workout Checklist
    document.getElementById("workoutShiftHint").textContent = activeShift === "K3" ? dict.workoutHintK3 : dict.workoutHintReg;
    document.getElementById("workoutBadgePill").textContent = `${woDoneCount}/${woTasks.length}`;
    document.getElementById("workoutProgressBar").style.width = `${woTasks.length ? Math.round((woDoneCount / woTasks.length) * 100) : 0}%`;
    const woList = document.getElementById("workoutTaskList");
    woList.innerHTML = "";
    woTasks.forEach(task => {
      const done = log.workoutDoneIds.includes(task.id);
      const primarySc = shortcuts.find(s => s.id === task.primaryId);
      const item = document.createElement("div");
      item.className = `task-item${done ? " done" : ""}`;
      item.innerHTML = `<div class="task-top"><label class="task-left"><input type="checkbox" ${done ? "checked" : ""} /><div><div class="task-title">${task.title}</div><div class="task-sub">${task.sub}</div></div></label><span class="dur-badge">${task.dur}</span></div><div class="task-actions"></div>`;
      item.querySelector("input").addEventListener("change", () => {
        const idx = log.workoutDoneIds.indexOf(task.id);
        if (idx >= 0) log.workoutDoneIds.splice(idx, 1);
        else log.workoutDoneIds.push(task.id);
        log.updatedAt = Date.now();
        saveState(true);
        render();
      });
      if (primarySc) {
        const b1 = document.createElement("button");
        b1.type = "button"; b1.className = "task-link";
        b1.textContent = dict.openAction(resolveShortcutTitle(primarySc));
        b1.addEventListener("click", () => launchShortcut(primarySc));
        item.querySelector(".task-actions").appendChild(b1);
      }
      woList.appendChild(item);
    });

    // ==================== RENDER GARDEN TAB ====================
    renderGardenTab(liveDays, bestDays, prog);

    // ==================== RENDER QUOTES TAB ====================
    renderQuotesTab();
  }

  function renderGardenTab(liveDays, bestDays, prog) {
    const dict = t();
    const skin = state.theme.themeStyle || "NATURE";
    const startMs = getEffectiveStartMillis();
    const startStr = formatDateTimeExact(startMs);

    drawGardenCanvas(liveDays, Math.min(8, prog.idx));
    document.getElementById("gardenStageBadge").textContent = prog.label;
    document.getElementById("gardenRealmPill").textContent = `${dict.gardenTabNames[skin]} · ${prog.label}`;
    document.getElementById("gardenStartDateLabel").textContent = dict.startFrom(startStr);
    document.getElementById("lblClkDays").textContent = dict.clkLabels[0];
    document.getElementById("lblClkHours").textContent = dict.clkLabels[1];
    document.getElementById("lblClkMins").textContent = dict.clkLabels[2];
    document.getElementById("lblClkSecs").textContent = dict.clkLabels[3];
    updateLiveClock();

    document.getElementById("gardenNextGoalLabel").textContent = prog.isMax
      ? dict.maxGoal(prog.baseName, prog.tier, prog.remDays)
      : dict.nextGoal(prog.nextName, prog.remDays);
    document.getElementById("gardenNextPct").textContent = `${prog.pct}%`;
    document.getElementById("gardenNextBar").style.width = `${prog.pct}%`;

    document.getElementById("lblCalmBtn").textContent = dict.calmBtn;
    document.getElementById("lblEditStartBtn").textContent = dict.editStartBtn;
    document.getElementById("lblBulkImportBtn").textContent = dict.bulkImportBtn;
    document.getElementById("lblResetBtn").textContent = dict.resetBtn;
    document.getElementById("shield24hTitle").textContent = dict.shieldTitle;
    document.getElementById("shield24hDesc").textContent = dict.shieldDesc;
    document.getElementById("recoveryTitle").textContent = dict.recoveryTitle;
    document.getElementById("recoverySub").textContent = dict.recoverySub;
    document.getElementById("lblRq1").textContent = dict.rqSteps[0];
    document.getElementById("lblRq2").textContent = dict.rqSteps[1];
    document.getElementById("lblRq3").textContent = dict.rqSteps[2];
    document.getElementById("btnDismissRecovery").textContent = dict.dismissBtn;

    // 24h Shield & Recovery Quest
    const hist = state.garden.streaksHistory || [];
    const latestEnd = hist.length > 0 ? Math.max(...hist.map(x => Number(x.e) || 0)) : 0;
    const within24h = latestEnd > 0 && (Date.now() - latestEnd) < 86400000 && liveDays < 1;
    document.getElementById("shield24hBanner").classList.toggle("hidden", !within24h);

    const rq = state.garden.recoveryQuest;
    document.getElementById("recoveryQuestCard").classList.toggle("hidden", !rq.isActive);
    document.getElementById("rqStep1").checked = !!rq.step1BodyDone;
    document.getElementById("rqStep2").checked = !!rq.step2EnvDone;
    document.getElementById("rqStep3").checked = !!rq.step3EnergyDone;

    // Metrics
    document.getElementById("lblClean30").textContent = dict.clean30;
    document.getElementById("valClean30").textContent = `${state.streak.cleanRate30Percent}%`;
    document.getElementById("subClean30").textContent = dict.clean30Sub(state.streak.cleanDays30, state.streak.totalDays30);
    document.getElementById("lblCleanAll").textContent = dict.cleanAll;
    document.getElementById("valCleanAll").textContent = `${state.streak.cleanRateAllPercent}%`;
    document.getElementById("subCleanAll").textContent = dict.sinceDate(state.streak.startDate);
    document.getElementById("lblBestStreak").textContent = dict.bestStreak;
    document.getElementById("valBestStreak").textContent = dict.daysUnit(bestDays);
    document.getElementById("subTotalRecords").textContent = dict.recordsCount(hist.length);
    document.getElementById("lblGoodSleepStreak").textContent = dict.goodSleepStreak;
    document.getElementById("valGoodSleepStreak").textContent = dict.nightsUnit(state.garden.goodSleepStreak);
    document.getElementById("subTotalGoodSleeps").textContent = dict.totalGoodSleeps(state.garden.totalGoodSleeps);

    // Milestones / Cultivation Track
    const isCult = skin === "CULTIVATION";
    document.getElementById("gardenMilestonesTitle").textContent = isCult ? dict.cultivationTitle : dict.milestonesTitle;
    document.getElementById("gardenMilestonesSub").textContent = dict.milestonesSub;
    document.getElementById("cultivationTrackToggle").classList.toggle("hidden", !isCult);
    document.getElementById("btnTrackMartial").textContent = dict.trackMartial;
    document.getElementById("btnTrackImmortal").textContent = dict.trackImmortal;
    document.getElementById("btnTrackMartial").classList.toggle("active", state.garden.cultivationTrackMode === "MARTIAL_HEART");
    document.getElementById("btnTrackImmortal").classList.toggle("active", state.garden.cultivationTrackMode === "IMMORTAL_DAO");

    const mGrid = document.getElementById("gardenMilestonesGrid");
    mGrid.innerHTML = "";
    prog.names.forEach((name, i) => {
      const req = prog.cuts[i];
      const unlocked = liveDays >= req;
      const isCur = i === prog.idx;
      const el = document.createElement("div");
      el.className = `m-badge${unlocked ? " unlocked" : ""}${isCur ? " current" : ""}`;
      el.innerHTML = `<span class="m-badge-title">${unlocked ? "✓ " : ""}${name}</span><span class="m-badge-days">${req === 365 ? "365+" : req} ${dict.clkLabels[0]}</span>`;
      mGrid.appendChild(el);
    });

    // Streak History (2023+)
    document.getElementById("streakHistoryTitle").textContent = dict.streakHistTitle;
    document.getElementById("streakHistorySub").textContent = dict.streakHistSub;
    document.getElementById("streakSearchInput").placeholder = dict.searchNotesPh;

    const years = Array.from(new Set(hist.map(x => new Date(Number(x.e) || 0).getFullYear()).filter(y => y >= 2020))).sort((a, b) => b - a);
    const yrSel = document.getElementById("streakYearFilter");
    const prevYr = streakYearFilter;
    yrSel.innerHTML = `<option value="ALL">${dict.allYears} (${hist.length})</option>` + years.map(y => `<option value="${y}">${y}</option>`).join("");
    yrSel.value = years.includes(Number(prevYr)) ? prevYr : "ALL";

    const filteredHist = hist.filter(item => {
      const endMs = Number(item.e) || 0;
      if (yrSel.value !== "ALL" && String(new Date(endMs).getFullYear()) !== yrSel.value) return false;
      if (streakSearchQuery && !(item.n || "").toLowerCase().includes(streakSearchQuery.toLowerCase())) return false;
      return true;
    }).sort((a, b) => (Number(b.e) || 0) - (Number(a.e) || 0));

    const hList = document.getElementById("streakHistoryList");
    if (filteredHist.length === 0) {
      hList.innerHTML = `<p class="muted" style="padding:10px 4px">${dict.noHistory}</p>`;
    } else {
      hList.innerHTML = filteredHist.slice(0, 120).map(item => {
        const sMs = Number(item.s) || 0;
        const eMs = Number(item.e) || 0;
        const diffMs = Math.max(0, eMs - sMs);
        const durDays = Math.floor(diffMs / 86400000);
        const durHrs = Math.floor((diffMs % 86400000) / 3600000);
        const durMins = Math.floor((diffMs % 3600000) / 60000);
        const minStr = durMins > 0 ? ` ${durMins}${dict.clkLabels[2]}` : "";
        const durStr = durDays > 0
          ? `${durDays} ${dict.clkLabels[0]} ${durHrs}${dict.clkLabels[1]}${minStr}`
          : (durHrs > 0 ? `${durHrs} ${dict.clkLabels[1]}${minStr}` : `${durMins} ${dict.clkLabels[2]}`);
        return `<div class="sh-row"><div><div class="sh-dates">${formatDateTimeExact(sMs)} → ${formatDateTimeExact(eMs)}</div>${item.n ? `<div class="sh-note">${item.n.replace(/</g, "&lt;")}</div>` : ""}</div><strong class="sh-dur">${durStr}</strong></div>`;
      }).join("");
    }
  }

  function renderQuotesTab() {
    const dict = t();
    const qLang = resolveQuoteLang();
    const appLangCode = (uiPrefs.lang || "vi").toUpperCase();

    document.getElementById("quotesLibTitle").textContent = dict.quotesLibTitle;
    document.getElementById("quotesLibSub").textContent = dict.quotesLibSub;
    document.getElementById("lblShowQuoteTrans").textContent = dict.showTrans;
    document.getElementById("chkShowQuoteTrans").checked = !!state.quotes.showTranslation;
    document.getElementById("quoteSearchInput").placeholder = dict.searchQuotesPh;
    document.getElementById("qTopicAll").textContent = dict.topics.ALL;
    document.getElementById("qTopicFav").textContent = dict.topics.FAV;
    document.getElementById("qTopicSelf").textContent = dict.topics.SELF_MASTERY;
    document.getElementById("qTopicMind").textContent = dict.topics.MIND_CULTIVATION;
    document.getElementById("qTopicVirtue").textContent = dict.topics.DESTINY_VIRTUE;

    // Populate 14 sources dropdown once per language
    const srcSel = document.getElementById("quoteSourceFilter");
    const uniqueSources = [];
    const seen = new Set();
    QUOTES.forEach(q => {
      if (q.source && !seen.has(q.source)) {
        seen.add(q.source);
        const label = quoteSourceFor(q, appLangCode).split("•")[0].split("·")[0].trim();
        uniqueSources.push([q.source, label]);
      }
    });
    srcSel.innerHTML = `<option value="ALL">${dict.allSources}</option>` + uniqueSources.map(([k, lbl]) => `<option value="${k}">${lbl}</option>`).join("");
    srcSel.value = seen.has(quoteSourceFilter) ? quoteSourceFilter : "ALL";

    const qLower = quoteSearchQuery.trim().toLowerCase();
    const filtered = QUOTES.filter(q => {
      if (quoteTopicFilter === "FAV" && !state.quotes.favoriteIds.includes(q.id)) return false;
      if (quoteTopicFilter !== "ALL" && quoteTopicFilter !== "FAV" && q.topic !== quoteTopicFilter) return false;
      if (srcSel.value !== "ALL" && q.source !== srcSel.value) return false;
      if (qLower) {
        const hay = `${q.textVi} ${q.sourceVi} ${q.textEn} ${q.sourceEn} ${q.textZh} ${q.sourceZh}`.toLowerCase();
        if (!hay.includes(qLower)) return false;
      }
      return true;
    });

    document.getElementById("quotesCountLine").textContent = dict.quotesCount(filtered.length, state.quotes.favoriteIds.length);
    const grid = document.getElementById("quotesGrid");
    grid.innerHTML = "";
    filtered.forEach(q => {
      const isFav = state.quotes.favoriteIds.includes(q.id);
      const showTrans = state.quotes.showTranslation && qLang !== appLangCode;
      const card = document.createElement("div");
      card.className = "quote-card";
      card.innerHTML = `
        <div>
          <div class="quote-card-text">“${quoteTextFor(q, qLang)}”</div>
          ${showTrans ? `<div class="quote-card-trans">${quoteTextFor(q, appLangCode)}</div>` : ""}
        </div>
        <div class="quote-card-foot">
          <span class="quote-card-src">— ${quoteSourceFor(q, qLang)}</span>
          <div style="display:flex;gap:4px">
            <button type="button" class="btn-icon-sm" data-act="copy" title="Copy">⧉</button>
            <button type="button" class="btn-icon-sm${isFav ? " fav-on" : ""}" data-act="fav">${isFav ? "♥" : "♡"}</button>
          </div>
        </div>
      `;
      card.querySelector('[data-act="fav"]').addEventListener("click", () => toggleFavoriteQuote(q.id));
      card.querySelector('[data-act="copy"]').addEventListener("click", () => {
        if (navigator.clipboard) navigator.clipboard.writeText(`“${quoteTextFor(q, qLang)}” — ${quoteSourceFor(q, qLang)}`);
        showToast(dict.copiedQuote);
      });
      grid.appendChild(card);
    });
  }

  // ==================== Calm Mode 4-7-8 ====================
  function startCalmBreathing() {
    const dict = t();
    document.getElementById("calmModalTitle").textContent = dict.calmTitle;
    document.getElementById("calmGuideText").textContent = dict.calmGuide;
    const phases = [
      { cls: "inhale", label: dict.calmPhases[0], secs: 4 },
      { cls: "hold", label: dict.calmPhases[1], secs: 7 },
      { cls: "exhale", label: dict.calmPhases[2], secs: 8 }
    ];
    let pIdx = 0;
    let rem = phases[0].secs;
    const tick = () => {
      const p = phases[pIdx];
      const ring = document.getElementById("calmRing");
      ring.className = `calm-ring ${p.cls}`;
      document.getElementById("calmPhaseText").textContent = p.label;
      document.getElementById("calmCountdown").textContent = String(rem);
      rem--;
      if (rem <= 0) {
        pIdx = (pIdx + 1) % phases.length;
        rem = phases[pIdx].secs;
      }
    };
    clearInterval(calmTimer);
    tick();
    calmTimer = setInterval(tick, 1000);
    document.getElementById("calmModal").showModal();
  }

  // ==================== Manage & Edit Shortcuts ====================
  function renderManageList() {
    const dict = t();
    const activeArea = uiPrefs.area === "WORKOUT" ? "WORKOUT" : "ENGLISH";
    const areaItems = shortcuts.filter(s => s.category === activeArea);
    const list = document.getElementById("manageShortcutsList");
    list.innerHTML = "";
    areaItems.forEach((sc, idx) => {
      const row = document.createElement("div");
      row.className = "manage-row";
      const meta = sc.type === "LOCAL_PDF" ? (sc.pdfName ? `PDF • ${sc.pdfName}` : dict.pdfNotChosen) : (sc.url || "").replace(/^https?:\/\//, "");
      row.innerHTML = `<div class="manage-info"><div class="manage-name">${resolveShortcutTitle(sc)}</div><div class="manage-meta">${meta}</div></div><div class="manage-btns">${idx > 0 ? `<button type="button" class="btn-ghost" data-act="up">↑</button>` : ""}${idx < areaItems.length - 1 ? `<button type="button" class="btn-ghost" data-act="down">↓</button>` : ""}<button type="button" class="btn-ghost" data-act="edit">✏</button><button type="button" class="btn-ghost btn-del" data-act="del">🗑</button></div>`;
      row.querySelectorAll("button").forEach(btn => {
        btn.addEventListener("click", async () => {
          const act = btn.dataset.act;
          if (act === "up" || act === "down") {
            const other = areaItems[act === "up" ? idx - 1 : idx + 1];
            const i1 = shortcuts.findIndex(x => x.id === sc.id);
            const i2 = shortcuts.findIndex(x => x.id === other.id);
            [shortcuts[i1], shortcuts[i2]] = [shortcuts[i2], shortcuts[i1]];
            saveShortcuts(); renderManageList(); render();
          } else if (act === "edit") {
            document.getElementById("manageShortcutsModal").close();
            openShortcutEditor(sc);
          } else if (act === "del") {
            shortcuts = shortcuts.filter(x => x.id !== sc.id);
            await deletePdfBlob(sc.id);
            saveShortcuts(); renderManageList(); render();
          }
        });
      });
      list.appendChild(row);
    });
  }

  function updateEditorTypeVisibility() {
    const type = document.getElementById("editorTypeSelect").value;
    document.getElementById("editorUrlField").classList.toggle("hidden", type !== "CHROME_URL");
    document.getElementById("editorPdfField").classList.toggle("hidden", type !== "LOCAL_PDF");
  }

  function openShortcutEditor(sc) {
    const dict = t();
    editingShortcutId = sc ? sc.id : null;
    pendingEditorPdfFile = null;
    document.getElementById("editorModalTitle").textContent = sc ? dict.editorEditTitle : dict.editorAddTitle;
    document.getElementById("editorTitleInput").value = sc ? resolveShortcutTitle(sc) : "";
    document.getElementById("editorTypeSelect").value = sc ? sc.type : "CHROME_URL";
    document.getElementById("editorUrlInput").value = sc ? (sc.url || "") : "";
    document.getElementById("editorPdfStatus").textContent = (sc && sc.pdfName) ? sc.pdfName : dict.pdfNotChosen;
    updateEditorTypeVisibility();
    document.getElementById("shortcutEditorModal").showModal();
  }

  // ==================== 2-Way Gist Merge & Sync (Full Shifts + Roadmap + Logs + Garden + Quotes) ====================
  function mergeRemoteIntoLocal(remote) {
    if (!remote || typeof remote !== "object") return;
    if (remote.shifts && typeof remote.shifts === "object") {
      const rShiftTs = Number(remote.shifts.updatedAt) || Number(remote.updatedAt) || 0;
      const lShiftTs = Number(state.shifts.updatedAt) || 0;
      if (lShiftTs === 0 || rShiftTs >= lShiftTs) {
        state.shifts = {
          ...state.shifts,
          ...remote.shifts,
          updatedAt: rShiftTs,
          calendarOverrides: { ...(state.shifts.calendarOverrides || {}), ...(remote.shifts.calendarOverrides || {}) }
        };
      }
    }
    if (remote.roadmap && (remote.roadmap.updatedAt || 0) >= (state.roadmap.updatedAt || 0)) {
      state.roadmap = {
        currentStage: remote.roadmap.currentStage || 1,
        dayTypeOverride: remote.roadmap.dayTypeOverride || null,
        checkedMilestones: Array.isArray(remote.roadmap.checkedMilestones) ? remote.roadmap.checkedMilestones : [],
        updatedAt: remote.roadmap.updatedAt || Date.now()
      };
    }
    if (remote.dailyLogs && typeof remote.dailyLogs === "object") {
      for (const [dateIso, rLog] of Object.entries(remote.dailyLogs)) {
        const lLog = state.dailyLogs[dateIso];
        if (!lLog || (rLog.updatedAt || 0) >= (lLog.updatedAt || 0)) {
          state.dailyLogs[dateIso] = {
            englishDoneIds: Array.isArray(rLog.englishDoneIds) ? rLog.englishDoneIds : [],
            workoutDoneIds: Array.isArray(rLog.workoutDoneIds) ? rLog.workoutDoneIds : [],
            sleepMinutes: Math.max(lLog?.sleepMinutes || 0, rLog.sleepMinutes || 0),
            sleepStatus: (rLog.sleepMinutes || 0) >= (lLog?.sleepMinutes || 0) ? (rLog.sleepStatus || "NONE") : (lLog?.sleepStatus || "NONE"),
            updatedAt: Math.max(lLog?.updatedAt || 0, rLog.updatedAt || 0)
          };
        } else if ((rLog.sleepMinutes || 0) > (lLog.sleepMinutes || 0)) {
          lLog.sleepMinutes = rLog.sleepMinutes;
          lLog.sleepStatus = rLog.sleepStatus || lLog.sleepStatus;
        }
      }
    }
    // Merge Streak & Garden (strict > when local has a timestamp so fresh PC imports are never overwritten)
    const remoteGardenTs = Math.max(Number(remote.garden?.updatedAt) || 0, Number(remote.streak?.updatedAt) || 0);
    const localGardenTs = Math.max(Number(state.garden.updatedAt) || 0, Number(state.streak.updatedAt) || 0);
    const remoteGardenWins = localGardenTs === 0 ? remoteGardenTs >= 0 : remoteGardenTs > localGardenTs;
    if (remote.streak && remoteGardenWins) {
      state.streak = { ...state.streak, ...remote.streak };
    }
    if (remote.garden && typeof remote.garden === "object") {
      // Deduplicate & union streaksHistory so no milestone is ever lost
      const byKey = new Map();
      [...(state.garden.streaksHistory || []), ...(Array.isArray(remote.garden.streaksHistory) ? remote.garden.streaksHistory : [])].forEach(it => {
        if (it && it.s && it.e) byKey.set(`${it.s}_${it.e}`, it);
      });
      const mergedHist = Array.from(byKey.values()).sort((a, b) => (b.e || 0) - (a.e || 0));
      if (remoteGardenWins) {
        state.garden = {
          ...state.garden,
          ...remote.garden,
          recoveryQuest: { ...state.garden.recoveryQuest, ...(remote.garden.recoveryQuest || {}) },
          streaksHistory: mergedHist
        };
      } else {
        state.garden.streaksHistory = mergedHist;
        state.garden.goodSleepStreak = Math.max(state.garden.goodSleepStreak, Number(remote.garden.goodSleepStreak) || 0);
        state.garden.totalGoodSleeps = Math.max(state.garden.totalGoodSleeps, Number(remote.garden.totalGoodSleeps) || 0);
        state.garden.hasGoodK3Sleep = state.garden.hasGoodK3Sleep || !!remote.garden.hasGoodK3Sleep;
      }
    }
    // Merge Quotes state
    if (remote.quotes && (Number(remote.quotes.updatedAt) || 0) >= (Number(state.quotes.updatedAt) || 0)) {
      state.quotes = {
        languageMode: ["FOLLOW_APP", "VI", "EN", "ZH"].includes(remote.quotes.languageMode) ? remote.quotes.languageMode : state.quotes.languageMode,
        showTranslation: remote.quotes.showTranslation !== false,
        favoriteIds: Array.isArray(remote.quotes.favoriteIds) ? remote.quotes.favoriteIds : state.quotes.favoriteIds,
        updatedAt: Number(remote.quotes.updatedAt) || Date.now()
      };
    }
    // Merge Theme state (2-way sync with Android Quad-Skin + Light/Dark/System + AutoDarkK3)
    if (remote.theme && typeof remote.theme === "object") {
      const rThemeTs = Number(remote.theme.updatedAt) || 0;
      const lThemeTs = Number(state.theme.updatedAt) || 0;
      if (lThemeTs === 0 || rThemeTs > lThemeTs) {
        state.theme = {
          themeStyle: normalizeSkin(remote.theme.themeStyle || state.theme.themeStyle),
          natureThemeMode: normalizeMode(remote.theme.natureThemeMode, state.theme.natureThemeMode),
          warriorThemeMode: normalizeMode(remote.theme.warriorThemeMode, state.theme.warriorThemeMode),
          cultivationThemeMode: normalizeMode(remote.theme.cultivationThemeMode, state.theme.cultivationThemeMode),
          fireThemeMode: normalizeMode(remote.theme.fireThemeMode, state.theme.fireThemeMode),
          autoDarkOnK3OrSleep: !!remote.theme.autoDarkOnK3OrSleep,
          updatedAt: rThemeTs || Date.now()
        };
        state.garden.themeStyle = state.theme.themeStyle;
      }
    }
    healFutureStreakStart(false);
    saveState(false);
  }

  async function syncWithGist(silent = false) {
    if (isSyncInFlight) return;
    const dict = t();
    const token = (gistConfig.token || "").trim();
    if (!token) {
      if (!silent) openSyncModal();
      return;
    }
    isSyncInFlight = true;
    document.getElementById("btnSyncNow").textContent = dict.syncingBtn;
    const headers = {
      Authorization: `Bearer ${token}`,
      Accept: "application/vnd.github+json",
      "Content-Type": "application/json"
    };
    const msgEl = document.getElementById("syncModalMsg");
    if (!silent) { msgEl.className = "sync-msg"; msgEl.textContent = dict.syncing; }

    try {
      let gistId = (gistConfig.gistId || "").trim();
      if (gistId) {
        const getResp = await fetch(`https://api.github.com/gists/${gistId}`, { headers });
        if (!getResp.ok) throw new Error(`HTTP ${getResp.status}`);
        const gistData = await getResp.json();
        const fileContent = gistData.files && gistData.files[SYNC_FILE] && gistData.files[SYNC_FILE].content;
        if (fileContent) mergeRemoteIntoLocal(JSON.parse(fileContent));
        const patchResp = await fetch(`https://api.github.com/gists/${gistId}`, {
          method: "PATCH",
          headers,
          body: JSON.stringify({ files: { [SYNC_FILE]: { content: JSON.stringify(state) } } })
        });
        if (!patchResp.ok) throw new Error(`HTTP ${patchResp.status}`);
      } else {
        const postResp = await fetch("https://api.github.com/gists", {
          method: "POST",
          headers,
          body: JSON.stringify({
            description: "Healthy — Private Sync State (Android & PC)",
            public: false,
            files: { [SYNC_FILE]: { content: JSON.stringify(state) } }
          })
        });
        if (!postResp.ok) throw new Error(`HTTP ${postResp.status}`);
        gistId = (await postResp.json()).id;
      }

      gistConfig.gistId = gistId;
      gistConfig.lastSyncMillis = Date.now();
      localStorage.setItem(STORAGE_GIST, JSON.stringify(gistConfig));
      document.getElementById("gistIdInput").value = gistId;
      if (!silent) {
        msgEl.textContent = dict.syncOk(gistId);
        showToast(dict.syncToast);
      }
    } catch (err) {
      if (!silent) {
        msgEl.className = "sync-msg error";
        msgEl.textContent = `${dict.syncErr}: ${err.message || ""}`;
        showToast(`${dict.syncErr}: ${err.message || ""}`);
      }
    } finally {
      isSyncInFlight = false;
      render();
    }
  }

  function openSyncModal() {
    document.getElementById("gistTokenInput").value = gistConfig.token || "";
    document.getElementById("gistIdInput").value = gistConfig.gistId || "";
    document.getElementById("chkAutoSync").checked = !!gistConfig.autoSync;
    document.getElementById("chkAutoDarkK3").checked = !!state.theme.autoDarkOnK3OrSleep;
    document.getElementById("syncModalMsg").textContent = "";
    document.getElementById("syncModal").showModal();
  }

  // ==================== Event Bindings ====================
  document.getElementById("langSelect").addEventListener("change", e => { uiPrefs.lang = e.target.value; saveUi(); render(); });
  document.getElementById("btnCycleSkin").addEventListener("click", () => {
    const order = ["NATURE", "WARRIOR", "CULTIVATION", "FIRE"];
    const nextSkin = order[(order.indexOf(state.theme.themeStyle) + 1) % order.length];
    state.theme.themeStyle = nextSkin;
    state.garden.themeStyle = nextSkin;
    state.theme.updatedAt = Date.now();
    saveState(true);
    render();
  });
  document.getElementById("btnToggleMode").addEventListener("click", () => {
    const skin = state.theme.themeStyle || "NATURE";
    const order = ["LIGHT", "DARK", "SYSTEM"];
    const cur = getSkinMode(skin);
    const nextMode = order[(order.indexOf(cur) + 1) % order.length];
    setSkinMode(skin, nextMode);
    state.theme.updatedAt = Date.now();
    saveState(true);
    render();
  });
  document.getElementById("chkAutoDarkK3").addEventListener("change", e => {
    state.theme.autoDarkOnK3OrSleep = e.target.checked;
    state.theme.updatedAt = Date.now();
    saveState(true);
    render();
  });
  if (prefersDarkMedia && typeof prefersDarkMedia.addEventListener === "function") {
    prefersDarkMedia.addEventListener("change", () => {
      if (getSkinMode(state.theme.themeStyle || "NATURE") === "SYSTEM") {
        render();
      }
    });
  }

  document.getElementById("todayShiftSelect").addEventListener("change", e => {
    const today = localDateIso();
    state.shifts.todayDate = today;
    state.shifts.todayShift = e.target.value;
    state.shifts.calendarOverrides[today] = e.target.value;
    state.shifts.updatedAt = Date.now();
    saveState(true); render();
  });
  document.getElementById("tomorrowShiftSelect").addEventListener("change", e => {
    const tmr = new Date(); tmr.setDate(tmr.getDate() + 1);
    state.shifts.tomorrowShift = e.target.value;
    state.shifts.calendarOverrides[localDateIso(tmr)] = e.target.value;
    state.shifts.updatedAt = Date.now();
    saveState(true); render();
  });

  function openGeminiPromptsModal() {
    const dict = t();
    const stage = Math.min(3, Math.max(1, state.roadmap.currentStage || 1));
    const idx = stage - 1;
    document.getElementById("geminiModalTitle").textContent = dict.geminiTitle(stage);
    document.getElementById("geminiModalSub").textContent = dict.geminiSub;
    document.getElementById("btnCloseGeminiModal").textContent = dict.closeBtn;
    const items = [
      [dict.geminiPrompts.titles[0], dict.geminiPrompts.writing[idx]],
      [dict.geminiPrompts.titles[1], dict.geminiPrompts.speaking[idx]],
      [dict.geminiPrompts.titles[2], dict.geminiPrompts.trap]
    ];
    const list = document.getElementById("geminiPromptsList");
    list.innerHTML = "";
    items.forEach(([pTitle, pBody]) => {
      const card = document.createElement("div");
      card.className = "prompt-card";
      card.innerHTML = `<div class="prompt-card-title">${pTitle}</div><div class="prompt-card-body"></div><div class="task-actions"><button type="button" class="btn-outline-sm" data-act="copy">${dict.geminiCopyOnly}</button><button type="button" class="task-link" data-act="open">${dict.geminiCopyOpen}</button></div>`;
      card.querySelector(".prompt-card-body").textContent = pBody;
      card.querySelector('[data-act="copy"]').addEventListener("click", () => {
        if (navigator.clipboard) navigator.clipboard.writeText(pBody);
        showToast(dict.geminiCopied);
      });
      card.querySelector('[data-act="open"]').addEventListener("click", () => {
        if (navigator.clipboard) navigator.clipboard.writeText(pBody);
        showToast(dict.geminiCopied);
        document.getElementById("geminiPromptsModal").close();
        const gemSc = shortcuts.find(s => s.id === "eng-gemini");
        if (gemSc) launchShortcut(gemSc);
        else window.open("https://gemini.google.com", "_blank", "noopener");
      });
      list.appendChild(card);
    });
    document.getElementById("geminiPromptsModal").showModal();
  }
  document.getElementById("btnOpenGeminiPrompts").addEventListener("click", openGeminiPromptsModal);
  document.getElementById("btnCloseGeminiModal").addEventListener("click", () => document.getElementById("geminiPromptsModal").close());

  function switchTab(area) { uiPrefs.area = area; saveUi(); render(); }
  document.getElementById("tabEnglish").addEventListener("click", () => switchTab("ENGLISH"));
  document.getElementById("tabWorkout").addEventListener("click", () => switchTab("WORKOUT"));
  document.getElementById("tabGarden").addEventListener("click", () => switchTab("GARDEN"));
  document.getElementById("tabQuotes").addEventListener("click", () => switchTab("QUOTES"));
  document.getElementById("btnOpenQuotesTab").addEventListener("click", () => switchTab("QUOTES"));
  document.getElementById("statCardStreak").addEventListener("click", () => switchTab("GARDEN"));
  document.getElementById("statCardEnglish").addEventListener("click", () => switchTab("ENGLISH"));
  document.getElementById("statCardWorkout").addEventListener("click", () => switchTab("WORKOUT"));

  // Daily Quote controls
  document.querySelectorAll("#quoteLangPills .q-pill").forEach(btn => {
    btn.addEventListener("click", () => {
      state.quotes.languageMode = btn.dataset.qlang;
      state.quotes.updatedAt = Date.now();
      saveState(true); render();
    });
  });
  document.getElementById("btnToggleQuoteFav").addEventListener("click", () => {
    if (activeQuote) toggleFavoriteQuote(activeQuote.id);
  });
  document.getElementById("btnRandomQuote").addEventListener("click", () => {
    if (QUOTES.length > 1) {
      let next = activeQuote;
      while (next === activeQuote) next = QUOTES[Math.floor(Math.random() * QUOTES.length)];
      activeQuote = next;
      render();
    }
  });

  // Quotes Library filters
  document.getElementById("chkShowQuoteTrans").addEventListener("change", e => {
    state.quotes.showTranslation = e.target.checked;
    state.quotes.updatedAt = Date.now();
    saveState(true); render();
  });
  document.getElementById("quoteSearchInput").addEventListener("input", e => { quoteSearchQuery = e.target.value; renderQuotesTab(); });
  document.getElementById("quoteSourceFilter").addEventListener("change", e => { quoteSourceFilter = e.target.value; renderQuotesTab(); });
  document.querySelectorAll("#quoteTopicPills .q-pill").forEach(btn => {
    btn.addEventListener("click", () => {
      quoteTopicFilter = btn.dataset.qtopic;
      document.querySelectorAll("#quoteTopicPills .q-pill").forEach(b => b.classList.toggle("active", b === btn));
      renderQuotesTab();
    });
  });

  // Roadmap controls
  document.getElementById("roadmapHeaderToggle").addEventListener("click", () => { uiPrefs.roadmapCollapsed = !uiPrefs.roadmapCollapsed; saveUi(); render(); });
  document.querySelectorAll(".stage-pill").forEach(btn => {
    btn.addEventListener("click", () => {
      state.roadmap.currentStage = Number(btn.dataset.stage);
      state.roadmap.updatedAt = Date.now();
      saveState(true); render();
    });
  });
  document.getElementById("btnSwapDayAB").addEventListener("click", () => {
    const cur = resolveDayType(localDateIso(), state.roadmap.dayTypeOverride);
    state.roadmap.dayTypeOverride = cur === "A" ? "B" : "A";
    state.roadmap.updatedAt = Date.now();
    saveState(true); render();
  });

  // Garden controls
  document.getElementById("btnOpenCalmMode").addEventListener("click", startCalmBreathing);
  document.getElementById("btnCloseCalmModal").addEventListener("click", () => { clearInterval(calmTimer); document.getElementById("calmModal").close(); });
  document.getElementById("calmModal").addEventListener("close", () => clearInterval(calmTimer));

  document.getElementById("btnResetStreak").addEventListener("click", () => {
    const dict = t();
    document.getElementById("resetModalTitle").textContent = dict.resetTitle;
    document.getElementById("resetModalDesc").textContent = dict.resetDesc;
    document.getElementById("lblResetNote").textContent = dict.resetNoteLabel;
    document.getElementById("btnConfirmReset").textContent = dict.resetConfirm;
    document.getElementById("btnCloseResetModal").textContent = dict.cancelBtn;
    document.getElementById("resetNoteInput").value = "";
    document.getElementById("resetStreakModal").showModal();
  });
  document.getElementById("btnCloseResetModal").addEventListener("click", () => document.getElementById("resetStreakModal").close());
  document.getElementById("resetStreakForm").addEventListener("submit", e => {
    e.preventDefault();
    const now = Date.now();
    const prevStart = getEffectiveStartMillis();
    const note = document.getElementById("resetNoteInput").value.trim();
    if (now > prevStart) {
      state.garden.streaksHistory.unshift({ s: prevStart, e: now, ...(note ? { n: note } : {}) });
    }
    state.streak.currentStartMillis = now;
    state.streak.currentDays = 0;
    state.streak.updatedAt = now;
    state.garden.recoveryQuest = { isActive: true, step1BodyDone: false, step2EnvDone: false, step3EnergyDone: false, triggeredAtMillis: now };
    state.garden.updatedAt = now;
    saveState(true);
    document.getElementById("resetStreakModal").close();
    showToast(t().resetDoneToast);
    render();
  });

  document.getElementById("btnEditStreakStart").addEventListener("click", () => {
    const dict = t();
    document.getElementById("editStartTitle").textContent = dict.editStartTitle;
    document.getElementById("lblEditStartInput").textContent = dict.editStartLabel;
    document.getElementById("btnSaveEditStart").textContent = dict.saveBtn;
    document.getElementById("btnCloseEditStart").textContent = dict.cancelBtn;
    const d = new Date(getEffectiveStartMillis());
    const pad = n => String(n).padStart(2, "0");
    document.getElementById("editStartInput").value = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
    document.getElementById("editStartModal").showModal();
  });
  document.getElementById("btnCloseEditStart").addEventListener("click", () => document.getElementById("editStartModal").close());
  document.getElementById("editStartForm").addEventListener("submit", e => {
    e.preventDefault();
    const val = document.getElementById("editStartInput").value;
    const ms = new Date(val).getTime();
    if (!isNaN(ms) && ms > 0) {
      const now = Date.now();
      state.streak.currentStartMillis = ms;
      state.streak.currentDays = Math.max(0, Math.floor((now - ms) / 86400000));
      state.streak.longestDays = Math.max(state.streak.longestDays, state.streak.currentDays);
      state.streak.updatedAt = now;
      state.garden.updatedAt = now;
      saveState(true);
      document.getElementById("editStartModal").close();
      showToast(t().editStartSaved);
      render();
    }
  });

  [["rqStep1", "step1BodyDone"], ["rqStep2", "step2EnvDone"], ["rqStep3", "step3EnergyDone"]].forEach(([elId, field]) => {
    document.getElementById(elId).addEventListener("change", e => {
      state.garden.recoveryQuest[field] = e.target.checked;
      state.garden.updatedAt = Date.now();
      saveState(true);
      render();
    });
  });
  document.getElementById("btnDismissRecovery").addEventListener("click", () => {
    state.garden.recoveryQuest.isActive = false;
    state.garden.updatedAt = Date.now();
    saveState(true); render();
  });
  document.querySelectorAll("#cultivationTrackToggle .q-pill").forEach(btn => {
    btn.addEventListener("click", () => {
      state.garden.cultivationTrackMode = btn.dataset.ctrack;
      state.garden.updatedAt = Date.now();
      saveState(true); render();
    });
  });
  document.getElementById("streakYearFilter").addEventListener("change", e => { streakYearFilter = e.target.value; render(); });
  document.getElementById("streakSearchInput").addEventListener("input", e => { streakSearchQuery = e.target.value; render(); });

  // Local PDF Picker & Shortcuts Modals
  document.getElementById("hiddenPdfFileInput").addEventListener("change", async e => {
    const file = e.target.files && e.target.files[0];
    if (!file) return;
    if (pendingPdfShortcutId === "__EDITOR__") {
      pendingEditorPdfFile = file;
      document.getElementById("editorPdfStatus").textContent = file.name;
      pendingPdfShortcutId = null;
      return;
    }
    const targetId = pendingPdfShortcutId;
    pendingPdfShortcutId = null;
    const sc = shortcuts.find(s => s.id === targetId);
    if (!sc) return;
    await savePdfBlob(sc.id, file);
    sc.pdfName = file.name;
    saveShortcuts();
    showToast(t().pdfSavedToast(file.name));
    render();
  });
  document.getElementById("btnOpenManageShortcuts").addEventListener("click", () => { renderManageList(); document.getElementById("manageShortcutsModal").showModal(); });
  document.getElementById("btnCloseManageModal").addEventListener("click", () => document.getElementById("manageShortcutsModal").close());
  document.getElementById("btnAddFromManage").addEventListener("click", () => { document.getElementById("manageShortcutsModal").close(); openShortcutEditor(null); });
  document.getElementById("editorTypeSelect").addEventListener("change", updateEditorTypeVisibility);
  document.getElementById("btnCloseEditorModal").addEventListener("click", () => document.getElementById("shortcutEditorModal").close());
  document.getElementById("btnPickEditorPdf").addEventListener("click", () => { pendingPdfShortcutId = "__EDITOR__"; const inp = document.getElementById("hiddenPdfFileInput"); inp.value = ""; inp.click(); });
  document.getElementById("shortcutEditorForm").addEventListener("submit", async e => {
    e.preventDefault();
    const title = document.getElementById("editorTitleInput").value.trim();
    const type = document.getElementById("editorTypeSelect").value;
    const url = document.getElementById("editorUrlInput").value.trim();
    const activeArea = uiPrefs.area === "WORKOUT" ? "WORKOUT" : "ENGLISH";
    let target;
    if (editingShortcutId) {
      target = shortcuts.find(s => s.id === editingShortcutId);
      if (target) { target.title = title; target.type = type; target.url = url; }
    } else {
      target = { id: `${activeArea === "ENGLISH" ? "eng" : "wo"}-${Date.now().toString(36)}`, category: activeArea, title, type, url, pdfName: "" };
      shortcuts.push(target);
    }
    if (target && type === "LOCAL_PDF" && pendingEditorPdfFile) {
      await savePdfBlob(target.id, pendingEditorPdfFile);
      target.pdfName = pendingEditorPdfFile.name;
    }
    saveShortcuts();
    document.getElementById("shortcutEditorModal").close();
    render();
  });

  // Sync Modal
  document.getElementById("btnSyncNow").addEventListener("click", () => syncWithGist(false));
  document.getElementById("btnOpenSyncModal").addEventListener("click", openSyncModal);
  document.getElementById("btnCloseSyncModal").addEventListener("click", () => document.getElementById("syncModal").close());
  document.getElementById("btnSaveAndSync").addEventListener("click", () => {
    gistConfig.token = document.getElementById("gistTokenInput").value.trim();
    gistConfig.gistId = document.getElementById("gistIdInput").value.trim();
    gistConfig.autoSync = document.getElementById("chkAutoSync").checked;
    localStorage.setItem(STORAGE_GIST, JSON.stringify(gistConfig));
    syncWithGist(false);
  });
  document.getElementById("btnExportJson").addEventListener("click", () => {
    const blob = new Blob([JSON.stringify(state, null, 2)], { type: "application/json" });
    const a = document.createElement("a"); a.href = URL.createObjectURL(blob); a.download = SYNC_FILE; a.click();
  });
  document.getElementById("importJsonInput").addEventListener("change", async e => {
    const file = e.target.files[0];
    if (!file) return;
    try {
      mergeRemoteIntoLocal(JSON.parse(await file.text()));
      render();
      showToast(t().jsonImported);
    } catch {
      showToast(t().jsonInvalid);
    }
  });

  // ==================== Bulk Import Parser (100% Compatible with Android IronWillParser) ====================
  function parseIronWillDateTime(raw) {
    const s = (raw || "").trim();
    const nowPlusGrace = Date.now() + 5 * 60000;
    // YYYY-MM-DD HH:mm(:ss) or YYYY/MM/DD HH:mm(:ss) or ISO T
    let m = s.match(/^(\d{4})[-/](\d{1,2})[-/](\d{1,2})(?:[ T](\d{1,2}):(\d{2})(?::(\d{2}))?)?$/);
    if (m) {
      const d = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]), Number(m[4] || 0), Number(m[5] || 0), Number(m[6] || 0), 0);
      return isNaN(d.getTime()) ? null : d.getTime();
    }
    // DD/MM/YYYY or MM/DD/YYYY with smart future-date disambiguation (prevents 01/02/2027 freezing clock as Feb 1!)
    m = s.match(/^(\d{1,2})[-/](\d{1,2})[-/](\d{4})(?:[ T](\d{1,2}):(\d{2})(?::(\d{2}))?)?$/);
    if (m) {
      const p1 = Number(m[1]), p2 = Number(m[2]), yr = Number(m[3]);
      const hr = Number(m[4] || 0), mn = Number(m[5] || 0), sc = Number(m[6] || 0);
      const asDM = (p2 >= 1 && p2 <= 12 && p1 >= 1 && p1 <= 31) ? new Date(yr, p2 - 1, p1, hr, mn, sc, 0).getTime() : NaN;
      const asMD = (p1 >= 1 && p1 <= 12 && p2 >= 1 && p2 <= 31) ? new Date(yr, p1 - 1, p2, hr, mn, sc, 0).getTime() : NaN;
      if (p1 > 12 && !isNaN(asDM)) return asDM;
      if (p2 > 12 && !isNaN(asMD)) return asMD;
      // Both p1 & p2 <= 12: prefer DD/MM unless it falls in the future while MM/DD is in the past/present!
      if (!isNaN(asDM) && asDM > nowPlusGrace && !isNaN(asMD) && asMD <= nowPlusGrace) {
        return asMD;
      }
      if (!isNaN(asDM)) return asDM;
      if (!isNaN(asMD)) return asMD;
    }
    return null;
  }

  function healFutureStreakStart(scheduleSync = true) {
    const now = Date.now();
    const cur = Number(state.streak.currentStartMillis) || 0;
    if (cur <= now + 60000) return false;
    // Detect swapped day/month accidentally pushed into the future (e.g. 2027-02-01 instead of 2027-01-02)
    const d = new Date(cur);
    let healed = 0;
    const mon = d.getMonth() + 1;
    const day = d.getDate();
    if (day >= 1 && day <= 12 && mon >= 1 && mon <= 31) {
      const swapped = new Date(d.getFullYear(), day - 1, mon, d.getHours(), d.getMinutes(), d.getSeconds(), 0).getTime();
      if (!isNaN(swapped) && swapped <= now + 60000) {
        healed = swapped;
      }
    }
    const latestEnd = getLatestHistoryEndMillis();
    if (healed <= 0 || (latestEnd > 0 && latestEnd <= now + 60000 && Math.abs(latestEnd - healed) < 86400000 * 365)) {
      if (latestEnd > 0 && latestEnd <= now + 60000) healed = Math.max(healed, latestEnd);
    }
    if (healed <= 0) healed = now;
    state.streak.currentStartMillis = healed;
    state.streak.updatedAt = now;
    state.garden.updatedAt = now;
    recomputeGardenStatsFromHistory();
    saveState(scheduleSync);
    return true;
  }

  function recomputeGardenStatsFromHistory() {
    const now = Date.now();
    const hist = state.garden.streaksHistory || [];
    const curStart = getEffectiveStartMillis();
    const curDays = Math.max(0, Math.floor((now - curStart) / 86400000));
    const bestHistDays = hist.reduce((mx, x) => Math.max(mx, Math.floor(Math.max(0, (x.e || 0) - (x.s || 0)) / 86400000)), 0);
    state.streak.currentDays = curDays;
    state.streak.longestDays = Math.max(curDays, bestHistDays);

    const resetDates = new Set(hist.map(x => localDateIso(new Date(Number(x.e) || 0))));
    let resets30 = 0;
    for (let i = 0; i < 30; i++) {
      const d = new Date(); d.setDate(d.getDate() - i);
      if (resetDates.has(localDateIso(d))) resets30++;
    }
    const clean30 = Math.max(0, 30 - resets30);
    state.streak.cleanDays30 = clean30;
    state.streak.totalDays30 = 30;
    state.streak.cleanRate30Percent = Math.round((clean30 / 30) * 100);

    const startDateStr = state.streak.startDate || "2023-04-18";
    const jStart = new Date(startDateStr + "T00:00:00");
    const todayDate = new Date(localDateIso() + "T00:00:00");
    const totalAll = Math.max(1, Math.floor((todayDate.getTime() - jStart.getTime()) / 86400000) + 1);
    let resetsAll = 0;
    resetDates.forEach(iso => { if (iso >= startDateStr && iso <= localDateIso()) resetsAll++; });
    state.streak.cleanRateAllPercent = Math.max(0, Math.min(100, Math.round(((totalAll - resetsAll) / totalAll) * 100)));
  }

  const ACTIVE_END_KEYWORDS = new Set([
    "", "now", "present", "current", "ongoing", "active",
    "hiện tại", "hien tai", "đang chạy", "dang chay", "现在", "当前", "进行中", "..."
  ]);

  function runIronWillBulkImport(rawText, syncClockToLatest = true) {
    const cleaned = (rawText || "").replace(/^\uFEFF/, "");
    const lines = cleaned.split(/\r?\n/);
    const existingKeys = new Set((state.garden.streaksHistory || []).map(x => `${x.s}_${x.e}`));
    let added = 0, skipped = 0, invalid = 0;
    let activeStart = null;
    let latestImportedEnd = 0;
    let earliestMs = Infinity;

    for (const rawLine of lines) {
      const line = rawLine.trim();
      if (!line || line.startsWith("#")) continue;
      const arrowIdx = line.includes("->") ? line.indexOf("->") : line.indexOf("→");
      if (arrowIdx >= 0) {
        const arrowLen = line.startsWith("->", arrowIdx) ? 2 : 1;
        const left = line.slice(0, arrowIdx).trim();
        const rightAndNote = line.slice(arrowIdx + arrowLen).trim();
        const pipeIdx = rightAndNote.indexOf("|");
        const right = pipeIdx >= 0 ? rightAndNote.slice(0, pipeIdx).trim() : rightAndNote;
        const note = pipeIdx >= 0 ? rightAndNote.slice(pipeIdx + 1).trim() : "";
        const sMs = parseIronWillDateTime(left);

        if (sMs !== null && ACTIVE_END_KEYWORDS.has(right.toLowerCase())) {
          // Open-ended active line: e.g. "2026-12-31 17:21 ->" or "-> Now" / "-> Hiện tại"
          if (activeStart === null || sMs > activeStart) activeStart = sMs;
          if (sMs < earliestMs) earliestMs = sMs;
          continue;
        }

        const eMs = parseIronWillDateTime(right);
        if (sMs !== null && eMs !== null && eMs >= sMs) {
          if (sMs < earliestMs) earliestMs = sMs;
          if (eMs > latestImportedEnd) latestImportedEnd = eMs;
          const key = `${sMs}_${eMs}`;
          if (existingKeys.has(key)) {
            skipped++;
          } else {
            existingKeys.add(key);
            state.garden.streaksHistory.push(note ? { s: sMs, e: eMs, n: note } : { s: sMs, e: eMs });
            added++;
          }
        } else {
          invalid++;
        }
      } else {
        const pipeIdx = line.indexOf("|");
        const datePart = pipeIdx >= 0 ? line.slice(0, pipeIdx).trim() : line;
        const sMs = parseIronWillDateTime(datePart);
        if (sMs !== null) {
          if (activeStart === null || sMs > activeStart) activeStart = sMs;
          if (sMs < earliestMs) earliestMs = sMs;
        } else {
          invalid++;
        }
      }
    }

    state.garden.streaksHistory.sort((a, b) => (b.e || 0) - (a.e || 0));
    if (earliestMs < Infinity) {
      const candIso = localDateIso(new Date(earliestMs));
      if (!state.streak.startDate || candIso < state.streak.startDate) {
        state.streak.startDate = candIso;
      }
    }

    let snappedStartMs = 0;
    if (syncClockToLatest) {
      const candidateStart = activeStart !== null
        ? activeStart
        : (latestImportedEnd > 0 ? latestImportedEnd : getLatestHistoryEndMillis());
      if (candidateStart > 0) {
        state.streak.currentStartMillis = candidateStart;
        snappedStartMs = candidateStart;
      }
    }

    const now = Date.now();
    state.streak.updatedAt = now;
    state.garden.updatedAt = now;
    recomputeGardenStatsFromHistory();
    saveState(false);
    return { added, skipped, invalid, snappedStartMs };
  }

  document.getElementById("btnOpenBulkImport").addEventListener("click", () => {
    const dict = t();
    document.getElementById("bulkModalTitle").textContent = dict.bulkTitle;
    document.getElementById("bulkModalDesc").textContent = dict.bulkDesc;
    const pickLbl = document.getElementById("lblPickBulkFile");
    pickLbl.childNodes[0].textContent = dict.bulkPickFile + " ";
    document.getElementById("lblBulkTextarea").textContent = dict.bulkTextareaLabel;
    document.getElementById("lblBulkSyncClock").textContent = dict.bulkSyncClockLabel;
    document.getElementById("chkBulkSyncClock").checked = true;
    document.getElementById("btnRunBulkImport").textContent = dict.bulkRunBtn;
    document.getElementById("btnCloseBulkModal").textContent = dict.closeBtn;
    document.getElementById("bulkFileName").textContent = "—";
    document.getElementById("bulkResultMsg").textContent = "";
    document.getElementById("bulkResultMsg").className = "sync-msg";
    document.getElementById("bulkTextarea").value = "";
    document.getElementById("bulkImportModal").showModal();
  });
  document.getElementById("btnCloseBulkModal").addEventListener("click", () => document.getElementById("bulkImportModal").close());
  document.getElementById("bulkFileInput").addEventListener("change", async e => {
    const f = e.target.files && e.target.files[0];
    if (!f) return;
    document.getElementById("bulkFileName").textContent = f.name;
    document.getElementById("bulkTextarea").value = await f.text();
  });
  document.getElementById("bulkImportForm").addEventListener("submit", async e => {
    e.preventDefault();
    const dict = t();
    const text = document.getElementById("bulkTextarea").value;
    const msgEl = document.getElementById("bulkResultMsg");
    if (!text.trim()) {
      msgEl.className = "sync-msg error";
      msgEl.textContent = dict.bulkEmpty;
      return;
    }
    const syncClock = document.getElementById("chkBulkSyncClock").checked;
    const res = runIronWillBulkImport(text, syncClock);
    const startLabel = res.snappedStartMs > 0
      ? formatDateTimeExact(res.snappedStartMs)
      : "";
    const summary = dict.bulkSummary(res.added, res.skipped, res.invalid, startLabel);
    msgEl.className = "sync-msg";
    msgEl.textContent = summary;
    showToast(summary);
    render();
    // Immediately push imported history & new timer start to Gist (retry via debounce if another sync is in-flight)
    if (gistConfig.token && gistConfig.gistId) {
      if (isSyncInFlight) {
        scheduleDebouncedAutoSync();
      } else {
        await syncWithGist(true);
      }
    }
  });

  // Live clock 1s tick (only updates DOM when Garden tab is visible & page is active!)
  setInterval(() => {
    if (!document.hidden && uiPrefs.area === "GARDEN") {
      updateLiveClock();
    }
  }, 1000);

  // Re-evaluate time-of-day Auto-Dark (22:00 - 06:00) every 5 minutes when tab is visible
  setInterval(() => {
    if (!document.hidden && state.theme.autoDarkOnK3OrSleep) {
      applyTheme();
      if (uiPrefs.area === "GARDEN") render();
    }
  }, 300000);

  // Auto-pull when returning to tab
  document.addEventListener("visibilitychange", () => {
    if (!document.hidden) autoPullIfDue();
  });

  // Auto-heal accidental future start time (e.g. swapped DD/MM vs MM/DD) OR snap unset clock to latest history end
  if (!healFutureStreakStart(true) && state.streak.currentStartMillis <= 0 && getLatestHistoryEndMillis() > 0) {
    state.streak.currentStartMillis = getLatestHistoryEndMillis();
    recomputeGardenStatsFromHistory();
    saveState(true);
  }

  render();
  // Auto-pull once on initial open if Token & Gist ID already configured
  setTimeout(() => autoPullIfDue(), 600);
})();
