package com.example.helloworld.model;

public class Event {
    private int id;
    private String title;
    private String description;
    private String location;
    private long startTime;
    private long endTime;
    private String date;
    private int color;
    private boolean hasAlarm;
    private long alarmTime;

    // 构造函数
    public Event(String title, String description, long startTime, long endTime) {
        this.title = title;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.color = 0xFF2196F3; // 默认蓝色
    }

    // Getter 和 Setter 方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }

    public boolean isHasAlarm() { return hasAlarm; }
    public void setHasAlarm(boolean hasAlarm) { this.hasAlarm = hasAlarm; }

    public long getAlarmTime() { return alarmTime; }
    public void setAlarmTime(long alarmTime) { this.alarmTime = alarmTime; }
}