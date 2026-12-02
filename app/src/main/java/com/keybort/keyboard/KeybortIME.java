package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;

public class KeybortIME extends InputMethodService {

    LinearLayout keyboard;
    String[] rows = {
        "qwertyuiop",
        "asdfghjkl",
        "zxcvbnm"
    };

    @Override
    public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(5, 8, 5, 8);
        keyboard.setBackgroundColor(Color.rgb(8, 12, 25));

        for (String row : rows) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);
            line.setOrientation(LinearLayout.HORIZONTAL);

            for (char letter : row.toCharArray()) {
                addKey(line, String.valueOf(letter));
            }

            keyboard.addView(line);
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);

        addKey(bottom, "?123");
        addKey(bottom, "EN");
        addKey(bottom, "SPACE");
        addKey(bottom, "⌫");
        addKey(bottom, "↵");

        keyboard.addView(bottom);

        return keyboard;
    }

    private void addKey(LinearLayout parent, String value) {
        Button key = new Button(this);
        key.setText(value);
        key.setTextColor(Color.WHITE);
        key.setTextSize(17);
        key.setAllCaps(false);
        key.setTypeface(Typeface.DEFAULT_BOLD);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(20, 31, 55));
        shape.setCornerRadius(14);
        shape.setStroke(2, Color.rgb(0, 150, 255));

        key.setBackground(shape);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, 52, 1);

        params.setMargins(3, 4, 3, 4);

        parent.addView(key, params);

        key.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;

            if (value.equals("SPACE")) {
                ic.commitText(" ", 1);
            } else if (value.equals("⌫")) {
                ic.deleteSurroundingText(1, 0);
            } else if (value.equals("↵")) {
                ic.commitText("\n", 1);
            } else if (value.length() == 1) {
                ic.commitText(value, 1);
            }
        });
    }
}
