package com.group.hydrotrack;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// A custom View that animates coloured confetti particles falling down the screen.
// It is shown inside a dialog when the user reaches their daily water goal.
public class ConfettiView extends View {

    private static final int PARTICLE_COUNT = 120;  // total number of confetti pieces
    private static final long DURATION_MS = 3200;    // how long the animation lasts in milliseconds

    private final List<Particle> particles = new ArrayList<>(); // all active confetti pieces
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG); // used to draw each piece
    private final Random random = new Random();    // used to randomise positions, speeds, and colours
    private long startTime = -1;                   // the system time when the animation started (-1 = not started)
    private boolean running = false;               // true while the animation is playing

    // The pool of colours used randomly for confetti pieces (gold, blue, teal, red, purple, orange, green, pink)
    private static final int[] COLORS = {
            0xFFFFD700, 0xFF2E86C1, 0xFF1ABC9C, 0xFFE74C3C,
            0xFF9B59B6, 0xFFF39C12, 0xFF27AE60, 0xFFFF69B4
    };

    // Holds the starting properties of one confetti piece
    private static class Particle {
        float x, y;          // starting position on screen
        float vx, vy;        // horizontal and vertical speed
        float rotation, vr;  // starting angle and rotation speed
        int color;           // fill colour
        float size;          // size of the piece in pixels
        float alpha = 1f;    // opacity (fades out at the end of the animation)
        int shape;           // 0 = rectangle, 1 = circle, 2 = line
    }

    public ConfettiView(Context context) {
        super(context);
    }

    public ConfettiView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    // Starts the animation from scratch (clears old particles and triggers the first draw)
    public void start() {
        particles.clear(); // remove any leftover particles from a previous run
        running = true;
        startTime = -1;    // reset so the timer starts fresh on the first draw
        postInvalidate(); // schedule a draw on the UI thread
    }

    // Creates all confetti particles with random starting values above the top of the screen
    private void spawnParticles(int width) {
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            Particle p = new Particle();
            p.x = random.nextFloat() * width;          // random X across the screen width
            p.y = -random.nextFloat() * 200;           // start above the visible area so they fall in
            p.vx = (random.nextFloat() - 0.5f) * 8f;  // random left or right drift
            p.vy = 4f + random.nextFloat() * 8f;       // random downward speed
            p.rotation = random.nextFloat() * 360f;    // random starting angle
            p.vr = (random.nextFloat() - 0.5f) * 12f; // random spin speed (clockwise or anti-clockwise)
            p.color = COLORS[random.nextInt(COLORS.length)]; // pick a random colour
            p.size = 8f + random.nextFloat() * 14f;    // random size between 8 and 22 pixels
            p.shape = random.nextInt(3);               // randomly pick rectangle, circle, or line
            particles.add(p);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!running) return;

        long now = System.currentTimeMillis();
        if (startTime < 0) {
            startTime = now;          // record when the animation started
            spawnParticles(getWidth()); // create all particles on the first frame
        }

        float elapsed = (now - startTime) / 1000f;           // seconds since the animation started
        float progress = elapsed / (DURATION_MS / 1000f);    // 0.0 = just started, 1.0 = finished

        canvas.drawColor(Color.TRANSPARENT);

        for (Particle p : particles) {
            float t = elapsed;
            float px = p.x + p.vx * t * 30f;
            float py = p.y + p.vy * t * 30f + 0.5f * 200f * t * t;
            float rot = p.rotation + p.vr * t * 40f;

                // Fade each piece out gradually during the last 30% of the animation
            float alpha = progress > 0.7f ? 1f - ((progress - 0.7f) / 0.3f) : 1f;
            alpha = Math.max(0f, alpha); // clamp so opacity never goes below zero

            paint.setColor(p.color);
            paint.setAlpha((int) (alpha * 255));

            canvas.save();
            canvas.translate(px, py);
            canvas.rotate(rot);

            // Draw the particle in one of three shapes
            switch (p.shape) {
                case 0: // flat rectangle (like a real confetti piece)
                    canvas.drawRect(-p.size / 2f, -p.size / 4f, p.size / 2f, p.size / 4f, paint);
                    break;
                case 1: // small circle
                    canvas.drawCircle(0, 0, p.size / 2.5f, paint);
                    break;
                case 2: // thin line (streamer)
                    paint.setStrokeWidth(3f);
                    paint.setStyle(Paint.Style.STROKE);
                    canvas.drawLine(-p.size / 2f, 0, p.size / 2f, 0, paint);
                    paint.setStyle(Paint.Style.FILL); // reset back to fill for the next particle
                    break;
            }
            canvas.restore();
        }

        if (progress < 1f) {
            postInvalidateDelayed(16); // schedule the next frame in ~16ms (approx. 60 fps)
        } else {
            // Animation finished: stop drawing and hide the view
            running = false;
            setVisibility(GONE);
        }
    }
}
