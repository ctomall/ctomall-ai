# whatsbridge_rs (MIT 时期快照)

- 来源：https://github.com/hanzalaramz/Wupp
- 固定提交：`731dc6467c0fd0fc217ea1b05afdf4acc2855e1d`（`NOTICE.md` 记录的最后一份 MIT 版本，早于 2026-12-07 的 PolyForm Strict 变更）
- 许可：MIT（Copyright (c) 2026 Wupp Contributors）；上游 `whatsapp-rust` 亦为 MIT（见 `WHATSAPP-RUST-LICENSE.txt`）。本项目不使用 Wupp 名称或 logo。
- 使用范围：仅取 `rustbridge/` 的 JNI 动态库与 `app/.../com/wa/bridge/whatsbridge/{Whatsbridge,NativeBridgeCallback}.kt` 的 JNI facade，用于独立 Ctomall WA Web 原生客户端的真实 WhatsApp 协议桥。
- 修改：`Whatsbridge.kt` 移除 Wupp app 专用的 `okhttp`/`WuppHttpClient` 依赖，把仅 Android Companion 模式使用的 `executeNativeHttp` 改为返回 `[0,0]` 的占位；其余 JNI 声明/包装保持原样。Gradle/JNI 包名必须保留 `com.wa.bridge.whatsbridge.Whatsbridge` 以匹配 JNI 符号。
- 构建：MIT `rustbridge` 的 `whatsapp-rust` rev `d1e0791fa3722f9d1664cefc4b0d51beef104aa0`；本机 x86_64 Android 目标编译（host GNU 工具链补 `LIBRARY_PATH` 的 self-contained + MSYS crtbegin/crtend）。不把 Wupp 当前（PolyForm Strict）源码/产物加入本 APK。
- 许可证文本需随 APK 的分发一并提供；不将 Wupp 名称/logo 用于产品名、图标或营销。
