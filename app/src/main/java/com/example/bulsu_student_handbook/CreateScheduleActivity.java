package com.example.bulsu_student_handbook;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class CreateScheduleActivity extends AppCompatActivity {

    private TextInputEditText subjectNameEditText;
    private Chip chipMonday, chipTuesday, chipWednesday, chipThursday, chipFriday, chipSaturday;
    private TextInputEditText startTimeEditText;
    private TextInputEditText endTimeEditText;
    private Spinner amPmSpinner; // Single AM/PM spinner for both times
    private TextInputEditText teacherEditText;
    private TextInputEditText roomEditText;
    private MaterialButton saveScheduleButton;
    private MaterialButton viewScheduleButton;
    private ScheduleManager scheduleManager;
    private String scheduleId; // For update mode
    private TextView headerTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_schedule);

        scheduleManager = new ScheduleManager(this);

        // Initialize views
        headerTitle = findViewById(R.id.headerTitle);
        subjectNameEditText = findViewById(R.id.subjectNameEditText);
        chipMonday = findViewById(R.id.chipMonday);
        chipTuesday = findViewById(R.id.chipTuesday);
        chipWednesday = findViewById(R.id.chipWednesday);
        chipThursday = findViewById(R.id.chipThursday);
        chipFriday = findViewById(R.id.chipFriday);
        chipSaturday = findViewById(R.id.chipSaturday);
        startTimeEditText = findViewById(R.id.startTimeEditText);
        endTimeEditText = findViewById(R.id.endTimeEditText);
        amPmSpinner = findViewById(R.id.amPmSpinner); // Single AM/PM spinner
        teacherEditText = findViewById(R.id.teacherEditText);
        roomEditText = findViewById(R.id.roomEditText);
        saveScheduleButton = findViewById(R.id.saveScheduleButton);
        viewScheduleButton = findViewById(R.id.viewScheduleButton);
        
        // Setup AM/PM spinner
        setupAmPmSpinner();

        // Check if editing existing schedule
        scheduleId = getIntent().getStringExtra("schedule_id");
        if (scheduleId != null && !scheduleId.isEmpty()) {
            loadScheduleForEdit();
            headerTitle.setText("Edit Schedule");
            saveScheduleButton.setText("Update Schedule");
        }

        // Save button click listener
        saveScheduleButton.setOnClickListener(v -> saveSchedule());

        // View schedule button click listener
        viewScheduleButton.setOnClickListener(v -> {
            Intent intent = new Intent(CreateScheduleActivity.this, ViewScheduleActivity.class);
            startActivity(intent);
        });

        // Setup bottom navigation
        setupBottomNavigation();
    }

    private void setupAmPmSpinner() {
        // Create array adapter for AM/PM with custom layout for better text visibility
        String[] amPmOptions = new String[]{"AM", "PM"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                amPmOptions
        ) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(getResources().getColor(R.color.dark_gray, null));
                textView.setTextSize(16);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(getResources().getColor(R.color.dark_gray, null));
                textView.setTextSize(16);
                textView.setPadding(16, 16, 16, 16);
                return view;
            }
        };
        
        amPmSpinner.setAdapter(adapter);
        
        // Set spinner background
        amPmSpinner.setBackgroundResource(R.drawable.spinner_background);
        
        // Default to AM
        amPmSpinner.setSelection(0);
    }

    private void loadScheduleForEdit() {
        ScheduleItem schedule = scheduleManager.getScheduleById(scheduleId);
        if (schedule != null) {
            subjectNameEditText.setText(schedule.getSubjectName());
            
            // Parse 24-hour time and convert to 12-hour with AM/PM
            String[] startTimeParts = parse24HourTime(schedule.getStartTime());
            String[] endTimeParts = parse24HourTime(schedule.getEndTime());
            
            startTimeEditText.setText(startTimeParts[0]); // Hour:Minute
            endTimeEditText.setText(endTimeParts[0]); // Hour:Minute
            
            // Set AM/PM based on start time (both times should use the same AM/PM)
            amPmSpinner.setSelection("AM".equals(startTimeParts[1]) ? 0 : 1);
            
            teacherEditText.setText(schedule.getTeacher());
            roomEditText.setText(schedule.getRoom());

            // Set selected days
            List<String> days = schedule.getDaysOfWeek();
            chipMonday.setChecked(days.contains("Monday"));
            chipTuesday.setChecked(days.contains("Tuesday"));
            chipWednesday.setChecked(days.contains("Wednesday"));
            chipThursday.setChecked(days.contains("Thursday"));
            chipFriday.setChecked(days.contains("Friday"));
            chipSaturday.setChecked(days.contains("Saturday"));
        }
    }
    
    /**
     * Parse 24-hour time format (HH:mm) to 12-hour format with AM/PM
     * Returns array: [0] = "HH:mm", [1] = "AM" or "PM"
     */
    private String[] parse24HourTime(String time24) {
        try {
            String[] parts = time24.split(":");
            if (parts.length == 2) {
                int hour = Integer.parseInt(parts[0]);
                String minute = parts[1];
                String period = "AM";
                
                if (hour == 0) {
                    hour = 12; // Midnight
                } else if (hour == 12) {
                    period = "PM"; // Noon
                } else if (hour > 12) {
                    hour = hour - 12;
                    period = "PM";
                }
                
                return new String[]{String.format("%02d:%s", hour, minute), period};
            }
        } catch (Exception e) {
            // If parsing fails, return original time as-is
        }
        return new String[]{time24, "AM"};
    }
    
    /**
     * Convert 12-hour time with AM/PM to 24-hour format (HH:mm)
     */
    private String convertTo24Hour(String time12, String amPm) {
        try {
            String[] parts = time12.split(":");
            if (parts.length == 2) {
                int hour = Integer.parseInt(parts[0]);
                String minute = parts[1];
                
                if ("PM".equalsIgnoreCase(amPm)) {
                    if (hour != 12) {
                        hour = hour + 12;
                    }
                } else if ("AM".equalsIgnoreCase(amPm)) {
                    if (hour == 12) {
                        hour = 0;
                    }
                }
                
                return String.format("%02d:%s", hour, minute);
            }
        } catch (Exception e) {
            // If parsing fails, return original time
        }
        return time12;
    }
    
    /**
     * Check if there's an overlapping schedule on the same day
     */
    private ScheduleItem findOverlappingSchedule(String startTime24, String endTime24, List<String> selectedDays, String excludeScheduleId) {
        List<ScheduleItem> allSchedules = scheduleManager.getSchedules();
        
        for (ScheduleItem existingSchedule : allSchedules) {
            // Skip the schedule being edited
            if (excludeScheduleId != null && excludeScheduleId.equals(existingSchedule.getId())) {
                continue;
            }
            
            // Check if any selected day matches
            List<String> existingDays = existingSchedule.getDaysOfWeek();
            boolean hasSameDay = false;
            for (String day : selectedDays) {
                if (existingDays.contains(day)) {
                    hasSameDay = true;
                    break;
                }
            }
            
            if (!hasSameDay) {
                continue;
            }
            
            // Check for time overlap
            String existingStart = normalizeTime(existingSchedule.getStartTime());
            String existingEnd = normalizeTime(existingSchedule.getEndTime());
            String newStart = normalizeTime(startTime24);
            String newEnd = normalizeTime(endTime24);
            
            if (doTimesOverlap(newStart, newEnd, existingStart, existingEnd)) {
                return existingSchedule;
            }
        }
        
        return null;
    }
    
    /**
     * Check if two time ranges overlap
     */
    private boolean doTimesOverlap(String start1, String end1, String start2, String end2) {
        try {
            int start1Minutes = timeStringToMinutes(start1);
            int end1Minutes = timeStringToMinutes(end1);
            int start2Minutes = timeStringToMinutes(start2);
            int end2Minutes = timeStringToMinutes(end2);
            
            // Times overlap if: start1 < end2 AND end1 > start2
            return start1Minutes < end2Minutes && end1Minutes > start2Minutes;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Convert time string to minutes from midnight
     */
    private int timeStringToMinutes(String time) {
        try {
            String[] parts = time.split(":");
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
     * Normalize time format (HH:mm)
     */
    private String normalizeTime(String time) {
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

    private void saveSchedule() {
        // Get subject name
        String subjectName = subjectNameEditText.getText().toString().trim();
        if (subjectName.isEmpty()) {
            Toast.makeText(this, "Please enter subject name", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get selected days
        List<String> selectedDays = new ArrayList<>();
        if (chipMonday.isChecked()) selectedDays.add("Monday");
        if (chipTuesday.isChecked()) selectedDays.add("Tuesday");
        if (chipWednesday.isChecked()) selectedDays.add("Wednesday");
        if (chipThursday.isChecked()) selectedDays.add("Thursday");
        if (chipFriday.isChecked()) selectedDays.add("Friday");
        if (chipSaturday.isChecked()) selectedDays.add("Saturday");

        if (selectedDays.isEmpty()) {
            Toast.makeText(this, "Please select at least one day", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get times with AM/PM (use single AM/PM for both)
        String startTime12 = startTimeEditText.getText().toString().trim();
        String endTime12 = endTimeEditText.getText().toString().trim();
        String amPm = amPmSpinner.getSelectedItem().toString(); // Single AM/PM for both times

        if (startTime12.isEmpty() || endTime12.isEmpty()) {
            Toast.makeText(this, "Please enter start and end times", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Validate time format (should be HH:mm)
        if (!startTime12.matches("^\\d{1,2}:\\d{2}$") || !endTime12.matches("^\\d{1,2}:\\d{2}$")) {
            Toast.makeText(this, "Please enter time in format HH:mm (e.g., 08:00)", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Convert to 24-hour format (use same AM/PM for both times)
        String startTime = convertTo24Hour(startTime12, amPm);
        String endTime = convertTo24Hour(endTime12, amPm);
        
        // Validate that end time is after start time
        int startMinutes = timeStringToMinutes(startTime);
        int endMinutes = timeStringToMinutes(endTime);
        
        if (startMinutes < 0 || endMinutes < 0) {
            Toast.makeText(this, "Invalid time format", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (endMinutes <= startMinutes) {
            Toast.makeText(this, "End time must be after start time", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Check for overlapping schedules
        ScheduleItem overlappingSchedule = findOverlappingSchedule(startTime, endTime, selectedDays, scheduleId);
        if (overlappingSchedule != null) {
            // Show alert dialog
            showOverlappingScheduleDialog(overlappingSchedule, selectedDays);
            return;
        }

        // Get teacher and room
        String teacher = teacherEditText.getText().toString().trim();
        String room = roomEditText.getText().toString().trim();

        if (teacher.isEmpty() || room.isEmpty()) {
            Toast.makeText(this, "Please enter teacher name and room number", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create or update schedule item
        ScheduleItem scheduleItem;
        if (scheduleId != null && !scheduleId.isEmpty()) {
            // Update existing schedule
            scheduleItem = new ScheduleItem(subjectName, selectedDays, startTime, endTime, teacher, room);
            scheduleItem.setId(scheduleId);
            scheduleManager.updateSchedule(scheduleItem);
            Toast.makeText(this, "Schedule updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            // Create new schedule
            scheduleItem = new ScheduleItem(subjectName, selectedDays, startTime, endTime, teacher, room);
            scheduleManager.saveSchedule(scheduleItem);
            Toast.makeText(this, "Schedule saved successfully!", Toast.LENGTH_SHORT).show();
        }

        // Clear form
        clearForm();

        // Navigate to view schedule
        Intent intent = new Intent(CreateScheduleActivity.this, ViewScheduleActivity.class);
        startActivity(intent);
    }

    private void showOverlappingScheduleDialog(ScheduleItem conflictingSchedule, List<String> selectedDays) {
        // Find which days overlap
        List<String> conflictingDays = new ArrayList<>();
        for (String day : selectedDays) {
            if (conflictingSchedule.getDaysOfWeek().contains(day)) {
                conflictingDays.add(day);
            }
        }
        
        StringBuilder daysStr = new StringBuilder();
        for (int i = 0; i < conflictingDays.size(); i++) {
            if (i > 0) daysStr.append(", ");
            daysStr.append(conflictingDays.get(i));
        }
        
        String message = String.format(
            "A schedule already exists on %s from %s to %s.\n\n" +
            "Conflicting schedule: %s\n" +
            "Please choose a different time or day.",
            daysStr.toString(),
            conflictingSchedule.getStartTime(),
            conflictingSchedule.getEndTime(),
            conflictingSchedule.getSubjectName()
        );
        
        new AlertDialog.Builder(this)
            .setTitle("Schedule Conflict")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show();
    }

    private void clearForm() {
        subjectNameEditText.setText("");
        chipMonday.setChecked(false);
        chipTuesday.setChecked(false);
        chipWednesday.setChecked(false);
        chipThursday.setChecked(false);
        chipFriday.setChecked(false);
        chipSaturday.setChecked(false);
        startTimeEditText.setText("");
        endTimeEditText.setText("");
        amPmSpinner.setSelection(0); // Reset to AM
        teacherEditText.setText("");
        roomEditText.setText("");
    }

    private void setupBottomNavigation() {
        View navHome = findViewById(R.id.navHome);
        View navBookmark = findViewById(R.id.navBookmark);
        View navMap = findViewById(R.id.navMap);
        View navSettings = findViewById(R.id.navSettings);

        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomePage.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        navBookmark.setOnClickListener(v -> {
            startActivity(new Intent(this, BookmarkActivity.class));
            finish();
        });

        navMap.setOnClickListener(v -> {
            startActivity(new Intent(this, CampusMapActivity.class));
            finish();
        });

        navSettings.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
            finish();
        });
    }
}

