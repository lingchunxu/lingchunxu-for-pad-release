# 凌春序提权 (lingchunxu)

基于 CVE-2026-143466（方案一）与 CVE-2026-97935（方案二，可选）的 vivo 平板本机提权工具，运行后加载 KernelSU 模块。

> 本仓库提供**官方发布包**与**脱敏部分源码（不含秘钥与内核偏移量）**。  
> **仓库保留所有历史构建版本**：各版本安装包均保留在 [Releases](https://github.com/lingchunxu/lingchunxu-for-pad-release/releases) 列表中，可随时下载旧版。

## 当前最新版本：**凌春序提权 v1.1.2**（包名 `com.lingchunxu`）
- 适用设备：**vivo DPD2429**
- 内核必须精确匹配：`6.6.127-android15-8-g817ec2b044e8-abogki585406832-4k`（内核不符时 App 拒绝运行）
- 双提权方案：设置页可选 方案一（CVE-2026-143466，默认）或 方案二（CVE-2026-97935 命名直方图触发器 UAF）。每次提权自动清理 `/data/local/tmp` 其它工具残留（保留 Shizuku/ADB）。

## 部分源码目录（脱敏）
- 见 [`partial-src/`](partial-src/README-PARTIAL.md)：UI 布局、侧边栏方案选择、内核适配门禁与免责声明弹窗等界面源码（不含私有签名参数、内核偏移与提权核心）。

## 下载
- 最新版 `v1.1.2`： https://github.com/lingchunxu/lingchunxu-for-pad-release/releases/tag/v1.1.2
- 历史构建版本列表： https://github.com/lingchunxu/lingchunxu-for-pad-release/releases

## 使用步骤
1. 运行 Shizuku 或 Stellar（如我的 [Stellar](https://github.com/lingchunxu/Stellar) 分支）并授权本应用；安装 SukiSU Nova 管理器查看 Root。
2. **重启设备**回到干净状态，开机静置约 1 分钟。
3. 打开 App，看满 6 秒免责声明后确认进入 → 需要方案二时先在设置页选择方案二 → 点「一键歌姬」。
4. 自动进入日志页，出现 `LATE_LOAD_END live=1` 后手动打开管理器。临时 Root 重启失效，驻留进程勿强杀。
