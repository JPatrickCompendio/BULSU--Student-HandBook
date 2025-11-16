package com.example.bulsu_student_handbook;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DISPLAY_LENGTH = 4000; // 4 seconds to show animations

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logoImageView = findViewById(R.id.logoImageView);
        View darkOverlay = findViewById(R.id.darkOverlay);
        View contentLayout = findViewById(R.id.contentLayout);

        // Start animations
        startLogoAnimations(logoImageView, darkOverlay, contentLayout);

        // Delay navigation to main activity
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Navigate to HomePage
                Intent intent = new Intent(SplashActivity.this, HomePage.class);
                startActivity(intent);
                finish();
            }
        }, SPLASH_DISPLAY_LENGTH);
    }

    private void startLogoAnimations(ImageView logoImageView, View darkOverlay, View contentLayout) {
        
        // 1. Fade in dark overlay
        ObjectAnimator overlayFadeIn = ObjectAnimator.ofFloat(darkOverlay, "alpha", 0f, 1f);
        overlayFadeIn.setDuration(800);
        overlayFadeIn.start();

        // 2. Fade in and scale up content layout
        contentLayout.setAlpha(0f);
        contentLayout.setScaleX(0.8f);
        contentLayout.setScaleY(0.8f);
        
        ObjectAnimator contentFadeIn = ObjectAnimator.ofFloat(contentLayout, "alpha", 0f, 1f);
        ObjectAnimator contentScaleX = ObjectAnimator.ofFloat(contentLayout, "scaleX", 0.8f, 1f);
        ObjectAnimator contentScaleY = ObjectAnimator.ofFloat(contentLayout, "scaleY", 0.8f, 1f);
        
        AnimatorSet contentAnimSet = new AnimatorSet();
        contentAnimSet.playTogether(contentFadeIn, contentScaleX, contentScaleY);
        contentAnimSet.setDuration(1000);
        contentAnimSet.setInterpolator(new AccelerateDecelerateInterpolator());
        contentAnimSet.start();

        // 3. Cool Logo Animation Sequence
        logoImageView.setCameraDistance(8000 * getResources().getDisplayMetrics().density);
        
        // Start logo very small, rotated, and transparent
        logoImageView.setScaleX(0.2f);
        logoImageView.setScaleY(0.2f);
        logoImageView.setRotationY(-180f);
        logoImageView.setRotationX(-90f);
        logoImageView.setAlpha(0f);
        logoImageView.setTranslationY(-100f);
        
        // Animation Sequence Part 1: Dramatic entrance - Scale up, fade in, move down
        ObjectAnimator logoFadeIn = ObjectAnimator.ofFloat(logoImageView, "alpha", 0f, 1f);
        logoFadeIn.setDuration(600);
        
        ObjectAnimator logoScaleX1 = ObjectAnimator.ofFloat(logoImageView, "scaleX", 0.2f, 1.3f);
        ObjectAnimator logoScaleY1 = ObjectAnimator.ofFloat(logoImageView, "scaleY", 0.2f, 1.3f);
        logoScaleX1.setDuration(800);
        logoScaleY1.setDuration(800);
        
        ObjectAnimator logoTranslateY = ObjectAnimator.ofFloat(logoImageView, "translationY", -100f, 0f);
        logoTranslateY.setDuration(800);
        
        // Rotate Y from -180 to 0 (3D flip to front)
        ObjectAnimator logoRotateY = ObjectAnimator.ofFloat(logoImageView, "rotationY", -180f, 0f);
        logoRotateY.setDuration(1000);
        
        // Rotate X from -90 to 0 (flip to face front)
        ObjectAnimator logoRotateX = ObjectAnimator.ofFloat(logoImageView, "rotationX", -90f, 0f);
        logoRotateX.setDuration(1000);
        
        // Part 1: Entrance animation
        AnimatorSet entranceAnimSet = new AnimatorSet();
        entranceAnimSet.playTogether(logoFadeIn, logoScaleX1, logoScaleY1, logoTranslateY, logoRotateY, logoRotateX);
        entranceAnimSet.setInterpolator(new AccelerateDecelerateInterpolator());
        
        // Part 2: Bounce back effect (overshoot then settle)
        ObjectAnimator logoScaleX2 = ObjectAnimator.ofFloat(logoImageView, "scaleX", 1.3f, 0.95f, 1f);
        ObjectAnimator logoScaleY2 = ObjectAnimator.ofFloat(logoImageView, "scaleY", 1.3f, 0.95f, 1f);
        logoScaleX2.setDuration(400);
        logoScaleY2.setDuration(400);
        
        AnimatorSet bounceAnimSet = new AnimatorSet();
        bounceAnimSet.playTogether(logoScaleX2, logoScaleY2);
        bounceAnimSet.setInterpolator(new AccelerateDecelerateInterpolator());
        
        // Part 3: Final subtle pulse (zoom in slightly then back)
        ObjectAnimator logoScaleX3 = ObjectAnimator.ofFloat(logoImageView, "scaleX", 1f, 1.08f, 1f);
        ObjectAnimator logoScaleY3 = ObjectAnimator.ofFloat(logoImageView, "scaleY", 1f, 1.08f, 1f);
        logoScaleX3.setDuration(500);
        logoScaleY3.setDuration(500);
        
        AnimatorSet pulseAnimSet = new AnimatorSet();
        pulseAnimSet.playTogether(logoScaleX3, logoScaleY3);
        pulseAnimSet.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseAnimSet.setStartDelay(300);
        
        // Play all animations in sequence
        AnimatorSet logoAnimSet = new AnimatorSet();
        logoAnimSet.playSequentially(entranceAnimSet, bounceAnimSet, pulseAnimSet);
        logoAnimSet.start();
    }
}

