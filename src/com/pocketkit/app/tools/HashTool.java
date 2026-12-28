package com.pocketkit.app.tools;

import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.pocketkit.app.MainActivity;
import com.pocketkit.app.Theme;
import com.pocketkit.app.Tool;
import com.pocketkit.app.Ui;
import com.pocketkit.app.core.Digests;

/** 摘要计算：一次给出四种常用算法结果。 */
public class HashTool extends Tool {

    private static final String[] ALGOS = {
            Digests.MD5, Digests.SHA1, Digests.SHA256, Digests.SHA512
    };

    @Override
    public String id() {
        return "hash";
    }

    @Override
    public String title() {
        return "摘要计算";
    }

    @Override
    public String subtitle() {
        return "MD5 / SHA-1 / SHA-256 / SHA-512";
    }

    /**
     * 摘要结果的十六进制位数：对空串算一次，取真实输出长度。
     * 这样加新算法不用改数字，也不会再出现按算法名字长度 ×8 推算的错
     * （那样会把 MD5 标成 24 位、SHA-256 与 SHA-512 都标成 56 位）。
     */
    private int hexLength(String algorithm) {
        try {
            return Digests.of(algorithm, "").length();
        } catch (RuntimeException e) {
            return 0;
        }
    }

    @Override
    public View createView(final MainActivity host) {
        final LinearLayout col = Ui.column(host);

        LinearLayout inCard = Ui.card(host);
        inCard.addView(Ui.text(host, "输入文本（按 UTF-8 编码）", 11f, Theme.TEXT_DIM, true));
        final EditText input = Ui.input(host, "在这里输入或粘贴文本", 3);
        Ui.add(inCard, input, Theme.dp(host, 10));
        col.addView(inCard);

        final TextView calcBtn = Ui.button(host, "计算摘要", true);
        final TextView clearBtn = Ui.button(host, "清空", false);
        LinearLayout btnRow = Ui.row(host);
        calcBtn.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clearLp.leftMargin = Theme.dp(host, 10);
        clearBtn.setLayoutParams(clearLp);
        btnRow.addView(calcBtn);
        btnRow.addView(clearBtn);
        Ui.add(col, btnRow, Theme.dp(host, 12));

        LinearLayout outCard = Ui.card(host);
        outCard.addView(Ui.text(host, "计算结果 · 点击可复制", 11f, Theme.TEXT_DIM, true));

        final TextView[] values = new TextView[ALGOS.length];
        for (int i = 0; i < ALGOS.length; i++) {
            final int index = i;

            LinearLayout block = Ui.column(host);
            LinearLayout head = Ui.row(host);
            head.addView(Ui.text(host, ALGOS[i], 12.5f, Theme.ACCENT, true),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            head.addView(Ui.text(host, hexLength(ALGOS[i]) + " 位十六进制", 10.5f,
                    Theme.TEXT_DIM));
            block.addView(head);

            TextView value = Ui.mono(host, "—", 11.5f, Theme.TEXT);
            value.setTextIsSelectable(true);
            value.setLineSpacing(Theme.dp(host, 3), 1f);
            Ui.add(block, value, Theme.dp(host, 6));
            values[i] = value;

            block.setClickable(true);
            block.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String text = values[index].getText().toString();
                    if (!"—".equals(text)) Ui.copy(host, text);
                }
            });

            Ui.add(outCard, block, i == 0 ? Theme.dp(host, 12) : Theme.dp(host, 14));
            if (i < ALGOS.length - 1) {
                Ui.add(outCard, Ui.divider(host), Theme.dp(host, 14));
            }
        }
        Ui.add(col, outCard, Theme.dp(host, 12));

        TextView note = Ui.text(host,
                "MD5 与 SHA-1 已不适合用于口令存储或签名，仅建议用于文件校验等非安全场景。",
                11.5f, Theme.TEXT_DIM);
        note.setLineSpacing(Theme.dp(host, 4), 1f);
        Ui.add(col, note, Theme.dp(host, 14));

        calcBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = input.getText().toString();
                for (int i = 0; i < ALGOS.length; i++) {
                    values[i].setText(Digests.of(ALGOS[i], text));
                }
            }
        });

        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                input.setText("");
                for (TextView value : values) {
                    value.setText("—");
                }
            }
        });

        if (input.getText().length() == 0) {
            for (TextView value : values) {
                value.setText("—");
            }
        }
        return col;
    }
}
