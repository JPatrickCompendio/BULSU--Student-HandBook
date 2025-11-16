package com.example.bulsu_student_handbook;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class ScheduleDatabaseHelper extends SQLiteOpenHelper {
    
    private static final String DATABASE_NAME = "schedule.db";
    private static final int DATABASE_VERSION = 1;
    
    private static final String TABLE_SCHEDULES = "schedules";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_SUBJECT_NAME = "subject_name";
    private static final String COLUMN_DAYS_OF_WEEK = "days_of_week";
    private static final String COLUMN_START_TIME = "start_time";
    private static final String COLUMN_END_TIME = "end_time";
    private static final String COLUMN_TEACHER = "teacher";
    private static final String COLUMN_ROOM = "room";
    
    private static final String CREATE_TABLE_SCHEDULES = 
            "CREATE TABLE " + TABLE_SCHEDULES + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_SUBJECT_NAME + " TEXT NOT NULL, " +
            COLUMN_DAYS_OF_WEEK + " TEXT NOT NULL, " +
            COLUMN_START_TIME + " TEXT NOT NULL, " +
            COLUMN_END_TIME + " TEXT NOT NULL, " +
            COLUMN_TEACHER + " TEXT NOT NULL, " +
            COLUMN_ROOM + " TEXT NOT NULL" +
            ")";
    
    public ScheduleDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_SCHEDULES);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCHEDULES);
        onCreate(db);
    }
    
    // Insert a new schedule
    public long insertSchedule(ScheduleItem schedule) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_SUBJECT_NAME, schedule.getSubjectName());
        values.put(COLUMN_START_TIME, schedule.getStartTime());
        values.put(COLUMN_END_TIME, schedule.getEndTime());
        values.put(COLUMN_TEACHER, schedule.getTeacher());
        values.put(COLUMN_ROOM, schedule.getRoom());
        
        // Convert days list to comma-separated string
        StringBuilder daysBuilder = new StringBuilder();
        for (int i = 0; i < schedule.getDaysOfWeek().size(); i++) {
            if (i > 0) daysBuilder.append(",");
            daysBuilder.append(schedule.getDaysOfWeek().get(i));
        }
        values.put(COLUMN_DAYS_OF_WEEK, daysBuilder.toString());
        
        long id = db.insert(TABLE_SCHEDULES, null, values);
        db.close();
        return id;
    }
    
    // Get all schedules
    public List<ScheduleItem> getAllSchedules() {
        List<ScheduleItem> schedules = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_SCHEDULES, null, null, null, null, null, null);
        
        if (cursor.moveToFirst()) {
            do {
                ScheduleItem schedule = new ScheduleItem();
                schedule.setId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))));
                schedule.setSubjectName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBJECT_NAME)));
                
                String daysStr = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DAYS_OF_WEEK));
                List<String> days = new ArrayList<>();
                if (!daysStr.isEmpty()) {
                    String[] daysArray = daysStr.split(",");
                    for (String day : daysArray) {
                        days.add(day.trim());
                    }
                }
                schedule.setDaysOfWeek(days);
                
                schedule.setStartTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_START_TIME)));
                schedule.setEndTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_END_TIME)));
                schedule.setTeacher(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEACHER)));
                schedule.setRoom(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM)));
                
                schedules.add(schedule);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return schedules;
    }
    
    // Get a single schedule by ID
    public ScheduleItem getScheduleById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        ScheduleItem schedule = null;
        
        Cursor cursor = db.query(TABLE_SCHEDULES, null, COLUMN_ID + " = ?", 
                new String[]{id}, null, null, null);
        
        if (cursor.moveToFirst()) {
            schedule = new ScheduleItem();
            schedule.setId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))));
            schedule.setSubjectName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBJECT_NAME)));
            
            String daysStr = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DAYS_OF_WEEK));
            List<String> days = new ArrayList<>();
            if (!daysStr.isEmpty()) {
                String[] daysArray = daysStr.split(",");
                for (String day : daysArray) {
                    days.add(day.trim());
                }
            }
            schedule.setDaysOfWeek(days);
            
            schedule.setStartTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_START_TIME)));
            schedule.setEndTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_END_TIME)));
            schedule.setTeacher(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEACHER)));
            schedule.setRoom(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM)));
        }
        
        cursor.close();
        db.close();
        return schedule;
    }
    
    // Update a schedule
    public int updateSchedule(ScheduleItem schedule) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_SUBJECT_NAME, schedule.getSubjectName());
        values.put(COLUMN_START_TIME, schedule.getStartTime());
        values.put(COLUMN_END_TIME, schedule.getEndTime());
        values.put(COLUMN_TEACHER, schedule.getTeacher());
        values.put(COLUMN_ROOM, schedule.getRoom());
        
        // Convert days list to comma-separated string
        StringBuilder daysBuilder = new StringBuilder();
        for (int i = 0; i < schedule.getDaysOfWeek().size(); i++) {
            if (i > 0) daysBuilder.append(",");
            daysBuilder.append(schedule.getDaysOfWeek().get(i));
        }
        values.put(COLUMN_DAYS_OF_WEEK, daysBuilder.toString());
        
        int rowsAffected = db.update(TABLE_SCHEDULES, values, COLUMN_ID + " = ?", 
                new String[]{schedule.getId()});
        db.close();
        return rowsAffected;
    }
    
    // Delete a schedule
    public int deleteSchedule(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_SCHEDULES, COLUMN_ID + " = ?", new String[]{id});
        db.close();
        return rowsAffected;
    }
    
    // Delete all schedules
    public void deleteAllSchedules() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SCHEDULES, null, null);
        db.close();
    }
}

