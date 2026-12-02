cat > app/src/main/java/com/keybort/keyboard/KeybortIME.javaD
package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.content.SharedPreferences;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class KeybortIME extends InputMethodService {

    private boolean bengali = false;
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
        keyboard.setPadding(dp(4), dp(5), dp(4), dp(5));
        keyboard.setMinimumHeight(dp(keyboardHeight));
        keyboard.setBackgroundColor(bg());

        createToolbar();

        if (menuOpen) {
            createMenu();
        } else if (emojiMode) {
            createEmoji();
        } else {
            createSuggestions();

            if (numberRow) {
                addRow(new String[]{"1","2","3","4","5","6","7","8","9","0"});
            }

            if (symbols) {
                createSymbols();
            } else if (bengali) {
                createBengali();
            } else {
                createEnglish();
            }

            createBottom();
        }

        return keyboard;
    }

    private void createToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.setOrientation(LinearLayout.HORIZONTAL);

        addToolbarButton(bar, "☰", () -> {
            menuOpen = !menuOpen;
            refresh();
        });

        addToolbarButton(bar, "🌐", () -> {
            bengali = !bengali;
            saveSettings();
            refresh();
        });

        addToolbarButton(bar, "😊", () -> {
            emojiMode = !emojiMode;
            refresh();
        });

        addToolbarButton(bar, "📋", this::pasteClipboard);

        addToolbarButton(bar, "GIF", () -> {
            Toast.makeText(this, "GIF অপশন পরে যুক্ত করা হবে", Toast.LENGTH_SHORT).show();
        });

        keyboard.addView(bar,
            new LinearLayout.LayoutParams(-1, dp(45)));
    }

    private void addToolbarButton(
        LinearLayout bar, String text, Runnable action
    ) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setTextColor(fg());
        b.setPadding(0, 0, 0, 0);
        b.setBackground(shape(keyColor()));
        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -1, 1);

        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        bar.addView(b, p);
    }

    private void createSuggestions() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        String[] words = bengali
            ? new String[]{"আমি", "তুমি", "ভালো"}
            : new String[]{"Hello", "Thanks", "Good"};

        for (String word : words) {
            TextView t = new TextView(this);
            t.setText(word);
            t.setTextSize(15);
            t.setTextColor(fg());
            t.setGravity(Gravity.CENTER);
            t.setOnClickListener(v -> insertText(word));

            row.addView(t,
                new LinearLayout.LayoutParams(0, dp(38), 1));
        }

        keyboard.addView(row);
    }

    private void createEnglish() {
        addRow(new String[]{
            "q","w","e","r","t","y","u","i","o","p"
        });

        addRow(new String[]{
            "a","s","d","f","g","h","j","k","l"
        });

        addRow(new String[]{
            "⇧","z","x","c","v","b","n","m","⌫"
        });
    }

    private void createBengali() {
        addRow(new String[]{
            "অ","আ","ই","ঈ","উ","ঊ","এ","ঐ","ও","ঔ"
        });

        addRow(new String[]{
            "ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ"
        });

        addRow(new String[]{
            "ট","ঠ","ড","ঢ","ণ","ত","থ","দ","ধ"
        });

        addRow(new String[]{
            "ন","প","ফ","ব","ভ","ম","য","র","ল"
        });

        addRow(new String[]{
            "শ","ষ","স","হ","া","ি","ী","ু","ূ"
        });
    }

    private void createSymbols() {
        addRow(new String[]{
            "1","2","3","4","5","6","7","8","9","0"
        });

        addRow(new String[]{
            "@","#","$","%","&","-","+","(",")"
        });

        addRow(new String[]{
            "*","\"","'",":",";","!","?","⌫"
        });
    }

    private void createEmoji() {
        addRow(new String[]{
            "😀","😂","🥰","😍","😎","😭"
        });

        addRow(new String[]{
            "😊","😇","😘","🤔","😴","😃"
        });

        addRow(new String[]{
            "❤️","👍","🙏","🔥","🎉","🌹"
        });

        addRow(new String[]{
            "ABC","🤣","😜","💯","⭐","🌙"
        });
    }

    private void createBottom() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        addBottomButton(row, "?123", () -> {
            symbols = !symbols;
            refresh();
        }, 1);

        addBottomButton(row, ",", () -> insertText(","), 1);

        addBottomButton(row, "English / বাংলা", () -> {
            bengali = !bengali;
            saveSettings();
            refresh();
        }, 3);

        addBottomButton(row, "Space", () -> insertText(" "), 2);

        addBottomButton(row, ".", () -> insertText("."), 1);

        addBottomButton(row, "↵", this::pressEnter, 1);

        keyboard.addView(row,
            new LinearLayout.LayoutParams(-1, dp(48)));
    }

    private void addBottomButton(
        LinearLayout row,
        String text,
        Runnable action,
        int weight
    ) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(12);
        b.setAllCaps(false);
        b.setTextColor(fg());
        b.setPadding(0, 0, 0, 0);
        b.setBackground(shape(keyColor()));
        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -1, weight);

        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(b, p);
    }

    private void addRow(String[] values) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        for (String value : values) {
            Button b = new Button(this);
            b.setText(value);
            b.setTextSize(17);
            b.setAllCaps(false);
            b.setPadding(0, 0, 0, 0);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setTextColor(fg());
            b.setTypeface(Typeface.DEFAULT);
            b.setBackground(shape(keyColor()));

            b.setOnClickListener(v -> {
                if (value.equals("⌫")) {
                    deleteText();
                } else if (value.equals("⇧")) {
                    Toast.makeText(this, "Shift", Toast.LENGTH_SHORT).show();
                } else if (value.equals("ABC")) {
                    emojiMode = false;
                    refresh();
                } else {
                    insertText(value);
                }
            });

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, -1, 1);

            p.setMargins(dp(2), dp(2), dp(2), dp(2));
            row.addView(b, p);
        }

        LinearLayout.LayoutParams rp =
            new LinearLayout.LayoutParams(-1, 0, 1);

        rp.setMargins(0, dp(2), 0, dp(2));
        keyboard.addView(row, rp);
    }

    private void createMenu() {
        addMenuButton("বাংলা / English", () -> {
            bengali = !bengali;
            saveSettings();
            menuOpen = false;
            refresh();
        });

        addMenuButton("Emoji Keyboard", () -> {
            emojiMode = true;
            menuOpen = false;
            refresh();
        });

        addMenuButton("Number Row ON / OFF", () -> {
            numberRow = !numberRow;
            saveSettings();
            menuOpen = false;
            refresh();
        });

        addMenuButton("Change Theme", () -> {
            theme = (theme + 1) % 3;
            saveSettings();
            menuOpen = false;
            refresh();
        });

        addMenuButton("Symbols", () -> {
            symbols = !symbols;
            menuOpen = false;
            refresh();
        });

        addMenuButton("Close Menu", () -> {
            menuOpen = false;
            refresh();
        });
    }

    private void addMenuButton(String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(fg());
        b.setBackground(shape(keyColor()));
        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(48));

        p.setMargins(dp(3), dp(3), dp(3), dp(3));
        keyboard.addView(b, p);
    }

    private void insertText(String text) {
        InputConnection ic = getCurrentInputConnection();

        if (ic != null) {
            ic.commitText(text, 1);
        }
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

    private void pasteClipboard() {
        try {
            ClipboardManager cm =
                (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

            if (cm != null && cm.hasPrimaryClip()) {
                ClipData clip = cm.getPrimaryClip();

                if (clip != null && clip.getItemCount() > 0) {
                    CharSequence value =
                        clip.getItemAt(0).coerceToText(this);

                    if (value != null) {
                        insertText(value.toString());
                    }
                }
            } else {
                Toast.makeText(this, "Clipboard খালি", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Clipboard কাজ করেনি", Toast.LENGTH_SHORT).show();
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

    private int bg() {
        if (theme == 0) return Color.WHITE;
        if (theme == 2) return Color.rgb(30, 30, 50);
        return Color.rgb(35, 39, 48);
    }

    private int keyColor() {
        if (theme == 0) return Color.rgb(230, 235, 245);
        if (theme == 2) return Color.rgb(90, 65, 150);
        return Color.rgb(65, 72, 85);
    }

    private int fg() {
        if (theme == 0) return Color.BLACK;
        return Color.WHITE;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(7));
        return d;
    }

    private int dp(int value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }
}D
cd ~/Keybort2026
wc -l app/src/main/java/com/keybort/keyboard/KeybortIME.java
cd ~/Keybort2026

echo "===== CODE LENGTH ====="
wc -l app/src/main/java/com/keybort/keyboard/KeybortIME.java

echo "===== FILE END ====="
tail -15 app/src/main/java/com/keybort/keyboard/KeybortIME.java

echo "===== JAVA COMPILATION CHECK ====="
cd ~/Keybort2026
tail -15 app/src/main/java/com/keybort/keyboard/KeybortIME.java
tail -15 app/src/main/java/com/keybort/keyboard/KeybortIME.java

wc -l app/src/main/java/com/keybort/keyboard/KeybortIME.java

q
