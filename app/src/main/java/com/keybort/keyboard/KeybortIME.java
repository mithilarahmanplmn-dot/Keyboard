package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.content.SharedPreferences;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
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
    private int keyboardHeight = 280;

    private LinearLayout keyboard;

    @Override
    public View onCreateInputView() {
        loadSettings();

        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(dp(4), dp(4), dp(4), dp(4));
        keyboard.setBackgroundColor(bg());

        keyboard.setLayoutParams(
            new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(keyboardHeight)
            )
        );

        createToolbar();

        if (menuOpen) {
            createMenu();
            return keyboard;
        }

        if (numberRow) {
            addKeyRow(new String[]{
                "1","2","3","4","5","6","7","8","9","0"
            }, 38);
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
        return (int)(n * getResources()
            .getDisplayMetrics().density);
    }

    private int bg() {
        if (theme == 0) return Color.rgb(235,238,245);
        if (theme == 2) return Color.rgb(45,25,75);
        return Color.rgb(12,20,38);
    }

    private int keyBg() {
        if (theme == 0) return Color.WHITE;
        if (theme == 2) return Color.rgb(90,55,125);
        return Color.rgb(40,55,80);
    }

    private int specialBg() {
        if (theme == 0) return Color.rgb(200,215,240);
        if (theme == 2) return Color.rgb(125,75,175);
        return Color.rgb(0,110,190);
    }

    private int textColor() {
        return theme == 0 ? Color.BLACK : Color.WHITE;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(9));
        d.setStroke(dp(1), theme == 0
            ? Color.LTGRAY : Color.rgb(75,95,125));
        return d;
    }

    private void createToolbar() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        addToolbarButton(row, "☰", () -> {
            menuOpen = !menuOpen;
            refresh();
        });

        addToolbarButton(row, "😊", () -> {
            emojiMode = !emojiMode;
            symbols = false;
            refresh();
        });

        addToolbarButton(row, "CLIP", this::pasteClipboard);

        addToolbarButton(row, bengali ? "বাংলা" : "EN", () -> {
            bengali = !bengali;
            saveSettings();
            refresh();
        });

        addToolbarButton(row, "THEME", () -> {
            theme = (theme + 1) % 3;
            saveSettings();
            refresh();
        });

        keyboard.addView(row,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(42)
            ));
    }

    private void addToolbarButton(
        LinearLayout row, String label, Runnable action
    ) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(12);
        b.setTextColor(textColor());
        b.setAllCaps(false);
        b.setPadding(0, 0, 0, 0);
        b.setBackground(shape(specialBg()));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, dp(40), 1);

        p.setMargins(dp(2), dp(1), dp(2), dp(1));

        row.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private void addKeyRow(String[] items, int height) {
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
                new LinearLayout.LayoutParams(0, dp(height), 1);

            p.setMargins(dp(2), dp(2), dp(2), dp(2));

            row.addView(b, p);

            b.setOnClickListener(v -> {
                if (menuOpen) {
                    menuAction(item);
                } else {
                    handleKey(item);
                }
            });
        }

        keyboard.addView(row);
    }

    private void createLetterKeys() {
        if (bengali) {
            addKeyRow(new String[]{
                "অ","আ","ই","ঈ","উ","ঊ","এ","ঐ","ও","ঔ"
            }, 43);

            addKeyRow(new String[]{
                "ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ","ঞ"
            }, 43);

            addKeyRow(new String[]{
                "ট","ঠ","ড","ঢ","ণ","ত","থ","দ","ধ"
            }, 43);

            addKeyRow(new String[]{
                "ন","প","ফ","ব","ভ","ম","য","র","ল"
            }, 43);

            addKeyRow(new String[]{
                "শ","ষ","স","হ","ড়","ঢ়","য়","ং","ঃ"
            }, 43);

        } else {
            addKeyRow(new String[]{
                "q","w","e","r","t","y","u","i","o","p"
            }, 43);

            addKeyRow(new String[]{
                "a","s","d","f","g","h","j","k","l"
            }, 43);

            addKeyRow(new String[]{
                "⇧","z","x","c","v","b","n","m","⌫"
            }, 43);
        }
    }

    private void createSymbolKeys() {
        addKeyRow(new String[]{
            "1","2","3","4","5","6","7","8","9","0"
        }, 43);

        addKeyRow(new String[]{
            "@","#","$","%","&","-","+","(",")"
        }, 43);

        addKeyRow(new String[]{
            "*","\"","'",":",";","!","?","⌫"
        }, 43);
    }

    private void createEmojiKeys() {
        addKeyRow(new String[]{
            "😀","😁","😂","🤣","😊","😍","🥰","😘"
        }, 43);

        addKeyRow(new String[]{
            "😎","🤔","😭","😡","👍","👎","❤️","🔥"
        }, 43);

        addKeyRow(new String[]{
            "🎉","🌹","🌸","⭐","🌙","☀️","🙏","💯"
        }, 43);
    }

    private void createBottomRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        addBottomButton(row, "?123", 1, () -> {
            symbols = !symbols;
            emojiMode = false;
            refresh();
        });

        addBottomButton(row, ",", 1, () -> insertText(","));

        addBottomButton(row, bengali ? "EN" : "বাংলা", 1,
            () -> {
                bengali = !bengali;
                saveSettings();
                refresh();
            });

        addBottomButton(row, "SPACE", 3,
            () -> insertText(" "));

        addBottomButton(row, ".", 1,
            () -> insertText("."));

        addBottomButton(row, "⌫", 1,
            this::deleteText);

        addBottomButton(row, "↵", 1,
            this::pressEnter);

        keyboard.addView(row);
    }

    private void addBottomButton(
        LinearLayout row,
        String label,
        int weight,
        Runnable action
    ) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(12);
        b.setTextColor(textColor());
        b.setAllCaps(false);
        b.setPadding(0, 0, 0, 0);
        b.setBackground(shape(specialBg()));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, dp(43), weight);

        p.setMargins(dp(2), dp(2), dp(2), dp(2));

        row.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private void createMenu() {
        addKeyRow(new String[]{"Settings","Language"}, 43);
        addKeyRow(new String[]{"Themes","Clipboard"}, 43);

        addKeyRow(new String[]{
            "Number Row","Height -","Height +"
        }, 43);

        addKeyRow(new String[]{"Close"}, 43);
    }

    private void menuAction(String item) {
        switch (item) {
            case "Settings":
                Toast.makeText(this,
                    "Keybort 2026 Settings",
                    Toast.LENGTH_SHORT).show();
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

            case "Height -":
                keyboardHeight =
                    Math.max(220, keyboardHeight - 20);
                saveSettings();
                break;

            case "Height +":
                keyboardHeight =
                    Math.min(380, keyboardHeight + 20);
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
            deleteText();
            return;
        }

        if (shift && !bengali && key.length() == 1) {
            key = key.toUpperCase();
            shift = false;
        }

        ic.commitText(key, 1);
    }

    private void deleteText() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.deleteSurroundingText(1, 0);
        }
    }

    private void pressEnter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText("\n", 1);
        }
    }

    private void insertText(String value) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(value, 1);
        }
    }

    private void pasteClipboard() {
        ClipboardManager cm =
            (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);

        if (cm != null && cm.hasPrimaryClip()) {
            ClipData clip = cm.getPrimaryClip();

            if (clip != null && clip.getItemCount() > 0) {
                CharSequence value =
                    clip.getItemAt(0).coerceToText(this);

                if (value != null) {
                    insertText(value.toString());
                }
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
        keyboardHeight = p.getInt("keyboard_height", 280);
    }

    private void saveSettings() {
        SharedPreferences p =
            getSharedPreferences("KeyboardSettings", MODE_PRIVATE);

        p.edit()
            .putBoolean("keyboard_bengali", bengali)
            .putBoolean("keyboard_number_row", numberRow)
            .putInt("keyboard_theme", theme)
            .putInt("keyboard_height", keyboardHeight)
            .apply();
    }
}
