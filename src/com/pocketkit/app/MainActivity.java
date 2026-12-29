package com.pocketkit.app;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.pocketkit.app.tools.CodecTool;
import com.pocketkit.app.tools.HashTool;
import com.pocketkit.app.tools.PasswordTool;

/** 唯一 Activity：首页列表 + 工具页，纯代码布局。 */
public class MainActivity extends Activity {

    public static final String REPO = "github.com/np7205750-web/pocketkit-app";

    /**
     * 版本号从系统里读安装包的 versionName，不再手写常量。
     * 之前这里是 "0.1.0" 的硬编码，发到 1.0.0 之后界面底部还写着 v0.1.0。
     */
    public String version() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    private final Tool[] tools = {
            new PasswordTool(),
            new HashTool(),
            new CodecTool()
    };

    private FrameLayout root;
    private Tool current;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(Theme.BG));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().addFlags(android.view.WindowManager.LayoutParams
                    .FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(Theme.BG);
            getWindow().setNavigationBarColor(Theme.BG);
        }
        root = new FrameLayout(this);
        root.setBackgroundColor(Theme.BG);
        setContentView(root);
        showHome(false);
    }

    // ---------- 页面切换 ----------

    public void showHome(boolean animate) {
        current = null;
        View page = buildHome();
        swap(page, animate, -1);
    }

    public void openTool(Tool tool) {
        current = tool;
        View page = buildToolPage(tool);
        swap(page, true, 1);
    }

    private void swap(View page, boolean animate, int direction) {
        root.removeAllViews();
        root.addView(page, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (!animate) return;
        int shift = Theme.dp(this, 18) * (direction < 0 ? -1 : 1);
        page.setAlpha(0f);
        page.setTranslationX(shift);
        page.animate().alpha(1f).translationX(0f).setDuration(180).start();
    }

    @Override
    public void onBackPressed() {
        if (current != null) {
            showHome(true);
        } else {
            super.onBackPressed();
        }
    }

    // ---------- 首页 ----------

    private View buildHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout col = Ui.column(this);
        int pad = Theme.dp(this, 20);
        col.setPadding(pad, Theme.statusBarHeight(this) + Theme.dp(this, 26), pad, Theme.dp(this, 34));
        scroll.addView(col, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout titleRow = Ui.row(this);
        titleRow.addView(Ui.text(this, "PocketKit", 30f, Theme.TEXT, true));
        TextView dot = Ui.text(this, "·", 30f, Theme.ACCENT, true);
        dot.setPadding(Theme.dp(this, 8), 0, Theme.dp(this, 8), 0);
        titleRow.addView(dot);
        titleRow.addView(Ui.text(this, "口袋工具", 17f, Theme.TEXT_DIM, false));
        col.addView(titleRow);

        TextView sub = Ui.text(this, "离线可用 · 不联网 · 不申请任何权限", 12.5f, Theme.TEXT_DIM);
        sub.setPadding(0, Theme.dp(this, 10), 0, 0);
        col.addView(sub);

        View line = Ui.divider(this);
        LinearLayout.LayoutParams lineLp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,
                Theme.dp(this, 1));
        lineLp.topMargin = Theme.dp(this, 22);
        col.addView(line, lineLp);

        for (final Tool tool : tools) {
            LinearLayout card = Ui.column(this);
            card.setBackground(Theme.states(this, Theme.CARD, Theme.CARD_PRESSED, 16,
                    Theme.STROKE));
            int p = Theme.dp(this, 16);
            card.setPadding(p, p, Theme.dp(this, 12), p);

            LinearLayout row = Ui.row(this);
            LinearLayout left = Ui.column(this);
            left.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            left.addView(Ui.text(this, tool.title(), 16.5f, Theme.TEXT, true));
            TextView desc = Ui.text(this, tool.subtitle(), 12.5f, Theme.TEXT_DIM);
            desc.setPadding(0, Theme.dp(this, 6), 0, 0);
            left.addView(desc);
            row.addView(left);

            TextView arrow = Ui.text(this, "›", 22f, Theme.TEXT_DIM, false);
            arrow.setPadding(Theme.dp(this, 8), 0, Theme.dp(this, 2), 0);
            row.addView(arrow);

            card.addView(row);
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openTool(tool);
                }
            });

            LinearLayout.LayoutParams lp = Ui.matchWrap();
            lp.topMargin = Theme.dp(this, 12);
            col.addView(card, lp);
        }

        TextView footer = Ui.text(this, "v" + version() + " · Apache License 2.0\n© 2026 np7205750-web\n" + REPO,
                11.5f, Theme.TEXT_DIM);
        footer.setGravity(android.view.Gravity.CENTER);
        footer.setLineSpacing(Theme.dp(this, 4), 1f);
        LinearLayout.LayoutParams fLp = Ui.matchWrap();
        fLp.topMargin = Theme.dp(this, 30);
        col.addView(footer, fLp);

        return scroll;
    }

    // ---------- 工具页 ----------

    private View buildToolPage(Tool tool) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout col = Ui.column(this);
        int pad = Theme.dp(this, 20);
        col.setPadding(pad, Theme.statusBarHeight(this) + Theme.dp(this, 10), pad,
                Theme.dp(this, 34));
        scroll.addView(col, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView back = Ui.text(this, "‹ 返回", 14f, Theme.ACCENT, false);
        back.setPadding(0, Theme.dp(this, 8), Theme.dp(this, 16), Theme.dp(this, 8));
        back.setClickable(true);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showHome(true);
            }
        });
        col.addView(back);

        TextView title = Ui.text(this, tool.title(), 23f, Theme.TEXT, true);
        LinearLayout.LayoutParams tLp = Ui.matchWrap();
        tLp.topMargin = Theme.dp(this, 10);
        col.addView(title, tLp);

        TextView sub = Ui.text(this, tool.subtitle(), 12.5f, Theme.TEXT_DIM);
        sub.setPadding(0, Theme.dp(this, 7), 0, 0);
        col.addView(sub);

        View content = tool.createView(this);
        LinearLayout.LayoutParams cLp = Ui.matchWrap();
        cLp.topMargin = Theme.dp(this, 18);
        col.addView(content, cLp);

        return scroll;
    }
}
