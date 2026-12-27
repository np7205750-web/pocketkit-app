package com.pocketkit.app.tools;

import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import com.pocketkit.app.MainActivity;
import com.pocketkit.app.Theme;
import com.pocketkit.app.Tool;
import com.pocketkit.app.Ui;
import com.pocketkit.app.core.Passwords;

import java.security.SecureRandom;
import java.util.Locale;

/** 口令生成：长度、字符集、排除易混字符、实时熵与强度。 */
public class PasswordTool extends Tool {

    private static final int MIN_LEN = 6;
    private static final int MAX_LEN = 64;

    @Override
    public String id() {
        return "password";
    }

    @Override
    public String title() {
        return "口令生成";
    }

    @Override
    public String subtitle() {
        return "本地安全随机源，长度与字符集可调";
    }

    @Override
    public View createView(final MainActivity host) {
        final Passwords.Options opt = new Passwords.Options();
        final SecureRandom rnd = new SecureRandom();
        final LinearLayout col = Ui.column(host);
        final int gap = Theme.dp(host, 12);

        // ---------- 结果 ----------
        LinearLayout outCard = Ui.card(host);
        outCard.setBackground(Theme.round(host, Theme.ACCENT_DEEP, 16, 0xFF2B5540));
        outCard.addView(Ui.text(host, "生成结果", 11f, Theme.ACCENT, true));

        final TextView out = Ui.mono(host, "", 18f, Theme.TEXT);
        out.setTextIsSelectable(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            out.setLetterSpacing(0.04f);
        }
        Ui.add(outCard, out, Theme.dp(host, 10));

        final TextView strength = Ui.text(host, "", 12.5f, Theme.TEXT_DIM, true);
        final TextView bits = Ui.text(host, "", 11.5f, Theme.TEXT_DIM);
        bits.setGravity(Gravity.END);
        LinearLayout strengthRow = Ui.row(host);
        strengthRow.addView(strength, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        strengthRow.addView(bits);
        Ui.add(outCard, strengthRow, Theme.dp(host, 16));

        final ProgressBar bar = new ProgressBar(host, null,
                android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            bar.setProgressBackgroundTintList(Theme.tint(0xFF2A303B));
        }
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Theme.dp(host, 6));
        barLp.topMargin = Theme.dp(host, 9);
        outCard.addView(bar, barLp);

        final TextView regenBtn = Ui.button(host, "重新生成", true);
        final TextView copyBtn = Ui.button(host, "复制", false);
        LinearLayout btnRow = Ui.row(host);
        regenBtn.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        copyLp.leftMargin = Theme.dp(host, 10);
        copyBtn.setLayoutParams(copyLp);
        btnRow.addView(regenBtn);
        btnRow.addView(copyBtn);
        Ui.add(outCard, btnRow, Theme.dp(host, 16));
        col.addView(outCard);

        // ---------- 长度 ----------
        LinearLayout lenCard = Ui.card(host);
        LinearLayout lenRow = Ui.row(host);
        lenRow.addView(Ui.text(host, "长度", 14f, Theme.TEXT, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView lenValue = Ui.text(host, String.valueOf(opt.length), 15f,
                Theme.ACCENT, true);
        lenRow.addView(lenValue);
        lenCard.addView(lenRow);

        final SeekBar seek = new SeekBar(host);
        seek.setMax(MAX_LEN - MIN_LEN);
        seek.setProgress(opt.length - MIN_LEN);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            seek.setProgressTintList(Theme.tint(Theme.ACCENT));
            seek.setThumbTintList(Theme.tint(Theme.ACCENT));
        }
        Ui.add(lenCard, seek, Theme.dp(host, 10));
        Ui.add(col, lenCard, gap);

        // ---------- 字符集 ----------
        LinearLayout optCard = Ui.card(host);
        optCard.addView(Ui.text(host, "字符集", 11f, Theme.TEXT_DIM, true));

        final CheckBox cbLower = Ui.check(host, "小写字母 a-z", opt.lower);
        final CheckBox cbUpper = Ui.check(host, "大写字母 A-Z", opt.upper);
        final CheckBox cbDigit = Ui.check(host, "数字 0-9", opt.digits);
        final CheckBox cbSymbol = Ui.check(host, "符号 !@#$%", opt.symbols);
        final CheckBox cbAmbig = Ui.check(host, "排除易混字符 0 O 1 l I", opt.avoidAmbiguous);
        final CheckBox cbEach = Ui.check(host, "每个字符集至少出现一次", opt.requireEach);
        Ui.add(optCard, cbLower, Theme.dp(host, 8));
        Ui.add(optCard, cbUpper, Theme.dp(host, 2));
        Ui.add(optCard, cbDigit, Theme.dp(host, 2));
        Ui.add(optCard, cbSymbol, Theme.dp(host, 2));
        View divider = Ui.divider(host);
        Ui.add(optCard, divider, Theme.dp(host, 10));
        Ui.add(optCard, cbAmbig, Theme.dp(host, 10));
        Ui.add(optCard, cbEach, Theme.dp(host, 2));
        Ui.add(col, optCard, gap);

        TextView note = Ui.text(host, "使用系统 SecureRandom 生成；结果只存在于当前页面，不写入磁盘、不上传网络。",
                11.5f, Theme.TEXT_DIM);
        note.setLineSpacing(Theme.dp(host, 4), 1f);
        Ui.add(col, note, Theme.dp(host, 16));

        // ---------- 逻辑 ----------
        final Runnable regenerate = new Runnable() {
            @Override
            public void run() {
                String pwd;
                try {
                    pwd = Passwords.generate(opt, rnd);
                } catch (IllegalArgumentException e) {
                    out.setText("—");
                    strength.setText(e.getMessage());
                    strength.setTextColor(Theme.DANGER);
                    bits.setText("");
                    bar.setProgress(0);
                    return;
                }
                out.setText(pwd);
                int size = opt.alphabet().length();
                double entropy = Passwords.entropyBits(pwd.length(), size);
                int level = Passwords.strengthLevel(entropy);
                strength.setText("强度 " + Passwords.strengthLabel(level));
                strength.setTextColor(levelColor(level));
                bits.setText(String.format(Locale.US, "约 %.1f bit · 字符集 %d", entropy, size));
                bar.setProgress((int) Math.min(100L, Math.round(entropy)));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    bar.setProgressTintList(Theme.tint(levelColor(level)));
                }
            }
        };

        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar2, int progress, boolean fromUser) {
                opt.length = MIN_LEN + progress;
                lenValue.setText(String.valueOf(opt.length));
                if (fromUser) regenerate.run();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar2) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar2) {
            }
        });

        cbLower.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                opt.lower = cbLower.isChecked();
                regenerate.run();
            }
        });
        cbUpper.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                opt.upper = cbUpper.isChecked();
                regenerate.run();
            }
        });
        cbDigit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                opt.digits = cbDigit.isChecked();
                regenerate.run();
            }
        });
        cbSymbol.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                opt.symbols = cbSymbol.isChecked();
                regenerate.run();
            }
        });
        cbAmbig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                opt.avoidAmbiguous = cbAmbig.isChecked();
                regenerate.run();
            }
        });
        cbEach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                opt.requireEach = cbEach.isChecked();
                regenerate.run();
            }
        });

        regenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                regenerate.run();
            }
        });
        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.copy(host, out.getText().toString());
            }
        });

        regenerate.run();
        return col;
    }

    private static int levelColor(int level) {
        switch (level) {
            case 0:
                return Theme.DANGER;
            case 1:
                return Theme.WARN;
            default:
                return Theme.ACCENT;
        }
    }
}
