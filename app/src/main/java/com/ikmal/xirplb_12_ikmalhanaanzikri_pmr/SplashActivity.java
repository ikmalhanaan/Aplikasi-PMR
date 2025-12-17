package com.ikmal.xirplb_12_ikmalhanaanzikri_pmr;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView circleView = findViewById(R.id.circleView);
        ImageView logoView = findViewById(R.id.logoView);

        // Pastikan logo awalnya tidak terlihat
        logoView.setAlpha(0f);

        // Animasi lingkaran membesar
        ScaleAnimation expandAnim = new ScaleAnimation(
                1f, 30f, // Dari ukuran awal ke 30x lebih besar
                1f, 30f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        );
        expandAnim.setDuration(1500); // Durasi 1.5 detik
        expandAnim.setInterpolator(new AccelerateInterpolator());
        expandAnim.setFillAfter(true);

        circleView.startAnimation(expandAnim);

        // Efek fade-in pada logo setelah lingkaran membesar
        new Handler().postDelayed(() -> {
            Animation fadeIn = AnimationUtils.loadAnimation(SplashActivity.this, R.anim.fade_in);
            logoView.setAlpha(1f); // Pastikan logo terlihat sebelum animasi
            logoView.startAnimation(fadeIn);
        }, 1500); // Jalankan setelah lingkaran selesai membesar

        // Pindah ke MainActivity setelah splash screen selesai
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, HomeActivity.class));
            finish();
        }, 3000);
    }
}
