
package com.keybort.keyboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public class MainActivity extends Activity {

    private LinearLayout root;
    private SharedPreferences prefs;

    private int blue = Color.rgb(35,110,210);
    private boolean dark = false;

    private int dp(int n) {
        return (int)(n * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color,int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value,int size,int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private void openKeyboardSettings() {
        startActivity(new Intent(
            Settings.ACTION_INPUT_METHOD_SETTINGS
        ));
    }

    private void selectKeyboard() {
        InputMethodManager imm =
            (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);

        if (imm != null) imm.showInputMethodPicker();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
            "KeyboardSettings", MODE_PRIVATE
        );

        dark = prefs.getBoolean("home_dark", false);
        showHome();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (prefs != null) {
            dark = prefs.getBoolean("home_dark", false);
            showHome();
        }
    }


    private void showHome() {
        int fg = Color.rgb(32,33,36);
        int muted = Color.rgb(100,105,115);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20),dp(25),dp(20),dp(25));

        TextView heading = text("Settings",27,fg);
        heading.setTypeface(null,Typeface.BOLD);
        content.addView(heading);

        TextView subtitle = text("Keybort 2026",14,muted);
        subtitle.setPadding(0,dp(5),0,dp(20));
        content.addView(subtitle);

        TextView setup = text("Keyboard setup",16,fg);
        setup.setTypeface(null,Typeface.BOLD);
        content.addView(setup);

        Button enable = makeButton(
            "ENABLE KEYBOARD",Color.rgb(26,115,232),Color.WHITE
        );
        enable.setOnClickListener(v -> openKeyboardSettings());
        content.addView(enable);

        Button select = makeButton(
            "SELECT KEYBOARD",Color.rgb(232,240,254),
            Color.rgb(26,115,232)
        );
        select.setOnClickListener(v -> selectKeyboard());
        content.addView(select);

        TextView section = text("Keyboard settings",16,fg);
        section.setTypeface(null,Typeface.BOLD);
        section.setPadding(0,dp(25),0,dp(10));
        content.addView(section);

        addOption(content,"🌐","Languages","Languages and layouts",Color.WHITE,fg,muted);
        addOption(content,"⚙","Preferences","Number row and keyboard size",Color.WHITE,fg,muted);
        addOption(content,"🎨","Themes","Colors and appearance",Color.WHITE,fg,muted);
        addOption(content,"✍","Text Correction","Suggestions and auto correction",Color.WHITE,fg,muted);
        addOption(content,"↔","Glide Typing","Gesture typing settings",Color.WHITE,fg,muted);
        addOption(content,"🎙","Voice Typing","Voice input settings",Color.WHITE,fg,muted);
        addOption(content,"📋","Clipboard","Clipboard settings",Color.WHITE,fg,muted);
        addOption(content,"😀","Emoji, GIF & Stickers","Emoji and sticker settings",Color.WHITE,fg,muted);
        addOption(content,"📖","Dictionary","Personal dictionary",Color.WHITE,fg,muted);
        addOption(content,"🔎","Search","Keyboard search settings",Color.WHITE,fg,muted);
        addOption(content,"⚡","Advanced","Sound and vibration settings",Color.WHITE,fg,muted);
        addOption(content,"🔒","Privacy","Privacy and data settings",Color.WHITE,fg,muted);
        addOption(content,"ⓘ","About","Version and app information",Color.WHITE,fg,muted);

        TextView footer = text("KEYBORT 2026 • VERSION 1.0",11,muted);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0,dp(25),0,dp(15));
        content.addView(footer);

        scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,-1));
        setContentView(root);
    }

    private Button makeButton(
        String label,int background,int foreground
    ) {
        Button b = new Button(this);

        b.setText(label);
        b.setTextSize(13);
        b.setTextColor(foreground);
        b.setAllCaps(false);
        b.setTypeface(null,Typeface.BOLD);
        b.setBackground(shape(background,14));
        b.setPadding(dp(12),0,dp(12),0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,dp(50));

        p.setMargins(0,dp(10),0,0);
        b.setLayoutParams(p);

        return b;
    }


    private void addOption(
        LinearLayout parent,String icon,String title,
        String subtitle,int card,int fg,int muted
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(5),dp(8),dp(5),dp(8));
        row.setBackgroundColor(Color.WHITE);

        TextView symbol = text(icon,23,Color.rgb(95,99,104));
        symbol.setGravity(Gravity.CENTER);
        row.addView(symbol,new LinearLayout.LayoutParams(dp(45),dp(48)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(12),0,0,0);
        labels.addView(text(title,15,fg));
        labels.addView(text(subtitle,12,muted));

        row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        row.addView(text("›",25,muted));

        row.setOnClickListener(v -> {
            if (title.equals("Languages")) {
                showLanguageDialog();
            } else if (title.equals("Themes")) {
                showThemeDialog();
            } else if (title.equals("Preferences")) {
                showPreferencesDialog();
            } else if (title.equals("About")) {
                showAbout();
            } else {
                new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setMessage("এই সেটিংটি পরের ধাপে কার্যকরভাবে যুক্ত করা হবে।")
                    .setPositiveButton("OK",null)
                    .show();
            }
        });

        parent.addView(row,new LinearLayout.LayoutParams(-1,dp(68)));

        TextView divider = new TextView(this);
        divider.setBackgroundColor(Color.rgb(235,235,235));
        parent.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));
    }

    private void showLanguageDialog() {

        String[] languages = {
            "English",
            "বাংলা"
        };

        int selected = prefs.getBoolean(
            "keyboard_bengali",false
        ) ? 1 : 0;

        new AlertDialog.Builder(this)
            .setTitle("Choose Language")
            .setSingleChoiceItems(
                languages,selected,(dialog,which) -> {

                    prefs.edit()
                        .putBoolean(
                            "keyboard_bengali",which == 1
                        )
                        .apply();

                    dialog.dismiss();

                    Toast.makeText(
                        this,"Language saved",
                        Toast.LENGTH_SHORT
                    ).show();
                })
            .setNegativeButton("Close",null)
            .show();
    }

    private void showThemeDialog() {

        String[] themes = {
            "Light Theme",
            "Dark Blue Theme",
            "Purple Theme"
        };

        int selected = prefs.getInt("keyboard_theme",1);

        new AlertDialog.Builder(this)
            .setTitle("Choose Keyboard Theme")
            .setSingleChoiceItems(
                themes,selected,(dialog,which) -> {

                    prefs.edit()
                        .putInt("keyboard_theme",which)
                        .apply();

                    dialog.dismiss();

                    Toast.makeText(
                        this,"Theme saved",
                        Toast.LENGTH_SHORT
                    ).show();
                })
            .setNegativeButton("Close",null)
            .show();
    }

    private void showPreferencesDialog() {

        String[] options = {
            "Number Row ON",
            "Number Row OFF",
            "Keyboard Height 240",
            "Keyboard Height 280",
            "Keyboard Height 320",
            "Keyboard Height 360"
        };

        new AlertDialog.Builder(this)
            .setTitle("Keyboard Preferences")
            .setItems(options,(dialog,which) -> {

                SharedPreferences.Editor editor =
                    prefs.edit();

                if (which == 0) {
                    editor.putBoolean(
                        "keyboard_number_row",true
                    );

                } else if (which == 1) {
                    editor.putBoolean(
                        "keyboard_number_row",false
                    );

                } else {
                    int[] heights = {
                        240,280,320,360
                    };

                    editor.putInt(
                        "keyboard_height",
                        heights[which - 2]
                    );
                }

                editor.apply();

                Toast.makeText(
                    this,"Preference saved",
                    Toast.LENGTH_SHORT
                ).show();
            })
            .setNegativeButton("Close",null)
            .show();
    }

    private void showAbout() {

        new AlertDialog.Builder(this)
            .setTitle("Keyboard 2026")
            .setMessage(
                "Your Keyboard, Your Style.\n\n" +
                "Version: 1.0\n" +
                "Language: English and Bengali\n" +
                "Made with Android Java."
            )
            .setPositiveButton("OK",null)
            .show();
    }
}

