
package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;

public class KeybortIME extends InputMethodService {

    private boolean bengali = false;
    private boolean shift = false;
    private boolean symbols = false;
    private boolean emojiMode = false;
    private boolean menuOpen = false;
    private boolean numberRow = true;

    private int theme = 1;
    private int keyboardHeight = 280;

    private LinearLayout keyboard;

    private final String[][] english = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"z","x","c","v","b","n","m"}
    };

    private final String[][] bangla = {
        {"অ","আ","ই","ঈ","উ","ঊ","এ","ঐ","ও"},
        {"ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ"},
        {"ট","ঠ","ড","ঢ","ণ","ত","থ","দ","ন"}
    };

    private final String[][] symbolKeys = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"@","#","$","%","&","-","+","(",")"},
        {"*","\"","'",":",";","!","?","/"}
    };

    private final String[][] emojis = {
        {"😀","😂","🥰","😍","😊","😎","😭","😘"},
        {"❤️","🔥","👍","🙏","👏","🎉","💯","✨"},
        {"🐱","🐶","🌹","🌸","🍎","⚽","🚀","💙"}
    };

    private int dp(int value) {
        return (int)(value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    private int bg() {
        if (theme == 0) return Color.rgb(240,243,248);
        if (theme == 1) return Color.rgb(30,31,36);
        return Color.rgb(8,20,42);
    }

    private int keyBg() {
        if (theme == 0) return Color.WHITE;
        if (theme == 1) return Color.rgb(65,67,74);
        return Color.rgb(23,45,75);
    }

    private int specialBg() {
        if (theme == 0) return Color.rgb(205,218,240);
        if (theme == 1) return Color.rgb(85,90,105);
        return Color.rgb(0,105,180);
    }

    private int textColor() {
        return theme == 0 ? Color.rgb(25,30,40) : Color.WHITE;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(10));
        d.setStroke(dp(1), theme == 2
            ? Color.rgb(35,110,180)
            : Color.argb(35,150,150,150));
        return d;
    }

    @Override
    public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setGravity(Gravity.CENTER);
        keyboard.setPadding(dp(3),dp(4),dp(3),dp(4));
        keyboard.setBackgroundColor(bg());

        int extra = (menuOpen ? 42 : 0)
            + (numberRow && !symbols && !emojiMode && !bengali ? 36 : 0);

        keyboard.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(keyboardHeight + extra)
        ));

        createToolbar();

        if (menuOpen) createMenu();

        if (numberRow && !symbols && !emojiMode && !bengali) {
            addRow(new String[]{
                "1","2","3","4","5","6","7","8","9","0"
            },32);
        }

        String[][] rows;

        if (emojiMode) {
            rows = emojis;
        } else if (symbols) {
            rows = symbolKeys;
        } else if (bengali) {
            rows = bangla;
        } else {
            rows = english;
        }

        for (int r = 0; r < rows.length; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);

            if (r == 2 && !bengali && !symbols && !emojiMode) {
                addKey(line,"⇧","SHIFT",1.3f,43);
            }

            for (String key : rows[r]) {
                String label = shift && !bengali && !symbols
                    && !emojiMode ? key.toUpperCase() : key;

                addKey(line,label,key,1,43);
            }

            if (r == 2 && !emojiMode) {
                addKey(line,"⌫","DELETE",1.3f,43);
            }

            keyboard.addView(line,
                new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,dp(48)
                ));
        }

        createBottomRow();

        return keyboard;
    }

    private void createToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);

        addTool(bar,"☰","MENU");
        addTool(bar,"😀","EMOJI");
        addTool(bar,"📋","CLIP");
        addTool(bar,"🌐","LANG");
        addTool(bar,"🎨","THEME");

        keyboard.addView(bar,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,dp(42)
            ));
    }

    private void addTool(
        LinearLayout parent,String label,String action
    ) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(18);
        b.setTextColor(textColor());
        b.setAllCaps(false);
        b.setPadding(0,0,0,0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setBackground(shape(keyBg()));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,dp(38),1);

        p.setMargins(dp(2),dp(2),dp(2),dp(2));
        parent.addView(b,p);

        b.setOnClickListener(v -> {
            if (action.equals("MENU")) {
                menuOpen = !menuOpen;
            } else if (action.equals("EMOJI")) {
                emojiMode = !emojiMode;
                symbols = false;
            } else if (action.equals("CLIP")) {
                pasteClipboard();
            } else if (action.equals("LANG")) {
                bengali = !bengali;
                symbols = false;
                emojiMode = false;
            } else if (action.equals("THEME")) {
                theme = (theme + 1) % 3;
            }
            refresh();
        });
    }

    private void createMenu() {
        LinearLayout panel = new LinearLayout(this);
        panel.setGravity(Gravity.CENTER);

        addMenuButton(panel,"Height -","LOW");
        addMenuButton(panel,"Height +","HIGH");
        addMenuButton(panel,numberRow ? "123 ✓" : "123","NUM");
        addMenuButton(panel,"Close","CLOSE");

        keyboard.addView(panel,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,dp(42)
            ));
    }

    private void addMenuButton(
        LinearLayout parent,String label,String action
    ) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        b.setTextColor(textColor());
        b.setAllCaps(false);
        b.setPadding(0,0,0,0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setBackground(shape(keyBg()));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,dp(36),1);

        p.setMargins(dp(2),dp(2),dp(2),dp(2));
        parent.addView(b,p);

        b.setOnClickListener(v -> {
            if (action.equals("LOW")) {
                keyboardHeight = Math.max(230,keyboardHeight - 15);
            } else if (action.equals("HIGH")) {
                keyboardHeight = Math.min(380,keyboardHeight + 15);
            } else if (action.equals("NUM")) {
                numberRow = !numberRow;
            } else if (action.equals("CLOSE")) {
                menuOpen = false;
            }
            refresh();
        });
    }

    private void addRow(String[] values,int height) {
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER);

        for (String value : values) {
            addKey(line,value,value,1,height);
        }

        keyboard.addView(line,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,dp(height + 4)
            ));
    }

    private void createBottomRow() {
        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);

        addKey(bottom,symbols ? "ABC" : "?123",
            "SYMBOL",1.3f,44);

        addKey(bottom,",",",",0.8f,44);

        addKey(bottom,bengali ? "বাংলা" : "English",
            "SPACE",4,44);

        addKey(bottom,"."," . ",0.8f,44);

        addKey(bottom,"↵","ENTER",1.3f,44);

        keyboard.addView(bottom,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,dp(50)
            ));
    }

    private void addKey(
        LinearLayout parent,String label,
        String value,float weight,int height
    ) {
        Button key = new Button(this);

        key.setText(label);
        key.setTextColor(textColor());
        key.setTextSize(weight > 3 ? 13 : 17);
        key.setAllCaps(false);
        key.setTypeface(Typeface.DEFAULT_BOLD);
        key.setMinHeight(0);
        key.setMinimumHeight(0);
        key.setMinWidth(0);
        key.setMinimumWidth(0);
        key.setPadding(0,0,0,0);

        boolean special = value.equals("SPACE")
            || value.equals("ENTER")
            || value.equals("SYMBOL")
            || value.equals("DELETE")
            || value.equals("SHIFT");

        key.setBackground(shape(
            special ? specialBg() : keyBg()
        ));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,dp(height),weight);

        p.setMargins(dp(2),dp(2),dp(2),dp(2));
        parent.addView(key,p);

        key.setOnClickListener(v -> handleKey(value));
    }

    private void insert(String value) {
        InputConnection ic = getCurrentInputConnection();

        if (ic != null) {
            ic.commitText(value,1);
        }
    }

    private void pasteClipboard() {
        ClipboardManager manager =
            (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);

        if (manager == null || !manager.hasPrimaryClip()) return;

        ClipData clip = manager.getPrimaryClip();

        if (clip == null || clip.getItemCount() == 0) return;

        CharSequence copied =
            clip.getItemAt(0).coerceToText(this);

        if (copied != null) {
            insert(copied.toString());
        }
    }

    private void handleKey(String value) {
        if (value.equals("SPACE")) {
            insert(" ");
        } else if (value.equals("ENTER")) {
            insert("\n");
        } else if (value.equals(",")) {
            insert(",");
        } else if (value.trim().equals(".")) {
            insert(".");
        } else if (value.equals("DELETE")) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1,0);
        } else if (value.equals("SHIFT")) {
            shift = !shift;
            refresh();
        } else if (value.equals("SYMBOL")) {
            symbols = !symbols;
            emojiMode = false;
            refresh();
        } else {
            insert(value);

            if (shift && !bengali && !symbols && !emojiMode) {
                shift = false;
                refresh();
            }
        }
    }

    private void refresh() {
        setInputView(onCreateInputView());
    }
}

