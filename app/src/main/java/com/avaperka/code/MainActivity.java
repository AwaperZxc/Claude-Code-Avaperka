package com.avaperka.code;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundedRectangleShape;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.window.Window;

public class MainActivity extends Activity {

    private LinearLayout messages;
    private EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE); // убираем шапку

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0f0f12"));
        root.setPadding(24, 24, 24, 0);

        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(messages);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(scroll);

        // Плашка внизу
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setBackgroundColor(Color.parseColor("#16161e"));
        bottom.setPadding(24, 20, 24, 24);

        input = new EditText(this);
        input.setHint("Спросите Claude");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.parseColor("#9a9a9a"));
        input.setBackgroundColor(Color.parseColor("#11111a"));
        input.setPadding(20, 16, 0, 16);
        input.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button send = new Button(this);
        send.setText("→");
        send.setTextColor(Color.WHITE);
        send.setBackgroundColor(Color.parseColor("#2a2a3a"));
        send.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        bottom.addView(input);
        bottom.addView(send);
        root.addView(bottom);

        setContentView(root);

        // Первое сообщение «от бота»
        addBubble("Привет. Спрашивай.", false);
    }

    private void addBubble(String text, boolean isUser) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(isUser ? Color.WHITE : Color.parseColor("#d5d5d5"));
        tv.setTextSize(16);
        tv.setPadding(32, 20, 32, 20);

        String bgColor = isUser ? "#2b4c7e" : "#1a1a23";
        ShapeDrawable drawable = new ShapeDrawable(new RoundedRectangleShape(new float[]{12, 12, 12, 12}, 1f));
        drawable.setColor(Color.parseColor(bgColor));
        tv.setBackground(drawable);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 14, 0, 14);
        lp.gravity = isUser ? Gravity.END : Gravity.START;
        tv.setLayoutParams(lp);

        messages.addView(tv);
    }
}
