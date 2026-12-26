# 适配偏移量配置（公开）

本目录公开「凌春序提权」针对 **vivo DPD2429 / 内核 `6.6.127-android15-8-g817ec2b044e8-abogki585406832-4k`**
适配得到的两套偏移量/参数配置。仅包含偏移量、结构布局参数与符号地址配置，**不包含提权引擎 C 源码**。

## 文件
- `profile.json` —— **方案一**（CVE-2026-143466，IPV6_ADDRFORM stale pinet6 UAF）适配配置：
  内核结构偏移（`sk_buff`/`inet_sock`/`tcp6_sock`/`ipv6_pinfo`/`cred`/`sk_buff_fclones` 等）、符号地址（`_text` 基准链接地址下的 `sock_ofree`、`selinux_state`、`module_notify_list`、`kprobe_table`、`load_module`、`el0_svc`、`getuid` 等）、slab 几何参数（TCPv6 2560/12/8、kmalloc-2k 2048/16）与 tracepoint/kprobe 布局。
- `dpd2429.profile` —— **方案二**（CVE-2026-97935，命名直方图触发器 UAF）适配配置：
  `hist_trigger_data`/`hist_field`/`ftrace_event_field`/`tracing_map`/`tracing_map_array`/`tracing_map_entry`/`tracing_map_elt`/`event_trigger_data`/`ip6_sf_socklist`/`cred`/`selinux_state`/`uhid_device`/`hid_device` 等结构偏移、分配尺寸与分配调用点、内核符号地址与 vivo 模块门禁参数。

## 来源
- 两套配置均由本机 `boot.img` 解出的原始 ARM64 `Image`、`vmlinux.btf`、kallsyms 与反汇编交叉核对生成；
- 方案一符号基准链接地址 `_text = 0xffffffc080000000`，运行时按 KASLR slide 换算；
- 方案二参考 `AwesomeHyper/CVE-2026-97935`（GPL-2.0-only）格式。

## 说明
- 本目录**仅公开偏移量数据**；提权核心实现源码（C/Rust）与已编译引擎二进制未包含在本公开仓库；
- 签名密钥文件与密钥密码不包含在本公开仓库（防篡改校验逻辑已随界面源码公开，见 `partial-src/`）。
