package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.content.ClipboardManager;
import android.content.ClipData;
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
    private boolean emojiMode = false;
    private int theme = 1;

    private final String[][] letters = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"z","x","c","v","b","n","m"}
    };

    private final String[][] numbers = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"@","#","$","%","&","-","+","(",")"},
        {"*","\"", "'",":",";","!","?","/"}
    };

    private final String[][] emojis = {
        {"😀","😂","🥰","😍","😊","😎","😭","😘"},
        {"❤️","🔥","👍","🙏","👏","🎉","💯","✨"},
        {"🐱","🐶","🌹","🌸","🍎","⚽","🚀","💙"}
    };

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
        keyboard.setPadding(4,5,4,5);
        keyboard.setBackgroundColor(bg());

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER);
        addTool(toolbar,"☰","MENU");
        addTool(toolbar,"📋","CLIP");
        addTool(toolbar,"😀","EMOJI");
        addTool(toolbar,"🎨","THEME");
        addTool(toolbar,"⚙","MENU");
        keyboard.addView(toolbar,
            new LinearLayout.LayoutParams(-1,42));

        if (emojiMode) {
            for (String[] row : emojis) addRow(row,42);
        } else {
            String[][] selected = symbols ? numbers : letters;

            for (int r = 0; r < selected.length; r++) {
                LinearLayout line = new LinearLayout(this);
                line.setGravity(Gravity.CENTER);

                for (String value : selected[r]) {
                    addKey(line,shift && !symbols
                        ? value.toUpperCase() : value,1,43);
                }

                if (r == 2) addKey(line,"⌫",1.4f,43);

                keyboard.addView(line,
                    new LinearLayout.LayoutParams(-1,49));
            }
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);

        addKey(bottom,symbols ? "ABC" : "?123",1.4f,45);
        addKey(bottom,",",0.8f,45);
        addKey(bottom,"SPACE",4.2f,45);
        addKey(bottom,".",0.8f,45);
        addKey(bottom,"↵",1.4f,45);

        keyboard.addView(bottom,
            new LinearLayout.LayoutParams(-1,51));

        return keyboard;
    }

    private GradientDrawable shape(int color,int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1,accent());
        return d;
    }

    private void addTool(LinearLayout parent,String label,String action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(17);
        b.setTextColor(txt());
        b.setAllCaps(false);
        b.setPadding(0,0,0,0);
        b.setBackground(shape(keyBg(),24));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,38,1);
        p.setMargins(3,2,3,2);
        parent.addView(b,p);

        b.setOnClickListener(v -> {
            if (action.equals("CLIP")) showClipboard();
            else if (action.equals("EMOJI")) {
                emojiMode = !emojiMode;
                setInputView(onCreateInputView());
            } else if (action.equals("THEME")) {
                theme = (theme + 1) % 3;
                setInputView(onCreateInputView());
            }
        });
    }

    private void addRow(String[] values,int height) {
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER);
        for (String value : values) addKey(line,value,1,height);
        keyboard.addView(line,
            new LinearLayout.LayoutParams(-1,height + 6));
    }

    private void addKey(LinearLayout parent,String value,
                        float weight,int height) {
        Button key = new Button(this);
        key.setText(value.equals("SPACE") ? "English" : value);
        key.setTextColor(txt());
        key.setTextSize(value.equals("SPACE") ? 13 : 17);
        key.setAllCaps(false);
        key.setTypeface(Typeface.DEFAULT_BOLD);
        key.setMinHeight(0);
        key.setMinimumHeight(0);
        key.setPadding(0,0,0,0);
        key.setBackground(shape(keyBg(),13));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,height,weight);
        p.setMargins(2,3,2,3);
        parent.addView(key,p);

        key.setOnClickListener(v -> handleKey(value));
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
        if (value.equals("THEME")) {
            theme = (theme + 1) % 3;
            setInputView(onCreateInputView());
            return;
        }

        if (value.equals("?123") || value.equals("ABC")) {
            symbols = !symbols;
            emojiMode = false;
            setInputView(onCreateInputView());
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
            insertText("\n");
            return;
        }

        if (value.equals("⌫")) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1,0);
            return;
        }

        if (value.equals("⇧")) {
            shift = !shift;
            setInputView(onCreateInputView());
            return;
        }

        if (emojiMode) {
            insertText(value);
            return;
        }

        insertText(shift && !symbols ? value.toUpperCase() : value);
        if (shift && !symbols) {
            shift = false;
            setInputView(onCreateInputView());
        }
    }
}


