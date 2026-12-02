
package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.View;
import android.view.Gravity;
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

    private SharedPreferences prefs;

    @Override
    public View onCreateInputView() {
        prefs = getSharedPreferences("KeyboardSettings", MODE_PRIVATE);
        loadSettings();

        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(dp(5), dp(5), dp(5), dp(5));
        keyboard.setBackgroundColor(bg());

        createToolbar();

        if (menuOpen) {
            createMenu();
        }

        if (numberRow) {
            addRow(new String[]{"1","2","3","4","5","6","7","8","9","0"}, 42);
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

    private void loadSettings() {
        bengali = prefs.getBoolean("keyboard_bengali", false);
        numberRow = prefs.getBoolean("keyboard_number_row", true);
        theme = prefs.getInt("keyboard_theme", 1);
        keyboardHeight = prefs.getInt("keyboard_height", 280);
    }

    private void saveSettings() {
        prefs.edit()
                .putBoolean("keyboard_bengali", bengali)
                .putBoolean("keyboard_number_row", numberRow)
                .putInt("keyboard_theme", theme)
                .putInt("keyboard_height", keyboardHeight)
                .apply();
    }

    private int bg() {
        if (theme == 0) return Color.WHITE;
        if (theme == 2) return Color.rgb(35, 35, 50);
        return Color.rgb(30, 35, 45);
    }

    private int keyBg() {
        if (theme == 0) return Color.rgb(245, 245, 250);
        if (theme == 2) return Color.rgb(55, 55, 75);
        return Color.rgb(65, 72, 85);
    }

    private int specialBg() {
        if (theme == 0) return Color.rgb(210, 220, 240);
        if (theme == 2) return Color.rgb(85, 95, 145);
        return Color.rgb(75, 105, 155);
    }

    private int textColor() {
        return theme == 0 ? Color.BLACK : Color.WHITE;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(7));
        drawable.setStroke(dp(1), Color.argb(25, 255, 255, 255));
        return drawable;
    }

    private void createToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(0, 0, 0, dp(5));

        addTopButton(bar, "☰", () -> {
            menuOpen = !menuOpen;
            refresh();
        });

        addTopButton(bar, "😊", () -> {
            emojiMode = !emojiMode;
            symbols = false;
            refresh();
        });

        addTopButton(bar, "📋", () -> pasteClipboard());

        addTopButton(bar, bengali ? "বাংলা" : "EN", () -> {
            bengali = !bengali;
            saveSettings();
            refresh();
        });

        addTopButton(bar, "🎨", () -> {
            theme = (theme + 1) % 3;
            saveSettings();
            refresh();
        });

        keyboard.addView(bar);
    }

    private void addTopButton(LinearLayout parent, String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setTextColor(textColor());
        button.setAllCaps(false);
        button.setPadding(0, 0, 0, 0);
        button.setBackground(shape(keyBg()));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dp(40), 1);
        params.setMargins(dp(2), 0, dp(2), 0);

        parent.addView(button, params);
        button.setOnClickListener(v -> action.run());
    }

    private void createMenu() {
        addRow(new String[]{"Language", "Theme", "Clipboard", "Settings"}, 42);

        addRow(new String[]{
                "Number Row", "Height -", "Height +", "About"
        }, 42);

        addRow(new String[]{"Close Menu"}, 42);
    }

    private void addRow(String[] items, int height) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);

        for (String item : items) {
            Button button = new Button(this);
            button.setText(item);
            button.setTextSize(13);
            button.setTextColor(textColor());
            button.setAllCaps(false);
            button.setPadding(dp(2), 0, dp(2), 0);
            button.setBackground(shape(keyBg()));

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(0, dp(height), 1);
            params.setMargins(dp(2), dp(2), dp(2), dp(2));

            row.addView(button, params);
            button.setOnClickListener(v -> menuAction(item));
        }

        keyboard.addView(row);
    }

    private void menuAction(String item) {
        switch (item) {
            case "Language":
                bengali = !bengali;
                saveSettings();
                break;

            case "Theme":
                theme = (theme + 1) % 3;
                saveSettings();
                break;

            case "Clipboard":
                pasteClipboard();
                return;

            case "Settings":
                try {
                    Intent intent = new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Settings খুলতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show();
                }
                return;

            case "Number Row":
                numberRow = !numberRow;
                saveSettings();
                break;

            case "Height -":
                keyboardHeight = Math.max(200, keyboardHeight - 20);
                saveSettings();
                break;

            case "Height +":
                keyboardHeight = Math.min(400, keyboardHeight + 20);
                saveSettings();
                break;

            case "About":
                Toast.makeText(this, "Keyboard 2026", Toast.LENGTH_SHORT).show();
                return;

            case "Close Menu":
                menuOpen = false;
                break;
        }

        refresh();
    }

    private void createLetterKeys() {
        if (bengali) {
            addRow(new String[]{"অ","আ","ই","ঈ","উ","ঊ","এ","ঐ","ও","ঔ"}, 48);
            addRow(new String[]{"ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ","ঞ"}, 48);
            addRow(new String[]{"ট","ঠ","ড","ঢ","ণ","ত","থ","দ","ধ"}, 48);
            addRow(new String[]{"ন","প","ফ","ব","ভ","ম","য","র","ল"}, 48);
            addRow(new String[]{"শ","ষ","স","হ","ড়","ঢ়","য়","ং","ঃ"}, 48);
        } else {
            addRow(new String[]{"q","w","e","r","t","y","u","i","o","p"}, 48);
            addRow(new String[]{"a","s","d","f","g","h","j","k","l"}, 48);
            addRow(new String[]{"⇧","z","x","c","v","b","n","m","⌫"}, 48);
        }
    }

    private void createSymbolKeys() {
        addRow(new String[]{"1","2","3","4","5","6","7","8","9","0"}, 48);
        addRow(new String[]{"@","#","$","%","&","-","+","(",")"}, 48);
        addRow(new String[]{"*","\"","' ",":",";","!","?","⌫"}, 48);
    }

    private void createEmojiKeys() {
        addRow(new String[]{"😀","😁","😂","🤣","😊","😍","🥰","😘"}, 48);
        addRow(new String[]{"😎","😭","😡","👍","👎","❤️","🔥","🎉"}, 48);
        addRow(new String[]{"🐱","🐶","🌹","🌸","⭐","🌙","☀️","💯"}, 48);
    }

    private void createBottomRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);

        addBottomButton(row, "?123", 1, () -> {
            symbols = !symbols;
            emojiMode = false;
            refresh();
        });

        addBottomButton(row, ",", 1, () -> insertText(","));

        addBottomButton(row, "English / বাংলা", 4, () -> {
            bengali = !bengali;
            saveSettings();
            refresh();
        });

        addBottomButton(row, ".", 1, () -> insertText("."));

        addBottomButton(row, "↵", 1, () -> insertText("\n"));

        keyboard.addView(row);
    }

    private void addBottomButton(
            LinearLayout row, String text, int weight, Runnable action) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setTextColor(textColor());
        button.setAllCaps(false);
        button.setPadding(0, 0, 0, 0);
        button.setBackground(shape(specialBg()));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dp(45), weight);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));

        row.addView(button, params);
        button.setOnClickListener(v -> action.run());
    }

    private void addKey(LinearLayout row, String text, int weight) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(18);
        button.setTypeface(Typeface.DEFAULT);
        button.setTextColor(textColor());
        button.setAllCaps(false);
        button.setPadding(0, 0, 0, 0);
        button.setBackground(shape(keyBg()));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dp(48), weight);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));

        row.addView(button, params);
        button.setOnClickListener(v -> handleKey(text));
    }

    private void insertText(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(text, 1);
        }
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

        if (emojiMode) {
            insertText(key);
            return;
        }

        if (shift && !bengali && key.length() == 1) {
            key = key.toUpperCase();
            shift = false;
        }

        insertText(key);
    }

    private void pasteClipboard() {
        try {
            ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

            if (clipboard != null && clipboard.hasPrimaryClip()) {
                ClipData clip = clipboard.getPrimaryClip();

                if (clip != null && clip.getItemCount() > 0) {
                    CharSequence text = clip.getItemAt(0).coerceToText(this);
                    if (text != null) insertText(text.toString());
                }
            } else {
                Toast.makeText(this, "Clipboard খালি", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Clipboard ব্যবহার করা যায়নি", Toast.LENGTH_SHORT).show();
        }
    }

    private void refresh() {
        setInputView(onCreateInputView());
    }
}

