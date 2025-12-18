package com.example.capstone_project_2025;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple radar view:
 * - call startSweep() to animate sweep
 * - call stopSweep() to stop
 * - call setDetectedPoints(List<DetectedPoint>) to show dots
 */
public class RadarView extends View {

    private Paint circlePaint;
    private Paint sweepPaint;
    private Paint dotPaint;
    private float sweepAngle = 0f;
    private ValueAnimator animator;
    private final List<DetectedPoint> points = new ArrayList<>();

    public RadarView(Context c) { super(c); init(); }
    public RadarView(Context c, AttributeSet a) { super(c, a); init(); }
    public RadarView(Context c, AttributeSet a, int s) { super(c, a, s); init(); }

    private void init() {
        circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setStyle(Paint.Style.STROKE);
        circlePaint.setColor(Color.argb(180, 0, 150, 0));
        circlePaint.setStrokeWidth(3f);

        sweepPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        sweepPaint.setStyle(Paint.Style.FILL);
        sweepPaint.setColor(Color.argb(60, 0, 200, 0));

        dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(Color.RED);

        animator = ValueAnimator.ofFloat(0f, 360f);
        animator.setDuration(3500);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.addUpdateListener(a -> {
            sweepAngle = (float) a.getAnimatedValue();
            invalidate();
        });
    }

    public void startSweep() {
        if (!animator.isStarted()) animator.start();
    }

    public void stopSweep() {
        if (animator.isStarted()) animator.cancel();
    }

    /**
     * Accepts list of points where:
     * - distRatio : 0.0 (near center) .. 1.0 (edge)
     * - angleDeg  : 0..360, 0 = North/up
     */
    public void setDetectedPoints(List<DetectedPoint> newPoints) {
        synchronized (points) {
            points.clear();
            if (newPoints != null) points.addAll(newPoints);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth(), h = getHeight();
        int cx = w / 2, cy = h / 2;
        int radius = Math.min(cx, cy) - 20;

        // draw circles
        for (int i = 1; i <= 4; i++) {
            float r = radius * i / 4f;
            circlePaint.setAlpha(160 - i * 20);
            canvas.drawCircle(cx, cy, r, circlePaint);
        }

        // draw sweep wedge
        canvas.save();
        canvas.rotate(sweepAngle, cx, cy);
        canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius, -6f, 12f, true, sweepPaint);
        canvas.restore();

        // draw points
        synchronized (points) {
            for (DetectedPoint p : points) {
                float angleRad = (float) Math.toRadians(p.angleDeg - 90); // convert so 0 at top
                float r = radius * p.distRatio;
                float px = cx + (float) (Math.cos(angleRad) * r);
                float py = cy + (float) (Math.sin(angleRad) * r);
                int alpha = (int) (255 * (1f - p.distRatio));
                if (alpha < 80) alpha = 80;
                dotPaint.setAlpha(alpha);
                canvas.drawCircle(px, py, 12f, dotPaint);
            }
        }
    }

    // small holder
    public static class DetectedPoint {
        public final String id;
        public final float distRatio;
        public final float angleDeg;
        public DetectedPoint(String id, float distRatio, float angleDeg) {
            this.id = id;
            this.distRatio = distRatio;
            this.angleDeg = angleDeg;
        }
    }
}
