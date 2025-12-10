package com.example.myapplication;

import java.util.Random;

public class Tetromino {

    public static final int[][][] SHAPES = {
            {
                    {0,0,0,0},
                    {1,1,1,1},
                    {0,0,0,0},
                    {0,0,0,0}
            },
            {
                    {1,0,0},
                    {1,1,1},
                    {0,0,0}
            },
            {
                    {0,0,1},
                    {1,1,1},
                    {0,0,0}
            },
            {
                    {1,1},
                    {1,1}
            },
            {
                    {0,1,1},
                    {1,1,0},
                    {0,0,0}
            },
            {
                    {0,1,0},
                    {1,1,1},
                    {0,0,0}
            },
            {
                    {1,1,0},
                    {0,1,1},
                    {0,0,0}
            }
    };

    public static final int[] COLORS = {
            0xFF00FFFF,    // Голубой - I
            0xFF0000FF,    // Синий - J
            0xFFFFA500,    // Оранжевый - L
            0xFFFFFF00,    // Желтый - O
            0xFF00FF00,    // Зеленый - S
            0xFF800080,    // Фиолетовый - T
            0xFFFF0000     // Красный - Z
    };

    private int[][] shape;
    private int color;
    private int shapeIndex;

    public Tetromino(int[][] shape, int shapeIndex) {
        this.shape = shape;
        this.shapeIndex = shapeIndex;
        this.color = COLORS[shapeIndex];
    }

    public Tetromino(int[][] shape) {
        this.shape = shape;
        // Находим индекс формы для определения цвета
        for (int i = 0; i < SHAPES.length; i++) {
            if (arraysEqual(shape, SHAPES[i])) {
                this.shapeIndex = i;
                this.color = COLORS[i];
                break;
            }
        }
    }

    public static Tetromino getRandomPiece() {
        Random random = new Random();
        int index = random.nextInt(SHAPES.length);
        return new Tetromino(SHAPES[index], index);
    }

    public Tetromino rotate() {
        int size = shape.length;
        int[][] rotated = new int[size][size];

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                rotated[x][size - 1 - y] = shape[y][x];
            }
        }

        if (size == 2) {
            return this;
        }

        // ВАЖНО: Сохраняем тот же цвет при вращении
        return new Tetromino(rotated, this.shapeIndex);
    }

    private boolean arraysEqual(int[][] a1, int[][] a2) {
        if (a1.length != a2.length) return false;
        for (int i = 0; i < a1.length; i++) {
            if (a1[i].length != a2[i].length) return false;
            for (int j = 0; j < a1[i].length; j++) {
                if (a1[i][j] != a2[i][j]) return false;
            }
        }
        return true;
    }

    public int[][] getShape() {
        return shape;
    }

    public int getColor() {
        return color;
    }

    public int getWidth() {
        return shape[0].length;
    }

    public int getHeight() {
        return shape.length;
    }

    public int getShapeIndex() {
        return shapeIndex;
    }
}