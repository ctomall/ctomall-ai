# v0.8.17-compose 追加验证矩阵（大字体 / 减弱动效 / 系统深色）

- 被测应用：`com.ctomall.ai` / **v0.8.17-compose (code 51)** · APK 33,703,136 bytes · SHA-256 `d93ca6be18c70f5133555fd057131b65ba57eeb191733de662f9825536f3e51b`
- 设备：**`emulator-5564`**，AVD `glassx-smoke`（只读 + wipe-data 启动；1080×2400 / density 420 / Android 36，与 whaleness-clean 一致）。
  - `whaleness-clean` 当时被并行任务占用，5564 首次启动同 AVD 报 `make_ext4fs_from_dir: open: Permission denied`；改用独立的 `glassx-smoke` 后正常。5558/5560/5562、5556、5554 均未参与。
- 脚本：`tools/qa-whatsapp-ios-v0817.ps1`（36 断言，版本 0.8.17/code51）；截图 770–788 各一套。
- **本轮只追加验证，未发布新版本**；latest 仍为 v0.8.17。之前 v0.8.12 矩阵为旧版本参考；本次验证 v0.8.13–v0.8.17 累积的首页、线程视觉、UI Motion、性能快路径和回顶按钮之后的大字体/减弱动效/深色兼容性。

## 结果

| 条件 | 设置 | 结果 | 截图目录 |
|---|---|---|---|
| 大字体 | `settings put system font_scale 1.3`，亮色，animator=1.0 | **36/36**，无 FATAL | `docs/a11y-eval/font13-v0817/`（20 PNG） |
| 减弱动效 | `settings put global animator_duration_scale 0`，font_scale=1.0，亮色 | **36/36**，无 FATAL | `docs/a11y-eval/anim0-v0817/`（20 PNG） |
| 系统深色 | `cmd uimode night yes`，font_scale=1.0，animator=1.0 | **36/36**，无 FATAL | `docs/a11y-eval/dark-v0817/`（20 PNG） |

每组先 `adb install -r release/CtomallAI-v0.8.17-compose.apk`，再运行 `qa-whatsapp-ios-v0817.ps1 -Serial emulator-5564 -ForwardPort 18790 -Fresh -ScreenshotDir ...`；每轮清空 App 数据并重新 seed 3 个 QA 会话，与 5554 真实账号隔离。三组运行区间约 00:39–00:51（Asia/Shanghai）。

## 本矩阵覆盖的意义

- 首页新的纯色底/AI 搜索胶囊/黑白筛选/圆角提示卡/渐变 Dock，在 **font13** 与 **dark** 下仍通过既有 36 项功能/可见文本断言。
- `animator_duration_scale=0` 下 36/36：Dock 落槽、页面转场、回顶等减弱动效路径未破坏点击/页面跳转（回顶瞬时行为已在 v0.8.17 长列表专项单独验证）。
- 深色下首页纯色底、浅色 chrome 线程顶栏/输入栏、白 Dock 与橙钮等均保持原设计；具体外观见各目录 770/774 截图。
- 回顶按钮未出现在这 36 项初始截图（列表在顶部时按钮不显示），其出现/回顶/消失/减弱动效行为见 v0.8.17 QA 专项与录屏 696。

## 限制

- 真机 GPU/TalkBack 逐句朗读仍未验；SwiftShader AVD 的矩阵只说明兼容性，不代表真机性能。
- 本轮未重跑性能基准（v0.8.16 数据仍为参考）；未修改任何代码。
