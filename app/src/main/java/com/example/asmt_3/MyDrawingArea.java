package com.example.asmt_3;

import android.animation.Animator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.animation.ValueAnimator;
import android.view.animation.AccelerateInterpolator;
import java.util.ArrayList;
import java.util.List;

import androidx.annotation.Nullable;


public class MyDrawingArea extends View {
    Path path;
    Bitmap bmp;
    Paint ballPaint;
    private List<Ball> balls = new ArrayList<>();

    private ValueAnimator valueAnimator;
    private boolean isAnimating;

    public MyDrawingArea(Context context) {
        super(context);
        path = new Path();
        ballPaint = new Paint();
        ballPaint.setStyle(Paint.Style.FILL);
        ballPaint.setAntiAlias(true);
        ballPaint.setColor(Color.rgb(0,0,255));

    }

    public MyDrawingArea(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        path = new Path();
        ballPaint = new Paint();
        ballPaint.setStyle(Paint.Style.FILL);
        ballPaint.setAntiAlias(true);
        ballPaint.setColor(Color.rgb(0,0,255));
    }

    public MyDrawingArea(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        path = new Path();
        ballPaint = new Paint();
        ballPaint.setStyle(Paint.Style.FILL);
        ballPaint.setAntiAlias(true);
        ballPaint.setColor(Color.rgb(0,0,255));
    }

    public MyDrawingArea(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        path = new Path();
        ballPaint = new Paint();
        ballPaint.setStyle(Paint.Style.FILL);
        ballPaint.setAntiAlias(true);
        ballPaint.setColor(Color.rgb(0,0,255));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Paint p = new Paint();
        p.setColor(Color.BLACK);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(5f);
/*
Note: Declare path somewhere outside onDraw
Path path = new Path();

*/      /*Path testPath = new Path();
        testPath.moveTo(100, 100);
        testPath.lineTo(150, 50);
        testPath.lineTo(200, 150);
        testPath.lineTo(250, 100);
        testPath.lineTo(300, 120);
        testPath.moveTo(120, 400);
        testPath.lineTo(170, 350);
        testPath.lineTo(220, 450);
        testPath.lineTo(270, 400);
        testPath.lineTo(320, 420);
        canvas.drawPath(testPath, p);
           */
        canvas.drawPath(path, p);

        if(isAnimating) {
            for (Ball ball : balls) {
                if (ball.isActive) {
                    canvas.drawCircle(ball.curr_x, ball.curr_y, 10, ballPaint);
                }
            }
        }

    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX(), y = event.getY();
        int action = event.getAction();
        if(action == MotionEvent.ACTION_DOWN){
            path.moveTo(x, y); //path is global. Same thing that onDraw uses.
        }
        else if(action == MotionEvent.ACTION_MOVE){
            path.lineTo(x, y);
            invalidate();
        }
        return true;
    }

    public Bitmap getBitmap()
    {
        bmp = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint();
        p.setColor(Color.BLACK);
        p.setStyle(Paint.Style.STROKE);
        p.setAntiAlias(true);
        p.setStrokeWidth(5f);
        c.drawPath(path, p); //path is global. The very same thing that onDraw uses.
        return bmp;
    }

    public void clear() {
        path.reset();
        invalidate();
    }

    public void ballAnimation() {
        if (valueAnimator != null && valueAnimator.isRunning()) {
            valueAnimator.cancel();
            valueAnimator = null;
        }

        isAnimating = false;
        balls.clear();

        PathMeasure pathMeasure = new PathMeasure(path, false);


        do {
            float length = pathMeasure.getLength();
            float[] coords = new float[2];

            int ballCount = 0;
            int maxBalls = 300;

            for (float distance = 0; distance <= length && ballCount < maxBalls; distance += 20) {
                pathMeasure.getPosTan(distance, coords, null);
                balls.add(new Ball(coords[0], coords[1]));
                ballCount++;
            }

        } while (pathMeasure.nextContour());

        if (balls.isEmpty()) {
            return;
        }

        isAnimating = true;

        final long[] lastFrameTime = {0};

        valueAnimator = ValueAnimator.ofFloat(0, 5000);
        valueAnimator.setDuration(5000);

        valueAnimator.addUpdateListener(animation -> {
            long currentTime = System.currentTimeMillis();

            if (lastFrameTime[0] == 0) {
                lastFrameTime[0] = currentTime;
                return;
            }

            float deltaTime = (currentTime - lastFrameTime[0]) / 1000f;
            lastFrameTime[0] = currentTime;

            int height = getHeight();

            for (Ball ball : balls) {
                ball.animate(deltaTime, height);
            }

            boolean allInactive = true;
            for (Ball ball : balls) {
                if (ball.isActive) {
                    allInactive = false;
                    break;
                }
            }

            //END EARLY IF VELOCITY TOO LOW
            if (allInactive) {
                valueAnimator.cancel();
                isAnimating = false;
                balls.clear();
            }

            invalidate();
        });


        valueAnimator.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isAnimating = false;
                balls.clear();
                invalidate();
                System.out.println("Animation ended");
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                isAnimating = false;
                balls.clear();
                invalidate();
                System.out.println("Animation cancelled");
            }

            @Override
            public void onAnimationStart(Animator animation) {}

            @Override
            public void onAnimationRepeat(Animator animation) {}
        });

        valueAnimator.start();
        System.out.println("Animation started!");
    }

}
