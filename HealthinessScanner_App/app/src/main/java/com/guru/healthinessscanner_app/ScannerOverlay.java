package com.guru.healthinessscanner_app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class ScannerOverlay extends View {

    private Paint cornerPaint;

    public ScannerOverlay(Context context) {
        super(context);
        init();
    }

    public ScannerOverlay(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ScannerOverlay(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        cornerPaint = new Paint();
        cornerPaint.setColor(Color.WHITE);
        cornerPaint.setStyle(Paint.Style.STROKE);
        cornerPaint.setStrokeWidth(12);  // bold thickness
        cornerPaint.setAntiAlias(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = canvas.getWidth();
        int height = canvas.getHeight();

        int boxWidth = width * 3 / 4;
        int boxHeight = height / 4;

        int left = (width - boxWidth) / 2;
        int top = (height - boxHeight) / 2;
        int right = left + boxWidth;
        int bottom = top + boxHeight;

        int cornerLength = 60; // length of each corner line in pixels

        // Top-left corner
        canvas.drawLine(left, top, left + cornerLength, top, cornerPaint);
        canvas.drawLine(left, top, left, top + cornerLength, cornerPaint);

        // Top-right corner
        canvas.drawLine(right, top, right - cornerLength, top, cornerPaint);
        canvas.drawLine(right, top, right, top + cornerLength, cornerPaint);

        // Bottom-left corner
        canvas.drawLine(left, bottom, left + cornerLength, bottom, cornerPaint);
        canvas.drawLine(left, bottom, left, bottom - cornerLength, cornerPaint);

        // Bottom-right corner
        canvas.drawLine(right, bottom, right - cornerLength, bottom, cornerPaint);
        canvas.drawLine(right, bottom, right, bottom - cornerLength, cornerPaint);
    }
}
