package com.example.bulsu_student_handbook;

import java.io.Serializable;
import java.util.List;

public class ScheduleItem implements Serializable {
    private String subjectName;
    private List<String> daysOfWeek; // e.g., ["Monday", "Wednesday", "Friday"]
    private String startTime;
    private String endTime;
    private String teacher;
    private String room;
    private String id; // Unique identifier

    public ScheduleItem() {
        // Default constructor
    }

    public ScheduleItem(String subjectName, List<String> daysOfWeek, String startTime, 
                       String endTime, String teacher, String room) {
        this.subjectName = subjectName;
        this.daysOfWeek = daysOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.teacher = teacher;
        this.room = room;
        // ID will be set by database when saving
        this.id = null;
    }

    // Getters and Setters
    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public List<String> getDaysOfWeek() {
        return daysOfWeek;
    }

    public void setDaysOfWeek(List<String> daysOfWeek) {
        this.daysOfWeek = daysOfWeek;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}

