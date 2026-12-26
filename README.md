# 凌春序提权 (lingchunxu)

基于 CVE-2026-143466（方案一）与 CVE-2026-97935（方案二，可选）的 vivo 平板本机提权工具，运行后加载 KernelSU 模块。

> **公开仓库范围**：官方发布 APK（保留全部历史构建版本）、脱敏界面源码（**保留公开的防篡改校验实现**）、以及**适配偏移量配置**。  
> **不公开**：签名密钥文件/密码、提权核心 C/Rust 引擎源码与已编译引擎二进制。  
> 安装包带内置签名校验，第三方修改后重签名的版本无法运行提权。

## 当前最新版本：**凌春序提权 v1.1.2**（包名 `com.lingchunxu`）
- 适用设备：**vivo DPD2429**
- 内核必须精确匹配：`6.6.127-android15-8-g817ec2b044e8-abogki585406832-4k`（内核不符时 App 拒绝运行）
- 双提权方案：设置页可选 方案一（CVE-2026-143466，默认）或 方案二（CVE-2026-97935 命名直方图触发器 UAF）。每次提权自动清理 `/data/local/tmp` 其它工具残留（保留 Shizuku/ADB）。
- 仓库保留全部历史构建版本：各版本安装包均在 Releases 列表与 `apk/` 目录中保留，可随时下载旧版。

## 目录
- `partial-src/` —— 界面与交互源码（四栏侧边栏、壁纸半透明玻璃 UI、日志页、内核门禁、免责声明弹窗、**防篡改签名校验逻辑**：证书指纹校验 + `LCX_TOKEN` 生成）。不含内核偏移量与提权引擎。
- `offsets/` —— **适配偏移量配置**：`profile.json`（方案一 CVE-2026-143466）与 `dpd2429.profile`（方案二 CVE-2026-97935），含结构偏移、slab 几何、符号地址与门禁参数。详见 `offsets/README.md`。
- 历史构建版本：`apk/history/` 或 Releases 列表。

## 下载
- 最新版 `v1.1.2`： https://github.com/lingchunxu/lingchunxu-for-pad-release/releases/tag/v1.1.2
- 全部历史构建版本： https://github.com/lingchunxu/lingchunxu-for-pad-release/releases

## 使用步骤
1. 运行 Shizuku 或 Stellar（如我的 [Stellar](https://github.com/lingchunxu/Stellar) 分支）并授权本应用；安装 SukiSU Nova 管理器查看 Root。
2. **重启设备**回到干净状态，开机静置约 1 分钟。
3. 打开 App，看满 6 秒免责声明后确认进入 → 需要方案二时先在设置页选择方案二 → 点「一键歌姬」。
4. 自动进入日志页，出现 `LATE_LOAD_END live=1` 后手动打开管理器。临时 Root 重启失效，驻留进程勿强杀。
