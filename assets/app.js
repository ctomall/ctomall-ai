(() => {
  "use strict";

  const DATA = window.CT_DATA;
  const RM = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const VIEW_NAMES = ["inbox", "calls", "ai", "leads", "me"];

  const ui = {
    tab: "inbox",
    chatFilter: "all",
    leadFilter: "due",
    callFilter: "all",
    screens: [],
    sheet: null,
    offline: false,
    faqAuto: false,
    dailyDigest: true,
    forceChatBottom: false,
    searchQuery: "",
    pair: { phase: "qr", mode: "qr", phone: "+86 133 0000 0000", code: "", error: "" },
    pairToken: 0,
    toastTimer: null
  };

  const scrollCache = { inbox: 0, calls: 0, ai: 0, leads: 0, me: 0 };
  const qrCache = { svg: "" };
  const NATIVE = (() => {
    try {
      return window.CtomallNative || null;
    } catch (_) {
      return null;
    }
  })();
  const PREVIEW_MODE = Boolean(NATIVE) || new URLSearchParams(location.search).has("preview");
  const REAL_BRIDGE = Boolean(NATIVE && typeof NATIVE.startRealBridge === "function");
  // Android already draws the real system status bar. In the native shell we
  // hide the mock status bar entirely so there is only one top bar, even when
  // the OS keeps its status bar visible (some OEMs / after permission dialogs).
  if (NATIVE) document.documentElement.classList.add("native-shell");
  let APP_VERSION = "0.3.6";
  try {
    if (NATIVE && typeof NATIVE.getVersionName === "function") APP_VERSION = String(NATIVE.getVersionName());
  } catch (_) {}
  // The demo dataset is a coherent 2026-12-17 15:40 snapshot. The clock still ticks
  // like a live phone would, anchored to that moment.
  const DEMO_START = new Date(2026, 11, 17, 15, 40, 0);
  let demoBootedAt = Date.now();
  const demoNow = () => new Date(DEMO_START.getTime() + (Date.now() - demoBootedAt));

  /* ————————————————————————————————
     tiny helpers
  ———————————————————————————————— */
  const pad = (n) => String(n).padStart(2, "0");
  const esc = (value) =>
    String(value == null ? "" : value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");

  const ic = (name, cls = "") =>
    `<svg class="ic ${cls}" aria-hidden="true"><use href="#i-${name}"></use></svg>`;

  const avatar = (initials, tone, size = "") =>
    `<span class="avatar ${size} av-${tone}" aria-hidden="true">${esc(initials)}</span>`;

  const fmtInt = (n) => String(n).replace(/\B(?=(\d{3})+(?!\d))/g, ",");
  const nowHHMM = () => {
    const d = demoNow();
    return `${pad(d.getHours())}:${pad(d.getMinutes())}`;
  };
  const greeting = () => {
    const h = demoNow().getHours();
    if (h < 5) return "夜深了";
    if (h < 11) return "早上好";
    if (h < 13) return "中午好";
    if (h < 18) return "下午好";
    return "晚上好";
  };
  const dateLabel = () => {
    const d = demoNow();
    const week = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"][d.getDay()];
    return `${d.getMonth() + 1}月${d.getDate()}日 · ${week}`;
  };

  const chatById = (id) => DATA.chats.find((c) => c.id === id);
  const leadById = (id) => DATA.leads.find((l) => l.id === id);
  const leadByChat = (chatId) => DATA.leads.find((l) => l.chatId === chatId);
  const draftById = (id) => DATA.drafts.find((d) => d.id === id);
  const callById = (id) => DATA.calls.find((c) => c.id === id);
  const pendingDrafts = () => DATA.drafts.filter((d) => d.status === "pending");
  const pendingDraftForChat = (chatId) =>
    DATA.drafts.find((d) => d.chatId === chatId && d.status === "pending");
  const pendingForChat = (chatId) => pendingDraftForChat(chatId);
  const dueLeads = () =>
    DATA.leads
      .filter((l) => l.dueOffset <= 0)
      .sort((a, b) => a.dueOffset - b.dueOffset || b.score - a.score);
  const unreadTotal = () => DATA.chats.reduce((n, c) => n + (c.unread || 0), 0);
  const outboxCount = () => {
    let n = 0;
    Object.values(DATA.messages).forEach((arr) =>
      arr.forEach((m) => {
        if (m.ack === "queued") n += 1;
      })
    );
    return n;
  };
  const topScreen = () => {
    if (!ui.screens.length) return null;
    return ui.screens[ui.screens.length - 1].spec;
  };

  function emptyArt() {
    return `<svg class="empty-art" viewBox="0 0 156 104" fill="none" aria-hidden="true">
      <path d="M18 86C24 42 48 24 78 24s54 18 60 62" stroke="#007d63" stroke-width="2.4" stroke-linecap="round"/>
      <path d="M38 86h80" stroke="#10241d" stroke-opacity=".14" stroke-width="1.4" stroke-linecap="round"/>
      <circle cx="18" cy="86" r="4" fill="#007d63"/>
      <circle cx="138" cy="86" r="4" fill="#007d63"/>
      <rect x="49" y="35" width="63" height="37" rx="12" fill="#fcfefa" stroke="#10241d" stroke-opacity=".16"/>
      <path d="M60 47h28M60 56h18" stroke="#10241d" stroke-opacity=".34" stroke-width="2" stroke-linecap="round"/>
      <rect x="93" y="55" width="40" height="28" rx="11" fill="#dff2e8" stroke="#007d63" stroke-opacity=".22"/>
      <path d="M103 64h17M103 72h10" stroke="#005b47" stroke-opacity=".72" stroke-width="2" stroke-linecap="round"/>
      <circle cx="80" cy="14" r="2.5" fill="#b54d19"/>
    </svg>`;
  }

  /* ————————————————————————————————
     inbox
  ———————————————————————————————— */
  function bridgeChip() {
    if (ui.offline) {
      return `<span class="bridge-chip off"><i class="dot"></i>${PREVIEW_MODE ? "演示桥接 · 模拟离线" : "桥接器离线"}</span>`;
    }
    return `<span class="bridge-chip"><i class="dot"></i>${PREVIEW_MODE ? "演示桥接 · 模拟在线" : "桥接器在线"} <b class="mono">${DATA.bridge.rtt} ms</b></span>`;
  }

  function previewBanner() {
    if (!PREVIEW_MODE) return "";
    return REAL_BRIDGE
      ? `<div class="preview-banner">${ic("shield")}<span><b>真实桥接 v${esc(APP_VERSION)}</b> · 扫码 / 桥内消息为真；主消息页仍为演示</span></div>`
      : `<div class="preview-banner">${ic("shield")}<span><b>设计预览 v${esc(APP_VERSION)}</b> · 演示数据，尚未接入真实 WhatsApp 桥</span></div>`;
  }

  function topbar() {
    return `<header class="topbar">
      <button class="brand" type="button" data-action="go-tab" data-tab="inbox" aria-label="Ctomall 首页">
        <span class="brand-mark">${ic("bridge")}</span>
        <span class="brand-word">Ctomall</span>
        <span class="brand-ai">AI</span>
      </button>
      <div class="top-actions">
        <button class="icon-btn" type="button" data-action="open-search" aria-label="搜索会话">${ic("search")}</button>
        <button class="profile-btn" type="button" data-action="go-tab" data-tab="me" aria-label="打开我的">${avatar(DATA.account.initials, "forest")}</button>
      </div>
    </header>`;
  }

  function offlineBanner() {
    if (!ui.offline) return "";
    return `<div class="offline-banner" role="status">
      ${ic("wifi-off")}
      <div><b>桥接器未连接。</b> 这里是最近一次同步的数据；新消息暂时不会到达，发送会进入待发队列。</div>
    </div>`;
  }

  function visibleChats() {
    const f = ui.chatFilter;
    const priority = (c) => {
      const d = pendingDraftForChat(c.id);
      const l = leadByChat(c.id);
      return (d ? 100 : 0) + (l && l.dueOffset <= 0 ? 30 : 0) + (l ? l.score : 0) + (c.unread ? 5 : 0);
    };
    return DATA.chats
      .filter((c) => (f === "archived" ? c.archived : !c.archived))
      .filter((c) => {
        if (f === "unread") return c.unread > 0;
        if (f === "hot") return c.intent >= 75;
        if (f === "pending") return Boolean(pendingDraftForChat(c.id));
        return true;
      })
      .sort((a, b) => priority(b) - priority(a));
  }

  function chatRow(c) {
    const d = pendingDraftForChat(c.id);
    const tags = [`<span class="tag ${c.tagTone}">${esc(c.tag)}</span>`];
    if (d) tags.push(`<span class="tag needs">AI 草稿</span>`);
    const badge = c.unread ? `<span class="unread" aria-label="${c.unread} 条未读">${c.unread}</span>` : "";
    const label = `${c.name}${c.unread ? `，${c.unread} 条未读` : ""}${d ? "，有 AI 草稿待确认" : ""}`;
    return `<button class="chat-row${c.unread ? " has-unread" : ""}" type="button" data-action="open-chat" data-chat="${c.id}" aria-label="${esc(label)}">
      ${avatar(c.avatar, c.tone)}
      <span class="chat-main">
        <span class="chat-name">${esc(c.name)}</span>
        <span class="chat-snip">${esc(c.preview)}</span>
        <span class="chat-tags">${tags.join("")}</span>
      </span>
      <span class="chat-aside">
        <span class="chat-time">${esc(c.time)}</span>
        ${badge}
      </span>
    </button>`;
  }

  function renderInbox() {
    const pending = pendingDrafts();
    const due = dueLeads();
    const overdue = due.filter((l) => l.dueOffset < 0).length;
    const allChats = DATA.chats.filter((c) => !c.archived);
    let title;
    let primaryCta;

    if (pending.length > 0) {
      title = `<span class="num">${pending.length}</span> 条 AI 草稿，<br>等你过目。`;
      primaryCta = `<button class="btn primary" type="button" data-action="go-tab" data-tab="ai">打开审阅台 ${ic("arrow-right")}</button>`;
    } else if (allChats.length > 0) {
      title = `<span class="soft">草稿都处理完了。<br>下一封询盘，AI 接着替你打草稿。</span>`;
      primaryCta = `<button class="btn primary" type="button" data-action="go-tab" data-tab="leads">查看今天该跟进 ${ic("arrow-right")}</button>`;
    } else {
      title = `先配对 WhatsApp，<br>把第一条询盘接进来。`;
      primaryCta = `<button class="btn primary" type="button" data-action="go-tab" data-tab="me">去连接桥接器 ${ic("arrow-right")}</button>`;
    }

    const dueSentence =
      due.length > 0
        ? `还有 <b>${due.length} 位客户</b>等你跟进${overdue ? `，其中 <b>${overdue} 位已逾期</b>` : ""}。`
        : "今天没有到期的跟进。";
    const dueLink =
      due.length > 0
        ? `<button class="text-btn" type="button" data-action="go-tab" data-tab="leads">看 ${due.length} 位到期跟进 ${ic("arrow-right")}</button>`
        : "";

    const filterDefs = [
      ["all", "全部"],
      ["unread", "未读"],
      ["hot", "高意向"],
      ["pending", "待确认"],
      ["archived", "已归档"]
    ];
    const chips = filterDefs
      .map(
        ([key, label]) =>
          `<button class="chip${ui.chatFilter === key ? " on" : ""}" type="button" data-action="set-chat-filter" data-filter="${key}" aria-pressed="${ui.chatFilter === key}">${label}</button>`
      )
      .join("");
    const list = visibleChats();
    const listHtml = list.length
      ? `<div class="chat-list">${list.map(chatRow).join("")}</div>`
      : `<div class="empty">${emptyArt()}<h3>这里还没有会话</h3><p>换一个筛选看看，或回到「全部」。新的 WhatsApp 消息会通过桥接器出现在这里。</p><button class="btn soft" type="button" data-action="set-chat-filter" data-filter="all">查看全部会话</button></div>`;

    return `${topbar()}
      ${previewBanner()}
      ${offlineBanner()}
      <section class="hook" aria-labelledby="hookTitle">
        <div class="hook-meta">
          <span class="hook-date">${dateLabel()}</span>
          ${bridgeChip()}
        </div>
        <h1 class="hook-title" id="hookTitle">${title}</h1>
        <p class="hook-sub">${greeting()}，${esc(DATA.account.user)}。${dueSentence}</p>
        <div class="hook-actions">
          ${primaryCta}
          ${dueLink}
        </div>
        <span class="hook-note">${ic("shield")} AI 只起草，不替你发送。</span>
      </section>
      <div class="rail" role="group" aria-label="筛选会话">${chips}</div>
      <div class="section-head">
        <h2>会话</h2>
        <span class="section-meta">智能排序${list.length ? ` · ${list.length}` : ""}</span>
      </div>
      ${listHtml}
      <div class="sync-note">${ic("lock")} 消息通过本机 whatsapp-rust 桥接器同步 · 端到端加密由协议提供</div>`;
  }

  /* ————————————————————————————————
     AI review tab
  ———————————————————————————————— */
  function reviewCard(d) {
    const c = chatById(d.chatId);
    return `<article class="review-card" aria-label="待审草稿：${esc(c.name)} ${esc(d.title)}">
      <div class="review-top">
        ${avatar(c.avatar, c.tone, "sm")}
        <div class="review-person"><strong>${esc(c.name)}</strong><span>${esc(d.intentLabel)} · ${esc(d.wait)}</span></div>
        <span class="pill needs">等你确认</span>
      </div>
      <h3 class="review-title">${esc(d.title)}</h3>
      <div class="review-body">${esc(d.body)}</div>
      <div class="review-risk">${ic("shield")}<span>${esc(d.risk)}</span></div>
      <div class="review-links">
        <button class="text-btn" type="button" data-action="view-evidence" data-draft="${d.id}">${ic("file")} 查看 ${d.evidence.length} 个依据</button>
        <span class="review-wait">${d.edited ? "已手动修改" : "AI 草稿 · 未发送"}</span>
      </div>
      <div class="review-actions">
        <button class="btn down-ghost tiny" type="button" data-action="reject-draft" data-draft="${d.id}">拒绝</button>
        <button class="btn ghost tiny" type="button" data-action="edit-draft" data-draft="${d.id}">修改</button>
        <button class="btn primary" type="button" data-action="approve-draft" data-draft="${d.id}">${ic("send")} 批准并发送</button>
      </div>
    </article>`;
  }

  function queueRow(d) {
    const c = chatById(d.chatId);
    return `<button class="queue-row" type="button" data-action="open-chat" data-chat="${c.id}" aria-label="审阅 ${esc(c.name)} 的${esc(d.title)}">
      ${avatar(c.avatar, c.tone, "sm")}
      <span class="queue-main">
        <span class="queue-title">${esc(d.title)} <span class="pill needs">待确认</span></span>
        <span class="queue-sub">${esc(c.name)} · ${esc(d.wait)} · ${d.evidence.length} 个依据</span>
      </span>
      ${ic("chevron-right")}
    </button>`;
  }

  function runStateLabel(state) {
    if (state === "done") return "已完成";
    if (state === "partial") return "部分完成";
    if (state === "failed") return "失败";
    if (state === "stopped") return "已停止";
    if (state === "running") return "进行中";
    return state;
  }

  function runRow(r) {
    const iconName = r.kind === "draft" ? "edit" : r.kind === "call" ? "phone" : "chat";
    return `<button class="run-row" type="button" data-action="open-run" data-run="${r.id}" aria-label="查看运行回执：${esc(r.title)}">
      <span class="run-ico ${r.state}">${ic(iconName)}</span>
      <span class="run-main">
        <span class="run-title">${esc(r.title)}</span>
        <span class="run-sub">${esc(r.at)} · ${esc(r.summary)}</span>
      </span>
      <span class="run-right">
        <span class="run-state ${r.state}">${runStateLabel(r.state)}</span>
        <span class="run-cost">${esc(r.cost)} · ${esc(r.tokens)} tok</span>
      </span>
    </button>`;
  }

  function budgetCard() {
    const u = DATA.usage;
    const pct = Math.min(100, Math.round((u.spent / u.budget) * 100));
    return `<button class="budget-card" type="button" data-action="open-sheet" data-sheet="usage" aria-label="查看本月 AI 用量">
      <span class="budget-top">
        <span><span class="budget-kicker">${esc(u.month)} AI 用量</span>
        <span class="budget-amount">¥${u.spent.toFixed(2)} <small>/ ¥${u.budget.toFixed(2)}</small></span></span>
        ${ic("receipt")}
      </span>
      <span class="budget-bar"><i style="width:${pct}%"></i></span>
      <span class="budget-foot"><span>草稿 ${u.drafts} 条 · 请求 ${u.requests} 次</span><span>${pct}% · 每次运行都留回执</span></span>
    </button>`;
  }

  function renderAI() {
    const pending = pendingDrafts();
    const working = DATA.activeRun.state === "running";
    const pendingSub = pending.length
      ? `${pending.length} 条草稿等你看${working ? "，1 个分析在跑" : ""}。`
      : `草稿已清空${working ? "，1 个分析在跑" : ""}。`;
    const runStrip = `<button class="run-strip${working ? "" : " stopped"}" type="button" data-action="open-run" data-run="active" aria-label="查看当前 AI 运行">
      <i class="live-dot"></i>
      <span class="run-copy">
        <strong>${working ? "Peshawari Kitchen · 正在生成样品回复" : "已停止 · Peshawari Kitchen 的样品回复"}</strong>
        <span>${working ? "步骤 3 / 4 · 已用 8 秒 · 可随时停止" : "已保留 3 步结果 · 未发送任何内容"}</span>
      </span>
      ${ic("chevron-right", "chev")}
    </button>`;
    const queue = pending.length
      ? `${reviewCard(pending[0])}${pending.length > 1 ? `<div class="queue-list">${pending.slice(1).map(queueRow).join("")}</div>` : ""}`
      : `<div class="empty">${emptyArt()}<h3>草稿都处理完了。</h3><p>新的消息会在这里变成待审草稿。AI 不会自己发送任何内容。</p><button class="btn soft" type="button" data-action="go-tab" data-tab="leads">查看今天该跟进的客户 ${ic("arrow-right")}</button></div>`;
    return `<div class="page-head">
      <div class="ai-title-row">
        <div><p class="kicker">AI 审阅</p><h1 class="page-title">你点头，才算数。</h1></div>
        <div class="ai-head-actions"><button class="icon-btn" type="button" data-action="open-sheet" data-sheet="airules" aria-label="AI 回复规则">${ic("sliders")}</button></div>
      </div>
      <p class="page-sub">${pendingSub}每次外部发送都会先停在这里。</p>
    </div>
    ${runStrip}
    <div class="section-head"><h2>等你决定 <span class="count-pill">${pending.length}</span></h2><span class="section-meta">按意向优先</span></div>
    ${queue}
    <div class="section-head"><h2>运行记录</h2><span class="section-meta">含回执</span></div>
    <div class="history-list">${DATA.runs.map(runRow).join("")}</div>
    ${budgetCard()}`;
  }

  /* ————————————————————————————————
     calls tab
  ———————————————————————————————— */
  function callHero(c) {
    const todos = c.todos.slice(0, 2).join("；");
    return `<button class="call-hero" type="button" data-action="open-call" data-call="${c.id}" aria-label="查看 ${esc(c.name)} 的通话摘要">
      <span class="call-hero-top">
        <span class="pill needs">摘要待确认</span>
        <span class="call-hero-meta">${esc(c.timeLabel)} · ${c.direction === "out" ? "外呼" : "来电"} · ${esc(c.durationLabel)}</span>
      </span>
      <span class="call-person">
        ${avatar(c.avatar, c.tone, "sm")}
        <span class="call-person-main"><strong>${esc(c.name)}</strong><span>${esc(c.number)}</span></span>
        ${ic("chevron-right")}
      </span>
      <span class="call-quote">“${esc(c.quote)}”</span>
      <span class="call-todos">${ic("check")}<span><b>${c.todos.length} 条待办</b> · ${esc(todos)}</span></span>
    </button>`;
  }

  function callRow(c) {
    const dirIcon = c.direction === "out" ? "arrow-up-right" : c.direction === "missed" ? "phone" : "arrow-down-left";
    const summaryLine =
      c.summaryState === "none"
        ? c.direction === "missed"
          ? "未接来电 · 未生成摘要"
          : "未开启转写 · 无摘要"
        : c.summary;
    return `<button class="call-row" type="button" data-action="open-call" data-call="${c.id}" aria-label="${esc(c.name)} ${esc(c.timeLabel)} ${c.direction === "missed" ? "未接来电" : "通话"}">
      <span class="call-dir ${c.direction === "missed" ? "missed" : ""}">${ic(dirIcon)}</span>
      <span class="call-main">
        <strong>${esc(c.name)}</strong>
        <span>${esc(summaryLine)}</span>
      </span>
      <span class="call-side">${esc(c.timeLabel)}<br>${esc(c.durationLabel)}</span>
    </button>`;
  }

  function renderCalls() {
    const calls = DATA.calls;
    const pending = calls.filter((c) => c.summaryState === "pending");
    const hero = pending[0] || null;
    const showHero = hero && ui.callFilter === "all";
    const filterCalls = calls.filter((c) => {
      if (ui.callFilter === "missed") return c.direction === "missed";
      if (ui.callFilter === "summary") return c.summaryState !== "none";
      return true;
    });
    const rest = showHero ? filterCalls.filter((c) => c.id !== hero.id) : filterCalls;
    const filters = [
      ["all", "全部"],
      ["missed", "未接"],
      ["summary", "有摘要"]
    ];
    const chips = filters
      .map(
        ([key, label]) =>
          `<button class="chip${ui.callFilter === key ? " on" : ""}" type="button" data-action="set-call-filter" data-filter="${key}" aria-pressed="${ui.callFilter === key}">${label}</button>`
      )
      .join("");
    const sub = pending.length
      ? `有 ${pending.length} 条摘要等你确认。最近同步了 ${calls.length} 通电话。`
      : `最近同步了 ${calls.length} 通电话。摘要需双方同意才会生成。`;
    return `<div class="page-head">
      <p class="kicker">通话</p>
      <h1 class="page-title">每通电话，<br>都留下下一步。</h1>
      <p class="page-sub">${sub}</p>
    </div>
    ${showHero ? callHero(hero) : ""}
    <div class="rail" role="group" aria-label="筛选通话">${chips}</div>
    <div class="section-head"><h2>最近通话</h2><span class="section-meta">由桥接器同步 · ${calls.length} 条</span></div>
    ${rest.length ? `<div class="call-list">${rest.map(callRow).join("")}</div>` : `<div class="empty">${emptyArt()}<h3>没有符合条件的通话</h3><p>换一个筛选看看。通话记录会从已配对的手机同步到这里。</p><button class="btn soft" type="button" data-action="set-call-filter" data-filter="all">查看全部通话</button></div>`}
    <div class="sync-note">${ic("lock")} 通话记录来自 WhatsApp 多设备同步 · 摘要仅在双方同意后生成</div>`;
  }

  /* ————————————————————————————————
     leads tab
  ———————————————————————————————— */
  function leadValueText(l) {
    return l.valueUsd ? `预计 <b>${esc(l.valueLabel)}</b>` : "金额待确认";
  }

  function leadCard(l) {
    const c = chatById(l.chatId);
    const duePill =
      l.dueOffset < 0
        ? `<span class="pill needs">逾期 ${Math.abs(l.dueOffset)} 天</span>`
        : l.dueOffset === 0
          ? `<span class="pill needs">${esc(l.dueLabel)}</span>`
          : `<span class="pill muted">${esc(l.dueLabel)}</span>`;
    return `<button class="lead-card${l.dueOffset < 0 ? " overdue" : ""}" type="button" data-action="open-lead" data-lead="${l.id}" aria-label="${esc(l.name)}，${esc(l.scoreLabel)}，${esc(l.nextAction)}">
      <span class="lead-top">
        ${avatar(c.avatar, c.tone, "sm")}
        <span class="lead-id"><strong>${esc(l.name)}</strong><span>${esc(l.country)} · ${esc(l.company)}</span></span>
        <span class="lead-score"><b>${l.score}</b><span>${esc(l.scoreLabel)}</span></span>
      </span>
      <span class="lead-next">
        <span class="lead-next-main">
          <span class="lead-next-label">下一步</span>
          <p>${esc(l.nextAction)}</p>
        </span>
        ${duePill}
      </span>
      <span class="lead-foot">
        <span class="tag neutral">${esc(l.stage)}</span>
        <span>${leadValueText(l)}</span>
        <span>· ${esc(l.waitLabel)}</span>
      </span>
    </button>`;
  }

  function leadsForFilter(filter) {
    return DATA.leads
      .filter((l) => {
        if (filter === "due") return l.dueOffset <= 0;
        if (filter === "quote") return l.stageKey === "quote";
        if (filter === "sample") return l.stageKey === "sample";
        return true;
      })
      .sort((a, b) => a.dueOffset - b.dueOffset || b.score - a.score);
  }

  function renderLeads() {
    const due = dueLeads();
    const overdue = due.filter((l) => l.dueOffset < 0).length;
    const today = due.filter((l) => l.dueOffset === 0).length;
    const title = due.length ? `今天，先跟进<br>这 ${due.length} 位。` : `今天没有<br>到期的跟进。`;
    const sub = due.length
      ? `${today} 位今天到期${overdue ? `，${overdue} 位已逾期` : ""}。按「到期 + AI 意向」排序，原话都在客户档案里。`
      : "可以去看看全部客户，或者等下一封询盘进来。";
    const filters = [
      ["due", "待跟进"],
      ["quote", "报价中"],
      ["sample", "样品"],
      ["all", "全部"]
    ];
    const chips = filters
      .map(
        ([key, label]) =>
          `<button class="chip${ui.leadFilter === key ? " on" : ""}" type="button" data-action="set-lead-filter" data-filter="${key}" aria-pressed="${ui.leadFilter === key}">${label}<span class="chip-n">${leadsForFilter(key).length}</span></button>`
      )
      .join("");
    const list = leadsForFilter(ui.leadFilter);
    return `<div class="page-head">
      <p class="kicker">客户</p>
      <h1 class="page-title">${title}</h1>
      <p class="page-sub">${sub}</p>
    </div>
    <div class="rail" role="group" aria-label="按阶段筛选客户">${chips}</div>
    <div class="section-head"><h2>${ui.leadFilter === "due" ? "到期队列" : "客户线索"}</h2><span class="section-meta">${list.length} 位</span></div>
    ${list.length ? `<div class="lead-list">${list.map(leadCard).join("")}</div>` : `<div class="empty">${emptyArt()}<h3>这一栏暂时没有客户</h3><p>换一个阶段看看，或等待 AI 从新消息里识别出下一步。</p><button class="btn soft" type="button" data-action="set-lead-filter" data-filter="all">查看全部客户</button></div>`}
    <div class="sync-note">${ic("shield")} 评分只是提示，来自客户原话与行为信号 · 你可以不同意它</div>`;
  }

  /* ————————————————————————————————
     me tab
  ———————————————————————————————— */
  function menuRow(iconName, title, sub, sheetName) {
    return `<button class="menu-row" type="button" data-action="open-sheet" data-sheet="${sheetName}">
      <span class="menu-ico">${ic(iconName)}</span>
      <span class="menu-main"><strong>${title}</strong><span>${sub}</span></span>
      ${ic("chevron-right")}
    </button>`;
  }

  function renderMe() {
    const outbox = outboxCount();
    const online = !ui.offline;
    const u = DATA.usage;
    return `<div class="page-head">
      <div class="me-page-head"><div><p class="kicker">我的</p><h1 class="page-title">信任，<br>要看得见。</h1></div></div>
      <p class="page-sub">桥接器还活着吗？数据去哪了？AI 花了多少？都在这里。</p>
    </div>
    <section class="account-card" aria-label="当前账号">
      ${avatar(DATA.account.initials, "forest", "lg")}
      <div class="account-main">
        <strong>${esc(DATA.account.name)}</strong>
        <span>${esc(DATA.account.handle)} · ${esc(DATA.account.phone)}</span>
      </div>
      <span class="pill green">业务账号</span>
    </section>
    <button class="bridge-card" type="button" data-action="open-sheet" data-sheet="bridge" aria-label="查看 whatsapp-rust 桥接器诊断">
      <span class="bridge-card-top">
        <span class="bridge-card-icon">${ic("bridge")}</span>
        <span class="bridge-card-title"><strong>whatsapp-rust 桥接器${PREVIEW_MODE ? " · 预览" : ""}</strong><span>${esc(DATA.bridge.version)} · ${esc(DATA.bridge.mode)}</span></span>
        <span class="bridge-card-status${online ? "" : " off"}"><i class="dot"></i>${online ? (PREVIEW_MODE ? "演示在线" : "在线") : (PREVIEW_MODE ? "演示离线" : "已断开")}</span>
      </span>
      <span class="bridge-stats">
        <span class="bridge-stat"><span>已配对设备</span><b>1</b></span>
        <span class="bridge-stat"><span>待发队列</span><b>${outbox}</b></span>
        <span class="bridge-stat"><span>同步游标</span><b>#${fmtInt(DATA.bridge.cursor)}</b></span>
      </span>
    </button>
    <div class="menu-group">
      <p class="menu-title">WhatsApp 真实桥接</p>
      <div class="menu-card">
        <button class="menu-row" type="button" data-action="open-live-bridge">
          <span class="menu-ico">${ic("bridge")}</span>
          <span class="menu-main"><strong>连接真实 WhatsApp</strong><span>${REAL_BRIDGE ? "内嵌 Rust 桥 · 真实扫码二维码 / 连接状态" : "仅 Android APK 内可用 · 浏览器为演示"}</span></span>
          ${ic("chevron-right")}
        </button>
        <button class="menu-row" type="button" data-action="open-real-inbox">
          <span class="menu-ico">${ic("chat")}</span>
          <span class="menu-main"><strong>真实消息（桥内）</strong><span>${REAL_BRIDGE ? "读本机桥 /api/chats · /api/messages" : "仅 Android APK 内可用 · 浏览器为演示"}</span></span>
          ${ic("chevron-right")}
        </button>
      </div>
    </div>
    <div class="menu-group">
      <p class="menu-title">AI 与数据</p>
      <div class="menu-card">
        ${menuRow("chat", "真实 AI 网关", "OpenAI 兼容 · endpoint / model / key", "realai")}
        ${menuRow("receipt", "AI 运行回执", "生成 / 批准 / 拒绝 · 本机留档", "airuns")}
        ${menuRow("sliders", "AI 回复规则", "发送前必须由我确认", "airules")}
        ${menuRow("receipt", "本月用量", `¥${u.spent.toFixed(2)} / ¥${u.budget.toFixed(2)} · 每次运行留回执`, "usage")}
        ${menuRow("lock", "数据与隐私", "凭据留在本机 · AI 最小上下文", "privacy")}
      </div>
    </div>
    <div class="menu-group">
      <p class="menu-title">应用</p>
      <div class="menu-card">
        ${menuRow("bridge", "关于这个原型", "v0.2 · 真实桥接 + 演示会话", "about")}
        <button class="menu-row" type="button" data-action="check-update">
          <span class="menu-ico">${ic("refresh")}</span>
          <span class="menu-main"><strong>检查更新</strong><span>v${esc(APP_VERSION)} · GitHub 在线升级</span></span>
          ${ic("chevron-right")}
        </button>
      </div>
    </div>
    <p class="me-footnote"><b>非官方协议提示：</b>whatsapp-rust 是非官方协议实现，可能违反 Meta 服务条款并带来账号被限制的风险。请使用业务专用号，控制发送频率，不群发、不骚扰。正式上线前需完成合规评估。</p>`;
  }

  /* ————————————————————————————————
     chat screen
  ———————————————————————————————— */
  function msgHtml(m) {
    let meta = esc(m.time);
    if (m.dir === "out") {
      const ack = m.ack || "read";
      if (ack === "queued") {
        meta += ` <span class="tick-queued">待发</span><span class="tick-queued">${ic("clock")}</span>`;
      } else if (ack === "sending") {
        meta += ` <span class="tick-sending">${ic("clock")}</span>`;
      } else if (ack === "delivered") {
        meta += ` ${ic("check-check")}`;
      } else {
        meta += ` <span class="tick-read">${ic("check-check")}</span>`;
      }
    }
    const translation = m.translation
      ? `<div class="translation"><span class="tr-label">AI 译</span>${esc(m.translation)}</div>`
      : "";
    return `<div class="msg ${m.dir}">
      <div class="bubble">${esc(m.body)}<span class="bmeta">${meta}</span></div>
      ${translation}
    </div>`;
  }

  function securityFlagHtml(chat) {
    const f = chat.flag;
    if (!f) return "";
    return `<div class="security-flag" role="note" aria-label="安全提醒：已折叠一条疑似钓鱼消息">
      <div class="sf-head">${ic("shield-alert")}已折叠 1 条疑似钓鱼消息<span class="pill down">安全提醒</span></div>
      <p>这条消息冒充 WhatsApp 官方，用“24 小时内验证否则封号”逼你点链接。官方不会用普通聊天这样通知你。</p>
      <button class="text-btn" type="button" data-action="toggle-flag" data-chat="${chat.id}">${f.open ? "收起原文" : "查看原文（链接已移除）"}</button>
      ${f.open ? `<div class="sf-original">${esc(f.original)}<br><span class="sf-removed">可疑链接已移除，不可点击：${esc(f.linkLabel).replace(/^https?:\/\//, "")}</span></div>` : ""}
      <p class="sf-foot">AI 判断 · 依据：冒充官方身份 + 紧迫威胁 + 可疑外部链接。不确定时，请直接在 WhatsApp「设置 → 已关联的设备」检查。</p>
    </div>`;
  }

  function aiDraftCard(d) {
    const tones = d.toneNames || ["稳妥", "推进", "简短"];
    const toneButtons = tones
      .map(
        (name, i) =>
          `<button class="tone-btn${i === d.variantIndex ? " on" : ""}" type="button" data-action="set-tone" data-draft="${d.id}" data-tone="${i}" aria-pressed="${i === d.variantIndex}"><span>${esc(name)}</span></button>`
      )
      .join("");
    return `<section class="ai-card" aria-label="AI 草稿，等待你确认">
      <div class="ai-card-head">
        <span class="ai-mark">${ic("bridge")}</span>
        <span class="ai-kicker">AI 草稿 · ${esc(d.title)}</span>
        <span class="pill needs">待你确认</span>
      </div>
      <div class="tone-row" role="group" aria-label="选择回复口吻">
        ${toneButtons}
        <span class="tone-hint">${d.edited ? "已手动修改" : "点一下换口吻"}</span>
      </div>
      <div class="ai-draft-body" tabindex="0">${esc(d.body)}</div>
      <div class="ai-risk">${ic("shield")}<span>${esc(d.risk)}</span></div>
      <div class="ai-card-actions">
        <button class="btn ghost" type="button" data-action="edit-draft" data-draft="${d.id}">修改</button>
        <button class="btn ghost" type="button" data-action="view-evidence" data-draft="${d.id}">依据 · ${d.evidence.length}</button>
        <button class="btn primary" type="button" data-action="approve-draft" data-draft="${d.id}">${ic("send")} 发送</button>
      </div>
    </section>`;
  }

  function chatTemplate(chatId) {
    const c = chatById(chatId);
    if (!c) return `<div class="screen-wrap"><div class="empty"><h3>会话不存在</h3></div></div>`;
    const draft = pendingDraftForChat(chatId);
    const msgs = DATA.messages[chatId] || [];
    const insight = c.insight
      ? `<button class="insight-bar" type="button" data-action="open-sheet" data-sheet="insight" data-chat="${c.id}" aria-label="查看客户脉搏">
          <span class="insight-kicker">客户脉搏</span>
          <span class="insight-text">${esc(c.insight)}</span>
          <span class="insight-more">为什么</span>
          ${ic("chevron-right")}
        </button>`
      : "";
    return `<div class="screen-wrap">
      <header class="chat-head">
        <button class="icon-btn" type="button" data-action="back-screen" aria-label="返回">${ic("back")}</button>
        ${avatar(c.avatar, c.tone, "sm")}
        <div class="chat-head-info"><strong>${esc(c.name)}</strong><span>${esc(c.subtitle)}</span></div>
        <button class="icon-btn" type="button" data-action="open-sheet" data-sheet="contact" data-chat="${c.id}" aria-label="会话信息">${ic("more")}</button>
      </header>
      ${insight}
      <div class="chat-scroll" id="chatScroll">
        <div class="date-chip"><span>${esc(c.dayChip || "今天")}</span></div>
        ${msgs.map(msgHtml).join("")}
        ${securityFlagHtml(c)}
        <div class="e2e-note">${ic("lock")} 端到端加密 · 由本机 whatsapp-rust 桥接器同步</div>
      </div>
      <div class="composer-zone">
        ${draft ? aiDraftCard(draft) : ""}
        <form class="composer" data-form="composer" data-chat="${chatId}" autocomplete="off">
          <button class="icon-btn" type="button" data-action="open-sheet" data-sheet="attach" aria-label="添加附件">${ic("plus")}</button>
          <input type="text" id="composerInput" name="message" placeholder="${draft ? "或者自己写一条…" : "输入消息…"}" maxlength="2000" aria-label="输入消息">
          <button class="send-btn" type="submit" aria-label="发送消息" disabled>${ic("send")}</button>
        </form>
      </div>
    </div>`;
  }

  /* ————————————————————————————————
     lead detail screen
  ———————————————————————————————— */
  function duePillFor(l) {
    if (l.dueOffset < 0) return `<span class="pill needs">已逾期 ${Math.abs(l.dueOffset)} 天</span>`;
    if (l.dueOffset === 0) return `<span class="pill needs">${esc(l.dueLabel)} 到期</span>`;
    return `<span class="pill muted">${esc(l.dueLabel)}</span>`;
  }

  function leadTemplate(leadId) {
    const l = leadById(leadId);
    if (!l) return `<div class="screen-wrap"><div class="empty"><h3>客户不存在</h3></div></div>`;
    const c = chatById(l.chatId);
    const tags = (c.labels || []).map((t) => `<span class="tag green">${esc(t)}</span>`).join("");
    const signals = l.signals
      .map((s) => `<div class="signal-item">${ic("check")}<span>${esc(s)}</span></div>`)
      .join("");
    const timeline = l.timeline
      .map(
        (t) =>
          `<li class="tl-item"><span class="tl-dot"></span><div class="tl-main"><span>${esc(t.when)}</span><p>${esc(t.text)}</p></div></li>`
      )
      .join("");
    return `<div class="screen-wrap">
      <header class="screen-head">
        <button class="icon-btn" type="button" data-action="back-screen" aria-label="返回">${ic("back")}</button>
        <div class="screen-head-title"><strong>客户档案</strong><span>${esc(l.country)} · ${esc(l.company)}</span></div>
        <span style="width:44px" aria-hidden="true"></span>
      </header>
      <div class="screen-scroll lead-detail-scroll">
        <div class="lead-hero">
          ${avatar(c.avatar, c.tone, "lg")}
          <div class="lead-hero-main"><h1>${esc(l.name)}</h1><p>${esc(l.country)} · ${esc(l.company)}</p></div>
          <div class="score-block"><b>${l.score}</b><span>${esc(l.scoreLabel)}</span></div>
        </div>
        <div class="lead-tags">${tags}</div>
        <div class="deal-grid">
          <div class="deal-cell"><span>预计金额</span><b class="money">${esc(l.valueLabel)}</b></div>
          <div class="deal-cell"><span>阶段</span><b>${esc(l.stage)}</b></div>
          <div class="deal-cell"><span>下次跟进</span><b>${l.dueOffset < 0 ? `逾期 ${Math.abs(l.dueOffset)} 天` : esc(l.dueLabel)}</b></div>
        </div>
        <section class="detail-card" aria-label="AI 评分依据">
          <h2>为什么这么判断</h2>
          <p class="card-sub">来自客户原话与行为，不是猜的。</p>
          <div class="signal-list">${signals}</div>
          <div class="quote-block">“${esc(l.quote.text)}”<span>${esc(l.quote.source)}</span></div>
        </section>
        <section class="next-card" aria-label="建议下一步">
          <p class="kicker">建议的下一步</p>
          <p>${esc(l.nextAction)}</p>
          <div class="next-meta">${duePillFor(l)}<span>AI 建议 · 你可以改</span></div>
          <button class="btn primary block" type="button" data-action="lead-to-chat" data-chat="${l.chatId}">${ic("chat")} 去聊天</button>
        </section>
        <h2 class="detail-heading">最近发生</h2>
        <ol class="timeline">${timeline}</ol>
        <p class="sheet-note">这个客户档案与 AI 评分保存在本机；不会因为模型重算而丢掉你的手工修改。</p>
      </div>
    </div>`;
  }

  /* ————————————————————————————————
     search screen
  ———————————————————————————————— */
  function searchResultsHTML() {
    const q = ui.searchQuery.trim().toLowerCase();
    if (!q) {
      return `<p class="search-label">试试这些</p>
        <div class="search-recent">
          ${["Ayesha", "报价", "样品", "12/28", "目录"].map((s) => `<button class="chip" type="button" data-action="search-chip" data-q="${esc(s)}">${esc(s)}</button>`).join("")}
        </div>
        <p class="search-empty">搜索会话名称、消息原文或中文译文。输入时只查这台手机上的数据。</p>`;
    }
    const chatHits = DATA.chats.filter((c) =>
      `${c.name} ${c.subtitle} ${c.preview} ${c.labels.join(" ")}`.toLowerCase().includes(q)
    );
    const messageHits = [];
    DATA.chats.forEach((c) => {
      (DATA.messages[c.id] || []).forEach((m) => {
        const hay = `${m.body} ${m.translation || ""}`.toLowerCase();
        if (hay.includes(q)) messageHits.push({ chat: c, message: m });
      });
    });
    const chatHtml = chatHits.length
      ? `<p class="search-label">会话</p>${chatHits
          .map(
            (c) => `<button class="search-result" type="button" data-action="open-chat" data-chat="${c.id}">
              ${avatar(c.avatar, c.tone, "sm")}
              <span class="search-result-main"><strong>${esc(c.name)}</strong><span>${esc(c.subtitle)}</span></span>
              ${ic("chevron-right")}
            </button>`
          )
          .join("")}`
      : "";
    const msgHtmlHits = messageHits.length
      ? `<p class="search-label">消息 · ${messageHits.length}</p>${messageHits
          .slice(0, 8)
          .map(
            ({ chat, message }) => `<button class="search-result" type="button" data-action="open-chat" data-chat="${chat.id}">
              ${avatar(chat.avatar, chat.tone, "xs")}
              <span class="search-result-main"><strong>${esc(chat.name)} · ${esc(message.time)}</strong><span>${esc(message.body)}</span></span>
              ${ic("chevron-right")}
            </button>`
          )
          .join("")}`
      : "";
    const none = `<div class="empty">${emptyArt()}<h3>没有找到「${esc(ui.searchQuery.trim())}」</h3><p>试试客户名、产品词或一句原话。</p></div>`;
    return `${chatHtml}${msgHtmlHits}${chatHits.length || messageHits.length ? "" : none}`;
  }

  function searchTemplate() {
    return `<div class="screen-wrap search-screen">
      <div class="search-top">
        <div class="search-top-row">
          <button class="icon-btn" type="button" data-action="back-screen" aria-label="关闭搜索">${ic("back")}</button>
          <div class="search-field">
            ${ic("search")}
            <input id="searchInput" type="search" placeholder="搜索会话或消息" value="${esc(ui.searchQuery)}" aria-label="搜索会话或消息" autocomplete="off" enterkeyhint="search">
          </div>
        </div>
      </div>
      <div class="screen-scroll search-body" id="searchResults">${searchResultsHTML()}</div>
    </div>`;
  }

  function updateSearchResults() {
    const el = document.getElementById("searchResults");
    if (el) el.innerHTML = searchResultsHTML();
  }

  /* ————————————————————————————————
     real whatsapp-rust bridge (v0.2)
     Real: pairing QR / connection status through the embedded Rust .so.
     Not yet: the H5 chats above are still demo data.
  ———————————————————————————————— */
  function liveStatusLabel(status, linked) {
    if (status === "open") return "已连接";
    if (status === "qr" || status === "pairing") return "等待扫码";
    if (status === "connecting") return linked ? "正在重连…" : "正在连接 WhatsApp…";
    if (typeof status === "string" && (status.startsWith("error") || status.startsWith("failed"))) return "连接失败";
    return "准备中…";
  }

  function liveBridgeTemplate() {
    const l = ui.live || {};
    const st = l.status || {};
    const wrap = l.session || {};
    const sess = wrap.session || {};
    const status = st.status || sess.status || "starting";
    const linked = Boolean(sess.linked) || status === "open";
    const hasQr = Boolean(l.qr);
    const label = liveStatusLabel(status, linked);
    const error = l.error || (wrap && wrap.error ? String(wrap.error) : "");
    const net = st.net || sess.net || "";
    const messages = st.messages != null ? st.messages : wrap.messages != null ? wrap.messages : 0;
    const chats = wrap.chats != null ? wrap.chats : "—";

    let desc;
    if (status === "open") {
      desc = "真实 WhatsApp 已连接。v0.3 的「真实消息（桥内）」页可直接读取桥的 /api/chats 与 /api/messages；历史同步 / 收发 / ACK 仍需真实账号验证。";
    } else if (hasQr) {
      desc = "这是 whatsapp-rust 真实生成的配对二维码，不是上面的演示二维码。用手机 WhatsApp 扫码；本页会自动刷新真实状态。";
    } else if (error) {
      desc = "真实桥接暂时没有返回有效状态：" + error;
    } else {
      desc = "正在启动内嵌 Rust 桥并请求真实二维码。首次启动可能需要几秒；请保持网络可用。";
    }

    const qrBlock = hasQr
      ? `<div class="live-qr-card">
          <div class="live-qr-frame"><img src="${esc(l.qr)}" alt="真实 WhatsApp 配对二维码"></div>
          <p class="live-qr-hint"><b>用手机 WhatsApp 扫这个真实二维码</b></p>
          <ol class="live-steps">
            <li><b>1</b><span>手机 WhatsApp → 设置 → 已关联的设备 → 连接设备</span></li>
            <li><b>2</b><span>扫描上方二维码（真实 QR，由本机 Rust 桥生成）</span></li>
            <li><b>3</b><span>保持手机与网络可用；本页约每 1.6 秒刷新真实状态</span></li>
          </ol>
        </div>`
      : status === "open"
        ? `<div class="live-qr-card live-connected-card">
            <span class="live-connected-badge">${ic("check")}</span>
            <h2>真实 WhatsApp 已连接</h2>
            <p>配对成功。v0.3 已加入「真实消息（桥内）」页读取桥的会话与消息；真实账号下的历史同步 / 收发 / ACK 仍需你扫码后验证。</p>
          </div>`
        : `<div class="live-qr-card live-waiting-card">
            <div class="live-qr-frame"><span class="spin-ring" aria-hidden="true"></span></div>
            <p class="live-qr-hint"><b>正在等待真实二维码…</b></p>
            <p class="live-wait-note">真实桥正在启动 / 连接 WhatsApp。保持网络可用，或点右上角刷新；如果长时间没有二维码，请查看下方原生回包。</p>
          </div>`;

    const raw = JSON.stringify({ status: st, session: wrap }, null, 2);
    return `<div class="screen-wrap">
      <header class="screen-head">
        <button class="icon-btn" type="button" data-action="back-screen" aria-label="返回">${ic("back")}</button>
        <div class="screen-head-title"><strong>真实桥接</strong><span>whatsapp-rust · 内嵌 Rust .so</span></div>
        <button class="icon-btn" type="button" data-action="live-refresh" aria-label="刷新真实桥接状态">${ic("refresh")}</button>
      </header>
      <div class="screen-scroll live-scroll">
        <div class="live-hero">
          <div class="live-status-line">
            <span class="live-status-dot ${status === "open" ? "ok" : status === "qr" || status === "pairing" ? "wait" : ""}"></span>
            <span class="live-status-text">${esc(label)}</span>
            <span class="pill ${linked ? "green" : "needs"}">${linked ? "已关联" : "待配对"}</span>
          </div>
          <h1 class="live-title">${esc(label)}</h1>
          <p class="page-sub">${esc(desc)}</p>
        </div>
        ${qrBlock}
        <div class="detail-card live-detail">
          <div class="bridge-kv">
            <dt>真实桥版本</dt><dd>${esc(l.version || "读取中…")}</dd>
            <dt>原生状态</dt><dd class="mono">${esc(status)}</dd>
            <dt>网络</dt><dd>${esc(net || "—")}</dd>
            <dt>本地存储</dt><dd>${esc((sess.storeKind || "—") + (sess.storeMode ? " · " + sess.storeMode : ""))}</dd>
            <dt>真实桥消息 / 会话</dt><dd class="mono">${esc(messages)} / ${esc(chats)}</dd>
          </div>
        </div>
        <button class="real-entry-btn" type="button" data-action="open-real-inbox">
          ${ic("chat")}
          <span><b>真实消息（桥内）</b><small>读本机桥 /api/chats · /api/messages · 尝试 /api/send</small></span>
          ${ic("arrow-right")}
        </button>
        <details class="live-raw">
          <summary>真实桥原生回包（状态）</summary>
          <pre>${esc(raw)}</pre>
        </details>
        <p class="live-note">${ic("shield")} 真实桥与演示数据严格分开：这里显示真实扫码、配对与连接状态；主消息页与 AI 仍用演示数据。「真实消息（桥内）」页从本机桥 /api/chats 读取，未登录时显示桥内测试种子，不代表真实账号消息。</p>
        <div class="sheet-actions">
          <button class="btn ghost" type="button" data-action="live-refresh">刷新状态</button>
          <button class="btn primary" type="button" data-action="back-screen">返回</button>
        </div>
      </div>
    </div>`;
  }

  function parseJsonSafe(raw) {
    try {
      return JSON.parse(String(raw));
    } catch (_) {
      return null;
    }
  }

  function refreshLiveBridge(force) {
    if (!REAL_BRIDGE) return;
    const prev = ui.live || {};
    const next = {
      status: prev.status || null,
      session: prev.session || null,
      qr: prev.qr || "",
      version: prev.version || "",
      error: "",
      sig: prev.sig || ""
    };
    try {
      const st = parseJsonSafe(NATIVE.realBridgeStatus());
      if (st) next.status = st;
      const se = parseJsonSafe(NATIVE.realBridgeSession());
      if (se) next.session = se;
      if (se && se.error) next.error = String(se.error);
      next.version = String(NATIVE.getBridgeVersion());
      const sessionInfo = (next.session && next.session.session) || {};
      const hasQrSignal = Boolean((next.status && next.status.hasQr) || sessionInfo.hasQr);
      next.qr = hasQrSignal ? NATIVE.realBridgeQr() || "" : "";
      if (!st && !se && !next.error) next.error = "真实桥还没有返回状态。";
    } catch (error) {
      next.error = String((error && error.message) || error);
    }
    // Include the whole QR data URL: WhatsApp rotates the code and two QR PNGs
    // can have the same byte length. Comparing only length would leave an
    // expired QR on screen while the bridge already has a fresher one.
    const sig = JSON.stringify([next.status, next.session, next.qr, next.version, next.error]);
    if (force || sig !== prev.sig) {
      next.sig = sig;
      ui.live = next;
      if (topScreen() && topScreen().type === "livebridge") renderAll();
    }
  }

  function startLivePolling() {
    clearTimeout(ui.liveTimer);
    const tick = () => {
      const top = topScreen();
      if (!top || top.type !== "livebridge") return;
      refreshLiveBridge(false);
      ui.liveTimer = setTimeout(tick, 1600);
    };
    ui.liveTimer = setTimeout(tick, 900);
  }

  function openLiveBridge() {
    if (!REAL_BRIDGE) {
      toast("真实桥接只在 Android APK 内可用；浏览器原型使用演示数据。");
      return;
    }
    ui.live = { status: null, session: null, qr: "", version: "", error: "", sig: "" };
    try {
      NATIVE.startRealBridge();
    } catch (error) {
      ui.live.error = String((error && error.message) || error);
    }
    pushScreen({ type: "livebridge" });
    startLivePolling();
  }

  /* ————————————————————————————————
     real bridge inbox (v0.3)
     Reads the real bridge's /api/chats and /api/messages. Without a linked
     account this shows the bridge's QA seed, clearly labelled as replay data.
     /api/send is real too: with no client the bridge returns "not connected"
     and the UI shows that error instead of faking a sent bubble.
  ———————————————————————————————— */
  function newRealState() {
    return {
      chats: [],
      messages: [],
      activeJid: "",
      draft: "",
      linked: false,
      mock: false,
      status: "starting",
      session: null,
      loading: true,
      attempts: 0,
      error: "",
      notice: "",
      noticeKind: "",
      sending: false,
      threadLoading: false,
      threadError: "",
      cached: false,
      cacheAt: 0,
      threadCached: false,
      threadCacheAt: 0,
      outbox: [],
      outboxCount: 0,
      retryingId: "",
      aiConfig: null,
      aiDraft: null,
      sig: ""
    };
  }

  function realClock(ts, withDate) {
    const n = Number(ts);
    if (!Number.isFinite(n) || n <= 0) return "";
    const d = new Date(n);
    const hm = pad(d.getHours()) + ":" + pad(d.getMinutes());
    return withDate ? pad(d.getMonth() + 1) + "-" + pad(d.getDate()) + " " + hm : hm;
  }

  function realShortJid(jid) {
    const value = String(jid || "");
    const at = value.indexOf("@");
    const head = at > 0 ? value.slice(0, at) : value;
    return head.length > 22 ? head.slice(0, 12) + "…" + head.slice(-6) : head;
  }

  function realInitial(name) {
    const chars = Array.from(String(name || "").trim());
    return chars.length ? chars[0].toUpperCase() : "?";
  }

  function realChatRow(chat) {
    const name = chat.name || realShortJid(chat.jid);
    return `<button class="real-chat-row" type="button" data-action="real-open-chat" data-jid="${esc(chat.jid || "")}">
      <span class="real-chat-avatar" aria-hidden="true">${esc(realInitial(name))}</span>
      <span class="real-chat-main">
        <strong>${esc(name)}</strong>
        <span>${esc(chat.lastText || "（没有文本消息）")}</span>
      </span>
      <span class="real-chat-side">
        <b class="mono">${esc(realClock(chat.lastAt))}</b>
        <small>${esc(chat.count == null ? 0 : chat.count)} 条</small>
      </span>
    </button>`;
  }

  function realMessageHtml(m) {
    const out = Boolean(m.fromMe);
    const text = String(m.text == null ? "" : m.text).trim();
    const status = out ? " · " + esc(m.status ? m.status : "已交给桥") : "";
    return `<div class="msg ${out ? "out" : "in"}">
      <div class="bubble">${esc(text || (m.media ? "[媒体消息暂未展示]" : "（空消息）"))}</div>
      <div class="bmeta">${esc(realClock(m.ts, true))}${status}</div>
    </div>`;
  }

  function realOutboxRow(row) {
    const busy = Boolean(ui.real && ui.real.retryingId === row.id);
    const nextAt = Number(row.nextRetryAt || 0);
    const retryHint = Number(row.attempts || 0) < 5 && nextAt > Date.now() ? " · 下次自动 " + realClock(nextAt, true) : "";
    const meta = busy
      ? "正在重试…"
      : "尝试 " + (row.attempts == null ? 0 : row.attempts) + " 次" + retryHint + " · " + (row.lastError || "待重试");
    return `<div class="real-outbox-row">
      <div class="real-outbox-main">
        <b>${esc(row.text || "")}</b>
        <small>${esc(meta)}</small>
      </div>
      <div class="real-outbox-actions">
        <button class="real-outbox-cancel" type="button" data-action="real-outbox-cancel" data-outbox="${esc(row.id || "")}"${busy ? " disabled" : ""}>移除</button>
        <button class="real-outbox-retry" type="button" data-action="real-outbox-retry" data-outbox="${esc(row.id || "")}"${busy ? " disabled" : ""}>${busy ? "重试中" : "重试"}</button>
      </div>
    </div>`;
  }

  function realAiDraftCard(r) {
    const d = r.aiDraft;
    if (!d) return "";
    if (d.status === "loading") {
      return `<section class="real-ai-card real-ai-loading">
        <div class="real-ai-head">${ic("refresh")}<b>真实 AI 正在起草…</b><span>${esc((r.aiConfig && r.aiConfig.model) || d.model || "")}</span></div>
        <p class="real-ai-rule">正在调用已配置的模型网关。只生成草稿，不会自动发送。</p>
      </section>`;
    }
    if (d.status === "error") {
      return `<section class="real-ai-card real-ai-error">
        <div class="real-ai-head">${ic("shield")}<b>真实 AI 未完成</b></div>
        <p class="real-ai-error-text">${esc(d.error || "AI 网关失败")}</p>
        <div class="real-ai-actions">
          <button class="btn ghost" type="button" data-action="open-sheet" data-sheet="realai">配置网关</button>
          <button class="btn primary" type="button" data-action="real-ai-request">重试</button>
        </div>
      </section>`;
    }
    if (d.status !== "pending") return "";
    const sources = Array.isArray(d.sources) ? d.sources : [];
    const byId = new Map(sources.map((s) => [String(s.id), s]));
    const evidence = (d.evidence || []).map((e) => {
      const s = byId.get(String(e.id));
      if (!s) return "";
      return `<li><b>${esc(e.id)}</b><span>${esc(s.quote)}</span></li>`;
    }).join("");
    return `<section class="real-ai-card">
      <div class="real-ai-head">${ic("send")}<b>真实 AI 草稿 · 待你确认</b><span>${esc(d.model || "model")}</span></div>
      <textarea id="realAiDraftInput" class="real-ai-text" spellcheck="false" aria-label="真实 AI 草稿正文">${esc(d.reply || "")}</textarea>
      <p class="real-ai-risk">${ic("shield")}<span>${esc(d.risk || "AI 草稿，请核对后再发送。")}</span></p>
      <div class="real-ai-evidence">
        <p>引用依据 · 仅来自本对话</p>
        ${evidence ? `<ul>${evidence}</ul>` : `<small>没有引用有效依据（请人工确认）</small>`}
        ${d.rejectedEvidence ? `<small>已忽略 ${esc(d.rejectedEvidence)} 条无效引用</small>` : ""}
      </div>
      <p class="real-ai-rule">AI 没有发送权限；只有你点「批准并发送」才会走 /api/send。</p>
      <div class="real-ai-actions">
        <button class="btn ghost" type="button" data-action="real-ai-reject">拒绝</button>
        <button class="btn primary" type="button" data-action="real-ai-approve">${ic("send")} 批准并发送</button>
      </div>
    </section>`;
  }

  function realInboxTemplate() {
    const r = ui.real || newRealState();
    if (r.activeJid) return realThreadTemplate(r);
    const chats = Array.isArray(r.chats) ? r.chats : [];
    const linked = Boolean(r.linked);
    const mock = Boolean(r.mock);
    const loading = Boolean(r.loading);
    const status = r.status || "starting";
    const body = loading && !chats.length
      ? `<div class="real-loading"><span class="spin-ring" aria-hidden="true"></span><span>正在通过本机桥读取 /api/chats…</span></div>`
      : chats.length
        ? `<div class="real-chat-list">${chats.map(realChatRow).join("")}</div>`
        : `<div class="real-empty">${ic("chat")}<h2>桥里还没有会话</h2><p>${linked ? "当前桥没有返回会话；历史同步尚未接入。" : "扫码登录真实账号后，/api/chats 返回的会话会出现在这里；或由 QA 给桥内写入测试种子。"}</p></div>`;
    return `<div class="screen-wrap real-screen">
      <header class="screen-head">
        <button class="icon-btn" type="button" data-action="back-screen" aria-label="返回">${ic("back")}</button>
        <div class="screen-head-title"><strong>真实消息（桥内）</strong><span>本机桥 /api/chats · ${esc(status)}</span></div>
        <button class="icon-btn" type="button" data-action="real-refresh" aria-label="刷新真实桥消息">${ic("refresh")}</button>
      </header>
      <div class="screen-scroll real-scroll" id="realScroll">
        <div class="real-hero">
          <p class="kicker">REAL BRIDGE DATA · v${esc(APP_VERSION)}</p>
          <h1 class="real-title">${chats.length} 个会话，${r.cached ? "来自本地缓存。" : "来自本机 Rust 桥。"}</h1>
          <div class="real-state-row">
            <span class="pill ${linked && !mock ? "green" : "needs"}">${mock ? "QA Mock · 非真实账号" : linked ? "已登录真实账号" : "未登录 · 桥内回放"}</span>
            <span class="real-state-code mono">status ${esc(status)} · ${chats.length} chats</span>
            ${r.outboxCount ? `<span class="pill needs">待发 ${esc(r.outboxCount)}</span>` : ""}
          </div>
          <p class="real-disclaimer">${mock
            ? "QA Mock 桥返回 linked=true 的测试数据：用来验证 outbox 自动重试与 ACK 状态机，不是真实 WhatsApp 账号，也不是真实消息。"
            : linked
              ? "这些会话直接从本机桥的 /api/chats 读取。历史同步 / 完整消息 / ACK 仍需用真实账号逐项验收。"
              : "当前 linked=false。下面是桥内测试种子 / 回放（POST /api/demo/seed 写入），由本机桥 /api/chats 返回；它们不是从 WhatsApp 账号同步来的真实消息。"}</p>
        </div>
        ${r.cached ? `<div class="real-cache-note">${ic("shield")}<span>桥暂不可用，正在显示本地缓存 · 同步于 ${esc(realClock(r.cacheAt, true))}</span></div>` : ""}
        ${r.error ? `<div class="real-error">${ic("shield")}<span>${esc(r.error)}</span></div>` : ""}
        ${body}
        <p class="real-footnote">读路径：/api/chats → /api/messages；成功读取会缓存到本机 SQLite，桥不可用时自动回退。<br>写路径：/api/send；失败会进入持久待发队列，可点「重试」。未登录真实账号会返回 not connected，不会伪造成功。<br>主消息 tab 的 6 个会话与 AI 草稿仍是演示数据；这里才是桥内数据页。</p>
      </div>
    </div>`;
  }

  function realThreadTemplate(r) {
    const chats = Array.isArray(r.chats) ? r.chats : [];
    const chat = chats.find((c) => c.jid === r.activeJid);
    const name = (chat && chat.name) || realShortJid(r.activeJid);
    const messages = Array.isArray(r.messages) ? r.messages : [];
    const linked = Boolean(r.linked);
    const mock = Boolean(r.mock);
    const msgBody = r.threadLoading && !messages.length
      ? `<div class="real-loading"><span class="spin-ring" aria-hidden="true"></span><span>正在读取 /api/messages…</span></div>`
      : messages.length
        ? messages.map(realMessageHtml).join("")
        : `<div class="real-thread-empty">这个会话还没有消息。</div>`;
    return `<div class="screen-wrap real-screen">
      <header class="screen-head">
        <button class="icon-btn" type="button" data-action="real-back" aria-label="返回桥内会话列表">${ic("back")}</button>
        <div class="screen-head-title"><strong>${esc(name)}</strong><span>真实桥线程 · ${esc(realShortJid(r.activeJid))}</span></div>
        <button class="icon-btn" type="button" data-action="real-refresh" aria-label="刷新真实桥消息">${ic("refresh")}</button>
      </header>
      <div class="screen-scroll chat-scroll real-thread" id="realScroll">
        <div class="real-thread-banner">
          <span class="pill ${linked && !mock ? "green" : "needs"}">${mock ? "QA Mock · 非真实账号" : linked ? "已登录真实账号" : "未登录 · 桥内回放"}</span>
          <span>${mock ? "Mock 桥 QA 数据 · 仅验证 outbox / ACK 状态机" : linked ? "来自本机桥 /api/messages" : "桥内测试种子，不是真实 WhatsApp 同步"}</span>
        </div>
        ${r.threadCached ? `<div class="real-cache-note">${ic("shield")}<span>桥暂不可用，正在显示本地缓存 · 同步于 ${esc(realClock(r.threadCacheAt, true))}</span></div>` : ""}
        ${r.threadError ? `<div class="real-error">${ic("shield")}<span>${esc(r.threadError)}</span></div>` : ""}
        ${msgBody}
        ${r.aiDraft
          ? realAiDraftCard(r)
          : `<div class="real-ai-bar">
              <button class="real-ai-btn" type="button" data-action="real-ai-request">${ic("send")} 用真实 AI 起草回复</button>
              <span>${esc(r.aiConfig && r.aiConfig.hasKey ? r.aiConfig.model : "AI 网关未配置")}</span>
            </div>`}
        ${r.outbox && r.outbox.length ? `<div class="real-outbox">
          <div class="real-outbox-head">${ic("refresh")}<b>待发队列</b><span>未发送 · 本机持久保存</span></div>
          ${r.outbox.map(realOutboxRow).join("")}
        </div>` : ""}
        ${r.notice ? `<div class="real-notice${r.noticeKind === "error" ? " err" : ""}">${esc(r.notice)}</div>` : ""}
      </div>
      <form class="composer-zone real-composer" data-form="real-send">
        <div class="composer">
          <input id="realReplyInput" type="text" placeholder="通过真实桥发送消息…" value="${esc(r.draft || "")}" aria-label="通过真实桥发送消息" autocomplete="off" enterkeyhint="send">
          <button class="send-btn" type="submit" aria-label="通过真实桥发送"${r.draft && r.draft.trim() && !r.sending ? "" : " disabled"}>${ic("send")}</button>
        </div>
        <p class="real-compose-hint">${linked
          ? "点发送会交给本机 Rust 桥的 /api/send；消息与 ACK 以桥回写为准。"
          : "未登录真实账号：发送会真实调用 /api/send，并显示桥返回的 not connected；不会伪造成功。"}</p>
      </form>
    </div>`;
  }

  function realInboxSig(r) {
    return JSON.stringify([
      r.chats, r.messages, r.activeJid, r.status, r.linked, r.mock,
      r.loading, r.error, r.threadLoading, r.threadError,
      r.cached, r.cacheAt, r.threadCached, r.threadCacheAt,
      r.outbox, r.outboxCount
    ]);
  }

  function scrollRealToBottom() {
    requestAnimationFrame(() => requestAnimationFrame(() => {
      if (!ui.real || !ui.real.activeJid) return;
      if (!topScreen() || topScreen().type !== "realinbox") return;
      const el = document.getElementById("realScroll");
      if (el) el.scrollTop = el.scrollHeight;
    }));
  }

  function refreshRealInbox(force) {
    if (!REAL_BRIDGE) return;
    const prev = ui.real || newRealState();
    const next = Object.assign({}, prev);
    let error = "";
    let gotChats = false;
    try {
      try {
        const cfg = parseJsonSafe(NATIVE.aiConfigGet());
        if (cfg) next.aiConfig = cfg;
      } catch (_) {}
      const st = parseJsonSafe(NATIVE.realBridgeStatus());
      if (st && st.status) next.status = st.status;
      const se = parseJsonSafe(NATIVE.realBridgeSession());
      if (se && se.session) {
        next.session = se.session;
        next.linked = Boolean(se.session.linked);
        next.mock = Boolean(se.session.mock);
        if (se.session.status) next.status = se.session.status;
      } else if (se && se.error) {
        error = String(se.error);
      }
      const chatsRaw = NATIVE.realBridgeChats();
      const chats = parseJsonSafe(chatsRaw);
      if (chats && Array.isArray(chats.chats)) {
        gotChats = true;
        next.chats = chats.chats;
        next.cached = Boolean(chats.cached);
        next.cacheAt = Number(chats.syncedAt || 0);
      } else {
        error = chats && chats.error ? String(chats.error) : String(chatsRaw || "").slice(0, 160);
      }
      if (next.activeJid) {
        const msgRaw = NATIVE.realBridgeMessages(next.activeJid);
        const msgs = parseJsonSafe(msgRaw);
        if (msgs && Array.isArray(msgs.messages)) {
          next.messages = msgs.messages;
          next.threadLoading = false;
          next.threadError = "";
          next.threadCached = Boolean(msgs.cached);
          next.threadCacheAt = Number(msgs.syncedAt || 0);
        } else {
          next.threadLoading = false;
          next.threadError = msgs && msgs.error ? String(msgs.error) : String(msgRaw || "").slice(0, 160);
        }
      }
    } catch (errorCaught) {
      error = String((errorCaught && errorCaught.message) || errorCaught);
    }
    if (next.linked) {
      try {
        const flush = parseJsonSafe(NATIVE.realOutboxAutoFlush());
        if (flush && Number(flush.attempted) > 0) {
          clearTimeout(ui.realAutoTimer);
          ui.realAutoTimer = setTimeout(() => {
            if (topScreen() && topScreen().type === "realinbox") refreshRealInbox(true);
          }, 500);
        }
      } catch (flushError) {
        // Auto flush is best-effort; the queue stays persisted for manual retry.
      }
    }
    try {
      const allOutbox = parseJsonSafe(NATIVE.realOutboxList(""));
      if (allOutbox && Array.isArray(allOutbox.outbox)) {
        next.outboxCount = allOutbox.outbox.length;
      }
      if (next.activeJid) {
        const chatOutbox = parseJsonSafe(NATIVE.realOutboxList(next.activeJid));
        if (chatOutbox && Array.isArray(chatOutbox.outbox)) {
          next.outbox = chatOutbox.outbox;
        }
      } else {
        next.outbox = [];
      }
    } catch (outboxError) {
      // A local outbox read must not hide a bridge read error.
    }
    if (gotChats) {
      next.loading = false;
      next.attempts = 0;
      next.error = "";
    } else {
      next.attempts = (prev.attempts || 0) + 1;
      next.loading = next.attempts < 6;
      next.error = next.loading ? "" : error || "无法读取 /api/chats";
    }
    next.sig = realInboxSig(next);
    if ((force || next.sig !== prev.sig) && topScreen() && topScreen().type === "realinbox") {
      ui.real = next;
      renderAll();
      scrollRealToBottom();
    }
  }

  function startRealInboxPolling() {
    clearTimeout(ui.realTimer);
    const tick = () => {
      const top = topScreen();
      if (!top || top.type !== "realinbox") return;
      refreshRealInbox(false);
      ui.realTimer = setTimeout(tick, 2000);
    };
    ui.realTimer = setTimeout(tick, 1200);
  }

  function openRealInbox() {
    if (!REAL_BRIDGE) {
      toast("真实桥内消息只在 Android APK 内可用；浏览器原型使用演示数据。");
      return;
    }
    ui.real = newRealState();
    try {
      NATIVE.startRealBridge();
    } catch (error) {
      ui.real.error = String((error && error.message) || error);
    }
    pushScreen({ type: "realinbox" });
    refreshRealInbox(true);
    startRealInboxPolling();
  }

  function openRealChat(jid) {
    if (!ui.real || !jid) return;
    ui.real.activeJid = String(jid);
    ui.real.messages = [];
    ui.real.threadLoading = true;
    ui.real.threadError = "";
    ui.real.threadCached = false;
    ui.real.threadCacheAt = 0;
    ui.real.notice = "";
    ui.real.noticeKind = "";
    ui.real.draft = "";
    ui.real.outbox = [];
    ui.real.retryingId = "";
    ui.real.aiDraft = null;
    ui.real.sig = "";
    renderAll();
    refreshRealInbox(true);
    startRealInboxPolling();
  }

  function realBack() {
    if (ui.real && ui.real.activeJid) {
      ui.real.activeJid = "";
      ui.real.messages = [];
      ui.real.threadLoading = false;
      ui.real.threadError = "";
      ui.real.threadCached = false;
      ui.real.threadCacheAt = 0;
      ui.real.notice = "";
      ui.real.noticeKind = "";
      ui.real.draft = "";
      ui.real.outbox = [];
      ui.real.retryingId = "";
      ui.real.aiDraft = null;
      ui.real.sig = "";
      renderAll();
      refreshRealInbox(true);
      startRealInboxPolling();
      return;
    }
    popScreen();
  }

  function sendRealMessage() {
    const r = ui.real;
    if (!r || !r.activeJid || r.sending) return;
    const input = document.getElementById("realReplyInput");
    const text = String(input ? input.value : r.draft || "").trim();
    if (!text) {
      toast("先写一条要发的消息。");
      return;
    }
    r.draft = text;
    r.sending = true;
    r.notice = "";
    r.noticeKind = "";
    r.sig = "";
    renderAll();
    let raw = "";
    try {
      raw = NATIVE.realBridgeSend(r.activeJid, text);
    } catch (error) {
      raw = JSON.stringify({ error: String((error && error.message) || error) });
    }
    const result = parseJsonSafe(raw) || { error: String(raw) };
    if (result && result.ok) {
      r.draft = "";
      try {
        NATIVE.realOutboxTrackSent(r.activeJid, text);
      } catch (trackError) {
        // ACK tracking is best-effort; the bridge's own message status remains visible.
      }
      r.notice = "已交给真实桥发送。等待桥通过 /api/messages 回写；ACK 状态以桥为准。";
      r.noticeKind = "";
    } else {
      const errorText = String((result && result.error) || raw || "桥没有返回结果");
      r.notice = "发送失败：" + errorText;
      r.noticeKind = "error";
      try {
        const queued = parseJsonSafe(NATIVE.realOutboxAdd(r.activeJid, text, errorText));
        if (queued && queued.id) {
          r.notice = "发送失败，已加入待发队列（仍未发送）：" + errorText;
        } else if (queued && queued.error) {
          r.notice += "；待发入队失败：" + queued.error;
        }
      } catch (queueError) {
        r.notice += "；待发入队失败：" + String((queueError && queueError.message) || queueError);
      }
    }
    r.sending = false;
    r.sig = realInboxSig(r);
    renderAll();
    scrollRealToBottom();
    refreshRealInbox(true);
  }

  function retryRealOutbox(id) {
    const r = ui.real;
    if (!r || !r.activeJid || !id || r.retryingId) return;
    r.retryingId = id;
    r.notice = "";
    r.noticeKind = "";
    r.sig = "";
    renderAll();
    let raw = "";
    try {
      raw = NATIVE.realOutboxRetry(id);
    } catch (error) {
      raw = JSON.stringify({ error: String((error && error.message) || error) });
    }
    const result = parseJsonSafe(raw) || { error: String(raw) };
    if (result && result.state === "sent") {
      r.notice = "已交给真实桥发送。等待 /api/messages 回写；ACK 状态以桥为准。";
      r.noticeKind = "";
    } else {
      const errorText = String((result && result.error) || (result && result.lastError) || raw || "桥没有返回结果");
      r.notice = "重试失败，仍在待发队列（未发送）：" + errorText;
      r.noticeKind = "error";
    }
    r.retryingId = "";
    r.sig = "";
    renderAll();
    scrollRealToBottom();
    refreshRealInbox(true);
  }

  function cancelRealOutbox(id) {
    const r = ui.real;
    if (!r || !id || r.retryingId) return;
    let raw = "";
    try {
      raw = NATIVE.realOutboxCancel(id);
    } catch (error) {
      raw = JSON.stringify({ error: String((error && error.message) || error) });
    }
    const result = parseJsonSafe(raw) || { error: String(raw) };
    if (result && result.ok) {
      r.notice = "已从待发队列移除（未发送）。";
      r.noticeKind = "";
    } else {
      r.notice = "移除失败：" + String((result && result.error) || raw || "未知错误");
      r.noticeKind = "error";
    }
    r.sig = "";
    renderAll();
    scrollRealToBottom();
    refreshRealInbox(true);
  }

  function recordAiReceipt(obj) {
    if (!NATIVE || typeof NATIVE.aiReceiptCreate !== "function") return null;
    try {
      const out = parseJsonSafe(NATIVE.aiReceiptCreate(JSON.stringify(obj)));
      return out && !out.error ? out : null;
    } catch (_) {
      return null;
    }
  }

  function recordAiErrorReceipt(pending, errorText) {
    const chat = ((ui.real && ui.real.chats) || []).find((c) => c.jid === pending.jid);
    recordAiReceipt({
      id: pending.requestId, createdAt: pending.startedAt || Date.now(),
      chatJid: pending.jid, chatName: chat ? chat.name : "",
      model: pending.model || "", endpointHost: pending.endpointHost || "",
      sourceIds: (pending.sources || []).map((s) => String(s.id)),
      reply: "", evidence: [], risk: "", rejectedEvidence: 0,
      decision: "error", durationMs: Math.max(0, Date.now() - (pending.startedAt || Date.now())),
      error: String(errorText || "")
    });
  }

  function requestRealAiDraft() {
    const r = ui.real;
    if (!r || !r.activeJid) return;
    if (r.aiDraft && r.aiDraft.status === "loading") return;
    if (!NATIVE || typeof NATIVE.aiDraft !== "function") {
      toast("真实 AI 网关只在 Android APK 内可用。");
      return;
    }
    let cfg = null;
    try {
      cfg = parseJsonSafe(NATIVE.aiConfigGet());
    } catch (_) {}
    if (cfg) r.aiConfig = cfg;
    if (!cfg || !cfg.hasKey) {
      r.aiDraft = {
        status: "error", jid: r.activeJid,
        error: "未配置 AI API key。请先到「我的 → 真实 AI 网关」填写 endpoint / model / key。"
      };
      renderAll();
      scrollRealToBottom();
      return;
    }
    const messages = (r.messages || []).slice(-10).map((m) => ({
      id: String(m.id || ""), fromMe: Boolean(m.fromMe), text: String(m.text || ""), ts: m.ts || 0
    }));
    const sources = (r.messages || [])
      .filter((m) => !m.fromMe && m.text)
      .slice(-3)
      .map((m) => ({ id: "m:" + m.id, quote: String(m.text) }));
    const requestId = "ai-" + Date.now() + "-" + Math.floor(Math.random() * 1000000);
    let endpointHost = "";
    try { endpointHost = new URL(cfg.endpoint).host; } catch (_) {}
    r.aiDraft = {
      status: "loading", jid: r.activeJid, requestId, sources,
      model: cfg.model || "", endpointHost, startedAt: Date.now()
    };
    renderAll();
    scrollRealToBottom();
    try {
      NATIVE.aiDraft(JSON.stringify({
        requestId, chatJid: r.activeJid, messages, sources
      }));
    } catch (error) {
      const errorText = String((error && error.message) || error);
      recordAiErrorReceipt(r.aiDraft, errorText);
      r.aiDraft = { status: "error", jid: r.activeJid, error: errorText };
      renderAll();
    }
  }

  function onAiDraftResult(raw) {
    const res = parseJsonSafe(raw) || { ok: false, error: String(raw) };
    const r = ui.real;
    const pending = r && r.aiDraft;
    if (!r || !pending || pending.status !== "loading") return;
    if (res.requestId && pending.requestId && String(res.requestId) !== String(pending.requestId)) return;
    if (!res.ok) {
      const errorText = String(res.error || "AI 网关失败");
      recordAiErrorReceipt(pending, errorText);
      r.aiDraft = { status: "error", jid: pending.jid, error: errorText };
      if (topScreen() && topScreen().type === "realinbox") renderAll();
      scrollRealToBottom();
      return;
    }
    let content = String(res.content || "").trim();
    if (content.startsWith("```")) {
      content = content.replace(/^```(?:json)?\s*/i, "").replace(/\s*```$/, "").trim();
    }
    let data = null;
    try {
      data = JSON.parse(content);
    } catch (_) {}
    if (!data || typeof data.reply !== "string" || !data.reply.trim()) {
      const errorText = "模型没有返回合法 JSON 草稿：" + content.slice(0, 140);
      recordAiErrorReceipt(pending, errorText);
      r.aiDraft = {
        status: "error", jid: pending.jid,
        error: errorText
      };
      if (topScreen() && topScreen().type === "realinbox") renderAll();
      scrollRealToBottom();
      return;
    }
    const byId = new Map((pending.sources || []).map((s) => [String(s.id), s]));
    let evidence = [];
    let rejected = 0;
    for (const e of Array.isArray(data.evidence) ? data.evidence : []) {
      const id = String((e && e.id) || "");
      if (byId.has(id)) evidence.push({ id, quote: byId.get(id).quote });
      else rejected++;
    }
    const riskText = String(data.risk || "AI 草稿，请核对后再发送。");
    const chat = (r.chats || []).find((c) => c.jid === pending.jid);
    recordAiReceipt({
      id: pending.requestId, createdAt: pending.startedAt || Date.now(),
      chatJid: pending.jid, chatName: chat ? chat.name : "",
      model: res.model || pending.model || "", endpointHost: pending.endpointHost || "",
      sourceIds: (pending.sources || []).map((s) => String(s.id)),
      reply: data.reply, evidence, risk: riskText, rejectedEvidence: rejected,
      decision: "pending", durationMs: Math.max(0, Date.now() - (pending.startedAt || Date.now()))
    });
    r.aiDraft = {
      status: "pending", jid: pending.jid, requestId: pending.requestId,
      sources: pending.sources || [], reply: data.reply,
      evidence, rejectedEvidence: rejected,
      risk: riskText,
      model: res.model || pending.model || ""
    };
    if (topScreen() && topScreen().type === "realinbox") renderAll();
    scrollRealToBottom();
  }

  function approveRealAiDraft() {
    const r = ui.real;
    const d = r && r.aiDraft;
    if (!r || !d || d.status !== "pending" || r.sending) return;
    const ta = document.getElementById("realAiDraftInput");
    const text = String(ta ? ta.value : d.reply || "").trim();
    if (!text) {
      toast("草稿为空，先写点内容。");
      return;
    }
    let raw = "";
    try {
      raw = NATIVE.realBridgeSend(r.activeJid, text);
    } catch (error) {
      raw = JSON.stringify({ error: String((error && error.message) || error) });
    }
    const result = parseJsonSafe(raw) || { error: String(raw) };
    let linkedOutboxId = "";
    if (result && result.ok) {
      try {
        const tracked = parseJsonSafe(NATIVE.realOutboxTrackSent(r.activeJid, text));
        if (tracked && tracked.id) linkedOutboxId = tracked.id;
      } catch (_) {}
      r.draft = "";
      r.notice = "已批准并交给真实桥发送。等待 /api/messages 回写；ACK 状态以桥为准。";
      r.noticeKind = "";
    } else {
      const errorText = String((result && result.error) || raw || "桥没有返回结果");
      r.notice = "AI 草稿发送失败，已加入待发队列（仍未发送）：" + errorText;
      r.noticeKind = "error";
      try {
        const queued = parseJsonSafe(NATIVE.realOutboxAdd(r.activeJid, text, errorText));
        if (queued && queued.id) linkedOutboxId = queued.id;
      } catch (_) {}
    }
    try {
      if (d.requestId && NATIVE && typeof NATIVE.aiReceiptDecide === "function") {
        NATIVE.aiReceiptDecide(d.requestId, "approved", linkedOutboxId);
      }
    } catch (_) {}
    r.aiDraft = null;
    r.sig = "";
    renderAll();
    scrollRealToBottom();
    refreshRealInbox(true);
  }

  function rejectRealAiDraft() {
    const r = ui.real;
    if (!r || !r.aiDraft) return;
    try {
      if (r.aiDraft.requestId && NATIVE && typeof NATIVE.aiReceiptDecide === "function") {
        NATIVE.aiReceiptDecide(r.aiDraft.requestId, "rejected", "");
      }
    } catch (_) {}
    r.aiDraft = null;
    r.notice = "已拒绝真实 AI 草稿，没有发送；运行回执已记录。";
    r.noticeKind = "";
    r.sig = "";
    renderAll();
    scrollRealToBottom();
  }

  function saveAiConfig() {
    if (!NATIVE || typeof NATIVE.aiConfigSave !== "function") {
      toast("真实 AI 网关只在 Android APK 内可配置。");
      return;
    }
    const value = (id) => {
      const el = document.getElementById(id);
      return el ? String(el.value || "").trim() : "";
    };
    let raw = "";
    try {
      raw = NATIVE.aiConfigSave(JSON.stringify({
        endpoint: value("aiEndpointInput"),
        model: value("aiModelInput"),
        apiKey: value("aiKeyInput")
      }));
    } catch (error) {
      raw = JSON.stringify({ error: String((error && error.message) || error) });
    }
    const result = parseJsonSafe(raw) || { error: String(raw) };
    if (result.error) {
      toast("保存失败：" + result.error);
      return;
    }
    if (ui.real) ui.real.aiConfig = result;
    closeSheetNow();
    renderAll();
    toast("AI 网关配置已保存");
  }

  /* ————————————————————————————————
     pairing screen
  ———————————————————————————————— */
  function fakeQrSvg() {
    if (qrCache.svg) return qrCache.svg;
    const N = 29;
    const grid = Array.from({ length: N }, () => Array(N).fill(false));
    const reserved = Array.from({ length: N }, () => Array(N).fill(false));
    const setFinder = (ox, oy) => {
      for (let y = 0; y < 7; y += 1) {
        for (let x = 0; x < 7; x += 1) {
          const dark = x === 0 || y === 0 || x === 6 || y === 6 || (x >= 2 && x <= 4 && y >= 2 && y <= 4);
          grid[oy + y][ox + x] = dark;
          reserved[oy + y][ox + x] = true;
        }
      }
      for (let y = -1; y <= 7; y += 1) {
        for (let x = -1; x <= 7; x += 1) {
          const yy = oy + y;
          const xx = ox + x;
          if (yy >= 0 && yy < N && xx >= 0 && xx < N) reserved[yy][xx] = true;
        }
      }
    };
    setFinder(0, 0);
    setFinder(N - 7, 0);
    setFinder(0, N - 7);
    let seed = 0x2435d2a1;
    const rnd = () => {
      seed = (Math.imul(seed, 1664525) + 1013904223) >>> 0;
      return seed / 4294967296;
    };
    for (let y = 0; y < N; y += 1) {
      for (let x = 0; x < N; x += 1) {
        if (!reserved[y][x]) grid[y][x] = rnd() < 0.46;
      }
    }
    let d = "";
    for (let y = 0; y < N; y += 1) {
      for (let x = 0; x < N; x += 1) {
        if (grid[y][x]) d += `M${x} ${y}h1v1h-1z`;
      }
    }
    qrCache.svg = `<svg viewBox="0 0 29 29" role="img" aria-label="演示二维码，非真实配对码" shape-rendering="crispEdges">
      <rect width="29" height="29" fill="#fdfefb"/>
      <path d="${d}" fill="#10241d"/>
    </svg>`;
    return qrCache.svg;
  }

  function pairSteps(phase) {
    const active = phase === "handshake" ? 2 : phase === "done" ? 3 : 1;
    const steps = [
      [1, "扫码"],
      [2, "握手"],
      [3, "同步"]
    ];
    return `<div class="pair-steps" aria-label="配对步骤">
      ${steps
        .map(([n, label], i) => {
          const state = n < active ? "done" : n === active ? "on" : "";
          return `${i > 0 ? `<span class="pair-line"></span>` : ""}<span class="pair-step ${state}"><b>${n < active ? "✓" : n}</b>${label}</span>`;
        })
        .join("")}
    </div>`;
  }

  function pairTemplate() {
    const p = ui.pair;
    const phase = p.phase;
    let content = "";
    if (phase === "qr") {
      content = `<div class="qr-frame">${fakeQrSvg()}<span class="qr-tag">演示二维码 · 非真实配对码</span></div>
        <div class="pair-actions">
          <button class="btn primary" type="button" data-action="pair-scan">${ic("check")} 模拟扫码成功</button>
          <button class="btn ghost" type="button" data-action="pair-use-code">改用 8 位配对码</button>
        </div>
        <p class="pair-alt">手机 WhatsApp → 设置 → 已关联的设备 → 连接设备</p>`;
    } else if (phase === "code") {
      content = `<div class="pair-code-box">
          <label for="pairPhoneInput">手机号（含国家码）</label>
          <input id="pairPhoneInput" type="tel" inputmode="tel" value="${esc(p.phone)}" placeholder="+86 133 0000 0000" aria-describedby="pairPhoneHint" autocomplete="off">
          <p class="pair-code-hint" id="pairPhoneHint">${p.error ? `<span style="color:var(--down);font-weight:600">${esc(p.error)}</span>` : "在手机 WhatsApp 的「已关联的设备」里选择「改用电话号码连接」，然后输入这里生成的 8 位码。"}</p>
          ${p.code ? `<div class="pair-code-generated"><div><span>演示配对码</span><b>${esc(p.code)}</b></div><span class="pill green">5 分钟内有效</span></div><button class="btn primary" type="button" data-action="pair-code-connect">${ic("check")} 模拟在手机上输入并连接</button>` : `<button class="btn primary" type="button" data-action="pair-get-code">获取配对码</button>`}
          <button class="btn ghost" type="button" data-action="pair-use-qr">改用二维码</button>
        </div>`;
    } else if (phase === "handshake") {
      content = `<div class="pair-progress" role="status" aria-live="polite">
        <div class="pair-progress-head"><span class="spin-ring" aria-hidden="true"></span>正在完成握手…</div>
        <div class="pair-progress-steps">
          <div class="pair-prog-step done">${ic("check")}已收到配对请求</div>
          <div class="pair-prog-step done">${ic("check")}正在建立 Noise 会话</div>
          <div class="pair-prog-step">${ic("clock")}正在同步最近会话…</div>
        </div>
        <p class="pair-code-hint">这是原型演示。真实连接会在 whatsapp-rust 的 MobileCompanionSession 中完成握手。</p>
      </div>`;
    } else if (phase === "done") {
      content = `<div class="pair-progress" role="status" aria-live="polite">
        <div class="pair-ok">
          <span class="pair-ok-badge">${ic("check")}</span>
          <strong>配对成功</strong>
          <span>正在同步最近会话与联系人…</span>
        </div>
        <div class="pair-progress-steps">
          <div class="pair-prog-step done">${ic("check")}已收到配对请求</div>
          <div class="pair-prog-step done">${ic("check")}Noise 会话已建立</div>
          <div class="pair-prog-step done">${ic("check")}正在同步最近 6 个会话</div>
        </div>
      </div>`;
    }
    return `<div class="screen-wrap pair-wrap">
      <header class="screen-head pair-top">
        <button class="icon-btn" type="button" data-action="back-screen" aria-label="返回">${ic("back")}</button>
        <div class="screen-head-title"><strong>配对 WhatsApp</strong><span>重新配对会替换当前连接</span></div>
      </header>
      <div class="screen-scroll pair-scroll">
        <div class="pair-mark"><span class="brand-mark">${ic("bridge")}</span></div>
        <h1 class="pair-title">把 WhatsApp，<br>连到这里。</h1>
        <p class="pair-sub">用这台手机上的 WhatsApp 扫描二维码，或使用 8 位配对码，把 Ctomall AI 添加为已关联的设备。</p>
        ${pairSteps(phase)}
        ${content}
        <div class="pair-note">${ic("lock")}<span>会话凭据只保存在本机的 Rust 桥接器（whatsapp-rust）。AI 不接触密钥，也读不到未选中的聊天。这是原型，不会发起真实配对。</span></div>
        <p class="pair-warning">whatsapp-rust 是非官方协议实现，存在账号被限制的风险。请用业务专用号并控制发送频率。</p>
      </div>
    </div>`;
  }

  /* ————————————————————————————————
     screens stack
  ———————————————————————————————— */
  function screenInner(spec) {
    if (spec.type === "chat") return chatTemplate(spec.chatId);
    if (spec.type === "lead") return leadTemplate(spec.leadId);
    if (spec.type === "pair") return pairTemplate();
    if (spec.type === "search") return searchTemplate();
    if (spec.type === "livebridge") return liveBridgeTemplate();
    if (spec.type === "realinbox") return realInboxTemplate();
    return "";
  }

  function screenLabel(spec) {
    if (spec.type === "chat") {
      const c = chatById(spec.chatId);
      return c ? `与 ${c.name} 的会话` : "会话";
    }
    if (spec.type === "lead") {
      const l = leadById(spec.leadId);
      return l ? `${l.name} 的客户档案` : "客户档案";
    }
    if (spec.type === "pair") return "配对 WhatsApp";
    if (spec.type === "search") return "搜索";
    if (spec.type === "livebridge") return "真实桥接";
    if (spec.type === "realinbox") return "真实消息（桥内）";
    return "";
  }

  function pushScreen(spec) {
    if (ui.sheet) {
      ui.sheet = null;
      document.getElementById("sheetHost").innerHTML = "";
    }
    const el = document.createElement("section");
    el.className = "screen";
    el.dataset.screen = spec.type;
    el.setAttribute("aria-label", screenLabel(spec));
    document.getElementById("screenHost").appendChild(el);
    ui.screens.push({ spec, el });
    if (spec.type === "chat") ui.forceChatBottom = true;
    renderAll();
    requestAnimationFrame(() => requestAnimationFrame(() => el.classList.add("on")));
    if (spec.type === "search") {
      setTimeout(() => {
        const input = document.getElementById("searchInput");
        if (input && topScreen() && topScreen().type === "search") input.focus({ preventScroll: true });
      }, RM ? 40 : 460);
    }
  }

  function popScreen() {
    if (!ui.screens.length) return;
    const entry = ui.screens.pop();
    entry.el.classList.remove("on");
    entry.el.setAttribute("aria-hidden", "true");
    entry.el.inert = true;
    setTimeout(() => {
      if (entry.el.parentNode) entry.el.remove();
    }, RM ? 20 : 460);
    ui.forceChatBottom = false;
    renderAll();
  }

  function openChat(id) {
    const c = chatById(id);
    if (!c) return;
    c.unread = 0;
    ui.forceChatBottom = true;
    pushScreen({ type: "chat", chatId: id });
  }

  function openLead(id) {
    if (!leadById(id)) return;
    pushScreen({ type: "lead", leadId: id });
  }

  function openSearch() {
    ui.searchQuery = "";
    pushScreen({ type: "search" });
  }

  function resetPair() {
    ui.pair = { phase: "qr", mode: "qr", phone: "+86 133 0000 0000", code: "", error: "" };
  }

  function openPair() {
    resetPair();
    pushScreen({ type: "pair" });
  }

  /* ————————————————————————————————
     sheets
  ———————————————————————————————— */
  const kindLabels = { product: "产品目录", message: "客户原话", rule: "业务规则" };

  function evidenceSheet(d) {
    const c = chatById(d.chatId);
    const cards = d.evidence
      .map(
        (e) => `<article class="evidence-card">
          <div class="evidence-head"><span class="evidence-kind">${kindLabels[e.kind] || "依据"}</span><h3>${esc(e.title)}</h3></div>
          <p>${esc(e.snippet)}</p>
          <span class="evidence-meta">${esc(e.meta)}</span>
        </article>`
      )
      .join("");
    return {
      title: "凭什么这样回？",
      sub: `${esc(c.name)} · ${esc(d.title)} · AI 草稿`,
      body: `${cards}
        <div class="evidence-foot"><span>${esc(d.model)} · 本次 ¥${d.cost.toFixed(2)}</span><span class="mono">${esc(d.tokens)} tokens</span></div>
        <p class="sheet-note">AI 只读到列出的片段和当前会话上下文；账号凭据从不进入模型。AI 没有发送工具权限，发送按钮由你触发。</p>
        <div class="sheet-actions"><button class="btn primary" type="button" data-action="close-sheet">知道了</button></div>`
    };
  }

  function editSheet(d) {
    const c = chatById(d.chatId);
    return {
      title: "修改草稿",
      sub: `${esc(c.name)} · ${esc(d.title)} · 改完仍需你确认`,
      body: `<textarea id="editDraftText" class="edit-area" aria-label="草稿正文" spellcheck="false">${esc(d.body)}</textarea>
        <p class="sheet-note">AI 生成的原文会留档；修改后标记为「已手动修改」。发送前记得核对价格、交期与附件。</p>
        <div class="sheet-actions">
          <button class="btn ghost" type="button" data-action="close-sheet">取消</button>
          <button class="btn primary" type="button" data-action="save-draft" data-draft="${d.id}">${ic("check")} 保存修改</button>
        </div>`
    };
  }

  function insightSheet(chatId) {
    const c = chatById(chatId);
    const l = leadByChat(chatId);
    const signals = l
      ? l.signals.map((s) => `<div class="signal-item">${ic("check")}<span>${esc(s)}</span></div>`).join("")
      : `<div class="signal-item">${ic("check")}<span>${esc(c.subtitle)}</span></div>`;
    return {
      title: "客户脉搏",
      sub: `${esc(c.name)} · AI 判断，不是结论`,
      body: `<div class="detail-card" style="margin-top:4px">
          <div class="lead-top">
            ${avatar(c.avatar, c.tone, "sm")}
            <span class="lead-id"><strong>${esc(c.intentLabel)} · ${l ? l.score : c.intent}</strong><span>${esc(c.insight)}</span></span>
          </div>
          <div class="signal-list">${signals}</div>
          ${l ? `<div class="quote-block">“${esc(l.quote.text)}”<span>${esc(l.quote.source)}</span></div>` : ""}
        </div>
        <p class="sheet-note">分数只是提示，来自对话里的数量、时间、预算与行为信号。不同意的部分可以直接忽略或手改跟进计划。</p>
        <div class="sheet-actions">
          <button class="btn ghost" type="button" data-action="close-sheet">知道了</button>
          ${l ? `<button class="btn primary" type="button" data-action="lead-from-sheet" data-lead="${l.id}">查看客户档案 ${ic("arrow-right")}</button>` : `<button class="btn primary" type="button" data-action="close-sheet">关闭</button>`}
        </div>`
    };
  }

  function contactSheet(chatId) {
    const c = chatById(chatId);
    const l = leadByChat(chatId);
    return {
      title: "会话信息",
      sub: "仅保存在这台手机",
      body: `<div class="contact-hero">
          ${avatar(c.avatar, c.tone, "lg")}
          <div class="contact-hero-main"><strong>${esc(c.name)}</strong><span>${esc(c.subtitle)}</span></div>
        </div>
        <div class="detail-card">
          <div class="contact-line">${ic("phone")}<span>${esc(c.handle)}</span></div>
          <div class="contact-line">${ic("leads")}<span>${esc((c.labels || []).join(" · "))}</span></div>
          ${l ? `<div class="contact-line">${ic("grid")}<span>${esc(l.stage)} · AI 意向 ${l.score}</span></div>` : ""}
        </div>
        <p class="sheet-note">端到端加密由 WhatsApp 协议提供；本机桥接器只保存实现收发所需的会话状态。</p>
        <div class="sheet-actions">
          <button class="btn ghost" type="button" data-action="archive-chat" data-chat="${c.id}">${c.archived ? "取消归档" : "归档会话"}</button>
          ${l ? `<button class="btn primary" type="button" data-action="lead-from-sheet" data-lead="${l.id}">客户档案 ${ic("arrow-right")}</button>` : `<button class="btn primary" type="button" data-action="close-sheet">完成</button>`}
        </div>`
    };
  }

  function bridgeSheet() {
    const online = !ui.offline;
    const outbox = outboxCount();
    const log = online
      ? `<span>seq 18430</span>  msg.in      ayesha     "Great. What's your best price…"\n<span>seq 18431</span>  ai.draft    d-ayesha   pending_review · 3 sources\n<span>seq 18432</span>  heartbeat   rtt=42ms   cursor=18432`
      : `<span>seq 18432</span>  bridge.state  reconnecting · retry in 2.4s\n<span>seq 18432</span>  outbox        ${outbox} message(s) waiting\n<span>seq 18432</span>  ai.draft      paused — 不假装在线`;
    return {
      title: "whatsapp-rust 桥接器",
      sub: online ? "已连接 · 心跳正常" : "已断开 · 消息会进入待发队列",
      body: `<dl class="bridge-kv">
          <dt>状态</dt><dd>${online ? "已连接" : "已断开（演示）"}</dd>
          <dt>协议库</dt><dd>${esc(DATA.bridge.version)} · ${esc(DATA.bridge.mode)}</dd>
          <dt>设备</dt><dd>${esc(DATA.bridge.device)}</dd>
          <dt>传输</dt><dd class="mono">${esc(DATA.bridge.transport)}</dd>
          <dt>心跳 / RTT</dt><dd>${online ? "2 秒前 · 42 ms" : "—"}</dd>
          <dt>同步游标</dt><dd class="mono">#${fmtInt(DATA.bridge.cursor)}</dd>
          <dt>待发队列</dt><dd>${outbox} 条</dd>
          <dt>后台保活</dt><dd>${online ? "前台服务运行中" : "前台服务：已暂停"}</dd>
        </dl>
        ${ui.offline ? `<div class="warnbox">${ic("wifi-off")}<span><b>桥接器已断开。</b> 新消息不会到达；发送会进入待发队列，恢复后按幂等键补发。这里是原型模拟，不会真的掉线。</span></div>` : ""}
        <div class="log-box" aria-label="最近桥接事件">${log}</div>
        <div class="sheet-actions">
          <button class="btn ${online ? "ghost" : "primary"}" type="button" data-action="${online ? "simulate-offline" : "restore-online"}">${ic(online ? "wifi-off" : "refresh")} ${online ? "模拟断线" : "恢复连接"}</button>
          <button class="btn ghost" type="button" data-action="reopen-pair">${ic("refresh")} 重新配对</button>
        </div>
        <div class="warnbox">${ic("shield-alert")}<span>whatsapp-rust 是非官方协议实现，可能违反 Meta 服务条款并带来账号被限制的风险。请只用业务专用号，控制发送频率，不群发、不骚扰。上线前需合规评估。</span></div>
        <p class="sheet-note">界面为演示数据；连接状态与待发队列会在交互中真实变化。</p>`
    };
  }

  function airulesSheet() {
    const toggle = (key, label) =>
      `<button class="switch${ui[key] ? " on" : ""}" type="button" role="switch" aria-checked="${ui[key]}" aria-label="${label}" data-action="toggle-ai" data-key="${key}"><span class="track"><i></i></span></button>`;
    return {
      title: "AI 回复规则",
      sub: "只有你点头，消息才会被交给桥接器。",
      body: `<div class="rule-row">
          <div class="rule-main"><strong>发送前必须由我确认</strong><span>核心安全规则，不能关闭。AI 没有发送工具权限。</span></div>
          <span class="locked-pill">${ic("lock")} 始终开启</span>
        </div>
        <div class="rule-row">
          <div class="rule-main"><strong>FAQ 白名单自动回复</strong><span>只回答目录里能精确匹配的固定问题；价格、交期、定制、退款永不自动发送。</span></div>
          ${toggle("faqAuto", "FAQ 白名单自动回复")}
        </div>
        ${ui.faqAuto ? `<div class="faqbox">演示：白名单自动回复已开启。仅适用于「营业时间 / 地址 / 目录链接」3 类问题；其它内容仍会生成待审草稿。</div>` : ""}
        <div class="rule-row">
          <div class="rule-main"><strong>显示依据引用</strong><span>每条价格、交期、政策都必须带来源；没有来源就标记「需要你确认」。</span></div>
          <span class="locked-pill">${ic("lock")} 始终开启</span>
        </div>
        <div class="rule-row">
          <div class="rule-main"><strong>每日跟进摘要</strong><span>每天早上把到期与逾期客户汇总到首屏与通知。</span></div>
          ${toggle("dailyDigest", "每日跟进摘要")}
        </div>
        <div class="sheet-actions"><button class="btn primary" type="button" data-action="close-sheet">完成</button></div>
        <p class="sheet-note">这些开关保存在本机。原型的开关可操作，但不会影响真实发送。</p>`
    };
  }

  function usageSheet() {
    const u = DATA.usage;
    const pct = Math.min(100, Math.round((u.spent / u.budget) * 100));
    return {
      title: `AI 用量 · ${u.month}`,
      sub: "每次运行都写回执；到达 100% 时停止生成新草稿。",
      body: `<div class="usage-hero">
          <small>本月已用</small>
          <b>¥${u.spent.toFixed(2)} <span>/ ¥${u.budget.toFixed(2)}</span></b>
          <div class="budget-bar"><i style="width:${pct}%"></i></div>
          <p>预算到达 100% 后：AI 不再生成新草稿；手动回复与桥接器收发不受影响。</p>
        </div>
        <div class="usage-grid">
          <div class="usage-cell"><span>草稿</span><b>${u.drafts}</b></div>
          <div class="usage-cell"><span>摘要</span><b>${u.summaries}</b></div>
          <div class="usage-cell"><span>翻译</span><b>${u.translations}</b></div>
        </div>
        <div class="usage-grid">
          <div class="usage-cell"><span>请求</span><b>${u.requests}</b></div>
          <div class="usage-cell"><span>Tokens</span><b>${esc(u.tokens)}</b></div>
          <div class="usage-cell"><span>预算占比</span><b>${pct}%</b></div>
        </div>
        <p class="sheet-note">用量是演示数据，按每次调用回写。模型：deepseek-chat · 由你的 Model Gateway 配置。失败的调用不计费。</p>
        <div class="sheet-actions"><button class="btn primary" type="button" data-action="close-sheet">知道了</button></div>`
    };
  }

  function privacySheet() {
    return {
      title: "数据与隐私",
      sub: "本机优先 · 最小上下文 · 你随时可以断开",
      body: `<div class="detail-card" style="margin-top:4px">
          <div class="signal-list">
            <div class="signal-item">${ic("lock")}<span><b>账号凭据留在本机：</b>whatsapp-rust 会话数据存放在本机 SQLite，由 Android Keystore 包裹的密钥加密。不会上传到 AI 模型或云端。</span></div>
            <div class="signal-item">${ic("shield")}<span><b>AI 只收到必要的片段：</b>当前会话中与回复相关的消息、被检索到的目录与规则；不会收到账号凭据或未选中的聊天。</span></div>
            <div class="signal-item">${ic("receipt")}<span><b>每一次调用可追溯：</b>模型、tokens、费用与审阅结果都写回执；AI 生成的原文与你的修改都会留档。</span></div>
            <div class="signal-item">${ic("user")}<span><b>你随时可以断开：</b>在「桥接诊断」里可以重新配对或模拟断线；卸载应用会清除本机数据。</span></div>
          </div>
        </div>
        <p class="sheet-note">AI 通过可配置的 Model Gateway 访问模型（演示为 deepseek-chat）。生产上线前需要签署数据协议并评估跨境传输。摘要与转写只在双方同意后生成。</p>
        <div class="sheet-actions"><button class="btn primary" type="button" data-action="close-sheet">知道了</button></div>`
    };
  }

  function aboutSheet() {
    return {
      title: "关于这个原型",
      sub: "Ctomall AI · v0.3.6 · 2026-12-20",
      body: `<p class="sheet-note" style="margin-top:0;font-size:12px">主消息页里的消息与 AI 仍是演示数据，不会连接真实服务。Android v0.3.6 APK 的「我的 → 真实消息（桥内）」会读取本机 whatsapp-rust 0.9.0 桥的 /api/chats 与 /api/messages；「我的 → 真实 AI 网关」可配置 OpenAI 兼容 endpoint / model / API key（Android Keystore AES-GCM 加密保存），AI 只能起草，只在你批准后才调用 /api/send；每次生成与决定写入本机「AI 运行回执」。本轮用 QA Mock 模型验证，没有真实模型 key / 真实账号。正式实现方向：Android Kotlin / Compose + 内嵌 whatsapp-rust 桥接器 + 可配置的 Model Gateway。</p>
        <div class="detail-card">
          <div class="signal-list">
            <div class="signal-item">${ic("check")}<span>先读「消息」首屏的结论条，再点「打开审阅台」批准一条草稿。</span></div>
            <div class="signal-item">${ic("check")}<span>在 Ayesha Khan 的会话里换口吻、修改草稿，或自己发一条消息。</span></div>
            <div class="signal-item">${ic("check")}<span>到「我的 → 桥接诊断」模拟断线，观察待发队列与恢复补发。</span></div>
            <div class="signal-item">${ic("check")}<span>到「配对」查看演示二维码与 8 位配对码的流程。</span></div>
            <div class="signal-item">${ic("check")}<span>装 Android APK 后，从「我的 → 连接真实 WhatsApp」查看真实桥生成的二维码与状态，再从「真实消息（桥内）」读桥内会话。</span></div>
          </div>
        </div>
        <p class="sheet-note">完整产品定义、架构与桥接约定见项目中的 docs/PRODUCT.md、docs/ARCHITECTURE.md。产品依据来自你提供的 WhatsApp 实拍截图与既有 whatsapp-rust 工程。</p>
        <div class="sheet-actions"><button class="btn primary" type="button" data-action="close-sheet">知道了</button></div>`
    };
  }

  function attachSheet() {
    const opts = [
      ["文档", "file"],
      ["相册", "image"],
      ["相机", "camera"],
      ["位置", "pin"],
      ["产品目录", "grid"],
      ["快速回复", "bolt"]
    ];
    return {
      title: "添加到对话",
      sub: "原生版会打开系统选择器；原型不接真实文件。",
      body: `<div class="attach-grid">${opts
        .map(
          ([label, ico]) =>
            `<button class="attach-btn" type="button" data-action="attach-pick" data-kind="${label}">${ic(ico)}<span>${label}</span></button>`
        )
        .join("")}</div>
        <p class="sheet-note">价格、目录与交期等敏感资料在选择后才会进入 AI 上下文；未选择的不读取。</p>
        <div class="sheet-actions"><button class="btn ghost" type="button" data-action="close-sheet">取消</button></div>`
    };
  }

  function callSheet(c) {
    const meta = `${esc(c.timeLabel)} · ${c.direction === "out" ? "外呼" : c.direction === "missed" ? "未接" : "来电"} · ${esc(c.durationLabel)}`;
    let body;
    if (c.summaryState === "none") {
      body = `<div class="empty">${emptyArt()}<h3>没有可用的通话摘要</h3><p>${c.direction === "missed" ? "未接通的来电不会生成摘要。" : "这通电话没有开启转写。只有双方同意后，AI 才会生成摘要。"}</p></div>
        <div class="sheet-actions"><button class="btn primary" type="button" data-action="close-sheet">知道了</button></div>`;
    } else {
      const pending = c.summaryState === "pending";
      body = `<div class="call-summary-hero">
          <div class="call-person">
            ${avatar(c.avatar, c.tone, "lg")}
            <div class="call-person-main"><strong>${esc(c.name)}</strong><span>${esc(c.number)}</span></div>
          </div>
          <div class="call-summary-meta"><span class="pill ${pending ? "needs" : "green"}">${pending ? "摘要待确认" : "已加入客户记录"}</span><span>${meta}</span></div>
        </div>
        ${c.quote ? `<div class="quote-block" style="margin-top:12px">“${esc(c.quote)}”<span>客户原话 · 来自通话转写</span></div>` : ""}
        <h3 class="sheet-h3">要点</h3>
        <ul class="summary-list">${c.bullets.map((b) => `<li>${ic("check")}<span>${esc(b)}</span></li>`).join("")}</ul>
        <h3 class="sheet-h3">待办</h3>
        <div class="todo-list">${c.todos.map((t, i) => `<div class="todo-item"><span class="todo-num">${i + 1}</span><span>${esc(t)}</span></div>`).join("")}</div>
        <div class="source-strip">${ic("lock")} 来源：${esc(c.source)}。不保存原始录音，转写只用于生成本次摘要。</div>
        <div class="sheet-actions">
          ${pending ? `<button class="btn ghost" type="button" data-action="close-sheet">稍后</button><button class="btn primary" type="button" data-action="accept-call-summary" data-call="${c.id}">${ic("check")} 确认并加入客户记录</button>` : `<button class="btn primary" type="button" data-action="close-sheet">完成</button>`}
        </div>`;
    }
    return {
      title: c.direction === "missed" ? "未接来电" : "通话摘要",
      sub: `${esc(c.name)} · ${meta}`,
      body
    };
  }

  function runSheet(runId) {
    const active = runId === "active";
    const r = active ? DATA.activeRun : DATA.runs.find((x) => x.id === runId);
    if (!r) return { title: "运行记录", sub: "", body: "" };
    const st = r.state;
    const stepIcon = (s) =>
      s === "done" ? "check" : s === "failed" ? "x" : s === "running" ? "clock" : "clock";
    const steps = r.steps
      .map(
        (s) => `<div class="run-step ${s.state}">
          <span class="run-step-ico">${ic(stepIcon(s.state))}</span>
          <div class="run-step-main"><strong>${esc(s.label)}</strong>${s.detail ? `<span>${esc(s.detail)}</span>` : ""}</div>
          <span class="run-step-meta">${esc(s.ms || "")}</span>
        </div>`
      )
      .join("");
    let receipt;
    let actions;
    let sub;
    if (active) {
      receipt = `<div class="run-receipt"><span>deepseek-chat · 预计 ${r.steps.filter((s) => s.state === "done").length}/4 步</span><span>${st === "running" ? "进行中…" : "已停止"}</span></div>`;
      sub = st === "running" ? "正在运行 · 尚未发送任何消息" : "已停止 · 已保留已有步骤，未发送任何消息";
      actions =
        st === "running"
          ? `<button class="btn ghost" type="button" data-action="close-sheet">后台运行</button><button class="btn needs" type="button" data-action="stop-run">${ic("stop")} 停止分析</button>`
          : `<button class="btn ghost" type="button" data-action="close-sheet">关闭</button><button class="btn primary" type="button" data-action="retry-run">${ic("refresh")} 重新运行</button>`;
    } else {
      receipt = `<div class="run-receipt"><span>${esc(r.model)} · ${esc(r.duration)} · ${esc(r.tokens)} tokens</span><span>${esc(r.cost)}</span></div>`;
      sub = r.summary;
      let primary = `<button class="btn primary" type="button" data-action="close-sheet">完成</button>`;
      if (r.kind === "call" && r.callId) {
        primary = `<button class="btn primary" type="button" data-action="open-call-from-run" data-call="${r.callId}">查看通话摘要 ${ic("arrow-right")}</button>`;
      } else if (r.state === "failed") {
        primary = `<button class="btn primary" type="button" data-action="retry-failed" data-run="${r.id}">${ic("refresh")} 重试失败步骤</button>`;
      }
      actions = `<button class="btn ghost" type="button" data-action="close-sheet">关闭</button>${primary}`;
    }
    return {
      title: active ? "当前 AI 运行" : "运行回执",
      sub: active ? `${esc(r.title)} · ${esc(sub)}` : `${esc(r.title)} · ${esc(r.at)}`,
      body: `<div class="detail-card" style="margin-top:4px">
          <p class="card-sub" style="margin-top:0">${esc(sub)}</p>
          <div class="run-steps">${steps}</div>
        </div>
        ${receipt}
        <p class="sheet-note">${active ? "停止是常驻控件：停止只结束本次分析，不会影响已经存在的草稿，也不会发送任何消息。" : "模型、tokens、费用与审阅结果都会留档；失败的步骤不会产生可发送的草稿。"}</p>
        <div class="sheet-actions">${actions}</div>`
    };
  }

  function realAiConfigSheet() {
    let cfg = { endpoint: "https://api.deepseek.com/chat/completions", model: "deepseek-chat", hasKey: false };
    if (NATIVE && typeof NATIVE.aiConfigGet === "function") {
      try {
        cfg = Object.assign(cfg, parseJsonSafe(NATIVE.aiConfigGet()) || {});
      } catch (_) {}
    }
    return {
      title: "真实 AI 网关",
      sub: NATIVE ? "OpenAI 兼容接口 · 仅 Android APK 可用" : "浏览器原型 · 不调用真实模型",
      body: `<p class="sheet-note" style="margin-top:0">真实 AI 草稿通过这个接口生成。AI 只能起草；你在消息线程里点「批准并发送」才会调用 /api/send。API key 经 Android Keystore AES-GCM 加密后存在 App 私有 SharedPreferences；请勿截图或分享。</p>
        <div class="real-ai-field"><label for="aiEndpointInput">Endpoint（完整 chat/completions 地址）</label><input id="aiEndpointInput" type="text" inputmode="url" autocapitalize="off" spellcheck="false" value="${esc(cfg.endpoint || "")}" placeholder="https://api.deepseek.com/chat/completions"></div>
        <div class="real-ai-field"><label for="aiModelInput">Model</label><input id="aiModelInput" type="text" value="${esc(cfg.model || "")}" placeholder="deepseek-chat"></div>
        <div class="real-ai-field"><label for="aiKeyInput">API key</label><input id="aiKeyInput" type="password" value="" autocomplete="off" placeholder="${cfg.hasKey ? "已保存；留空沿用原 key" : "sk-…"}" aria-describedby="aiKeyHint"></div>
        <p id="aiKeyHint" class="sheet-note">${cfg.hasKey ? "当前已保存 API key（不显示原文）。" : "尚未保存 API key。"} 只接受 https，或本机 QA 的 http://127.0.0.1 / localhost。</p>
        <div class="sheet-actions">
          <button class="btn ghost" type="button" data-action="close-sheet">取消</button>
          <button class="btn primary" type="button" data-action="save-ai-config">${ic("check")} 保存网关配置</button>
        </div>`
    };
  }

  function aiRunsSheet() {
    let data = { receipts: [] };
    if (NATIVE && typeof NATIVE.aiReceiptList === "function") {
      try {
        data = parseJsonSafe(NATIVE.aiReceiptList(30)) || data;
      } catch (_) {}
    }
    const rows = Array.isArray(data.receipts) ? data.receipts : [];
    const labels = { pending: "待确认", approved: "已批准", rejected: "已拒绝", error: "失败" };
    const cards = rows.map((r) => {
      const text = String(r.reply || "").replace(/\s+/g, " ").trim();
      const decision = String(r.decision || "unknown");
      return `<div class="ai-receipt-row">
        <div class="ai-receipt-top"><b class="ai-receipt-${esc(decision)}">${esc(labels[decision] || decision)}</b><span>${esc(realClock(r.createdAt, true))}</span></div>
        <p class="ai-receipt-text">${esc(text ? text.slice(0, 140) : "(没有草稿正文)")}</p>
        <div class="ai-receipt-meta">${esc(r.model || "—")}${r.endpointHost ? " · " + esc(r.endpointHost) : ""} · 引用 ${Array.isArray(r.evidence) ? r.evidence.length : 0} 条${r.outboxId ? " · outbox " + esc(String(r.outboxId).slice(0, 8)) : ""}</div>
        ${r.error ? `<div class="ai-receipt-error">${esc(String(r.error).slice(0, 200))}</div>` : ""}
      </div>`;
    }).join("");
    return {
      title: "AI 运行回执",
      sub: "最近 30 条 · 仅本机 · 不含 API key",
      body: `<p class="sheet-note" style="margin-top:0">每次 AI 生成后记录：模型、引用、草稿、耗时与人工决定。回执只用于留档，不会发送消息。</p>
        ${cards || `<p class="sheet-note">还没有 AI 运行回执。先在真实线程里用 AI 起草一次。</p>`}
        <div class="sheet-actions"><button class="btn primary" type="button" data-action="close-sheet">完成</button></div>`
    };
  }

  function sheetContent(s) {
    switch (s.type) {
      case "evidence": {
        const d = draftById(s.draftId);
        return d ? evidenceSheet(d) : { title: "依据", sub: "草稿已不存在", body: "" };
      }
      case "edit": {
        const d = draftById(s.draftId);
        return d ? editSheet(d) : { title: "修改草稿", sub: "草稿已不存在", body: "" };
      }
      case "insight":
        return insightSheet(s.chatId);
      case "contact":
        return contactSheet(s.chatId);
      case "bridge":
        return bridgeSheet();
      case "airules":
        return airulesSheet();
      case "usage":
        return usageSheet();
      case "privacy":
        return privacySheet();
      case "about":
        return aboutSheet();
      case "realai":
        return realAiConfigSheet();
      case "airuns":
        return aiRunsSheet();
      case "attach":
        return attachSheet();
      case "call": {
        const c = callById(s.callId);
        return c ? callSheet(c) : { title: "通话", sub: "记录不存在", body: "" };
      }
      case "run":
        return runSheet(s.runId);
      default:
        return { title: "", sub: "", body: "" };
    }
  }

  function renderSheet(animate) {
    const host = document.getElementById("sheetHost");
    if (!ui.sheet) {
      host.innerHTML = "";
      return;
    }
    const content = sheetContent(ui.sheet);
    host.innerHTML = `<div class="scrim${animate ? "" : " on"}" data-action="close-sheet"></div>
      <section class="sheet${animate ? "" : " on"}" role="dialog" aria-modal="true" aria-labelledby="sheetTitle" tabindex="-1">
        <button class="sheet-grab" type="button" data-action="close-sheet" aria-label="收起面板"><span></span></button>
        <div class="sheet-head">
          <div class="sheet-head-main"><h2 id="sheetTitle">${content.title}</h2>${content.sub ? `<p>${content.sub}</p>` : ""}</div>
          <button class="icon-btn" type="button" data-action="close-sheet" aria-label="关闭">${ic("x")}</button>
        </div>
        <div class="sheet-body">${content.body}</div>
      </section>`;
    if (animate) {
      requestAnimationFrame(() => {
        host.querySelector(".scrim")?.classList.add("on");
        host.querySelector(".sheet")?.classList.add("on");
      });
    }
  }

  function openSheet(type, params = {}) {
    ui.sheet = Object.assign({ type }, params);
    renderSheet(true);
  }

  function closeSheet() {
    if (!ui.sheet) return;
    ui.sheet = null;
    const host = document.getElementById("sheetHost");
    host.querySelector(".scrim")?.classList.remove("on");
    const sh = host.querySelector(".sheet");
    sh?.classList.remove("on");
    setTimeout(() => {
      if (!ui.sheet) host.innerHTML = "";
    }, RM ? 20 : 380);
  }

  function closeSheetNow() {
    ui.sheet = null;
    document.getElementById("sheetHost").innerHTML = "";
  }

  /* ————————————————————————————————
     toast + state mutations
  ———————————————————————————————— */
  function toast(message) {
    const host = document.getElementById("toastHost");
    let el = host.querySelector(".toast");
    if (!el) {
      el = document.createElement("div");
      el.className = "toast";
      host.appendChild(el);
    }
    el.textContent = message;
    requestAnimationFrame(() => el.classList.add("on"));
    clearTimeout(ui.toastTimer);
    ui.toastTimer = setTimeout(() => {
      el.classList.remove("on");
      ui.toastTimer = setTimeout(() => {
        if (el.parentNode) el.remove();
      }, 300);
    }, 2700);
  }

  function syncDraftRun(d, summary) {
    const r = DATA.runs.find((x) => x.draftId === d.id);
    if (r) r.summary = summary;
  }

  function syncCallRun(c, summary) {
    const r = DATA.runs.find((x) => x.callId === c.id);
    if (r) r.summary = summary;
  }

  function pushOutbound(chatId, body, ack) {
    const c = chatById(chatId);
    const msg = { id: `local-${Date.now()}-${Math.floor(Math.random() * 1000)}`, dir: "out", time: nowHHMM(), ack, body };
    if (!DATA.messages[chatId]) DATA.messages[chatId] = [];
    DATA.messages[chatId].push(msg);
    c.preview = body.replace(/\s+/g, " ");
    c.time = "刚刚";
    c.unread = 0;
    return msg;
  }

  function approveDraft(id) {
    const d = draftById(id);
    if (!d || d.status !== "pending") return;
    const offline = ui.offline;
    const msg = pushOutbound(d.chatId, d.body, offline ? "queued" : "sending");
    d.status = offline ? "queued" : "sending";
    d.sentMessageId = msg.id;
    syncDraftRun(d, offline ? "已进入待发队列" : "已批准 · 正在经桥接器发送");
    if (topScreen() && topScreen().type === "chat") ui.forceChatBottom = true;
    renderAll();
    if (offline) {
      toast("桥接器离线 · 已进入待发队列，恢复后送出");
      return;
    }
    setTimeout(() => {
      if (d.status !== "sending") return;
      d.status = "sent";
      const m = (DATA.messages[d.chatId] || []).find((x) => x.id === msg.id);
      if (m) m.ack = "delivered";
      syncDraftRun(d, "已批准并发送");
      renderAll();
    }, 700);
  }

  function rejectDraft(id) {
    const d = draftById(id);
    if (!d || d.status !== "pending") return;
    d.status = "rejected";
    syncDraftRun(d, "已拒绝 · 未发送");
    renderAll();
    toast("已拒绝草稿 · 没有发送任何内容");
  }

  function saveDraft(id) {
    const d = draftById(id);
    if (!d) return;
    const ta = document.getElementById("editDraftText");
    const value = ta ? ta.value.trim() : "";
    if (!value) {
      toast("草稿不能为空。写一句也可以。");
      return;
    }
    d.body = value;
    d.variants[d.variantIndex] = value;
    d.edited = true;
    closeSheetNow();
    renderAll();
    toast("已保存修改 · 仍需你确认发送");
  }

  function sendManual(form) {
    const input = form.querySelector("input");
    const body = input.value.trim();
    if (!body) return;
    const chatId = form.dataset.chat;
    const offline = ui.offline;
    pushOutbound(chatId, body, offline ? "queued" : "sending");
    const draft = pendingDraftForChat(chatId);
    if (draft) {
      draft.status = "superseded";
      syncDraftRun(draft, "已手动回复 · AI 草稿收起");
    }
    ui.forceChatBottom = true;
    renderAll();
    if (offline) {
      toast("桥接器离线 · 消息已进入待发队列");
      return;
    }
    const c = chatById(chatId);
    const last = DATA.messages[chatId][DATA.messages[chatId].length - 1];
    setTimeout(() => {
      if (last.ack === "sending") last.ack = "delivered";
      renderAll();
    }, 700);
    toast(draft ? "已发送 · AI 草稿已收起" : "已发送");
  }

  function simulateOffline() {
    if (ui.offline) return;
    ui.offline = true;
    Object.values(DATA.messages).forEach((arr) => arr.forEach((m) => { if (m.ack === "sending") m.ack = "queued"; }));
    DATA.drafts.forEach((d) => { if (d.status === "sending") d.status = "queued"; });
    renderAll();
    toast("桥接器已模拟断开 · 发送会进入待发队列");
  }

  function restoreOnline() {
    if (!ui.offline) return;
    ui.offline = false;
    const queuedMsgs = [];
    Object.values(DATA.messages).forEach((arr) => arr.forEach((m) => { if (m.ack === "queued") queuedMsgs.push(m); }));
    const queuedDrafts = DATA.drafts.filter((d) => d.status === "queued");
    renderAll();
    toast(queuedMsgs.length ? `连接已恢复 · 正在补发 ${queuedMsgs.length} 条待发消息` : "连接已恢复 · 心跳正常");
    if (queuedMsgs.length || queuedDrafts.length) {
      setTimeout(() => {
        queuedMsgs.forEach((m) => { if (m.ack === "queued") m.ack = "delivered"; });
        queuedDrafts.forEach((d) => {
          if (d.status === "queued") {
            d.status = "sent";
            syncDraftRun(d, "已批准并发送（重连补发）");
          }
        });
        renderAll();
        toast(`已补发 ${queuedMsgs.length} 条 · 桥接器已确认`);
      }, 900);
    }
  }

  function acceptCallSummary(callId) {
    const c = callById(callId);
    if (!c || c.summaryState !== "pending") return;
    c.summaryState = "done";
    c.accepted = true;
    const r = DATA.runs.find((x) => x.callId === c.id);
    if (r) {
      r.state = "done";
      r.summary = "已加入客户记录 · 2 条待办已创建";
      if (r.steps && r.steps[2]) r.steps[2] = Object.assign({}, r.steps[2], { state: "done", detail: "已写入客户记录的待办", ms: "0.3s" });
    }
    syncCallRun(c, "已加入客户记录");
    renderAll();
    toast("已加入客户记录 · 2 条待办已创建");
  }

  function toggleAiRule(key) {
    if (key !== "faqAuto" && key !== "dailyDigest") return;
    ui[key] = !ui[key];
    if (key === "faqAuto") {
      toast(ui[key] ? "FAQ 自动回复已开启 · 仅白名单（演示）" : "FAQ 自动回复已关闭");
    } else {
      toast(ui[key] ? "每日跟进摘要已开启" : "每日跟进摘要已关闭");
    }
    renderAll();
  }

  function startHandshake() {
    if (ui.pair.phase === "handshake" || ui.pair.phase === "done") return;
    ui.pair.phase = "handshake";
    ui.pair.error = "";
    const token = (ui.pairToken = ui.pairToken + 1);
    renderAll();
    setTimeout(() => {
      if (ui.pairToken !== token) return;
      if (!ui.screens.some((s) => s.spec.type === "pair")) return;
      ui.pair.phase = "done";
      renderAll();
      setTimeout(() => {
        if (ui.pairToken !== token) return;
        completePairing();
      }, RM ? 300 : 1300);
    }, RM ? 200 : 1100);
  }

  function completePairing() {
    if (!ui.screens.length) return;
    const top = topScreen();
    if (!top || top.type !== "pair") return;
    ui.offline = false;
    ui.pairToken += 1;
    popScreen();
    const queued = outboxCount();
    if (queued > 0) {
      setTimeout(() => {
        Object.values(DATA.messages).forEach((arr) => arr.forEach((m) => { if (m.ack === "queued") m.ack = "delivered"; }));
        DATA.drafts.forEach((d) => { if (d.status === "queued") { d.status = "sent"; syncDraftRun(d, "已批准并发送（重连补发）"); } });
        renderAll();
      }, 700);
    }
    renderAll();
    toast("配对成功 · 已同步 6 个会话");
  }

  /* ————————————————————————————————
     render
  ———————————————————————————————— */
  const viewRenderers = { inbox: renderInbox, calls: renderCalls, ai: renderAI, leads: renderLeads, me: renderMe };

  function renderTabbar() {
    const tabs = [
      ["inbox", "消息", "chat"],
      ["calls", "通话", "phone"],
      ["ai", "AI", "bridge"],
      ["leads", "客户", "leads"],
      ["me", "我的", "user"]
    ];
    const unread = unreadTotal();
    const pending = pendingDrafts().length;
    document.getElementById("tabbar").innerHTML = tabs
      .map(([key, label, ico]) => {
        const badge = key === "inbox" ? unread : key === "ai" ? pending : 0;
        const active = ui.tab === key;
        const aria = key === "ai" ? `AI 审阅${badge ? `，${badge} 条待确认` : ""}` : key === "inbox" ? `消息${badge ? `，${badge} 条未读` : ""}` : label;
        return `<button class="tab${active ? " on" : ""}" type="button" data-action="go-tab" data-tab="${key}" aria-label="${aria}"${active ? ' aria-current="page"' : ""}>
          ${ic(ico)}
          <span class="tab-label">${label}</span>
          ${badge ? `<span class="tab-badge" aria-hidden="true">${badge}</span>` : ""}
        </button>`;
      })
      .join("");
  }

  function updateScreens() {
    const total = ui.screens.length;
    ui.screens.forEach((entry, i) => {
      const top = i === total - 1;
      entry.el.inert = !top;
      entry.el.setAttribute("aria-hidden", top ? "false" : "true");
    });
    if (!total) return;
    const { spec, el } = ui.screens[total - 1];
    const oldScroll = el.querySelector(".chat-scroll, .screen-scroll");
    const oldTop = oldScroll ? oldScroll.scrollTop : 0;
    el.innerHTML = screenInner(spec);
    const sc = el.querySelector(".chat-scroll, .screen-scroll");
    if (sc) {
      if (spec.type === "chat" && ui.forceChatBottom) {
        sc.scrollTop = sc.scrollHeight;
        ui.forceChatBottom = false;
        requestAnimationFrame(() => { if (sc.isConnected) sc.scrollTop = sc.scrollHeight; });
      } else {
        sc.scrollTop = oldTop;
      }
    }
  }

  function renderAll() {
    const sheetBody = document.querySelector("#sheetHost .sheet-body");
    const sheetScroll = sheetBody ? sheetBody.scrollTop : 0;

    VIEW_NAMES.forEach((name) => {
      const el = document.getElementById(`view-${name}`);
      if (el) scrollCache[name] = el.scrollTop;
    });

    VIEW_NAMES.forEach((name) => {
      const el = document.getElementById(`view-${name}`);
      if (!el) return;
      const active = name === ui.tab;
      el.innerHTML = viewRenderers[name]();
      el.classList.toggle("on", active);
      el.setAttribute("aria-hidden", active ? "false" : "true");
      el.inert = !active;
      el.scrollTop = scrollCache[name] || 0;
    });
    renderTabbar();
    updateScreens();
    if (ui.sheet) {
      renderSheet(false);
      const newBody = document.querySelector("#sheetHost .sheet-body");
      if (newBody) newBody.scrollTop = sheetScroll;
    }
  }

  function setTab(name) {
    if (!VIEW_NAMES.includes(name)) return;
    if (ui.tab === name) {
      const el = document.getElementById(`view-${name}`);
      if (el) el.scrollTo({ top: 0, behavior: RM ? "auto" : "smooth" });
      return;
    }
    ui.tab = name;
    renderAll();
  }

  /* ————————————————————————————————
     events
  ———————————————————————————————— */
  function openSheetFromTrigger(t) {
    const type = t.dataset.sheet;
    const params = {};
    if (t.dataset.draft) params.draftId = t.dataset.draft;
    if (t.dataset.chat) params.chatId = t.dataset.chat;
    if (t.dataset.call) params.callId = t.dataset.call;
    openSheet(type, params);
  }

  function closeSheetFromElement() {
    closeSheet();
  }

  function handleClick(event) {
    const t = event.target.closest("[data-action]");
    if (!t) return;
    const action = t.dataset.action;
    switch (action) {
      case "go-tab":
        setTab(t.dataset.tab);
        break;
      case "open-chat":
        openChat(t.dataset.chat);
        break;
      case "open-lead":
        openLead(t.dataset.lead);
        break;
      case "open-call":
        openSheet("call", { callId: t.dataset.call });
        break;
      case "open-run":
        openSheet("run", { runId: t.dataset.run });
        break;
      case "open-search":
        openSearch();
        break;
      case "open-sheet":
        openSheetFromTrigger(t);
        break;
      case "close-sheet":
        closeSheetFromElement();
        break;
      case "back-screen":
        popScreen();
        break;
      case "set-chat-filter":
        ui.chatFilter = t.dataset.filter;
        scrollCache.inbox = 0;
        renderAll();
        break;
      case "set-lead-filter":
        ui.leadFilter = t.dataset.filter;
        scrollCache.leads = 0;
        renderAll();
        break;
      case "set-call-filter":
        ui.callFilter = t.dataset.filter;
        scrollCache.calls = 0;
        renderAll();
        break;
      case "toggle-flag": {
        const c = chatById(t.dataset.chat);
        if (c && c.flag) {
          c.flag.open = !c.flag.open;
          renderAll();
        }
        break;
      }
      case "set-tone": {
        const d = draftById(t.dataset.draft);
        if (d) {
          d.variantIndex = Number(t.dataset.tone);
          d.body = d.variants[d.variantIndex];
          d.edited = false;
          renderAll();
        }
        break;
      }
      case "approve-draft":
        approveDraft(t.dataset.draft);
        break;
      case "reject-draft":
        rejectDraft(t.dataset.draft);
        break;
      case "edit-draft":
        openSheet("edit", { draftId: t.dataset.draft });
        break;
      case "view-evidence":
        openSheet("evidence", { draftId: t.dataset.draft });
        break;
      case "save-draft":
        saveDraft(t.dataset.draft);
        break;
      case "simulate-offline":
        simulateOffline();
        break;
      case "restore-online":
        restoreOnline();
        break;
      case "reopen-pair":
        openPair();
        break;
      case "toggle-ai":
        toggleAiRule(t.dataset.key);
        break;
      case "pair-scan":
        startHandshake();
        break;
      case "pair-use-code":
        ui.pair.phase = "code";
        ui.pair.mode = "code";
        ui.pair.error = "";
        ui.pair.code = "";
        renderAll();
        break;
      case "pair-use-qr":
        ui.pair.phase = "qr";
        ui.pair.mode = "qr";
        ui.pair.error = "";
        renderAll();
        break;
      case "pair-get-code": {
        const inp = document.getElementById("pairPhoneInput");
        const phone = (inp ? inp.value : ui.pair.phone).trim();
        ui.pair.phone = phone;
        if (phone.replace(/\D/g, "").length < 7) {
          ui.pair.error = "请输入含国家码的手机号，例如 +86 133 0000 0000。";
          ui.pair.code = "";
        } else {
          ui.pair.error = "";
          ui.pair.code = "K7M4 92QX";
        }
        renderAll();
        break;
      }
      case "pair-code-connect":
        if (ui.pair.code) startHandshake();
        break;
      case "attach-pick":
        closeSheetNow();
        toast(`原型：「${t.dataset.kind}」会在 Android 原生版打开系统选择器。`);
        break;
      case "accept-call-summary":
        acceptCallSummary(t.dataset.call);
        break;
      case "stop-run":
        DATA.activeRun.state = "stopped";
        renderAll();
        toast("已停止本次分析 · 没有发送任何消息");
        break;
      case "retry-run":
        DATA.activeRun.state = "running";
        renderAll();
        toast("已重新开始分析 · Peshawari Kitchen");
        break;
      case "retry-failed":
        toast("已重新排队。媒体过期时需要客户重发语音，原型不会伪造结果。");
        break;
      case "open-call-from-run":
        openSheet("call", { callId: t.dataset.call });
        break;
      case "search-chip": {
        ui.searchQuery = t.dataset.q;
        const input = document.getElementById("searchInput");
        if (input) input.value = ui.searchQuery;
        updateSearchResults();
        break;
      }
      case "lead-to-chat":
        openChat(t.dataset.chat);
        break;
      case "lead-from-sheet": {
        const leadId = t.dataset.lead;
        closeSheetNow();
        openLead(leadId);
        break;
      }
      case "archive-chat": {
        const c = chatById(t.dataset.chat);
        if (!c) break;
        c.archived = !c.archived;
        closeSheetNow();
        renderAll();
        toast(c.archived ? "已归档会话 · 可在「已归档」里找到" : "已取消归档");
        break;
      }
      case "check-update":
        if (NATIVE && typeof NATIVE.checkForUpdate === "function") {
          NATIVE.checkForUpdate();
        } else {
          toast("浏览器原型不联网；安装 APK 后会从 GitHub 检查更新。");
        }
        break;
      case "open-live-bridge":
        openLiveBridge();
        break;
      case "live-refresh":
        if (REAL_BRIDGE) {
          try {
            NATIVE.startRealBridge();
          } catch (_) {}
          refreshLiveBridge(true);
          toast("正在刷新真实桥接状态…");
        }
        break;
      case "open-real-inbox":
        openRealInbox();
        break;
      case "real-refresh":
        if (REAL_BRIDGE) {
          refreshRealInbox(true);
          toast("正在刷新真实桥数据…");
        }
        break;
      case "real-open-chat":
        openRealChat(t.dataset.jid);
        break;
      case "real-back":
        realBack();
        break;
      case "real-outbox-retry":
        retryRealOutbox(t.dataset.outbox);
        break;
      case "real-outbox-cancel":
        cancelRealOutbox(t.dataset.outbox);
        break;
      case "real-ai-request":
        requestRealAiDraft();
        break;
      case "real-ai-approve":
        approveRealAiDraft();
        break;
      case "real-ai-reject":
        rejectRealAiDraft();
        break;
      case "save-ai-config":
        saveAiConfig();
        break;
      default:
        break;
    }
  }

  function handleInput(event) {
    const t = event.target;
    if (t.id === "composerInput") {
      const form = t.closest("form");
      const btn = form ? form.querySelector(".send-btn") : null;
      if (btn) btn.disabled = !t.value.trim();
    } else if (t.id === "searchInput") {
      ui.searchQuery = t.value;
      updateSearchResults();
    } else if (t.id === "pairPhoneInput") {
      ui.pair.phone = t.value;
      ui.pair.error = "";
    } else if (t.id === "realReplyInput") {
      if (ui.real) ui.real.draft = t.value;
      const btn = t.closest("form") ? t.closest("form").querySelector(".send-btn") : null;
      if (btn) btn.disabled = !t.value.trim();
    } else if (t.id === "realAiDraftInput") {
      if (ui.real && ui.real.aiDraft) ui.real.aiDraft.reply = t.value;
    }
  }

  function handleSubmit(event) {
    const form = event.target.closest("form[data-form]");
    if (!form) return;
    event.preventDefault();
    if (form.dataset.form === "composer") sendManual(form);
    else if (form.dataset.form === "real-send") sendRealMessage();
  }

  function handleKeydown(event) {
    if (event.key === "Escape") {
      if (ui.sheet) {
        closeSheet();
      } else if (ui.screens.length) {
        popScreen();
      }
    }
    if (event.key === "Enter" && event.target && event.target.id === "pairPhoneInput") {
      const btn = document.querySelector('[data-action="pair-get-code"]');
      if (btn) btn.click();
    }
  }

  /* ————————————————————————————————
     boot
  ———————————————————————————————— */
  function tickClock() {
    const el = document.getElementById("statusTime");
    if (el) el.textContent = nowHHMM();
  }

  function applyInitialHash() {
    const hash = location.hash.replace(/^#/, "");
    const map = { ai: "ai", leads: "leads", calls: "calls", me: "me", inbox: "inbox" };
    if (map[hash]) {
      ui.tab = map[hash];
      return;
    }
    if (hash === "pair") {
      setTimeout(() => openPair(), 40);
    } else if (hash.startsWith("chat/")) {
      const id = hash.slice(5);
      if (chatById(id)) setTimeout(() => openChat(id), 40);
    } else if (hash.startsWith("lead/")) {
      const id = hash.slice(5);
      if (leadById(id)) setTimeout(() => openLead(id), 40);
    }
  }

  function handleBack() {
    if (ui.sheet) {
      closeSheet();
      return true;
    }
    if (ui.screens.length && topScreen() && topScreen().type === "realinbox"
        && ui.real && ui.real.activeJid) {
      realBack();
      return true;
    }
    if (ui.screens.length) {
      popScreen();
      return true;
    }
    if (ui.tab !== "inbox") {
      ui.tab = "inbox";
      renderAll();
      return true;
    }
    return false;
  }

  function init() {
    demoBootedAt = Date.now();
    tickClock();
    setInterval(tickClock, 15000);
    applyInitialHash();
    VIEW_NAMES.forEach((name) => {
      const el = document.getElementById(`view-${name}`);
      if (el) el.addEventListener("scroll", () => { scrollCache[name] = el.scrollTop; }, { passive: true });
    });
    document.addEventListener("click", handleClick);
    document.addEventListener("input", handleInput);
    document.addEventListener("submit", handleSubmit);
    document.addEventListener("keydown", handleKeydown);
    renderAll();
  }

  window.CTOMALL = {
    ui,
    DATA,
    renderAll,
    openChat,
    openLead,
    openPair,
    openSearch,
    openSheet,
    closeSheetNow,
    onAiDraftResult,
    setTab,
    toast,
    handleBack
  };

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
