package com.example.pong;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class PongView extends SurfaceView implements Runnable {

    private Thread gameThread;
    private volatile boolean isPlaying;
    private SurfaceHolder surfaceHolder;
    private Paint paint;

    // Game objects
    private int paddleWidth = 100;
    private int paddleHeight = 20;
    private int playerPaddleX;
    private int aiPaddleX;
    private int paddleY;
    private int ballX;
    private int ballY;
    private int ballSize = 20;
    private int ballSpeedX = 5;
    private int ballSpeedY = 5;

    // Screen dimensions
    private int screenWidth;
    private int screenHeight;

    // Scores
    private int playerScore = 0;
    private int aiScore = 0;

    // AI difficulty
    private int aiSpeed = 4;

    public PongView(Context context) {
        super(context);
        surfaceHolder = getHolder();
        paint = new Paint();
        paint.setColor(Color.WHITE);
        paint.setTextSize(60);
        paint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        screenWidth = w;
        screenHeight = h;
        
        // Initialize positions
        paddleY = screenHeight - 50;
        playerPaddleX = screenWidth / 2 - paddleWidth / 2;
        aiPaddleX = screenWidth / 2 - paddleWidth / 2;
        ballX = screenWidth / 2;
        ballY = screenHeight / 2;
    }

    @Override
    public void run() {
        while (isPlaying) {
            if (surfaceHolder.getSurface().isValid()) {
                update();
                draw();
                try {
                    Thread.sleep(16);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void update() {
        // Move ball
        ballX += ballSpeedX;
        ballY += ballSpeedY;

        // Ball collision with walls
        if (ballX <= 0 || ballX >= screenWidth - ballSize) {
            ballSpeedX = -ballSpeedX;
        }

        // Ball collision with top wall (AI side)
        if (ballY <= 0) {
            // Check if AI paddle hits the ball
            if (ballX >= aiPaddleX && ballX <= aiPaddleX + paddleWidth) {
                ballSpeedY = -ballSpeedY;
                // Add some angle based on where it hit the paddle
                int hitPos = ballX - (aiPaddleX + paddleWidth / 2);
                ballSpeedX = hitPos / 10;
            } else {
                // Player scores
                playerScore++;
                resetBall();
            }
        }

        // Ball collision with bottom wall (Player side)
        if (ballY >= screenHeight - ballSize) {
            // Check if player paddle hits the ball
            if (ballX >= playerPaddleX && ballX <= playerPaddleX + paddleWidth) {
                ballSpeedY = -ballSpeedY;
                // Add some angle based on where it hit the paddle
                int hitPos = ballX - (playerPaddleX + paddleWidth / 2);
                ballSpeedX = hitPos / 10;
            } else {
                // AI scores
                aiScore++;
                resetBall();
            }
        }

        // AI paddle movement
        int aiPaddleCenter = aiPaddleX + paddleWidth / 2;
        if (aiPaddleCenter < ballX - 20) {
            aiPaddleX += aiSpeed;
        } else if (aiPaddleCenter > ballX + 20) {
            aiPaddleX -= aiSpeed;
        }

        // Keep AI paddle in bounds
        if (aiPaddleX < 0) aiPaddleX = 0;
        if (aiPaddleX > screenWidth - paddleWidth) aiPaddleX = screenWidth - paddleWidth;

        // Keep player paddle in bounds
        if (playerPaddleX < 0) playerPaddleX = 0;
        if (playerPaddleX > screenWidth - paddleWidth) playerPaddleX = screenWidth - paddleWidth;
    }

    private void resetBall() {
        ballX = screenWidth / 2;
        ballY = screenHeight / 2;
        ballSpeedX = (Math.random() > 0.5 ? 1 : -1) * 5;
        ballSpeedY = (Math.random() > 0.5 ? 1 : -1) * 5;
    }

    private void draw() {
        Canvas canvas = surfaceHolder.lockCanvas();
        if (canvas != null) {
            // Clear screen
            canvas.drawColor(Color.BLACK);

            // Draw center line
            paint.setColor(Color.GRAY);
            paint.setStrokeWidth(2);
            canvas.drawLine(0, screenHeight / 2, screenWidth, screenHeight / 2, paint);

            // Draw scores
            paint.setColor(Color.WHITE);
            canvas.drawText("AI: " + aiScore, screenWidth / 2, screenHeight / 2 - 50, paint);
            canvas.drawText("Player: " + playerScore, screenWidth / 2, screenHeight / 2 + 80, paint);

            // Draw AI paddle (top)
            paint.setColor(Color.RED);
            canvas.drawRect(aiPaddleX, 30, aiPaddleX + paddleWidth, 30 + paddleHeight, paint);

            // Draw player paddle (bottom)
            paint.setColor(Color.BLUE);
            canvas.drawRect(playerPaddleX, paddleY, playerPaddleX + paddleWidth, paddleY + paddleHeight, paint);

            // Draw ball
            paint.setColor(Color.WHITE);
            canvas.drawCircle(ballX + ballSize / 2, ballY + ballSize / 2, ballSize / 2, paint);

            surfaceHolder.unlockCanvasAndPost(canvas);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_MOVE) {
            playerPaddleX = (int) event.getX() - paddleWidth / 2;
        }
        return true;
    }

    public void resume() {
        isPlaying = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void pause() {
        isPlaying = false;
        try {
            gameThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
