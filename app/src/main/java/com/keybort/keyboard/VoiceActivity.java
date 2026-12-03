package com.keybort.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.ActivityNotFoundException;
import android.speech.RecognizerIntent;
import android.widget.Toast;

import java.util.ArrayList;

public class VoiceActivity extends Activity {

    private static final int AUDIO_PERMISSION = 101;
    private static final int SPEECH_REQUEST = 102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO},
                AUDIO_PERMISSION
            );
        } else {
            startVoiceRecognition();
        }
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        String language = getIntent().getStringExtra("language");
        if (language == null || language.isEmpty()) {
            language = "bn-BD";
        }

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            language
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_PROMPT,
            "বাংলা অথবা English-এ কথা বলুন"
        );

        try {
            startActivityForResult(intent, SPEECH_REQUEST);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(
                this,
                "Voice Recognition পাওয়া যায়নি",
                Toast.LENGTH_LONG
            ).show();
            finish();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        );

        if (requestCode == AUDIO_PERMISSION
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startVoiceRecognition();
        } else {
            Toast.makeText(
                this,
                "Microphone permission প্রয়োজন",
                Toast.LENGTH_LONG
            ).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST
                && resultCode == RESULT_OK
                && data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

            if (results != null && !results.isEmpty()) {
                Intent result = new Intent(
                    "com.keybort.keyboard.VOICE_RESULT"
                );

                result.setPackage(getPackageName());
                result.putExtra("text", results.get(0));
                sendBroadcast(result);
            }
        }

        finish();
    }
}
