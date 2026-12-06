
package com.mrx.meloloadsblock;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.VpnService;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.animation.ValueAnimator;
import android.view.Gravity;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView status;
    private GlowButton toggle;

    private boolean running = false;

    private ValueAnimator glowAnimator;

    private final int GREEN = Color.rgb(50, 211, 131);
    private final int RED = Color.rgb(255, 65, 65);

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(Color.rgb(5, 5, 5));
        getWindow().setNavigationBarColor(Color.rgb(5, 5, 5));
        getWindow().getDecorView().setSystemUiVisibility(0);

        buildUi();
    }

    private void buildUi() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(28), dp(54), dp(28), dp(28));
        root.setBackgroundColor(Color.rgb(5, 5, 5));

        // TITLE

        TextView title = new TextView(this);
        title.setText("MELOLO BLOCK");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        root.addView(title, matchWrap());

        // SUBTITLE

        TextView subtitle = new TextView(this);
        subtitle.setText("Pemblokir iklan khusus Melolo");
        subtitle.setTextColor(Color.rgb(145, 145, 145));
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams sp = matchWrap();
        sp.topMargin = dp(8);

        root.addView(subtitle, sp);

        // GAP

        View gap = new View(this);
        root.addView(
                gap,
                new LinearLayout.LayoutParams(1, dp(65))
        );

        // SHIELD

        TextView shield = new TextView(this);
        shield.setText("⬡");
        shield.setTextColor(GREEN);
        shield.setTextSize(58);
        shield.setGravity(Gravity.CENTER);

        root.addView(shield, matchWrap());

        // STATUS

        status = new TextView(this);
        status.setText("PERLINDUNGAN MATI");
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);
        status.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        status.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams stp = matchWrap();
        stp.topMargin = dp(18);

        root.addView(status, stp);

        // DETAIL

        TextView detail = new TextView(this);
        detail.setText("DNS filter untuk com.worldance.drama");
        detail.setTextColor(Color.rgb(130, 130, 130));
        detail.setTextSize(12);
        detail.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams dtp = matchWrap();
        dtp.topMargin = dp(8);

        root.addView(detail, dtp);

        // PREMIUM GLOW BUTTON

        toggle = new GlowButton();

        toggle.setText("AKTIFKAN");
        toggle.setTextColor(Color.WHITE);
        toggle.setTextSize(17);
        toggle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        toggle.setAllCaps(false);
        toggle.setGravity(Gravity.CENTER);

        toggle.setBackgroundColor(Color.TRANSPARENT);

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);

        RippleDrawable ripple = new RippleDrawable(
                ColorStateList.valueOf(
                        Color.argb(90, 255, 255, 255)
                ),
                null,
                mask
        );

        toggle.setForeground(ripple);

        LinearLayout.LayoutParams bp =
                new LinearLayout.LayoutParams(
                        dp(170),
                        dp(170)
                );

        bp.topMargin = dp(44);
        bp.gravity = Gravity.CENTER;

        root.addView(toggle, bp);

        toggle.setOnClickListener(v -> {

            toggle.animate()
                    .scaleX(0.92f)
                    .scaleY(0.92f)
                    .setDuration(100)
                    .withEndAction(() -> {

                        toggle.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(180)
                                .start();

                    })
                    .start();

            onToggle();
        });

        // FOOTER

        TextView footer = new TextView(this);
        footer.setText(
                "TANPA ROOT  •  TANPA LOG  •  TANPA FLOATING"
        );

        footer.setTextColor(Color.rgb(90, 90, 90));
        footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams fp = matchWrap();
        fp.topMargin = dp(30);

        root.addView(footer, fp);

        setContentView(root);

        toggle.setGlowColor(RED);
    }

    // =====================================
    // GLOW BUTTON
    // =====================================

    private class GlowButton extends Button {

        private final Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        private int glowColor = RED;

        private float intensity = 0.3f;

        public GlowButton() {
            super(MainActivity.this);

            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        public void setGlowColor(int color) {
            glowColor = color;
            invalidate();
        }

        public void setIntensity(float value) {
            intensity = value;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;

            float radius =
                    Math.min(cx, cy) - dp(30);

            // CAHAYA LUAR

            paint.setStyle(Paint.Style.FILL);

            paint.setColor(Color.rgb(25, 25, 25));

            int alpha = (int) (65 + intensity * 150);

            int glow = Color.argb(
                    alpha,
                    Color.red(glowColor),
                    Color.green(glowColor),
                    Color.blue(glowColor)
            );

            paint.setShadowLayer(
                    dp(Math.round(5 + intensity * 20)),
                    0,
                    0,
                    glow
            );

            canvas.drawCircle(
                    cx,
                    cy,
                    radius,
                    paint
            );

            paint.clearShadowLayer();

            // ISI TOMBOL

            paint.setColor(Color.rgb(25, 25, 25));
            paint.setStyle(Paint.Style.FILL);

            canvas.drawCircle(
                    cx,
                    cy,
                    radius,
                    paint
            );

            // GARIS GLOW

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(3));

            paint.setColor(glowColor);

            canvas.drawCircle(
                    cx,
                    cy,
                    radius,
                    paint
            );

            paint.setStyle(Paint.Style.FILL);

            // TEXT BUTTON

            super.onDraw(canvas);
        }
    }

    // =====================================
    // GLOW ANIMATION
    // =====================================

    private void startGlowAnimation() {

        stopGlowAnimation();

        glowAnimator = ValueAnimator.ofFloat(
                0.2f,
                1.0f
        );

        glowAnimator.setDuration(1600);

        glowAnimator.setRepeatCount(
                ValueAnimator.INFINITE
        );

        glowAnimator.setRepeatMode(
                ValueAnimator.REVERSE
        );

        glowAnimator.setInterpolator(
                new LinearInterpolator()
        );

        glowAnimator.addUpdateListener(animation -> {

            if (toggle != null) {

                float value =
                        (float) animation.getAnimatedValue();

                toggle.setIntensity(value);
            }
        });

        glowAnimator.start();
    }

    private void stopGlowAnimation() {

        if (glowAnimator != null) {

            glowAnimator.cancel();
            glowAnimator = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        startGlowAnimation();
    }

    @Override
    protected void onPause() {
        super.onPause();

        stopGlowAnimation();
    }

    // =====================================
    // VPN CONTROL
    // =====================================

    private void onToggle() {

        if (running) {

            startService(
                    new Intent(
                            this,
                            AdBlockVpnService.class
                    ).setAction(
                            AdBlockVpnService.ACTION_STOP
                    )
            );

            setRunning(false);
            return;
        }

        Intent prepare = VpnService.prepare(this);

        if (prepare != null) {

            startActivityForResult(
                    prepare,
                    100
            );

        } else {

            startVpn();
        }
    }

    private void startVpn() {

        Intent intent = new Intent(
                this,
                AdBlockVpnService.class
        );

        intent.setAction(
                AdBlockVpnService.ACTION_START
        );

        if (android.os.Build.VERSION.SDK_INT >= 26) {

            startForegroundService(intent);

        } else {

            startService(intent);
        }

        setRunning(true);
    }

    @Override
    protected void onActivityResult(
            int request,
            int result,
            Intent data
    ) {

        super.onActivityResult(request, result, data);

        if (request == 100 && result == RESULT_OK) {

            startVpn();
        }
    }

    // =====================================
    // STATUS UPDATE
    // =====================================

    private void setRunning(boolean value) {

        running = value;

        int color = value ? GREEN : RED;

        status.setText(
                value
                        ? "PERLINDUNGAN AKTIF"
                        : "PERLINDUNGAN MATI"
        );

        status.setTextColor(
                value ? GREEN : Color.WHITE
        );

        toggle.setText(
                value ? "MATIKAN" : "AKTIFKAN"
        );

        toggle.setGlowColor(color);

        toggle.animate()
                .scaleX(1.08f)
                .scaleY(1.08f)
                .setDuration(180)
                .withEndAction(() -> {

                    toggle.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(180)
                            .start();

                })
                .start();
    }

    // =====================================
    // UTILITIES
    // =====================================

    private LinearLayout.LayoutParams matchWrap() {

        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private int dp(int value) {

        return (int) (
                value *
                getResources().getDisplayMetrics().density
                + 0.5f
        );
    }
}
