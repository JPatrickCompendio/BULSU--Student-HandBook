package com.example.bulsu_student_handbook;

import android.content.Context;
import java.util.List;

public class ScheduleManager {
    private ScheduleDatabaseHelper dbHelper;

    public ScheduleManager(Context context) {
        dbHelper = new ScheduleDatabaseHelper(context);
    }

    public void saveSchedule(ScheduleItem schedule) {
        if (schedule.getId() == null || schedule.getId().isEmpty()) {
            // New schedule - insert
            long id = dbHelper.insertSchedule(schedule);
            schedule.setId(String.valueOf(id));
        } else {
            // Existing schedule - update
            dbHelper.updateSchedule(schedule);
        }
    }

    public List<ScheduleItem> getSchedules() {
        return dbHelper.getAllSchedules();
    }

    public ScheduleItem getScheduleById(String id) {
        return dbHelper.getScheduleById(id);
    }

    public void updateSchedule(ScheduleItem schedule) {
        dbHelper.updateSchedule(schedule);
    }

    public void deleteSchedule(String id) {
        dbHelper.deleteSchedule(id);
    }

    public void clearAllSchedules() {
        dbHelper.deleteAllSchedules();
    }
}

