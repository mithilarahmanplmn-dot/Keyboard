
package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;

public class KeybortIME extends InputMethodService {

    private LinearLayout keyboard;
    private boolean shift = false;
    private boolean symbols = false;
    private boolean emojiMode = false;
    private boolean menuOpen = false;
    private boolean numberRow = false;
    private boolean bengali = false;

    private int theme = 1;
    private int keyboardHeight = 290;

    private final String[][] letters = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"z","x","c","v","b","n","m"}
    };

    private final String[][] bangla = {
        {"া","ি","ী","ু","ূ","ে","ৈ","ো","ৌ"},
        {"ক","খ","গ","ঘ","চ","ছ","জ","ঝ"},
        {"ট","ঠ","ড","ঢ","ত","থ","দ","ধ","ন"},
        {"প","ফ","ব","ভ","ম","য","র","ল","স"}
    };

    private final String[][] numbers = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"@","#","$","%","&","-","+","(",")"},
        {"*","\"","'",":",";","!","?","/"}
    };

    private final String[][] emojis = {
        {"😀","😂","🥰","😍","😊","😎","😭","😘"},
        {"❤️","🔥","👍","🙏","👏","🎉","💯","✨"},
        {"🐱","🐶","🌹","🌸","🍎","⚽","🚀","💙"}
    };

    private int dp(float value) {
        return (int)(value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    private int bg() {
        if (theme == 0) return Color.rgb(245,247,250);
        if (theme == 1) return Color.rgb(30,31,34);
        return Color.rgb(8,18,38);
    }

    private int keyBg() {
        if (theme == 0) return Color.WHITE;
        if (theme == 1) return Color.rgb(65,67,72);
        return Color.rgb(22,42,72);
    }

    private int specialBg() {
        if (theme == 0) return Color.rgb(215,224,240);
        if (theme == 1) return Color.rgb(85,88,98);
        return Color.rgb(0,90,160);
    }

    private int txt() {
        return theme == 0 ? Color.rgb(30,35,45) : Color.WHITE;
    }

    private int accent() {
        if (theme == 0) return Color.rgb(210,215,225);
        if (theme == 1) return Color.rgb(85,88,95);
        return Color.rgb(0,150,255);
    }

    @Override
    public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setGravity(Gravity.CENTER);
        keyboard.setPadding(dp(3),dp(4),dp(3),dp(4));
        keyboard.setBackgroundColor(bg());

        keyboard.setMinimumHeight(dp(keyboardHeight));
        keyboard.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(keyboardHeight)
        ));

        createToolbar();

        if (menuOpen) createMenu();

        if (emojiMode) {
            for (String[] row : emojis) {
                addRow(row,42);
            }
        } else {
            if (numberRow && !symbols && !bengali) {
                addRow(new String[]{
                    "1","2","3","4","5","6","7","8","9","0"
                },35);
            }

            String[][] selected;

            if (symbols) {
                selected = numbers;
            } else if (bengali) {
                selected = bangla;
            } else {
                selected = letters;
            }

            for (int r = 0; r < selected.length; r++) {
                LinearLayout line = new LinearLayout(this);
                line.setGravity(Gravity.CENTER);

                if (r == 2 && !bengali) {
                    addKey(line,"⇧",1.25f,43);
                }

                for (String value : selected[r]) {
                    String output = shift && !symbols && !bengali
                        ? value.toUpperCase() : value;
                    addKey(line,output,1,43);
                }

                if (r == selected.length - 1) {
                    addKey(line,"⌫",1.35f,43);
                }

                keyboard.addView(line,
                    new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(49)
                    ));
            }
        }

        createBottomRow();
        return keyboard;
    }

    private GradientDrawable shape(int color,int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1),accent());
        return d;
    }

    private void createToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.setOrientation(LinearLayout.HORIZONTAL);

        addTool(bar,"☰","MENU");
        addTool(bar,"😀","EMOJI");
        addTool(bar,"📋","CLIP");
        addTool(bar,"🌐","LANG");
        addTool(bar,"🎨","THEME");

        keyboard.addView(bar,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,dp(43)
            ));
    }

    private void addTool(LinearLayout parent,String label,String action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(19);
        b.setTextColor(txt());
        b.setAllCaps(false);
        b.setPadding(0,0,0,0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setBackground(shape(keyBg(),24));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,dp(38),1);
        p.setMargins(dp(3),dp(2),dp(3),dp(2));
        parent.addView(b,p);

        b.setOnClickListener(v -> {
            switch(action) {
                case "MENU":
                    menuOpen = !menuOpen;
                    refresh();
                    break;
                case "EMOJI":
                    emojiMode = !emojiMode;
                    refresh();
                    break;
                case "CLIP":
                    showClipboard();
                    break;
                case "LANG":
                    bengali = !bengali;
                    symbols = false;
                    emojiMode = false;
                    refresh();
                    break;
                case "THEME":
                    theme = (theme + 1) % 3;
                    refresh();
                    break;
            }
        });
    }

    private void createMenu() {
        LinearLayout panel = new LinearLayout(this);
        panel.setGravity(Gravity.CENTER);
        panel.setOrientation(LinearLayout.HORIZONTAL);

        addMenuButton(panel,"Height −","LOWER");
        addMenuButton(panel,"Height +","HIGHER");
        addMenuButton(panel,numberRow ? "123 ✓" : "123","NUMROW");
        addMenuButton(panel,"Close","CLOSE");

        keyboard.addView(panel,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,dp(43)
            ));
    }

    private void addMenuButton(
        LinearLayout parent,String label,String action
    ) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        b.setTextColor(txt());
        b.setAllCaps(false);
        b.setPadding(dp(2),0,dp(2),0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setBackground(shape(keyBg(),12));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,dp(36),1);
        p.setMargins(dp(2),dp(2),dp(2),dp(2));
        parent.addView(b,p);

        b.setOnClickListener(v -> {
            if (action.equals("LOWER")) {
                keyboardHeight = Math.max(230,keyboardHeight - 15);
                refresh();
            } else if (action.equals("HIGHER")) {
                keyboardHeight = Math.min(390,keyboardHeight + 15);
                refresh();
            } else if (action.equals("NUMROW")) {
                numberRow = !numberRow;
                refresh();
            } else if (action.equals("CLOSE")) {
                menuOpen = false;
                refresh();
            }
        });
    }

    private void addRow(String[] values,int height) {
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER);

        for (String value : values) {
            addKey(line,value,1,height);
        }

        keyboard.addView(line,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,dp(height + 5)
            ));
    }

    private void createBottomRow() {
        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);

        addKey(bottom,symbols ? "ABC" : "?123",1.3f,44);
        addKey(bottom,",",0.8f,44);
        addKey(bottom,"SPACE",4.1f,44);
        addKey(bottom,".",0.8f,44);
        addKey(bottom,"↵",1.3f,44);

        keyboard.addView(bottom,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,dp(50)
            ));
    }

    private void addKey(
        LinearLayout parent,String value,float weight,int height
    ) {
        Button key = new Button(this);

        String label = value.equals("SPACE")
            ? (bengali ? "বাংলা" : "English") : value;

        key.setText(label);
        key.setTextColor(txt());
        key.setTextSize(value.equals("SPACE") ? 13 : 17);
        key.setAllCaps(false);
        key.setTypeface(Typeface.DEFAULT_BOLD);
        key.setMinHeight(0);
        key.setMinimumHeight(0);
        key.setMinWidth(0);
        key.setPadding(0,0,0,0);

        boolean special = value.equals("SPACE")
            || value.equals("↵")
            || value.equals("?123")
            || value.equals("ABC")
            || value.equals("⌫")
            || value.equals("⇧");

        key.setBackground(shape(
            special ? specialBg() : keyBg(),13
        ));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,dp(height),weight);
        p.setMargins(dp(2),dp(2),dp(2),dp(2));
        parent.addView(key,p);

        key.setOnClickListener(v -> handleKey(value));
    }

    private void refresh() {
        setInputView(onCreateInputView());
    }

    private void insertText(String value) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(value,1);
    }

    private void showClipboard() {
        ClipboardManager manager =
            (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);

        if (manager == null || !manager.hasPrimaryClip()) return;

        ClipData clip = manager.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) return;

        CharSequence text = clip.getItemAt(0).coerceToText(this);
        if (text != null) insertText(text.toString());
    }

    private void handleKey(String value) {
        if (value.equals("?123") || value.equals("ABC")) {
            symbols = !symbols;
            emojiMode = false;
            refresh();
            return;
        }

        if (value.equals("SPACE")) {
            insertText(" ");
            return;
        }

        if (value.equals("," ) || value.equals(".")) {
            insertText(value);
            return;
        }

        if (value.equals("↵")) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText("\n",1);
            return;
        }

        if (value.equals("⌫")) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1,0);
            return;
        }

        if (value.equals("⇧")) {
            shift = !shift;
            refresh();
            return;
        }

        if (emojiMode) {
            insertText(value);
            return;
        }

        String output = shift && !symbols && !bengali
            ? value.toUpperCase() : value;

        insertText(output);

        if (shift && !symbols && !bengali) {
            shift = false;
            refresh();
        }
    }
}
}


