
package com.keybort.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public class MainActivity extends Activity {

    private LinearLayout root;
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
        showHome();
    }

    private void showHome() {
        int bg = dark ? Color.rgb(18,22,32) :
            Color.rgb(244,246,250);
        int card = dark ? Color.rgb(35,41,53) : Color.WHITE;
        int fg = dark ? Color.WHITE : Color.rgb(30,38,52);
        int muted = dark ? Color.LTGRAY : Color.rgb(105,115,130);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(22),dp(20),dp(20));
        root.setBackgroundColor(bg);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView logo = text("⌨",32,blue);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(shape(
            dark ? Color.rgb(37,65,105) :
            Color.rgb(222,235,255),18
        ));
        header.addView(logo,new LinearLayout.LayoutParams(
            dp(58),dp(58)
        ));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(12),0,0,0);

        TextView title = text("Keyboard 2026",22,fg);
        title.setTypeface(null,Typeface.BOLD);
        TextView subtitle = text("SMART KEYBOARD",11,muted);
        brand.addView(title);
        brand.addView(subtitle);

        header.addView(brand,new LinearLayout.LayoutParams(
            0,dp(60),1
        ));
        content.addView(header);

        TextView welcome = text("Welcome!",28,fg);
        welcome.setTypeface(null,Typeface.BOLD);
        welcome.setPadding(0,dp(30),0,dp(3));
        content.addView(welcome);

        content.addView(text(
            "Your keyboard, your style.",14,muted
        ));

        LinearLayout setup = new LinearLayout(this);
        setup.setOrientation(LinearLayout.VERTICAL);
        setup.setPadding(dp(16),dp(16),dp(16),dp(16));
        setup.setBackground(shape(card,20));

        LinearLayout.LayoutParams setupParams =
            new LinearLayout.LayoutParams(-1,-2);
        setupParams.setMargins(0,dp(25),0,dp(20));

        TextView setupTitle = text("Keyboard Setup",18,fg);
        setupTitle.setTypeface(null,Typeface.BOLD);
        setup.addView(setupTitle);

        Button enable = makeButton("ENABLE KEYBOARD",blue,Color.WHITE);
        enable.setOnClickListener(v -> openKeyboardSettings());
        setup.addView(enable);

        Button select = makeButton(
            "SELECT KEYBOARD",
            dark ? Color.rgb(55,75,105) :
            Color.rgb(225,237,255),
            dark ? Color.WHITE : blue
        );
        select.setOnClickListener(v -> selectKeyboard());
        setup.addView(select);

        content.addView(setup,setupParams);

        TextView section = text("Personalize your keyboard",18,fg);
        section.setTypeface(null,Typeface.BOLD);
        section.setPadding(0,dp(5),0,dp(12));
        content.addView(section);

        addOption(content,"🌐","Languages",
            "Choose keyboard language",card,fg,muted);
        addOption(content,"🎨","Themes",
            "Customize keyboard appearance",card,fg,muted);
        addOption(content,"⚙","Preferences",
            "Keyboard settings",card,fg,muted);
        addOption(content,"ⓘ","About Keyboard",
            "Keyboard 2026 information",card,fg,muted);

        Button appearance = makeButton(
            dark ? "LIGHT MODE" : "DARK MODE",card,fg
        );
        appearance.setOnClickListener(v -> {
            dark = !dark;
            showHome();
        });

        LinearLayout.LayoutParams ap =
            new LinearLayout.LayoutParams(-1,dp(50));
        ap.setMargins(0,dp(18),0,dp(10));
        content.addView(appearance,ap);

        TextView footer = text(
            "KEYBOARD 2026  •  VERSION 1.0",11,muted
        );
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0,dp(15),0,dp(10));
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
        row.setPadding(dp(13),dp(10),dp(13),dp(10));
        row.setBackground(shape(card,15));

        LinearLayout.LayoutParams rp =
            new LinearLayout.LayoutParams(-1,dp(76));
        rp.setMargins(0,0,0,dp(9));

        TextView symbol = text(icon,23,blue);
        symbol.setGravity(Gravity.CENTER);
        row.addView(symbol,new LinearLayout.LayoutParams(
            dp(42),dp(45)
        ));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(10),0,0,0);

        TextView name = text(title,15,fg);
        name.setTypeface(null,Typeface.BOLD);
        TextView detail = text(subtitle,11,muted);
        labels.addView(name);
        labels.addView(detail);

        row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        row.addView(text("›",25,muted));

        row.setOnClickListener(v -> {
            if (title.equals("Languages") ||
                title.equals("Preferences")) {
                openKeyboardSettings();
            } else if (title.equals("Themes")) {
                Toast.makeText(this,
                    "Keyboard Theme toolbar থেকে পরিবর্তন করো",
                    Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                    "Keyboard 2026 - Version 1.0",
                    Toast.LENGTH_SHORT).show();
            }
        });

        parent.addView(row,rp);
    }
}

