package com.simplekeyboard.ime;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0D14"));
        root.setPadding(dp(24), dp(48), dp(24), dp(24));
        root.setGravity(Gravity.TOP);

        TextView title = new TextView(this);
        title.setText("Simple Keyboard");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28f);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Enable Simple Keyboard in Android Settings, then select it to type in any app.");
        sub.setTextColor(Color.parseColor("#94A3B8"));
        sub.setTextSize(15f);
        sub.setPadding(0, dp(8), 0, dp(24));
        root.addView(sub);

        Button enableBtn = makeButton("1. Enable Keyboard in Settings", "#00F0FF", "#060911");
        enableBtn.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        root.addView(enableBtn);

        Button pickBtn = makeButton("2. Select Simple Keyboard", "#1E293B", "#F8FAFC");
        LinearLayout.LayoutParams lp2 = (LinearLayout.LayoutParams) pickBtn.getLayoutParams();
        lp2.topMargin = dp(12);
        pickBtn.setLayoutParams(lp2);
        pickBtn.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        root.addView(pickBtn);

        EditText testBox = new EditText(this);
        testBox.setHint("Tap here to test your keyboard...");
        testBox.setHintTextColor(Color.parseColor("#64748B"));
        testBox.setTextColor(Color.WHITE);
        testBox.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(Color.parseColor("#161B26"));
        boxBg.setCornerRadius(dp(14));
        boxBg.setStroke(dp(1), Color.parseColor("#334155"));
        testBox.setBackground(boxBg);
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.topMargin = dp(24);
        testBox.setLayoutParams(boxLp);
        root.addView(testBox);

        setContentView(root);
    }

    private Button makeButton(String text, String bgHex, String fgHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16f);
        b.setTextColor(Color.parseColor(fgHex));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(bgHex));
        gd.setCornerRadius(dp(14));
        b.setBackground(gd);
        b.setPadding(dp(16), dp(14), dp(16), dp(14));
        b.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return b;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
