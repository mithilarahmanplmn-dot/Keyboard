package com.keybort.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setGravity(Gravity.CENTER);
        root.setPadding(25, 30, 25, 30);
        root.setBackgroundColor(0xFF080C19);

        TextView title = new TextView(this);
        title.setText("KEYBORT 2026");
        title.setTextSize(30);
        title.setTextColor(0xFF00A8FF);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("PREMIUM NEON KEYBOARD");
        subtitle.setTextColor(0xFFFFFFFF);
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);

        Button enable = new Button(this);
        enable.setText("ENABLE KEYBOARD");
        enable.setOnClickListener(v ->
            startActivity(new Intent(
                Settings.ACTION_INPUT_METHOD_SETTINGS
            ))
        );

        Button select = new Button(this);
        select.setText("SELECT KEYBORT");
        select.setOnClickListener(v ->
            ((InputMethodManager)
            getSystemService(INPUT_METHOD_SERVICE))
            .showInputMethodPicker()
        );

        root.addView(title);
        root.addView(subtitle);
        root.addView(enable);
        root.addView(select);

        setContentView(root);
    }
}
