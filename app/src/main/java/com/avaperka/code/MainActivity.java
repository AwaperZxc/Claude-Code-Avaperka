package com.avaperka.code;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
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
        root.setBackgroundColor(Color.parseColor("#05050a"));
        root.setPadding(24, 32, 24, 0);

        // Заголовок
        TextView header = new TextView(this);
        header.setText("Claude Code — Avaperka");
        header.setTextColor(Color.parseColor("#888888"));
        header.setTextSize(14);
        header.setGravity(Gravity.CENTER);
        header.setPadding(16, 24, 16, 16);
        root.addView(header);

        // Лента
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(messages);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(scroll);

        // Единая плашка внизу
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setPadding(24, 20, 24, 24);

        GradientDrawable bottomBg = new GradientDrawable();
        bottomBg.setColor(Color.parseColor("#121218"));
        bottomBg.setCornerRadius(20f);
        bottom.setBackground(bottomBg);

        input = new EditText(this);
        input.setHint("Спросите Claude");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.parseColor("#9a9a9a"));
        input.setBackgroundColor(Color.parseColor("#0f0f15"));
        input.setPadding(20, 16, 0, 16);
        input.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button send = new Button(this);
        send.setText("→");
        send.setTextColor(Color.parseColor("#d5d5d5"));
        send.setBackgroundColor(Color.parseColor("#1e1e2a"));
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
        tv.setTextColor(isUser ? Color.WHITE : Color.parseColor("#d5d5d5"));
        tv.setTextSize(16);
        tv.setPadding(32, 20, 32, 20);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(isUser ? Color.parseColor("#2b4c7e") : Color.parseColor("#1a1a24"));
        bg.setCornerRadius(20f);
        tv.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 14, 0, 14);
        lp.gravity = isUser ? Gravity.END : Gravity.START;
        tv.setLayoutParams(lp);

        messages.addView(tv);
    }
}
