package com.example.bulsu_student_handbook;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class AdministratorsActivity extends AppCompatActivity {

    private LinearLayout accordion1Header, accordion1Content;
    private LinearLayout accordion2Header, accordion2Content;
    private LinearLayout accordion3Header, accordion3Content;
    private LinearLayout accordion4Header, accordion4Content;
    private ImageView accordion1Arrow, accordion2Arrow, accordion3Arrow, accordion4Arrow;
    private boolean[] isExpanded = {false, false, false, false};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_administrators);

        // Initialize accordion 1
        accordion1Header = findViewById(R.id.accordion1Header);
        accordion1Content = findViewById(R.id.accordion1Content);
        accordion1Arrow = findViewById(R.id.accordion1Arrow);

        // Initialize accordion 2
        accordion2Header = findViewById(R.id.accordion2Header);
        accordion2Content = findViewById(R.id.accordion2Content);
        accordion2Arrow = findViewById(R.id.accordion2Arrow);

        // Initialize accordion 3
        accordion3Header = findViewById(R.id.accordion3Header);
        accordion3Content = findViewById(R.id.accordion3Content);
        accordion3Arrow = findViewById(R.id.accordion3Arrow);

        // Initialize accordion 4
        accordion4Header = findViewById(R.id.accordion4Header);
        accordion4Content = findViewById(R.id.accordion4Content);
        accordion4Arrow = findViewById(R.id.accordion4Arrow);

        // Set click listeners
        accordion1Header.setOnClickListener(v -> toggleAccordion(0));
        accordion2Header.setOnClickListener(v -> toggleAccordion(1));
        accordion3Header.setOnClickListener(v -> toggleAccordion(2));
        accordion4Header.setOnClickListener(v -> toggleAccordion(3));
    }

    private void toggleAccordion(int index) {
        LinearLayout content;
        ImageView arrow;
        
        switch (index) {
            case 0:
                content = accordion1Content;
                arrow = accordion1Arrow;
                break;
            case 1:
                content = accordion2Content;
                arrow = accordion2Arrow;
                break;
            case 2:
                content = accordion3Content;
                arrow = accordion3Arrow;
                break;
            case 3:
                content = accordion4Content;
                arrow = accordion4Arrow;
                break;
            default:
                return;
        }

        boolean willExpand = !isExpanded[index];
        
        // If opening this accordion, close all others
        if (willExpand) {
            closeAllAccordionsExcept(index);
        }
        
        isExpanded[index] = willExpand;

        // Toggle visibility
        if (willExpand) {
            content.setVisibility(View.VISIBLE);
            // Rotate arrow from right (-90) to down (0 degrees)
            ObjectAnimator rotation = ObjectAnimator.ofFloat(arrow, "rotation", -90f, 0f);
            rotation.setDuration(300);
            rotation.setInterpolator(new DecelerateInterpolator());
            rotation.start();
        } else {
            content.setVisibility(View.GONE);
            // Rotate arrow back from down (0) to right (-90 degrees)
            ObjectAnimator rotation = ObjectAnimator.ofFloat(arrow, "rotation", 0f, -90f);
            rotation.setDuration(300);
            rotation.setInterpolator(new DecelerateInterpolator());
            rotation.start();
        }
    }
    
    private void closeAllAccordionsExcept(int exceptIndex) {
        for (int i = 0; i < 4; i++) {
            if (i != exceptIndex && isExpanded[i]) {
                closeAccordion(i);
            }
        }
    }
    
    private void closeAccordion(int index) {
        LinearLayout content;
        ImageView arrow;
        
        switch (index) {
            case 0:
                content = accordion1Content;
                arrow = accordion1Arrow;
                break;
            case 1:
                content = accordion2Content;
                arrow = accordion2Arrow;
                break;
            case 2:
                content = accordion3Content;
                arrow = accordion3Arrow;
                break;
            case 3:
                content = accordion4Content;
                arrow = accordion4Arrow;
                break;
            default:
                return;
        }
        
        isExpanded[index] = false;
        content.setVisibility(View.GONE);
        ObjectAnimator rotation = ObjectAnimator.ofFloat(arrow, "rotation", 0f, -90f);
        rotation.setDuration(300);
        rotation.setInterpolator(new DecelerateInterpolator());
        rotation.start();
    }
}
