package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class GameActivity extends AppCompatActivity {

    private GameView gameView;
    private TextView scoreView;
    private TextView levelView;
    private TextView linesView;
    private Button leftButton, rightButton, downButton, rotateButton, pauseButton, backButton, restartButton;
    private TetrisGame game;
    private Handler gameHandler;
    private boolean isPaused = false;
    private GameSettings gameSettings;
    private GameStats gameStats;
    private Runnable gameLoop;
    private int currentSpeed;
    private long gameStartTime;
    private int tetrisCount = 0;
    private boolean wasPaused = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Скрываем ActionBar если он есть
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Устанавливаем полноэкранный режим
        getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN,
                android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_game);

        // Инициализация настроек
        gameSettings = new GameSettings(this);
        gameStats = new GameStats(this);

        Toast.makeText(this, "Game started!", Toast.LENGTH_SHORT).show();

        // Находим все элементы
        gameView = findViewById(R.id.gameView);
        scoreView = findViewById(R.id.scoreView);
        levelView = findViewById(R.id.levelView);
        linesView = findViewById(R.id.linesView);

        leftButton = findViewById(R.id.leftButton);
        rightButton = findViewById(R.id.rightButton);
        downButton = findViewById(R.id.downButton);
        rotateButton = findViewById(R.id.rotateButton);
        pauseButton = findViewById(R.id.pauseButton);
        backButton = findViewById(R.id.btnBack);
        restartButton = findViewById(R.id.restartButton);

        // Создаем игровую логику
        game = new TetrisGame();
        gameView.setGame(game);

        // Настраиваем обработчик игры
        gameHandler = new Handler();

        // Обновляем UI
        updateUI();

        // Настраиваем кнопки управления
        setupControls();

        // Запускаем игровой цикл с текущей скоростью
        currentSpeed = gameSettings.getSpeedInMs();
        gameStartTime = System.currentTimeMillis();
        startGameLoop();
    }

    private void setupControls() {
        // Движение влево
        leftButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isPaused && !game.isGameOver()) {
                    game.moveLeft();
                    gameView.invalidate();
                }
            }
        });

        // Движение вправо
        rightButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isPaused && !game.isGameOver()) {
                    game.moveRight();
                    gameView.invalidate();
                }
            }
        });

        // Ускоренное падение
        downButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isPaused && !game.isGameOver()) {
                    game.moveDown();
                    gameView.invalidate();
                    updateUI();
                }
            }
        });

        // Длинное нажатие для мгновенного падения
        downButton.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (!isPaused && !game.isGameOver()) {
                    while (game.moveDown()) {
                        // Продолжаем падать
                    }
                    gameView.invalidate();
                    updateUI();
                    return true;
                }
                return false;
            }
        });

        // Вращение фигуры
        rotateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isPaused && !game.isGameOver()) {
                    game.rotate();
                    gameView.invalidate();
                }
            }
        });

        // Кнопка паузы
        pauseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                wasPaused = true;
                gameStats.addPause();
                togglePause();
            }
        });

        // Кнопка возврата в меню
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Кнопка рестарта
        restartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                restartGame();
            }
        });
    }

    private void startGameLoop() {
        gameLoop = new Runnable() {
            @Override
            public void run() {
                if (!isPaused && !game.isGameOver()) {
                    int previousLines = game.getLinesCleared();
                    game.update();

                    // Проверка на тетрис (4 линии за раз)
                    int linesClearedThisTurn = game.getLinesCleared() - previousLines;
                    if (linesClearedThisTurn == 4) {
                        tetrisCount++;
                    }

                    gameView.invalidate();
                    updateUI();

                    if (game.isGameOver()) {
                        // Сохраняем статистику после игры
                        long playTime = System.currentTimeMillis() - gameStartTime;
                        gameStats.updateStats(
                                game.getScore(),
                                game.getLinesCleared(),
                                game.getLevel(),
                                tetrisCount,
                                playTime
                        );

                        Toast.makeText(GameActivity.this,
                                "Game Over! Score: " + game.getScore(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Используем настройку скорости из GameSettings
                    int baseSpeed = gameSettings.getSpeedInMs();
                    // Корректируем скорость в зависимости от уровня
                    int speed = Math.max(50, baseSpeed - (game.getLevel() - 1) * 30);

                    gameHandler.postDelayed(this, speed);
                }
            }
        };
        gameHandler.postDelayed(gameLoop, currentSpeed);
    }

    // МЕТОД ДЛЯ ПАУЗЫ/ВОЗОБНОВЛЕНИЯ
    private void togglePause() {
        isPaused = !isPaused;
        if (isPaused) {
            pauseButton.setText("RESUME");
            Toast.makeText(this, "Game Paused", Toast.LENGTH_SHORT).show();
        } else {
            pauseButton.setText("PAUSE");
            startGameLoop();
        }
    }

    // МЕТОД ДЛЯ ПЕРЕЗАПУСКА ИГРЫ
    private void restartGame() {
        game.resetGame();
        isPaused = false;
        wasPaused = false;
        pauseButton.setText("PAUSE");
        tetrisCount = 0;
        gameStartTime = System.currentTimeMillis();
        updateUI();
        gameView.invalidate();

        if (gameHandler != null) {
            gameHandler.removeCallbacksAndMessages(null);
        }
        currentSpeed = gameSettings.getSpeedInMs();
        startGameLoop();
    }

    // МЕТОД ДЛЯ ОБНОВЛЕНИЯ ИНТЕРФЕЙСА
    private void updateUI() {
        scoreView.setText("Score: " + game.getScore());
        levelView.setText("Level: " + game.getLevel());
        linesView.setText("Lines: " + game.getLinesCleared());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // При возвращении в игру обновляем скорость настроек
        if (gameSettings != null) {
            currentSpeed = gameSettings.getSpeedInMs();
        }

        if (!game.isGameOver() && isPaused) {
            isPaused = false;
            pauseButton.setText("PAUSE");
            startGameLoop();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        isPaused = true;
        if (gameHandler != null) {
            gameHandler.removeCallbacksAndMessages(null);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gameHandler != null) {
            gameHandler.removeCallbacksAndMessages(null);
        }
    }
}