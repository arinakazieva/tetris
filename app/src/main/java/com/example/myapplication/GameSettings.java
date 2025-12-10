package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

public class GameSettings {
    private static final String PREFS_NAME = "TetrisSettings";
    private static final String KEY_GAME_SPEED = "game_speed";
    private static final String KEY_SOUND_ENABLED = "sound_enabled";
    private static final String KEY_VIBRATION_ENABLED = "vibration_enabled";

    private SharedPreferences preferences;

    public GameSettings(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Сохранение настроек
    public void saveSettings(int speedLevel, boolean soundEnabled, boolean vibrationEnabled) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt(KEY_GAME_SPEED, speedLevel);
        editor.putBoolean(KEY_SOUND_ENABLED, soundEnabled);
        editor.putBoolean(KEY_VIBRATION_ENABLED, vibrationEnabled);
        editor.apply();
    }

    // Загрузка настроек
    public int getGameSpeedLevel() {
        return preferences.getInt(KEY_GAME_SPEED, 2); // По умолчанию Medium (2)
    }

    public boolean isSoundEnabled() {
        return preferences.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public boolean isVibrationEnabled() {
        return preferences.getBoolean(KEY_VIBRATION_ENABLED, true);
    }

    // Преобразование уровня скорости в миллисекунды
    public int getSpeedInMs() {
        int speedLevel = getGameSpeedLevel();
        switch (speedLevel) {
            case 0: return 1000; // Very Slow - 1 секунда
            case 1: return 700;  // Slow - 0.7 секунды
            case 2: return 500;  // Medium - 0.5 секунды (по умолчанию)
            case 3: return 300;  // Fast - 0.3 секунды
            case 4: return 150;  // Very Fast - 0.15 секунды
            default: return 500; // По умолчанию Medium
        }
    }

    // Получение названия скорости
    public String getSpeedName() {
        int speedLevel = getGameSpeedLevel();
        String[] speeds = {"Very Slow", "Slow", "Medium", "Fast", "Very Fast"};
        if (speedLevel >= 0 && speedLevel < speeds.length) {
            return speeds[speedLevel];
        }
        return "Medium";
    }

    // Получение названия скорости по уровню
    public static String getSpeedNameByLevel(int level) {
        String[] speeds = {"Very Slow", "Slow", "Medium", "Fast", "Very Fast"};
        if (level >= 0 && level < speeds.length) {
            return speeds[level];
        }
        return "Medium";
    }
}