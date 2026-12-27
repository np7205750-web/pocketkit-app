package com.pocketkit.app;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** 纯代码构建界面的小工具集。 */
public final class Ui {

    private Ui() {
    }

    public static TextView text(Context c, CharSequence s, float sizeSp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        return t;
    }

    public static TextView text(Context c, CharSequence s, float sizeSp, int color, boolean bold) {
        TextView t = text(c, s, sizeSp, color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    public static TextView mono(Context c, CharSequence s, float sizeSp, int color) {
        TextView t = text(c, s, sizeSp, color);
        t.setTypeface(Typeface.MONOSPACE);
        return t;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = column(c);
        l.setBackground(Theme.round(c, Theme.CARD, 16, Theme.STROKE));
        int p = Theme.dp(c, 16);
        l.setPadding(p, p, p, p);
        return l;
    }

    public static LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    public static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static void margin(View v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams p = v.getLayoutParams();
        if (p instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) p).setMargins(l, t, r, b);
        }
    }

    public static View spacer(Context c, float heightDp) {
        View v = new View(c);
        v.setLayoutParams(lp(1, Theme.dp(c, heightDp)));
        return v;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(Theme.STROKE);
        v.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, Theme.dp(c, 1)));
        return v;
    }

    public static TextView button(Context c, CharSequence label, boolean primary) {
        TextView b = text(c, label, 14f, primary ? 0xFF0B1410 : Theme.TEXT, true);
        b.setGravity(Gravity.CENTER);
        int ph = Theme.dp(c, 18);
        int pv = Theme.dp(c, 12);
        b.setPadding(ph, pv, ph, pv);
        if (primary) {
            b.setBackground(Theme.states(c, Theme.ACCENT, 0xFF3ACB70, 12));
        } else {
            b.setBackground(Theme.states(c, Theme.CARD, Theme.CARD_PRESSED, 12, Theme.STROKE));
        }
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    public static EditText input(Context c, CharSequence hint, int minLines) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setHintTextColor(Theme.TEXT_DIM);
        e.setTextColor(Theme.TEXT);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        e.setTypeface(Typeface.MONOSPACE);
        e.setBackground(Theme.round(c, Theme.FIELD, 12, Theme.STROKE));
        int p = Theme.dp(c, 12);
        e.setPadding(p, p, p, p);
        e.setGravity(Gravity.TOP | Gravity.START);
        e.setMinLines(minLines);
        e.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        return e;
    }

    public static CheckBox check(Context c, CharSequence label, boolean checked) {
        CheckBox b = new CheckBox(c);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        b.setTextColor(Theme.TEXT);
        b.setChecked(checked);
        b.setButtonTintList(Theme.tint(Theme.ACCENT));
        int p = Theme.dp(c, 2);
        b.setPadding(p, p, p, p);
        return b;
    }

    /** 可选中的标签按钮（单选用）。 */
    public static TextView chip(Context c, CharSequence label) {
        TextView t = text(c, label, 13f, Theme.TEXT_DIM);
        t.setGravity(Gravity.CENTER);
        int ph = Theme.dp(c, 16);
        int pv = Theme.dp(c, 8);
        t.setPadding(ph, pv, ph, pv);
        t.setClickable(true);
        t.setBackground(Theme.states(c, Theme.FIELD, Theme.CARD_PRESSED, 10, Theme.STROKE));
        return t;
    }

    public static void setChipSelected(TextView chip, boolean selected, Context c) {
        chip.setTextColor(selected ? 0xFF0B1410 : Theme.TEXT_DIM);
        chip.setBackground(selected
                ? Theme.states(c, Theme.ACCENT, 0xFF3ACB70, 10)
                : Theme.states(c, Theme.FIELD, Theme.CARD_PRESSED, 10, Theme.STROKE));
    }

    public static void copy(Context c, String text) {
        if (TextUtils.isEmpty(text)) {
            Toast.makeText(c, "没有可复制的内容", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null) return;
        cm.setPrimaryClip(ClipData.newPlainText("pocketkit", text));
        Toast.makeText(c, "已复制", Toast.LENGTH_SHORT).show();
    }

    public static int px(Context c, float dp) {
        return Theme.dp(c, dp);
    }

    /** 以「满宽 + 上边距」加入父容器，省去反复写 LayoutParams。 */
    public static void add(LinearLayout parent, View child, int topMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMarginPx;
        parent.addView(child, lp);
    }
}
