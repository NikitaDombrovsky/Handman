package com.example.gallows;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private TextView tvAttemptsLeft;
    private TextView tvWord;
    private TextView tvUsedLetters;
    private TextInputEditText etLetter;
    private TextInputLayout tilLetter;
    private Button btnSubmit;

    private String[] words = {
            "ПРОГРАММА", "КОМПЬЮТЕР", "КЛАВИАТУРА", "МОНИТОР", "АНДРОИД",
            "РАЗРАБОТКА", "ПРИЛОЖЕНИЕ", "ИНТЕРНЕТ", "ТЕЛЕФОН", "СИСТЕМА"
    };

    private String currentWord = "";
    private List<Character> guessedWord = new ArrayList<>();
    private Set<Character> incorrectLetters = new HashSet<>();
    private int attemptsLeft = 6;
    private int maxAttempts = 6;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        startNewGame();

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleGuess();
            }
        });
    }

    private void initViews() {
        tvAttemptsLeft = findViewById(R.id.tvAttemptsLeft);
        tvWord = findViewById(R.id.tvWord);
        tvUsedLetters = findViewById(R.id.tvUsedLetters);
        etLetter = findViewById(R.id.etLetter);
        tilLetter = findViewById(R.id.tilLetter);
        btnSubmit = findViewById(R.id.btnSubmit);
    }

    private void startNewGame() {
        // Получаем данные из настроек, если есть
        Intent intent = getIntent();
        if (intent.hasExtra("CUSTOM_WORD")) {
            currentWord = intent.getStringExtra("CUSTOM_WORD").toUpperCase();
        } else {
            Random random = new Random();
            currentWord = words[random.nextInt(words.length)];
        }

        if (intent.hasExtra("MAX_ATTEMPTS")) {
            maxAttempts = intent.getIntExtra("MAX_ATTEMPTS", 6);
        }

        attemptsLeft = maxAttempts;

        guessedWord.clear();
        for (int i = 0; i < currentWord.length(); i++) {
            guessedWord.add('_');
        }

        incorrectLetters.clear();

        updateUI();
    }

    private void handleGuess() {
        String input = etLetter.getText().toString().trim().toUpperCase();

        // Валидация: пустое значение
        if (input.isEmpty()) {
            tilLetter.setError("Введите букву");
            return;
        }

        // Валидация: длина
        if (input.length() != 1) {
            tilLetter.setError("Введите только одну букву");
            return;
        }

        // Валидация: только русские буквы
        char letter = input.charAt(0);
        if (!Character.isLetter(letter) || !input.matches("[А-ЯЁ]")) {
            tilLetter.setError("Введите русскую букву");
            return;
        }

        // Проверка: буква уже использовалась
        if (guessedWord.contains(letter) || incorrectLetters.contains(letter)) {
            tilLetter.setError("Эта буква уже была использована");
            return;
        }

        tilLetter.setError(null);

        // Обработка догадки
        if (currentWord.indexOf(letter) >= 0) {
            // Правильная буква
            for (int i = 0; i < currentWord.length(); i++) {
                if (currentWord.charAt(i) == letter) {
                    guessedWord.set(i, letter);
                }
            }
            Toast.makeText(this, "Правильно!", Toast.LENGTH_SHORT).show();
        } else {
            // Неправильная буква
            incorrectLetters.add(letter);
            attemptsLeft--;
            Toast.makeText(this, "Неправильно!", Toast.LENGTH_SHORT).show();
        }

        etLetter.getText().clear();
        updateUI();
        checkGameEnd();
    }

    private void updateUI() {
        tvAttemptsLeft.setText("Осталось " + attemptsLeft + " попыток");

        StringBuilder wordDisplay = new StringBuilder();
        for (int i = 0; i < guessedWord.size(); i++) {
            wordDisplay.append(guessedWord.get(i));
            if (i < guessedWord.size() - 1) {
                wordDisplay.append(" ");
            }
        }
        tvWord.setText(wordDisplay.toString());

        List<Character> sortedIncorrect = new ArrayList<>(incorrectLetters);
        java.util.Collections.sort(sortedIncorrect);

        StringBuilder usedDisplay = new StringBuilder();
        for (int i = 0; i < sortedIncorrect.size(); i++) {
            usedDisplay.append(sortedIncorrect.get(i));
            if (i < sortedIncorrect.size() - 1) {
                usedDisplay.append(", ");
            }
        }
        tvUsedLetters.setText(usedDisplay.toString());
    }

    private void checkGameEnd() {
        boolean isWin = !guessedWord.contains('_');
        boolean isLose = attemptsLeft <= 0;

        if (isWin || isLose) {
            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra("IS_WIN", isWin);
            intent.putExtra("WORD", currentWord);
            intent.putExtra("ATTEMPTS_USED", maxAttempts - attemptsLeft);
            intent.putExtra("MAX_ATTEMPTS", maxAttempts);
            startActivity(intent);
            finish();
        }
    }
}