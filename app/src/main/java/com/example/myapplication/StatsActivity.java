package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class StatsActivity extends AppCompatActivity {

    private GameStats gameStats;
    private TextView statsTextView;
    private Button resetButton;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        gameStats = new GameStats(this);

        statsTextView = findViewById(R.id.statsTextView);
        resetButton = findViewById(R.id.resetStatsButton);
        backButton = findViewById(R.id.backFromStatsButton);

        // Отображаем статистику
        displayStats();

        // Кнопка сброса статистики
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gameStats.resetStats();
                displayStats();
                Toast.makeText(StatsActivity.this,
                        "Статистика сброшена!", Toast.LENGTH_SHORT).show();
            }
        });

        // Кнопка возврата
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void displayStats() {
        @SuppressLint("DefaultLocale") String statsText = String.format(
                "📊 СТАТИСТИКА ИГРОКА\n\n" +
                        "🏆 РЕКОРД: %d очков\n" +
                        "   Установлен: %s\n\n" +
                        "🎯 ПОСЛЕДНЯЯ ИГРА\n" +
                        "   Счет: %d очков\n" +
                        "   Линии: %d\n" +
                        "   Уровень: %d\n" +
                        "   Дата: %s\n\n" +
                        "📈 ОБЩАЯ СТАТИСТИКА\n" +
                        "   Всего очков: %d\n" +
                        "   Всего линий: %d\n" +
                        "   Макс. линии за игру: %d\n" +
                        "   Игр сыграно: %d\n" +
                        "   Проигрышей: %d\n" +
                        "   Процент побед: %.1f%%\n" +
                        "   Средний счет: %.0f\n" +
                        "   Средние линии: %.1f\n\n" +
                        "⚡ ДОСТИЖЕНИЯ\n" +
                        "   Макс. уровень: %d\n" +
                        "   Тетрисов сделано: %d\n\n" +
                        "⏰ АКТИВНОСТЬ\n" +
                        "   Общее время: %s\n" +
                        "   Всего пауз: %d",

                // Рекорд
                gameStats.getHighScore(),
                gameStats.getHighScoreDate(),

                // Последняя игра
                gameStats.getLastScore(),
                gameStats.getLastLines(),
                gameStats.getLastLevel(),
                gameStats.getLastGameDate(),

                // Общая статистика
                gameStats.getTotalScore(),
                gameStats.getTotalLines(),
                gameStats.getMaxLines(),
                gameStats.getGamesPlayed(),
                gameStats.getGamesLost(),
                gameStats.getWinRate(),
                gameStats.getAverageScore(),
                gameStats.getAverageLines(),

                // Достижения
                gameStats.getMaxLevel(),
                gameStats.getTotalTetris(),

                // Активность
                gameStats.getPlayTimeFormatted(),
                gameStats.getTotalPauses()
        );

        statsTextView.setText(statsText);
    }
}