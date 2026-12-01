package com.pico4.regionswitch;

import android.app.*;
import android.os.*;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.UUID;

/** A normal sandboxed panel: no root permission, network listener or executable IPC input. */
public final class MainActivity extends Activity {
    private File channel;
    private TextView current, phase, detail;
    private RegionOption cn, global;
    private ActionButton recover, upgrade, initialize, uninstall;
    private Pill status;
    private StatusDot phaseDot;
    private AmbientView ambient;
    private final Handler handler = new Handler();
    private long waitingUntil;
    private final Runnable poll = new Runnable() {
        public void run() { refresh(); handler.postDelayed(this, 1000); }
    };
    private int dp(float n) { return Ui.dp(this, n); }
    private LinearLayout.LayoutParams matchWrap(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(top); return lp;
    }
    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(22), dp(20), dp(22), dp(22)); card.setBackground(Ui.card(this)); return card;
    }
    private View iconTile(int glyph, int tone, int sizeDp, int iconDp) {
        FrameLayout tile = new FrameLayout(this);
        boolean neutral = tone == Ui.NEUTRAL;
        tile.setBackground(neutral ? Ui.rounded(Ui.INSET, Ui.INSET_STROKE, Ui.dpf(this, sizeDp * 0.3f), Ui.hair(this)) : Ui.tile(this, tone, sizeDp * 0.3f));
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(new Glyph(glyph, dp(iconDp), neutral ? Ui.TEXT_2 : Ui.soft(tone, 0.25f), neutral ? Ui.ACCENT : tone));
        tile.addView(iv, new FrameLayout.LayoutParams(dp(iconDp), dp(iconDp), Gravity.CENTER));
        tile.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return tile;
    }
    private View sectionLabel(String title, TextView hint) {
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.setPadding(dp(4), 0, dp(4), 0);
        col.addView(Ui.text(this, title, 22, Ui.TEXT_1, Ui.SERIF));
        hint.setSingleLine(true); hint.setEllipsize(TextUtils.TruncateAt.END); col.addView(hint, matchWrap(3));
        return col;
    }
    private void dialog(int glyph, int tone, String title, String message, String confirm, boolean danger, Runnable action) {
        new ConfirmDialog(this, glyph, tone, title, message, confirm, danger, action).show();
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        channel = new File(createDeviceProtectedStorageContext().getFilesDir(), "control"); channel.mkdirs();
        FrameLayout frame = new FrameLayout(this);
        ambient = new AmbientView(this); frame.addView(ambient, new FrameLayout.LayoutParams(-1, -1));
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER); frame.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout center = new FrameLayout(this); scroll.addView(center, new ViewGroup.LayoutParams(-1, -2));
        MaxWidthLinearLayout page = new MaxWidthLinearLayout(this, 1040); page.setPadding(dp(32), dp(28), dp(32), dp(30));
        center.addView(page, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_HORIZONTAL));

        LinearLayout header = new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout logo = new FrameLayout(this);
        logo.setBackground(Ui.rounded(Ui.SURFACE, Ui.alpha(Ui.ACCENT, 0x48), Ui.dpf(this, 16), Ui.hair(this)));
        ImageView mark = new ImageView(this); mark.setImageDrawable(new Glyph(Glyph.GLOBE, dp(32), Ui.TEXT_1, Ui.ACCENT));
        logo.addView(mark, new FrameLayout.LayoutParams(dp(32), dp(32), Gravity.CENTER));
        header.addView(logo, new LinearLayout.LayoutParams(dp(54), dp(54)));
        LinearLayout titles = new LinearLayout(this); titles.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1); tlp.leftMargin = dp(16); header.addView(titles, tlp);
        TextView title = Ui.text(this, "区域切换", 28, Ui.TEXT_1, Ui.SERIF); title.setSingleLine(true); titles.addView(title);
        TextView sub = Ui.text(this, "切换八个区域应用 · 两区数据分别保留 · 底层属性保持", 14, Ui.TEXT_2, Ui.REGULAR);
        sub.setSingleLine(true); sub.setEllipsize(TextUtils.TruncateAt.END); titles.addView(sub, matchWrap(2));
        status = new Pill(this, 15, 18, 48);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2); slp.leftMargin = dp(12); header.addView(status, slp);
        page.addView(header, matchWrap(0));

        current = Ui.text(this, "正在连接本地模块…", 13.5f, Ui.TEXT_3, Ui.REGULAR);
        page.addView(sectionLabel("选择区域", current), matchWrap(32));
        LinearLayout choices = new LinearLayout(this);
        cn = new RegionOption(this, "国区", "region=cn", "中国大陆版应用与国区数据银行。");
        global = new RegionOption(this, "全球区", "region=global", "海外版应用与独立的全球区数据。");
        cn.setOnClickListener(v -> confirm("cn"));
        global.setOnClickListener(v -> confirm("global"));
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, -1, 1); a.rightMargin = dp(7);
        LinearLayout.LayoutParams b = new LinearLayout.LayoutParams(0, -1, 1); b.leftMargin = dp(7);
        choices.addView(cn, a); choices.addView(global, b); page.addView(choices, matchWrap(14));

        page.addView(sectionLabel("操作状态", Ui.text(this, "模块在后台执行，面板关闭后仍会继续", 13, Ui.TEXT_3, Ui.REGULAR)), matchWrap(32));
        LinearLayout progress = card();
        LinearLayout head = new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(iconTile(Glyph.PULSE, Ui.NEUTRAL, 40, 20));
        phase = Ui.text(this, "", 17, Ui.TEXT_1, Ui.MEDIUM);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, -2, 1); plp.leftMargin = dp(14); head.addView(phase, plp);
        phaseDot = new StatusDot(this, 18); head.addView(phaseDot);
        progress.addView(head, matchWrap(0));
        detail = Ui.text(this, "", 14, Ui.TEXT_2, Ui.MONO); detail.setTextIsSelectable(true); detail.setLineSpacing(Ui.dpf(this, 3), 1f);
        detail.setMinHeight(dp(64)); detail.setPadding(dp(16), dp(12), dp(16), dp(12));
        detail.setBackground(Ui.rounded(Ui.INSET, Ui.INSET_STROKE, Ui.dpf(this, 12), Ui.hair(this)));
        progress.addView(detail, matchWrap(16));
        upgrade = new ActionButton(this, Glyph.LAYERS, "完成八组件升级", ActionButton.PRIMARY);
        upgrade.setOnClickListener(v -> dialog(Glyph.LAYERS, Ui.ACCENT, "升级八组件管理",
            "保留当前区域及七个应用的数据。现有国区体感数据归入国区银行，全球体感使用独立数据；Matrix和商店版本保持。",
            "开始升级", false, () -> request("upgrade", "")));
        progress.addView(upgrade, matchWrap(14)); upgrade.setVisibility(View.GONE);
        initialize = new ActionButton(this, Glyph.CHECK, "验证首次安装", ActionButton.PRIMARY);
        initialize.setOnClickListener(v -> request("recover-install", ""));
        progress.addView(initialize, matchWrap(14)); initialize.setVisibility(View.GONE);
        recover = new ActionButton(this, Glyph.RESTORE, "恢复未完成的切换", ActionButton.PRIMARY);
        recover.setOnClickListener(v -> dialog(Glyph.RESTORE, Ui.AMBER, "恢复切换", "将恢复原区域的应用和数据，不会清空数据。",
            "开始恢复", false, () -> request("recover", "")));
        progress.addView(recover, matchWrap(14)); recover.setVisibility(View.GONE);
        page.addView(progress, matchWrap(14));

        page.addView(sectionLabel("维护", Ui.text(this, "仅在准备移除模块时使用", 13, Ui.TEXT_3, Ui.REGULAR)), matchWrap(32));
        LinearLayout maintenance = card(); maintenance.setOrientation(LinearLayout.HORIZONTAL); maintenance.setGravity(Gravity.CENTER_VERTICAL);
        maintenance.addView(iconTile(Glyph.EXIT, Ui.DANGER, 40, 20));
        LinearLayout info = new LinearLayout(this); info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, -2, 1); ilp.leftMargin = dp(14); ilp.rightMargin = dp(14);
        maintenance.addView(info, ilp);
        info.addView(Ui.text(this, "准备卸载模块", 16, Ui.TEXT_1, Ui.MEDIUM));
        TextView hint = Ui.text(this, "先恢复完整国区并保留两区数据，再处理运动中心缓存。", 13.5f, Ui.TEXT_2, Ui.REGULAR);
        hint.setLineSpacing(Ui.dpf(this, 2), 1f); info.addView(hint, matchWrap(2));
        uninstall = new ActionButton(this, -1, "准备卸载…", ActionButton.DANGER);
        uninstall.setMinimumWidth(dp(140));
        uninstall.setOnClickListener(v -> dialog(Glyph.EXIT, Ui.DANGER, "准备卸载模块",
            "先恢复完整国区并保留两区数据，再处理运动中心缓存。完成后可在Magisk移除模块；此操作不会自动重启。",
            "准备卸载", true, () -> request("prepare-uninstall", "")));
        maintenance.addView(uninstall);
        page.addView(maintenance, matchWrap(14));

        TextView footer = Ui.text(this, "请先退出 VD。切换期间区域应用会重启，面板可重新打开查看结果。", 13, Ui.TEXT_3, Ui.REGULAR);
        footer.setGravity(Gravity.CENTER); page.addView(footer, matchWrap(28));
        TextView meta = Ui.text(this, "零权限面板 · 本地沙盒通道", 12, Ui.TEXT_3, Ui.MONO);
        meta.setGravity(Gravity.CENTER); meta.setLetterSpacing(0.04f); page.addView(meta, matchWrap(4));
        setContentView(frame); refresh();
    }
    private void confirm(String target) {
        dialog(Glyph.SWITCH, Ui.ACCENT, "切换到" + (target.equals("cn") ? "国区" : "全球区"),
            "将切换八个区域应用并恢复该区域的数据，底层区域属性保持。头显无需重启，请先退出 VD；开始后由模块在后台完成。",
            "开始切换", false, () -> request("switch", target));
    }
    private void request(String action, String target) {
        try {
            JSONObject value = new JSONObject().put("id", UUID.randomUUID().toString()).put("action", action).put("target", target);
            File next = new File(channel, "request.new");
            Files.write(next.toPath(), value.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(next.toPath(), new File(channel, "request.json").toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            if (action.equals("status")) return;
            waitingUntil = SystemClock.elapsedRealtime() + 4000; phase.setText("请求已提交，等待本地模块…");
            phaseDot.setState(Ui.AMBER, true); status.set("正在处理", Ui.AMBER, true); ambient.setAccent(Ui.AMBER);
            cn.setEnabled(false); global.setEnabled(false); recover.setEnabled(false); uninstall.setEnabled(false); upgrade.setEnabled(false); initialize.setEnabled(false);
        } catch (Exception e) { detail.setText("无法提交请求：" + e.getMessage()); }
    }
    private void refresh() {
        try {
            File file = new File(channel, "state.json");
            if (!file.isFile()) {
                cn.setEnabled(false); global.setEnabled(false); upgrade.setEnabled(false); uninstall.setEnabled(false); recover.setVisibility(View.GONE); initialize.setEnabled(false);
                status.set("正在连接模块", Ui.NEUTRAL, true); phaseDot.setState(Ui.NEUTRAL, true); return;
            }
            JSONObject state = new JSONObject(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
            String profile = state.optString("current"); boolean busy = state.optBoolean("busy");
            boolean pending = state.optBoolean("pending"), ready = state.optBoolean("ready");
            boolean needsUpgrade = state.optBoolean("upgrade_needed");
            boolean initial = state.optBoolean("initialization_pending");
            initialize.setVisibility(initial ? View.VISIBLE : View.GONE); initialize.setEnabled(initial && !busy);
            current.setText("当前区域：" + (profile.equals("cn") ? "国区" : profile.equals("global") ? "全球区" : "待恢复"));
            cn.setCurrent(profile.equals("cn")); global.setCurrent(profile.equals("global"));
            if (SystemClock.elapsedRealtime() < waitingUntil && !busy) return;
            phase.setText(state.optString("phase")); detail.setText(state.optString("message"));
            int tone = busy || initial || needsUpgrade ? Ui.AMBER : pending ? Ui.DANGER : ready ? Ui.SAGE : Ui.NEUTRAL;
            status.set(busy ? "正在处理" : pending ? "待恢复" : initial ? "首次安装待验证" : needsUpgrade ? "需要升级" : ready ? "模块就绪" : "模块未就绪", tone, busy);
            phaseDot.setState(tone, busy); ambient.setAccent(tone == Ui.SAGE || tone == Ui.NEUTRAL ? Ui.ACCENT : tone);
            cn.setEnabled(ready && !busy && !pending && !needsUpgrade && !profile.equals("cn"));
            global.setEnabled(ready && !busy && !pending && !needsUpgrade && !profile.equals("global"));
            upgrade.setVisibility(needsUpgrade && !initial ? View.VISIBLE : View.GONE); upgrade.setEnabled(ready && !busy && !pending);
            recover.setVisibility(pending ? View.VISIBLE : View.GONE); recover.setEnabled(!busy);
            uninstall.setEnabled(ready && !busy && !pending && !needsUpgrade);
        } catch (Exception e) { phase.setText("等待模块状态更新…"); }
    }
    @Override public void onResume() { super.onResume(); request("status", ""); handler.post(poll); }
    @Override public void onPause() { handler.removeCallbacks(poll); super.onPause(); }
}
