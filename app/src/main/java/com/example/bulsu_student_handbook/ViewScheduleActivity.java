package com.example.bulsu_student_handbook;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class ViewScheduleActivity extends AppCompatActivity {
    
    // Helper class to represent a time slot with start and end time
    private static class TimeSlot {
        String startTime;
        String endTime;
        
        TimeSlot(String startTime, String endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }
        
        int getStartMinutes() {
            return timeToMinutes(startTime);
        }
        
        int getEndMinutes() {
            return timeToMinutes(endTime);
        }
        
        private int timeToMinutes(String time) {
            try {
                String[] parts = time.split(":");
                return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
            } catch (Exception e) {
                return 0;
            }
        }
    }

    private LinearLayout timetableContainer;
    private LinearLayout timeColumn;
    private FrameLayout dayColumnMonday;
    private FrameLayout dayColumnTuesday;
    private FrameLayout dayColumnWednesday;
    private FrameLayout dayColumnThursday;
    private FrameLayout dayColumnFriday;
    private FrameLayout dayColumnSaturday;
    private LinearLayout scheduleListContainer;
    private TextView emptyScheduleText;
    private MaterialButton addScheduleButton;
    private ScheduleManager scheduleManager;
    private List<String> timeSlots; // Deprecated - using dynamicTimeSlots instead
    private List<ScheduleItem> allSchedules;
    
    // Day-to-FrameLayout mapping
    private HashMap<String, FrameLayout> dayFrameMap;
    
    // Time slot constants - base intervals
    private static final int DEFAULT_START_HOUR = 7;
    private static final int DEFAULT_END_HOUR = 18;
    private static final int DEFAULT_SLOT_MINUTES = 30; // Default 30-minute intervals
    
    // Slot height in dp (will be converted to pixels)
    private static final int SLOT_HEIGHT_DP = 25; // 40dp per slot (reduced from 60dp)
    
    // Dynamic time boundaries based on schedules
    private int actualStartHour = DEFAULT_START_HOUR;
    private int actualEndHour = DEFAULT_END_HOUR;
    private List<TimeSlot> dynamicTimeSlots; // Time slots with ranges

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_view_schedule);
            
            // Apply window insets if main view exists
            View mainView = findViewById(R.id.main);
            if (mainView == null) {
                // Try to get root view
                View rootView = getWindow().getDecorView().getRootView();
                ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
            } else {
                ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
            }

            scheduleManager = new ScheduleManager(this);
            timetableContainer = findViewById(R.id.timetableContainer);
            timeColumn = findViewById(R.id.timeColumn);
            dayColumnMonday = findViewById(R.id.dayColumnMonday);
            dayColumnTuesday = findViewById(R.id.dayColumnTuesday);
            dayColumnWednesday = findViewById(R.id.dayColumnWednesday);
            dayColumnThursday = findViewById(R.id.dayColumnThursday);
            dayColumnFriday = findViewById(R.id.dayColumnFriday);
            dayColumnSaturday = findViewById(R.id.dayColumnSaturday);
            scheduleListContainer = findViewById(R.id.scheduleListContainer);
            emptyScheduleText = findViewById(R.id.emptyScheduleText);
            addScheduleButton = findViewById(R.id.addScheduleButton);
            
            if (timetableContainer == null || timeColumn == null || emptyScheduleText == null || addScheduleButton == null) {
                Toast.makeText(this, "Error: Required views not found in layout", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // Initialize day-to-FrameLayout mapping
            initializeDayFrameMap();

            // Setup add schedule button
            if (addScheduleButton != null) {
                addScheduleButton.setOnClickListener(v -> {
                    Intent intent = new Intent(ViewScheduleActivity.this, CreateScheduleActivity.class);
                    startActivity(intent);
                });
            }

            // Setup bottom navigation
            setupBottomNavigation();

            // Load and display schedule
            loadSchedule();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading schedule: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload schedule when returning to this activity
        loadSchedule();
    }

    private void initializeDayFrameMap() {
        dayFrameMap = new HashMap<>();
        dayFrameMap.put("Monday", dayColumnMonday);
        dayFrameMap.put("Tuesday", dayColumnTuesday);
        dayFrameMap.put("Wednesday", dayColumnWednesday);
        dayFrameMap.put("Thursday", dayColumnThursday);
        dayFrameMap.put("Friday", dayColumnFriday);
        dayFrameMap.put("Saturday", dayColumnSaturday);
    }
    
    /**
     * Initialize time slots dynamically based on schedules
     * Creates slots that adapt to the actual schedule times
     */
    private void initializeDynamicTimeSlots(List<ScheduleItem> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            // Default slots if no schedules
            createDefaultTimeSlots();
            return;
        }
        
        // Collect all unique time boundaries from schedules
        Set<Integer> timeBoundaries = new TreeSet<>();
        
        // Add default boundaries (7:00 AM to 6:00 PM every hour)
        for (int hour = DEFAULT_START_HOUR; hour <= DEFAULT_END_HOUR; hour++) {
            timeBoundaries.add(hour * 60); // Add hour boundaries
        }
        
        // Add schedule boundaries
        for (ScheduleItem item : schedules) {
            if (item == null) continue;
            
            String startTime = normalizeTime(item.getStartTime());
            String endTime = normalizeTime(item.getEndTime());
            
            if (startTime != null && !startTime.isEmpty()) {
                int startMinutes = timeStringToMinutes(startTime);
                if (startMinutes >= 0) {
                    timeBoundaries.add(startMinutes);
                }
            }
            
            if (endTime != null && !endTime.isEmpty()) {
                int endMinutes = timeStringToMinutes(endTime);
                if (endMinutes >= 0) {
                    timeBoundaries.add(endMinutes);
                }
            }
        }
        
        // Convert to TimeSlot list
        dynamicTimeSlots = new ArrayList<>();
        List<Integer> sortedBoundaries = new ArrayList<>(timeBoundaries);
        
        // Find actual start and end hours for grid
        if (!sortedBoundaries.isEmpty()) {
            actualStartHour = sortedBoundaries.get(0) / 60;
            actualEndHour = sortedBoundaries.get(sortedBoundaries.size() - 1) / 60;
            
            // Ensure minimum range (at least 7 AM to 6 PM)
            if (actualStartHour > DEFAULT_START_HOUR) {
                actualStartHour = DEFAULT_START_HOUR;
            }
            if (actualEndHour < DEFAULT_END_HOUR) {
                actualEndHour = DEFAULT_END_HOUR;
            }
        }
        
        // Create slots between boundaries
        for (int i = 0; i < sortedBoundaries.size() - 1; i++) {
            int startMinutes = sortedBoundaries.get(i);
            int endMinutes = sortedBoundaries.get(i + 1);
            
            String startTime = minutesToTimeString(startMinutes);
            String endTime = minutesToTimeString(endMinutes);
            
            dynamicTimeSlots.add(new TimeSlot(startTime, endTime));
        }
        
        // Also maintain old timeSlots list for backward compatibility
        timeSlots = new ArrayList<>();
        for (TimeSlot slot : dynamicTimeSlots) {
            timeSlots.add(slot.startTime);
        }
        // Add final end time
        if (!sortedBoundaries.isEmpty()) {
            int lastEnd = sortedBoundaries.get(sortedBoundaries.size() - 1);
            timeSlots.add(minutesToTimeString(lastEnd));
        }
    }
    
    /**
     * Create default time slots (hourly from 7 AM to 6 PM)
     */
    private void createDefaultTimeSlots() {
        dynamicTimeSlots = new ArrayList<>();
        timeSlots = new ArrayList<>();
        
        for (int hour = DEFAULT_START_HOUR; hour < DEFAULT_END_HOUR; hour++) {
            String startTime = String.format("%02d:00", hour);
            String endTime = String.format("%02d:00", hour + 1);
            dynamicTimeSlots.add(new TimeSlot(startTime, endTime));
            timeSlots.add(startTime);
        }
        
        // Add final slot
        String finalStart = String.format("%02d:00", DEFAULT_END_HOUR);
        timeSlots.add(finalStart);
        
        actualStartHour = DEFAULT_START_HOUR;
        actualEndHour = DEFAULT_END_HOUR;
    }
    
    /**
     * Convert time string to minutes from midnight
     */
    private int timeStringToMinutes(String time) {
        try {
            String[] parts = normalizeTime(time).split(":");
            if (parts.length == 2) {
                int hour = Integer.parseInt(parts[0].trim());
                int minute = Integer.parseInt(parts[1].trim());
                return hour * 60 + minute;
            }
        } catch (Exception e) {
            // Ignore
        }
        return -1;
    }
    
    /**
     * Convert minutes from midnight to time string
     */
    private String minutesToTimeString(int minutes) {
        int hour = minutes / 60;
        int minute = minutes % 60;
        return String.format("%02d:%02d", hour, minute);
    }

    private void loadSchedule() {
        try {
            if (scheduleManager == null) {
                scheduleManager = new ScheduleManager(this);
            }
            
            allSchedules = scheduleManager.getSchedules();
            
            if (allSchedules == null || allSchedules.isEmpty()) {
                if (emptyScheduleText != null) {
                    emptyScheduleText.setVisibility(View.VISIBLE);
                }
                if (timetableContainer != null) {
                    timetableContainer.setVisibility(View.GONE);
                }
                if (scheduleListContainer != null) {
                    scheduleListContainer.setVisibility(View.GONE);
                }
                return;
            }

            if (emptyScheduleText != null) {
                emptyScheduleText.setVisibility(View.GONE);
            }
            if (timetableContainer != null) {
                timetableContainer.setVisibility(View.VISIBLE);
            }
            
            // Load schedule list
            loadScheduleList();

            // Initialize dynamic time slots based on schedules
            initializeDynamicTimeSlots(allSchedules);

            // Clear existing views
            if (timeColumn != null) {
                timeColumn.removeAllViews();
            }
            if (dayColumnMonday != null) dayColumnMonday.removeAllViews();
            if (dayColumnTuesday != null) dayColumnTuesday.removeAllViews();
            if (dayColumnWednesday != null) dayColumnWednesday.removeAllViews();
            if (dayColumnThursday != null) dayColumnThursday.removeAllViews();
            if (dayColumnFriday != null) dayColumnFriday.removeAllViews();
            if (dayColumnSaturday != null) dayColumnSaturday.removeAllViews();

            // Convert slot height from dp to pixels
            float density = getResources().getDisplayMetrics().density;
            int slotHeightPx = (int) (SLOT_HEIGHT_DP * density);

            // Create time column with stacked time labels showing ranges
            if (timeColumn != null && dynamicTimeSlots != null) {
                for (TimeSlot timeSlot : dynamicTimeSlots) {
                    // Calculate slot height based on actual duration
                    int slotDurationMinutes = timeSlot.getEndMinutes() - timeSlot.getStartMinutes();
                    int slotHeightForThisSlot = (slotDurationMinutes / DEFAULT_SLOT_MINUTES) * slotHeightPx;
                    if (slotHeightForThisSlot < slotHeightPx) {
                        slotHeightForThisSlot = slotHeightPx; // Minimum height
                    }
                    
                    TextView timeLabel = createTimeLabel(timeSlot.startTime, timeSlot.endTime);
                    timeLabel.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            slotHeightForThisSlot));
                    timeColumn.addView(timeLabel);
                }
                
                // Set minimum height for time column to match the grid height
                int totalHeightPx = calculateTotalGridHeight();
                timeColumn.setMinimumHeight(totalHeightPx);
            }

            // Calculate total grid height and set it for all day columns
            int totalHeightPx = calculateTotalGridHeight();
            setDayColumnHeight(dayColumnMonday, totalHeightPx);
            setDayColumnHeight(dayColumnTuesday, totalHeightPx);
            setDayColumnHeight(dayColumnWednesday, totalHeightPx);
            setDayColumnHeight(dayColumnThursday, totalHeightPx);
            setDayColumnHeight(dayColumnFriday, totalHeightPx);
            setDayColumnHeight(dayColumnSaturday, totalHeightPx);

            // Place schedule blocks in FrameLayouts using absolute positioning
            for (ScheduleItem item : allSchedules) {
                if (item == null) continue;
                
                List<String> itemDays = item.getDaysOfWeek();
                if (itemDays == null || itemDays.isEmpty()) continue;
                
                for (String day : itemDays) {
                    if (day == null || day.isEmpty()) continue;
                    
                    // Normalize day name
                    String normalizedDay = normalizeDayName(day.trim());
                    FrameLayout dayFrame = dayFrameMap.get(normalizedDay);
                    
                    if (dayFrame != null) {
                        // Calculate position and height in pixels
                        int topOffsetPx = timeToPixels(item.getStartTime());
                        int heightPx = durationToPixels(item.getStartTime(), item.getEndTime());
                        
                        // Ensure valid position
                        if (topOffsetPx >= 0 && heightPx > 0) {
                            // Create schedule block
                            CardView scheduleBlock = createScheduleBlock(item, heightPx);
                            
                            // Position the block using margin (convert 2dp to pixels)
                            int marginPx = (int) (2 * getResources().getDisplayMetrics().density);
                            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                    heightPx);
                            params.setMargins(marginPx, topOffsetPx, marginPx, 0);
                            scheduleBlock.setLayoutParams(params);
                            
                            dayFrame.addView(scheduleBlock);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (emptyScheduleText != null) {
                emptyScheduleText.setVisibility(View.VISIBLE);
                emptyScheduleText.setText("Error loading schedule. Please try again.");
            }
            if (timetableContainer != null) {
                timetableContainer.setVisibility(View.GONE);
            }
            Toast.makeText(this, "Error loading schedule: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    private void setDayColumnHeight(FrameLayout dayColumn, int heightPx) {
        if (dayColumn != null) {
            dayColumn.setMinimumHeight(heightPx);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) dayColumn.getLayoutParams();
            if (params != null) {
                params.height = heightPx;
                dayColumn.setLayoutParams(params);
            }
        }
    }

    private String normalizeDayName(String day) {
        // Normalize day name to match the expected format: "Monday", "Tuesday", etc.
        if (day == null || day.isEmpty()) return day;
        
        // Trim whitespace
        day = day.trim();
        if (day.isEmpty()) return day;
        
        // Handle common variations
        String lowerDay = day.toLowerCase();
        switch (lowerDay) {
            case "mon":
            case "monday":
                return "Monday";
            case "tue":
            case "tuesday":
                return "Tuesday";
            case "wed":
            case "wednesday":
                return "Wednesday";
            case "thu":
            case "thursday":
                return "Thursday";
            case "fri":
            case "friday":
                return "Friday";
            case "sat":
            case "saturday":
                return "Saturday";
            case "sun":
            case "sunday":
                return "Sunday";
            default:
                // Fallback: capitalize first letter, lowercase rest
                if (day.length() == 1) {
                    return day.toUpperCase();
                } else {
                    return day.substring(0, 1).toUpperCase() + day.substring(1).toLowerCase();
                }
        }
    }
    
    private String normalizeTime(String time) {
        // Normalize time format - convert "8:00" to "08:00", "8:30" to "08:30"
        if (time == null || time.isEmpty()) return time;
        try {
            String[] parts = time.split(":");
            if (parts.length == 2) {
                int hour = Integer.parseInt(parts[0].trim());
                String minute = parts[1].trim();
                // Ensure minute is 2 digits
                if (minute.length() == 1) {
                    minute = "0" + minute;
                }
                return String.format("%02d:%s", hour, minute);
            }
        } catch (Exception e) {
            // If parsing fails, return original
        }
        return time;
    }

    /**
     * Calculate total grid height in pixels
     */
    private int calculateTotalGridHeight() {
        if (dynamicTimeSlots == null || dynamicTimeSlots.isEmpty()) {
            return 0;
        }
        
        float density = getResources().getDisplayMetrics().density;
        int slotHeightPx = (int) (SLOT_HEIGHT_DP * density);
        int totalHeight = 0;
        
        for (TimeSlot slot : dynamicTimeSlots) {
            int slotDurationMinutes = slot.getEndMinutes() - slot.getStartMinutes();
            int slotHeightForThisSlot = (slotDurationMinutes / DEFAULT_SLOT_MINUTES) * slotHeightPx;
            if (slotHeightForThisSlot < slotHeightPx) {
                slotHeightForThisSlot = slotHeightPx;
            }
            totalHeight += slotHeightForThisSlot;
        }
        
        return totalHeight;
    }
    
    /**
     * Convert time string (e.g., "08:00") to pixel offset from the top of the grid
     * Uses dynamic time slots to calculate accurate position
     */
    private int timeToPixels(String time) {
        if (time == null || time.isEmpty() || dynamicTimeSlots == null || dynamicTimeSlots.isEmpty()) {
            return -1;
        }
        
        try {
            String normalizedTime = normalizeTime(time);
            int targetMinutes = timeStringToMinutes(normalizedTime);
            
            if (targetMinutes < 0) return -1;
            
            float density = getResources().getDisplayMetrics().density;
            int slotHeightPx = (int) (SLOT_HEIGHT_DP * density);
            int pixelOffset = 0;
            
            // Find which slot this time belongs to and calculate offset
            for (TimeSlot slot : dynamicTimeSlots) {
                int slotStartMinutes = slot.getStartMinutes();
                int slotEndMinutes = slot.getEndMinutes();
                
                // Check if time is within this slot
                if (targetMinutes >= slotStartMinutes && targetMinutes < slotEndMinutes) {
                    // Calculate position within this slot
                    int minutesIntoSlot = targetMinutes - slotStartMinutes;
                    int slotDurationMinutes = slotEndMinutes - slotStartMinutes;
                    int slotHeightForThisSlot = (slotDurationMinutes / DEFAULT_SLOT_MINUTES) * slotHeightPx;
                    if (slotHeightForThisSlot < slotHeightPx) {
                        slotHeightForThisSlot = slotHeightPx;
                    }
                    
                    // Position within slot (proportional)
                    int positionInSlot = (int) ((float) minutesIntoSlot / slotDurationMinutes * slotHeightForThisSlot);
                    return pixelOffset + positionInSlot;
                }
                
                // Add this slot's height to offset
                int slotDurationMinutes = slotEndMinutes - slotStartMinutes;
                int slotHeightForThisSlot = (slotDurationMinutes / DEFAULT_SLOT_MINUTES) * slotHeightPx;
                if (slotHeightForThisSlot < slotHeightPx) {
                    slotHeightForThisSlot = slotHeightPx;
                }
                pixelOffset += slotHeightForThisSlot;
            }
            
            return pixelOffset;
        } catch (Exception e) {
            return -1;
        }
    }
    
    /**
     * Calculate height in pixels for a schedule block based on duration
     * Uses dynamic time slots for accurate height calculation
     */
    private int durationToPixels(String startTime, String endTime) {
        if (startTime == null || endTime == null || startTime.isEmpty() || endTime.isEmpty()) {
            return (int) (SLOT_HEIGHT_DP * getResources().getDisplayMetrics().density); // Default to 1 slot
        }
        
        try {
            String normalizedStart = normalizeTime(startTime);
            String normalizedEnd = normalizeTime(endTime);
            
            int startMinutes = timeStringToMinutes(normalizedStart);
            int endMinutes = timeStringToMinutes(normalizedEnd);
            
            if (startMinutes < 0 || endMinutes < 0 || endMinutes <= startMinutes) {
                return (int) (SLOT_HEIGHT_DP * getResources().getDisplayMetrics().density);
            }
            
            // Calculate duration in minutes
            int durationMinutes = endMinutes - startMinutes;
            
            // Convert to pixels using dynamic slot heights
            float density = getResources().getDisplayMetrics().density;
            int slotHeightPx = (int) (SLOT_HEIGHT_DP * density);
            
            // Calculate pixels by summing up the heights of slots covered
            int totalHeight = 0;
            int currentMinutes = startMinutes;
            
            for (TimeSlot slot : dynamicTimeSlots) {
                int slotStartMinutes = slot.getStartMinutes();
                int slotEndMinutes = slot.getEndMinutes();
                
                // Check if this slot overlaps with the schedule
                if (slotStartMinutes < endMinutes && slotEndMinutes > startMinutes) {
                    // Calculate how much of this slot is covered
                    int overlapStart = Math.max(startMinutes, slotStartMinutes);
                    int overlapEnd = Math.min(endMinutes, slotEndMinutes);
                    int overlapMinutes = overlapEnd - overlapStart;
                    
                    // Calculate height for this slot portion
                    int slotDurationMinutes = slotEndMinutes - slotStartMinutes;
                    int slotHeightForThisSlot = (slotDurationMinutes / DEFAULT_SLOT_MINUTES) * slotHeightPx;
                    if (slotHeightForThisSlot < slotHeightPx) {
                        slotHeightForThisSlot = slotHeightPx;
                    }
                    
                    // Proportional height based on overlap
                    int proportionalHeight = (int) ((float) overlapMinutes / slotDurationMinutes * slotHeightForThisSlot);
                    totalHeight += proportionalHeight;
                }
                
                if (slotStartMinutes >= endMinutes) {
                    break; // No more overlapping slots
                }
            }
            
            // Ensure minimum height
            if (totalHeight < slotHeightPx) {
                totalHeight = slotHeightPx;
            }
            
            return totalHeight;
        } catch (Exception e) {
            return (int) (SLOT_HEIGHT_DP * getResources().getDisplayMetrics().density);
        }
    }
    
    private TextView createTimeLabel(String startTime, String endTime) {
        TextView timeLabel = new TextView(this);
        // Format times to 12-hour format and show range
        String formattedStart = formatTimeForDisplay(startTime);
        String formattedEnd = formatTimeForDisplay(endTime);
        timeLabel.setText(formattedStart + "\n-\n" + formattedEnd);
        timeLabel.setTextSize(7); // Reduced from 8 to fit smaller cells
        timeLabel.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        timeLabel.setPadding(2, 2, 2, 2); // Reduced padding
        timeLabel.setGravity(android.view.Gravity.CENTER);
        timeLabel.setBackground(createCellBackground());
        timeLabel.setLineSpacing(1, 1.0f); // Reduced line spacing for smaller cells
        
        return timeLabel;
    }
    
    private String formatTimeForDisplay(String time) {
        // Convert from 24-hour format to 12-hour format with AM/PM
        if (time == null || time.isEmpty()) return time;
        try {
            String[] parts = time.split(":");
            if (parts.length == 2) {
                int hour = Integer.parseInt(parts[0].trim());
                String minute = parts[1].trim();
                
                // Convert to 12-hour format
                String period = "AM";
                if (hour == 0) {
                    hour = 12; // Midnight
                } else if (hour == 12) {
                    period = "PM"; // Noon
                } else if (hour > 12) {
                    hour = hour - 12;
                    period = "PM";
                }
                
                return hour + ":" + minute + " " + period;
            }
        } catch (Exception e) {
            // If parsing fails, return original
        }
        return time;
    }

    /**
     * Create a schedule block CardView with fixed height
     */
    private CardView createScheduleBlock(ScheduleItem schedule, int heightPx) {
        // Create card view for schedule block
        CardView cardView = new CardView(this);
        cardView.setCardElevation(2);
        cardView.setRadius(6);
        cardView.setPadding(2, 2, 2, 2);
        cardView.setUseCompatPadding(false);
        cardView.setClickable(true);
        cardView.setFocusable(true);
        
        // Create final reference for lambda
        final ScheduleItem finalSchedule = schedule;
        
        // Set click listener to edit
        cardView.setOnClickListener(v -> {
            Intent intent = new Intent(ViewScheduleActivity.this, CreateScheduleActivity.class);
            intent.putExtra("schedule_id", finalSchedule.getId());
            startActivity(intent);
        });

        LinearLayout cardContent = new LinearLayout(this);
        cardContent.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                heightPx); // Match the exact height
        cardContent.setLayoutParams(contentParams);
        cardContent.setPadding(6, 6, 6, 6);
        cardContent.setGravity(android.view.Gravity.CENTER_VERTICAL);
        
          TextView subjectText = new TextView(this);
          subjectText.setText(schedule.getSubjectName());
          subjectText.setTextSize(10); // Reduced from 11 to fit smaller cells
          subjectText.setTypeface(null, android.graphics.Typeface.BOLD);
          subjectText.setTextColor(Color.WHITE);
          subjectText.setMaxLines(2);
          subjectText.setEllipsize(android.text.TextUtils.TruncateAt.END);
          cardContent.addView(subjectText);

          TextView roomText = new TextView(this);
          roomText.setText("Room: " + schedule.getRoom());
          roomText.setTextSize(8); // Reduced from 9 to fit smaller cells
          roomText.setTextColor(Color.WHITE);
          roomText.setAlpha(0.9f);
          roomText.setMaxLines(1);
          roomText.setEllipsize(android.text.TextUtils.TruncateAt.END);
          cardContent.addView(roomText);

          TextView teacherText = new TextView(this);
          teacherText.setText(schedule.getTeacher());
          teacherText.setTextSize(8); // Reduced from 9 to fit smaller cells
          teacherText.setTextColor(Color.WHITE);
          teacherText.setAlpha(0.9f);
          teacherText.setMaxLines(1);
          teacherText.setEllipsize(android.text.TextUtils.TruncateAt.END);
          cardContent.addView(teacherText);

        // Set background color based on subject
        int color = getColorForSubject(schedule.getSubjectName());
        cardContent.setBackgroundColor(color);
        cardView.addView(cardContent);
        
        return cardView;
    }
    
    private int calculateDuration(ScheduleItem schedule) {
        try {
            String startTime = normalizeTime(schedule.getStartTime());
            String endTime = normalizeTime(schedule.getEndTime());
            
            if (startTime == null || endTime == null || startTime.isEmpty() || endTime.isEmpty()) {
                return 60; // Default to 1 hour
            }
            
            String[] startParts = startTime.split(":");
            String[] endParts = endTime.split(":");
            
            if (startParts.length != 2 || endParts.length != 2) {
                return 60;
            }
            
            int startMinutes = Integer.parseInt(startParts[0].trim()) * 60 + Integer.parseInt(startParts[1].trim());
            int endMinutes = Integer.parseInt(endParts[0].trim()) * 60 + Integer.parseInt(endParts[1].trim());
            
            return endMinutes - startMinutes;
        } catch (Exception e) {
            return 60; // Default to 1 hour
        }
    }
    
    private android.graphics.drawable.Drawable createCellBackground() {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(ContextCompat.getColor(this, android.R.color.white));
        drawable.setStroke(1, ContextCompat.getColor(this, android.R.color.darker_gray));
        return drawable;
    }
    
    private boolean doesScheduleOverlapTimeSlot(ScheduleItem schedule, int slotStartMinutes, int slotEndMinutes) {
        try {
            String startTime = normalizeTime(schedule.getStartTime());
            String endTime = normalizeTime(schedule.getEndTime());
            
            if (startTime == null || endTime == null || startTime.isEmpty() || endTime.isEmpty()) {
                return false;
            }
            
            String[] startParts = startTime.split(":");
            String[] endParts = endTime.split(":");
            
            if (startParts.length != 2 || endParts.length != 2) {
                return false;
            }
            
            int scheduleStartMinutes = Integer.parseInt(startParts[0].trim()) * 60 + Integer.parseInt(startParts[1].trim());
            int scheduleEndMinutes = Integer.parseInt(endParts[0].trim()) * 60 + Integer.parseInt(endParts[1].trim());
            
            // Check if schedule overlaps with time slot
            // Schedule overlaps if: schedule starts before slot ends AND schedule ends after slot starts
            return scheduleStartMinutes < slotEndMinutes && scheduleEndMinutes > slotStartMinutes;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private int getColorForSubject(String subjectName) {
        // Generate a color based on subject name hash
        int hash = subjectName.hashCode();
        int[] colors = {
                ContextCompat.getColor(this, R.color.bulsu_green),
                0xFF4CAF50, // Green
                0xFF2196F3, // Blue
                0xFF9C27B0, // Purple
                0xFFF44336, // Red
                0xFFFF9800, // Orange
                0xFF00BCD4, // Cyan
                0xFF795548, // Brown
                0xFF607D8B  // Blue Grey
        };
        return colors[Math.abs(hash) % colors.length];
    }

    private void loadScheduleList() {
        if (scheduleListContainer == null || allSchedules == null) return;
        
        scheduleListContainer.removeAllViews();
        scheduleListContainer.setVisibility(View.VISIBLE);
        
        // Add section header
        TextView listHeader = new TextView(this);
        listHeader.setText("All Schedules");
        listHeader.setTextSize(20);
        listHeader.setTypeface(null, android.graphics.Typeface.BOLD);
        listHeader.setTextColor(ContextCompat.getColor(this, R.color.bulsu_green));
        listHeader.setPadding(0, 24, 0, 16);
        scheduleListContainer.addView(listHeader);
        
        // Add each schedule as a card with edit/delete buttons
        for (ScheduleItem schedule : allSchedules) {
            CardView scheduleCard = createScheduleCard(schedule);
            scheduleListContainer.addView(scheduleCard);
            
            // Add spacing
            View spacer = new View(this);
            spacer.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 16));
            scheduleListContainer.addView(spacer);
        }
    }
    
    private CardView createScheduleCard(ScheduleItem schedule) {
        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, 0);
        cardView.setLayoutParams(cardParams);
        cardView.setCardElevation(2);
        cardView.setRadius(8);
        cardView.setCardBackgroundColor(ContextCompat.getColor(this, android.R.color.white));
        cardView.setPadding(16, 16, 16, 16);
        
        LinearLayout cardContent = new LinearLayout(this);
        cardContent.setOrientation(LinearLayout.VERTICAL);
        cardContent.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        
        // Subject Name with colored accent bar
        LinearLayout headerContainer = new LinearLayout(this);
        headerContainer.setOrientation(LinearLayout.HORIZONTAL);
        headerContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        
        // Colored accent bar on the left
        View accentBar = new View(this);
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(4, LinearLayout.LayoutParams.MATCH_PARENT);
        barParams.setMargins(0, 0, 12, 0);
        accentBar.setLayoutParams(barParams);
        int accentColor = getColorForSubject(schedule.getSubjectName());
        accentBar.setBackgroundColor(accentColor);
        headerContainer.addView(accentBar);
        
        // Subject Name
        LinearLayout subjectContainer = new LinearLayout(this);
        subjectContainer.setOrientation(LinearLayout.VERTICAL);
        subjectContainer.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        
        TextView subjectText = new TextView(this);
        subjectText.setText(schedule.getSubjectName());
        subjectText.setTextSize(18);
        subjectText.setTypeface(null, android.graphics.Typeface.BOLD);
        subjectText.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        subjectText.setPadding(0, 0, 0, 8);
        subjectContainer.addView(subjectText);
        
        // Days and Time with icons
        LinearLayout timeContainer = new LinearLayout(this);
        timeContainer.setOrientation(LinearLayout.HORIZONTAL);
        timeContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        
        StringBuilder daysStr = new StringBuilder();
        for (int i = 0; i < schedule.getDaysOfWeek().size(); i++) {
            if (i > 0) daysStr.append(", ");
            daysStr.append(schedule.getDaysOfWeek().get(i));
        }
        
        TextView timeText = new TextView(this);
        String timeDisplay = formatTimeForDisplay(schedule.getStartTime()) + " - " + formatTimeForDisplay(schedule.getEndTime());
        timeText.setText("📅 " + daysStr.toString() + " • ⏰ " + timeDisplay);
        timeText.setTextSize(13);
        timeText.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        timeText.setPadding(0, 0, 0, 4);
        timeContainer.addView(timeText);
        subjectContainer.addView(timeContainer);
        
        // Teacher and Room with icons
        LinearLayout detailsContainer = new LinearLayout(this);
        detailsContainer.setOrientation(LinearLayout.HORIZONTAL);
        detailsContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        
        TextView detailsText = new TextView(this);
        detailsText.setText("👤 " + schedule.getTeacher() + " • 🏫 " + schedule.getRoom());
        detailsText.setTextSize(13);
        detailsText.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        detailsText.setPadding(0, 0, 0, 0);
        detailsContainer.addView(detailsText);
        subjectContainer.addView(detailsContainer);
        
        headerContainer.addView(subjectContainer);
        cardContent.addView(headerContainer);
        
        // Add separator line
        View separator = new View(this);
        separator.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1));
        separator.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        separator.setAlpha(0.2f);
        LinearLayout.LayoutParams sepParams = (LinearLayout.LayoutParams) separator.getLayoutParams();
        sepParams.setMargins(0, 16, 0, 12);
        separator.setLayoutParams(sepParams);
        cardContent.addView(separator);
        
        // Action Buttons
        LinearLayout buttonContainer = new LinearLayout(this);
        buttonContainer.setOrientation(LinearLayout.HORIZONTAL);
        buttonContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        
        // Edit Button
        MaterialButton editButton = new MaterialButton(this);
        editButton.setText("Edit");
        editButton.setTextColor(ContextCompat.getColor(this, R.color.bulsu_green));
        editButton.setBackgroundColor(Color.TRANSPARENT);
        editButton.setStrokeColor(ContextCompat.getColorStateList(this, R.color.bulsu_green));
        editButton.setStrokeWidth(2);
        editButton.setCornerRadius(8);
        editButton.setTextSize(14);
        LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        editParams.setMargins(0, 0, 8, 0);
        editButton.setLayoutParams(editParams);
        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(ViewScheduleActivity.this, CreateScheduleActivity.class);
            intent.putExtra("schedule_id", schedule.getId());
            startActivity(intent);
        });
        buttonContainer.addView(editButton);
        
        // Delete Button
        MaterialButton deleteButton = new MaterialButton(this);
        deleteButton.setText("Delete");
        deleteButton.setTextColor(Color.WHITE);
        deleteButton.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.holo_red_dark));
        deleteButton.setCornerRadius(8);
        deleteButton.setTextSize(14);
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        deleteParams.setMargins(8, 0, 0, 0);
        deleteButton.setLayoutParams(deleteParams);
        deleteButton.setOnClickListener(v -> showDeleteConfirmation(schedule));
        buttonContainer.addView(deleteButton);
        
        cardContent.addView(buttonContainer);
        cardView.addView(cardContent);
        
        return cardView;
    }
    
    private void showDeleteConfirmation(ScheduleItem schedule) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Schedule")
                .setMessage("Are you sure you want to delete " + schedule.getSubjectName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    scheduleManager.deleteSchedule(schedule.getId());
                    Toast.makeText(this, "Schedule deleted", Toast.LENGTH_SHORT).show();
                    loadSchedule(); // Reload the schedule
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupBottomNavigation() {
        try {
            View navHome = findViewById(R.id.navHome);
            View navBookmark = findViewById(R.id.navBookmark);
            View navMap = findViewById(R.id.navMap);
            View navSettings = findViewById(R.id.navSettings);

            if (navHome != null) {
                navHome.setOnClickListener(v -> {
                    Intent intent = new Intent(this, HomePage.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                });
            }

            if (navBookmark != null) {
                navBookmark.setOnClickListener(v -> {
                    startActivity(new Intent(this, BookmarkActivity.class));
                    finish();
                });
            }

            if (navMap != null) {
                navMap.setOnClickListener(v -> {
                    startActivity(new Intent(this, CampusMapActivity.class));
                    finish();
                });
            }

            if (navSettings != null) {
                navSettings.setOnClickListener(v -> {
                    startActivity(new Intent(this, SettingsActivity.class));
                    finish();
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Bottom navigation is optional, don't crash if it fails
        }
    }
}

