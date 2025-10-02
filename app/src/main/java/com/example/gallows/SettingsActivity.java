package com.example.gallows;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.view.View;
import android.widget.Button;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SettingsActivity extends AppCompatActivity {

    private TextInputEditText etCustomWord;
    private TextInputEditText etMaxAttempts;
    private TextInputLayout tilCustomWord;
    private TextInputLayout tilMaxAttempts;
    private Button btnStartCustomGame;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initViews();
        setupButtons();
    }

    private void initViews() {
        etCustomWord = findViewById(R.id.etCustomWord);
        etMaxAttempts = findViewById(R.id.etMaxAttempts);
        tilCustomWord = findViewById(R.id.tilCustomWord);
        tilMaxAttempts = findViewById(R.id.tilMaxAttempts);
        btnStartCustomGame = findViewById(R.id.btnStartCustomGame);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupButtons() {
        btnStartCustomGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInput()) {
                    startCustomGame();
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    private boolean validateInput() {
        String word = etCustomWord.getText().toString().trim();
        String attemptsStr = etMaxAttempts.getText().toString().trim();

        boolean isValid = true;

        // Валидация слова
        if (word.isEmpty()) {
            tilCustomWord.setError("Введите слово");
            isValid = false;
        } else if (word.length() < 3) {
            tilCustomWord.setError("Слово должно содержать минимум 3 буквы");
            isValid = false;
        } else if (!word.matches("[А-ЯЁа-яё]+")) {
            tilCustomWord.setError("Слово должно содержать только русские буквы");
            isValid = false;
        } else if (word.contains(" ")) {
            tilCustomWord.setError("Слово не должно содержать пробелы");
            isValid = false;
        } else {
            tilCustomWord.setError(null);
        }

        // Валидация количества попыток
        if (attemptsStr.isEmpty()) {
            tilMaxAttempts.setError("Введите количество попыток");
            isValid = false;
        } else {
            try {
                int attempts = Integer.parseInt(attemptsStr);
                if (attempts < 1) {
                    tilMaxAttempts.setError("Количество попыток должно быть больше 0");
                    isValid = false;
                } else if (attempts > 20) {
                    tilMaxAttempts.setError("Максимум 20 попыток");
                    isValid = false;
                } else {
                    tilMaxAttempts.setError(null);
                }
            } catch (NumberFormatException e) {
                tilMaxAttempts.setError("Введите корректное число");
                isValid = false;
            }
        }

        return isValid;
    }

    private void startCustomGame() {
        String word = etCustomWord.getText().toString().trim().toUpperCase();
        int attempts = Integer.parseInt(etMaxAttempts.getText().toString());

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("CUSTOM_WORD", word);
        intent.putExtra("MAX_ATTEMPTS", attempts);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}