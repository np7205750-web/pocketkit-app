package com.pocketkit.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;

/** 全局配色与常用绘制工具。 */
public final class Theme {

    public static final int BG = Color.parseColor("#0F1115");
    public static final int CARD = Color.parseColor("#191C22");
    public static final int CARD_PRESSED = Color.parseColor("#232833");
    public static final int FIELD = Color.parseColor("#12151A");
    public static final int STROKE = Color.parseColor("#262B34");
    public static final int TEXT = Color.parseColor("#ECEFF4");
    public static final int TEXT_DIM = Color.parseColor("#8E97A6");
    public static final int ACCENT = Color.parseColor("#4ADE80");
    public static final int ACCENT_DEEP = Color.parseColor("#1F3D2E");
    public static final int DANGER = Color.parseColor("#F87171");
    public static final int WARN = Color.parseColor("#FBBF24");

    private Theme() {
    }

    public static int dp(Context c, float value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                c.getResources().getDisplayMetrics());
    }

    public static GradientDrawable round(Context c, int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(color);
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    public static GradientDrawable round(Context c, int color, float radiusDp, int strokeColor) {
        GradientDrawable d = round(c, color, radiusDp);
        d.setStroke(dp(c, 1), strokeColor);
        return d;
    }

    public static StateListDrawable states(Context c, int normal, int pressed, float radiusDp) {
        StateListDrawable d = new StateListDrawable();
        d.addState(new int[]{android.R.attr.state_pressed}, round(c, pressed, radiusDp));
        d.addState(new int[]{}, round(c, normal, radiusDp));
        return d;
    }

    public static StateListDrawable states(Context c, int normal, int pressed, float radiusDp,
                                           int strokeColor) {
        StateListDrawable d = new StateListDrawable();
        d.addState(new int[]{android.R.attr.state_pressed},
                round(c, pressed, radiusDp, strokeColor));
        d.addState(new int[]{}, round(c, normal, radiusDp, strokeColor));
        return d;
    }

    public static ColorStateList tint(int color) {
        return ColorStateList.valueOf(color);
    }

    /** 状态栏高度，取不到时退回 24dp。 */
    public static int statusBarHeight(Context c) {
        int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (id > 0) {
            int h = c.getResources().getDimensionPixelSize(id);
            if (h > 0) return h;
        }
        return dp(c, 24);
    }
}
