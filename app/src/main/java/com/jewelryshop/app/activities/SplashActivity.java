package com.jewelryshop.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.jewelryshop.app.R;
import com.jewelryshop.app.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView ivIcon = findViewById(R.id.ivSplashIcon);
        TextView tvTitle = findViewById(R.id.tvSplashTitle);
        TextView tvSubtitle = findViewById(R.id.tvSplashSubtitle);

        // Fade in animation
        AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(1000);
        fadeIn.setFillAfter(true);

        AlphaAnimation fadeInDelay = new AlphaAnimation(0f, 1f);
        fadeInDelay.setDuration(800);
        fadeInDelay.setStartOffset(400);
        fadeInDelay.setFillAfter(true);

        AlphaAnimation fadeInDelay2 = new AlphaAnimation(0f, 1f);
        fadeInDelay2.setDuration(800);
        fadeInDelay2.setStartOffset(700);
        fadeInDelay2.setFillAfter(true);

        ivIcon.startAnimation(fadeIn);
        tvTitle.startAnimation(fadeInDelay);
        tvSubtitle.startAnimation(fadeInDelay2);

        new Handler().postDelayed(() -> {
            SessionManager session = new SessionManager(SplashActivity.this);
            Intent intent;
            if (session.isLoggedIn()) {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        }, 2500);
    }
}
