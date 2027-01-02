(() => {
  const SYNC_FILE = "healthy-sync.json";
  const STORAGE_STATE = "healthy_pc_state_v1";
  const STORAGE_THEME = "healthy_pc_theme_v1";
  const STORAGE_GIST = "healthy_pc_gist_v1";
  const STORAGE_UI = "healthy_pc_ui_v2";
  const STORAGE_SHORTCUTS = "healthy_pc_shortcuts_v2";

  // ==================== IndexedDB Local PDF Storage (1-Tap PC PDFs) ====================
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

  // ==================== 100% VI / EN / ZH Localization Dictionary ====================
  const I18N = {
    vi: {
      locale: "vi-VN",
      pageTitle: "Healthy — Lộ trình Pure IELTS 6.5, Lịch Ca & Tập Luyện (PC)",
      todayShift: "Hôm nay:",
      tomorrowShift: "Ngày mai:",
      shiftFull: {
        K1: "Ca 1 (K1) · 07:30 – 15:30",
        K2: "Ca 2 (K2) · 15:30 – 23:30",
        K3: "Ca 3 (K3) · 23:30 – 07:30",
        OFF: "Ngày nghỉ (OFF)"
      },
      shiftOptions: {
        K1: "K1 (07:30–15:30)",
        K2: "K2 (15:30–23:30)",
        K3: "K3 (23:30–07:30)",
        OFF: "OFF (Nghỉ)"
      },
      skinNames: { NATURE: "Khu vườn", WARRIOR: "Chiến binh", CULTIVATION: "Tu tiên" },
      modeLight: "Sáng",
      modeDark: "Tối",
      syncBtn: "Đồng bộ",
      gistBtn: "Gist",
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
      tabEnglish: "Tiếng Anh (6.5)",
      tabWorkout: "Tập luyện",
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
      syncDesc: "Dùng 1 Secret Gist chứa file healthy-sync.json (< 50 KB). Token chỉ lưu cục bộ trong trình duyệt, không lưu vào mã nguồn.",
      tokenLabel: "GitHub Token (chỉ cần quyền gist)",
      gistIdLabel: "Gist ID (để trống để tự tạo Secret Gist mới)",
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
          stage: 1,
          name: "Chặng 1 — Dựng nền",
          level: "A2 → B1+",
          weeks: "Tuần 1–8",
          focus: "Anki (4000 Words Book 1 + Sổ lỗi), Sách PDF English Grammar in Use (4 nhóm: Thì, Mạo từ, Mệnh đề quan hệ, Bị động/Modals), DOL English (chép chính tả + Shadowing bài vừa chép), Gemini (sửa đoạn viết 60–80 từ & nói tự do 1 phút).",
          milestones: [
            { id: "s1-book1", label: "Hoàn thành 4000 Words Book 1 trên Anki" },
            { id: "s1-egu", label: "Hoàn thành 4 nhóm cốt lõi Sách Ngữ pháp (EGU)" },
            { id: "s1-dictation", label: "Chép chính tả B1 đạt ≥ 85% trên DOL English" },
            { id: "s1-entry50", label: "Bài kiểm tra thử đạt ~5.0" }
          ]
        },
        {
          stage: 2,
          name: "Chặng 2 — Vào khuôn IELTS",
          level: "5.0 → 6.0",
          weeks: "Tuần 9–16",
          focus: "Anki (Book 2–3 + Collocations 10 chủ đề + Sổ lỗi), Ngữ pháp nâng cao (câu phức, điều kiện, rút gọn mệnh đề, so sánh số liệu Task 1), DOL / Study4 (từng Passage Reading & Section Listening), Gemini (Task 1/2 tách khung + Speaking Part 1–2).",
          milestones: [
            { id: "s2-lr65", label: "Đọc / Nghe tách phần trung bình đạt ≥ 65%" },
            { id: "s2-writing10", label: "Viết trọn vẹn ≥ 10 Task 1 & ≥ 10 Task 2 đúng bố cục" },
            { id: "s2-speak2m", label: "Nói Part 2 liên tục 2 phút không đứng hình" }
          ]
        },
        {
          stage: 3,
          name: "Chặng 3 — Luyện đề & Siết lỗi",
          level: "6.0 → Pure 6.5+",
          weeks: "Tuần 17–28",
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
        offMorning: [
          "Phiên Sáng — Anki + Luyện chuyên sâu",
          [
            "Anki 30 phút + Học sâu 2 Unit EGU & chép chính tả/viết đoạn hoàn chỉnh",
            "Anki 30 phút + Làm 1 Passage Reading + 2 Section Listening bấm giờ & viết 1 bài Task 1/2",
            "Anki 30 phút (0 từ mới sách) + Làm Full Test Reading/Listening Cambridge bấm giờ thật"
          ]
        ],
        offEvening: ["Phiên Tối — Chữa 100% lỗi sai + Speaking Live", "Chữa sâu mọi câu sai nạp vào Sổ lỗi + Phỏng vấn Speaking 20–30 phút trên Gemini Live"],
        k12Anki: [
          "Phiên 1 — Anki (Từ vựng & Sổ lỗi)",
          [
            "Dọn Sổ lỗi + thẻ ôn + 25–30 từ mới Book 1",
            "Dọn Sổ lỗi + thẻ ôn + 25–30 từ mới Book 2–3 / Collocations",
            "Ôn duy trì 0 từ mới sách — chỉ nạp paraphrase & lỗi lặp từ đề Cambridge"
          ]
        ],
        k12Listen: [
          ["Phiên 2a — Chép chính tả + Shadowing 10p", "Chép chính tả B1 trên DOL English rồi Shadowing ngay chính bài vừa chép"],
          ["Phiên 2a — 1–2 Section Listening + Chữa lỗi", "Làm Section Listening trên DOL / Study4 và chép kỹ chỗ nghe sót"],
          ["Phiên 2a — Listening Full Test + Bẫy Paraphrase", "Làm đề Listening Cambridge bấm giờ trên Study4 / DOL + soi bẫy paraphrase"]
        ],
        k12BlockA: [
          "Phiên 2b (Ngày A) — Ngữ pháp + Viết với Gemini",
          [
            "Học 1 Unit PDF Ngữ pháp (4 nhóm cốt lõi) → Viết đoạn 60–80 từ gửi Gemini sửa → nạp lỗi vào Anki",
            "Ngữ pháp nâng cao (câu phức/so sánh số liệu) → Viết Task 1/2 tách khung gửi Gemini chấm",
            "Viết Full Task 1 (20p) hoặc Task 2 (40p) → Gemini chấm 4 tiêu chí → nạp lỗi vào Sổ lỗi"
          ]
        ],
        k12BlockB: [
          "Phiên 2b (Ngày B) — Đọc + Nói trên Gemini Live",
          [
            "Đọc 1 bài ngắn trên DOL rút từ hay → Luyện nói tự do 1–15 phút cùng Gemini Live",
            "Làm 1 Passage Reading trên DOL/Study4 → Luyện Speaking Part 1–2 cùng Gemini Live (15–20p)",
            "Làm Reading Cambridge bấm giờ trên Study4 → Phỏng vấn Speaking Part 1–2–3 qua Gemini Live"
          ]
        ],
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
        CULTIVATION: ["Tam Lưu", "Nhị Lưu", "Nhất Lưu", "Tuyệt Đỉnh", "Tam Hoa Tụ Đỉnh", "Ngũ Khí Triều Nguyên", "Việt Đạo Nhập Thiên", "Đệ Nhất Bộ", "Võ Cực"]
      },
      tierLabel: t => `Cảnh ${t}`
    },

    en: {
      locale: "en-US",
      pageTitle: "Healthy — Pure IELTS 6.5 Roadmap, Shifts & Workout (PC)",
      todayShift: "Today:",
      tomorrowShift: "Tomorrow:",
      shiftFull: {
        K1: "Shift 1 (K1) · 07:30 – 15:30",
        K2: "Shift 2 (K2) · 15:30 – 23:30",
        K3: "Shift 3 (K3) · 23:30 – 07:30",
        OFF: "Day Off (OFF)"
      },
      shiftOptions: {
        K1: "K1 (07:30–15:30)",
        K2: "K2 (15:30–23:30)",
        K3: "K3 (23:30–07:30)",
        OFF: "OFF (Rest)"
      },
      skinNames: { NATURE: "Nature", WARRIOR: "Warrior", CULTIVATION: "Cultivation" },
      modeLight: "Light",
      modeDark: "Dark",
      syncBtn: "Sync",
      gistBtn: "Gist",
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
      tabEnglish: "English (6.5)",
      tabWorkout: "Workout",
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
      syncDesc: "Uses 1 Secret Gist with healthy-sync.json (< 50 KB). Token stays local in browser localStorage only.",
      tokenLabel: "GitHub Token (gist scope only)",
      gistIdLabel: "Gist ID (leave blank to auto-create Secret Gist)",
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
          stage: 1,
          name: "Stage 1 — Foundation",
          level: "A2 → B1+",
          weeks: "Weeks 1–8",
          focus: "Anki (4000 Words Book 1 + Error Log), English Grammar in Use PDF (4 core groups: Tenses, Articles, Relative Clauses, Passive/Modals), DOL English (dictation + shadowing the same clip), Gemini (correct 60–80 word paragraphs & 1-min free speaking).",
          milestones: [
            { id: "s1-book1", label: "Finish 4000 Words Book 1 in Anki" },
            { id: "s1-egu", label: "Finish 4 core groups in English Grammar in Use" },
            { id: "s1-dictation", label: "Reach ≥ 85% accuracy on B1 dictation on DOL English" },
            { id: "s1-entry50", label: "Score ~5.0 on entry placement test" }
          ]
        },
        {
          stage: 2,
          name: "Stage 2 — IELTS Structure",
          level: "5.0 → 6.0",
          weeks: "Weeks 9–16",
          focus: "Anki (Books 2–3 + 10-topic Collocations + Error Log), Advanced Grammar (complex sentences, conditionals, reduced clauses, Task 1 comparisons), DOL / Study4 (individual Reading Passages & Listening Sections), Gemini (Task 1/2 outlines + Speaking Parts 1–2).",
          milestones: [
            { id: "s2-lr65", label: "Average ≥ 65% on sectional Reading & Listening" },
            { id: "s2-writing10", label: "Complete ≥ 10 Task 1 & ≥ 10 Task 2 essays with clear structure" },
            { id: "s2-speak2m", label: "Speak Part 2 continuously for 2 minutes without freezing" }
          ]
        },
        {
          stage: 3,
          name: "Stage 3 — Full Tests & Error Tightening",
          level: "6.0 → Pure 6.5+",
          weeks: "Weeks 17–28",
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
        offMorning: [
          "Morning Session — Anki + Deep Practice",
          [
            "Anki 30 min + Study 2 EGU Units deeply & complete dictation/paragraph writing",
            "Anki 30 min + Timed 1 Reading Passage + 2 Listening Sections & 1 Task 1/2 essay",
            "Anki 30 min (0 new book words) + Timed Cambridge Reading/Listening Full Test"
          ]
        ],
        offEvening: ["Evening Session — 100% Error Review + Speaking Live", "Review every mistake into Error Log + 20–30 min Speaking mock on Gemini Live"],
        k12Anki: [
          "Session 1 — Anki (Vocab & Error Log)",
          [
            "Clear Error Log + due reviews + 25–30 new Book 1 words",
            "Clear Error Log + due reviews + 25–30 new Book 2–3 / Collocations",
            "Maintenance only (0 new book words) — add paraphrases & Cambridge mistakes"
          ]
        ],
        k12Listen: [
          ["Session 2a — Dictation + 10m Shadowing", "Complete B1 dictation on DOL English then shadow the exact same clip"],
          ["Session 2a — 1–2 Listening Sections + Review", "Do Listening sections on DOL / Study4 and transcribe missed spots"],
          ["Session 2a — Full Listening Test + Paraphrase Traps", "Timed Cambridge Listening on Study4 / DOL + analyze paraphrase traps"]
        ],
        k12BlockA: [
          "Session 2b (Day A) — Grammar + Writing with Gemini",
          [
            "Study 1 Grammar PDF Unit → Write 60–80 words for Gemini feedback → log mistakes in Anki",
            "Advanced grammar (complex/comparisons) → Write structured Task 1/2 for Gemini review",
            "Timed Full Task 1 (20m) or Task 2 (40m) → Gemini 4-criteria grading → add to Error Log"
          ]
        ],
        k12BlockB: [
          "Session 2b (Day B) — Reading + Speaking on Gemini Live",
          [
            "Read 1 short passage on DOL to mine vocabulary → 1–15 min free speaking on Gemini Live",
            "Do 1 Reading Passage on DOL/Study4 → Practice Speaking Parts 1–2 on Gemini Live (15–20m)",
            "Timed Cambridge Reading on Study4 → Full Speaking Part 1–2–3 interview on Gemini Live"
          ]
        ],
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
        CULTIVATION: ["3rd-Rate", "2nd-Rate", "1st-Rate", "Peak", "Three Flowers", "Five Qi", "Entering Heaven", "First Step", "Martial Apex"]
      },
      tierLabel: t => `Tier ${t}`
    },

    zh: {
      locale: "zh-CN",
      pageTitle: "Healthy — Pure IELTS 6.5 路线、倒班与锻炼 (PC)",
      todayShift: "今日：",
      tomorrowShift: "明日：",
      shiftFull: {
        K1: "早班 (K1) · 07:30 – 15:30",
        K2: "中班 (K2) · 15:30 – 23:30",
        K3: "夜班 (K3) · 23:30 – 07:30",
        OFF: "休息日 (OFF)"
      },
      shiftOptions: {
        K1: "K1 (07:30–15:30)",
        K2: "K2 (15:30–23:30)",
        K3: "K3 (23:30–07:30)",
        OFF: "OFF (休)"
      },
      skinNames: { NATURE: "花园", WARRIOR: "战将", CULTIVATION: "修仙" },
      modeLight: "浅色",
      modeDark: "深色",
      syncBtn: "同步",
      gistBtn: "Gist",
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
      tabEnglish: "英语 (6.5)",
      tabWorkout: "锻炼",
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
      syncDesc: "通过私密 Gist 的 healthy-sync.json (< 50 KB) 双向同步。Token 仅保存在浏览器本地。",
      tokenLabel: "GitHub Token（仅需 gist 权限）",
      gistIdLabel: "Gist ID（留空则自动新建私密 Gist）",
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
          stage: 1,
          name: "第 1 阶段 — 夯实基础",
          level: "A2 → B1+",
          weeks: "第 1–8 周",
          focus: "Anki（4000 Words Book 1 + 错题本）、English Grammar in Use PDF（四大核心：时态、冠词、定语从句、被动/情态）、DOL English（听写 + 同篇跟读）、Gemini（批改 60–80 词短文与 1 分钟自由口语）。",
          milestones: [
            { id: "s1-book1", label: "在 Anki 完成 4000 Words Book 1" },
            { id: "s1-egu", label: "学完 English Grammar in Use 四大核心模块" },
            { id: "s1-dictation", label: "DOL English B1 听写正确率达到 ≥ 85%" },
            { id: "s1-entry50", label: "摸底测试达到约 5.0 分" }
          ]
        },
        {
          stage: 2,
          name: "第 2 阶段 — 进入雅思框架",
          level: "5.0 → 6.0",
          weeks: "第 9–16 周",
          focus: "Anki（Book 2–3 + 十大主题搭配 + 错题本）、进阶语法（复杂句、条件句、简化从句、小作文数据对比）、DOL / Study4（单篇阅读与分节听力）、Gemini（大小作文搭框架 + 口语 Part 1–2）。",
          milestones: [
            { id: "s2-lr65", label: "分篇阅读与分节听力平均正确率 ≥ 65%" },
            { id: "s2-writing10", label: "完成 ≥ 10 篇小作文与 ≥ 10 篇大作文结构训练" },
            { id: "s2-speak2m", label: "口语 Part 2 连续流畅表达 2 分钟不卡壳" }
          ]
        },
        {
          stage: 3,
          name: "第 3 阶段 — 模考冲刺与收紧错题",
          level: "6.0 → Pure 6.5+",
          weeks: "第 17–28 周",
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
        offMorning: [
          "上午场 — Anki + 深度专项训练",
          [
            "Anki 30 分钟 + 精学 2 个 EGU 单元并完成听写/短文写作",
            "Anki 30 分钟 + 限时 1 篇阅读 + 2 节听力并写 1 篇大小作文",
            "Anki 30 分钟（0 新书词）+ 限时完成剑桥阅读/听力整套真题"
          ]
        ],
        offEvening: ["晚间场 — 100% 错题复盘 + 口语对练", "彻底复盘错题入错题本 + 在 Gemini Live 进行 20–30 分钟口语模拟"],
        k12Anki: [
          "第 1 节 — Anki（词汇与错题本）",
          [
            "清理错题本 + 到期复习 + 25–30 个 Book 1 新词",
            "清理错题本 + 到期复习 + 25–30 个 Book 2–3 / 搭配新词",
            "仅维持复习（0 新书词）——只录入剑桥真题同义替换与高频错题"
          ]
        ],
        k12Listen: [
          ["第 2a 节 — 听写 + 10 分钟跟读", "在 DOL English 完成 B1 听写并立刻跟读同一音频"],
          ["第 2a 节 — 1–2 节听力 + 精改漏听", "在 DOL / Study4 完成听力分节练习并细查漏听词句"],
          ["第 2a 节 — 听力整套模考 + 同义替换陷阱", "在 Study4 / DOL 限时刷剑桥听力真题并总结同义替换陷阱"]
        ],
        k12BlockA: [
          "第 2b 节（A日）— 语法 + Gemini 写作批改",
          [
            "学 1 个语法 PDF 单元 → 写 60–80 词交 Gemini 批改 → 错题入 Anki",
            "进阶语法（复杂句/数据对比）→ 按框架写 Task 1/2 交 Gemini 评分",
            "限时写完整 Task 1（20分）或 Task 2（40分）→ Gemini 四维批改 → 入错题本"
          ]
        ],
        k12BlockB: [
          "第 2b 节（B日）— 阅读 + Gemini Live 口语",
          [
            "在 DOL 精读 1 篇短文积累表达 → 与 Gemini Live 自由口语 1–15 分钟",
            "在 DOL/Study4 完成 1 篇阅读 → 与 Gemini Live 练习 Part 1–2（15–20分钟）",
            "在 Study4 限时做剑桥阅读 → 通过 Gemini Live 模拟 Part 1–2–3 面试"
          ]
        ],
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
        CULTIVATION: ["三流", "二流", "一流", "绝顶", "三花聚顶", "五气朝元", "越道入天", "第一步", "武极"]
      },
      tierLabel: t => `第 ${t} 境`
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

  function defaultState() {
    const today = localDateIso();
    // Initial timestamps = 0 so first sync from Android always pulls real phone data cleanly!
    return {
      schemaVersion: 1,
      updatedAt: 0,
      shifts: {
        todayDate: today,
        todayShift: "K1",
        tomorrowShift: "K1",
        yesterdayShift: "OFF",
        calendarOverrides: {}
      },
      roadmap: {
        currentStage: 1,
        dayTypeOverride: null,
        checkedMilestones: [],
        updatedAt: 0
      },
      dailyLogs: {},
      streak: {
        startDate: "2023-04-18",
        currentDays: 0,
        longestDays: 0,
        updatedAt: 0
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

  function normalizeState(raw) {
    const base = defaultState();
    const s = raw && typeof raw === "object" ? raw : {};
    const shifts = s.shifts && typeof s.shifts === "object" ? s.shifts : {};
    const roadmap = s.roadmap && typeof s.roadmap === "object" ? s.roadmap : {};
    const streak = s.streak && typeof s.streak === "object" ? s.streak : {};
    const dailyLogs = s.dailyLogs && typeof s.dailyLogs === "object" ? s.dailyLogs : {};
    return {
      schemaVersion: 1,
      updatedAt: Number(s.updatedAt) || 0,
      shifts: {
        todayDate: shifts.todayDate || base.shifts.todayDate,
        todayShift: shifts.todayShift || "K1",
        tomorrowShift: shifts.tomorrowShift || "K1",
        yesterdayShift: shifts.yesterdayShift || "OFF",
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
        currentDays: Number(streak.currentDays) || 0,
        longestDays: Number(streak.longestDays) || 0,
        updatedAt: Number(streak.updatedAt) || 0
      }
    };
  }

  let state = normalizeState(loadJson(STORAGE_STATE, null));
  let theme = loadJson(STORAGE_THEME, {
    skin: "NATURE",
    modes: { NATURE: "LIGHT", WARRIOR: "DARK", CULTIVATION: "DARK" }
  });
  if (!theme || typeof theme !== "object") theme = { skin: "NATURE", modes: { NATURE: "LIGHT", WARRIOR: "DARK", CULTIVATION: "DARK" } };
  if (!theme.modes || typeof theme.modes !== "object") theme.modes = { NATURE: "LIGHT", WARRIOR: "DARK", CULTIVATION: "DARK" };
  let gistConfig = loadJson(STORAGE_GIST, { token: "", gistId: "", lastSyncMillis: 0 });
  if (!gistConfig || typeof gistConfig !== "object") gistConfig = { token: "", gistId: "", lastSyncMillis: 0 };
  let uiPrefs = loadJson(STORAGE_UI, { lang: "vi", area: "ENGLISH", roadmapCollapsed: false });
  if (!uiPrefs || typeof uiPrefs !== "object") uiPrefs = { lang: "vi", area: "ENGLISH", roadmapCollapsed: false };
  let shortcuts = loadJson(STORAGE_SHORTCUTS, defaultShortcuts());
  if (!Array.isArray(shortcuts) || shortcuts.length === 0) shortcuts = defaultShortcuts();

  let pendingPdfShortcutId = null;
  let editingShortcutId = null;
  let pendingEditorPdfFile = null;

  function t() {
    return I18N[uiPrefs.lang] || I18N.vi;
  }

  function saveState() {
    state.updatedAt = Date.now();
    localStorage.setItem(STORAGE_STATE, JSON.stringify(state));
  }

  function saveUi() {
    localStorage.setItem(STORAGE_UI, JSON.stringify(uiPrefs));
  }

  function saveShortcuts() {
    localStorage.setItem(STORAGE_SHORTCUTS, JSON.stringify(shortcuts));
  }

  function showToast(msg) {
    const el = document.getElementById("toast");
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(showToast._t);
    showToast._t = setTimeout(() => el.classList.remove("show"), 2600);
  }

  function resolveShortcutTitle(sc) {
    const dict = t();
    if (sc.title && sc.title.trim()) return sc.title.trim();
    if (sc.id === "eng-egu-pdf") return dict.defaultEguPdf;
    if (sc.id === "wo-band-pdf") return dict.defaultWoPdf;
    return sc.type === "LOCAL_PDF" ? "PDF" : "Link";
  }

  function resolveRankLabel(days, skin) {
    const dict = t();
    const list = (dict.ranks && dict.ranks[skin]) || dict.ranks.NATURE;
    const cuts = [0, 3, 7, 14, 30, 60, 90, 180, 365];
    let idx = 0;
    for (let i = 0; i < cuts.length; i++) {
      if (days >= cuts[i]) idx = i;
    }
    const base = list[idx] || list[0];
    if (days >= 365) {
      const extraTier = Math.floor((days - 365) / 180) + 1;
      if (extraTier > 1) return `${base} • ${dict.tierLabel(extraTier)} ★`;
    }
    return base;
  }

  function applyTheme() {
    const dict = t();
    const skin = theme.skin || "NATURE";
    const mode = (theme.modes && theme.modes[skin]) || (skin === "NATURE" ? "LIGHT" : "DARK");
    document.documentElement.setAttribute("data-skin", skin);
    document.documentElement.setAttribute("data-mode", mode);
    document.documentElement.setAttribute("lang", uiPrefs.lang);

    const icons = { NATURE: "🌿", WARRIOR: "⚔", CULTIVATION: "✦" };
    document.getElementById("skinIcon").textContent = icons[skin] || "🌿";
    document.getElementById("skinLabel").textContent = dict.skinNames[skin] || skin;
    document.getElementById("modeIcon").textContent = mode === "DARK" ? "☾" : "☀";
    document.getElementById("modeLabel").textContent = mode === "DARK" ? dict.modeDark : dict.modeLight;
    localStorage.setItem(STORAGE_THEME, JSON.stringify(theme));
  }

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
        windowHint: dict.hints.K3,
        duration: dict.totals.M30,
        isSleepGuard: true,
        tasks: [
          { id: "eng-anki", title: dict.tasks.k3Anki[0], sub: dict.tasks.k3Anki[1], dur: dict.durs.m20, primaryId: "eng-anki" },
          { id: "eng-listen", title: dict.tasks.k3Listen[0], sub: dict.tasks.k3Listen[1], dur: dict.durs.m10, primaryId: "eng-dol" }
        ]
      };
    }

    if (todayShift === "OFF") {
      return {
        windowHint: dict.hints.OFF,
        duration: dict.totals.OFF,
        isSleepGuard: false,
        tasks: [
          {
            id: "eng-off-morning",
            title: dict.tasks.offMorning[0],
            sub: dict.tasks.offMorning[1][stIdx],
            dur: dict.durs.h2,
            primaryId: stage === 1 ? "eng-egu-pdf" : "eng-study4",
            secondaryId: "eng-anki"
          },
          {
            id: "eng-off-evening",
            title: dict.tasks.offEvening[0],
            sub: dict.tasks.offEvening[1],
            dur: dict.durs.h15,
            primaryId: "eng-gemini",
            secondaryId: "eng-anki"
          }
        ]
      };
    }

    const windowHint = todayShift === "K1"
      ? dict.hints.K1
      : yesterdayShift === "K3"
        ? dict.hints.K2_AFTER_K3
        : dict.hints.K2;

    const listen = dict.tasks.k12Listen[stIdx];
    const blockTask = dayType === "A"
      ? {
          id: "eng-block",
          title: dict.tasks.k12BlockA[0],
          sub: dict.tasks.k12BlockA[1][stIdx],
          dur: dict.durs.m60,
          primaryId: "eng-egu-pdf",
          secondaryId: "eng-gemini"
        }
      : {
          id: "eng-block",
          title: dict.tasks.k12BlockB[0],
          sub: dict.tasks.k12BlockB[1][stIdx],
          dur: dict.durs.m60,
          primaryId: stage === 3 ? "eng-study4" : "eng-dol",
          secondaryId: "eng-gemini"
        };

    return {
      windowHint,
      duration: dict.totals.H2,
      isSleepGuard: false,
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
      state.dailyLogs[today] = {
        englishDoneIds: [],
        workoutDoneIds: [],
        sleepMinutes: 0,
        sleepStatus: "NONE",
        updatedAt: 0
      };
    } else {
      if (!Array.isArray(cur.englishDoneIds)) cur.englishDoneIds = [];
      if (!Array.isArray(cur.workoutDoneIds)) cur.workoutDoneIds = [];
      if (typeof cur.sleepMinutes !== "number") cur.sleepMinutes = Number(cur.sleepMinutes) || 0;
      if (!cur.sleepStatus) cur.sleepStatus = "NONE";
    }
    return state.dailyLogs[today];
  }

  async function launchShortcut(sc) {
    if (!sc) return;
    if (sc.type === "LOCAL_PDF") {
      const rec = await getPdfRecord(sc.id);
      if (rec && rec.blob) {
        const url = URL.createObjectURL(rec.blob);
        window.open(url, "_blank", "noopener");
        return;
      }
      if (sc.url && sc.url.trim()) {
        window.open(sc.url.trim(), "_blank", "noopener");
        return;
      }
      // 1-tap direct file picker if PDF not linked yet!
      pendingPdfShortcutId = sc.id;
      const inp = document.getElementById("hiddenPdfFileInput");
      inp.value = "";
      inp.click();
      return;
    }
    if (sc.url && sc.url.trim()) {
      window.open(sc.url.trim(), "_blank", "noopener");
    }
  }

  function shortcutIconSvg(sc) {
    if (sc.id === "eng-anki") {
      return `<svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="4" width="16" height="16" rx="2"/><path d="M9 9h6"/><path d="M9 13h6"/><path d="M9 17h4"/></svg>`;
    }
    if (sc.id === "eng-gemini") {
      return `<svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m12 3 2.5 6.5L21 12l-6.5 2.5L12 21l-2.5-6.5L3 12l6.5-2.5z"/></svg>`;
    }
    if (sc.type === "LOCAL_PDF") {
      return `<svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="9" y1="15" x2="15" y2="15"/></svg>`;
    }
    return `<svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg>`;
  }

  function shortcutToneClass(sc, idx) {
    if (sc.id === "eng-anki") return "tone-primary";
    if (sc.id === "eng-gemini" || sc.type === "LOCAL_PDF") return "tone-tertiary";
    return idx % 2 === 0 ? "tone-primary" : "tone-secondary";
  }

  function render() {
    const dict = t();
    const today = localDateIso();
    document.title = dict.pageTitle;
    applyTheme();

    // Static localized labels
    document.getElementById("lblTodayShift").textContent = dict.todayShift;
    document.getElementById("lblTomorrowShift").textContent = dict.tomorrowShift;
    document.getElementById("btnSyncNow").textContent = dict.syncBtn;
    document.getElementById("btnOpenSyncModal").textContent = dict.gistBtn;
    document.getElementById("lblStatStreak").textContent = dict.statStreak;
    document.getElementById("lblStatSleep").textContent = dict.statSleep;
    document.getElementById("lblStatEnglish").textContent = dict.statEnglish;
    document.getElementById("lblStatWorkout").textContent = dict.statWorkout;
    document.getElementById("tabEnglishText").textContent = dict.tabEnglish;
    document.getElementById("tabWorkoutText").textContent = dict.tabWorkout;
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
    document.getElementById("btnExportJson").textContent = dict.exportJson;
    document.getElementById("btnCloseSyncModal").textContent = dict.closeBtn;
    document.getElementById("btnSaveAndSync").textContent = dict.saveAndSync;
    const importBtn = document.getElementById("lblImportJson");
    importBtn.childNodes[0].textContent = dict.importJson + " ";

    document.getElementById("langSelect").value = uiPrefs.lang;
    document.getElementById("todayDateLabel").textContent =
      new Date().toLocaleDateString(dict.locale, { weekday: "long", day: "2-digit", month: "2-digit", year: "numeric" });

    const todayShiftSel = document.getElementById("todayShiftSelect");
    Array.from(todayShiftSel.options).forEach(opt => {
      opt.textContent = dict.shiftOptions[opt.value] || opt.value;
    });
    const activeShift = state.shifts.todayShift || "K1";
    const tomorrowShift = state.shifts.tomorrowShift || "K1";
    const yestDate = new Date();
    yestDate.setDate(yestDate.getDate() - 1);
    const yestIso = localDateIso(yestDate);
    const yestShift = (state.shifts.calendarOverrides && state.shifts.calendarOverrides[yestIso]) || state.shifts.yesterdayShift || "OFF";
    todayShiftSel.value = activeShift;
    document.getElementById("tomorrowShiftSelect").value = tomorrowShift;
    document.getElementById("headerShiftPill").textContent = dict.shiftFull[activeShift] || activeShift;

    // Area Tabs
    const activeArea = uiPrefs.area || "ENGLISH";
    document.getElementById("tabEnglish").classList.toggle("active", activeArea === "ENGLISH");
    document.getElementById("tabWorkout").classList.toggle("active", activeArea === "WORKOUT");
    document.getElementById("areaEnglish").classList.toggle("hidden", activeArea !== "ENGLISH");
    document.getElementById("areaWorkout").classList.toggle("hidden", activeArea !== "WORKOUT");

    const log = getTodayLog();
    const stage = Math.min(3, Math.max(1, state.roadmap.currentStage || 1));
    const dayType = resolveDayType(today, state.roadmap.dayTypeOverride);
    const engPlan = buildEnglishPlan(activeShift, yestShift, stage, dayType);
    const woTasks = buildWorkoutTasks(activeShift);

    // Summary Strip
    const curDays = state.streak.currentDays || 0;
    const bestDays = state.streak.longestDays || 0;
    const rankName = resolveRankLabel(curDays, theme.skin || "NATURE");
    document.getElementById("streakDaysVal").textContent = dict.daysUnit(curDays);
    document.getElementById("streakMetaVal").textContent = `${rankName} · ${dict.bestRecord(bestDays)}`;

    if (log.sleepMinutes > 0) {
      const h = Math.floor(log.sleepMinutes / 60);
      const m = log.sleepMinutes % 60;
      document.getElementById("sleepVal").textContent = dict.sleepFmt(h, m);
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

    // CARD 1 (TOP): 3-Column Quick Shortcuts Grid
    const areaItems = shortcuts.filter(s => s.category === activeArea);
    const grid = document.getElementById("quickShortcutsGrid");
    grid.innerHTML = "";
    areaItems.forEach((sc, idx) => {
      const tile = document.createElement("button");
      tile.type = "button";
      tile.className = `quick-tile ${shortcutToneClass(sc, idx)}`;
      const title = resolveShortcutTitle(sc);
      const pdfSub = sc.type === "LOCAL_PDF"
        ? `<span class="quick-tile-sub">${sc.pdfName ? dict.pdfReady : dict.pdfTapPick}</span>`
        : "";
      tile.innerHTML = `${shortcutIconSvg(sc)}<span>${title} ↗</span>${pdfSub}`;
      tile.addEventListener("click", () => launchShortcut(sc));
      grid.appendChild(tile);
    });
    const addTile = document.createElement("button");
    addTile.type = "button";
    addTile.className = "quick-tile tone-add";
    addTile.innerHTML = `<svg class="quick-tile-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg><span>${dict.tileAdd} ↗</span>`;
    addTile.addEventListener("click", () => openShortcutEditor(null));
    grid.appendChild(addTile);

    // CARD 2: Collapsible Pure IELTS 6.5 Roadmap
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
        saveState();
        render();
      });
      mList.appendChild(row);
    });

    // CARD 3: Today's English Checklist
    const hintEl = document.getElementById("englishWindowHint");
    hintEl.textContent = engPlan.windowHint;
    hintEl.className = engPlan.isSleepGuard ? "muted window-hint warn" : "muted window-hint";
    const durPill = document.getElementById("englishDurationPill");
    durPill.textContent = engPlan.duration;
    durPill.className = engPlan.isSleepGuard ? "pill warn" : "pill";
    document.getElementById("dayAbRow").classList.toggle("hidden", engPlan.isSleepGuard);
    document.getElementById("dayAbLabel").textContent = dayType === "A" ? dict.dayALabel : dict.dayBLabel;

    const engList = document.getElementById("englishTaskList");
    engList.innerHTML = "";
    engPlan.tasks.forEach(task => {
      const done = log.englishDoneIds.includes(task.id);
      const primarySc = shortcuts.find(s => s.id === task.primaryId);
      const secondarySc = task.secondaryId ? shortcuts.find(s => s.id === task.secondaryId) : null;
      const item = document.createElement("div");
      item.className = `task-item${done ? " done" : ""}`;
      item.innerHTML = `
        <div class="task-top">
          <label class="task-left">
            <input type="checkbox" ${done ? "checked" : ""} />
            <div>
              <div class="task-title">${task.title}</div>
              <div class="task-sub">${task.sub}</div>
            </div>
          </label>
          <span class="dur-badge">${task.dur}</span>
        </div>
        <div class="task-actions"></div>
      `;
      item.querySelector("input").addEventListener("change", () => {
        const idx = log.englishDoneIds.indexOf(task.id);
        if (idx >= 0) log.englishDoneIds.splice(idx, 1);
        else log.englishDoneIds.push(task.id);
        log.updatedAt = Date.now();
        saveState();
        render();
      });
      const actRow = item.querySelector(".task-actions");
      if (secondarySc) {
        const b2 = document.createElement("button");
        b2.type = "button";
        b2.className = "task-link secondary";
        b2.textContent = dict.openAction(resolveShortcutTitle(secondarySc));
        b2.addEventListener("click", () => launchShortcut(secondarySc));
        actRow.appendChild(b2);
      }
      if (primarySc) {
        const b1 = document.createElement("button");
        b1.type = "button";
        b1.className = "task-link";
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
      const d = new Date();
      d.setDate(d.getDate() - i);
      const iso = localDateIso(d);
      const entry = state.dailyLogs[iso];
      const dayLabel = d.toLocaleDateString(dict.locale, { weekday: "short" });
      const sleepTxt = entry && entry.sleepMinutes > 0
        ? dict.sleepFmt(Math.floor(entry.sleepMinutes / 60), entry.sleepMinutes % 60)
        : "—";
      const engCnt = entry && Array.isArray(entry.englishDoneIds) ? entry.englishDoneIds.length : 0;
      const woCnt = entry && Array.isArray(entry.workoutDoneIds) ? entry.workoutDoneIds.length : 0;
      const box = document.createElement("div");
      box.className = `history-day${i === 0 ? " today" : ""}`;
      box.innerHTML = `
        <span class="hd-label">${dayLabel}</span>
        <span class="${entry && entry.sleepStatus === "ENOUGH" ? "hd-ok" : "hd-val"}">☾ ${sleepTxt}</span>
        <span class="${engCnt > 0 ? "hd-ok" : "hd-val"}">📖 ${engCnt} · 🏋 ${woCnt}</span>
      `;
      strip.appendChild(box);
    }

    // AREA 2: WORKOUT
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
      item.innerHTML = `
        <div class="task-top">
          <label class="task-left">
            <input type="checkbox" ${done ? "checked" : ""} />
            <div>
              <div class="task-title">${task.title}</div>
              <div class="task-sub">${task.sub}</div>
            </div>
          </label>
          <span class="dur-badge">${task.dur}</span>
        </div>
        <div class="task-actions"></div>
      `;
      item.querySelector("input").addEventListener("change", () => {
        const idx = log.workoutDoneIds.indexOf(task.id);
        if (idx >= 0) log.workoutDoneIds.splice(idx, 1);
        else log.workoutDoneIds.push(task.id);
        log.updatedAt = Date.now();
        saveState();
        render();
      });
      if (primarySc) {
        const b1 = document.createElement("button");
        b1.type = "button";
        b1.className = "task-link";
        b1.textContent = dict.openAction(resolveShortcutTitle(primarySc));
        b1.addEventListener("click", () => launchShortcut(primarySc));
        item.querySelector(".task-actions").appendChild(b1);
      }
      woList.appendChild(item);
    });
  }

  // ==================== Manage & Edit Shortcuts Modals ====================
  function renderManageList() {
    const dict = t();
    const activeArea = uiPrefs.area || "ENGLISH";
    const areaItems = shortcuts.filter(s => s.category === activeArea);
    const list = document.getElementById("manageShortcutsList");
    list.innerHTML = "";

    areaItems.forEach((sc, idx) => {
      const row = document.createElement("div");
      row.className = "manage-row";
      const meta = sc.type === "LOCAL_PDF"
        ? (sc.pdfName ? `PDF • ${sc.pdfName}` : dict.pdfNotChosen)
        : (sc.url || "").replace(/^https?:\/\//, "");
      row.innerHTML = `
        <div class="manage-info">
          <div class="manage-name">${resolveShortcutTitle(sc)}</div>
          <div class="manage-meta">${meta}</div>
        </div>
        <div class="manage-btns">
          ${idx > 0 ? `<button type="button" class="btn-ghost" data-act="up">↑</button>` : ""}
          ${idx < areaItems.length - 1 ? `<button type="button" class="btn-ghost" data-act="down">↓</button>` : ""}
          <button type="button" class="btn-ghost" data-act="edit">✏</button>
          <button type="button" class="btn-ghost btn-del" data-act="del">🗑</button>
        </div>
      `;
      row.querySelectorAll("button").forEach(btn => {
        btn.addEventListener("click", async () => {
          const act = btn.dataset.act;
          if (act === "up" || act === "down") {
            const swapIdx = act === "up" ? idx - 1 : idx + 1;
            const other = areaItems[swapIdx];
            const i1 = shortcuts.findIndex(x => x.id === sc.id);
            const i2 = shortcuts.findIndex(x => x.id === other.id);
            [shortcuts[i1], shortcuts[i2]] = [shortcuts[i2], shortcuts[i1]];
            saveShortcuts();
            renderManageList();
            render();
          } else if (act === "edit") {
            document.getElementById("manageShortcutsModal").close();
            openShortcutEditor(sc);
          } else if (act === "del") {
            shortcuts = shortcuts.filter(x => x.id !== sc.id);
            await deletePdfBlob(sc.id);
            saveShortcuts();
            renderManageList();
            render();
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

  // ==================== 2-Way Private GitHub Gist Sync ====================
  function mergeRemoteIntoLocal(remote) {
    if (!remote || typeof remote !== "object") return;
    if (remote.shifts && (remote.updatedAt || 0) >= (state.updatedAt || 0)) {
      state.shifts = { ...state.shifts, ...remote.shifts };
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
    if (remote.streak && (remote.streak.updatedAt || 0) >= (state.streak.updatedAt || 0)) {
      state.streak = { ...state.streak, ...remote.streak };
    }
    saveState();
  }

  async function syncWithGist() {
    const dict = t();
    const token = (gistConfig.token || "").trim();
    if (!token) {
      openSyncModal();
      return;
    }
    const headers = {
      Authorization: `Bearer ${token}`,
      Accept: "application/vnd.github+json",
      "Content-Type": "application/json"
    };
    const msgEl = document.getElementById("syncModalMsg");
    msgEl.className = "sync-msg";
    msgEl.textContent = dict.syncing;

    try {
      let gistId = (gistConfig.gistId || "").trim();
      if (gistId) {
        const getResp = await fetch(`https://api.github.com/gists/${gistId}`, { headers });
        if (!getResp.ok) throw new Error(`HTTP ${getResp.status}`);
        const gistData = await getResp.json();
        const fileContent = gistData.files && gistData.files[SYNC_FILE] && gistData.files[SYNC_FILE].content;
        if (fileContent) {
          mergeRemoteIntoLocal(JSON.parse(fileContent));
        }
        const patchResp = await fetch(`https://api.github.com/gists/${gistId}`, {
          method: "PATCH",
          headers,
          body: JSON.stringify({ files: { [SYNC_FILE]: { content: JSON.stringify(state, null, 2) } } })
        });
        if (!patchResp.ok) throw new Error(`HTTP ${patchResp.status}`);
      } else {
        const postResp = await fetch("https://api.github.com/gists", {
          method: "POST",
          headers,
          body: JSON.stringify({
            description: "Healthy — Private Sync State (Android & PC)",
            public: false,
            files: { [SYNC_FILE]: { content: JSON.stringify(state, null, 2) } }
          })
        });
        if (!postResp.ok) throw new Error(`HTTP ${postResp.status}`);
        const created = await postResp.json();
        gistId = created.id;
      }

      gistConfig.gistId = gistId;
      gistConfig.lastSyncMillis = Date.now();
      localStorage.setItem(STORAGE_GIST, JSON.stringify(gistConfig));
      document.getElementById("gistIdInput").value = gistId;
      msgEl.textContent = dict.syncOk(gistId);
      showToast(dict.syncToast);
      render();
    } catch (err) {
      msgEl.className = "sync-msg error";
      msgEl.textContent = `${dict.syncErr}: ${err.message || ""}`;
      showToast(`${dict.syncErr}: ${err.message || ""}`);
    }
  }

  function openSyncModal() {
    document.getElementById("gistTokenInput").value = gistConfig.token || "";
    document.getElementById("gistIdInput").value = gistConfig.gistId || "";
    document.getElementById("syncModalMsg").textContent = "";
    document.getElementById("syncModal").showModal();
  }

  // ==================== Event Bindings ====================
  document.getElementById("langSelect").addEventListener("change", e => {
    uiPrefs.lang = e.target.value;
    saveUi();
    render();
  });

  document.getElementById("btnCycleSkin").addEventListener("click", () => {
    const order = ["NATURE", "WARRIOR", "CULTIVATION"];
    theme.skin = order[(order.indexOf(theme.skin) + 1) % order.length];
    applyTheme();
    render();
  });

  document.getElementById("btnToggleMode").addEventListener("click", () => {
    const cur = theme.modes[theme.skin] || "LIGHT";
    theme.modes[theme.skin] = cur === "DARK" ? "LIGHT" : "DARK";
    applyTheme();
  });

  document.getElementById("todayShiftSelect").addEventListener("change", e => {
    const today = localDateIso();
    state.shifts.todayDate = today;
    state.shifts.todayShift = e.target.value;
    state.shifts.calendarOverrides[today] = e.target.value;
    saveState();
    render();
  });

  document.getElementById("tomorrowShiftSelect").addEventListener("change", e => {
    const tmr = new Date();
    tmr.setDate(tmr.getDate() + 1);
    const tmrIso = localDateIso(tmr);
    state.shifts.tomorrowShift = e.target.value;
    if (!state.shifts.calendarOverrides) state.shifts.calendarOverrides = {};
    state.shifts.calendarOverrides[tmrIso] = e.target.value;
    saveState();
    render();
  });

  document.getElementById("tabEnglish").addEventListener("click", () => {
    uiPrefs.area = "ENGLISH";
    saveUi();
    render();
  });

  document.getElementById("tabWorkout").addEventListener("click", () => {
    uiPrefs.area = "WORKOUT";
    saveUi();
    render();
  });

  document.getElementById("roadmapHeaderToggle").addEventListener("click", () => {
    uiPrefs.roadmapCollapsed = !uiPrefs.roadmapCollapsed;
    saveUi();
    render();
  });

  document.querySelectorAll(".stage-pill").forEach(btn => {
    btn.addEventListener("click", () => {
      state.roadmap.currentStage = Number(btn.dataset.stage);
      state.roadmap.updatedAt = Date.now();
      saveState();
      render();
    });
  });

  document.getElementById("btnSwapDayAB").addEventListener("click", () => {
    const cur = resolveDayType(localDateIso(), state.roadmap.dayTypeOverride);
    state.roadmap.dayTypeOverride = cur === "A" ? "B" : "A";
    state.roadmap.updatedAt = Date.now();
    saveState();
    render();
  });

  // 1-Tap Local PDF Picker handler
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
    if (!targetId) return;
    const sc = shortcuts.find(s => s.id === targetId);
    if (!sc) return;
    await savePdfBlob(sc.id, file);
    sc.pdfName = file.name;
    saveShortcuts();
    showToast(t().pdfSavedToast(file.name));
    render();
  });

  // Manage Shortcuts Modal
  document.getElementById("btnOpenManageShortcuts").addEventListener("click", () => {
    renderManageList();
    document.getElementById("manageShortcutsModal").showModal();
  });
  document.getElementById("btnCloseManageModal").addEventListener("click", () => {
    document.getElementById("manageShortcutsModal").close();
  });
  document.getElementById("btnAddFromManage").addEventListener("click", () => {
    document.getElementById("manageShortcutsModal").close();
    openShortcutEditor(null);
  });

  // Editor Modal
  document.getElementById("editorTypeSelect").addEventListener("change", updateEditorTypeVisibility);
  document.getElementById("btnCloseEditorModal").addEventListener("click", () => {
    document.getElementById("shortcutEditorModal").close();
  });
  document.getElementById("btnPickEditorPdf").addEventListener("click", () => {
    pendingPdfShortcutId = "__EDITOR__";
    const inp = document.getElementById("hiddenPdfFileInput");
    inp.value = "";
    inp.click();
  });
  document.getElementById("shortcutEditorForm").addEventListener("submit", async e => {
    e.preventDefault();
    const title = document.getElementById("editorTitleInput").value.trim();
    const type = document.getElementById("editorTypeSelect").value;
    const url = document.getElementById("editorUrlInput").value.trim();
    const activeArea = uiPrefs.area || "ENGLISH";

    let target;
    if (editingShortcutId) {
      target = shortcuts.find(s => s.id === editingShortcutId);
      if (target) {
        target.title = title;
        target.type = type;
        target.url = url;
      }
    } else {
      const id = `${activeArea === "ENGLISH" ? "eng" : "wo"}-${Date.now().toString(36)}`;
      target = { id, category: activeArea, title, type, url, pdfName: "" };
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
  document.getElementById("btnSyncNow").addEventListener("click", syncWithGist);
  document.getElementById("btnOpenSyncModal").addEventListener("click", openSyncModal);
  document.getElementById("btnCloseSyncModal").addEventListener("click", () => {
    document.getElementById("syncModal").close();
  });
  document.getElementById("btnSaveAndSync").addEventListener("click", () => {
    gistConfig.token = document.getElementById("gistTokenInput").value.trim();
    gistConfig.gistId = document.getElementById("gistIdInput").value.trim();
    localStorage.setItem(STORAGE_GIST, JSON.stringify(gistConfig));
    syncWithGist();
  });

  document.getElementById("btnExportJson").addEventListener("click", () => {
    const blob = new Blob([JSON.stringify(state, null, 2)], { type: "application/json" });
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = SYNC_FILE;
    a.click();
  });

  document.getElementById("importJsonInput").addEventListener("change", async e => {
    const file = e.target.files[0];
    if (!file) return;
    try {
      const parsed = JSON.parse(await file.text());
      mergeRemoteIntoLocal(parsed);
      render();
      showToast(t().jsonImported);
    } catch {
      showToast(t().jsonInvalid);
    }
  });

  render();
})();
