package com.diariopessoal.database;

import java.io.Serializable;

public class Task implements Serializable {
    private int id;
    private String title;
    private String description;
    private String category;
    private String priority;
    private String date;
    private String time;
    private int completed;  // 0 = não, 1 = sim
    
    // Novos campos de Lembrete
    private int reminderActive;      // 0 = inativo, 1 = ativo
    private int reminderOneHour;    // 0 = não, 1 = sim
    private int reminderOneDay;     // 0 = não, 1 = sim
    private int reminderCustomMin;  // -1 se não houver

    public Task() {
        this.reminderActive = 0;
        this.reminderOneHour = 0;
        this.reminderOneDay = 0;
        this.reminderCustomMin = -1;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public String getCategory() { return category; }
    public void setCategory(String c) { this.category = c; }
    public String getPriority() { return priority; }
    public void setPriority(String p) { this.priority = p; }
    public String getDate() { return date; }
    public void setDate(String d) { this.date = d; }
    public String getTime() { return time; }
    public void setTime(String t) { this.time = t; }
    public boolean isCompleted() { return completed == 1; }
    public void setCompleted(boolean c) { this.completed = c ? 1 : 0; }
    public int getCompletedInt() { return completed; }

    public boolean isReminderActive() { return reminderActive == 1; }
    public void setReminderActive(boolean active) { this.reminderActive = active ? 1 : 0; }
    public int getReminderActiveInt() { return reminderActive; }

    public boolean isReminderOneHour() { return reminderOneHour == 1; }
    public void setReminderOneHour(boolean val) { this.reminderOneHour = val ? 1 : 0; }
    public int getReminderOneHourInt() { return reminderOneHour; }

    public boolean isReminderOneDay() { return reminderOneDay == 1; }
    public void setReminderOneDay(boolean val) { this.reminderOneDay = val ? 1 : 0; }
    public int getReminderOneDayInt() { return reminderOneDay; }

    public int getReminderCustomMin() { return reminderCustomMin; }
    public void setReminderCustomMin(int minutes) { this.reminderCustomMin = minutes; }
}
