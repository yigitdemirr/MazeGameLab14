package com.example.mazegame;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * Game screen ("one room = one screen").
 *
 * A single Activity renders the current room based on (row, col).
 * Pressing a direction button immediately moves to the adjacent room
 * if (and only if) the CURRENT room's bitmask allows it and the target
 * cell is inside the grid.
 *
 * Button colors:
 *  - GREEN  = the door is available
 *  - GRAY   = the door is not available (button is also disabled)
 *
 * State handling:
 *  - onSaveInstanceState keeps the position across rotation / process death.
 *  - SharedPreferences keep the position so the game can be RESUMED
 *    from the main menu even after the activity is closed.
 *  - Entering the room with value 0 immediately finishes the game and
 *    opens the result screen.
 */
public class GameActivity extends AppCompatActivity {

    public static final String EXTRA_RESUME = "extra_resume";


    public static final String PREFS_NAME = "maze_game_state";
    public static final String KEY_IN_PROGRESS = "in_progress";
    private static final String KEY_ROW = "saved_row";
    private static final String KEY_COL = "saved_col";


    private static final String STATE_ROW = "state_row";
    private static final String STATE_COL = "state_col";

    private int row;
    private int col;

    private Button btnLeft, btnRight, btnUp, btnDown;
    private TextView tvRoomCoords, tvRoomValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        btnLeft = findViewById(R.id.btnLeft);
        btnRight = findViewById(R.id.btnRight);
        btnUp = findViewById(R.id.btnUp);
        btnDown = findViewById(R.id.btnDown);
        tvRoomCoords = findViewById(R.id.tvRoomCoords);
        tvRoomValue = findViewById(R.id.tvRoomValue);

        if (savedInstanceState != null) {

            row = savedInstanceState.getInt(STATE_ROW);
            col = savedInstanceState.getInt(STATE_COL);
        } else if (getIntent().getBooleanExtra(EXTRA_RESUME, false)
                && hasSavedGame(this)) {

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            row = prefs.getInt(KEY_ROW, 0);
            col = prefs.getInt(KEY_COL, 0);
        } else {

            int[] start = Maze.findStart();
            row = start[0];
            col = start[1];
        }


        btnLeft.setOnClickListener(v -> tryMove(Maze.DOOR_LEFT, 0, -1));
        btnRight.setOnClickListener(v -> tryMove(Maze.DOOR_RIGHT, 0, 1));
        btnUp.setOnClickListener(v -> tryMove(Maze.DOOR_UP, -1, 0));
        btnDown.setOnClickListener(v -> tryMove(Maze.DOOR_DOWN, 1, 0));

        saveGameState();
        updateUi();
    }


    private void tryMove(int doorBit, int dRow, int dCol) {
        if (!Maze.canMove(row, col, doorBit, dRow, dCol)) {
            return; // blocked (no door or out of bounds)
        }

        row += dRow;
        col += dCol;

        if (Maze.isEndRoom(row, col)) {

            clearSavedGame(this);
            startActivity(new Intent(this, ResultActivity.class));
            finish();
            return;
        }

        saveGameState();
        updateUi();
    }


    private void updateUi() {
        tvRoomCoords.setText(getString(R.string.room_coords, row, col));
        tvRoomValue.setText(getString(R.string.room_value,
                Maze.valueAt(row, col), Maze.doorsAt(row, col)));

        setButtonState(btnLeft, Maze.canMove(row, col, Maze.DOOR_LEFT, 0, -1));
        setButtonState(btnRight, Maze.canMove(row, col, Maze.DOOR_RIGHT, 0, 1));
        setButtonState(btnUp, Maze.canMove(row, col, Maze.DOOR_UP, -1, 0));
        setButtonState(btnDown, Maze.canMove(row, col, Maze.DOOR_DOWN, 1, 0));
    }


    private void setButtonState(Button button, boolean allowed) {
        button.setEnabled(allowed);
        int colorRes = allowed ? R.color.door_open : R.color.door_closed;
        button.setBackgroundTintList(
                ContextCompat.getColorStateList(this, colorRes));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_ROW, row);
        outState.putInt(STATE_COL, col);
    }


    private void saveGameState() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putInt(KEY_ROW, row)
                .putInt(KEY_COL, col)
                .putBoolean(KEY_IN_PROGRESS, true)
                .apply();
    }


    public static void clearSavedGame(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }

    public static boolean hasSavedGame(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_IN_PROGRESS, false);
    }
}
