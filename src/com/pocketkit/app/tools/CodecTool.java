package com.pocketkit.app.tools;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.pocketkit.app.MainActivity;
import com.pocketkit.app.Theme;
import com.pocketkit.app.Tool;
import com.pocketkit.app.Ui;
import com.pocketkit.app.core.Codecs;

/** Base64 / URL / Hex 编解码。 */
public class CodecTool extends Tool {

    private static final int MODE_BASE64 = 0;
    private static final int MODE_URL = 1;
    private static final int MODE_HEX = 2;

    @Override
    public String id() {
        return "codec";
    }

    @Override
    public String title() {
        return "编码转换";
    }

    @Override
    public String subtitle() {
        return "Base64 · URL · 十六进制";
    }

    @Override
    public View createView(final MainActivity host) {
        final LinearLayout col = Ui.column(host);
        final int[] mode = {MODE_BASE64};

        LinearLayout inCard = Ui.card(host);
        inCard.addView(Ui.text(host, "输入文本（UTF-8）", 11f, Theme.TEXT_DIM, true));
        final EditText input = Ui.input(host, "在这里输入或粘贴文本", 3);
        Ui.add(inCard, input, Theme.dp(host, 10));
        col.addView(inCard);

        // 模式选择
        final TextView chipB64 = Ui.chip(host, "Base64");
        final TextView chipUrl = Ui.chip(host, "URL");
        final TextView chipHex = Ui.chip(host, "十六进制");
        final TextView[] chips = {chipB64, chipUrl, chipHex};
        LinearLayout chipRow = Ui.row(host);
        for (int i = 0; i < chips.length; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = Theme.dp(host, 8);
            chipRow.addView(chips[i], lp);
        }
        Ui.add(col, chipRow, Theme.dp(host, 12));

        final TextView encodeBtn = Ui.button(host, "编码", true);
        final TextView decodeBtn = Ui.button(host, "解码", false);
        LinearLayout btnRow = Ui.row(host);
        encodeBtn.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams decodeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        decodeLp.leftMargin = Theme.dp(host, 10);
        decodeBtn.setLayoutParams(decodeLp);
        btnRow.addView(encodeBtn);
        btnRow.addView(decodeBtn);
        Ui.add(col, btnRow, Theme.dp(host, 12));

        // 结果
        LinearLayout outCard = Ui.card(host);
        LinearLayout outHead = Ui.row(host);
        final TextView outTitle = Ui.text(host, "结果", 11f, Theme.TEXT_DIM, true);
        outHead.addView(outTitle, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView copyBtn = Ui.text(host, "复制", 12f, Theme.ACCENT, true);
        outHead.addView(copyBtn);
        outCard.addView(outHead);

        final TextView output = Ui.mono(host, "—", 13f, Theme.TEXT);
        output.setTextIsSelectable(true);
        output.setLineSpacing(Theme.dp(host, 4), 1f);
        Ui.add(outCard, output, Theme.dp(host, 10));
        Ui.add(col, outCard, Theme.dp(host, 12));

        TextView note = Ui.text(host,
                "URL 模式按 application/x-www-form-urlencoded 规则处理，空格会编码为 +。Base64 默认标准字母表，解码时也接受 base64url 的 - 与 _。",
                11.5f, Theme.TEXT_DIM);
        note.setLineSpacing(Theme.dp(host, 4), 1f);
        Ui.add(col, note, Theme.dp(host, 14));

        // 交互
        final Runnable refreshChips = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < chips.length; i++) {
                    Ui.setChipSelected(chips[i], i == mode[0], host);
                }
                output.setText("—");
                output.setTextColor(Theme.TEXT);
            }
        };

        View.OnClickListener chipClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (v == chipB64) mode[0] = MODE_BASE64;
                else if (v == chipUrl) mode[0] = MODE_URL;
                else mode[0] = MODE_HEX;
                refreshChips.run();
            }
        };
        chipB64.setOnClickListener(chipClick);
        chipUrl.setOnClickListener(chipClick);
        chipHex.setOnClickListener(chipClick);

        encodeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = input.getText().toString();
                try {
                    String result;
                    if (mode[0] == MODE_BASE64) {
                        result = Codecs.base64Encode(text);
                    } else if (mode[0] == MODE_URL) {
                        result = Codecs.urlEncode(text);
                    } else {
                        result = Codecs.hexEncode(text);
                    }
                    output.setTextColor(Theme.TEXT);
                    output.setText(result);
                } catch (RuntimeException e) {
                    output.setTextColor(Theme.DANGER);
                    output.setText("编码失败：" + e.getMessage());
                }
            }
        });

        decodeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = input.getText().toString();
                try {
                    String result;
                    if (mode[0] == MODE_BASE64) {
                        result = Codecs.base64Decode(text);
                    } else if (mode[0] == MODE_URL) {
                        result = Codecs.urlDecode(text);
                    } else {
                        result = Codecs.hexDecode(text);
                    }
                    output.setTextColor(Theme.TEXT);
                    output.setText(result.length() == 0 ? "（空字符串）" : result);
                } catch (RuntimeException e) {
                    output.setTextColor(Theme.DANGER);
                    output.setText("解码失败：" + e.getMessage());
                }
            }
        });

        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.copy(host, output.getText().toString());
            }
        });

        output.setGravity(Gravity.START);
        refreshChips.run();
        return col;
    }
}
