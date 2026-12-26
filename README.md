# 凌春序提权 (lingchunxu)

基于 CVE-2026-143466（方案一）与 CVE-2026-97935（方案二，可选）的 vivo 平板本机提权工具，运行后加载 KernelSU 模块。

> **公开仓库范围**：官方发布 APK（保留全部历史构建版本）、脱敏界面源码（**保留公开的防篡改校验实现**）、以及**适配偏移量配置**。  
> **不公开**：签名密钥文件/密码、提权核心 C/Rust 引擎源码与已编译引擎二进制。

## 当前最新版本：**凌春序提权 v1.1.5**（包名 `com.lingchunxu`）
- 适用设备：**vivo DPD2429**
- 内核必须精确匹配：`6.6.127-android15-8-g817ec2b044e8-abogki585406832-4k`（内核不符时 App 拒绝运行）
- 双提权方案：设置页可选 方案一（CVE-2026-143466，默认）或 方案二（CVE-2026-97935 命名直方图触发器 UAF）。
- **v1.1.5 方案二管理器卡死修复**：
  - 根因（内核/ANR 现场定位）：vivo 反 root 模块 `vr.ko` 在 `sys_exit` tracepoint 里对刚被 KernelSU 授予 `uid=0` 的管理器 `ksud` 进程调用 `do_exit` 强杀，触发 `scheduling while atomic`、GPU 缓冲区异常滞留与看门狗卡死；同时旧 `ksud` 凭据缺 `CAP_SYS_PTRACE` 导致 late-load 切 init mount ns 失败提前退出；内置 Zygisk 还会对运行中 Zygote 做 ptrace 注入。
  - 修复：在改 root 凭据前用 64 位原子写把 `vr` 挂在 tracepoint 上的模块回调换成内核 `probestub` 空桩（不改 tracepoint 数组指针）；改用真实 `uid=0` 与完整 `cap_last_cap` 能力集；`late-load` 前后关闭内置 Zygisk 避免运行时注入 Zygote；方案一端局脚本消除循环外部 fork。
- 两方案均带提权用时显示；免责声明仅首次安装确认后弹出一次。
- 仓库保留全部历史构建版本：`v1.0.1` ~ `v1.1.4` 等旧版均可在 Releases 列表继续下载。

## 目录
- `partial-src/` —— 界面与交互源码（含**防篡改签名校验逻辑**与用时显示）。
- `offsets/` —— **适配偏移量配置**：`profile.json`（方案一）与 `dpd2429.profile`（方案二，含本版新增 tracepoint 符号与 cred 目标配置）。

## 下载
- 最新版 `v1.1.5`： https://github.com/lingchunxu/lingchunxu-for-pad-release/releases/tag/v1.1.5
- 全部历史构建版本： https://github.com/lingchunxu/lingchunxu-for-pad-release/releases

## 使用步骤
1. 运行 Shizuku 或 Stellar（如我的 [Stellar](https://github.com/lingchunxu/Stellar) 分支）并授权本应用；安装 SukiSU Nova 管理器。
2. **重启设备**回到干净状态，开机静置约 1 分钟。
3. 首次安装打开 App 确认一次免责声明（之后不再弹）→ 需要方案二时在设置页选择方案二 → 点「一键歌姬」。
4. 日志页显示加载完成和用时统计后再手动打开 SukiSU 管理器。临时 Root 重启失效，驻留进程勿强杀。
