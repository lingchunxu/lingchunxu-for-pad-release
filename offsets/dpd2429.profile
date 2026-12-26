# SPDX-License-Identifier: GPL-2.0-only
# Copyright (C) 2026 CVE-2026-97935 research contributors
#
# CVE-2026-97935 runtime profile
# Target: vivo PD2618, Android 17, build PD2618C_A_17.0.11.7.W10
# Format: key=value, one per line. '#' starts a comment line.
# Integers accept decimal or 0x-prefixed hexadecimal.

profile.name=dpd2429_g817ec2b
profile.kernel_release=6.6.127-android15-8-g817ec2b044e8-abogki585406832-4k
profile.build=DPD2429-OS17-g817ec2b044e8
process.writer_name=v97935w

# ---- filesystem paths ----
path.trace_root=/sys/kernel/tracing
path.ksyms_raw=/data/local/tmp/5pro/ksyms.txt
path.ksyms_live=/data/local/tmp/ksyms_live.txt
path.kptr_dummy=/data/local/tmp/kptr_dummy
path.endgame_result=/data/local/tmp/endgame_result.txt
path.uhid=/dev/uhid
path.selinux_enforce=/sys/fs/selinux/enforce
path.self_status=/proc/self/status
path.modules=/proc/modules
path.kallsyms=/proc/kallsyms
path.kptr_restrict=/proc/sys/kernel/kptr_restrict
path.hooks_defend_data=/sys/module/hooks_defend/sections/.data

# ---- manager package / FinaSU late-load ----
manager.package=com.sukisu.nova
manager.override_env=UAR_MANAGER
manager.pm_path_fmt=pm path %s 2>/dev/null | head -1
manager.libdir_suffix=lib/arm64
manager.ksud_name=libksud.so
manager.shared_lib_suffix=.so
manager.marker_string=uapi
manager.min_size=1048576

# ---- loaded module marker ----
module.name=kernelsu
module.live_marker=Live

# ---- kernel symbols (link-time addresses / names) ----
symbol.hid_alloc_site=0xffffffc080c2c5c0
symbol.named_triggers=0xffffffc0821f8f40
symbol.selinux_state=0xffffffc08239a170
symbol.module_notify_list=0xffffffc0821ec4a8
symbol.capable=capable
symbol.module_sect_read=module_sect_read

# ---- vivo module-load gate targets ----
gate.phle_kobj_delta=3424
gate.module_notify_head_off=64
gate.skip_vivo_gates=0

# ---- kmem trace oracle filters ----
trace.cred_req_off=0x18
leak.uhid_device_req=0x2430
leak.hid_device_req=0x1f00
leak.cred_site_low21=0xe5770
leak.cred_req_min=0x80
leak.cred_req_max=0x100
leak.kernel_ptr_min=0xffffff8000000000
leak.slide_align=0x200000
leak.slide_max=0x10000000000

# ---- credentials ----
cap.full=0x1ffffffffff
status.cap_eff_field=CapEff:
status.cap_bnd_field=CapBnd:

# ---- tracefs event and trigger configuration ----
trace.event_path=events/kmem/rss_stat
trace.kmem_events=kmem:kmem_cache_alloc,kmem:kmalloc,kmem:kmem_cache_free,kmem:kfree
trace.buffer_size_kb=8192
trace.kbuf_max=33554432
trace.max_cpus=16
trigger.attrs_name=name=h97935
trigger.key_field=common_pid
trigger.value_field=common_timestamp
trigger.clock=bogus
trigger.b_filter_fmt=common_pid == %d && member == 1

# ---- fake hist field strings ----
fake.field_name=common_pid
fake.field_type=int

# ---- UHID device ----
uhid.name=v97935
uhid.phys=v97935/input0
uhid.bus=3
uhid.vendor=0x1234
uhid.product=0x5678
uhid.version=0x0100
uhid.input2_size=1
uhid.report_desc=05 01 09 02 a1 01 09 01 a1 00 05 09 19 01 29 03 15 00 25 01 95 03 75 01 81 02 95 01 75 05 81 01 05 01 09 30 09 31 15 81 25 7f 75 08 95 02 81 06 c0 c0

# ---- IPv6 MCAST_MSFILTER reclaim ----
mcast.ifname=lo
mcast.group=ff02::1234
mcast.numsrc=6
mcast.fmode=1
mcast.fill=0x20
mcast.pad=0x0807060504030201

# ---- uhid_device layout ----
layout.uhid.input_buf=0x50

# ---- fake hist_trigger_data object layout (H) ----
layout.h.offset=0x100
layout.h.size=0x7e8
layout.h.f0=0x1e0
layout.h.f1=0x2a0
layout.h.t=0x360
layout.h.name_string=0x3a0
layout.h.cpid_string=0x3b0
layout.h.int_string=0x3c0
layout.h.map=0x400
layout.h.array=0x4d0
layout.h.pages=0x500
layout.h.entry=0x510
layout.h.keyval=0x520
layout.h.elt=0x540
layout.h.elt_data=0x580
layout.h.attrs=0x600
layout.h.elt_vars=0x620
layout.h.elt_var_set=0x640
layout.h.initial_target=0x700

# ---- struct hist_trigger_data offsets ----
layout.htd.fields0=0x000
layout.htd.fields1=0x008
layout.htd.n_vals=0x0b0
layout.htd.n_keys=0x0b4
layout.htd.n_fields=0x0b8
layout.htd.key_size=0x0c4
layout.htd.n_sort_keys=0x0d8
layout.htd.attrs=0x0e8
layout.htd.map=0x0f0
layout.htd.n_var_refs=0x180
layout.htd.n_actions=0x1c8
layout.htd.n_field_vars=0x3d0
layout.htd.n_field_var_str=0x3d4
layout.htd.n_field_var_hists=0x5d8
layout.htd.n_save_vars=0x7e0

# ---- struct hist_field offsets ----
layout.hf.field=0x00
layout.hf.flags=0x08
layout.hf.fn_num=0x38
layout.hf.size=0x40
layout.hf.offset=0x44
layout.hf.is_signed=0x48
layout.hf.var_name=0x50
layout.hf.constant=0x98

# ---- struct ftrace_event_field offsets ----
layout.fef.name=0x10
layout.fef.type=0x18
layout.fef.filter_type=0x20
layout.fef.offset=0x24
layout.fef.size=0x28
layout.fef.is_signed=0x2c

# ---- struct tracing_map offsets ----
layout.tm.key_size=0x00
layout.tm.map_bits=0x04
layout.tm.map_size=0x08
layout.tm.max_elts=0x0c
layout.tm.map=0x20
layout.tmf.sum=0x08

# ---- struct tracing_map_array offsets ----
layout.tma.n_pages=0x10
layout.tma.pages=0x18

# ---- struct tracing_map_entry offsets ----
layout.tme.key=0x00
layout.tme.val=0x08

# ---- struct tracing_map_elt offsets ----
layout.elt.map=0x00
layout.elt.fields=0x08
layout.elt.vars=0x10
layout.elt.var_set=0x18
layout.elt.key=0x20
layout.elt.private_data=0x28

# ---- struct event_trigger_data offsets ----
layout.etd.private_data=0x30
layout.etd.name=0x50
layout.etd.named_list_next=0x58
layout.etd.named_list_prev=0x60
layout.etd.named_data=0x68
layout.etd.padding=0x70

# ---- struct ip6_sf_socklist offsets ----
layout.ip6sf.sl_addr=0x18

# ---- struct cred offsets ----
layout.cred.uid=0x08
layout.cred.suid=0x10
layout.cred.euid=0x18
layout.cred.fsuid=0x20
layout.cred.securebits=0x28
layout.cred.cap_prm=0x38
layout.cred.cap_eff=0x40
layout.cred.cap_bset=0x48

# ---- fake hist field/map values ----
value.htd.n_vals=1
value.htd.n_keys=1
value.htd.n_fields=2
value.htd.key_size=8
value.htd.n_sort_keys=1
value.hf.hitcount_flags=1
value.hf.key_flags=2
value.hf.fn_const=3
value.hf.size=8
value.hf.key_is_signed=1
value.hf.hitcount_is_signed=0
value.fef.filter_type=0
value.fef.offset=0x4
value.fef.size=4
value.fef.is_signed=1
value.tm.key_size=8
value.tm.map_bits=0
value.tm.map_size=1
value.tm.max_elts=1
value.tma.n_pages=1
value.h_key=0x4142434445464748

# ---- timing / reliability tuning ----
tuning.spray_count=128
tuning.mcast_min_sockets=32
tuning.arm_kick_bytes=4194304
tuning.arm_sleep_us=150000
tuning.leak_sleep_us=20000
tuning.read_max_bytes=33554432
tuning.kread_sleep_us=3000
tuning.gate_sleep_us=12000
tuning.kread_retries=4
tuning.gate_retries=8
tuning.writer_region_size=1048576
tuning.writer_prefault_pages=16
tuning.ksyms_min_symbols=100000
tuning.ksud_poll_count=200
tuning.ksud_poll_interval_us=100000
tuning.ksud_live_poll_count=30

# ---- DPD2429 6.6.127 vivo gates / cred shape / endgame extras ----
symbol.kprobe_table=0xffffffc08237ec80
symbol.load_module=0xffffffc08017d538
symbol.tp_ogki_modsign=0xffffffc08230a5f0
gate.kprobe_pre_handler_off=0x40
gate.tracepoint_funcs_off=0x48
gate.kprobe_hash_bits=6
gate.clear_module_probes=1
cred.uid_target=0x0
layout.cred.cap_inh=0x30
layout.cred.cap_amb=0x50
endgame.kmi=android15-6.6
symbol.tp_sys_exit=0xffffffc0822f3760
symbol.probestub_sys_exit=0xffffffc08001a8b8
symbol.tp_commit_creds=0xffffffc08230d6b0
symbol.ksys_text_start=0xffffffc080000000
symbol.ksys_text_end=0xffffffc0810b0000
