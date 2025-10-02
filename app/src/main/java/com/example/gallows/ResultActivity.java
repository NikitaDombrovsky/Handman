package com.example.gallows;

// Android-specific imports for creating activities and handling the UI.
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;


/**
 * ResultActivity displays the outcome of the Gallows (Hangman) game.
 * It shows whether the player won or lost, reveals the correct word, and provides
 * options to start a new game, share the result, or go to settings.
 * It inherits from AppCompatActivity to ensure compatibility with older Android versions.
 */
public class ResultActivity extends AppCompatActivity {

    // UI Element Variables
    private TextView tvResultTitle; // Displays "Win" or "Loss"
    private TextView tvResultWord;  // Displays the secret word
    private Button btnNewGame;      // Button to start a new game
    private Button btnShare;        // Button to share the game result
    private Button btnSettings;     // Button to open the settings screen

    // Variables to store the game result data passed from the previous activity
    private boolean isWin = false;      // True if the player won, false otherwise
    private String word = "";           // The secret word from the game
    private int attemptsUsed = 0;       // Number of incorrect guesses made by the player
    private int maxAttempts = 6;        // The maximum number of allowed attempts

    /**
     * Called when the activity is first created. This is where the UI is initialized.
     * @param savedInstanceState If the activity is being re-initialized after previously being
     *                           shut down, this Bundle contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Sets the user interface layout for this activity from the activity_result.xml file.
        setContentView(R.layout.activity_result);

        // Helper methods to keep the onCreate method clean and organized.
        initViews();      // Initialize UI elements.
        loadResults();    // Load data from the previous activity and update the UI.
        setupButtons();   // Set up click listeners for the buttons.
    }

    /**
     * Initializes the view variables by finding them in the layout file by their ID.
     */
    private void initViews() {
        tvResultTitle = findViewById(R.id.tvResultTitle);
        tvResultWord = findViewById(R.id.tvResultWord);
        btnNewGame = findViewById(R.id.btnNewGame);
        btnShare = findViewById(R.id.btnShare);
        btnSettings = findViewById(R.id.btnSettings);
    }

    /**
     * Retrieves the game result data (win/loss, word, attempts) from the Intent
     * that started this activity and updates the TextViews accordingly.
     */
    private void loadResults() {
        // Get the intent that was used to start this activity.
        Intent intent = getIntent();
        // Extract the data passed from the previous activity (e.g., MainActivity).
        // Default values are provided in case the data is missing.
        isWin = intent.getBooleanExtra("IS_WIN", false);
        word = intent.getStringExtra("WORD");
        attemptsUsed = intent.getIntExtra("ATTEMPTS_USED", 0);
        maxAttempts = intent.getIntExtra("MAX_ATTEMPTS", 6);

        // A null check to prevent NullPointerException if the word isn't passed correctly.
        if (word == null) {
            word = "";
        }

        // Update the result title based on whether the player won or lost.
        if (isWin) {
            tvResultTitle.setText("Победа! 🎉"); // "Victory! 🎉"
            // Set the text color to green for a win.
            tvResultTitle.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            tvResultTitle.setText("Проигрыш 😔"); // "Defeat 😔"
            // Set the text color to red for a loss.
            tvResultTitle.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }

        // Display the correct word.
        tvResultWord.setText("Слово: " + word); // "Word: [the word]"
    }

    /**
     * Sets up OnClickListeners for all the buttons on the screen.
     * An OnClickListener defines the action to be performed when a button is clicked.
     */
    private void setupButtons() {
        // Listener for the "New Game" button.
        btnNewGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an intent to navigate back to the main game activity (MainActivity).
                Intent intent = new Intent(ResultActivity.this, MainActivity.class);
                // This flag clears the activity stack, so the user can't press "back" to return to the result screen.
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent); // Start the MainActivity.
                finish(); // Close the current ResultActivity.
            }
        });

        // Listener for the "Share" button.
        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Call the helper method to handle the sharing logic.
                shareResult();
            }
        });

        // Listener for the "Settings" button.
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an intent to navigate to the settings activity.
                Intent intent = new Intent(ResultActivity.this, SettingsActivity.class);
                startActivity(intent); // Start the SettingsActivity.
                finish(); // Close the current ResultActivity.
            }
        });
    }

    /**
     * Creates and launches a share intent to allow the user to share their game result
     * through other apps (e.g., messaging, social media).
     */
    private void shareResult() {
        String resultText;
        // Customize the message based on the game's outcome.
        if (isWin) {
            resultText = "Я выиграл в Виселицу! 🎉\n" + // "I won in Gallows! 🎉"
                    "Слово: " + word + "\n" + // "Word: [the word]"
                    "Использовано попыток: " + attemptsUsed + " из " + maxAttempts; // "Attempts used: X out of Y"
        } else {
            resultText = "Я играл в Виселицу 😔\n" + // "I played Gallows 😔"
                    "Загаданное слово было: " + word + "\n" + // "The secret word was: [the word]"
                    "Использовано попыток: " + attemptsUsed + " из " + maxAttempts; // "Attempts used: X out of Y"
        }

        // Create a generic "send" intent.
        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND);
        // Put the result text into the intent. EXTRA_TEXT is a standard key for text content.
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        // Specify the MIME type of the data being sent.
        shareIntent.setType("text/plain");

        // Start an activity that can handle this intent, showing the user a chooser dialog.
        // The title of the chooser will be "Поделиться результатом" ("Share result").
        startActivity(Intent.createChooser(shareIntent, "Поделиться результатом"));
    }
}
