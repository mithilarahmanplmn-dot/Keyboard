package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;

public class KeybortIME extends InputMethodService {

    private LinearLayout keyboard;
    private boolean bengali = false;
    private boolean shift = false;
    private boolean symbols = false;
    private int theme = 1;

    private final String[][] english = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"z","x","c","v","b","n","m"}
    };

    private final String[][] bangla = {
        {"অ","আ","ই","ঈ","উ","ঊ","এ","ঐ","ও"},
        {"ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ"},
        {"ট","ঠ","ড","ঢ","ত","থ","দ","ধ","ন"}
    };

    private int dp(int n) {
        return (int)(n * getResources()
            .getDisplayMetrics().density);
    }

    private int background() {
        return theme == 0
            ? Color.WHITE : Color.rgb(30,32,38);
    }

    private int textColor() {
        return theme == 0 ? Color.BLACK : Color.WHITE;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(9));
        return d;
    }

    @Override
    public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(dp(3),dp(4),dp(3),dp(4));
        keyboard.setBackgroundColor(background());

        createToolbar();

        String[][] rows = bengali ? bangla : english;

        for (int r = 0; r < rows.length; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);

            if (r == 2 && !bengali) {
                addKey(line,"⇧",1.3f);
            }

            for (String key : rows[r]) {
                addKey(line,
                    shift && !bengali
                    ? key.toUpperCase() : key,1);
            }

            if (r == 2) {
                addKey(line,"⌫",1.3f);
            }

            keyboard.addView(line,
                new LinearLayout.LayoutParams(
                    -1,dp(49)));
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);

        addKey(bottom,"?123",1.3f);
        addKey(bottom,",",0.8f);
        addKey(bottom,"SPACE",4);
        addKey(bottom,".",0.8f);
        addKey(bottom,"↵",1.3f);

        keyboard.addView(bottom,
            new LinearLayout.LayoutParams(-1,dp(52)));

        return keyboard;
    }

    private void createToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);

        addTool(bar,"☰",0);
        addTool(bar,"😀",1);
        addTool(bar,"📋",2);
        addTool(bar,"🌐",3);
        addTool(bar,"🎨",4);

        keyboard.addView(bar,
            new LinearLayout.LayoutParams(-1,dp(43)));
    }

    private void addTool(LinearLayout parent,
                         String label,int action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(17);
        b.setAllCaps(false);
        b.setTextColor(textColor());
        b.setBackground(shape(Color.rgb(65,68,76)));

        parent.addView(b,
            new LinearLayout.LayoutParams(0,dp(39),1));

        b.setOnClickListener(v -> {
            if (action == 0) {
                theme = (theme + 1) % 2;
            } else if (action == 1) {
                insert("😀");
            } else if (action == 2) {
                insert("📋");
            } else if (action == 3) {
                bengali = !bengali;
            } else if (action == 4) {
                theme = (theme + 1) % 2;
            }
            refresh();
        });
    }

    private void addKey(LinearLayout parent,
                        String value,float weight) {
        Button b = new Button(this);
        b.setText(value.equals("SPACE")
            ? (bengali ? "বাংলা" : "English") : value);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setTextColor(textColor());
        b.setPadding(0,0,0,0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setBackground(shape(
            Color.rgb(65,68,76)));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,dp(44),weight);
        p.setMargins(dp(2),dp(2),dp(2),dp(2));
        parent.addView(b,p);

        b.setOnClickListener(v -> press(value));
    }

    private void press(String value) {
        if (value.equals("SPACE")) {
            insert(" ");
        } else if (value.equals("↵")) {
            insert("\n");
        } else if (value.equals("⌫")) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1,0);
        } else if (value.equals("⇧")) {
            shift = !shift;
            refresh();
        } else if (value.equals("?123")) {
            symbols = !symbols;
            insert(symbols ? "123" : "");
        } else {
            insert(value);
            if (shift) {
                shift = false;
                refresh();
            }
        }
    }

    private void insert(String value) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(value,1);
    }

    private void refresh() {
        setInputView(onCreateInputView());
    }
}
