package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toast.makeText(this, "Tetris Main Menu", Toast.LENGTH_SHORT).show();

        // 1. Кнопка START GAME
        Button btnStart = findViewById(R.id.btnStart);
        if (btnStart != null) {
            btnStart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent intent = new Intent(MainActivity.this, GameActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this,
                                "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            });
        }

        // 2. Кнопка SETTINGS
        Button btnSettings = findViewById(R.id.btnSettings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this,
                                "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            });
        }

        // 3. Кнопка STATISTICS - ПРОВЕРЯЕМ ЧТО КНОПКА СУЩЕСТВУЕТ
        Button btnStats = findViewById(R.id.btnStats);
        if (btnStats != null) {
            btnStats.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent intent = new Intent(MainActivity.this, StatsActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this,
                                "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            });
        } else {
            // Если кнопка не найдена, выводим сообщение (только для отладки)
            Toast.makeText(this, "Statistics button not found", Toast.LENGTH_SHORT).show();
        }

        // 4. Кнопка EXIT
        Button btnExit = findViewById(R.id.btnExit);
        if (btnExit != null) {
            btnExit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finishAffinity();
                    System.exit(0);
                }
            });
        }

        // Тест всех кнопок (опционально)
        testAllButtons();
    }

    private void testAllButtons() {
        int[] buttonIds = {R.id.btnStart, R.id.btnSettings, R.id.btnStats, R.id.btnExit};
        String[] buttonNames = {"Start", "Settings", "Statistics", "Exit"};

        for (int i = 0; i < buttonIds.length; i++) {
            Button button = findViewById(buttonIds[i]);
            if (button == null) {
                Toast.makeText(this,
                        "Missing: " + buttonNames[i], Toast.LENGTH_SHORT).show();
            }
        }
    }
}