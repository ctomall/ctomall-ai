// Ctomall AI prototype QA: real clicks in headless Chrome, screenshots, assertions.
import fs from "node:fs";
import { launchPage } from "./cdp.mjs";

const SHOTS = "screenshots";
const results = [];
const assert = (condition, label) => {
  if (!condition) throw new Error(`ASSERT FAILED: ${label}`);
  results.push(label);
  console.log(`  ✓ ${label}`);
};
const q = JSON.stringify;

/* ------------------------------------------------------------------ */
/*  1. Visual walk — produces the deliverable screenshots              */
/* ------------------------------------------------------------------ */
console.log("\n[visual]");
{
  const p = await launchPage({ width: 390, height: 844, dpr: 2, mobile: true });
  try {
    await p.screenshot(`${SHOTS}/01-inbox.png`);
    let info = await p.evaluate(`({
      hook: document.querySelector('.hook-title').innerText,
      active: document.querySelector('.view.on').dataset.view,
      date: document.querySelector('.hook-date').innerText,
      clock: document.querySelector('#statusTime').innerText
    })`);
    assert(info.active === "inbox", "首屏是消息 tab");
    assert(info.hook.includes("4 条 AI 草稿"), "结论条读到 4 条待审草稿");
    console.log("  date/clock:", info.date, info.clock);

    await p.click('.tab[data-tab="ai"]');
    await p.sleep(350);
    await p.screenshot(`${SHOTS}/02-ai-review.png`);
    assert(await p.evaluate(`document.querySelector('.view.on').dataset.view === 'ai'`), "点击底部 AI 进入审阅台");

    await p.click('.review-card [data-action="view-evidence"]');
    await p.sleep(600);
    await p.screenshot(`${SHOTS}/03-evidence.png`);
    assert((await p.evaluate(`document.querySelectorAll('.sheet .evidence-card').length`)) === 3, "依据 sheet 展开 3 个来源");
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(500);

    await p.click('.review-card [data-action="edit-draft"]');
    await p.sleep(550);
    await p.screenshot(`${SHOTS}/04-edit-draft.png`);
    assert(await p.evaluate(`document.querySelector('#editDraftText')?.value.includes('USD 7.80')`), "修改草稿 sheet 可编辑");
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(450);

    await p.click('.tab[data-tab="inbox"]');
    await p.sleep(250);
    await p.click('.chat-row[data-chat="ayesha"]');
    await p.sleep(550);
    await p.screenshot(`${SHOTS}/05-chat-ai-draft.png`);
    assert(await p.evaluate(`Boolean(document.querySelector('.screen.on .ai-card'))`), "Ayesha 会话里有 AI 草稿卡");
    assert(await p.evaluate(`document.querySelector('.chat-scroll').scrollTop + document.querySelector('.chat-scroll').clientHeight >= document.querySelector('.chat-scroll').scrollHeight - 3`), "打开会话后滚到最新消息");

    await p.click('.ai-card-actions .btn.primary');
    await p.sleep(1200);
    await p.screenshot(`${SHOTS}/06-chat-sent.png`);
    assert(await p.evaluate(`!document.querySelector('.screen.on .ai-card')`), "发送草稿后草稿卡收起");
    assert(await p.evaluate(`window.CTOMALL.DATA.drafts.find(d=>d.id==='d-ayesha').status === 'sent'`), "Ayesha 草稿状态变成 sent");

    await p.click('.screen.on [data-action="back-screen"]');
    await p.sleep(500);
    await p.screenshot(`${SHOTS}/07-inbox-after-send.png`);
    assert(await p.evaluate(`document.querySelector('.hook-title').innerText.includes('3 条 AI 草稿')`), "发送后首屏结论条同步为 3 条");

    await p.click('.tab[data-tab="leads"]');
    await p.sleep(300);
    await p.screenshot(`${SHOTS}/08-leads.png`);
    await p.click('.lead-card[data-lead="lead-lucy"]');
    await p.sleep(550);
    await p.screenshot(`${SHOTS}/09-lead-detail.png`);
    assert(await p.evaluate(`document.querySelector('.screen.on .lead-hero h1')?.innerText === 'Lucy'`), "客户卡片打开 Lucy 档案");
    await p.click('.screen.on [data-action="back-screen"]');
    await p.sleep(500);

    await p.click('.tab[data-tab="calls"]');
    await p.sleep(300);
    await p.screenshot(`${SHOTS}/10-calls.png`);
    await p.click('.call-hero');
    await p.sleep(550);
    await p.screenshot(`${SHOTS}/11-call-summary.png`);
    assert(await p.evaluate(`Boolean(document.querySelector('.sheet .summary-list'))`), "Lucy 通话摘要 sheet 打开");
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(450);

    await p.click('.tab[data-tab="me"]');
    await p.sleep(300);
    await p.screenshot(`${SHOTS}/12-me.png`);
    await p.click('.bridge-card');
    await p.sleep(550);
    await p.screenshot(`${SHOTS}/13-bridge.png`);
    assert(await p.evaluate(`document.querySelector('#sheetTitle')?.innerText.includes('桥接器')`), "桥接诊断 sheet 打开");
    await p.click('[data-action="simulate-offline"]');
    await p.sleep(350);
    await p.sleep(2700);
    await p.screenshot(`${SHOTS}/14-bridge-offline.png`);
    assert(await p.evaluate(`window.CTOMALL.ui.offline === true`), "模拟断线将桥接器置为离线");
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(450);
    await p.click('.tab[data-tab="inbox"]');
    await p.sleep(300);
    await p.screenshot(`${SHOTS}/15-inbox-offline.png`);
    assert(await p.evaluate(`Boolean(document.querySelector('.offline-banner'))`), "离线时首屏出现诚实的状态横幅");
    await p.click('.chat-row[data-chat="peshawari"]');
    await p.sleep(500);
    await p.evaluate(`document.querySelector('.security-flag')?.scrollIntoView({block:'center'})`);
    await p.sleep(250);
    await p.screenshot(`${SHOTS}/16-chat-security.png`);
    assert(await p.evaluate(`Boolean(document.querySelector('.security-flag')) && !document.querySelector('.security-flag a')`), "风险消息已折叠，原文中没有可点击链接");
    await p.click('[data-action="toggle-flag"]');
    await p.sleep(250);
    await p.evaluate(`document.querySelector('.security-flag')?.scrollIntoView({block:'center'})`);
    await p.sleep(200);
    await p.screenshot(`${SHOTS}/17-security-expanded.png`);
    assert(await p.evaluate(`Boolean(document.querySelector('.sf-original'))`), "风险消息可以展开原文但链接被移除");
    await p.click('.screen.on [data-action="back-screen"]');
    await p.sleep(500);
    await p.click('.tab[data-tab="me"]');
    await p.sleep(250);
    await p.click('.bridge-card');
    await p.sleep(500);
    await p.click('[data-action="restore-online"]');
    await p.sleep(500);
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(500);
    await p.sleep(2200);
    await p.screenshot(`${SHOTS}/17b-me-online-again.png`);
    await p.click('.menu-row[data-sheet="airules"]');
    await p.sleep(500);
    await p.screenshot(`${SHOTS}/18-ai-rules.png`);
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(400);
    await p.click('.menu-row[data-sheet="usage"]');
    await p.sleep(500);
    await p.screenshot(`${SHOTS}/19-usage.png`);
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(400);
    await p.click('.bridge-card');
    await p.sleep(500);
    await p.click('[data-action="reopen-pair"]');
    await p.sleep(550);
    await p.screenshot(`${SHOTS}/20-pair-qr.png`);
    assert(await p.evaluate(`Boolean(document.querySelector('.screen.on .qr-frame svg'))`), "配对屏显示演示二维码");
    await p.click('[data-action="pair-scan"]');
    await p.sleep(500);
    await p.screenshot(`${SHOTS}/21-pair-handshake.png`);
    await p.sleep(950);
    await p.screenshot(`${SHOTS}/22-pair-done.png`);
    await p.sleep(1500);
    assert(await p.evaluate(`window.CTOMALL.ui.screens.length === 0`), "配对完成后自动回到已连接界面");
    await p.sleep(2800);
    await p.click('.tab[data-tab="inbox"]');
    await p.sleep(300);
    await p.click('.topbar [data-action="open-search"]');
    await p.sleep(650);
    await p.screenshot(`${SHOTS}/23-search.png`);
    await p.setValue("#searchInput", "样品");
    await p.sleep(250);
    await p.screenshot(`${SHOTS}/24-search-results.png`);
    assert(await p.evaluate(`document.querySelector('#searchResults').innerText.includes('Peshawari')`), "搜索「样品」命中 Peshawari Kitchen");

    // restore a pristine state for any later inspection
    console.log("  visual console errors:", p.consoleErrors);
    assert(p.consoleErrors.length === 0, "视觉走查无 console error");
  } finally {
    await p.close();
  }
}

/* Desktop, framed presentation */
{
  const p = await launchPage({ width: 1440, height: 1000, dpr: 1, mobile: false });
  try {
    await p.screenshot(`${SHOTS}/00-desktop.png`);
    console.log("  desktop console errors:", p.consoleErrors);
  } finally {
    await p.close();
  }
}

/* ------------------------------------------------------------------ */
/*  2. Functional checks on a fresh page                               */
/* ------------------------------------------------------------------ */
console.log("\n[functional]");
{
  const p = await launchPage({ width: 390, height: 844, dpr: 2, mobile: true });
  try {
    const pendingCount = () =>
      p.evaluate(`window.CTOMALL.DATA.drafts.filter(d => d.status === 'pending').length`);
    assert((await pendingCount()) === 4, "初始有 4 条待审草稿");

    await p.click('.chat-row[data-chat="ayesha"]');
    await p.sleep(450);
    const originalBody = await p.evaluate(`window.CTOMALL.DATA.drafts[0].body`);
    await p.click('.tone-btn[data-tone="1"]');
    await p.sleep(200);
    assert((await p.evaluate(`window.CTOMALL.DATA.drafts[0].variantIndex`)) === 1, "换口吻切到「推进」");
    assert((await p.evaluate(`window.CTOMALL.DATA.drafts[0].body.includes('48 hours')`)), "「推进」口吻真的重写了草稿");
    await p.click('.tone-btn[data-tone="0"]');
    await p.sleep(150);
    assert((await p.evaluate(`window.CTOMALL.DATA.drafts[0].body`)) === originalBody, "换回「稳妥」恢复原文");

    await p.click('.ai-card [data-action="edit-draft"]');
    await p.sleep(450);
    const edited = "Hi Ayesha, my edited reply for QA. Price is USD 7.80 per set.";
    await p.setValue("#editDraftText", edited);
    await p.click('[data-action="save-draft"]');
    await p.sleep(250);
    assert((await p.evaluate(`window.CTOMALL.DATA.drafts[0].edited`)) === true, "保存修改后标记 edited");
    assert((await pendingCount()) === 4, "修改草稿不减少待审数");
    await p.click('.ai-card-actions .btn.primary');
    await p.sleep(950);
    assert((await p.evaluate(`window.CTOMALL.DATA.drafts[0].status`)) === "sent", "批准后草稿状态 sent");
    const lastMsg = await p.evaluate(`window.CTOMALL.DATA.messages.ayesha.at(-1)`);
    assert(lastMsg.body === edited && lastMsg.ack === "delivered", "修改后的内容进入已送达消息");
    assert((await pendingCount()) === 3, "批准后待审数为 3");
    await p.click('.screen.on [data-action="back-screen"]');
    await p.sleep(500);
    assert(await p.evaluate(`document.querySelector('.hook-title').innerText.includes('3 条 AI 草稿')`), "消息页结论条同步递减");

    await p.click('.tab[data-tab="ai"]');
    await p.sleep(250);
    assert(await p.evaluate(`document.querySelector('.review-card .review-person strong').innerText === 'Peshawari Kitchen'`), "批准后下一条待审卡顶上来");
    await p.click('.review-card [data-action="reject-draft"]');
    await p.sleep(200);
    assert((await pendingCount()) === 2, "拒绝后待审数再减 1");
    assert((await p.evaluate(`window.CTOMALL.DATA.drafts.find(d=>d.id==='d-peshawari').status`)) === "rejected", "被拒绝草稿标记 rejected");

    // offline queue → manual reply queues → reconnect delivers
    await p.click('.tab[data-tab="me"]');
    await p.sleep(250);
    await p.click('.bridge-card');
    await p.sleep(450);
    await p.click('[data-action="simulate-offline"]');
    await p.sleep(200);
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(420);
    await p.click('.tab[data-tab="inbox"]');
    await p.sleep(250);
    await p.click('.chat-row[data-chat="parinay"]');
    await p.sleep(450);
    await p.setValue("#composerInput", "Manual offline reply");
    await p.click(".send-btn");
    await p.sleep(250);
    const queued = await p.evaluate(`window.CTOMALL.DATA.messages.parinay.at(-1)`);
    assert(queued.body === "Manual offline reply" && queued.ack === "queued", "离线时手动发送进入待发队列");
    assert((await p.evaluate(`window.CTOMALL.DATA.drafts.find(d=>d.id==='d-parinay').status`)) === "superseded", "手动回复后对应 AI 草稿收起");
    assert(await p.evaluate(`document.querySelector('.composer-zone .ai-card') === null`), "手动回复后草稿卡消失");
    await p.click('.screen.on [data-action="back-screen"]');
    await p.sleep(450);
    await p.click('.tab[data-tab="me"]');
    await p.sleep(250);
    await p.click('.bridge-card');
    await p.sleep(450);
    await p.click('[data-action="restore-online"]');
    await p.sleep(1200);
    assert((await p.evaluate(`window.CTOMALL.ui.offline`)) === false, "恢复连接后 ui.offline=false");
    assert((await p.evaluate(`window.CTOMALL.DATA.messages.parinay.at(-1).ack`)) === "delivered", "重连后待发消息标记 delivered");
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(400);

    // call summary acceptance
    await p.click('.tab[data-tab="calls"]');
    await p.sleep(250);
    await p.click('.call-hero');
    await p.sleep(450);
    await p.click('.sheet [data-action="accept-call-summary"]');
    await p.sleep(250);
    assert((await p.evaluate(`window.CTOMALL.DATA.calls.find(c=>c.id==='call-lucy').summaryState`)) === "done", "确认通话摘要后 call.summaryState=done");
    assert(await p.evaluate(`document.querySelectorAll('.call-hero').length === 0`), "待确认摘要卡消失");
    assert((await p.evaluate(`window.CTOMALL.DATA.runs.find(r=>r.callId==='call-lucy').state`)) === "done", "相关运行回执变为已完成");
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(400);

    // search
    await p.click('.tab[data-tab="inbox"]');
    await p.sleep(250);
    await p.click('.topbar [data-action="open-search"]');
    await p.sleep(600);
    await p.setValue("#searchInput", "样品");
    await p.sleep(200);
    assert(await p.evaluate(`document.querySelector('#searchResults').innerText.includes('Peshawari')`), "搜索命中会话和消息");
    await p.click('.screen.on [data-action="back-screen"]');
    await p.sleep(460);

    // pair by 8-digit code, including validation
    await p.evaluate("CTOMALL.openPair()");
    await p.sleep(500);
    await p.click('[data-action="pair-use-code"]');
    await p.sleep(200);
    await p.setValue("#pairPhoneInput", "123");
    await p.click('[data-action="pair-get-code"]');
    await p.sleep(200);
    assert(await p.evaluate(`document.querySelector('.pair-code-hint').innerText.includes('请输入含国家码')`), "配对手机号过短时给出校验提示");
    await p.setValue("#pairPhoneInput", "+86 133 0000 0000");
    await p.click('[data-action="pair-get-code"]');
    await p.sleep(200);
    assert((await p.evaluate(`document.querySelector('.pair-code-generated b')?.innerText`)) === "K7M4 92QX", "生成 8 位配对码");
    await p.click('[data-action="pair-code-connect"]');
    await p.sleep(1700);
    assert(await p.evaluate(`document.querySelector('.pair-ok') !== null`), "握手完成后显示配对成功");
    await p.sleep(1700);
    assert((await p.evaluate(`window.CTOMALL.ui.screens.length`)) === 0, "配对结束后自动关闭配对屏");

    // AI rules switches
    await p.evaluate("CTOMALL.openSheet('airules')");
    await p.sleep(500);
    await p.click('[data-action="toggle-ai"][data-key="faqAuto"]');
    await p.sleep(200);
    assert((await p.evaluate(`window.CTOMALL.ui.faqAuto`)) === true, "FAQ 白名单自动回复开关可切换");
    assert(await p.evaluate(`Boolean(document.querySelector('.faqbox'))`), "开启后出现白名单说明");
    await p.click('[data-action="toggle-ai"][data-key="faqAuto"]');
    await p.sleep(200);
    assert((await p.evaluate(`window.CTOMALL.ui.faqAuto`)) === false, "FAQ 自动回复可关闭");
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(400);

    // stop / restart run
    await p.click('.tab[data-tab="ai"]');
    await p.sleep(250);
    await p.click('.run-strip');
    await p.sleep(450);
    await p.click('[data-action="stop-run"]');
    await p.sleep(200);
    assert((await p.evaluate(`window.CTOMALL.DATA.activeRun.state`)) === "stopped", "当前 AI 运行可停止");
    await p.click('[data-action="retry-run"]');
    await p.sleep(200);
    assert((await p.evaluate(`window.CTOMALL.DATA.activeRun.state`)) === "running", "停止后可以重新运行");
    await p.click('.sheet-head [data-action="close-sheet"]');
    await p.sleep(350);

    // overflow + hit area at 390 and 375
    for (const [w, h] of [[390, 844], [375, 667]]) {
      await p.send("Emulation.setDeviceMetricsOverride", { width: w, height: h, deviceScaleFactor: 2, mobile: true });
      await p.sleep(250);
      const m = await p.evaluate(`(() => {
        const v = document.querySelector('.view.on');
        const bad = [...document.querySelectorAll('.view.on button, .tabbar button')].filter(el => {
          const r = el.getBoundingClientRect();
          if (!r.width || !r.height) return false;
          return r.width < 44 || r.height < 44;
        }).map(el => ({ text: (el.getAttribute('aria-label') || el.innerText || '').trim().slice(0,24), w: Math.round(el.getBoundingClientRect().width), h: Math.round(el.getBoundingClientRect().height) }));
        return { innerWidth, docW: document.documentElement.scrollWidth, bodyW: document.body.scrollWidth, viewW: v.scrollWidth, viewC: v.clientWidth, bad };
      })()`).catch((e) => ({ error: String(e) }));
      console.log(`  [${w}x${h}]`, JSON.stringify(m));
      assert(m.docW <= w && m.bodyW <= w && m.viewW <= m.viewC + 1, `${w}x${h} 无横向溢出`);
    }
    // go back to 390 for a final look
    await p.send("Emulation.setDeviceMetricsOverride", { width: 390, height: 844, deviceScaleFactor: 2, mobile: true });
    await p.sleep(200);
    await p.evaluate("CTOMALL.setTab('ai')");
    assert((await pendingCount()) === 1, "全部流程结束后只余 Decor Culture 的草稿待审");
    console.log("  functional console errors:", p.consoleErrors);
    assert(p.consoleErrors.length === 0, "功能走查无 console error");
  } finally {
    await p.close();
  }
}

fs.mkdirSync("docs", { recursive: true });
fs.writeFileSync("docs/QA.md", `# QA 记录\n\n自动走查：\`node tools/qa.mjs\`（headless Chrome，390×844 @2x，真实 DOM 点击）\n\n通过断言 ${results.length} 条：\n\n${results.map((r) => `- [x] ${r}`).join("\n")}\n`);
console.log(`\nAll ${results.length} assertions passed. QA.md written.`);
