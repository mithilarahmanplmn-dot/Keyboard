ackage com.keybort.keyboard;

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
    private int theme = 0;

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
        if (theme == 0) return Color.WHITE;
        if (theme == 1) return Color.rgb(18,18,18);
        return Color.rgb(5,10,25);
    }

    private int keyBg() {
        if (theme == 0) return Color.rgb(235,238,243);
        if (theme == 1) return Color.rgb(48,48,48);
        return Color.rgb(20,31,55);
    }

    private int txt() {
        return theme == 0 ? Color.BLACK : Color.WHITE;
    }

    private int accent() {
        if (theme == 0) return Color.GRAY;
        if (theme == 1) return Color.LTGRAY;
        return Color.rgb(0,170,255);
    }

    @Override
    public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(5,8,5,8);
        keyboard.setBackgroundColor(bg());

        // Toolbar
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER);
        addButton(toolbar, "📋", "CLIP");
        addButton(toolbar, "😀", "EMOJI");
        addButton(toolbar, "Hello", "SUGGEST");
        addButton(toolbar, "Thanks", "SUGGEST");
        addButton(toolbar, "Okay", "SUGGEST");
        keyboard.addView(toolbar);

        if (emojiMode) {
            for (String[] row : emojis) {
                addRow(row);
            }
        } else {
            String[][] selected = symbols ? numbers : letters;

            for (int r = 0; r < selected.length; r++) {
                LinearLayout line = new LinearLayout(this);
                line.setGravity(Gravity.CENTER);

                for (String value : selected[r]) {
                    String output = shift && !symbols
                        ? value.toUpperCase() : value;
                    addKey(line, output);
                }

                if (r == 2) addKey(line, "⌫");
                keyboard.addView(line);
            }
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);

        addKey(bottom, symbols ? "ABC" : "?123");
        addKey(bottom, "⇧");
        addKey(bottom, "SPACE");
        addKey(bottom, "🎨");
        addKey(bottom, "↵");

        keyboard.addView(bottom);

        return keyboard;
    }

    private void addRow(String[] values) {
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER);

        for (String value : values) {
            addKey(line, value);
        }

        keyboard.addView(line);
    }

    private void addButton(
        LinearLayout parent, String label, String action
    ) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setTextColor(txt());
        button.setAllCaps(false);
        button.setPadding(2,0,2,0);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(keyBg());
        shape.setCornerRadius(12);
        shape.setStroke(1, accent());
        button.setBackground(shape);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0,45,1);
        params.setMargins(2,3,2,3);
        parent.addView(button,params);

        button.setOnClickListener(v -> {
            if (action.equals("CLIP")) {
                showClipboard();
            } else if (action.equals("EMOJI")) {
                emojiMode = !emojiMode;
                setInputView(onCreateInputView());
            } else {
                insertText(label);
            }
        });
    }

    private void showClipboard() {
        ClipboardManager manager =
            (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

        if (manager == null || !manager.hasPrimaryClip()) {
            showClipText("Clipboard empty");
            return;
        }

        ClipData clip = manager.getPrimaryClip();

        if (clip == null || clip.getItemCount() == 0) {
            showClipText("Clipboard empty");
            return;
        }

        CharSequence copied = clip.getItemAt(0).coerceToText(this);

        if (copied == null || copied.length() == 0) {
            showClipText("No text copied");
        } else {
            showClipText(copied.toString());
        }
    }

    private void showClipText(String value) {
        LinearLayout panel = new LinearLayout(this);
        panel.setGravity(Gravity.CENTER);
        panel.setBackgroundColor(keyBg());

        Button item = new Button(this);
        item.setText(value.length() > 35
            ? value.substring(0,35) + "..." : value);
        item.setTextColor(txt());
        item.setAllCaps(false);

        panel.addView(item,
            new LinearLayout.LayoutParams(-1,48));

        item.setOnClickListener(v -> {
            if (!value.equals("Clipboard empty")
                && !value.equals("No text copied")) {
                insertText(value);
            }
        });

        if (keyboard.getChildCount() > 1
            && "CLIP_PANEL".equals(
                keyboard.getChildAt(1).getTag())) {
            keyboard.removeViewAt(1);
        }

        panel.setTag("CLIP_PANEL");
        keyboard.addView(panel,1);
    }

    private void addKey(LinearLayout parent, String value) {
        Button key = new Button(this);
        key.setText(value.equals("SPACE") ? "English" : value);
        key.setTextColor(txt());
        key.setTextSize(value.equals("SPACE") ? 13 : 17);
        key.setAllCaps(false);
        key.setTypeface(Typeface.DEFAULT_BOLD);
        key.setMinHeight(0);
        key.setMinimumHeight(0);
        key.setPadding(0,0,0,0);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(keyBg());
        shape.setCornerRadius(14);
        shape.setStroke(1,accent());
        key.setBackground(shape);

        float weight = value.equals("SPACE") ? 3.5f : 1f;

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0,50,weight);
        params.setMargins(3,4,3,4);

        parent.addView(key,params);
        key.setOnClickListener(v -> handleKey(value));
    }

    private void insertText(String value) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(value,1);
    }

    private void handleKey(String value) {
        if (value.equals("🎨")) {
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

        if (value.equals("⇧")) {
            shift = !shift;
            setInputView(onCreateInputView());
            return;
        }

        if (emojiMode) {
            insertText(value);
            return;
        }

        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        if (value.equals("SPACE")) {
            ic.commitText(" ",1);
        } else if (value.equals("⌫")) {
            ic.deleteSurroundingText(1,0);
        } else if (value.equals("↵")) {
            ic.commitText("\n",1);
        } else {
            ic.commitText(value,1);

            if (shift && !symbols) {
                shift = false;
                setInputView(onCreateInputView());
            }
        }
    }
}

}

