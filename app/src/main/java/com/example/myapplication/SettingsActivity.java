package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends AppCompatActivity {

    private SeekBar speedSeekBar;
    private TextView speedValue;
    private Switch soundSwitch;
    private Switch vibrationSwitch;
    private GameSettings gameSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        gameSettings = new GameSettings(this);

        Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show();

        speedSeekBar = findViewById(R.id.speedSeekBar);
        speedValue = findViewById(R.id.speedValue);
        soundSwitch = findViewById(R.id.soundSwitch);
        vibrationSwitch = findViewById(R.id.vibrationSwitch);
        Button saveButton = findViewById(R.id.saveButton);
        Button backButton = findViewById(R.id.backButton);

        // Загружаем сохраненные настройки
        loadSettings();

        // Настраиваем SeekBar
        speedSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                String[] speeds = {"Very Slow", "Slow", "Medium", "Fast", "Very Fast"};
                if (progress >= 0 && progress < speeds.length) {
                    speedValue.setText(speeds[progress]);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Кнопка сохранения
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSettings();
                Toast.makeText(SettingsActivity.this,
                        "Settings saved! Speed: " + gameSettings.getSpeedName(),
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Кнопка назад
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadSettings() {
        // Устанавливаем текущие значения
        int speedLevel = gameSettings.getGameSpeedLevel();
        speedSeekBar.setProgress(speedLevel);
        speedValue.setText(gameSettings.getSpeedName());
        soundSwitch.setChecked(gameSettings.isSoundEnabled());
        vibrationSwitch.setChecked(gameSettings.isVibrationEnabled());
    }

    private void saveSettings() {
        int speedLevel = speedSeekBar.getProgress();
        boolean soundEnabled = soundSwitch.isChecked();
        boolean vibrationEnabled = vibrationSwitch.isChecked();

        gameSettings.saveSettings(speedLevel, soundEnabled, vibrationEnabled);
    }
}