package com.cve143466.app;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

import rikka.shizuku.Shizuku;

/** 143466 提权 — COUI-Kit 设计语言 + OriginOS 页面布局。 */
public final class MainActivity extends Activity {
    private static final int REQ_SHIZUKU = 0x143466;
    private static final String REMOTE_DIR = "/data/local/tmp/5pro";
    private static final String REMOTE_EXPLOIT = REMOTE_DIR + "/cve143466";
    private static final String REMOTE_PROFILE = REMOTE_DIR + "/profile.json";
    private static final String REMOTE_KSUD = REMOTE_DIR + "/ksud";
    private static final String REMOTE_C97935 = REMOTE_DIR + "/cve97935";
    private static final String REMOTE_C97935_PROF = REMOTE_DIR + "/dpd2429.profile";
    private static final String REMOTE_KSYMS = REMOTE_DIR + "/ksyms.txt";
    private static final String REMOTE_LOG = REMOTE_DIR + "/install.log";

    private boolean dark;
    private int cBg, cCard, cField, cOutline, cText, cText2, cAccent, cOnAccent;
    private int cLogBg, cLogText, cGreen, cRed, cGray;
    private int cSideBg, cNavSel;

    private TextView statusText;
    private TextView logText;
    private TextView shizukuChip;
    private TextView selinuxChip;
    private TextView runButton;
    private TextView kernelValue;
    private View statusDot;
    private volatile boolean stellarInstalled = false;
    private boolean wideMode = false;
    private View[] pageViews = new View[4];
    private LinearLayout sideBar;
    private LinearLayout[] navItems = new LinearLayout[4];
    private NavIconView[] navIcons = new NavIconView[4];
    private TextView[] navLabels = new TextView[4];
    private int currentPage = 0;
    private TextView kernelFitValue, infoModelValue, infoSystemValue;
    private String infoModel = "vivo DPD2429";
    private String infoOs = "Android " + android.os.Build.VERSION.RELEASE;
    private boolean autoProfileMode = true;
    private int exploitScheme = 1;
    private TextView infoSchemeValue;
    private long exploitStartMs;
    private boolean elapsedRecorded;
    private String lastElapsedText = "—";
    private TextView infoTimeValue;
    private String selectedMgrPkg = "com.sukisu.nova";
    private String selectedMgrName = "SukiSU Nova";
    private boolean logAutoScrollEnabled = true;
    private boolean logUserScrolled = false;
    private ScrollView logScrollView;
    private static android.graphics.Bitmap sWallBmp;
    private String statusLabel = "等待运行";
    private int statusTone = 0;
    private final StringBuilder logBuffer = new StringBuilder();
    private volatile boolean exploitFinished = false;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile boolean pendingStart = false;
    private volatile boolean finished = false;
    private android.app.Dialog disclaimerDialog;
    private volatile boolean disclaimerReady = false;
    private volatile long disclaimerUnlockAt = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        pickColors();
        setupWindow();
        int initPage = getIntent().getIntExtra("lcx_page", -1);
        if (initPage >= 0 && initPage <= 3) currentPage = initPage;
        try { exploitScheme = getSharedPreferences("lcx_prefs", 0).getInt("exploit_scheme", 1); } catch (Throwable ignored) {}
        if (exploitScheme != 2) exploitScheme = 1;
        buildUi();
        showDisclaimerDialog();
        initShizuku();
        refreshState();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        boolean newDark = (newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        dark = newDark;
        pickColors();
        setupWindow();
        buildUi();
        setStatus(statusLabel, statusColorForTone());
        updateShizukuChip();
    }

    private void pickColors() {
        if (dark) {
            /* 深色玻璃半透明 */
            cBg = Color.TRANSPARENT;
            cCard = 0xAD1A1E2A;
            cField = 0x33FFFFFF;
            cOutline = 0x2AFFFFFF;
            cText = 0xF0FFFFFF;
            cText2 = 0xC0C8D0E0;
            cAccent = 0xFF38A1FF;
            cOnAccent = 0xFFFFFFFF;
            cLogBg = 0xB8141822;
            cLogText = 0xECF2F6FF;
            cGreen = 0xFF32D145;
            cRed = 0xFFFF5B4D;
            cGray = 0xA0B4C0D0;
            cSideBg = 0x99171B26;
            cNavSel = 0x4D1A8CFF;
        } else {
            /* 浅色玻璃半透明（全局透明，壁纸透过卡片与侧栏可见） */
            cBg = Color.TRANSPARENT;
            cCard = 0xB8FFFFFF;
            cField = 0x1F000000;
            cOutline = 0x2AFFFFFF;
            cText = 0xF2000000;
            cText2 = 0xBF1A2230;
            cAccent = 0xFF0080FF;
            cOnAccent = 0xFFFFFFFF;
            cLogBg = 0xCCF5F7FC;
            cLogText = 0xF0121824;
            cGreen = 0xFF009A1A;
            cRed = 0xFFE02B20;
            cGray = 0x7A4A5568;
            cSideBg = 0x8CF5F8FF;
            cNavSel = 0xE0FFFFFF;
        }
    }

    private void setupWindow() {
        Window w = getWindow();
        w.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                | android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        android.view.WindowManager.LayoutParams lp = w.getAttributes();
        lp.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams
                .LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        w.setAttributes(lp);
        View decor = w.getDecorView();
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        /* 壁纸顶部偏深（蓝紫色）：使用浅色状态栏图标，时间/电池清晰显示 */
        decor.setSystemUiVisibility(flags);
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    private TextView tv(String text, float sp, int color, boolean medium) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        v.setTextColor(color);
        v.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif",
                medium ? Typeface.BOLD : Typeface.NORMAL));
        v.setIncludeFontPadding(true);
        return v;
    }

    private View space(int hDp) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.round(dp(hDp))));
        return v;
    }

    private GradientDrawable oval(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        return d;
    }

    private LinearLayout card(int fill, int stroke) {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setBackground(new CouiShapeDrawable(fill, dp(26), stroke, dp(1)));
        return v;
    }

    private TextView pill(String text, int fill, int textColor, float heightDp, float sp) {
        TextView v = tv(text, sp, textColor, true);
        v.setGravity(Gravity.CENTER);
        v.setClickable(true);
        v.setFocusable(true);
        float radius = dp(heightDp / 2f);
        CouiShapeDrawable content = new CouiShapeDrawable(fill, radius);
        CouiShapeDrawable mask = new CouiShapeDrawable(0xFFFFFFFF, radius);
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), content, mask));
        v.setMinHeight(Math.round(dp(heightDp)));
        v.setPadding(Math.round(dp(16)), 0, Math.round(dp(16)), 0);
        return v;
    }

    private TextView chip(String text) {
        TextView v = tv(text, 12, cText2, false);
        v.setPadding(Math.round(dp(10)), Math.round(dp(5)),
                Math.round(dp(10)), Math.round(dp(5)));
        v.setBackground(new CouiShapeDrawable(cField, dp(14)));
        return v;
    }

    private TextView addInfo(LinearLayout parent, String key, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, Math.round(dp(4)), 0, Math.round(dp(4)));
        TextView k = tv(key, 12, cText2, false);
        k.setWidth(Math.round(dp(48)));
        TextView v = tv(value, 13, cText, false);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(k);
        row.addView(v, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        parent.addView(row);
        return v;
    }

    private void addParam(LinearLayout parent, String key, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Math.round(dp(48)));
        row.setPadding(Math.round(dp(16)), 0, Math.round(dp(16)), 0);
        TextView k = tv(key, 15, cText, false);
        TextView v = tv(value, 14, cText2, false);
        row.addView(k, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(v);
        parent.addView(row);
    }

    private void addDivider(LinearLayout parent) {
        View d = new View(this);
        d.setBackgroundColor(cOutline);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(dp(0.5f))));
        lp.leftMargin = Math.round(dp(16));
        lp.rightMargin = Math.round(dp(16));
        parent.addView(d, lp);
    }

    private boolean isWide() {
        return false;
    }

    private void rebuildUiKeepState() {
        pickColors();
        setupWindow();
        buildUi();
        setStatus(statusLabel, statusColorForTone());
        if (shizukuChip != null) updateShizukuChip();
        refreshRunButtonVisual();
        showPage(currentPage);
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.TRANSPARENT);

        /* 全屏内置壁纸（图一），铺满状态栏与导航栏区域 */
        android.widget.ImageView wall = new android.widget.ImageView(this);
        wall.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        if (sWallBmp == null) {
            int wrid = getResources().getIdentifier("bg_wallpaper", "drawable", getPackageName());
            if (wrid != 0) {
                android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
                opts.inJustDecodeBounds = false;
                opts.inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888;
                sWallBmp = android.graphics.BitmapFactory.decodeResource(getResources(), wrid, opts);
            }
        }
        if (sWallBmp != null) wall.setImageBitmap(sWallBmp);
        root.addView(wall, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.HORIZONTAL);
        sideBar = buildSideBar();
        shell.addView(sideBar, new LinearLayout.LayoutParams(
                Math.round(dp(200)), ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout pageHost = new FrameLayout(this);
        LinearLayout homeCol = new LinearLayout(this);
        homeCol.setOrientation(LinearLayout.VERTICAL);
        buildHomeColumn(homeCol);

        ScrollView homeScroll = new ScrollView(this);
        homeScroll.setVerticalScrollBarEnabled(false);
        homeScroll.addView(homeCol, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        pageViews[0] = homeScroll;

        pageViews[1] = buildLogsPage();
        pageViews[2] = buildCfgPage();
        pageViews[3] = buildSettingsPage();

        for (int i = 0; i < 4; i++) {
            pageHost.addView(pageViews[i], new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        shell.addView(pageHost, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        root.addView(shell, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        /* 底部居中标语：无背景框的轻量水印文字直接融入壁纸，不改变全高侧边栏 */
        final LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER);
        bottomBar.setBackgroundColor(Color.TRANSPARENT);
        TextView forbidLabel = tv("禁止倒卖以及二改", 12, 0xB01E2633, true);
        forbidLabel.setGravity(Gravity.CENTER);
        forbidLabel.setLetterSpacing(0.06f);
        forbidLabel.setBackgroundColor(Color.TRANSPARENT);
        forbidLabel.setShadowLayer(Math.round(dp(2)), 0, 0, 0x33FFFFFF);
        bottomBar.addView(forbidLabel);
        FrameLayout.LayoutParams bbLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bbLp.gravity = Gravity.BOTTOM;
        root.addView(bottomBar, bbLp);

        final View innerHome = homeCol;
        setContentView(root);
        showPage(currentPage);
        refreshRunButtonVisual();

        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int top = insets.getInsets(WindowInsets.Type.statusBars()).top;
                int bottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                int pad = Math.round(dp(16));
                bottomBar.setPadding(0, 0, 0, bottom + Math.round(dp(2)));
                innerHome.setPadding(pad + Math.round(dp(4)), top + Math.round(dp(14)),
                        pad, bottom + Math.round(dp(18)));
                sideBar.setPadding(0, top + Math.round(dp(12)), 0, bottom + Math.round(dp(12)));
                for (int i = 1; i < 4; i++) {
                    if (pageViews[i] != null) {
                        View inner = pageViews[i] instanceof ScrollView
                                ? ((ScrollView) pageViews[i]).getChildAt(0) : pageViews[i];
                        if (inner instanceof LinearLayout) {
                            ((LinearLayout) inner).setPadding(pad + Math.round(dp(4)),
                                    top + Math.round(dp(14)), pad, bottom + Math.round(dp(18)));
                        }
                    }
                }
                return insets;
            }
        });
    }

    private TextView addHomeRow(LinearLayout parent, String key, String value, int color) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, Math.round(dp(5)), 0, Math.round(dp(5)));
        TextView k = tv(key, 13, cText2, false);
        k.setWidth(Math.round(dp(76)));
        TextView v = tv(value, 13.5f, color, false);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(k);
        row.addView(v, vLp);
        parent.addView(row);
        return v;
    }

    /* 第一栏「主页」：本机基本信息 + 内核适配状态 + 唯一的「一键歌姬」按钮 */
    private void buildHomeColumn(LinearLayout col) {
        TextView title = tv("凌春序提权", 34, 0xFFFFFFFF, true);
        title.setShadowLayer(Math.round(dp(5)), 0, Math.round(dp(1)), 0x99000000);
        title.setLetterSpacing(-0.02f);
        col.addView(title);
        TextView sub = tv("凌春序  ·  lingchunxu", 14, 0xE6F0F4FF, false);
        sub.setShadowLayer(Math.round(dp(4)), 0, Math.round(dp(1)), 0x99000000);
        sub.setPadding(0, Math.round(dp(4)), 0, Math.round(dp(16)));
        col.addView(sub);

        LinearLayout hero = card(cCard, cOutline);
        hero.setPadding(Math.round(dp(18)), Math.round(dp(18)),
                Math.round(dp(18)), Math.round(dp(18)));
        LinearLayout statusRow = new LinearLayout(this);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);
        statusDot = new View(this);
        statusDot.setBackground(oval(statusColorForTone()));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(
                Math.round(dp(10)), Math.round(dp(10)));
        dotLp.rightMargin = Math.round(dp(8));
        statusRow.addView(statusDot, dotLp);
        statusText = tv(statusLabel, 16, cText, true);
        statusRow.addView(statusText);
        hero.addView(statusRow);
        hero.addView(space(8));

        infoModelValue = addHomeRow(hero, "设备型号", infoModel, cText);
        infoSystemValue = addHomeRow(hero, "系统版本", infoOs, cText);
        kernelValue = addHomeRow(hero, "内核版本", kernelRelease(), kernelSupported(kernelRelease()) ? cGreen : cRed);
        addHomeRow(hero, "架构 / KMI", "arm64-v8a · android15-6.6 · 4K", cText);
        boolean fit = kernelSupported(kernelRelease());
        kernelFitValue = addHomeRow(hero, "内核适配",
                fit ? "已适配当前内核" : "未适配当前内核（禁止运行）", fit ? cGreen : cRed);
        kernelFitValue.setTypeface(Typeface.DEFAULT_BOLD);
        infoSchemeValue = addHomeRow(hero, "提权方案", exploitScheme == 2 ? "方案二（CVE-2026-97935）" : "方案一（CVE-2026-143466）", cText);
        infoTimeValue = addHomeRow(hero, "提权用时", lastElapsedText, cText);

        hero.addView(space(10));
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        shizukuChip = chip(stellarInstalled ? "Stellar" : "Shizuku");
        selinuxChip = chip("SELinux");
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipLp.rightMargin = Math.round(dp(8));
        chips.addView(shizukuChip, chipLp);
        chips.addView(selinuxChip);
        hero.addView(chips);
        col.addView(hero);

        runButton = pill("一键歌姬", cAccent, cOnAccent, 58, 18);
        LinearLayout.LayoutParams runLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.round(dp(58)));
        runLp.topMargin = Math.round(dp(20));
        runButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onRunClicked();
            }
        });
        col.addView(runButton, runLp);
        /* 主页不放其他按钮、参数列表与底部小字；状态在切回主页/授权变化时自动刷新 */
    }

    /* 第二栏「日志」：固定的日志框 + 可自由滑动 + 完整日志不截断 */
    private View buildLogsPage() {
        FrameLayout wrap = new FrameLayout(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Math.round(dp(20)), Math.round(dp(24)), Math.round(dp(20)), Math.round(dp(24)));
        wrap.addView(col, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView logTitleV = tv("运行日志", 30, 0xFFFFFFFF, true);
        logTitleV.setLetterSpacing(-0.02f);
        logTitleV.setShadowLayer(Math.round(dp(5)), 0, Math.round(dp(1)), 0x99000000);
        col.addView(logTitleV);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView exp = pill("导出日志", cCard, cText, 40, 13);
        TextView copy = pill("复制日志", cCard, cText, 40, 13);
        TextView clr = pill("清空日志", cCard, cText, 40, 13);
        TextView bot = pill("回到底部", cCard, cText, 40, 13);
        exp.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { exportLog(); }
        });
        copy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { copyLog(); }
        });
        clr.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                synchronized (logBuffer) { logBuffer.setLength(0); }
                logText.setText("等待开始…");
            }
        });
        bot.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                logUserScrolled = false;
                if (logScrollView != null) logScrollView.fullScroll(View.FOCUS_DOWN);
            }
        });
        int[][] dummy = null;
        LinearLayout.LayoutParams[] blps = new LinearLayout.LayoutParams[4];
        TextView[] bts = {exp, copy, clr, bot};
        for (int i = 0; i < 4; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Math.round(dp(40)), 1f);
            if (i < 3) lp.rightMargin = Math.round(dp(8));
            row.addView(bts[i], lp);
        }
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = Math.round(dp(12));
        col.addView(row, rowLp);

        /* 固定高度日志框（weight=1 占满剩余屏幕高度，不随日志行数无限增高） */
        LinearLayout logCard = card(cCard, cOutline);
        logCard.setPadding(Math.round(dp(8)), Math.round(dp(8)),
                Math.round(dp(8)), Math.round(dp(8)));
        logScrollView = new ScrollView(this);
        logScrollView.setFillViewport(true);
        logScrollView.setVerticalScrollBarEnabled(true);
        logScrollView.setScrollbarFadingEnabled(false);
        logScrollView.setBackground(new CouiShapeDrawable(cLogBg, dp(16)));
        logText = new TextView(this);
        logText.setTypeface(Typeface.MONOSPACE);
        logText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        logText.setTextColor(cLogText);
        logText.setLineSpacing(dp(2), 1f);
        logText.setTextIsSelectable(true);
        logText.setPadding(Math.round(dp(12)), Math.round(dp(12)),
                Math.round(dp(12)), Math.round(dp(12)));
        synchronized (logBuffer) {
            logText.setText(logBuffer.length() > 0 ? logBuffer.toString() : "等待开始…");
        }
        logScrollView.addView(logText, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        logScrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                View ch = logScrollView.getChildAt(0);
                if (ch != null) {
                    logUserScrolled = (scrollY + logScrollView.getHeight()
                            < ch.getHeight() - Math.round(dp(80)));
                }
            }
        });
        logCard.addView(logScrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        cardLp.topMargin = Math.round(dp(12));
        col.addView(logCard, cardLp);
        return wrap;
    }

    private ScrollView simpleScrollPage() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setVerticalScrollBarEnabled(false);
        return sv;
    }

    private LinearLayout scrollCol(ScrollView sv) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return col;
    }

    /* 第三栏「内核与管理器」 */
    private View buildCfgPage() {
        ScrollView sv = simpleScrollPage();
        LinearLayout col = scrollCol(sv);
        col.setPadding(Math.round(dp(20)), Math.round(dp(24)), Math.round(dp(20)), Math.round(dp(24)));

        TextView cfgTitleV = tv("内核与管理器", 30, 0xFFFFFFFF, true); cfgTitleV.setShadowLayer(Math.round(dp(5)), 0, Math.round(dp(1)), 0x99000000); col.addView(cfgTitleV);
        TextView sub = tv("选择本次提权使用的内核参数与管理器；主页会校验本机内核是否适配",
                13, cText2, false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = Math.round(dp(6));
        col.addView(sub, subLp);

        col.addView(sectionTitle("内核版本（可选）"), sectionTitleLp(18));
        LinearLayout kcard = card(cCard, cOutline);
        addChoiceRow(kcard, "自动匹配本机内核（推荐）",
                "不传 --profile，由提权二进制按 uname -r 精确匹配内置参数", autoProfileMode,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        autoProfileMode = true;
                        rebuildUiKeepState();
                    }
                });
        addDivider(kcard);
        addChoiceRow(kcard, "6.6.127-android15-8-g817ec2b044e8-abogki585406832-4k",
                "指定 profile.json 内核参数（DPD2429 本机已实测跑通）", !autoProfileMode,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        autoProfileMode = false;
                        rebuildUiKeepState();
                    }
                });
        col.addView(kcard);

        LinearLayout fitCard = card(cCard, cOutline);
        fitCard.setPadding(Math.round(dp(16)), Math.round(dp(12)),
                Math.round(dp(16)), Math.round(dp(12)));
        boolean fit = kernelSupported(kernelRelease());
        addHomeRow(fitCard, "支持内核", "6.6.127-android15-8-g817ec2b044e8-abogki585406832-4k", cText);
        addHomeRow(fitCard, "本机内核", kernelRelease(), fit ? cGreen : cRed);
        addHomeRow(fitCard, "适配结果", fit ? "适配 · 允许运行" : "不适配 · 已禁止运行", fit ? cGreen : cRed);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fLp.topMargin = Math.round(dp(10));
        col.addView(fitCard, fLp);

        col.addView(sectionTitle("管理器（可选）"), sectionTitleLp(20));
        LinearLayout mcard = card(cCard, cOutline);
        final String[][] mgrs = {
            {"SukiSU Nova", "com.sukisu.nova"},
            {"ReSukiSU", "com.resukisu.resukisu"},
            {"SukiSU Ultra", "com.sukisu.ultra"},
            {"KernelSU Next", "com.rifsxd.ksunext"}
        };
        for (int i = 0; i < mgrs.length; i++) {
            if (i > 0) addDivider(mcard);
            final String mn = mgrs[i][0], mp = mgrs[i][1];
            addChoiceRow(mcard, mn, mp, selectedMgrPkg.equals(mp),
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            selectedMgrPkg = mp;
                            selectedMgrName = mn;
                            rebuildUiKeepState();
                        }
                    });
        }
        col.addView(mcard);
        TextView note = tv("提示：若所选管理器未安装，收尾阶段会自动查找本机已安装的支持管理器（默认 SukiSU Nova）。",
                11.5f, cText2, false);
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nLp.topMargin = Math.round(dp(12));
        col.addView(note, nLp);
        return sv;
    }

    private void addChoiceRow(LinearLayout parent, String title, String sub,
                              boolean selected, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Math.round(dp(16)), Math.round(dp(12)),
                Math.round(dp(16)), Math.round(dp(12)));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(listener);

        LinearLayout tvCol = new LinearLayout(this);
        tvCol.setOrientation(LinearLayout.VERTICAL);
        TextView t = tv(title, 14, selected ? cAccent : cText, selected);
        tvCol.addView(t);
        TextView s = tv(sub, 11.5f, cText2, false);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = Math.round(dp(3));
        tvCol.addView(s, sLp);
        row.addView(tvCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView dot = tv(selected ? "●" : "○", 18, selected ? cAccent : cText2, true);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dLp.leftMargin = Math.round(dp(10));
        row.addView(dot, dLp);
        parent.addView(row);
    }

    /* 第四栏「设置」 */
    private View buildSettingsPage() {
        ScrollView sv = simpleScrollPage();
        LinearLayout col = scrollCol(sv);
        col.setPadding(Math.round(dp(20)), Math.round(dp(24)), Math.round(dp(20)), Math.round(dp(24)));
        TextView setTitleV = tv("设置", 30, 0xFFFFFFFF, true); setTitleV.setShadowLayer(Math.round(dp(5)), 0, Math.round(dp(1)), 0x99000000); col.addView(setTitleV);

        col.addView(sectionTitle("提权方案（可选）"), sectionTitleLp(18));
        LinearLayout pcard = card(cCard, cOutline);
        addChoiceRow(pcard, "方案一（默认 · CVE-2026-143466）",
                "本机已验证的 IPV6_ADDRFORM pinet6 UAF 链路（成熟稳定）", exploitScheme == 1,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        exploitScheme = 1;
                        try { getSharedPreferences("lcx_prefs", 0).edit().putInt("exploit_scheme", 1).apply(); } catch (Throwable ignored) {}
                        rebuildUiKeepState();
                    }
                });
        addDivider(pcard);
        addChoiceRow(pcard, "方案二（CVE-2026-97935 直方图触发器 UAF）",
                "命名直方图触发器 UAF + 可重复 64 位加写；需干净重启后运行（脏状态自动拒绝）", exploitScheme == 2,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        exploitScheme = 2;
                        try { getSharedPreferences("lcx_prefs", 0).edit().putInt("exploit_scheme", 2).apply(); } catch (Throwable ignored) {}
                        rebuildUiKeepState();
                    }
                });
        col.addView(pcard);

        col.addView(sectionTitle("外观与日志"), sectionTitleLp(18));
        LinearLayout scard = card(cCard, cOutline);
        addChoiceRow(scard, "深色半透明玻璃", "开启后卡片/侧栏切换为深色半透明玻璃效果", dark,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        dark = !dark;
                        rebuildUiKeepState();
                    }
                });
        addDivider(scard);
        addChoiceRow(scard, "日志自动滚动到底部",
                "开启时新日志自动跟随；手动上翻日志时暂停跟随方便阅读",
                logAutoScrollEnabled, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        logAutoScrollEnabled = !logAutoScrollEnabled;
                        rebuildUiKeepState();
                    }
                });
        addDivider(scard);
        addParam(scard, "K（连接对数）", "480");
        addDivider(scard);
        addParam(scard, "S（spray 套接字数）", "8000");
        col.addView(scard);

        col.addView(sectionTitle("项目仓库与有用链接"), sectionTitleLp(20));
        addLinkCard(col, "作者 GitHub 主页 · lingchunxu",
                "作者 GitHub 个人主页，全部公开项目与仓库入口。",
                "https://github.com/lingchunxu");
        addLinkCard(col, "官方发布仓库（公开）· lingchunxu-for-pad-release",
                "官方 APK 发布与历史版本 Release 下载、脱敏部分源码（保留历史构建版本）。",
                "https://github.com/lingchunxu/lingchunxu-for-pad-release");
        addLinkCard(col, "我的 Stellar · lingchunxu/Stellar",
                "我的 Stellar 仓库（Shizuku 实现分支）：为本工具提供 shell (uid 2000) 运行通道的同类授权入口实现。",
                "https://github.com/lingchunxu/Stellar");
        addLinkCard(col, "方案一上游参考 · CVE-2026-143466",
                "IPV6_ADDRFORM stale pinet6 UAF 上游原始 harness（方案一漏洞参考来源）。",
                "https://github.com/AwesomeHyper/CVE-2026-143466");
        addLinkCard(col, "方案二上游参考 · CVE-2026-97935",
                "命名直方图触发器 UAF（Named histogram trigger UAF）上游参考仓库（方案二适配来源）。",
                "https://github.com/AwesomeHyper/CVE-2026-97935");
        addLinkCard(col, "Shizuku（shell 提权通道）",
                "本工具的运行前提：提供 shell (uid 2000) 执行环境并管理授权。",
                "https://github.com/RikkaApps/Shizuku");
        addLinkCard(col, "SukiSU Nova（KernelSU 分支与管理器）",
                "本工具加载的内核模块与 ksud 来源，Root 授权与模块管理入口。",
                "https://github.com/SukiSU-Nova/SukiSU-Nova");
        addLinkCard(col, "KernelSU（内核态 Root 上游与文档）",
                "KernelSU 官方仓库：ksud 命令与 late-load 机制的上游基础。",
                "https://github.com/tiann/KernelSU");
        return sv;
    }

    private void copyLog() {
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager)
                    getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(android.content.ClipData.newPlainText("lcx_log",
                    logText != null ? logText.getText() : ""));
            toastMain("日志已复制到剪贴板");
        } catch (Throwable t) {
            toastMain("复制失败: " + t);
        }
    }

    private void showDisclaimerDialog() {
        try {
            if (getSharedPreferences("lcx_prefs", 0).getBoolean("disclaimer_accepted", false)) {
                return;
            }
        } catch (Throwable ignored) {}
        disclaimerReady = false;
        disclaimerUnlockAt = 0L;
        final android.app.Dialog d = new android.app.Dialog(this,
                android.R.style.Theme_Material_Light_Dialog_NoActionBar);
        disclaimerDialog = d;
        d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        d.setCancelable(false);
        d.setCanceledOnTouchOutside(false);
        Window preW = d.getWindow();
        if (preW != null) {
            preW.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout card = card(0xF2FFFFFF, 0);
        card.setPadding(Math.round(dp(24)), Math.round(dp(22)),
                Math.round(dp(24)), Math.round(dp(22)));

        TextView title = tv("免责声明", 22, 0xFF111820, true);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);
        card.addView(space(14));

        TextView body = tv(
                "本工具仅供自有设备的安全研究与学习交流使用，严禁用于商业售卖、倒卖或二次修改后分发。\n\n"
                + "提权属于底层内核操作，可能导致数据丢失、系统异常或设备重启。请在使用前备份重要数据，并在内核版本完全匹配、环境干净的前提下操作。",
                14, 0xFF1A2430, false);
        body.setLineSpacing(Math.round(dp(4)), 1.15f);
        card.addView(body);
        card.addView(space(14));

        TextView keyLine = tv("本软件造成的一切后果均由使用者承担（包括但不限于歌姬）",
                14.5f, 0xFFE02B20, true);
        keyLine.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams kLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        kLp.bottomMargin = Math.round(dp(14));
        card.addView(keyLine, kLp);

        TextView tip = tv("与作者凌春序（lingchunxu）无关。继续即视为已阅读并完全接受上述条款。",
                12, 0xB33A4552, false);
        tip.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(tip);
        card.addView(space(20));

        final TextView okBtn = pill("请仔细阅读（6s）", cField, cText2, 46, 14);
        okBtn.setAlpha(0.6f);
        okBtn.setClickable(true);
        okBtn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent ev) {
                /* 倒计时未满 6 秒时完整吞掉触摸事件，阻止 View 投递延迟 PerformClick */
                return !disclaimerReady;
            }
        });
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!disclaimerReady) return;
                if (android.os.SystemClock.elapsedRealtime() - disclaimerUnlockAt < 350L) return;
                disclaimerReady = false;
                disclaimerUnlockAt = 0L;
                try {
                    getSharedPreferences("lcx_prefs", 0).edit()
                            .putBoolean("disclaimer_accepted", true).apply();
                } catch (Throwable ignored) {}
                if (disclaimerDialog != null) disclaimerDialog.dismiss();
                disclaimerDialog = null;
            }
        });
        card.addView(okBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.round(dp(46))));

        d.setContentView(card);
        Window dw = d.getWindow();
        if (dw != null) {
            dw.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            dw.clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
        d.show();
        if (dw != null) {
            dw.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            int sw = getResources().getDisplayMetrics().widthPixels;
            int w = Math.min(sw - Math.round(dp(56)), Math.round(dp(600)));
            dw.setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        final long endAt = android.os.SystemClock.elapsedRealtime() + 6000L;
        final Runnable tick = new Runnable() {
            @Override
            public void run() {
                long rem = endAt - android.os.SystemClock.elapsedRealtime();
                if (rem <= 0) {
                    okBtn.setPressed(false);
                    disclaimerUnlockAt = android.os.SystemClock.elapsedRealtime();
                    disclaimerReady = true;
                    okBtn.setText("我已阅读并同意 · 进入软件");
                    okBtn.setTextColor(cOnAccent);
                    okBtn.setAlpha(1f);
                    okBtn.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF),
                            new CouiShapeDrawable(cAccent, dp(23)),
                            new CouiShapeDrawable(0xFFFFFFFF, dp(23))));
                } else {
                    int sec = (int) ((rem + 999) / 1000);
                    okBtn.setText("请仔细阅读（" + sec + "s）");
                    mainHandler.postDelayed(this, Math.min(1000L, rem));
                }
            }
        };
        mainHandler.post(tick);
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        if (disclaimerDialog != null) {
            try { disclaimerDialog.dismiss(); } catch (Throwable ignored) {}
            disclaimerDialog = null;
        }
        super.onDestroy();
    }

    private void showPage(int p) {
        if (p < 0 || p > 3) p = 0;
        currentPage = p;
        for (int i = 0; i < 4; i++) {
            if (pageViews[i] != null) {
                pageViews[i].setVisibility(i == p ? View.VISIBLE : View.GONE);
            }
        }
        updateNavSelection(p);
        if (p == 0) {
            updateKernelView(kernelRelease());
            refreshState();
        }
        if (p == 1 && logScrollView != null && logAutoScrollEnabled && !logUserScrolled) {
            logScrollView.post(new Runnable() {
                @Override public void run() {
                    if (logScrollView != null) logScrollView.fullScroll(View.FOCUS_DOWN);
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (disclaimerDialog != null && disclaimerDialog.isShowing()) {
            toastMain("请等待倒计时结束后点击按钮确认免责声明");
            return;
        }
        if (currentPage != 0) {
            showPage(0);
        } else {
            super.onBackPressed();
        }
    }

    private void openUrl(String url) {
        try {
            android.content.Intent it = new android.content.Intent(
                    android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url));
            it.addCategory(android.content.Intent.CATEGORY_BROWSABLE);
            startActivity(it);
        } catch (Throwable t) {
            toastMain("未找到可打开链接的浏览器");
        }
    }

    private String appVersionLabel() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return "v" + pi.versionName;
        } catch (Throwable t) {
            return "v1.0.1";
        }
    }

    private LinearLayout buildSideBar() {
        LinearLayout sb = new LinearLayout(this);
        sb.setOrientation(LinearLayout.VERTICAL);
        sb.setBackground(new CouiShapeDrawable(cSideBg, 0f));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.HORIZONTAL);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        brand.setPadding(Math.round(dp(14)), Math.round(dp(6)), Math.round(dp(8)), Math.round(dp(20)));
        android.widget.ImageView logo = new android.widget.ImageView(this);
        logo.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(Math.round(dp(36)), Math.round(dp(36)));
        lLp.rightMargin = Math.round(dp(8));
        brand.addView(logo, lLp);
        TextView bName = tv("凌春序提权", 15.5f, cText, true);
        brand.addView(bName);
        sb.addView(brand);

        final String[] labels = {"主页", "日志", "内核与管理器", "设置"};
        for (int i = 0; i < 4; i++) {
            final int pageIdx = i;
            navItems[i] = buildNavItem(labels[i], i, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    showPage(pageIdx);
                }
            });
            sb.addView(navItems[i], navItemLp());
        }

        View spacer = new View(this);
        sb.addView(spacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        View div = new View(this);
        div.setBackgroundColor(cOutline);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(dp(0.5f))));
        dLp.leftMargin = Math.round(dp(14));
        dLp.rightMargin = Math.round(dp(14));
        dLp.bottomMargin = Math.round(dp(10));
        sb.addView(div, dLp);

        TextView ver = tv("凌春序  ·  lingchunxu", 10.5f, cText2, true);
        ver.setPadding(Math.round(dp(14)), 0, Math.round(dp(8)), 0);
        sb.addView(ver);
        TextView ver2 = tv(appVersionLabel(), 10.5f, cText2, false);
        ver2.setPadding(Math.round(dp(14)), Math.round(dp(3)), Math.round(dp(8)), 0);
        sb.addView(ver2);
        return sb;
    }

    private LinearLayout.LayoutParams navItemLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.round(dp(48)));
        lp.leftMargin = Math.round(dp(8));
        lp.rightMargin = Math.round(dp(8));
        lp.bottomMargin = Math.round(dp(6));
        return lp;
    }

    private LinearLayout buildNavItem(String label, int idx, View.OnClickListener listener) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(Math.round(dp(12)), 0, Math.round(dp(10)), 0);
        item.setClickable(true);
        item.setFocusable(true);
        item.setOnClickListener(listener);

        NavIconView ic = new NavIconView(this, idx, cText2);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(Math.round(dp(21)), Math.round(dp(21)));
        icLp.rightMargin = Math.round(dp(10));
        item.addView(ic, icLp);

        TextView t = tv(label, 13.5f, cText2, true);
        item.addView(t);
        navIcons[idx] = ic;
        navLabels[idx] = t;
        return item;
    }

    private void updateNavSelection(int selectedPage) {
        for (int i = 0; i < 4; i++) {
            if (navItems[i] != null) {
                styleNavItem(navItems[i], navIcons[i], navLabels[i], i == selectedPage);
            }
        }
    }

    private void styleNavItem(LinearLayout item, NavIconView icon,
                              TextView label, boolean selected) {
        int tc = selected ? cAccent : cText;
        int fill = selected ? cNavSel : 0x00000000;
        item.setBackground(new RippleDrawable(ColorStateList.valueOf(0x220080FF),
                new CouiShapeDrawable(fill, dp(24)), new CouiShapeDrawable(0xFFFFFFFF, dp(24))));
        label.setTextColor(tc);
        if (icon != null) icon.setTint(tc);
    }

    private void refreshRunButtonVisual() {
        if (runButton == null) return;
        boolean fit = kernelSupported(kernelRelease());
        if (!fit) {
            runButton.setAlpha(0.45f);
            runButton.setEnabled(true); /* 保持可点，点击时弹出不适配原因并拒绝执行 */
            return;
        }
        runButton.setAlpha(running.get() ? 0.6f : 1f);
        runButton.setEnabled(true);
    }

    private static final class NavIconView extends View {
        private final int kind;
        private int tint;

        NavIconView(android.content.Context ctx, int kind, int tint) {
            super(ctx);
            this.kind = kind;
            this.tint = tint;
        }

        void setTint(int color) {
            this.tint = color;
            invalidate();
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            p.setColor(tint);
            p.setStyle(android.graphics.Paint.Style.FILL);
            float w = getWidth(), h = getHeight();
            if (kind == 0) {
                android.graphics.Path roof = new android.graphics.Path();
                roof.moveTo(w * 0.08f, h * 0.48f);
                roof.lineTo(w * 0.5f, h * 0.12f);
                roof.lineTo(w * 0.92f, h * 0.48f);
                roof.lineTo(w * 0.82f, h * 0.56f);
                roof.lineTo(w * 0.5f, h * 0.26f);
                roof.lineTo(w * 0.18f, h * 0.56f);
                roof.close();
                canvas.drawPath(roof, p);
                android.graphics.Path body = new android.graphics.Path();
                body.moveTo(w * 0.24f, h * 0.50f);
                body.lineTo(w * 0.76f, h * 0.50f);
                body.lineTo(w * 0.76f, h * 0.86f);
                body.lineTo(w * 0.56f, h * 0.86f);
                body.lineTo(w * 0.56f, h * 0.68f);
                body.lineTo(w * 0.44f, h * 0.68f);
                body.lineTo(w * 0.44f, h * 0.86f);
                body.lineTo(w * 0.24f, h * 0.86f);
                body.close();
                canvas.drawPath(body, p);
            } else if (kind == 1) {
                /* 日志文档图标 */
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(w * 0.09f);
                canvas.drawRoundRect(new android.graphics.RectF(w * 0.18f, h * 0.12f, w * 0.82f, h * 0.88f),
                        w * 0.08f, w * 0.08f, p);
                p.setStyle(android.graphics.Paint.Style.FILL);
                canvas.drawRect(w * 0.31f, h * 0.31f, w * 0.69f, h * 0.38f, p);
                canvas.drawRect(w * 0.31f, h * 0.47f, w * 0.69f, h * 0.54f, p);
                canvas.drawRect(w * 0.31f, h * 0.63f, w * 0.56f, h * 0.70f, p);
            } else if (kind == 2) {
                /* 内核芯片图标 */
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(w * 0.09f);
                canvas.drawRoundRect(new android.graphics.RectF(w * 0.22f, h * 0.22f, w * 0.78f, h * 0.78f),
                        w * 0.1f, w * 0.1f, p);
                p.setStyle(android.graphics.Paint.Style.FILL);
                canvas.drawRect(w * 0.38f, h * 0.38f, w * 0.62f, h * 0.62f, p);
            } else {
                /* 设置滑杆图标 */
                float bar = w * 0.085f;
                canvas.drawRoundRect(new android.graphics.RectF(w * 0.12f, h * 0.24f, w * 0.88f, h * 0.24f + bar),
                        bar, bar, p);
                canvas.drawRoundRect(new android.graphics.RectF(w * 0.12f, h * 0.46f, w * 0.88f, h * 0.46f + bar),
                        bar, bar, p);
                canvas.drawRoundRect(new android.graphics.RectF(w * 0.12f, h * 0.68f, w * 0.88f, h * 0.68f + bar),
                        bar, bar, p);
                android.graphics.Paint bg = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                bg.setColor(0xFFFFFFFF);
                bg.setStyle(android.graphics.Paint.Style.FILL);
                canvas.drawCircle(w * 0.64f, h * 0.24f + bar / 2f, w * 0.12f, bg);
                canvas.drawCircle(w * 0.36f, h * 0.46f + bar / 2f, w * 0.12f, bg);
                canvas.drawCircle(w * 0.62f, h * 0.68f + bar / 2f, w * 0.12f, bg);
                canvas.drawCircle(w * 0.64f, h * 0.24f + bar / 2f, w * 0.09f, p);
                canvas.drawCircle(w * 0.36f, h * 0.46f + bar / 2f, w * 0.09f, p);
                canvas.drawCircle(w * 0.62f, h * 0.68f + bar / 2f, w * 0.09f, p);
            }
        }
    }

    private TextView sectionTitle(String s) {
        TextView t = tv(s, 12, cText, true);
        t.setLetterSpacing(0.04f);
        t.setPadding(Math.round(dp(4)), 0, 0, 0);
        return t;
    }

    private LinearLayout.LayoutParams sectionTitleLp(int topMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Math.round(dp(topMarginDp));
        lp.bottomMargin = Math.round(dp(8));
        return lp;
    }

    private void addLinkCard(LinearLayout col, final String title,
                             String desc, final String url) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        float r = dp(22);
        c.setBackground(new RippleDrawable(ColorStateList.valueOf(0x220080FF),
                new CouiShapeDrawable(cCard, r), new CouiShapeDrawable(0xFFFFFFFF, r)));
        c.setPadding(Math.round(dp(16)), Math.round(dp(12)),
                Math.round(dp(16)), Math.round(dp(12)));
        c.setClickable(true);
        c.setFocusable(true);
        c.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openUrl(url); }
        });
        TextView t = tv(title, 14.5f, cText, true);
        c.addView(t);
        TextView d = tv(desc, 12.5f, cText2, false);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dLp.topMargin = Math.round(dp(4));
        c.addView(d, dLp);
        TextView u = tv(url, 11, cAccent, false);
        u.setSingleLine(true);
        u.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        uLp.topMargin = Math.round(dp(6));
        c.addView(u, uLp);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.bottomMargin = Math.round(dp(10));
        col.addView(c, cLp);
    }

    private void initShizuku() {
        try {
            Shizuku.addBinderReceivedListenerSticky(new Shizuku.OnBinderReceivedListener() {
                @Override
                public void onBinderReceived() {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            updateShizukuChip();
                        }
                    });
                }
            });
            Shizuku.addBinderDeadListener(new Shizuku.OnBinderDeadListener() {
                @Override
                public void onBinderDead() {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            updateShizukuChip();
                        }
                    });
                }
            });
            Shizuku.addRequestPermissionResultListener(
                    new Shizuku.OnRequestPermissionResultListener() {
                @Override
                public void onRequestPermissionResult(int requestCode, int grantResult) {
                    final int gr = grantResult;
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            updateShizukuChip();
                            if (gr == 0 && pendingStart) {
                                pendingStart = false;
                                startExploit();
                            } else if (gr != 0) {
                                setStatus("Shizuku 未授权", cRed);
                            }
                        }
                    });
                }
            });
        } catch (Throwable t) {
            appendLog("Shizuku 初始化失败: " + t);
        }
        updateShizukuChip();
    }

    private String kernelRelease() {
        String r = System.getProperty("os.version");
        return (r == null || r.isEmpty()) ? "读取中…" : r;
    }

    private boolean kernelSupported(String rel) {
        return "6.6.127-android15-8-g817ec2b044e8-abogki585406832-4k".equals(rel);
    }

    private void updateKernelView(String rel) {
        if (rel == null || rel.isEmpty()) rel = kernelRelease();
        boolean fit = kernelSupported(rel);
        if (kernelValue != null) {
            kernelValue.setText(rel);
            kernelValue.setTextColor(fit ? cGreen : cRed);
        }
        if (kernelFitValue != null) {
            kernelFitValue.setText(fit ? "已适配当前内核" : "未适配当前内核（禁止运行）");
            kernelFitValue.setTextColor(fit ? cGreen : cRed);
        }
        refreshRunButtonVisual();
    }

    private void updateShizukuChip() {
        boolean alive;
        int perm = -1;
        try {
            alive = Shizuku.pingBinder();
            if (alive) perm = Shizuku.checkSelfPermission();
        } catch (Throwable t) {
            alive = false;
        }
        String who = stellarInstalled ? "Stellar" : "Shizuku";
        if (!alive) {
            shizukuChip.setText(who + " 未连接");
        } else if (perm == 0) {
            shizukuChip.setText(who + " 已授权");
        } else {
            shizukuChip.setText(who + " 待授权");
        }
    }

    private void toastMain(final String msg) {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openManager() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!Shizuku.pingBinder()) {
                        toastMain("请先启动 Stellar / Shizuku");
                        return;
                    }
                    String cmd = "A=$(cmd package resolve-activity --brief -c "
                            + "android.intent.category.LAUNCHER com.sukisu.nova 2>/dev/null "
                            + "| tail -n 1); if [ -n \"$A\" ]; then "
                            + "cmd activity start-activity -n \"$A\" >/dev/null 2>&1; "
                            + "echo OK; else echo NO; fi";
                    String out = shizukuExec(cmd).trim();
                    toastMain(out.contains("OK") ? "已打开 SukiSU Nova" : "未找到 SukiSU Nova");
                } catch (Throwable t) {
                    toastMain("打开失败: " + t);
                }
            }
        }).start();
    }

    private static final String LCX_CERT_HEX =
            "6ef9faecf39900eb12e458a61bbb034336bb7b2203e46b30aba051e998b0ecaa";

    private String lcxSelfCertHex() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(
                    getPackageName(), android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES);
            android.content.pm.SigningInfo si = pi.signingInfo;
            android.content.pm.Signature[] sigs = (si != null)
                    ? si.getApkContentsSigners() : pi.signatures;
            if (sigs == null || sigs.length == 0) return "";
            byte[] dig = java.security.MessageDigest.getInstance("SHA-256").digest(sigs[0].toByteArray());
            StringBuilder sb = new StringBuilder();
            for (byte b : dig) sb.append(String.format("%02x", b & 0xff));
            return sb.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    private static String lcxSha256Hex(String s) {
        try {
            byte[] dig = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : dig) sb.append(String.format("%02x", b & 0xff));
            return sb.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    private String lcxAuthEnv() {
        String cert = lcxSelfCertHex();
        if (!LCX_CERT_HEX.equals(cert)) return null;
        return "LCX_TOKEN=" + lcxSha256Hex(cert + "|lingchunxu-g817ec2b044e8");
    }

    private void exportLog() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String out = shizukuExec("cp " + REMOTE_LOG
                            + " /sdcard/Download/lingchunxu-root.log 2>/dev/null; "
                            + "cp /sys/fs/pstore/console-ramoops-0 /sdcard/Download/lingchunxu-pstore.log 2>/dev/null; "
                            + "chmod 644 /sdcard/Download/lingchunxu-root.log /sdcard/Download/lingchunxu-pstore.log 2>/dev/null; "
                            + "ls /sdcard/Download/lingchunxu-root.log >/dev/null 2>&1 && echo OK || echo NO").trim();
                    toastMain(out.contains("OK")
                            ? "日志已导出到 /sdcard/Download/lingchunxu-root.log"
                            : "导出失败（无日志）");
                } catch (Throwable t) {
                    toastMain("导出失败: " + t);
                }
            }
        }).start();
    }

    private void refreshState() {
        if (shizukuChip != null) updateShizukuChip();
        final String[] out = new String[]{""};
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (Shizuku.pingBinder()) {
                        String st = shizukuExec("pm list packages 2>/dev/null | "
                                + "grep -q '^package:roro.stellar.manager$' && echo YES || echo NO");
                        stellarInstalled = st.contains("YES");
                        final String rel = shizukuExec("uname -r 2>/dev/null").trim();
                        String model = shizukuExec("getprop ro.product.model 2>/dev/null").trim();
                        String andr = shizukuExec("getprop ro.build.version.release 2>/dev/null").trim();
                        String disp = shizukuExec("getprop ro.build.display.id 2>/dev/null").trim();
                        if (model != null && !model.isEmpty()) infoModel = "vivo " + model;
                        if (andr != null && !andr.isEmpty()) {
                            infoOs = "Android " + andr + (disp != null && !disp.isEmpty() ? " · " + disp : "");
                        }
                        String s = shizukuExec("getenforce 2>/dev/null || echo unknown").trim();
                        String mod = shizukuExec("grep -q '^kernelsu ' /proc/modules && echo LOADED || echo MISSING").trim();
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (shizukuChip != null) updateShizukuChip();
                                if (!rel.isEmpty()) updateKernelView(rel);
                                if (infoModelValue != null) infoModelValue.setText(infoModel);
                                if (infoSystemValue != null) infoSystemValue.setText(infoOs);
                                if (selinuxChip != null && !s.isEmpty()) selinuxChip.setText("SELinux " + s);
                                if (mod.contains("LOADED") && !running.get()) {
                                    setStatus("已加载 KernelSU", cGreen);
                                } else if (!kernelSupported(rel) && !running.get()) {
                                    setStatus("内核不适配 · 已禁止运行", cRed);
                                }
                            }
                        });
                    }
                } catch (Throwable ignored) {
                }
            }
        });
        t.start();
    }

    private void onRunClicked() {
        if (!kernelSupported(kernelRelease())) {
            setStatus("内核不适配 · 已禁止运行", cRed);
            toast("当前内核版本不适配，禁止运行");
            appendLog("KERNEL_UNSUPPORTED 本机内核版本不在适配范围内，已拒绝执行提权");
            return;
        }
        if (finished) {
            toast("本次开机已运行过，重启后再试");
            return;
        }
        if (running.get()) {
            toast("正在运行");
            return;
        }
        if (!Shizuku.pingBinder()) {
            toast("请先启动 Stellar / Shizuku");
            return;
        }
        int perm;
        try {
            perm = Shizuku.checkSelfPermission();
        } catch (Throwable t) {
            perm = -1;
        }
        if (perm != 0) {
            pendingStart = true;
            try {
                Shizuku.requestPermission(REQ_SHIZUKU);
            } catch (Throwable t) {
                setStatus("Shizuku 授权失败", cRed);
            }
            return;
        }
        startExploit();
    }

    private void startExploit() {
        if (!kernelSupported(kernelRelease())) {
            running.set(false);
            setStatus("内核不适配 · 已禁止运行", cRed);
            toast("当前内核版本不适配，禁止运行");
            return;
        }
        if (!running.compareAndSet(false, true)) return;
        finished = false;
        runButton.setEnabled(true);
        runButton.setAlpha(0.6f);
        runButton.setText("运行中…");
        setStatus("准备中…", cAccent);
        synchronized (logBuffer) { logBuffer.setLength(0); }
        if (logText != null) logText.setText("");
        logUserScrolled = false;
        exploitFinished = false;
        /* 点击「一键歌姬」开始运行后自动跳转到第二栏「日志」页 */
        showPage(1);
        final int scheme = exploitScheme;
        final String schemeMgr = selectedMgrPkg;
        exploitStartMs = System.currentTimeMillis();
        elapsedRecorded = false;
        lastElapsedText = "计时中…";
        if (infoTimeValue != null) infoTimeValue.setText(lastElapsedText);
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    try {
                        shizukuExec("for f in /data/local/tmp/* /data/local/tmp/.[!.]*; do "
                                + "[ -e \"$f\" ] || [ -L \"$f\" ] || continue; "
                                + "b=$(basename \"$f\"); "
                                + "case \"$b\" in shizuku*|moe.shizuku*|stellar*|.shizuku*|adb*|.adb*) continue ;; esac; "
                                + "rm -rf \"$f\" 2>/dev/null || true; done");
                        appendLog("已自动清理 /data/local/tmp 下非 Shizuku/ADB 的残留提权工具文件（防冲突花屏/重启）");
                    } catch (Throwable ce) {
                        appendLog("提示：/data/local/tmp 预清理部分跳过，继续提权");
                    }
                    shizukuExec("mkdir -p " + REMOTE_DIR + " 2>/dev/null; chmod 777 " + REMOTE_DIR + " 2>/dev/null");
                    String err = null;
                    String[][] pushes = scheme == 2 ? new String[][]{
                            {"cve97935", REMOTE_C97935},
                            {"dpd2429.profile", REMOTE_C97935_PROF},
                            {"ksyms.txt", REMOTE_KSYMS},
                            {"ksud", REMOTE_KSUD}
                    } : new String[][]{
                            {"cve143466", REMOTE_EXPLOIT},
                            {"profile.json", REMOTE_PROFILE},
                            {"ksyms.txt", REMOTE_KSYMS},
                            {"ksud", REMOTE_KSUD}
                    };
                    for (int i = 0; i < pushes.length && err == null; i++) {
                        try {
                            pushAsset(pushes[i][0], pushes[i][1]);
                        } catch (Throwable pe) {
                            err = "推送 " + pushes[i][0] + " 失败: " + pe;
                        }
                    }
                    if (err != null) throw new IOException(err);
                    String mgrApk = "";
                    try {
                        mgrApk = shizukuExec("pm path " + schemeMgr
                                + " 2>/dev/null | head -1 | cut -d: -f2").trim();
                    } catch (Throwable ignored) {}
                    String mgrApkEnv = " LCX_MGR_APK=\"" + mgrApk.replace("\"", "") + "\"";
                    if (scheme == 2) {
                        shizukuExec("chmod 755 " + REMOTE_C97935 + " " + REMOTE_KSUD
                                + "; chmod 644 " + REMOTE_C97935_PROF + " " + REMOTE_KSYMS);
                    } else {
                        shizukuExec("chmod 755 " + REMOTE_EXPLOIT + " " + REMOTE_KSUD
                                + "; chmod 644 " + REMOTE_PROFILE + " " + REMOTE_KSYMS);
                    }
                    final String authEnv = lcxAuthEnv();
                    if (authEnv == null) {
                        throw new IOException("非凌春序原版签名（AUTH_FAIL），拒绝运行");
                    }
                    String cmd;
                    if (scheme == 2) {
                        cmd = "cd " + REMOTE_DIR + " && " + authEnv
                                + mgrApkEnv
                                + " LCX_MANAGER_PKG=" + schemeMgr
                                + " UAR_MANAGER=" + schemeMgr
                                + " UAR_KSUD=" + REMOTE_KSUD
                                + " UAR_KSYMS=" + REMOTE_KSYMS
                                + " ./cve97935 " + REMOTE_C97935_PROF
                                + " > " + REMOTE_LOG + " 2>&1";
                    } else {
                        String profArg = autoProfileMode ? "" : (" --profile " + REMOTE_PROFILE);
                        cmd = "cd " + REMOTE_DIR + " && " + authEnv
                                + mgrApkEnv
                                + " LCX_MANAGER_PKG=" + schemeMgr
                                + " CVE143466_KSYMS=" + REMOTE_KSYMS
                                + " UAR_KSUD=" + REMOTE_KSUD
                                + " ./cve143466" + profArg
                                + " 480 8000 > " + REMOTE_LOG + " 2>&1";
                    }
                    shizukuProcess(new String[]{"/system/bin/sh", "-c", cmd}, null,
                            "/data/local/tmp");
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            setStatus("内核提权中…", cAccent);
                        }
                    });
                    startTailAndWatchdog();
                } catch (Throwable e) {
                    final String msg = String.valueOf(e);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            setStatus("启动失败", cRed);
                            appendLog("启动失败: " + msg);
                            runButton.setEnabled(true);
                            runButton.setAlpha(1f);
                            runButton.setText("一键歌姬");
                            running.set(false);
                        }
                    });
                }
            }
        });
        t.start();
    }

    private void startTailAndWatchdog() {
        final long started = System.currentTimeMillis();
        try {
            final Process tail = shizukuProcess(new String[]{"/system/bin/sh", "-c",
                    "tail -n 1000 -f " + REMOTE_LOG + " 2>/dev/null"}, null,
                    "/data/local/tmp");
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        BufferedReader br = new BufferedReader(
                                new InputStreamReader(tail.getInputStream(), "UTF-8"));
                        String line;
                        while ((line = br.readLine()) != null) {
                            synchronized (logBuffer) {
                                logBuffer.append(line).append('\n');
                                if (logBuffer.length() > 400000) {
                                    logBuffer.delete(0, logBuffer.length() - 200000);
                                }
                            }
                            handleLogLine(line);
                            final String all;
                            synchronized (logBuffer) {
                                all = logBuffer.toString();
                            }
                            mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    setLog(all);
                                }
                            });
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }).start();
        } catch (Throwable e) {
            appendLog("tail 启动失败: " + e);
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (!exploitFinished
                        && System.currentTimeMillis() - started < 6L * 60L * 1000L) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
                if (!exploitFinished) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            setStatus("等待超时（进程可能仍在运行）", cRed);
                            exploitFinished = true;
                        }
                    });
                }
            }
        }).start();
    }

    private void recordElapsedOnce() {
        if (elapsedRecorded) return;
        elapsedRecorded = true;
        double sec = (System.currentTimeMillis() - exploitStartMs) / 1000.0;
        lastElapsedText = String.format(java.util.Locale.US, "%.2f 秒", sec);
        if (infoTimeValue != null) infoTimeValue.setText(lastElapsedText);
        appendLog("[计时] 本次提权端到端总用时（从点击到模块加载） " + lastElapsedText);
    }

    private void handleLogLine(final String line) {
        if (line == null) return;
        if (line.contains("KSU_LOADED")) {
            exploitFinished = true;
            finished = true;
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    recordElapsedOnce();
                    setStatus("已 Root · KernelSU 已加载（用时 " + lastElapsedText + "）", cGreen);
                    runButton.setText("已 Root");
                }
            });
        } else if (line.contains("KSU_MISSING") || line.contains("LEAK_FAIL")
                || line.contains("PERF_FAIL") || line.contains("ABORT_")
                || line.contains("SPRAY_INCOMPLETE") || line.contains("ORACLE_GIVEUP")
                || line.contains("FLIP_NO_HIT") || line.contains("CAP_EFF0_NO_HIT")
                || line.contains("CRED_LEAK_FAIL") || line.contains("PARKED_FAIL")
                || line.contains("ABORT_DIRTY_STATE") || line.contains("KERNEL_MISMATCH")
                || line.contains("AUTH_FAIL") || line.contains("B_REG_FAIL")
                || line.contains("WRITE_CRED_FAIL") || line.contains("CRED_IDS_FAIL")) {
            exploitFinished = true;
            finished = true;
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (line.contains("ABORT_DIRTY_STATE")) {
                        setStatus("非干净状态 · 请先重启", cRed);
                        runButton.setText("请先重启");
                    } else {
                        setStatus("未成功（详见日志）", cRed);
                        runButton.setText("未成功");
                    }
                }
            });
        } else if (line.contains("[完成]")) {
            exploitFinished = true;
            finished = true;
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    setStatus("提权完成：Root 已就绪", cGreen);
                    runButton.setText("已 Root");
                }
            });
        } else if (line.contains("[阶段")) {
            String st = line;
            int idx = st.indexOf("[阶段");
            if (idx >= 0) st = st.substring(idx + 3); /* keep "x/9] ..." */
            st = st.trim();
            if (st.length() > 34) st = st.substring(0, 34) + "…";
            final String fst = st;
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    setStatus(fst, cAccent);
                }
            });
        } else if (line.contains("MAIN_DONE")) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    setStatus("内核写完成，等待模块加载…", cAccent);
                }
            });
        } else if (line.contains("SPRAY_PROGRESS")) {
            final String s = line.trim();
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    setStatus("回收窗口 " + s, cAccent);
                }
            });
        } else if (line.contains("PARKED")) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    setStatus("已驻留（不要强杀进程）", cAccent);
                }
            });
        }
    }

    private void pollLoop() {
        long started = System.currentTimeMillis();
        while (true) {
            try {
                String log = shizukuExec("cat " + REMOTE_LOG + " 2>/dev/null");
                final String flog = log;
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        setLog(flog);
                    }
                });
                String mod = shizukuExec(
                        "grep -q '^kernelsu ' /proc/modules && echo LOADED || echo MISSING");
                boolean loaded = mod.contains("LOADED");
                if (loaded || log.contains("KSU_LOADED")) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            recordElapsedOnce();
                            setStatus("已 Root · KernelSU 已加载（用时 " + lastElapsedText + "）", cGreen);
                            runButton.setText("已 Root");
                            finished = true;
                        }
                    });
                    break;
                }
                if (log.contains("KSU_MISSING") || log.contains("LEAK_FAIL")
                        || log.contains("PERF_FAIL") || log.contains("ABORT_")
                        || log.contains("SPRAY_INCOMPLETE") || log.contains("KERNEL_MISMATCH")
                        || log.contains("AUTH_FAIL") || log.contains("B_REG_FAIL")
                        || log.contains("WRITE_CRED_FAIL")) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            setStatus("未加载内核模块", cRed);
                            runButton.setText("未成功");
                            finished = true;
                        }
                    });
                    break;
                }
                if (log.contains("ENDGAME_START")) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            setStatus("正在加载 KernelSU…", cAccent);
                        }
                    });
                } else if (log.contains("MAIN_DONE")) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            setStatus("内核提权完成，等待模块加载…", cAccent);
                        }
                    });
                }
                if (System.currentTimeMillis() - started > 6L * 60L * 1000L) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            setStatus("等待超时（进程可能仍在运行）", cRed);
                            finished = true;
                        }
                    });
                    break;
                }
                Thread.sleep(800);
            } catch (Throwable e) {
                try {
                    Thread.sleep(800);
                } catch (InterruptedException ignored) {
                    break;
                }
            }
        }
    }

    private void setLog(String log) {
        if (log == null) log = "";
        final String text = log.length() == 0 ? "等待开始…" : log;
        logText.setText(text);
        if (logScrollView != null && logAutoScrollEnabled && !logUserScrolled) {
            logScrollView.post(new Runnable() {
                @Override public void run() {
                    if (logScrollView != null) logScrollView.fullScroll(View.FOCUS_DOWN);
                }
            });
        }
    }

    private void appendLog(String line) {
        synchronized (logBuffer) {
            if (logBuffer.length() > 0) logBuffer.append('\n');
            logBuffer.append(line);
        }
        setLog(logBuffer.toString());
    }

    private int statusColorForTone() {
        switch (statusTone) {
            case 1: return cAccent;
            case 2: return cGreen;
            case 3: return cRed;
            default: return cGray;
        }
    }

    private void setStatus(String text, int color) {
        statusLabel = text;
        if (color == cGreen) statusTone = 2;
        else if (color == cRed) statusTone = 3;
        else if (color == cAccent) statusTone = 1;
        else statusTone = 0;
        if (statusText != null) statusText.setText(text);
        if (statusDot != null) statusDot.setBackground(oval(color));
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private static Process shizukuProcess(String[] cmd, String[] env, String dir)
            throws Exception {
        Method m = Shizuku.class.getDeclaredMethod("newProcess",
                String[].class, String[].class, String.class);
        m.setAccessible(true);
        return (Process) m.invoke(null, cmd, env, dir);
    }

    private static String shizukuExec(String shell) throws Exception {
        Process p = shizukuProcess(new String[]{"/system/bin/sh", "-c", shell}, null,
                "/data/local/tmp");
        String out = readAll(p.getInputStream());
        int rc = p.waitFor();
        if (rc != 0) {
            String err = readAll(p.getErrorStream());
            if (!err.isEmpty()) out = out + err;
        }
        return out;
    }

    private static String readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        in.close();
        return bos.toString("UTF-8");
    }

    private void pushAsset(String assetName, String remotePath) throws Exception {
        Exception last = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            InputStream in = null;
            Process p = null;
            try {
                String tmp = remotePath + ".part";
                shizukuExec("rm -f " + tmp + " 2>/dev/null");
                in = getAssets().open(assetName);
                p = shizukuProcess(new String[]{"/system/bin/sh", "-c",
                        "cat > " + tmp}, null, REMOTE_DIR);
                OutputStream out = p.getOutputStream();
                byte[] buf = new byte[32768];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                out.flush();
                out.close();
                in.close();
                in = null;
                int rc = p.waitFor();
                if (rc != 0) throw new IOException("cat rc=" + rc);
                String mv = shizukuExec("mv -f " + tmp + " " + remotePath
                        + " 2>/dev/null && echo PUSH_OK || echo PUSH_FAIL");
                if (!mv.contains("PUSH_OK")) throw new IOException("rename failed");
                return;
            } catch (Exception e) {
                last = e;
                try { if (in != null) in.close(); } catch (Throwable ignored) {}
                try { if (p != null) p.destroy(); } catch (Throwable ignored) {}
                Thread.sleep(200);
            }
        }
        throw new IOException(assetName + ": " + last);
    }
}
