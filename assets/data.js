/*
 * Ctomall AI · 可交互原型演示数据
 * 全部为演示数据，不代表真实客户、真实报价或真实 WhatsApp 会话。
 * 生产实现中，这些数据由 whatsapp-rust 桥接事件、用户输入和 AI Orchestrator 写入。
 */
window.CT_DATA = {
  account: {
    name: "Ctomall",
    handle: "@ctomall1",
    phone: "+86 133 **** 8882",
    user: "Mia",
    initials: "M"
  },
  bridge: {
    version: "whatsapp-rust 0.9.x",
    mode: "MobileCompanion",
    device: "ICL-AL10 · 本机",
    transport: "g.whatsapp.net:443",
    cursor: 18432,
    rtt: 42
  },
  usage: {
    month: "12 月",
    spent: 4.2,
    budget: 30,
    requests: 41,
    drafts: 4,
    summaries: 5,
    translations: 12,
    tokens: "96.4k"
  },
  activeRun: {
    id: "run-active",
    title: "Peshawari Kitchen · 样品回复",
    kicker: "正在分析新消息",
    state: "running",
    started: "00:08",
    steps: [
      { label: "读取最近 12 条消息", detail: "3 条来自客户，9 条上下文", state: "done", ms: "0.4s" },
      { label: "检索样品政策与产品目录", detail: "命中：样品政策 · 餐厅项目（v2）", state: "done", ms: "0.6s" },
      { label: "生成英文回复草稿", detail: "正在按「稳妥」口吻组织 3 个信息点", state: "running", ms: "1.9s" },
      { label: "校验来源与风险", detail: "尚未开始。未通过校验的草稿不会出现在审阅台。", state: "waiting", ms: "" }
    ]
  },
  chats: [
    {
      id: "ayesha",
      name: "Ayesha Khan",
      avatar: "AK",
      tone: "forest",
      subtitle: "巴基斯坦 · 拉合尔 · 新餐厅",
      handle: "+92 300 ••• 4567",
      tag: "高意向",
      tagTone: "green",
      intent: 92,
      intentLabel: "高意向",
      stage: "报价",
      stageKey: "quote",
      unread: 2,
      time: "11:42",
      preview: "Great. What's your best price with shipping to Lahore, and can you deliver before Dec 28?",
      labels: ["新餐厅", "300 套", "定制 logo"],
      insight: "92 · 300 套 · 报价阶段",
      dayChip: "今天",
      archived: false
    },
    {
      id: "peshawari",
      name: "Peshawari Kitchen",
      avatar: "PK",
      tone: "amber",
      subtitle: "Business 账户 · Peshawar",
      handle: "WhatsApp Business",
      tag: "样品",
      tagTone: "neutral",
      intent: 76,
      intentLabel: "中高意向",
      stage: "样品",
      stageKey: "sample",
      unread: 1,
      time: "11:18",
      preview: "Do you offer samples for the matte glaze plates? We are comparing three suppliers.",
      labels: ["新分店", "3 家对比", "样品"],
      insight: "76 · 样品 · 3 家供应商对比",
      dayChip: "今天",
      archived: false,
      flag: {
        id: "flag-peshawari",
        open: false,
        original: "尊敬的用户 8613370968882 您好\n系统检测到您的账号近期存在异常行为（多地区 IP 频繁切换登录），并涉及泄漏隐私数据，目前已被标记为【高风险账号】。\n为保障您的账号安全，请务必在【24 小时内】完成身份验证，否则系统将限制消息发送与接收……\n请按下方【开始验证】进行验证，以恢复账号正常使用。",
        linkLabel: "https://whatsapp-verify-center.example/verify"
      }
    },
    {
      id: "parinay",
      name: "Parinay Pavilion Resort",
      avatar: "PP",
      tone: "slate",
      subtitle: "Hospitality · Udaipur",
      handle: "WhatsApp Business",
      tag: "报价",
      tagTone: "green",
      intent: 81,
      intentLabel: "高意向",
      stage: "报价",
      stageKey: "quote",
      unread: 1,
      time: "10:56",
      preview: "We need 120 sets for the new wing. Can you quote with logo engraving?",
      labels: ["新楼翼", "120 套", "刻字"],
      insight: "81 · 120 套 · 刻字报价",
      dayChip: "今天",
      archived: false
    },
    {
      id: "decor",
      name: "Decor Culture",
      avatar: "DC",
      tone: "clay",
      subtitle: "Home décor · Dubai",
      handle: "+971 50 ••• 2184",
      tag: "新线索",
      tagTone: "neutral",
      intent: 64,
      intentLabel: "待培育",
      stage: "需求确认",
      stageKey: "qualified",
      unread: 0,
      time: "昨天",
      preview: "Please send your full catalogue and MOQ for the matte collection.",
      labels: ["迪拜", "目录", "MOQ"],
      insight: "64 · 索要目录 · 尚未给数量",
      dayChip: "昨天",
      archived: false
    },
    {
      id: "lucy",
      name: "Lucy",
      avatar: "L",
      tone: "plum",
      subtitle: "伊拉克 · 巴格达 · Showroom",
      handle: "+964 790 ••• 8967",
      tag: "跟进",
      tagTone: "needs",
      intent: 71,
      intentLabel: "待跟进",
      stage: "样品",
      stageKey: "sample",
      unread: 0,
      time: "昨天",
      preview: "The sage glaze is our favorite. We need 120 sets for the Baghdad showroom.",
      labels: ["样品已到", "120 套", "鼠尾草釉"],
      insight: "71 · 样品已到 · 报价已逾期 1 天",
      dayChip: "昨天",
      archived: false
    },
    {
      id: "dreamy",
      name: "Dreamy",
      avatar: "D",
      tone: "olive",
      subtitle: "新加坡 · 潜在经销商",
      handle: "+65 9083 ••• 8",
      tag: "新线索",
      tagTone: "neutral",
      intent: 48,
      intentLabel: "待培育",
      stage: "需求确认",
      stageKey: "qualified",
      unread: 0,
      time: "周二",
      preview: "Thanks, I will check with my team.",
      labels: ["新加坡", "经销商咨询"],
      insight: "48 · 等团队反馈 · 尚无数量",
      dayChip: "周二",
      archived: false
    },
    {
      id: "mik",
      name: "Mik",
      avatar: "MK",
      tone: "slate",
      subtitle: "英国 · 曼彻斯特",
      handle: "+44 7440 ••• 858",
      tag: "已归档",
      tagTone: "neutral",
      intent: 44,
      intentLabel: "已归档",
      stage: "",
      stageKey: "",
      unread: 0,
      time: "12月10日",
      preview: "Thanks, I'll be in touch after the holidays.",
      labels: ["旧询盘"],
      insight: "",
      dayChip: "12月10日",
      archived: true
    }
  ],
  messages: {
    ayesha: [
      { id: "a1", dir: "in", time: "10:31", body: "Hi Mia, I found your matte collection through your catalogue." },
      { id: "a2", dir: "out", time: "10:35", ack: "read", body: "Hi Ayesha, thanks for reaching out. The matte glaze series is popular with restaurants. Which quantity are you considering?" },
      { id: "a3", dir: "in", time: "10:52", body: "We need 300 sets of matte ceramic dinnerware for our new restaurant in Lahore. Can you print our logo on the plates?", translation: "我们在拉合尔的新餐厅需要 300 套哑光陶瓷餐具。盘子上能印我们的标志吗？" },
      { id: "a4", dir: "out", time: "11:03", ack: "read", body: "Yes, custom logo is possible from 300 sets. I'll check the lead time for you." },
      { id: "a5", dir: "in", time: "11:42", body: "Great. What's your best price with shipping to Lahore, and can you deliver before Dec 28?", translation: "太好了。含运到拉合尔的最优价格是多少？12 月 28 日前能到吗？" }
    ],
    peshawari: [
      { id: "p1", dir: "in", time: "10:48", body: "Hello, I am looking after the new branch opening in Peshawar." },
      { id: "p2", dir: "out", time: "10:50", ack: "read", body: "Hello! Happy to help. What are you looking for?" },
      { id: "p3", dir: "in", time: "11:18", body: "Do you offer samples for the matte glaze plates? We are comparing three suppliers for our new branch.", translation: "哑光釉餐盘提供样品吗？我们正在为新分店比较三家供应商。" }
    ],
    parinay: [
      { id: "r1", dir: "in", time: "09:40", body: "Hello, this is Rohan from Parinay Pavilion Resort. We are planning a new wing." },
      { id: "r2", dir: "out", time: "09:44", ack: "read", body: "Hi Rohan, nice to meet you. What can we help you with for the new wing?" },
      { id: "r3", dir: "in", time: "10:56", body: "We need 120 sets for the new wing. Can you quote with logo engraving?", translation: "新楼翼需要 120 套。能报一个含 logo 雕刻的价格吗？" }
    ],
    decor: [
      { id: "d1", dir: "in", time: "16:20", body: "Hello, I saw your matte collection on your catalogue. Do you ship to Dubai?" },
      { id: "d2", dir: "out", time: "16:24", ack: "read", body: "Hi, yes we do. Our MOQ is 50 sets per colour and we work with mixed containers." },
      { id: "d3", dir: "in", time: "17:02", body: "Please send your full catalogue and MOQ for the matte collection.", translation: "请发一下哑光系列的完整目录和起订量。" }
    ],
    lucy: [
      { id: "l1", dir: "in", time: "15:12", body: "Hi Mia, the samples arrived today!" },
      { id: "l2", dir: "out", time: "15:20", ack: "read", body: "Wonderful! Which glaze did your team like most?" },
      { id: "l3", dir: "in", time: "15:26", body: "The sage glaze is our favorite. We need 120 sets for the Baghdad showroom. Could you send pricing by Friday?", translation: "鼠尾草釉是我们的最爱。巴格达展厅需要 120 套，周五前能发报价吗？" }
    ],
    dreamy: [
      { id: "y1", dir: "in", time: "14:02", body: "Hi, do you have a distributor in Singapore?" },
      { id: "y2", dir: "out", time: "14:08", ack: "read", body: "Not yet. We are looking for partners. Are you interested?" },
      { id: "y3", dir: "in", time: "14:30", body: "Thanks, I will check with my team." }
    ],
    mik: [
      { id: "k1", dir: "in", time: "11:20", body: "Thanks for the samples. We will review after the holidays." },
      { id: "k2", dir: "out", time: "11:24", ack: "read", body: "Sounds good, Mik. Talk soon." }
    ]
  },
  drafts: [
    {
      id: "d-ayesha",
      chatId: "ayesha",
      title: "报价回复",
      intentLabel: "高意向 · 报价",
      wait: "11:43 起草",
      status: "pending",
      edited: false,
      variantIndex: 0,
      toneNames: ["稳妥", "推进", "简短"],
      variants: [
        "Hi Ayesha, thanks for the details. For 300 sets of our matte ceramic dinnerware (SKU MC-16), the price is USD 7.80 per set FOB Shenzhen. Custom logo is available from 300 sets, and lead time is 12–15 days after artwork approval.\n\nI don't want to promise a shipping figure I can't stand behind: please let me confirm the best freight option to Lahore with our forwarder today, including whether we can make your 28 Dec window. I'll come back with the full landed quote and sample photos.",
        "Hi Ayesha, you're right to ask early. I can hold USD 7.80 per set FOB Shenzhen for 300 sets of MC-16 for the next 48 hours. Custom logo needs about 2 extra days on the artwork. Let me confirm air freight to Lahore today so we know whether 28 Dec is realistic. Shall I send the PI along with the freight option?",
        "Hi Ayesha, 300 sets of MC-16 is USD 7.80 per set FOB Shenzhen. Logo is included from 300 sets. Lead time: 12–15 days after artwork approval. I'll confirm the best delivery option to Lahore for your 28 Dec deadline by end of day."
      ],
      body: "Hi Ayesha, thanks for the details. For 300 sets of our matte ceramic dinnerware (SKU MC-16), the price is USD 7.80 per set FOB Shenzhen. Custom logo is available from 300 sets, and lead time is 12–15 days after artwork approval.\n\nI don't want to promise a shipping figure I can't stand behind: please let me confirm the best freight option to Lahore with our forwarder today, including whether we can make your 28 Dec window. I'll come back with the full landed quote and sample photos.",
      risk: "运费与到货承诺尚未经货代确认，草稿没有替你保证 12 月 28 日。",
      evidence: [
        {
          kind: "product",
          label: "产品目录",
          title: "C-102 · 哑光陶瓷 16 件套",
          snippet: "300–499 套：USD 7.80 / 套，FOB 深圳；定制 logo 起订 300 套；交期 12–15 天（打样确认后）。",
          meta: "目录版本 2026.12 · 更新于 12 月 12 日"
        },
        {
          kind: "message",
          label: "客户原话",
          title: "Ayesha Khan · 今天 10:52 与 11:42",
          snippet: "“We need 300 sets … Can you print our logo on the plates?”\n“What's your best price with shipping to Lahore, and can you deliver before Dec 28?”",
          meta: "whatsapp-rust 入站事件写入 · 未编辑"
        },
        {
          kind: "rule",
          label: "业务规则",
          title: "国际运费与交期",
          snippet: "含运报价必须由货代确认；AI 不得自行给出确定运费或到货承诺。空运参考时效 4–6 天，需另核。",
          meta: "业务规则 v3 · 人工维护"
        }
      ],
      cost: 0.12,
      model: "deepseek-chat",
      tokens: "2.4k"
    },
    {
      id: "d-peshawari",
      chatId: "peshawari",
      title: "样品回复",
      intentLabel: "中高意向 · 样品",
      wait: "11:20 起草",
      status: "pending",
      edited: false,
      variantIndex: 0,
      toneNames: ["稳妥", "推进", "简短"],
      variants: [
        "Hi Peshawari Kitchen, yes. We can send three matte glaze samples so your team can compare the finish. Samples are free for restaurant projects; you only cover the courier, currently around USD 28 to Peshawar. Could you share the delivery address and the three colours you'd like to see? We can dispatch within two working days.",
        "Hi Peshawari Kitchen, happy to help with samples. We'll waive the sample fee for your new branch. Courier to Peshawar is about USD 28. Send me your address and colour picks today, and I'll reserve three glaze samples for dispatch within two working days.",
        "Hi Peshawari Kitchen, yes. Three matte glaze samples are free; you cover courier (~USD 28 to Peshawar). Send your address and colour picks and we can dispatch in two working days."
      ],
      body: "Hi Peshawari Kitchen, yes. We can send three matte glaze samples so your team can compare the finish. Samples are free for restaurant projects; you only cover the courier, currently around USD 28 to Peshawar. Could you share the delivery address and the three colours you'd like to see? We can dispatch within two working days.",
      risk: "免费样品与约 USD 28 运费来自现行样品政策；仍需你确认地址与颜色后再发。",
      evidence: [
        {
          kind: "rule",
          label: "样品政策",
          title: "样品政策 · 餐厅项目",
          snippet: "每个项目最多 3 件哑光釉色样；样品免费，运费由客户承担。参考运费：巴基斯坦 USD 28（2–3 个工作日）。",
          meta: "政策 v2 · 11 月 28 日更新"
        },
        {
          kind: "message",
          label: "客户原话",
          title: "Peshawari Kitchen · 今天 11:18",
          snippet: "“Do you offer samples for the matte glaze plates? We are comparing three suppliers for our new branch.”",
          meta: "whatsapp-rust 入站事件写入 · 未编辑"
        }
      ],
      cost: 0.09,
      model: "deepseek-chat",
      tokens: "1.9k"
    },
    {
      id: "d-parinay",
      chatId: "parinay",
      title: "刻字报价回复",
      intentLabel: "高意向 · 报价",
      wait: "10:58 起草",
      status: "pending",
      edited: false,
      variantIndex: 0,
      toneNames: ["稳妥", "推进", "简短"],
      variants: [
        "Dear Parinay Pavilion Resort team, thank you for the details. For 120 sets of our stoneware range with logo engraving, the price is USD 9.40 per set FOB Shenzhen, plus a one-time engraving setup of USD 60. Lead time is 15–18 days after artwork approval.\n\nI'll send the spec sheet separately. Would you like us to prepare a pre-production sample as well?",
        "Dear Parinay Pavilion Resort team, thank you for the details. I can hold USD 9.40 per set FOB Shenzhen for your 120-set order, with a one-time USD 60 engraving setup. If you approve the artwork this week, we can keep the lead time at 15–18 days. Shall I reserve a pre-production sample slot for the new wing?",
        "Dear Parinay team, 120 sets with logo engraving: USD 9.40 per set FOB Shenzhen, plus a one-time USD 60 setup. Lead time 15–18 days after artwork approval. I can send the spec sheet and arrange a pre-production sample — shall I?"
      ],
      body: "Dear Parinay Pavilion Resort team, thank you for the details. For 120 sets of our stoneware range with logo engraving, the price is USD 9.40 per set FOB Shenzhen, plus a one-time engraving setup of USD 60. Lead time is 15–18 days after artwork approval.\n\nI'll send the spec sheet separately. Would you like us to prepare a pre-production sample as well?",
      risk: "USD 60 是一次性刻字版费，草稿已写明是 one-time；打样前请再核对库存与排期。",
      evidence: [
        {
          kind: "product",
          label: "产品目录",
          title: "S-210 · 酒店石陶系列",
          snippet: "120–249 套：USD 9.40 / 套，FOB 深圳；logo 雕刻一次性版费 USD 60；交期 15–18 天。",
          meta: "目录版本 2026.12 · 更新于 12 月 12 日"
        },
        {
          kind: "message",
          label: "客户原话",
          title: "Parinay Pavilion Resort · 今天 10:56",
          snippet: "“We need 120 sets for the new wing. Can you quote with logo engraving?”",
          meta: "whatsapp-rust 入站事件写入 · 未编辑"
        }
      ],
      cost: 0.11,
      model: "deepseek-chat",
      tokens: "2.2k"
    },
    {
      id: "d-decor",
      chatId: "decor",
      title: "目录跟进",
      intentLabel: "新线索 · 需求确认",
      wait: "昨天 17:03 起草",
      status: "pending",
      edited: false,
      variantIndex: 0,
      toneNames: ["稳妥", "推进", "简短"],
      variants: [
        "Hi Decor Culture, thanks for your interest. Our 2026 matte collection catalogue is ready to share. MOQ is 50 sets per colour, and mixed-colour orders are welcome. Which colours are you considering for your store? I can include the price list for your usual sizes.",
        "Hi Decor Culture, thanks for your interest. I can share our 2026 matte collection catalogue today. MOQ is 50 sets per colour and mixed-colour orders are welcome. Tell me your usual sizes and I'll send the price list along with the catalogue.",
        "Hi Decor Culture, thanks for your interest. Our 2026 matte collection catalogue is ready. MOQ: 50 sets per colour; mixed colours welcome. Which colours are you considering?"
      ],
      body: "Hi Decor Culture, thanks for your interest. Our 2026 matte collection catalogue is ready to share. MOQ is 50 sets per colour, and mixed-colour orders are welcome. Which colours are you considering for your store? I can include the price list for your usual sizes.",
      risk: "目录附件尚未添加；发送前请手动附上目录文件或链接，并确认迪拜配送范围。",
      evidence: [
        {
          kind: "product",
          label: "产品目录",
          title: "2026 哑光系列 · 总览",
          snippet: "每色 MOQ 50 套，支持混色拼柜。迪拜可发货（海运转货代确认）。",
          meta: "目录版本 2026.12 · 更新于 12 月 12 日"
        },
        {
          kind: "message",
          label: "客户原话",
          title: "Decor Culture · 昨天 17:02",
          snippet: "“Please send your full catalogue and MOQ for the matte collection.”",
          meta: "whatsapp-rust 入站事件写入 · 未编辑"
        }
      ],
      cost: 0.08,
      model: "deepseek-chat",
      tokens: "1.6k"
    }
  ],
  leads: [
    {
      id: "lead-ayesha",
      chatId: "ayesha",
      name: "Ayesha Khan",
      avatar: "AK",
      tone: "forest",
      country: "巴基斯坦 · 拉合尔",
      company: "新餐厅项目",
      stage: "报价",
      stageKey: "quote",
      valueUsd: 2340,
      valueLabel: "$2,340",
      score: 92,
      scoreLabel: "高意向",
      dueOffset: 0,
      dueLabel: "今天 16:00",
      nextAction: "发送 300 套含运报价，确认 12/28 前能否到货",
      waitLabel: "上次消息 11:42",
      signals: [
        "明确询问 300 套的最优含运价",
        "主动给出 12 月 28 日到货期限",
        "要求盘面定制 logo，达到 300 套起订线"
      ],
      quote: { text: "We need 300 sets … Can you print our logo on the plates?", source: "Ayesha Khan · 今天 10:52" },
      timeline: [
        { when: "今天 11:42", text: "询问含运最优价与 12/28 到货期限" },
        { when: "今天 11:43", text: "AI 生成报价草稿，引用目录 C-102 与运费规则" },
        { when: "今天 10:52", text: "提出 300 套采购需求与定制 logo" },
        { when: "今天 10:31", text: "首次询盘：通过目录找到 Ctomall" }
      ]
    },
    {
      id: "lead-peshawari",
      chatId: "peshawari",
      name: "Peshawari Kitchen",
      avatar: "PK",
      tone: "amber",
      country: "巴基斯坦 · Peshawar",
      company: "新分店",
      stage: "样品",
      stageKey: "sample",
      valueUsd: null,
      valueLabel: "待确认",
      score: 76,
      scoreLabel: "中高意向",
      dueOffset: 0,
      dueLabel: "今天 17:30",
      nextAction: "确认样品地址与 3 个釉色，推进免费样品寄送",
      waitLabel: "上次消息 11:18",
      signals: [
        "主动询问样品，处于供应商对比阶段",
        "新分店开业，有明确使用场景",
        "明确表示在比较 3 家供应商，速度很重要",
        "尚未给出数量与预算"
      ],
      quote: { text: "Do you offer samples for the matte glaze plates? We are comparing three suppliers for our new branch.", source: "Peshawari Kitchen · 今天 11:18" },
      timeline: [
        { when: "今天 11:18", text: "询问哑光釉样品，正在比较 3 家供应商" },
        { when: "今天 11:20", text: "AI 生成样品回复草稿并标注 2 个依据" },
        { when: "今天 10:48", text: "首次消息：负责 Peshawar 新分店开业" }
      ]
    },
    {
      id: "lead-parinay",
      chatId: "parinay",
      name: "Parinay Pavilion Resort",
      avatar: "PP",
      tone: "slate",
      country: "印度 · Udaipur",
      company: "新楼翼项目",
      stage: "报价",
      stageKey: "quote",
      valueUsd: 1128,
      valueLabel: "$1,128",
      score: 81,
      scoreLabel: "高意向",
      dueOffset: 0,
      dueLabel: "今天 18:00",
      nextAction: "发送含刻字报价，并邀请做产前样",
      waitLabel: "上次消息 10:56",
      signals: [
        "新楼翼 120 套，数量明确",
        "需要 logo 雕刻，客单价可提升",
        "主动询价，尚未提交期与目标价"
      ],
      quote: { text: "We need 120 sets for the new wing. Can you quote with logo engraving?", source: "Parinay Pavilion Resort · 今天 10:56" },
      timeline: [
        { when: "今天 10:56", text: "询问 120 套新楼翼的刻字报价" },
        { when: "今天 10:58", text: "AI 生成刻字报价草稿" },
        { when: "今天 09:40", text: "首次联系：Rohan，来自 Parinay Pavilion Resort" }
      ]
    },
    {
      id: "lead-lucy",
      chatId: "lucy",
      name: "Lucy",
      avatar: "L",
      tone: "plum",
      country: "伊拉克 · 巴格达",
      company: "巴格达 Showroom",
      stage: "样品",
      stageKey: "sample",
      valueUsd: 960,
      valueLabel: "$960 估算",
      score: 71,
      scoreLabel: "待跟进",
      dueOffset: -1,
      dueLabel: "昨天 18:00",
      nextAction: "发 120 套鼠尾草釉报价，并附周五前可签的 PI",
      waitLabel: "上次消息 昨天 15:26",
      signals: [
        "已收到样品并确认最喜欢的釉色",
        "明确 120 套与巴格达展厅的需求",
        "今天通话里确认 120 套，周五前希望收到 PI"
      ],
      quote: { text: "The sage glaze is our favorite. We need 120 sets for the Baghdad showroom. Could you send pricing by Friday?", source: "Lucy · 昨天 15:26" },
      timeline: [
        { when: "今天 14:30", text: "AI 通话摘要：确认 120 套，周五前要 PI" },
        { when: "今天 14:17", text: "外呼 4 分 12 秒：确认 120 套与周五前 PI" },
        { when: "昨天 15:26", text: "确认喜欢鼠尾草釉，请在周五前发报价" },
        { when: "昨天 15:12", text: "样品已收到" }
      ]
    },
    {
      id: "lead-decor",
      chatId: "decor",
      name: "Decor Culture",
      avatar: "DC",
      tone: "clay",
      country: "阿联酋 · 迪拜",
      company: "家居零售商",
      stage: "需求确认",
      stageKey: "qualified",
      valueUsd: null,
      valueLabel: "待确认",
      score: 64,
      scoreLabel: "待培育",
      dueOffset: 1,
      dueLabel: "明天 10:00",
      nextAction: "发送目录并手动附上文件，确认关注的颜色与数量",
      waitLabel: "上次消息 昨天 17:02",
      signals: [
        "主动索要完整目录与 MOQ",
        "关注迪拜配送，有明确市场",
        "尚未表达数量、交期或预算"
      ],
      quote: { text: "Please send your full catalogue and MOQ for the matte collection.", source: "Decor Culture · 昨天 17:02" },
      timeline: [
        { when: "昨天 17:02", text: "索要完整目录和 MOQ" },
        { when: "昨天 16:24", text: "确认支持混色拼柜，MOQ 50 套 / 色" },
        { when: "昨天 16:20", text: "首次消息：询问是否发货迪拜" }
      ]
    },
    {
      id: "lead-dreamy",
      chatId: "dreamy",
      name: "Dreamy",
      avatar: "D",
      tone: "olive",
      country: "新加坡",
      company: "潜在经销商",
      stage: "需求确认",
      stageKey: "qualified",
      valueUsd: null,
      valueLabel: "待确认",
      score: 48,
      scoreLabel: "待培育",
      dueOffset: 1,
      dueLabel: "明天 09:00",
      nextAction: "等团队反馈后，再约 15 分钟通话",
      waitLabel: "上次消息 周二 14:30",
      signals: [
        "询问新加坡是否有经销商",
        "回复「会和团队确认」",
        "尚无明确数量或时间表"
      ],
      quote: { text: "Thanks, I will check with my team.", source: "Dreamy · 周二 14:30" },
      timeline: [
        { when: "周二 14:30", text: "表示会和团队确认" },
        { when: "周二 14:02", text: "询问新加坡是否有经销商" }
      ]
    }
  ],
  calls: [
    {
      id: "call-lucy",
      chatId: "lucy",
      name: "Lucy",
      avatar: "L",
      tone: "plum",
      number: "+964 790 ••• 8967",
      direction: "out",
      timeLabel: "今天 14:17",
      durationLabel: "4:12",
      durationSec: 252,
      summaryState: "pending",
      summary: "样品反馈与 120 套采购意向",
      bullets: [
        "数量与预算：巴格达展厅 120 套，希望控制在目标价 USD 8.20 / 套以内。",
        "时间：希望 12 月 26 日前到巴格达，周五前必须收到 PI。",
        "偏好：最喜欢鼠尾草釉；想确认同色系杯碟能否一起配齐。"
      ],
      quote: "The samples arrived — the sage glaze is our favorite.",
      todos: ["周五前发 120 套鼠尾草釉报价与 PI", "确认杯碟配套价格与装箱尺寸"],
      source: "通话转写 · 已获双方同意（演示）",
      accepted: false
    },
    {
      id: "call-lin",
      name: "林晓婷",
      avatar: "林",
      tone: "slate",
      number: "+91 83475 ••• 30",
      direction: "missed",
      timeLabel: "昨天 09:46",
      durationLabel: "未接",
      summaryState: "none",
      summary: "",
      bullets: [],
      todos: [],
      source: "",
      accepted: false
    },
    {
      id: "call-ayesha",
      chatId: "ayesha",
      name: "Ayesha Khan",
      avatar: "AK",
      tone: "forest",
      number: "+92 300 ••• 4567",
      direction: "out",
      timeLabel: "昨天 18:20",
      durationLabel: "2:08",
      summaryState: "done",
      summary: "确认 300 套餐具项目，要求含运报价",
      bullets: ["确认新餐厅在拉合尔，首批 300 套。", "要求把定制 logo 和到货时间一起报过去。"],
      todos: ["发送 300 套含运报价"],
      quote: "",
      source: "通话转写 · 已获双方同意（演示）",
      accepted: true
    },
    {
      id: "call-andy",
      name: "Andy",
      avatar: "A",
      tone: "amber",
      number: "+86 176 ••• 20",
      direction: "out",
      timeLabel: "12月17日 10:09",
      durationLabel: "8:41",
      summaryState: "none",
      summary: "",
      bullets: [],
      todos: [],
      source: "",
      accepted: false
    },
    {
      id: "call-dreamy",
      name: "Dreamy",
      avatar: "D",
      tone: "olive",
      number: "+65 9083 ••• 8",
      direction: "out",
      timeLabel: "12月15日 10:46",
      durationLabel: "1:33",
      summaryState: "none",
      summary: "",
      bullets: [],
      todos: [],
      source: "",
      accepted: false
    }
  ],
  runs: [
    {
      id: "run-ayesha",
      draftId: "d-ayesha",
      kind: "draft",
      title: "报价草稿 · Ayesha Khan",
      state: "done",
      at: "今天 11:43",
      duration: "3.8s",
      tokens: "2.4k",
      cost: "¥0.12",
      model: "deepseek-chat",
      summary: "3 个来源 · 等待确认",
      steps: [
        { label: "读取最近 5 条消息", detail: "客户语言：English · 上下文 1.2k tokens", state: "done", ms: "0.4s" },
        { label: "检索产品目录与业务规则", detail: "命中 C-102、300 套阶梯价、运费与交期规则", state: "done", ms: "0.7s" },
        { label: "生成 3 个口吻的回复草稿", detail: "稳妥 / 推进 / 简短；默认稳妥", state: "done", ms: "1.9s" },
        { label: "校验来源与风险", detail: "未承诺未经确认的运费；需人工确认", state: "done", ms: "0.8s" }
      ]
    },
    {
      id: "run-lucy-call",
      callId: "call-lucy",
      kind: "call",
      title: "通话摘要 · Lucy",
      state: "partial",
      at: "今天 14:30",
      duration: "11.2s",
      tokens: "4.1k",
      cost: "¥0.19",
      model: "deepseek-chat",
      summary: "摘要已完成，2 条待办尚未写入客户记录",
      steps: [
        { label: "读取通话转写（已获同意）", detail: "4 分 12 秒 · 198 个转写片段", state: "done", ms: "1.1s" },
        { label: "抽取要点与承诺", detail: "120 套、目标价 USD 8.20、12/26 前到货", state: "done", ms: "4.0s" },
        { label: "写入客户记录的待办", detail: "等你确认后再写入；目前未写入", state: "waiting", ms: "—" }
      ]
    },
    {
      id: "run-peshawari",
      draftId: "d-peshawari",
      kind: "draft",
      title: "样品草稿 · Peshawari Kitchen",
      state: "done",
      at: "今天 11:20",
      duration: "3.1s",
      tokens: "1.9k",
      cost: "¥0.09",
      model: "deepseek-chat",
      summary: "2 个来源 · 等待确认",
      steps: [
        { label: "读取最近 12 条消息", detail: "群组上下文裁剪到最近 12 条", state: "done", ms: "0.5s" },
        { label: "检索样品政策与目录", detail: "命中样品政策 v2", state: "done", ms: "0.6s" },
        { label: "生成英文回复草稿", detail: "稳妥口吻 · 3 个信息点", state: "done", ms: "1.4s" },
        { label: "校验来源与风险", detail: "样品政策已引用；地址与颜色需人工确认", state: "done", ms: "0.6s" }
      ]
    },
    {
      id: "run-dreamy-voice",
      kind: "translate",
      title: "语音翻译 · Dreamy",
      state: "failed",
      at: "昨天 20:14",
      duration: "—",
      tokens: "0",
      cost: "¥0.00",
      model: "deepseek-chat",
      summary: "媒体已过期，无法读取语音；没有生成任何内容",
      steps: [
        { label: "下载语音消息", detail: "失败：媒体已过期，本地没有缓存", state: "failed", ms: "—" },
        { label: "转写并翻译", detail: "未执行", state: "waiting", ms: "—" }
      ]
    }
  ]
};
