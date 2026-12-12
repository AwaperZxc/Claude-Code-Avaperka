package com.avaperka.code;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private LinearLayout messages;
    private EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#050505"));
        root.setPadding(24, 40, 24, 24);

        // Заголовок по центру
        TextView header = new TextView(this);
        header.setText("Claude Code — Avaperka");
        header.setTextColor(Color.parseColor("#8a8a8a"));
        header.setTextSize(13);
        header.setGravity(Gravity.CENTER);
        header.setPadding(16, 20, 16, 12);
        root.addView(header);

        // Лента сообщений
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(messages);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(scroll);

        // Нижняя плашка-«капсула»
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setPadding(20, 24, 20, 24);

        GradientDrawable bottomBg = new GradientDrawable();
        bottomBg.setColor(Color.parseColor("#0d0d0d"));
        bottomBg.setCornerRadius(24f);
        bottom.setBackground(bottomBg);

        input = new EditText(this);
        input.setHint("Спросите Claude Code - Avaperka");
        input.setTextColor(Color.parseColor("#d5d5d5"));
        input.setHintTextColor(Color.parseColor("#666666"));
        input.setBackgroundColor(Color.parseColor("#0d0d0d"));
        input.setPadding(24, 18, 0, 18);
        input.setSingleLine(true);
        input.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button send = new Button(this);
        send.setText("→");
        send.setTextColor(Color.parseColor("#9a9a9a"));
        send.setBackgroundColor(Color.parseColor("#0d0d0d"));
        send.setPadding(12, 10, 12, 10);
        send.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        bottom.addView(input);
        bottom.addView(send);
        root.addView(bottom);

        setContentView(root);
        addBubble("Привет. Спрашивай.", false);
    }

    private void addBubble(String text, boolean isUser) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(isUser ? Color.parseColor("#f5f5f5") : Color.parseColor("#d5d5d5"));
        tv.setTextSize(14);
        tv.setPadding(28, 16, 28, 16);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(isUser ? Color.parseColor("#1a1a1a") : Color.parseColor("#111111"));
        bg.setCornerRadius(16f);
        tv.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 12, 0, 12);
        lp.gravity = isUser ? Gravity.END : Gravity.START;
        tv.setLayoutParams(lp);

        messages.addView(tv);
    }
}
