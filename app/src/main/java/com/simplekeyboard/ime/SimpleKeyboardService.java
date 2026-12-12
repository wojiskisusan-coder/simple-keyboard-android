package com.simplekeyboard.ime;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class SimpleKeyboardService extends InputMethodService {
    private LinearLayout root;
    private boolean shifted = false;
    private boolean capsLock = false;
    private boolean symbolMode = false;
    private long lastShiftTap = 0;

    private final Handler repeatHandler = new Handler(Looper.getMainLooper());
    private final Runnable backspaceRepeater = new Runnable() {
        @Override
        public void run() {
            handleBackspace();
            repeatHandler.postDelayed(this, 65);
        }
    };

    private static final String[][] ALPHA_ROWS = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"SHIFT","z","x","c","v","b","n","m","DEL"},
        {"?123","GLOBE","SPACE",".","ENTER"}
    };

    private static final String[][] SYM_ROWS = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"@","#","$","_","&","-","+","(",")","/"},
        {"*","\"","'",":",";","!","?","DEL"},
        {"ABC","GLOBE","SPACE",",","ENTER"}
    };

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0F131D"));
        root.setPadding(dp(4), dp(8), dp(4), dp(10));
        renderKeys();
        return root;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        if (!capsLock) shifted = false;
        renderKeys();
    }

    private void renderKeys() {
        if (root == null) return;
        root.removeAllViews();
        String[][] rows = symbolMode ? SYM_ROWS : ALPHA_ROWS;

        for (int r = 0; r < rows.length; r++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
            );
            rlp.bottomMargin = dp(6);
            rowLayout.setLayoutParams(rlp);

            for (String key : rows[r]) {
                rowLayout.addView(createKeyView(key));
            }
            root.addView(rowLayout);
        }
    }

    private View createKeyView(String key) {
        TextView tv = new TextView(this);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(17f);

        float weight = 1f;
        boolean special = false;
        String label = key;

        if ("SPACE".equals(key)) {
            weight = 4.2f;
            label = "Simple Keyboard";
            tv.setTextSize(13f);
        } else if ("SHIFT".equals(key)) {
            weight = 1.5f;
            special = true;
            label = capsLock ? "⇪" : (shifted ? "⬆" : "⇧");
        } else if ("DEL".equals(key)) {
            weight = 1.5f;
            special = true;
            label = "⌫";
        } else if ("?123".equals(key) || "ABC".equals(key)) {
            weight = 1.4f;
            special = true;
        } else if ("GLOBE".equals(key)) {
            weight = 1.1f;
            special = true;
            label = "🌐";
        } else if ("ENTER".equals(key)) {
            weight = 1.6f;
            special = true;
            label = "↵";
        } else if (!symbolMode && (shifted || capsLock)) {
            label = key.toUpperCase();
        }

        tv.setText(label);
        tv.setTextColor(Color.parseColor("ENTER".equals(key) ? "#060911" : "#F8FAFC"));

        int baseColor = "ENTER".equals(key)
            ? Color.parseColor("#00F0FF")
            : (special ? Color.parseColor("#1E293B") : Color.parseColor("#2A3347"));
        int pressedColor = Color.parseColor("#3B82F6");

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(baseColor);
        bg.setCornerRadius(dp(8));
        tv.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight);
        lp.leftMargin = dp(3);
        lp.rightMargin = dp(3);
        tv.setLayoutParams(lp);

        tv.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                bg.setColor(pressedColor);
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if ("DEL".equals(key)) {
                    handleBackspace();
                    repeatHandler.postDelayed(backspaceRepeater, 380);
                }
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                bg.setColor(baseColor);
                if ("DEL".equals(key)) {
                    repeatHandler.removeCallbacks(backspaceRepeater);
                } else if (action == MotionEvent.ACTION_UP) {
                    handleKeyPress(key);
                }
                return true;
            }
            return false;
        });

        return tv;
    }

    private void handleKeyPress(String key) {
        InputConnection ic = getCurrentInputConnection();
        if ("SHIFT".equals(key)) {
            long now = System.currentTimeMillis();
            if (now - lastShiftTap < 350) {
                capsLock = !capsLock;
                shifted = capsLock;
            } else {
                capsLock = false;
                shifted = !shifted;
            }
            lastShiftTap = now;
            renderKeys();
            return;
        }
        if ("?123".equals(key) || "ABC".equals(key)) {
            symbolMode = !symbolMode;
            renderKeys();
            return;
        }
        if ("GLOBE".equals(key)) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
            return;
        }
        if (ic == null) return;

        if ("SPACE".equals(key)) {
            ic.commitText(" ", 1);
        } else if ("ENTER".equals(key)) {
            EditorInfo ei = getCurrentInputEditorInfo();
            int actionId = ei != null ? (ei.imeOptions & EditorInfo.IME_MASK_ACTION) : EditorInfo.IME_ACTION_NONE;
            if (actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED) {
                ic.performEditorAction(actionId);
            } else {
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            }
        } else {
            String out = (!symbolMode && (shifted || capsLock)) ? key.toUpperCase() : key;
            ic.commitText(out, 1);
            if (shifted && !capsLock) {
                shifted = false;
                renderKeys();
            }
        }
    }

    private void handleBackspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence selected = ic.getSelectedText(0);
        if (TextUtils.isEmpty(selected)) {
            ic.deleteSurroundingText(1, 0);
        } else {
            ic.commitText("", 1);
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
