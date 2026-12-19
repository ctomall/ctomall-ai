---
purpose: "让一个外贸业务员在手机上把 WhatsApp 询盘处理成下一步行动：Rust 桥接器真实收发，AI 只起草与解释，人确认后送达。"
user: "Ctomall 的业务负责人 Mia（每天亲自回询盘，1–3 人小团队）"
roles:
  - name: 业务负责人 Mia
    opens_daily: true
    does: "早上看今天该处理谁；审 AI 草稿；回客户；记下一步"
  - name: 管理员（同一人兼任，首版不做权限分离）
    opens_daily: false
    does: "看桥接健康、AI 用量、配对 / 重连"
surface: phone
register: h5
morphology: A-app-shell
structure:
  primary: pipeline
  secondary: console
moment: "早上到工位第一件事；新询盘或草稿就绪时；通话结束后"
dials: { soul: 6, spectacle: 3, density: 7 }
subject: "WhatsApp 会话与由会话产生的下一步行动"
hook:
  line: "4 条 AI 草稿，等你过目。"
  clauses:
    - text: "4 条 AI 草稿"
      field: "count(ai_drafts where status = 'pending_review')"
      writer: system
      when: "AI Orchestrator 生成草稿后写入；批准 / 拒绝 / 发送后改为 sent / rejected"
      empty: "草稿清零时改写为「草稿都处理完了。新的消息会在这里变成待审草稿。」"
      disconnected: "显示离线横幅「桥接器未连接 · 数据为最近一次同步」；不虚构新消息"
    - text: "4 位客户等你跟进，其中 1 位已逾期"
      field: "count(leads where due_at <= today_end and stage not in ('won','lost'))；逾期 = due_at < today_start"
      writer: derived
      when: "消息事件、AI 提取的下一步、用户手改后重算"
      empty: "今天没有到期跟进。可以去和新线索打个招呼。"
      disconnected: "保留上次计算并标注「最近一次同步」"
    - text: "桥接器在线 · 42 ms"
      field: "bridge_state.state / rtt_ms / last_heartbeat_at"
      writer: integration
      when: "whatsapp-rust 连接、心跳、重连"
      empty: "未配对时显示「尚未连接 WhatsApp」+ 配对按钮"
      disconnected: "不显示在线；显示橙色横幅，时间改为最近同步时刻"
cold_start:
  day_1: "还没有会话。先配对手机 WhatsApp，或等第一条消息；同步完成后 AI 才会起草。"
  day_2: "AI 首次分析完成后，审阅台出现带来源的草稿；没有草稿时提示可让 AI 为到期客户起草跟进。"
  day_7: "最近 7 天处理了 N 条草稿；未处理草稿不会自动发送，只会保持待审并可被拒绝。"
  re_entry: "打开回上次停留的 tab 与滚动位置；新事项用计数显示，不是弹窗轰炸。"
home:
  - "顶栏：Ctomall 桥形标记、桥接状态、搜索、我的"
  - "结论条：大号待审数 + 到期跟进数 + 主按钮「打开审阅台」+ 桥接 RTT"
  - "筛选轨：全部 / 未读 / 高意向 / 待确认 / 已归档"
  - "智能排序的会话列表：头像、姓名、摘要、时间、未读数、AI 标签"
channels:
  - name: 消息
    type: feed
    weight: primary
    does: "看结论条，筛选并进入会话；在会话里读原文 / 译文，审、改、发 AI 草稿"
    pages:
      - { level: L1, shows: "结论条 + 筛选 + 会话列表", actions: [筛会话, 搜索, 打开审阅台, 打开会话] }
      - { level: L2, shows: "会话：客户脉搏、消息、AI 安全提醒、AI 草稿卡、输入栏", actions: [发送草稿, 换口吻, 修改, 查看依据, 手动发消息, 打开附加菜单] }
      - { level: L3, shows: "依据 sheet / 修改草稿 sheet / 附加菜单", actions: [复制草稿, 保存修改, 选择附件入口] }
  - name: 通话
    type: ledger
    weight: secondary
    does: "看最近通话；打开有转写同意的通话，读 AI 摘要与待办，确认后写入客户记录"
    pages:
      - { level: L1, shows: "本月通话上下文 + 通话列表（含摘要标记）", actions: [筛选, 打开摘要] }
      - { level: L2, shows: "通话摘要 sheet：要点、待办、来源说明", actions: [加入客户记录, 去跟进] }
  - name: AI
    type: console
    weight: primary
    does: "审阅 AI 草稿；看正在运行的 AI 分析并可停止；看历史运行与费用回执"
    pages:
      - { level: L1, shows: "置顶运行条（进行中 / 待确认）+ 待审队列 + 历史 + 月度预算、月度用量", actions: [批准并发送, 修改, 拒绝, 打开运行日志, 停止, 查看依据, 查看用量] }
      - { level: L2, shows: "运行详情 sheet：步骤、耗时、模型、token、费用、状态；失败步骤可重试", actions: [停止运行, 重试失败步] }
      - { level: L2, shows: "AI 规则 sheet：自动发送 FAQ 关、必须显示来源开、预算上限", actions: [切换 FAQ 自动回复, 查看规则] }
  - name: 客户
    type: pipeline
    weight: primary
    does: "看今天该跟进谁；打开客户看评分依据与下一步；回到会话"
    pages:
      - { level: L1, shows: "跟进摘要 + 阶段筛选 + 到期队列（姓名、金额、下一步、逾期）", actions: [筛阶段, 打开客户, 去聊天] }
      - { level: L2, shows: "客户详情 push 层：画像、AI 评分依据、阶段进度、下一步、最近事件", actions: [去聊天, 返回] }
  - name: 我的
    type: registry
    weight: secondary
    does: "看桥接健康、模拟断线 / 恢复、重新配对、AI 规则和用量、隐私说明"
    pages:
      - { level: L1, shows: "账号卡 + 桥接健康卡 + 设置入口", actions: [打开桥接诊断, 打开 AI 规则, 打开隐私, 打开配对] }
      - { level: L2, shows: "桥接诊断 sheet：状态、版本、心跳、队列、安全说明、模拟断线、重新配对", actions: [模拟断线, 恢复连接, 重新配对] }
      - { level: L2, shows: "配对屏：二维码 / 8 位配对码，握手进度", actions: [模拟扫码成功, 改用配对码, 返回] }
entities:
  - name: Chat
    fields: [id, jid, display_name, avatar_initials, avatar_tone, subtitle, labels, unread_count, intent_score, intent_label, last_message_at, last_preview, archived]
    written_by: { display_name: bridge, unread_count: bridge, labels: user, intent_score: derived, last_preview: bridge }
    relations: [Chat 1-n Message, Chat 1-n AIDraft, Chat 1-0..1 Lead, Chat 1-n CallEvent]
  - name: Message
    fields: [id, chat_id, direction, body, translation, sent_at, ack, kind, flagged]
    written_by: { direction: bridge, body: bridge, sent_at: bridge, ack: bridge, translation: system, flagged: system }
    relations: [Message n-1 Chat]
  - name: AIDraft
    fields: [id, chat_id, title, intent_label, body, variants, variant_index, evidence, risk_note, status, created_at, model, cost_cny]
    written_by: { body: system, evidence: system, status: user, body_on_edit: user, cost_cny: system }
    relations: [AIDraft n-1 Chat, AIDraft 1-n Evidence]
  - name: Lead
    fields: [id, chat_id, name, company, country, stage, value_usd, next_action, due_at, score, score_reasons, timeline]
    written_by: { stage: user, next_action: user, due_at: user, value_usd: user, score: derived, score_reasons: derived, timeline: system }
    relations: [Lead 1-1 Chat]
  - name: CallEvent
    fields: [id, chat_id, name, number_masked, direction, started_at, duration_s, state, summary, next_steps, consent]
    written_by: { direction: bridge, duration_s: bridge, summary: system, next_steps: system, consent: user }
    relations: [CallEvent n-1 Chat]
  - name: AIRun
    fields: [id, kind, title, state, steps, started_at, duration_ms, model, tokens, cost_cny]
    written_by: { steps: system, state: system, cost_cny: system, start: system }
    relations: [AIRun 1-0..1 AIDraft]
  - name: KnowledgeItem
    fields: [id, title, type, snippet, body, meta, updated_at]
    written_by: { all: user }
    relations: [AIDraft n-n KnowledgeItem via Evidence]
mvp: [消息, AI 审阅, 客户跟进, 我的 / 桥接诊断]
later: [通话摘要, 语音转写, FAQ 自动回复白名单, 团队共享收件箱, 官方 Cloud API 适配]
visual: "WhatsApp 的白 / 绿母语 + 薄荷纸感 + 大号编辑式数字 + 柿橙色表示「等你决定」；深绿墨色；Geist + 中文 Noto Sans SC；不用紫色 AI 霓虹、玻璃拟态、照片头像。"
seam: none
excluded:
  - "自动群发 / 未知号码主动私信"
  - "AI 自主发送（默认关闭，且不可关闭人工确认）"
  - "多租户 / 权限系统 / 计费"
  - "iOS 客户端"
  - "真实 WhatsApp 网络接入（原型阶段）"
deferred:
  - "多账号与团队坐席（云端 sidecar）"
  - "短视频 / 朋友圈更新"
  - "官方 Cloud API 适配器实现"
---

# Ctomall AI · Workbench Spec

## 这是什么

围着一批「客户对话」转的业务台。它解决的不是「怎么发 WhatsApp」，而是：

> 早上九点，哪几个客户值得我立刻回？AI 替我写的是什么，我凭什么信？我点完“发送”，消息真的发出去了吗？

现有 WhatsApp Business 让你翻列表、猜谁着急、自己手打英文；现有 Glass Chat 更像一个个人聊天壳，AI 面板只是三个孤立按钮。Ctomall AI 把 **消息 → 草稿 → 审阅 → 发送 → 跟进** 做成一条闭环，并把 whatsapp-rust 桥接器的连接状态如实放在每一天的路径里。

## 证据与继承

- 实拍截图里的 Ctomall 账号、Peshawari Kitchen / Parinay Pavilion Resort / Decor Culture 等聊天对象与 Lucy / Dreamy / 林晓婷等通话记录，用来生成贴近真实业务的演示数据（姓名已演示化处理，电话号码脱敏）。
- 截图里那条「高风险账号，24 小时点【开始验证】」是钓鱼特征明显的消息，本设计把它变成 AI 安全提醒，不重现成可点击的假按钮诱导用户。
- 既有 `whatsapp-rust` Android 内嵌桥接是真机验证过的路线；新设计在其上补历史同步、序列号事件游标、幂等 outbox 和 AI 审阅闭环。

## 普通的一天（端到端）

Mia 下午打开 Ctomall AI（演示快照：2026-12-17 15:40）。结论条说「4 条 AI 草稿，等你过目。还有 4 位客户等你跟进，其中 1 位已逾期。」她点主按钮，进入 AI 审阅页。第一条是 Ayesha Khan 的报价回复：草稿用英文写了 300 套哑光陶瓷 16 件套、$7.80/套、定制 logo 起订 300 套、交期 12–15 天；卡片下方能点开「3 个依据」：产品目录 C-102、客户原话、国际运费业务规则。她发现草稿没有承诺具体运费，而是说会向货代确认。她点「批准并发送」，卡片变成「已发送」。然后回到消息页，Ayesha 会话多了一条绿色发出气泡。接着她打开客户页，看到 Lucy 已逾期 1 天：今天外呼里 Lucy 确认喜欢鼠尾草釉色，希望周五前收到 120 套报价。她点「去会话」，输入一条简短跟进并发出。全程她没有离开手机，也没有任何 AI 自行发出的消息。

## 为什么是这五个模块

- **消息**是主对象（inbox）本身，直接承接 WhatsApp 的习惯，不做成数据表。
- **AI 审阅**是把「可托付」做成界面：三种时态在手机上一屏里——顶部运行条是未来/现在，待审卡是现在，历史回执是过去。批准卡带「要做什么 / 影响什么 / 凭什么 / 三种动作」。
- **客户**是管道的下一层：把消息变成到期跟进和金额；它回答「今天谁该管」。
- **通话**先只读通话记录与经同意的摘要，不强行做网络电话；它补上语音线索到文字行动的另一半。
- **我的**是桥接器健康与信任的底：在线状态、重连、配对、数据与预算都在这。

## 数据地板

结论条、待审卡、到期队列都不是装饰性数字：它们的来源与写入者已固定在上面的 frontmatter。任何依赖「未来集成」的数字不进入首屏。所有 AI 草稿必须有 `evidence[]`；如果没有，UI 显示 `needs_source` 而不是装作确定。

## 给实现方

- 从 `docs/PRODUCT.md` 的第 9 节验收标准开始验收；当前实现是 `index.html` 的原型（演示数据在 `assets/app.js` 顶部，状态保存在内存中）。
- 视觉 token 在 `assets/styles.css` 的 `:root`；不要引入第二种强调色。绿色 = 品牌 / 已自动完成；橙褐 = 等待你确认；红 = 失败 / 不可逆警示。
- 每个 tab 是独立的滚动容器；切换 tab 保留滚动位置。详情是 `.screen` push 层（translateX），不要用整页刷新。
- 顶部状态条高 44px + safe area；底部 floating tabbar 高 66px；每个 `.view` 底部留出 at least 116px，避免最后一行被遮住。
- 所有可点元素 ≥ 44×44px 命中区，必须有 `:active` 状态；不要用 hover 作为唯一反馈。
- AI 审阅台遵循 ai-console：运行条（未来）+ 审阅区（现在）+ 历史回执（过去）都在一屏可到达；停止是常驻控件；任何外部发送必须走 `approveDraft` 且先落 outbox。
- 空状态要写具体下一步；不要出现 `--` 或 0 行表格。
- 这是手机 H5，桌面 ≥560px 只显示 406px 宽的手机框，背景是鼠尾草绿深色径向渐变，不用纯灰。
- 真机生产实现：Kotlin / Jetpack Compose + 现有 Rust 桥 JNI；H5 是设计参照与可交互规格，不是最终容器。
