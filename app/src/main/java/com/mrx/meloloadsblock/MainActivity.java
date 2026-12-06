
package com.mrx.meloloadsblock;

import android.app.Activity;
import android.content.Intent;
import android.net.VpnService;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.animation.ObjectAnimator;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView status;
    private Button toggle;
    private boolean running = false;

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

        TextView title = new TextView(this);
        title.setText("MELOLO BLOCK");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("Pemblokir iklan khusus Melolo");
        subtitle.setTextColor(Color.rgb(145, 145, 145));
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams sp = matchWrap();
        sp.topMargin = dp(8);
        root.addView(subtitle, sp);

        View gap = new View(this);
        root.addView(gap, new LinearLayout.LayoutParams(1, dp(65)));

        TextView shield = new TextView(this);
        shield.setText("⬡");
        shield.setTextColor(GREEN);
        shield.setTextSize(58);
        shield.setGravity(Gravity.CENTER);
        root.addView(shield, matchWrap());

        status = new TextView(this);
        status.setText("PERLINDUNGAN MATI");
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);
        status.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        status.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams stp = matchWrap();
        stp.topMargin = dp(18);
        root.addView(status, stp);

        TextView detail = new TextView(this);
        detail.setText("DNS filter untuk com.worldance.drama");
        detail.setTextColor(Color.rgb(130, 130, 130));
        detail.setTextSize(12);
        detail.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams dtp = matchWrap();
        dtp.topMargin = dp(8);
        root.addView(detail, dtp);

        // TOMBOL BULAT

        toggle = new Button(this);
        toggle.setText("AKTIFKAN");
        toggle.setTextColor(Color.WHITE);
        toggle.setTextSize(17);
        toggle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        toggle.setAllCaps(false);
        toggle.setPadding(0, 0, 0, 0);

        toggle.setBackground(createButtonBackground(RED));
        toggle.setElevation(dp(8));

        LinearLayout.LayoutParams bp =
                new LinearLayout.LayoutParams(dp(170), dp(170));

        bp.topMargin = dp(44);
        bp.gravity = Gravity.CENTER;

        root.addView(toggle, bp);

        toggle.setOnClickListener(v -> {

            ObjectAnimator scaleX =
                    ObjectAnimator.ofFloat(toggle, "scaleX", 1f, 0.92f, 1f);

            ObjectAnimator scaleY =
                    ObjectAnimator.ofFloat(toggle, "scaleY", 1f, 0.92f, 1f);

            scaleX.setDuration(220);
            scaleY.setDuration(220);

            scaleX.start();
            scaleY.start();

            onToggle();
        });

        TextView footer = new TextView(this);
        footer.setText("TANPA ROOT  •  TANPA LOG  •  TANPA FLOATING");
        footer.setTextColor(Color.rgb(90, 90, 90));
        footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams fp = matchWrap();
        fp.topMargin = dp(30);
        root.addView(footer, fp);

        setContentView(root);
    }

    private GradientDrawable createButtonBackground(int color) {

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.rgb(25, 25, 25));
        circle.setStroke(dp(3), color);

        return circle;
    }

    private void onToggle() {

        if (running) {

            startService(
                    new Intent(this, AdBlockVpnService.class)
                            .setAction(AdBlockVpnService.ACTION_STOP)
            );

            setRunning(false);
            return;
        }

        Intent prepare = VpnService.prepare(this);

        if (prepare != null) {
            startActivityForResult(prepare, 100);
        } else {
            startVpn();
        }
    }

    private void startVpn() {

        Intent intent = new Intent(this, AdBlockVpnService.class)
                .setAction(AdBlockVpnService.ACTION_START);

        if (android.os.Build.VERSION.SDK_INT >= 26) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }

        setRunning(true);
    }

    @Override
    protected void onActivityResult(
            int request, int result, Intent data) {

        super.onActivityResult(request, result, data);

        if (request == 100 && result == RESULT_OK) {
            startVpn();
        }
    }

    private void setRunning(boolean value) {

        running = value;

        int color = value ? GREEN : RED;

        status.setText(value
                ? "PERLINDUNGAN AKTIF"
                : "PERLINDUNGAN MATI");

        status.setTextColor(value ? GREEN : Color.WHITE);

        toggle.setText(value ? "MATIKAN" : "AKTIFKAN");

        toggle.setBackground(createButtonBackground(color));

        toggle.setElevation(value ? dp(22) : dp(8));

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

    private LinearLayout.LayoutParams matchWrap() {

        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private int dp(int v) {

        return (int) (
                v * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
