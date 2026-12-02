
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

    private LinearLayout keyboard;
    private boolean shift = false;
    private boolean symbols = false;
    private int theme = 0;

    private final String[][] letters = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"z","x","c","v","b","n","m"}
    };

    private final String[][] numbers = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"@","#","$","%","&","-","+","(",")"},
        {"*","\"","' ",":",";","!","?","/"}
    };

    private int backgroundColor() {
        if (theme == 0) return Color.WHITE;
        if (theme == 1) return Color.rgb(18,18,18);
        return Color.rgb(5,10,25);
    }

    private int keyColor() {
        if (theme == 0) return Color.rgb(235,238,243);
        if (theme == 1) return Color.rgb(48,48,48);
        return Color.rgb(20,31,55);
    }

    private int textColor() {
        return theme == 0 ? Color.BLACK : Color.WHITE;
    }

    private int accentColor() {
        if (theme == 0) return Color.rgb(100,120,150);
        if (theme == 1) return Color.GRAY;
        return Color.rgb(0,170,255);
    }

    @Override
    public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(5,8,5,8);
        keyboard.setBackgroundColor(backgroundColor());

        String[][] selected = symbols ? numbers : letters;

        for (int r = 0; r < selected.length; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);
            line.setOrientation(LinearLayout.HORIZONTAL);

            for (String value : selected[r]) {
                String output = value;

                if (!symbols && shift) {
                    output = value.toUpperCase();
                }

                addKey(line, output);
            }

            if (r == 2 && !symbols) {
                addKey(line, "⌫");
            }

            keyboard.addView(line);
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);

        addKey(bottom, symbols ? "ABC" : "?123");
        addKey(bottom, "⇧");
        addKey(bottom, "SPACE");
        addKey(bottom, "🎨");
        addKey(bottom, "↵");

        keyboard.addView(bottom);

        return keyboard;
    }

    private void addKey(LinearLayout parent, String value) {
        Button key = new Button(this);

        String label = value;
        if (value.equals("SPACE")) label = "English";
        if (value.equals("?123")) label = "?123";

        key.setText(label);
        key.setTextColor(textColor());
        key.setTextSize(value.equals("SPACE") ? 13 : 17);
        key.setAllCaps(false);
        key.setTypeface(Typeface.DEFAULT_BOLD);
        key.setMinHeight(0);
        key.setMinimumHeight(0);
        key.setPadding(0,0,0,0);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(keyColor());
        shape.setCornerRadius(14);
        shape.setStroke(1, accentColor());
        key.setBackground(shape);

        float weight = value.equals("SPACE") ? 3.5f : 1f;

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, 50, weight);

        params.setMargins(3,4,3,4);
        parent.addView(key, params);

        key.setOnClickListener(v -> handleKey(value));
    }

    private void handleKey(String value) {
        if (value.equals("🎨")) {
            theme = (theme + 1) % 3;
            setInputView(onCreateInputView());
            return;
        }

        if (value.equals("?123") || value.equals("ABC")) {
            symbols = !symbols;
            setInputView(onCreateInputView());
            return;
        }

        if (value.equals("⇧")) {
            shift = !shift;
            setInputView(onCreateInputView());
            return;
        }

        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        if (value.equals("SPACE")) {
            ic.commitText(" ",1);
        } else if (value.equals("⌫")) {
            ic.deleteSurroundingText(1,0);
        } else if (value.equals("↵")) {
            ic.commitText("\n",1);
        } else {
            ic.commitText(value,1);

            if (shift && !symbols) {
                shift = false;
                setInputView(onCreateInputView());
            }
        }
    }
}

