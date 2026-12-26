# 部分源码说明（公开预览）

本目录包含「凌春序提权 v1.1.3」的**界面与交互源码**（脱敏公开预览），并**保留公开防篡改校验实现**。

## 包含内容
- `app/src/com/cve143466/app/MainActivity.java`：四栏侧边栏 UI、内置壁纸半透明玻璃界面、日志页固定日志框与自由滑动、内核适配门禁、设置页方案选择（方案一 CVE-2026-143466 / 方案二 CVE-2026-97935）、6 秒免责声明弹窗（仅首次安装确认后弹出一次，持久化 `disclaimer_accepted`），以及**防篡改签名校验实现**（`LCX_CERT_HEX` 证书 SHA-256 校验、`lcxSelfCertHex`/`lcxSha256Hex`/`lcxAuthEnv` 生成 `LCX_TOKEN`）。
- `app/src/com/cve143466/app/CouiShapeDrawable.java`：圆角超椭圆自绘背景 Drawable。
- `app/AndroidManifest.xml`、`app/res/values*/`：包名、主题与基础资源定义。

## 按脱敏要求**不包含**的内容
1. **签名密钥**：签名密钥库文件及其密码/别名（防篡改校验逻辑本身已公开，但签名私钥不在公开仓库）。
2. **提权核心引擎**：C/Rust 提权核心源码与已编译引擎二进制。
3. **内核符号清单**：完整内核符号表文件。

## 适配偏移量
两套方案的偏移量配置单独公开在仓库根目录 `offsets/`：`profile.json`（方案一）与 `dpd2429.profile`（方案二），详见 `offsets/README.md`。

因此本目录源码**无法直接编译出可执行提权的版本**；完整可运行版本请从 Releases 下载官方签名 APK。
