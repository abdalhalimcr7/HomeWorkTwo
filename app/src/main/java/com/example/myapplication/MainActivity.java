package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "GamePrefs";
    private static final String KEY_LEVEL = "level";

    private View layoutPlay, layoutSettings, layoutHistory;
    private TextView tvCurrentLevel, tvRange, tvResult, tvAttempts;
    private Spinner spinnerLevel;
    private EditText etGuess;
    private Button btnUpdatePrefs, btnCheck, btnBackHome, btnStartGame;
    private RecyclerView rvHistory;
    private HistoryAdapter historyAdapter;
    private List<GameHistory> historyList = new ArrayList<>();

    private int targetNumber;
    private int attemptsCount = 0;
    private String currentLevel = "Easy";
    private int maxRange = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle window insets for Edge-to-Edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupSpinners();
        setupNavigation();
        loadPreferences();
    }

    private void initViews() {
        layoutPlay = findViewById(R.id.layout_play);
        layoutSettings = findViewById(R.id.layout_settings);
        layoutHistory = findViewById(R.id.layout_history);

        tvCurrentLevel = findViewById(R.id.tvCurrentLevel);
        tvRange = findViewById(R.id.tvRange);
        tvResult = findViewById(R.id.tvResult);
        tvAttempts = findViewById(R.id.tvAttempts);

        spinnerLevel = findViewById(R.id.spinnerLevel);

        etGuess = findViewById(R.id.etGuess);
        btnUpdatePrefs = findViewById(R.id.btnUpdatePrefs);
        btnCheck = findViewById(R.id.btnCheck);
        btnBackHome = findViewById(R.id.btnBackHome);
        btnStartGame = findViewById(R.id.btnStartGame);

        rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        historyAdapter = new HistoryAdapter(historyList);
        rvHistory.setAdapter(historyAdapter);

        btnUpdatePrefs.setOnClickListener(v -> savePreferences());
        btnCheck.setOnClickListener(v -> checkGuess());
        btnBackHome.setOnClickListener(v -> {
            BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
            bottomNav.setSelectedItemId(R.id.nav_settings);
        });
        btnStartGame.setOnClickListener(v -> {
            BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
            bottomNav.setSelectedItemId(R.id.nav_play);
        });
    }

    private void setupSpinners() {
        String[] levels = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, levels);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLevel.setAdapter(levelAdapter);
    }

    private void setupNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            showLayout(item.getItemId());
            return true;
        });
        // Start on Settings screen
        bottomNav.setSelectedItemId(R.id.nav_settings);
    }

    private void showLayout(int navId) {
        layoutPlay.setVisibility(navId == R.id.nav_play ? View.VISIBLE : View.GONE);
        layoutSettings.setVisibility(navId == R.id.nav_settings ? View.VISIBLE : View.GONE);
        layoutHistory.setVisibility(navId == R.id.nav_history ? View.VISIBLE : View.GONE);
        
        if (navId == R.id.nav_play) {
            setupGame();
        }
    }

    private void savePreferences() {
        String level = spinnerLevel.getSelectedItem().toString();

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_LEVEL, level);
        editor.apply();

        tvCurrentLevel.setText(level);
        currentLevel = level;

        Toast.makeText(this, "Preferences Updated!", Toast.LENGTH_SHORT).show();
        btnStartGame.setVisibility(View.VISIBLE);
        updateGameRange();
    }

    private void loadPreferences() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String level = prefs.getString(KEY_LEVEL, "Easy");

        tvCurrentLevel.setText(level);
        currentLevel = level;

        if (level.equals("Medium")) spinnerLevel.setSelection(1);
        else if (level.equals("Hard")) spinnerLevel.setSelection(2);
        else spinnerLevel.setSelection(0);

        updateGameRange();
    }

    private void updateGameRange() {
        switch (currentLevel) {
            case "Medium":
                maxRange = 100;
                break;
            case "Hard":
                maxRange = 1000;
                break;
            default:
                maxRange = 10;
                break;
        }
        tvRange.setText("Range: 1 - " + maxRange);
    }

    private void setupGame() {
        Random random = new Random();
        targetNumber = random.nextInt(maxRange) + 1;
        attemptsCount = 0;
        tvAttempts.setText("Attempts: 0");
        tvResult.setText(getString(R.string.result_placeholder));
        etGuess.setText("");
    }

    private void checkGuess() {
        String input = etGuess.getText().toString();
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter a guess", Toast.LENGTH_SHORT).show();
            return;
        }

        int guess = Integer.parseInt(input);
        attemptsCount++;
        tvAttempts.setText("Attempts: " + attemptsCount);

        if (guess == targetNumber) {
            tvResult.setText("Correct! You won!");
            addToHistory("Won (" + currentLevel + ")");
            Toast.makeText(this, "Congratulations!", Toast.LENGTH_LONG).show();
            setupGame(); 
        } else if (guess < targetNumber) {
            tvResult.setText("Too Low! Try again.");
        } else {
            tvResult.setText("Too High! Try again.");
        }
    }

    private void addToHistory(String result) {
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        historyList.add(0, new GameHistory(date, currentLevel, attemptsCount, result));
        historyAdapter.notifyDataSetChanged();
    }
}
