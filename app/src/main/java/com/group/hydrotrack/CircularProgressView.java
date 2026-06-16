package com.group.hydrotrack;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;

// A custom View that draws a circular arc showing how much of the daily water goal has been reached.
// The arc fills from the bottom-left, sweeps 270 degrees, and uses a blue-to-green gradient.
// Text inside the arc shows the percentage, current amount, and a motivational status message.
public class CircularProgressView extends View {

    private Paint trackPaint;       // draws the grey background arc (the full ring)
    private Paint progressPaint;     // draws the coloured filled portion of the arc
    private Paint textPaintPercent;  // large bold text for the percentage (e.g. "45.0%")
    private Paint textPaintAmount;   // smaller text for "current / goal mL"
    private Paint textPaintStatus;   // small grey status text (e.g. "Keep going!")
    private Paint glowPaint;         // a blurred wider arc behind the progress arc for a glow effect

    private int currentIntake = 0;                        // how many mL the user has drunk today
    private int goalIntake = 2000;                         // the user's daily goal in mL
    private String statusText = "First sip time! 💧";      // motivational message shown inside the arc

    private static final float START_ANGLE = 135f;    // the arc starts at the bottom-left (135 degrees)
    private static final float SWEEP_MAX = 270f;       // the arc spans 270 degrees around the circle
    private static final float STROKE_WIDTH_DP = 18f;  // thickness of the arc stroke in dp
    private static final float GLOW_WIDTH_DP = 28f;    // thickness of the blurred glow arc in dp

    public CircularProgressView(Context context) {
        super(context);
        init();
    }

    public CircularProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CircularProgressView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    // Sets up all Paint objects with their colours, stroke widths, and text sizes
    private void init() {
        float density = getResources().getDisplayMetrics().density; // convert dp to pixels
        float strokeWidth = STROKE_WIDTH_DP * density;
        float glowWidth = GLOW_WIDTH_DP * density;

        trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(strokeWidth);
        trackPaint.setColor(Color.parseColor("#1E2A3A"));
        trackPaint.setStrokeCap(Paint.Cap.ROUND);

        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(glowWidth);
        glowPaint.setColor(Color.parseColor("#102030"));
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setMaskFilter(new android.graphics.BlurMaskFilter(glowWidth / 2f,
                android.graphics.BlurMaskFilter.Blur.NORMAL));

        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(strokeWidth);
        progressPaint.setColor(Color.parseColor("#2E86C1"));
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        textPaintPercent = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaintPercent.setColor(Color.WHITE);
        textPaintPercent.setTextAlign(Paint.Align.CENTER);
        textPaintPercent.setTextSize(56f * density);
        textPaintPercent.setFakeBoldText(true);

        textPaintAmount = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaintAmount.setColor(Color.parseColor("#2E86C1"));
        textPaintAmount.setTextAlign(Paint.Align.CENTER);
        textPaintAmount.setTextSize(16f * density);

        textPaintStatus = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaintStatus.setColor(Color.parseColor("#7F8C8D"));
        textPaintStatus.setTextAlign(Paint.Align.CENTER);
        textPaintStatus.setTextSize(13f * density);
    }

    // Call this to update the arc with new intake/goal values; triggers a redraw
    public void setProgress(int currentIntake, int goalIntake) {
        this.currentIntake = currentIntake;
        this.goalIntake = goalIntake > 0 ? goalIntake : 2000; // avoid using zero as the goal
        updateStatusText();  // pick the right motivational message for this progress level
        invalidate();        // ask Android to call onDraw() again
    }

    // Manually override the status text and redraw
    public void setStatusText(String text) {
        this.statusText = text;
        invalidate();
    }

    // Picks a motivational message based on how close the user is to their goal
    private void updateStatusText() {
        float pct = (goalIntake > 0) ? (currentIntake * 100f / goalIntake) : 0f;
        if (currentIntake == 0) {
            statusText = "First sip time! 💧";  // nothing logged yet
        } else if (pct < 50f) {
            statusText = "Keep going! 💪";      // less than half way
        } else if (pct < 100f) {
            statusText = "Almost there! 🔥";    // more than half but not done
        } else {
            statusText = "Goal reached! 🎉";    // 100% or more
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float density = getResources().getDisplayMetrics().density;
        float strokeWidth = STROKE_WIDTH_DP * density;
        float padding = strokeWidth * 1.6f;

        float w = getWidth();
        float h = getHeight();
        float size = Math.min(w, h) - padding * 2; // make the arc fit inside the view with padding
        float cx = w / 2f; // horizontal centre of the view
        float cy = h / 2f; // vertical centre of the view

        // The bounding box that defines the circle the arc is drawn on
        RectF oval = new RectF(cx - size / 2f, cy - size / 2f, cx + size / 2f, cy + size / 2f);

        // Draw the full background ring (always the same grey arc)
        canvas.drawArc(oval, START_ANGLE, SWEEP_MAX, false, trackPaint);

        // Calculate how much of the arc to fill based on the current progress
        float pct = Math.min(1f, (goalIntake > 0) ? ((float) currentIntake / goalIntake) : 0f);
        float sweep = SWEEP_MAX * pct; // the angle in degrees to fill

        if (pct > 0f) {
            // Apply a colour gradient from dark blue → blue → green along the arc
            SweepGradient gradient = new SweepGradient(cx, cy,
                    new int[]{Color.parseColor("#1A5276"), Color.parseColor("#2E86C1"), Color.parseColor("#1ABC9C")},
                    new float[]{0f, 0.5f, 1f});
            progressPaint.setShader(gradient);
            canvas.drawArc(oval, START_ANGLE, sweep, false, progressPaint); // draw the filled portion
        }

        // Draw the large percentage number in the centre of the arc (e.g. "45.0%")
        float percentVal = pct * 100f;
        String percentStr = String.format("%.1f%%", percentVal);
        float textY = cy - (textPaintPercent.descent() + textPaintPercent.ascent()) / 2f - 14f * density;
        canvas.drawText(percentStr, cx, textY, textPaintPercent);

        // Draw the "current / goal mL" line just below the percentage
        String amountStr = String.format("%.1f / %.1f mL", (float) currentIntake, (float) goalIntake);
        float amountY = textY + textPaintPercent.descent() + 18f * density;
        canvas.drawText(amountStr, cx, amountY, textPaintAmount);

        // Draw the motivational status text at the bottom (e.g. "Keep going!")
        float statusY = amountY + textPaintAmount.descent() + 18f * density;
        canvas.drawText(statusText, cx, statusY, textPaintStatus);
    }
}
