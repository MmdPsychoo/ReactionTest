package com.example.rt;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    TextView txtAvg, txtBest, txtCount;
    Button[] buttons = new Button[6];
    Button btnStart, btnStop;
    TextView txtStats;
    Spinner spinner;

    ReactionDatabase db;
    Random random = new Random();

    int activeIndex = -1;
    long startTime;
    boolean isRunning = false;
    int difficulty = 0;

    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = ReactionDatabase.getInstance(this);

        buttons[0] = findViewById(R.id.b0);
        buttons[1] = findViewById(R.id.b1);
        buttons[2] = findViewById(R.id.b2);
        buttons[3] = findViewById(R.id.b3);
        buttons[4] = findViewById(R.id.b4);
        buttons[5] = findViewById(R.id.b5);

        txtAvg = findViewById(R.id.txtAvg);
        txtBest = findViewById(R.id.txtBest);
        txtCount = findViewById(R.id.txtCount);

        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);
        txtStats = findViewById(R.id.txtStats);
        spinner = findViewById(R.id.spinnerDifficulty);

        spinner.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Easy", "Normal", "Hard"}
        ));

        for (int i = 0; i < 6; i++) {
            int index = i;
            buttons[i].setOnClickListener(v -> onButtonClick(index));
        }

        btnStart.setOnClickListener(v -> {
            difficulty = spinner.getSelectedItemPosition();
            isRunning = true;
            startRound();
        });

        btnStop.setOnClickListener(v -> stopGame());

        disableButtons();
        loadStats();
    }

    void startRound() {
        if (!isRunning) return;

        disableButtons();

        int delay;
        if (difficulty == 0) delay = 1000 + random.nextInt(1500);
        else if (difficulty == 1) delay = 600 + random.nextInt(900);
        else delay = 300 + random.nextInt(500);

        handler.postDelayed(() -> {
            activeIndex = random.nextInt(6);
            buttons[activeIndex].setEnabled(true);
            buttons[activeIndex].setBackgroundColor(getColor(R.color.active));
            startTime = System.currentTimeMillis();
        }, delay);
    }

    void onButtonClick(int index) {
        if (!isRunning || index != activeIndex) return;

        long reaction = System.currentTimeMillis() - startTime;

        ReactionEntity entity =
                new ReactionEntity(index, reaction, System.currentTimeMillis(), difficulty);

        Executors.newSingleThreadExecutor().execute(() -> {
            db.reactionDao().insert(entity);
            loadStats();
        });

        startRound();
    }

    void stopGame() {
        isRunning = false;
        handler.removeCallbacksAndMessages(null);
        disableButtons();
    }

    void disableButtons() {
        for (Button b : buttons) {
            b.setEnabled(false);
            b.setBackgroundColor(getColor(R.color.idle));
        }
    }

    void loadStats() {
        Executors.newSingleThreadExecutor().execute(() -> {

            long avg = db.reactionDao().getAverage();
            long best = db.reactionDao().getBest();
            int count = db.reactionDao().getCount();

            runOnUiThread(() -> {
                txtAvg.setText("AVG: " + avg + " ms");
                txtBest.setText("BEST: " + best + " ms");
                txtCount.setText("COUNT: " + count);
            });
        });
    }

}
