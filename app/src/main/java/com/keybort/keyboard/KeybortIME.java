package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.content.SharedPreferences;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class KeybortIME extends InputMethodService {

    private boolean bengali = false;
    private boolean shift = false;
    private boolean symbols = false;
    private boolean emojiMode = false;
    private boolean menuOpen = false;
    private boolean numberRow = true;

    private int theme = 1;
    private LinearLayout keyboard;

    @Override
    public View onCreateInputView() {
        loadSettings();

        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(dp(4), dp(4), dp(4), dp(4));
        keyboard.setBackgroundColor(bg());

        createToolbar();

        if (menuOpen) {
            createMenu();
            return keyboard;
        }

        if (numberRow) {
            addKeyRow(new String[]{
                "1","2","3","4","5","6","7","8","9","0"
            });
        }

        if (emojiMode) {
            createEmojiKeys();
        } else if (symbols) {
            createSymbolKeys();
        } else {
            createLetterKeys();
        }

        createBottomRow();
        return keyboard;
    }

    private int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    private int bg() {
        if (theme == 0) return Color.rgb(235,238,245);
        if (theme == 2) return Color.rgb(45,25,75);
        return Color.rgb(25,35,55);
    }

    private int keyBg() {
        if (theme == 0) return Color.WHITE;
        if (theme == 2) return Color.rgb(90,55,125);
        return Color.rgb(55,70,95);
    }

    private int specialBg() {
        if (theme == 0) return Color.rgb(200,215,240);
        if (theme == 2) return Color.rgb(125,75,175);
        return Color.rgb(65,110,170);
    }

    private int textColor() {
        return theme == 0 ? Color.BLACK : Color.WHITE;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(8));
        return d;
    }

    private void createToolbar() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        toolbar(row, "☰", () -> {
            menuOpen = !menuOpen;
            refresh();
        });

        toolbar(row, "😊", () -> {
            emojiMode = !emojiMode;
            symbols = false;
            refresh();
        });

        toolbar(row, "CLIP", this::pasteClipboard);

        toolbar(row, bengali ? "বাংলা" : "EN", () -> {
            bengali = !bengali;
            saveSettings();
            refresh();
        });

        toolbar(row, "THEME", () -> {
            theme = (theme + 1) % 3;
            saveSettings();
            refresh();
        });

        keyboard.addView(row);
    }

    private void toolbar(LinearLayout row, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(12);
        b.setTextColor(textColor());
        b.setAllCaps(false);
        b.setBackground(shape(specialBg()));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, dp(42), 1);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));

        row.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private void addKeyRow(String[] items) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        for (String item : items) {
            Button b = new Button(this);
            b.setText(item);
            b.setTextSize(17);
            b.setTextColor(textColor());
            b.setAllCaps(false);
            b.setPadding(0, 0, 0, 0);
            b.setBackground(shape(keyBg()));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, dp(48), 1);
            p.setMargins(dp(2), dp(2), dp(2), dp(2));

            row.addView(b, p);
            b.setOnClickListener(v -> {
                if (menuOpen) menuAction(item);
                else handleKey(item);
            });
        }

        keyboard.addView(row);
    }

    private void createLetterKeys() {
        if (bengali) {
            addKeyRow(new String[]{"অ","আ","ই","ঈ","উ","ঊ","এ","ঐ","ও","ঔ"});
            addKeyRow(new String[]{"ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ","ঞ"});
            addKeyRow(new String[]{"ট","ঠ","ড","ঢ","ণ","ত","থ","দ","ধ"});
            addKeyRow(new String[]{"ন","প","ফ","ব","ভ","ম","য","র","ল"});
            addKeyRow(new String[]{"শ","ষ","স","হ","ড়","ঢ়","য়","ং","ঃ"});
        } else {
            addKeyRow(new String[]{"q","w","e","r","t","y","u","i","o","p"});
            addKeyRow(new String[]{"a","s","d","f","g","h","j","k","l"});
            addKeyRow(new String[]{"⇧","z","x","c","v","b","n","m","⌫"});
        }
    }

    private void createSymbolKeys() {
        addKeyRow(new String[]{"1","2","3","4","5","6","7","8","9","0"});
        addKeyRow(new String[]{"@","#","$","%","&","-","+","(",")"});
        addKeyRow(new String[]{"*","\"","'",":",";","!","?","⌫"});
    }

    private void createEmojiKeys() {
        addKeyRow(new String[]{"😀","😁","😂","🤣","😊","😍","🥰","😘"});
        addKeyRow(new String[]{"😎","🤔","😭","😡","👍","👎","❤️","🔥"});
        addKeyRow(new String[]{"🎉","🌹","🌸","⭐","🌙","☀️","🙏","💯"});
    }

    private void createBottomRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        bottom(row, "?123", 1, () -> {
            symbols = !symbols;
            emojiMode = false;
            refresh();
        });

        bottom(row, ",", 1, () -> insertText(","));
        bottom(row, "English / বাংলা", 4, () -> insertText(" "));
        bottom(row, ".", 1, () -> insertText("."));
        bottom(row, "↵", 1, () -> insertText("\n"));

        keyboard.addView(row);
    }

    private void bottom(LinearLayout row, String label,
                        int weight, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(13);
        b.setTextColor(textColor());
        b.setAllCaps(false);
        b.setBackground(shape(specialBg()));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, dp(48), weight);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));

        row.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private void createMenu() {
        addKeyRow(new String[]{"Settings","Language"});
        addKeyRow(new String[]{"Themes","Clipboard"});
        addKeyRow(new String[]{"Number Row","Close"});
    }

    private void menuAction(String item) {
        switch (item) {
            case "Settings":
                Toast.makeText(this, "Keyboard Settings", Toast.LENGTH_SHORT).show();
                break;
            case "Language":
                bengali = !bengali;
                saveSettings();
                break;
            case "Themes":
                theme = (theme + 1) % 3;
                saveSettings();
                break;
            case "Clipboard":
                pasteClipboard();
                break;
            case "Number Row":
                numberRow = !numberRow;
                saveSettings();
                break;
            case "Close":
                menuOpen = false;
                break;
        }
        refresh();
    }

    private void handleKey(String key) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        if (key.equals("⇧")) {
            shift = !shift;
            refresh();
            return;
        }

        if (key.equals("⌫")) {
            ic.deleteSurroundingText(1, 0);
            return;
        }

        if (shift && !bengali && key.length() == 1) {
            key = key.toUpperCase();
            shift = false;
        }

        ic.commitText(key, 1);
    }

    private void insertText(String value) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(value, 1);
    }

    private void pasteClipboard() {
        ClipboardManager cm =
            (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);

        if (cm != null && cm.hasPrimaryClip()) {
            ClipData clip = cm.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence value = clip.getItemAt(0).coerceToText(this);
                if (value != null) insertText(value.toString());
            }
        }
    }

    private void refresh() {
        setInputView(onCreateInputView());
    }

    private void loadSettings() {
        SharedPreferences p =
            getSharedPreferences("KeyboardSettings", MODE_PRIVATE);

        bengali = p.getBoolean("keyboard_bengali", false);
        numberRow = p.getBoolean("keyboard_number_row", true);
        theme = p.getInt("keyboard_theme", 1);
    }

    private void saveSettings() {
        SharedPreferences p =
            getSharedPreferences("KeyboardSettings", MODE_PRIVATE);

        p.edit()
            .putBoolean("keyboard_bengali", bengali)
            .putBoolean("keyboard_number_row", numberRow)
            .putInt("keyboard_theme", theme)
            .apply();
    }
}
