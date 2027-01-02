(() => {
  const SYNC_FILE = "healthy-sync.json";
  const STORAGE_STATE = "healthy_pc_state_v1";
  const STORAGE_THEME = "healthy_pc_theme_v1";
  const STORAGE_GIST = "healthy_pc_gist_v1";
  const STORAGE_WO_LINKS = "healthy_pc_wo_links_v1";

  const STAGES = [
    {
      stage: 1,
      name: "Chặng 1 — Dựng nền",
      level: "A2 → B1+",
      weeks: "Tuần 1–8",
      focus: "Anki (4000 Words Book 1 + 01. Error Log), PDF English Grammar in Use (4 nhóm cốt lõi: Thì, Mạo từ, Mệnh đề quan hệ, Bị động/Modals), DOL English (chép chính tả + Shadowing bài vừa chép), Gemini (sửa đoạn viết 60–80 từ & nói tự do 1 phút).",
      milestones: [
        { id: "s1-book1", label: "Xong 4000 Words Book 1 trên Anki" },
        { id: "s1-egu", label: "Xong 4 nhóm cốt lõi English Grammar in Use" },
        { id: "s1-dictation", label: "Chép chính tả B1 đạt ≥ 85%" },
        { id: "s1-entry50", label: "Test đầu vào đạt ~5.0" }
      ]
    },
    {
      stage: 2,
      name: "Chặng 2 — Vào khuôn IELTS",
      level: "5.0 → 6.0",
      weeks: "Tuần 9–16",
      focus: "Anki (Book 2–3 + Collocations 10 chủ đề + 01. Error Log), Ngữ pháp nâng cao (câu phức, điều kiện, rút gọn mệnh đề, so sánh số liệu Task 1), DOL / Study4 (từng Passage Reading & Section Listening), Gemini (Task 1/2 tách khung + Speaking Part 1–2).",
      milestones: [
        { id: "s2-lr65", label: "Đọc / Nghe tách phần trung bình ≥ 65%" },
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
  ];

  const ENGLISH_SHORTCUTS = [
    { id: "eng-anki", name: "AnkiWeb / Anki PC", tag: "Ôn 01. Error Log & từ vựng", url: "https://ankiweb.net" },
    { id: "eng-dol", name: "DOL English Tự học", tag: "Chép chính tả · Đọc · Nghe", url: "https://tuhocielts.dolenglish.vn" },
    { id: "eng-study4", name: "Study4 IELTS", tag: "Passage · Full Test Cambridge", url: "https://study4.com" },
    { id: "eng-gemini", name: "Gemini / Live", tag: "Chấm Writing & Speaking", url: "https://gemini.google.com" },
    { id: "eng-notebooklm", name: "NotebookLM", tag: "Tóm tắt & ôn ghi chú", url: "https://notebooklm.google.com" }
  ];

  function localDateIso(d = new Date()) {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${y}-${m}-${day}`;
  }

  function defaultState() {
    const today = localDateIso();
    return {
      schemaVersion: 1,
      updatedAt: Date.now(),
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
        updatedAt: Date.now()
      },
      dailyLogs: {},
      streak: {
        startDate: "2023-04-18",
        currentDays: 0,
        longestDays: 0,
        updatedAt: Date.now()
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

  let state = loadJson(STORAGE_STATE, defaultState());
  let theme = loadJson(STORAGE_THEME, {
    skin: "NATURE",
    modes: { NATURE: "LIGHT", WARRIOR: "DARK", CULTIVATION: "DARK" }
  });
  let gistConfig = loadJson(STORAGE_GIST, { token: "", gistId: "", lastSyncMillis: 0 });
  let workoutLinks = loadJson(STORAGE_WO_LINKS, [
    { title: "YouTube — Resistance Band Full Body", url: "https://www.youtube.com/results?search_query=resistance+band+full+body+workout" }
  ]);

  function saveState() {
    state.updatedAt = Date.now();
    localStorage.setItem(STORAGE_STATE, JSON.stringify(state));
  }

  function showToast(msg) {
    const el = document.getElementById("toast");
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(showToast._t);
    showToast._t = setTimeout(() => el.classList.remove("show"), 2600);
  }

  function applyTheme() {
    const skin = theme.skin || "NATURE";
    const mode = (theme.modes && theme.modes[skin]) || (skin === "NATURE" ? "LIGHT" : "DARK");
    document.documentElement.setAttribute("data-skin", skin);
    document.documentElement.setAttribute("data-mode", mode);

    const skinNames = { NATURE: "Nature", WARRIOR: "Warrior", CULTIVATION: "Tu Tiên" };
    const marks = { NATURE: "🌿", WARRIOR: "⚔", CULTIVATION: "✦" };
    document.getElementById("skinLabel").textContent = skinNames[skin] || "Nature";
    document.getElementById("brandMark").textContent = marks[skin] || "H";
    document.getElementById("modeLabel").textContent = mode === "DARK" ? "Tối" : "Sáng";
    localStorage.setItem(STORAGE_THEME, JSON.stringify(theme));
  }

  function resolveDayType(dateIso, override) {
    if (override === "A" || override === "B") return override;
    const epochDay = Math.floor(new Date(dateIso + "T00:00:00").getTime() / 86400000);
    return epochDay % 2 === 0 ? "A" : "B";
  }

  function buildEnglishPlan(todayShift, yesterdayShift, stage, dayType) {
    if (todayShift === "K3") {
      return {
        windowHint: "Ca K3 (23:30–07:30) • Chế độ Bảo vệ giấc ngủ (khóa nhắc học nặng)",
        duration: "30 phút nhẹ",
        isSleepGuard: true,
        tasks: [
          {
            id: "eng-anki",
            title: "Anki duy trì (Today only = 0 từ mới)",
            sub: "Chỉ dọn thẻ đến hạn + 01. Error Log — không nạp từ mới để bảo vệ giấc ngủ",
            dur: "20p",
            links: [{ label: "Mở Anki", url: "https://ankiweb.net" }]
          },
          {
            id: "eng-listen",
            title: "Nghe thả lỏng nhẹ nhàng",
            sub: "Nghe lại bài cũ hoặc audio ngắn thư giãn trên DOL",
            dur: "10p",
            links: [{ label: "Mở DOL", url: "https://tuhocielts.dolenglish.vn" }]
          }
        ]
      };
    }

    if (todayShift === "OFF") {
      const mSub = stage === 1
        ? "Anki 30p + Học sâu 2 Unit EGU & chép chính tả / viết đoạn hoàn chỉnh"
        : stage === 2
          ? "Anki 30p + Làm 1 Passage Reading + 2 Section Listening bấm giờ & viết 1 bài Task 1/2"
          : "Anki 30p (0 từ mới sách) + Làm Full Test Reading/Listening Cambridge bấm giờ thật";
      return {
        windowHint: "Ngày nghỉ (OFF) • 2 phiên Sáng & Tối tránh quá tải",
        duration: "3,5 – 4 giờ",
        isSleepGuard: false,
        tasks: [
          {
            id: "eng-off-morning",
            title: "Phiên Sáng — Anki + Luyện chuyên sâu",
            sub: mSub,
            dur: "2 giờ",
            links: [
              { label: "Anki", url: "https://ankiweb.net" },
              { label: "Study4", url: "https://study4.com" }
            ]
          },
          {
            id: "eng-off-evening",
            title: "Phiên Tối — Chữa 100% lỗi sai + Speaking Live",
            sub: "Chữa sâu mọi câu sai nạp vào 01. Error Log + Phỏng vấn Speaking 20–30p trên Gemini Live",
            dur: "1,5–2 giờ",
            links: [{ label: "Mở Gemini", url: "https://gemini.google.com" }]
          }
        ]
      };
    }

    const windowHint = todayShift === "K1"
      ? "Ca K1 (07:30–15:30) • Khung gợi ý: 16:30 – 21:00 (2 phiên)"
      : yesterdayShift === "K3"
        ? "Ca K2 sau K3 • Tự dời khung học sang 11:00 – 14:00 (sau khi ngủ bù)"
        : "Ca K2 (15:30–23:30) • Khung gợi ý: 08:30 – 14:00 (2 phiên)";

    const ankiSub = stage === 1
      ? "Dọn 01. Error Log + thẻ ôn + 25–30 từ mới Book 1"
      : stage === 2
        ? "Dọn 01. Error Log + thẻ ôn + 25–30 từ mới Book 2–3 / Collocations"
        : "Ôn duy trì 0 từ mới sách — chỉ nạp paraphrase & lỗi lặp từ đề Cambridge";

    const listenTask = stage === 1
      ? {
          id: "eng-listen",
          title: "Phiên 2a — Chép chính tả + Shadowing 10p",
          sub: "Chép chính tả B1 trên DOL English rồi Shadowing chính bài vừa chép",
          dur: "30p",
          links: [{ label: "Mở DOL", url: "https://tuhocielts.dolenglish.vn" }]
        }
      : stage === 2
        ? {
            id: "eng-listen",
            title: "Phiên 2a — 1–2 Section Listening + Chữa lỗi",
            sub: "Làm Section Listening trên DOL / Study4 và chép chỗ nghe sót",
            dur: "30p",
            links: [
              { label: "DOL", url: "https://tuhocielts.dolenglish.vn" },
              { label: "Study4", url: "https://study4.com" }
            ]
          }
        : {
            id: "eng-listen",
            title: "Phiên 2a — Listening Full Test + Bẫy Paraphrase",
            sub: "Làm đề Listening Cambridge bấm giờ trên Study4 / DOL + chữa bẫy paraphrase",
            dur: "30p",
            links: [{ label: "Mở Study4", url: "https://study4.com" }]
          };

    const blockTask = dayType === "A"
      ? {
          id: "eng-block",
          title: "Phiên 2b (Ngày A) — Ngữ pháp + Viết với Gemini",
          sub: stage === 1
            ? "Học 1 Unit EGU → Viết đoạn 60–80 từ gửi Gemini sửa → nạp lỗi vào Anki"
            : stage === 2
              ? "Ngữ pháp nâng cao → Viết Task 1/2 tách khung gửi Gemini chấm"
              : "Viết Full Task 1 (20p) / Task 2 (40p) → Gemini chấm 4 tiêu chí → nạp lỗi vào 01. Error Log",
          dur: "60p",
          links: [{ label: "Mở Gemini", url: "https://gemini.google.com" }]
        }
      : {
          id: "eng-block",
          title: "Phiên 2b (Ngày B) — Đọc + Nói trên Gemini Live",
          sub: stage === 1
            ? "Đọc bài trên DOL rút từ hay → Nói tự do cùng Gemini Live"
            : stage === 2
              ? "Đọc Passage trên DOL / Study4 → Luyện Speaking Part 1–2 cùng Gemini Live (15–20p)"
              : "Làm Reading Cambridge bấm giờ trên Study4 → Phỏng vấn Speaking Part 1–2–3 trên Gemini Live",
          dur: "60p",
          links: [
            { label: stage === 3 ? "Study4" : "DOL", url: stage === 3 ? "https://study4.com" : "https://tuhocielts.dolenglish.vn" },
            { label: "Gemini", url: "https://gemini.google.com" }
          ]
        };

    return {
      windowHint,
      duration: "2 giờ (2 phiên)",
      isSleepGuard: false,
      tasks: [
        {
          id: "eng-anki",
          title: "Phiên 1 — Anki (Từ vựng & Error Log)",
          sub: ankiSub,
          dur: "30p",
          links: [{ label: "Mở Anki", url: "https://ankiweb.net" }]
        },
        listenTask,
        blockTask
      ]
    };
  }

  function buildWorkoutTasks(todayShift) {
    if (todayShift === "K3") {
      return [
        { id: "wo-band-1", title: "Giãn cơ cổ vai gáy & mở ngực (Ca K3)", sub: "Xoay khớp nhẹ 5p + kéo dây kháng lực mở lưng trên", dur: "10p" },
        { id: "wo-band-2", title: "Thở sâu & thả lỏng thắt lưng", sub: "Mèo–Bò + giãn gân kheo giúp dễ ngủ bù ban ngày", dur: "5p" }
      ];
    }
    return [
      { id: "wo-band-1", title: "Khởi động khớp & Dây kháng lực thân trên", sub: "3 hiệp Band Pull-Apart + Band Row / Chest Press", dur: "10p" },
      { id: "wo-band-2", title: "Dây kháng lực thân dưới & Core", sub: "3 hiệp Band Squat / Glute Bridge + Plank 45–60s", dur: "10p" },
      { id: "wo-band-3", title: "Giãn cơ hồi phục sau buổi tập", sub: "Giãn vai, lưng dưới & gân kheo hoàn tất buổi tập", dur: "5p" }
    ];
  }

  function getTodayLog() {
    const today = localDateIso();
    if (!state.dailyLogs[today]) {
      state.dailyLogs[today] = {
        englishDoneIds: [],
        workoutDoneIds: [],
        sleepMinutes: 0,
        sleepStatus: "NONE",
        updatedAt: Date.now()
      };
    }
    return state.dailyLogs[today];
  }

  function render() {
    const today = localDateIso();
    document.getElementById("todayDateLabel").textContent =
      new Date().toLocaleDateString("vi-VN", { weekday: "long", day: "2-digit", month: "2-digit", year: "numeric" });

    document.getElementById("todayShiftSelect").value = state.shifts.todayShift || "K1";
    document.getElementById("yesterdayShiftSelect").value = state.shifts.yesterdayShift || "OFF";

    const log = getTodayLog();
    const stage = Math.min(3, Math.max(1, state.roadmap.currentStage || 1));
    const dayType = resolveDayType(today, state.roadmap.dayTypeOverride);
    const engPlan = buildEnglishPlan(state.shifts.todayShift, state.shifts.yesterdayShift, stage, dayType);
    const woTasks = buildWorkoutTasks(state.shifts.todayShift);

    // Summary stats
    document.getElementById("streakDaysVal").textContent = `${state.streak.currentDays || 0} ngày`;
    document.getElementById("streakBestVal").textContent = `Kỷ lục: ${state.streak.longestDays || 0} ngày`;

    if (log.sleepMinutes > 0) {
      const h = Math.floor(log.sleepMinutes / 60);
      const m = log.sleepMinutes % 60;
      document.getElementById("sleepVal").textContent = `${h}g ${m}p`;
      document.getElementById("sleepStatusVal").textContent = log.sleepStatus === "ENOUGH" ? "Đạt giấc chuẩn ✓" : "Chưa đủ giấc";
    } else {
      document.getElementById("sleepVal").textContent = "Chưa ghi nhận";
      document.getElementById("sleepStatusVal").textContent = "Đồng bộ từ điện thoại";
    }

    const engDoneCount = engPlan.tasks.filter(t => log.englishDoneIds.includes(t.id)).length;
    const woDoneCount = woTasks.filter(t => log.workoutDoneIds.includes(t.id)).length;
    document.getElementById("engProgressVal").textContent = `${engDoneCount} / ${engPlan.tasks.length}`;
    document.getElementById("engWindowShort").textContent = `Chặng ${stage} · Ngày ${dayType}`;
    document.getElementById("woProgressVal").textContent = `${woDoneCount} / ${woTasks.length}`;
    document.getElementById("workoutBadgePill").textContent = `${woDoneCount}/${woTasks.length}`;
    document.getElementById("syncTimeVal").textContent = gistConfig.lastSyncMillis
      ? `Sync: ${new Date(gistConfig.lastSyncMillis).toLocaleTimeString("vi-VN", { hour: "2-digit", minute: "2-digit" })}`
      : "Chưa đồng bộ Gist";

    // English Checklist
    document.getElementById("englishWindowHint").textContent = engPlan.windowHint;
    const durPill = document.getElementById("englishDurationPill");
    durPill.textContent = engPlan.duration;
    durPill.className = engPlan.isSleepGuard ? "pill warn" : "pill";
    document.getElementById("btnSwapDayAB").style.display = engPlan.isSleepGuard ? "none" : "inline-block";
    document.getElementById("btnSwapDayAB").textContent = `Ngày ${dayType} (Đổi A ↔ B)`;

    const engList = document.getElementById("englishTaskList");
    engList.innerHTML = "";
    engPlan.tasks.forEach(t => {
      const done = log.englishDoneIds.includes(t.id);
      const item = document.createElement("div");
      item.className = `task-item${done ? " done" : ""}`;
      item.innerHTML = `
        <label class="task-left">
          <input type="checkbox" ${done ? "checked" : ""} />
          <div>
            <div class="task-title">${t.title} <span class="muted">(${t.dur})</span></div>
            <div class="task-sub">${t.sub}</div>
          </div>
        </label>
        <div class="task-actions">
          ${t.links.map(l => `<a class="task-link" href="${l.url}" target="_blank" rel="noopener">${l.label} →</a>`).join("")}
        </div>
      `;
      item.querySelector("input").addEventListener("change", () => {
        const idx = log.englishDoneIds.indexOf(t.id);
        if (idx >= 0) log.englishDoneIds.splice(idx, 1);
        else log.englishDoneIds.push(t.id);
        log.updatedAt = Date.now();
        saveState();
        render();
      });
      engList.appendChild(item);
    });

    // English Shortcuts
    const engGrid = document.getElementById("englishShortcutsGrid");
    engGrid.innerHTML = ENGLISH_SHORTCUTS.map(s => `
      <a class="shortcut-card" href="${s.url}" target="_blank" rel="noopener">
        <div>
          <div class="shortcut-name">${s.name}</div>
          <div class="shortcut-tag">${s.tag}</div>
        </div>
        <span>→</span>
      </a>
    `).join("");

    // 3-Stage Roadmap
    document.querySelectorAll(".stage-pill").forEach(btn => {
      btn.classList.toggle("active", Number(btn.dataset.stage) === stage);
    });
    const stDef = STAGES.find(s => s.stage === stage) || STAGES[0];
    document.getElementById("stageDetailBox").innerHTML = `
      <strong>${stDef.name}</strong> <span class="muted">(${stDef.level} · ${stDef.weeks})</span>
      <p style="margin:6px 0 0">${stDef.focus}</p>
    `;
    const mDone = stDef.milestones.filter(m => state.roadmap.checkedMilestones.includes(m.id)).length;
    document.getElementById("milestoneCountLabel").textContent = `${mDone}/${stDef.milestones.length}`;
    document.getElementById("milestoneProgressBar").style.width = `${(mDone / stDef.milestones.length) * 100}%`;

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

    // Workout Checklist (Separate Area 2)
    const woList = document.getElementById("workoutTaskList");
    woList.innerHTML = "";
    woTasks.forEach(t => {
      const done = log.workoutDoneIds.includes(t.id);
      const item = document.createElement("div");
      item.className = `task-item${done ? " done" : ""}`;
      item.innerHTML = `
        <label class="task-left">
          <input type="checkbox" ${done ? "checked" : ""} />
          <div>
            <div class="task-title">${t.title} <span class="muted">(${t.dur})</span></div>
            <div class="task-sub">${t.sub}</div>
          </div>
        </label>
      `;
      item.querySelector("input").addEventListener("change", () => {
        const idx = log.workoutDoneIds.indexOf(t.id);
        if (idx >= 0) log.workoutDoneIds.splice(idx, 1);
        else log.workoutDoneIds.push(t.id);
        log.updatedAt = Date.now();
        saveState();
        render();
      });
      woList.appendChild(item);
    });

    // Workout Links
    const woGrid = document.getElementById("workoutShortcutsGrid");
    woGrid.innerHTML = workoutLinks.map((l, idx) => `
      <div class="shortcut-card">
        <a href="${l.url}" target="_blank" rel="noopener" style="text-decoration:none;color:inherit;flex:1">
          <div class="shortcut-name">${l.title}</div>
          <div class="shortcut-tag">Tập luyện →</div>
        </a>
        <button type="button" class="btn-ghost" data-del-wo="${idx}" style="padding:4px 8px">✕</button>
      </div>
    `).join("");
    woGrid.querySelectorAll("[data-del-wo]").forEach(btn => {
      btn.addEventListener("click", () => {
        workoutLinks.splice(Number(btn.dataset.delWo), 1);
        localStorage.setItem(STORAGE_WO_LINKS, JSON.stringify(workoutLinks));
        render();
      });
    });
  }

  function mergeRemoteIntoLocal(remote) {
    if (!remote || typeof remote !== "object") return;
    if (remote.shifts && (remote.updatedAt || 0) >= (state.updatedAt || 0)) {
      state.shifts = { ...state.shifts, ...remote.shifts };
    }
    if (remote.roadmap && (remote.roadmap.updatedAt || 0) > (state.roadmap.updatedAt || 0)) {
      state.roadmap = {
        currentStage: remote.roadmap.currentStage || 1,
        dayTypeOverride: remote.roadmap.dayTypeOverride || null,
        checkedMilestones: Array.isArray(remote.roadmap.checkedMilestones) ? remote.roadmap.checkedMilestones : [],
        updatedAt: remote.roadmap.updatedAt
      };
    }
    if (remote.dailyLogs && typeof remote.dailyLogs === "object") {
      for (const [dateIso, rLog] of Object.entries(remote.dailyLogs)) {
        const lLog = state.dailyLogs[dateIso];
        if (!lLog || (rLog.updatedAt || 0) > (lLog.updatedAt || 0)) {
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
    msgEl.textContent = "Đang đồng bộ...";

    try {
      let gistId = (gistConfig.gistId || "").trim();
      if (gistId) {
        const getResp = await fetch(`https://api.github.com/gists/${gistId}`, { headers });
        if (!getResp.ok) throw new Error(`Không tải được Gist (HTTP ${getResp.status})`);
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
        if (!patchResp.ok) throw new Error(`Không cập nhật được Gist (HTTP ${patchResp.status})`);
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
        if (!postResp.ok) throw new Error(`Không tạo được Secret Gist (HTTP ${postResp.status})`);
        const created = await postResp.json();
        gistId = created.id;
      }

      gistConfig.gistId = gistId;
      gistConfig.lastSyncMillis = Date.now();
      localStorage.setItem(STORAGE_GIST, JSON.stringify(gistConfig));
      document.getElementById("gistIdInput").value = gistId;
      msgEl.textContent = `Đồng bộ thành công! Gist ID: ${gistId}`;
      showToast("Đã đồng bộ 2 chiều healthy-sync.json ✓");
      render();
    } catch (err) {
      msgEl.className = "sync-msg error";
      msgEl.textContent = err.message || "Lỗi đồng bộ";
      showToast(err.message || "Lỗi đồng bộ Gist");
    }
  }

  function openSyncModal() {
    document.getElementById("gistTokenInput").value = gistConfig.token || "";
    document.getElementById("gistIdInput").value = gistConfig.gistId || "";
    document.getElementById("syncModalMsg").textContent = "";
    document.getElementById("syncModal").showModal();
  }

  // Event bindings
  document.getElementById("btnCycleSkin").addEventListener("click", () => {
    const order = ["NATURE", "WARRIOR", "CULTIVATION"];
    theme.skin = order[(order.indexOf(theme.skin) + 1) % order.length];
    applyTheme();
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

  document.getElementById("yesterdayShiftSelect").addEventListener("change", e => {
    state.shifts.yesterdayShift = e.target.value;
    saveState();
    render();
  });

  document.getElementById("btnSwapDayAB").addEventListener("click", () => {
    const cur = resolveDayType(localDateIso(), state.roadmap.dayTypeOverride);
    state.roadmap.dayTypeOverride = cur === "A" ? "B" : "A";
    state.roadmap.updatedAt = Date.now();
    saveState();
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

  document.querySelectorAll(".area-tab").forEach(tab => {
    tab.addEventListener("click", () => {
      const area = tab.dataset.area;
      document.querySelectorAll(".area-tab").forEach(t => t.classList.toggle("active", t === tab));
      document.getElementById("areaEnglish").classList.toggle("hidden", area !== "ENGLISH");
      document.getElementById("areaWorkout").classList.toggle("hidden", area !== "WORKOUT");
    });
  });

  document.getElementById("addWorkoutLinkForm").addEventListener("submit", e => {
    e.preventDefault();
    const title = document.getElementById("newWoTitle").value.trim();
    const url = document.getElementById("newWoUrl").value.trim();
    if (!title || !url) return;
    workoutLinks.push({ title, url });
    localStorage.setItem(STORAGE_WO_LINKS, JSON.stringify(workoutLinks));
    e.target.reset();
    render();
  });

  document.getElementById("btnSyncNow").addEventListener("click", syncWithGist);
  document.getElementById("btnOpenSyncModal").addEventListener("click", openSyncModal);
  document.getElementById("btnCloseSyncModal").addEventListener("click", () => document.getElementById("syncModal").close());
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
      showToast("Đã nhập dữ liệu JSON ✓");
    } catch {
      showToast("File JSON không hợp lệ");
    }
  });

  applyTheme();
  render();
})();
