package com.example.bulsu_student_handbook;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

public class HomePage extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageButton menuButton;
    private EditText searchEditText;
    
    // Header views
    private FrameLayout headerContainer;
    private ConstraintLayout headerLayout;
    private ImageView headerBackgroundImage;
    private TextView greetingTextView;
    private TextView studentTextView;
    private TextView topicTitleTextView;
    private ImageView logoEmblem;
    private View headerDarkOverlay;
    
    // Content containers
    private ConstraintLayout cardsLayout;
    private View topicContentContainer;
    private TextView topicContentText;
    
    // Track if topic view is active
    private boolean isTopicViewActive = false;
    
    // Original header dimensions
    private int originalHeaderHeight = 253; // dp converted to pixels
    private int topicHeaderHeight = 200; // dp converted to pixels
    
    // Card views
    private CardView card1, card2, card3, card4, card5, card6, card7, card8, card9b, card10;
    private CardView card11, card12, card13, card14, card15, card16;
    
    // Original header state
    private Drawable originalHeaderBackground;
    
    // Card topic names for search filtering
    private String[] cardTopics = {
        "History of Bulacan State University",
        "Administrators,Faculty and Non - teaching Staff",
        "General Provisions",
        "Academic Regulations",
        "Student Conduct and Discipline",
        "Student Affairs and Services",
        "Institutional Services",
        "Bulsu Hymn and March",
        "Course Curriculum",
        "Program Offerings",
        "Local Administrative Council",
        "Student Organization",
        "Directory of Bulsu - Bustos Campus",
        "Downloadable Forms",
        "Local Student Council",
        "Students Affair - External Campus"
    };
    
    // Card image drawable resources
    private int[] cardImageResources = {
        R.drawable.historyofbulacanstateuniversity,
        R.drawable.administratorfacultyandnonteachingstaff,
        R.drawable.generalprovision,
        R.drawable.academicregulation,
        R.drawable.studentconductanddicipline,
        R.drawable.studentaffairandservices,
        R.drawable.institutionalservice,
        R.drawable.bulsuhymnandmarch,
        R.drawable.coursecuriculum,
        R.drawable.programoffering,
        R.drawable.localadministrative,
        R.drawable.studentorganization,
        R.drawable.directoryofbulsu,
        R.drawable.downloadableforms,
        R.drawable.localstudentcouncil,
        R.drawable.studentaffairsexternalcampus
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize DrawerLayout and Menu Button
        drawerLayout = findViewById(R.id.drawerLayout);
        menuButton = findViewById(R.id.menuButton);
        searchEditText = findViewById(R.id.searchEditText);

        // Initialize header views
        headerContainer = findViewById(R.id.headerContainer);
        headerLayout = findViewById(R.id.headerLayout);
        headerBackgroundImage = findViewById(R.id.headerBackgroundImage);
        greetingTextView = findViewById(R.id.greetingTextView);
        studentTextView = findViewById(R.id.studentTextView);
        topicTitleTextView = findViewById(R.id.topicTitleTextView);
        logoEmblem = findViewById(R.id.logoEmblem);
        headerDarkOverlay = findViewById(R.id.headerDarkOverlay);
        
        // Store original header background
        originalHeaderBackground = headerBackgroundImage.getDrawable();
        
        // Convert dp to pixels for header heights
        float density = getResources().getDisplayMetrics().density;
        originalHeaderHeight = (int) (253 * density);
        topicHeaderHeight = (int) (200 * density);
        
        // Initialize content containers
        cardsLayout = findViewById(R.id.cardsLayout);
        topicContentContainer = findViewById(R.id.topicContentContainer);
        topicContentText = findViewById(R.id.topicContentText);

        // Initialize all cards
        card1 = findViewById(R.id.card1);
        card2 = findViewById(R.id.card2);
        card3 = findViewById(R.id.card3);
        card4 = findViewById(R.id.card4);
        card5 = findViewById(R.id.card5);
        card6 = findViewById(R.id.card6);
        card7 = findViewById(R.id.card7);
        card8 = findViewById(R.id.card8);
        card9b = findViewById(R.id.card9b);
        card10 = findViewById(R.id.card10);
        card11 = findViewById(R.id.card11);
        card12 = findViewById(R.id.card12);
        card13 = findViewById(R.id.card13);
        card14 = findViewById(R.id.card14);
        card15 = findViewById(R.id.card15);
        card16 = findViewById(R.id.card16);

        // Set click listener for menu button to open drawer
        menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (drawerLayout.isDrawerOpen(findViewById(R.id.navDrawer))) {
                    drawerLayout.closeDrawer(findViewById(R.id.navDrawer));
                } else {
                    drawerLayout.openDrawer(findViewById(R.id.navDrawer));
                }
            }
        });

        // Set up card click listeners
        setupCardClickListeners();

        // Set up search functionality
        setupSearchFilter();

        // Set up bottom navigation bar
        setupBottomNavigation();

        // Set up schedule container with animations
        setupScheduleContainer();
        
        // Handle system back button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isTopicViewActive) {
                    // If topic view is active, restore home view instead of closing app
                    restoreHomeView();
                } else {
                    // If on home view, close the app
                    finish();
                }
            }
        });
    }

    private void setupCardClickListeners() {
        card1.setOnClickListener(v -> showTopicContent(0));
        card2.setOnClickListener(v -> {
            // Navigate to AdministratorsActivity
            Intent intent = new Intent(HomePage.this, AdministratorsActivity.class);
            startActivity(intent);
        });
        card3.setOnClickListener(v -> showTopicContent(2));
        card4.setOnClickListener(v -> showTopicContent(3));
        card5.setOnClickListener(v -> showTopicContent(4));
        card6.setOnClickListener(v -> showTopicContent(5));
        card7.setOnClickListener(v -> showTopicContent(6));
        card8.setOnClickListener(v -> showTopicContent(7));
        card9b.setOnClickListener(v -> showTopicContent(8));
        card10.setOnClickListener(v -> showTopicContent(9));
        card11.setOnClickListener(v -> showTopicContent(10));
        card12.setOnClickListener(v -> showTopicContent(11));
        card13.setOnClickListener(v -> showTopicContent(12));
        card14.setOnClickListener(v -> showTopicContent(13));
        card15.setOnClickListener(v -> showTopicContent(14));
        card16.setOnClickListener(v -> showTopicContent(15));
    }
    
    private void showTopicContent(int cardIndex) {
        if (cardIndex < 0 || cardIndex >= cardTopics.length || cardIndex >= cardImageResources.length) {
            return;
        }
        
        String topicTitle = cardTopics[cardIndex];
        int imageResource = cardImageResources[cardIndex];
        
        // Mark topic view as active
        isTopicViewActive = true;
        
        // Update header
        // Hide greeting, student text, and logo
        greetingTextView.setVisibility(View.GONE);
        studentTextView.setVisibility(View.GONE);
        logoEmblem.setVisibility(View.GONE);
        
        // Show topic title
        topicTitleTextView.setText(topicTitle);
        topicTitleTextView.setVisibility(View.VISIBLE);
        
        // Reduce header height for topic view
        android.view.ViewGroup.LayoutParams headerParams = headerContainer.getLayoutParams();
        headerParams.height = topicHeaderHeight;
        headerContainer.setLayoutParams(headerParams);
        
        // Change header background to card image and show dark overlay
        headerBackgroundImage.setImageResource(imageResource);
        headerDarkOverlay.setVisibility(View.VISIBLE);
        
        // Hide cards layout and schedule container
        cardsLayout.setVisibility(View.GONE);
        findViewById(R.id.scheduleContainer).setVisibility(View.GONE);
        
        // Show topic content container
        topicContentContainer.setVisibility(View.VISIBLE);
        
        // Set content based on topic
        if (cardIndex == 0) {
            // History of Bulacan State University
            topicContentText.setText(getString(R.string.history_content));
        } else {
            topicContentText.setText("Content for " + topicTitle + " will be displayed here.");
        }
    }
    
    private void restoreHomeView() {
        // Mark topic view as inactive
        isTopicViewActive = false;
        
        // Restore header
        greetingTextView.setVisibility(View.VISIBLE);
        studentTextView.setVisibility(View.VISIBLE);
        logoEmblem.setVisibility(View.VISIBLE);
        topicTitleTextView.setVisibility(View.GONE);
        headerDarkOverlay.setVisibility(View.GONE);
        
        // Restore original header height
        android.view.ViewGroup.LayoutParams headerParams = headerContainer.getLayoutParams();
        headerParams.height = originalHeaderHeight;
        headerContainer.setLayoutParams(headerParams);
        
        // Restore original header background
        headerBackgroundImage.setImageDrawable(originalHeaderBackground);
        
        // Hide topic content container
        topicContentContainer.setVisibility(View.GONE);
        
        // Show cards layout and schedule container
        cardsLayout.setVisibility(View.VISIBLE);
        findViewById(R.id.scheduleContainer).setVisibility(View.VISIBLE);
    }

    private void setupSearchFilter() {
        CardView[] cards = {card1, card2, card3, card4, card5, card6, card7, card8, card9b, card10,
                           card11, card12, card13, card14, card15, card16};

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String searchText = s.toString().toLowerCase().trim();
                filterCards(cards, searchText);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterCards(CardView[] cards, String searchText) {
        if (searchText.isEmpty()) {
            // Show all cards
            for (CardView card : cards) {
                card.setVisibility(View.VISIBLE);
            }
        } else {
            // Filter cards based on search text
            for (int i = 0; i < cards.length; i++) {
                String topic = cardTopics[i].toLowerCase();
                if (topic.contains(searchText)) {
                    cards[i].setVisibility(View.VISIBLE);
                } else {
                    cards[i].setVisibility(View.GONE);
                }
            }
        }
    }

    private void setupBottomNavigation() {
        View navHome = findViewById(R.id.navHome);
        View navBookmark = findViewById(R.id.navBookmark);
        View navMap = findViewById(R.id.navMap);
        View navSettings = findViewById(R.id.navSettings);

        navHome.setOnClickListener(v -> {
            // Already on HomePage, no action needed
        });

        navBookmark.setOnClickListener(v -> {
            startActivity(new Intent(this, BookmarkActivity.class));
        });

        navMap.setOnClickListener(v -> {
            startActivity(new Intent(this, CampusMapActivity.class));
        });

        navSettings.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });
    }

    private void setupScheduleContainer() {
        View animatedCircle1 = findViewById(R.id.animatedCircle1);
        View animatedCircle2 = findViewById(R.id.animatedCircle2);
        MaterialButton createScheduleButton = findViewById(R.id.createScheduleButton);
        MaterialButton viewScheduleButton = findViewById(R.id.viewScheduleButton);

        // Animate floating circle 1 - vertical movement
        ObjectAnimator circle1Animator = ObjectAnimator.ofFloat(animatedCircle1, "translationY", 0f, -30f, 0f);
        circle1Animator.setDuration(3000);
        circle1Animator.setRepeatCount(ValueAnimator.INFINITE);
        circle1Animator.setRepeatMode(ValueAnimator.REVERSE);
        circle1Animator.setInterpolator(new AccelerateDecelerateInterpolator());
        circle1Animator.start();

        // Animate floating circle 1 - horizontal movement
        ObjectAnimator circle1XAnimator = ObjectAnimator.ofFloat(animatedCircle1, "translationX", 0f, 15f, 0f);
        circle1XAnimator.setDuration(2500);
        circle1XAnimator.setRepeatCount(ValueAnimator.INFINITE);
        circle1XAnimator.setRepeatMode(ValueAnimator.REVERSE);
        circle1XAnimator.setInterpolator(new LinearInterpolator());
        circle1XAnimator.start();

        // Animate floating circle 2 - vertical movement (opposite direction)
        ObjectAnimator circle2Animator = ObjectAnimator.ofFloat(animatedCircle2, "translationY", 0f, 25f, 0f);
        circle2Animator.setDuration(3500);
        circle2Animator.setRepeatCount(ValueAnimator.INFINITE);
        circle2Animator.setRepeatMode(ValueAnimator.REVERSE);
        circle2Animator.setInterpolator(new AccelerateDecelerateInterpolator());
        circle2Animator.start();

        // Animate floating circle 2 - horizontal movement
        ObjectAnimator circle2XAnimator = ObjectAnimator.ofFloat(animatedCircle2, "translationX", 0f, -20f, 0f);
        circle2XAnimator.setDuration(2800);
        circle2XAnimator.setRepeatCount(ValueAnimator.INFINITE);
        circle2XAnimator.setRepeatMode(ValueAnimator.REVERSE);
        circle2XAnimator.setInterpolator(new LinearInterpolator());
        circle2XAnimator.start();

        // Animate button scale on click for Create Schedule button
        createScheduleButton.setOnClickListener(v -> {
            // Scale animation for button press
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(v, "scaleX", 1f, 0.95f, 1f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(v, "scaleY", 1f, 0.95f, 1f);
            scaleX.setDuration(200);
            scaleY.setDuration(200);
            scaleX.start();
            scaleY.start();

            // Navigate to schedule creation activity
            Intent intent = new Intent(HomePage.this, CreateScheduleActivity.class);
            startActivity(intent);
        });

        // Set click listener for View Schedule button
        viewScheduleButton.setOnClickListener(v -> {
            // Scale animation for button press
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(v, "scaleX", 1f, 0.95f, 1f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(v, "scaleY", 1f, 0.95f, 1f);
            scaleX.setDuration(200);
            scaleY.setDuration(200);
            scaleX.start();
            scaleY.start();

            // Navigate to view schedule activity
            Intent intent = new Intent(HomePage.this, ViewScheduleActivity.class);
            startActivity(intent);
        });
    }
}