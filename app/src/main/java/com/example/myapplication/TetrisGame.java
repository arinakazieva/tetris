package com.example.myapplication;

import java.util.Random;

public class TetrisGame {

    public static final int WIDTH = 10;
    public static final int HEIGHT = 20;

    private int[][] board;
    private Tetromino currentPiece;
    private Tetromino nextPiece;
    private int score;
    private int level;
    private int linesCleared;
    private boolean gameOver;
    private Random random;
    private int pieceX, pieceY;

    public TetrisGame() {
        board = new int[HEIGHT][WIDTH];
        random = new Random();
        resetGame();
    }

    public void resetGame() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                board[y][x] = 0;
            }
        }

        score = 0;
        level = 1;
        linesCleared = 0;
        gameOver = false;

        currentPiece = Tetromino.getRandomPiece();
        nextPiece = Tetromino.getRandomPiece();
        pieceX = WIDTH / 2 - currentPiece.getWidth() / 2;
        pieceY = 0;

        if (checkCollision(pieceX, pieceY, currentPiece)) {
            gameOver = true;
        }
    }

    public void update() {
        if (gameOver) return;

        if (!movePiece(0, 1)) {
            lockPiece();
            clearLines();
            spawnNewPiece();
        }
    }

    private void lockPiece() {
        int[][] shape = currentPiece.getShape();
        int color = currentPiece.getColor();

        for (int y = 0; y < shape.length; y++) {
            for (int x = 0; x < shape[y].length; x++) {
                if (shape[y][x] == 1) {
                    int boardY = pieceY + y;
                    int boardX = pieceX + x;
                    if (boardY >= 0 && boardY < HEIGHT &&
                            boardX >= 0 && boardX < WIDTH) {
                        board[boardY][boardX] = color;
                    }
                }
            }
        }
    }

    private void clearLines() {
        int linesClearedThisTurn = 0;

        for (int y = HEIGHT - 1; y >= 0; y--) {
            boolean lineComplete = true;

            for (int x = 0; x < WIDTH; x++) {
                if (board[y][x] == 0) {
                    lineComplete = false;
                    break;
                }
            }

            if (lineComplete) {
                linesClearedThisTurn++;

                for (int yy = y; yy > 0; yy--) {
                    for (int xx = 0; xx < WIDTH; xx++) {
                        board[yy][xx] = board[yy - 1][xx];
                    }
                }

                for (int x = 0; x < WIDTH; x++) {
                    board[0][x] = 0;
                }

                y++;
            }
        }

        if (linesClearedThisTurn > 0) {
            linesCleared += linesClearedThisTurn;
            score += calculateScore(linesClearedThisTurn);
            level = linesCleared / 10 + 1;
        }
    }

    private int calculateScore(int lines) {
        switch (lines) {
            case 1: return 40 * level;
            case 2: return 100 * level;
            case 3: return 300 * level;
            case 4: return 1200 * level;
            default: return 0;
        }
    }

    private void spawnNewPiece() {
        currentPiece = nextPiece;
        nextPiece = Tetromino.getRandomPiece();
        pieceX = WIDTH / 2 - currentPiece.getWidth() / 2;
        pieceY = 0;

        if (checkCollision(pieceX, pieceY, currentPiece)) {
            gameOver = true;
        }
    }

    public boolean moveLeft() {
        return movePiece(-1, 0);
    }

    public boolean moveRight() {
        return movePiece(1, 0);
    }

    public boolean moveDown() {
        return movePiece(0, 1);
    }

    private boolean movePiece(int deltaX, int deltaY) {
        int newX = pieceX + deltaX;
        int newY = pieceY + deltaY;

        if (!checkCollision(newX, newY, currentPiece)) {
            pieceX = newX;
            pieceY = newY;
            return true;
        }
        return false;
    }

    public void rotate() {
        Tetromino rotated = currentPiece.rotate();

        int[][] kickOffsets = {
                {0, 0}, {-1, 0}, {1, 0}, {0, -1}, {-1, -1}, {1, -1}
        };

        for (int[] offset : kickOffsets) {
            int newX = pieceX + offset[0];
            int newY = pieceY + offset[1];

            if (!checkCollision(newX, newY, rotated)) {
                pieceX = newX;
                pieceY = newY;
                currentPiece = rotated;
                break;
            }
        }
    }

    public int hardDrop() {
        int linesDropped = 0;
        while (moveDown()) {
            linesDropped++;
        }
        return linesDropped;
    }

    private boolean checkCollision(int x, int y, Tetromino piece) {
        int[][] shape = piece.getShape();

        for (int py = 0; py < shape.length; py++) {
            for (int px = 0; px < shape[py].length; px++) {
                if (shape[py][px] == 1) {
                    int boardX = x + px;
                    int boardY = y + py;

                    if (boardX < 0 || boardX >= WIDTH || boardY >= HEIGHT) {
                        return true;
                    }

                    if (boardY >= 0 && board[boardY][boardX] != 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int[][] getBoard() {
        return board;
    }

    public Tetromino getCurrentPiece() {
        return currentPiece;
    }

    public Tetromino getNextPiece() {
        return nextPiece;
    }

    public int getScore() {
        return score;
    }

    public int getLevel() {
        return level;
    }

    public int getLinesCleared() {
        return linesCleared;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getPieceX() {
        return pieceX;
    }

    public int getPieceY() {
        return pieceY;
    }
}