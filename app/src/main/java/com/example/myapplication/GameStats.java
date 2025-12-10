package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

public class GameStats {

    private static final String PREFS_NAME = "TetrisStats";
    private SharedPreferences preferences;

    public GameStats(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Обновление статистики после игры
    public void updateStats(int score, int lines, int level, int tetrisCount, long playTime) {
        SharedPreferences.Editor editor = preferences.edit();

        // Общий счет за все игры
        int totalScore = preferences.getInt("total_score", 0) + score;
        editor.putInt("total_score", totalScore);

        // Всего очищено линий
        int totalLines = preferences.getInt("total_lines", 0) + lines;
        editor.putInt("total_lines", totalLines);

        // Рекорд счета
        int highScore = preferences.getInt("high_score", 0);
        if (score > highScore) {
            editor.putInt("high_score", score);
            editor.putLong("high_score_date", System.currentTimeMillis());
        }

        // Максимальный достигнутый уровень
        int maxLevel = preferences.getInt("max_level", 0);
        if (level > maxLevel) {
            editor.putInt("max_level", level);
        }

        // Всего сделано тетрисов (4 линии за раз)
        int totalTetris = preferences.getInt("total_tetris", 0) + tetrisCount;
        editor.putInt("total_tetris", totalTetris);

        // Общее время игры (в миллисекундах)
        long totalTime = preferences.getLong("total_time", 0) + playTime;
        editor.putLong("total_time", totalTime);

        // Количество сыгранных игр
        int gamesPlayed = preferences.getInt("games_played", 0) + 1;
        editor.putInt("games_played", gamesPlayed);

        // Рекорд по линиям за одну игру
        int maxLines = preferences.getInt("max_lines", 0);
        if (lines > maxLines) {
            editor.putInt("max_lines", lines);
        }

        // Количество проигрышей (Game Over)
        int gamesLost = preferences.getInt("games_lost", 0) + 1;
        editor.putInt("games_lost", gamesLost);

        // Количество пауз
        int totalPauses = preferences.getInt("total_pauses", 0);
        editor.putInt("total_pauses", totalPauses);

        // Последняя игра
        editor.putInt("last_score", score);
        editor.putInt("last_lines", lines);
        editor.putInt("last_level", level);
        editor.putLong("last_game_time", System.currentTimeMillis());

        editor.apply();
    }

    // Добавление паузы в статистику
    public void addPause() {
        SharedPreferences.Editor editor = preferences.edit();
        int totalPauses = preferences.getInt("total_pauses", 0) + 1;
        editor.putInt("total_pauses", totalPauses);
        editor.apply();
    }

    // Геттеры для статистики
    public int getHighScore() {
        return preferences.getInt("high_score", 0);
    }

    public int getTotalScore() {
        return preferences.getInt("total_score", 0);
    }

    public int getTotalLines() {
        return preferences.getInt("total_lines", 0);
    }

    public int getGamesPlayed() {
        return preferences.getInt("games_played", 0);
    }

    public int getGamesLost() {
        return preferences.getInt("games_lost", 0);
    }

    public int getGamesWon() {
        return getGamesPlayed() - getGamesLost();
    }

    public float getWinRate() {
        int played = getGamesPlayed();
        if (played == 0) return 0;
        return (float) getGamesWon() / played * 100;
    }

    public float getAverageScore() {
        int games = getGamesPlayed();
        if (games == 0) return 0;
        return (float) getTotalScore() / games;
    }

    public float getAverageLines() {
        int games = getGamesPlayed();
        if (games == 0) return 0;
        return (float) getTotalLines() / games;
    }

    public String getPlayTimeFormatted() {
        long totalSeconds = preferences.getLong("total_time", 0) / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format("%d ч %02d мин %02d сек", hours, minutes, seconds);
        } else if (minutes > 0) {
            return String.format("%d мин %02d сек", minutes, seconds);
        } else {
            return String.format("%d сек", seconds);
        }
    }

    public int getMaxLevel() {
        return preferences.getInt("max_level", 0);
    }

    public int getTotalTetris() {
        return preferences.getInt("total_tetris", 0);
    }

    public int getMaxLines() {
        return preferences.getInt("max_lines", 0);
    }

    public int getTotalPauses() {
        return preferences.getInt("total_pauses", 0);
    }

    public int getLastScore() {
        return preferences.getInt("last_score", 0);
    }

    public int getLastLines() {
        return preferences.getInt("last_lines", 0);
    }

    public int getLastLevel() {
        return preferences.getInt("last_level", 0);
    }

    public String getLastGameDate() {
        long lastTime = preferences.getLong("last_game_time", 0);
        if (lastTime == 0) return "Никогда";

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm");
        return sdf.format(new java.util.Date(lastTime));
    }

    public String getHighScoreDate() {
        long highScoreTime = preferences.getLong("high_score_date", 0);
        if (highScoreTime == 0) return "Нет рекорда";

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy");
        return sdf.format(new java.util.Date(highScoreTime));
    }

    // Сброс статистики
    public void resetStats() {
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();
    }

    // Получение всех статистических данных в виде строки (для отладки)
    @SuppressLint("DefaultLocale")
    public String getAllStats() {
        return String.format(
                "Статистика:\n" +
                        "Рекорд: %d (%s)\n" +
                        "Всего очков: %d\n" +
                        "Всего линий: %d\n" +
                        "Игр сыграно: %d\n" +
                        "Проигрышей: %d\n" +
                        "Побед: %d (%.1f%%)\n" +
                        "Средний счет: %.0f\n" +
                        "Средние линии: %.1f\n" +
                        "Время игры: %s\n" +
                        "Макс. уровень: %d\n" +
                        "Тетрисов: %d\n" +
                        "Макс. линии: %d\n" +
                        "Пауз: %d\n" +
                        "Последняя игра: %d очков (%s)",
                getHighScore(), getHighScoreDate(),
                getTotalScore(),
                getTotalLines(),
                getGamesPlayed(),
                getGamesLost(),
                getGamesWon(), getWinRate(),
                getAverageScore(),
                getAverageLines(),
                getPlayTimeFormatted(),
                getMaxLevel(),
                getTotalTetris(),
                getMaxLines(),
                getTotalPauses(),
                getLastScore(), getLastGameDate()
        );
    }
}