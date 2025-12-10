package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class GameView extends View {

    private TetrisGame game;
    private Paint paint;
    private Paint gridPaint;
    private Paint textPaint;
    private Paint borderPaint;
    private float cellSize;
    private float boardLeft, boardTop;
    private float boardWidth, boardHeight;
    private float padding = 5;
    private float statusBarHeight = 50; // Высота статус-бара

    public GameView(Context context) {
        super(context);
        init();
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);

        gridPaint = new Paint();
        gridPaint.setColor(Color.parseColor("#333333"));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1);

        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(40);
        textPaint.setAntiAlias(true);
        textPaint.setFakeBoldText(true);

        borderPaint = new Paint();
        borderPaint.setColor(Color.WHITE);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1);
    }

    public void setGame(TetrisGame game) {
        this.game = game;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        // Вычисляем размер игрового поля с учетом статус-бара
        float availableWidth = w - 2 * padding;
        float availableHeight = h - 2 * padding - statusBarHeight;

        cellSize = Math.min(
                availableWidth / TetrisGame.WIDTH,
                availableHeight / TetrisGame.HEIGHT
        );

        // Игровое поле по центру с учетом отступа сверху
        boardWidth = TetrisGame.WIDTH * cellSize;
        boardHeight = TetrisGame.HEIGHT * cellSize;
        boardLeft = (w - boardWidth) / 2;
        boardTop = (h - boardHeight) / 2 + statusBarHeight / 4; // Смещаем немного вниз

        // Дополнительная проверка и коррекция
        if (boardTop < statusBarHeight + 20) {
            boardTop = statusBarHeight + 20;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (game == null) return;

        canvas.drawColor(Color.parseColor("#1a1a2e"));

        drawGrid(canvas);
        drawBoard(canvas);
        drawCurrentPiece(canvas);
        drawNextPiece(canvas);
        drawGameInfo(canvas);
    }

    private void drawGrid(Canvas canvas) {
        // Фон игрового поля
        paint.setColor(Color.parseColor("#0f3460"));
        canvas.drawRect(
                boardLeft - 1,
                boardTop - 1,
                boardLeft + boardWidth + 1,
                boardTop + boardHeight + 1,
                paint
        );

        // Сетка
        for (int x = 0; x <= TetrisGame.WIDTH; x++) {
            float lineX = boardLeft + x * cellSize;
            canvas.drawLine(
                    lineX, boardTop,
                    lineX, boardTop + boardHeight,
                    gridPaint
            );
        }

        for (int y = 0; y <= TetrisGame.HEIGHT; y++) {
            float lineY = boardTop + y * cellSize;
            canvas.drawLine(
                    boardLeft, lineY,
                    boardLeft + boardWidth, lineY,
                    gridPaint
            );
        }
    }

    private void drawBoard(Canvas canvas) {
        int[][] board = game.getBoard();

        for (int y = 0; y < TetrisGame.HEIGHT; y++) {
            for (int x = 0; x < TetrisGame.WIDTH; x++) {
                if (board[y][x] != 0) {
                    drawCell(canvas, x, y, board[y][x]);
                }
            }
        }
    }

    private void drawCurrentPiece(Canvas canvas) {
        if (game.isGameOver()) return;

        Tetromino piece = game.getCurrentPiece();
        if (piece == null) return;

        int[][] shape = piece.getShape();
        int color = piece.getColor();
        int pieceX = game.getPieceX();
        int pieceY = game.getPieceY();

        for (int y = 0; y < shape.length; y++) {
            for (int x = 0; x < shape[y].length; x++) {
                if (shape[y][x] == 1) {
                    drawCell(canvas, pieceX + x, pieceY + y, color);
                }
            }
        }
    }

    private void drawNextPiece(Canvas canvas) {
        Tetromino nextPiece = game.getNextPiece();
        if (nextPiece == null) return;

        // Очень маленькое окошко предпросмотра
        float previewCellSize = cellSize * 0.35f;
        int previewGridSize = 3;

        float previewWidth = previewGridSize * previewCellSize;
        float previewHeight = previewGridSize * previewCellSize;

        // Позиция окна предпросмотра - в правом верхнем углу игрового поля
        float previewLeft = boardLeft + boardWidth - previewWidth - 10;
        float previewTop = boardTop + 10;

        // Фон окна предпросмотра
        paint.setColor(Color.parseColor("#16213e"));
        canvas.drawRect(
                previewLeft - 3,
                previewTop - 3,
                previewLeft + previewWidth + 3,
                previewTop + previewHeight + 3,
                paint
        );

        // Тонкая рамка
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRect(
                previewLeft - 3,
                previewTop - 3,
                previewLeft + previewWidth + 3,
                previewTop + previewHeight + 3,
                borderPaint
        );

        // Очень маленький заголовок
        textPaint.setTextSize(12);
        textPaint.setColor(Color.WHITE);
        canvas.drawText("NEXT",
                previewLeft + previewWidth/2 - 15,
                previewTop - 5,
                textPaint);

        int[][] shape = nextPiece.getShape();
        int color = nextPiece.getColor();

        // Центрируем фигуру в окне предпросмотра
        int shapeWidth = shape[0].length;
        int shapeHeight = shape.length;

        float offsetX = (previewGridSize - shapeWidth) * previewCellSize / 2;
        float offsetY = (previewGridSize - shapeHeight) * previewCellSize / 2;

        // Рисуем фигуру
        for (int y = 0; y < shapeHeight; y++) {
            for (int x = 0; x < shapeWidth; x++) {
                if (shape[y][x] == 1) {
                    float cellLeft = previewLeft + offsetX + x * previewCellSize;
                    float cellTop = previewTop + offsetY + y * previewCellSize;
                    drawTinyPreviewCell(canvas, cellLeft, cellTop, color, previewCellSize);
                }
            }
        }
    }

    private void drawCell(Canvas canvas, int x, int y, int color) {
        float left = boardLeft + x * cellSize;
        float top = boardTop + y * cellSize;

        // Не рисуем ячейки, которые слишком далеко над полем
        if (y < -5) return;

        // Основная заливка
        paint.setColor(color);
        RectF rect = new RectF(
                left + 1,
                top + 1,
                left + cellSize - 1,
                top + cellSize - 1
        );
        canvas.drawRoundRect(rect, 4, 4, paint);

        // Упрощенный световой эффект
        paint.setColor(Color.argb(80, 255, 255, 255));
        canvas.drawRect(
                left + 1,
                top + 1,
                left + 1 + (cellSize - 2) * 0.3f,
                top + cellSize - 1,
                paint
        );

        // Тонкий контур
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(0.5f);
        canvas.drawRoundRect(rect, 4, 4, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawTinyPreviewCell(Canvas canvas, float left, float top, int color, float size) {
        // Очень маленькие ячейки для предпросмотра
        paint.setColor(color);
        RectF rect = new RectF(
                left,
                top,
                left + size,
                top + size
        );
        canvas.drawRoundRect(rect, 1, 1, paint);
    }

    private void drawGameInfo(Canvas canvas) {
        if (game.isGameOver()) {
            textPaint.setTextSize(40);
            textPaint.setColor(Color.RED);
            canvas.drawText("GAME OVER",
                    getWidth() / 2 - 100,
                    getHeight() / 2,
                    textPaint);

            textPaint.setTextSize(28);
            textPaint.setColor(Color.WHITE);
            canvas.drawText("Score: " + game.getScore(),
                    getWidth() / 2 - 50,
                    getHeight() / 2 + 40,
                    textPaint);
        }
    }
}