package com.example.mazegame;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Result screen, shown immediately after the player enters the
 * room with value 0.
 *
 * Implements the mandatory "Play again" + "Back to menu" pair:
 *  - "Play again" restarts a brand new game from the start room.
 *  - "Back to menu" returns to the start screen.
 */
public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        Button btnPlayAgain = findViewById(R.id.btnPlayAgain);
        Button btnBackToMenu = findViewById(R.id.btnBackToMenu);

        btnPlayAgain.setOnClickListener(v -> {
            GameActivity.clearSavedGame(this);
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra(GameActivity.EXTRA_RESUME, false);
            startActivity(intent);
            finish();
        });

        btnBackToMenu.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}
