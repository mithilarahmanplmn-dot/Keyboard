package com.keybort.keyboard;

import android.os.Build;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.view.HapticFeedbackConstants;

import android.content.IntentFilter;

import android.content.Intent;

import android.content.Context;

import android.content.BroadcastReceiver;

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
import java.util.Locale;

public class KeybortIME extends InputMethodService {

    private boolean bengali = false;
    private boolean shift = false;
    private boolean symbols = false;
    private boolean emojiMode = false;
    private boolean menuOpen = false;
    private boolean numberRow = true;
    private boolean autoCorrection = true;
    private boolean suggestionsEnabled = true;
    private boolean voiceEnabled = true;
    private boolean emojiEnabled = true;
    private boolean keySoundEnabled = false;
    private boolean keyVibrationEnabled = false;
    private ToneGenerator toneGenerator;
    private int theme = 1;
    private int bengaliScale = 100;
    private int emojiCategory = 0;

    private LinearLayout keyboard;
    private LinearLayout suggestionRow;
    private String typedWord = "";

    private final BroadcastReceiver voiceReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String text = intent.getStringExtra("text");
            InputConnection ic = getCurrentInputConnection();

            if (ic != null && text != null && !text.trim().isEmpty()) {
                ic.commitText(text, 1);
                typedWord = "";
            }
        }
    };


    private final String[] englishWords = {
        "hello","help","happy","how","home","good","great",
        "thanks","thank","please","friend","love","beautiful",
        "welcome","world","today","tomorrow","what","where",
        "when","why","you","your","have","goodbye","morning",
        "because","computer","keyboard","phone","school"
    };

    private final String[] bengaliWords = {
        "আমি","আমার","আমরা","আপনি","তুমি","তোমার","বাংলা",
        "বাংলাদেশ","ভালো","ভালোবাসা","ধন্যবাদ","কেমন",
        "আছি","আছে","করছি","করবে","যাবো","আজ","কাল",
        "সুন্দর","বন্ধু","পরিবার","পৃথিবী","মানুষ","শিক্ষা",
        "স্কুল","বই","পানি","খাবার","অনেক","হ্যাঁ","না",
        "কেন","কোথায়","কখন","কিভাবে","আসসালামু"
    };

    private final String[][] emojiCategories = {
        {"😀","😁","😂","🤣","😊","😃","😄","😅","😉","😍",
         "🥰","😘","😎","🤔","😭","😡","🥳","😴","😇","🤗"},
        {"❤️","🧡","💛","💚","💙","💜","🖤","🤍","🤎","💔",
         "💕","💞","💓","💗","💖","💘","💝","💟","❣️","♥️"},
        {"👍","👎","👏","🙌","🙏","👌","✌️","🤞","🤟","🤘",
         "👋","✋","🫶","💪","👆","👇","👉","👈","☝️","🤝"},
        {"🌸","🌹","🌺","🌻","🌼","🌷","💐","🌱","🌿","🍀",
         "🌳","🌴","🌵","🍁","🍂","🍃","🌈","☀️","🌙","⭐"},
        {"🎉","🎊","🎁","🎂","🎈","🏆","🥇","⚽","🏏","🎮",
         "📱","💻","⌚","📷","🎵","🎧","🚗","✈️","🏠","📚"}
    };

    private final String[] emojiNames = {
        "Smile","Hearts","Hands","Nature","Things"
    };

    @Override
    public void onCreate() {
        super.onCreate();

        IntentFilter filter =
            new IntentFilter("com.keybort.keyboard.VOICE_RESULT");

        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(voiceReceiver, filter,
                Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(voiceReceiver, filter);
        }
    }

    private void performKeyFeedback(View view) {
        if (keyVibrationEnabled) {
            view.performHapticFeedback(
                HapticFeedbackConstants.VIRTUAL_KEY
            );
        }

        if (keySoundEnabled) {
            try {
                if (toneGenerator == null) {
                    toneGenerator = new ToneGenerator(
                        AudioManager.STREAM_SYSTEM, 35
                    );
                }
                toneGenerator.startTone(
                    ToneGenerator.TONE_PROP_BEEP, 35
                );
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void onDestroy() {
        try {
            unregisterReceiver(voiceReceiver);
        } catch (Exception ignored) {
        }

        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }

        super.onDestroy();
    }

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

        if (!symbols && !emojiMode) {
            createSuggestionRow();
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

        if (emojiEnabled) {
            toolbar(row, "😊", () -> {
                emojiMode = !emojiMode;
                symbols = false;
                refresh();
            });
        }

        toolbar(row, "CLIP", this::pasteClipboard);

        if (voiceEnabled) {
            toolbar(row, "🎙", this::startVoiceInput);
        }

        toolbar(row, bengali ? "বাংলা" : "EN", () -> {
            bengali = !bengali;
            typedWord = "";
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
            b.setTextSize(bengali ? 17f * bengaliScale / 100f : 17f);
            b.setTextColor(textColor());
            b.setAllCaps(false);
            b.setPadding(0, 0, 0, 0);
            b.setBackground(shape(keyBg()));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, dp(bengali ? 48 * bengaliScale / 100 : 48), 1);
            p.setMargins(dp(2), dp(2), dp(2), dp(2));

            row.addView(b, p);
            b.setOnClickListener(v -> {
                if (menuOpen) {
                    menuAction(item);
                } else {
                    performKeyFeedback(b);
                    handleKey(item);
                }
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
        LinearLayout categories = new LinearLayout(this);
        categories.setGravity(Gravity.CENTER);

        for (int i = 0; i < emojiNames.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setText(emojiNames[i]);
            b.setTextSize(10);
            b.setAllCaps(false);
            b.setTextColor(textColor());
            b.setBackground(shape(
                emojiCategory == i ? specialBg() : keyBg()
            ));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, dp(40), 1);
            p.setMargins(dp(1), dp(2), dp(1), dp(2));
            categories.addView(b, p);

            b.setOnClickListener(v -> {
                emojiCategory = index;
                refresh();
            });
        }

        keyboard.addView(categories);

        String[] selected = emojiCategories[emojiCategory];

        for (int start = 0; start < selected.length; start += 5) {
            int end = Math.min(start + 5, selected.length);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER);

            for (int j = start; j < end; j++) {
                String emoji = selected[j];
                Button b = new Button(this);
                b.setText(emoji);
                b.setTextSize(25);
                b.setPadding(0, 0, 0, 0);
                b.setTextColor(textColor());
                b.setBackground(shape(keyBg()));

                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(0, dp(48), 1);
                p.setMargins(dp(2), dp(2), dp(2), dp(2));
                row.addView(b, p);

                b.setOnClickListener(v -> {
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.commitText(emoji, 1);
                });
            }

            keyboard.addView(row);
        }
    }

    private void createSuggestionRow() {
        suggestionRow = new LinearLayout(this);
        suggestionRow.setGravity(Gravity.CENTER);
        keyboard.addView(suggestionRow);
        updateSuggestions();
    }

    private void updateSuggestions() {
        if (suggestionRow == null) return;
        suggestionRow.removeAllViews();

        if (!suggestionsEnabled) {
            suggestionRow.setVisibility(View.GONE);
            return;
        }
        suggestionRow.setVisibility(View.VISIBLE);

        String[] dictionary = bengali ? bengaliWords : englishWords;
        String prefix = typedWord.toLowerCase(Locale.ROOT);
        int count = 0;

        if (!prefix.isEmpty()) {
            for (String word : dictionary) {
                if (word.startsWith(prefix)) {
                    addSuggestion(word);
                    count++;
                    if (count >= 3) break;
                }
            }
        }

        SharedPreferences prefs =
            getSharedPreferences("KeyboardSettings", MODE_PRIVATE);

        java.util.Set<String> personalWords =
            prefs.getStringSet("personal_dictionary",
                java.util.Collections.emptySet());

        if (!prefix.isEmpty() && personalWords != null) {
            for (String word : personalWords) {
                if (word.toLowerCase(Locale.ROOT).startsWith(prefix)
                    && count < 3) {
                    addSuggestion(word);
                    count++;
                }
            }
        }

        if (count == 0) {
            addSuggestion(bengali ? "বাংলা" : "Suggestions");
        }
    }

    private void addSuggestion(String word) {
        Button b = new Button(this);
        b.setText(word);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setTextColor(textColor());
        b.setBackground(shape(specialBg()));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, dp(38), 1);
        p.setMargins(dp(3), dp(2), dp(3), dp(2));

        suggestionRow.addView(b, p);

        b.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null && !typedWord.isEmpty()) {
                ic.deleteSurroundingText(typedWord.length(), 0);
                ic.commitText(word + " ", 1);
                typedWord = "";
                updateSuggestions();
            }
        });
    }

    private String correctWord(String input) {
        String w = input.toLowerCase(Locale.ROOT);

        String[][] corrections = {
            {"helo","hello"},
            {"helllo","hello"},
            {"thnaks","thanks"},
            {"teh","the"},
            {"adn","and"},
            {"frend","friend"},
            {"goood","good"},
            {"pleese","please"},
            {"wrold","world"},
            {"becaus","because"}
        };

        for (String[] pair : corrections) {
            if (w.equals(pair[0])) return pair[1];
        }
        return input;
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
        bottom(row, "Space", 4, () -> insertText(" "));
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
                Toast.makeText(this, "Keyboard Settings",
                    Toast.LENGTH_SHORT).show();
                break;
            case "Language":
                bengali = !bengali;
                typedWord = "";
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
            if (!typedWord.isEmpty()) {
                typedWord = typedWord.substring(
                    0, typedWord.length() - 1
                );
            }
            updateSuggestions();
            return;
        }

        if (key.length() == 1 &&
            Character.isLetter(key.charAt(0))) {
            if (shift && !bengali) {
                key = key.toUpperCase(Locale.ROOT);
                shift = false;
            }

            ic.commitText(key, 1);
            typedWord += key.toLowerCase(Locale.ROOT);
            updateSuggestions();
            return;
        }

        ic.commitText(key, 1);
    }

    private void insertText(String value) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        if (value.equals(" ") && !typedWord.isEmpty()
            && !bengali && autoCorrection) {
            String corrected = correctWord(typedWord);

            if (!corrected.equals(typedWord)) {
                ic.deleteSurroundingText(typedWord.length(), 0);
                ic.commitText(corrected + " ", 1);
            } else {
                ic.commitText(" ", 1);
            }

            typedWord = "";
            updateSuggestions();
            return;
        }

        ic.commitText(value, 1);
        typedWord = "";
        updateSuggestions();
    }


    private void startVoiceInput() {
        if (!voiceEnabled) {
            Toast.makeText(this, "Voice Typing বন্ধ আছে",
                Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, VoiceActivity.class);
        intent.putExtra("language", bengali ? "bn-BD" : "en-US");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Voice চালু করা যায়নি",
                Toast.LENGTH_SHORT).show();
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
        bengaliScale = p.getInt("bengali_keyboard_scale", 100);
        autoCorrection = p.getBoolean("auto_correct", true);
        suggestionsEnabled = p.getBoolean("suggestions_enabled", true);
        voiceEnabled = p.getBoolean("voice_enabled", true);
        emojiEnabled = p.getBoolean("emoji_enabled", true);
        keySoundEnabled = p.getBoolean("key_sound", false);
        keyVibrationEnabled = p.getBoolean("key_vibration", false);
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
