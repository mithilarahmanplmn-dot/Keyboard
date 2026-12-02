package com.keybort.keyboard;

import android.inputmethodservice.InputMethodService;
import android.content.SharedPreferences;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KeybortIME extends InputMethodService {

    private boolean bengali = false;
    private boolean shift = false;
    private boolean symbols = false;
    private boolean emojiMode = false;
    private boolean menuOpen = false;
    private boolean numberRow = true;
    private boolean avroMode = false;

    private int theme = 1;
    private int keyboardHeight = 280;

    private LinearLayout keyboard;
    private LinearLayout suggestionRow;

    private StringBuilder typedWord = new StringBuilder();

    private final String[] englishWords = {
        "hello", "help", "here", "hey", "her",
        "how", "home", "good", "great", "going",
        "thanks", "thank", "the", "this", "that",
        "you", "your", "yes", "please", "friend"
    };

    private final String[] bengaliWords = {
        "আমি", "আমার", "আমরা", "আপনি", "তুমি",
        "বাংলা", "ভালো", "ধন্যবাদ", "কেমন",
        "আছে", "হবে", "করব", "আজ", "কাল"
    };

    @Override
    public View onCreateInputView() {
        loadSettings();

        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(4, 5, 4, 5);
        keyboard.setBackgroundColor(bgColor());

        keyboard.setLayoutParams(new LinearLayout.LayoutParams(
            -1, keyboardHeight
        ));

        createToolbar();

        if (menuOpen) {
            createMenu();
            return keyboard;
        }

        createSuggestionBar();

        if (numberRow) {
            addRow(new String[]{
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
        updateSuggestions();

        return keyboard;
    }

    private int bgColor() {
        if (theme == 0) return Color.WHITE;
        if (theme == 2) return Color.rgb(45, 25, 75);
        return Color.rgb(24, 35, 58);
    }

    private int keyColor() {
        if (theme == 0) return Color.rgb(235, 238, 243);
        if (theme == 2) return Color.rgb(90, 55, 125);
        return Color.rgb(48, 63, 88);
    }

    private int textColor() {
        return theme == 0 ? Color.BLACK : Color.WHITE;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(12);
        return d;
    }

    private void createToolbar() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);

        addTool(row, "☰", () -> {
            menuOpen = !menuOpen;
            refresh();
        });

        addTool(row, "😊", () -> {
            emojiMode = !emojiMode;
            symbols = false;
            refresh();
        });

        addTool(row, "CLIP", this::pasteClipboard);

        addTool(row, bengali ? "বাংলা" : "EN", () -> {
            bengali = !bengali;
            saveSettings();
            refresh();
        });

        addTool(row, avroMode ? "অভ্র ON" : "অভ্র OFF", () -> {
            avroMode = !avroMode;
            bengali = false;
            typedWord.setLength(0);
            refresh();
        });

        addTool(row, "🎙", this::voiceTyping);

        addTool(row, "GIF", this::openGifSearch);

        addTool(row, "🎨", () -> {
            theme = (theme + 1) % 3;
            saveSettings();
            refresh();
        });

        keyboard.addView(row);
    }

    private void addTool(
        LinearLayout row,
        String label,
        Runnable action
    ) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(10);
        b.setTextColor(textColor());
        b.setPadding(2, 2, 2, 2);
        b.setBackground(shape(keyColor()));

        row.addView(b, new LinearLayout.LayoutParams(
            0, 43, 1
        ));

        b.setOnClickListener(v -> action.run());
    }

    private void createSuggestionBar() {
        suggestionRow = new LinearLayout(this);
        suggestionRow.setGravity(Gravity.CENTER);
        suggestionRow.setOrientation(LinearLayout.HORIZONTAL);

        keyboard.addView(suggestionRow,
            new LinearLayout.LayoutParams(-1, 40));
    }

    private void updateSuggestions() {
        if (suggestionRow == null) return;

        suggestionRow.removeAllViews();

        String prefix = typedWord.toString().toLowerCase(Locale.ROOT);

        List<String> matches = new ArrayList<>();

        if (!prefix.isEmpty()) {
            String[] words = bengali ? bengaliWords : englishWords;

            for (String word : words) {
                if (word.startsWith(prefix)) {
                    matches.add(word);
                }
            }
        }

        if (matches.isEmpty()) {
            addSuggestionButton(
                suggestionRow, "Suggestions", ""
            );
            return;
        }

        int count = Math.min(3, matches.size());

        for (int i = 0; i < count; i++) {
            String word = matches.get(i);
            addSuggestionButton(suggestionRow, word, word);
        }
    }

    private void addSuggestionButton(
        LinearLayout row,
        String label,
        String value
    ) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(12);
        b.setTextColor(textColor());
        b.setBackgroundColor(Color.TRANSPARENT);

        row.addView(b, new LinearLayout.LayoutParams(
            0, -1, 1
        ));

        b.setOnClickListener(v -> {
            if (!value.isEmpty()) {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null) {
                    ic.commitText(value, 1);
                }
                typedWord.setLength(0);
                updateSuggestions();
            }
        });
    }

    private void createLetterKeys() {
        if (bengali) {
            addRow(new String[]{
                "অ","আ","ই","ঈ","উ","ঊ","এ","ঐ","ও","ঔ"
            });

            addRow(new String[]{
                "ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ","ঞ"
            });

            addRow(new String[]{
                "ট","ঠ","ড","ঢ","ণ","ত","থ","দ","ধ","ন"
            });

            addRow(new String[]{
                "প","ফ","ব","ভ","ম","য","র","ল","শ"
            });

            addRow(new String[]{
                "ষ","স","হ","ড়","ঢ়","য়","ং","ঃ","⌫"
            });
        } else {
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
    }

    private void createSymbolKeys() {
        addRow(new String[]{
            "1","2","3","4","5","6","7","8","9","0"
        });

        addRow(new String[]{
            "@","#","$","%","&","-","+","(",")","/"
        });

        addRow(new String[]{
            "*","\"","'",":",";","!","?","⌫"
        });
    }

    private void createEmojiKeys() {
        addRow(new String[]{
            "😀","😂","🥰","😍","😎","😭","😊"
        });

        addRow(new String[]{
            "❤️","🔥","👍","🙏","🎉","🌹","💯"
        });

        addRow(new String[]{
            "😇","🤔","😴","😋","👏","✨","💙"
        });
    }

    private void addRow(String[] keys) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);

        for (String key : keys) {
            Button b = new Button(this);
            b.setText(key);
            b.setTextSize(17);
            b.setTextColor(textColor());
            b.setPadding(0, 0, 0, 0);
            b.setBackground(shape(keyColor()));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                    0, 46, 1
                );

            p.setMargins(2, 3, 2, 3);
            row.addView(b, p);

            b.setOnClickListener(v -> handleKey(key));
        }

        keyboard.addView(row);
    }

    private void createBottomRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        addBottomButton(row, "?123", () -> {
            symbols = !symbols;
            emojiMode = false;
            refresh();
        });

        addBottomButton(row, ",", () -> insertText(","));

        addBottomButton(row, "বাংলা/EN", () -> {
            bengali = !bengali;
            avroMode = false;
            saveSettings();
            refresh();
        });

        addBottomButton(row, "Space", () -> handleKey(" "));

        addBottomButton(row, ".", () -> handleKey("."));

        addBottomButton(row, "↵", () -> handleKey("\n"));

        keyboard.addView(row);
    }

    private void addBottomButton(
        LinearLayout row,
        String label,
        Runnable action
    ) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        b.setTextColor(textColor());
        b.setBackground(shape(keyColor()));

        row.addView(b, new LinearLayout.LayoutParams(
            0, 46, 1
        ));

        b.setOnClickListener(v -> action.run());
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
            if (typedWord.length() > 0) {
                typedWord.deleteCharAt(typedWord.length() - 1);

                if (typedWord.length() > 0) {
                    ic.setComposingText(typedWord.toString(), 1);
                } else {
                    ic.commitText("", 1);
                }
            } else {
                ic.deleteSurroundingText(1, 0);
            }

            updateSuggestions();
            return;
        }

        if (emojiMode || symbols) {
            ic.commitText(key, 1);
            return;
        }

        if (key.equals(" ") || key.equals(".") ||
            key.equals(",") || key.equals("\n")) {

            commitTyped();

            if (key.equals("\n")) {
                ic.sendKeyEvent(new android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_DOWN,
                    android.view.KeyEvent.KEYCODE_ENTER
                ));
                ic.sendKeyEvent(new android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_UP,
                    android.view.KeyEvent.KEYCODE_ENTER
                ));
            } else {
                ic.commitText(key, 1);
            }
            return;
        }

        if (!bengali && !avroMode && shift) {
            key = key.toUpperCase(Locale.ROOT);
            shift = false;
        }

        typedWord.append(key);
        ic.setComposingText(typedWord.toString(), 1);
        updateSuggestions();
    }

    private void commitTyped() {
        InputConnection ic = getCurrentInputConnection();

        if (ic == null || typedWord.length() == 0) return;

        String word = typedWord.toString();

        if (avroMode) {
            word = transliterate(word);
        }

        ic.commitText(word, 1);
        typedWord.setLength(0);
        updateSuggestions();
    }

    private String transliterate(String input) {
        String s = input.toLowerCase(Locale.ROOT);

        String[][] dictionary = {
            {"ami", "আমি"},
            {"amar", "আমার"},
            {"amra", "আমরা"},
            {"tumi", "তুমি"},
            {"tomar", "তোমার"},
            {"apni", "আপনি"},
            {"kemon", "কেমন"},
            {"valo", "ভালো"},
            {"bhalo", "ভালো"},
            {"bangla", "বাংলা"},
            {"dhonnobad", "ধন্যবাদ"},
            {"ki", "কি"},
            {"keno", "কেন"},
            {"kothay", "কোথায়"},
            {"hobe", "হবে"},
            {"ache", "আছে"},
            {"na", "না"},
            {"hya", "হ্যাঁ"},
            {"allah", "আল্লাহ"},
            {"assalamu", "আসসালামু"}
        };

        for (String[] item : dictionary) {
            if (s.equals(item[0])) {
                return item[1];
            }
        }

        String[][] map = {
            {"kh", "খ"}, {"gh", "ঘ"}, {"ch", "চ"},
            {"jh", "ঝ"}, {"th", "থ"}, {"dh", "ধ"},
            {"bh", "ভ"}, {"ph", "ফ"}, {"sh", "শ"},
            {"ng", "ং"}, {"aa", "আ"}, {"ii", "ঈ"},
            {"uu", "ঊ"}, {"a", "া"}, {"i", "ি"},
            {"u", "ু"}, {"e", "ে"}, {"o", "ো"},
            {"k", "ক"}, {"g", "গ"}, {"c", "চ"},
            {"j", "জ"}, {"t", "ত"}, {"d", "দ"},
            {"n", "ন"}, {"p", "প"}, {"f", "ফ"},
            {"b", "ব"}, {"m", "ম"}, {"r", "র"},
            {"l", "ল"}, {"s", "স"}, {"h", "হ"},
            {"y", "য়"}, {"w", "ও"}
        };

        for (String[] item : map) {
            s = s.replace(item[0], item[1]);
        }

        return s;
    }

    private void insertText(String value) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            commitTyped();
            ic.commitText(value, 1);
        }
    }

    private void pasteClipboard() {
        try {
            ClipboardManager cm =
                (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

            if (cm != null && cm.hasPrimaryClip()) {
                ClipData data = cm.getPrimaryClip();

                if (data != null && data.getItemCount() > 0) {
                    CharSequence text = data.getItemAt(0).coerceToText(this);
                    insertText(text.toString());
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Clipboard error",
                Toast.LENGTH_SHORT).show();
        }
    }

    private void voiceTyping() {
        try {
            Intent intent = new Intent(
                "android.speech.action.RECOGNIZE_SPEECH"
            );

            intent.putExtra(
                "android.speech.extra.LANGUAGE_MODEL",
                "free_form"
            );

            intent.putExtra(
                "android.speech.extra.LANGUAGE",
                bengali ? "bn-BD" : "en-US"
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(this,
                "Voice service পাওয়া যায়নি",
                Toast.LENGTH_LONG).show();
        }
    }

    private void openGifSearch() {
        try {
            Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://giphy.com/")
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(this, "GIF খুলতে সমস্যা হয়েছে",
                Toast.LENGTH_SHORT).show();
        }
    }

    private void createMenu() {
        addRow(new String[]{"Settings", "Language"});
        addRow(new String[]{"Themes", "Clipboard"});
        addRow(new String[]{"Number Row", "Height +"});
        addRow(new String[]{"Height -", "Close"});
    }

    private void menuAction(String action) {
        switch (action) {
            case "Language":
                bengali = !bengali;
                break;

            case "Themes":
                theme = (theme + 1) % 3;
                break;

            case "Number Row":
                numberRow = !numberRow;
                break;

            case "Height +":
                keyboardHeight = Math.min(400, keyboardHeight + 20);
                break;

            case "Height -":
                keyboardHeight = Math.max(220, keyboardHeight - 20);
                break;

            case "Clipboard":
                pasteClipboard();
                break;

            case "Settings":
                Toast.makeText(this, "Keyboard Settings",
                    Toast.LENGTH_SHORT).show();
                break;

            case "Close":
                menuOpen = false;
                break;
        }

        saveSettings();
        refresh();
    }

    private void refresh() {
        setInputView(onCreateInputView());
    }

    private void loadSettings() {
        SharedPreferences sp = getSharedPreferences(
            "KeyboardSettings", MODE_PRIVATE
        );

        bengali = sp.getBoolean("keyboard_bengali", false);
        numberRow = sp.getBoolean("keyboard_number_row", true);
        theme = sp.getInt("keyboard_theme", 1);
        keyboardHeight = sp.getInt("keyboard_height", 280);
    }

    private void saveSettings() {
        SharedPreferences sp = getSharedPreferences(
            "KeyboardSettings", MODE_PRIVATE
        );

        sp.edit()
            .putBoolean("keyboard_bengali", bengali)
            .putBoolean("keyboard_number_row", numberRow)
            .putInt("keyboard_theme", theme)
            .putInt("keyboard_height", keyboardHeight)
            .apply();
    }
}
