package com.diariopessoal.database;

import java.io.Serializable;

public class Event implements Serializable {
    private int id;
    private String title;
    private String description;
    private String category;
    private String date;
    private String time;
    private int reminder;       // minutos antes
    private String repeatType;  // Nenhuma, Diária, Semanal, Mensal

    public Event() {}

    public Event(String title, String description, String category,
                 String date, String time, int reminder, String repeatType) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.date = date;
        this.time = time;
        this.reminder = reminder;
        this.repeatType = repeatType;
    }

    // Getters e Setters
    public int getId()                     { return id; }
    public void setId(int id)              { this.id = id; }
    public String getTitle()               { return title; }
    public void setTitle(String t)         { this.title = t; }
    public String getDescription()         { return description; }
    public void setDescription(String d)   { this.description = d; }
    public String getCategory()            { return category; }
    public void setCategory(String c)      { this.category = c; }
    public String getDate()                { return date; }
    public void setDate(String d)          { this.date = d; }
    public String getTime()                { return time; }
    public void setTime(String t)          { this.time = t; }
    public int getReminder()               { return reminder; }
    public void setReminder(int r)         { this.reminder = r; }
    public String getRepeatType()          { return repeatType; }
    public void setRepeatType(String rt)   { this.repeatType = rt; }
}
