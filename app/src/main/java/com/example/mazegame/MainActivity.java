package com.example.mazegame;

/*
 * ============================================================
 *  Course : Introduction to Mobile Systems
 *  Lab    : Lab 5 / Meeting 14 - Simple Maze Game
 *  Name   : <yigit demir>
 *  ID     : <56442>
 * ============================================================
 */

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {

    private Button btnResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnStart = findViewById(R.id.btnStart);
        btnResume = findViewById(R.id.btnResume);

        btnStart.setOnClickListener(v -> {
            // Starting a new game removes any previously saved state
            GameActivity.clearSavedGame(this);
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra(GameActivity.EXTRA_RESUME, false);
            startActivity(intent);
        });

        btnResume.setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra(GameActivity.EXTRA_RESUME, true);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        SharedPreferences prefs =
                getSharedPreferences(GameActivity.PREFS_NAME, MODE_PRIVATE);
        boolean hasSavedGame =
                prefs.getBoolean(GameActivity.KEY_IN_PROGRESS, false);
        btnResume.setEnabled(hasSavedGame);
        btnResume.setAlpha(hasSavedGame ? 1f : 0.4f);
    }
}
