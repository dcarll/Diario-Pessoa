package com.diariopessoal.database;

import java.io.Serializable;

public class Note implements Serializable {
    private int id;
    private String title;
    private String content;
    private String category;
    private String color;   // hex: #FFD700, #6FC8FF, etc.
    private int favorite;   // 0 ou 1
    private String date;
    private String time;
    private String audioPaths; // Caminhos separados por ;
    private String imagePaths; // Caminhos separados por ;
    private String checklistJson; // Itens da lista em JSON

    public Note() {}

    public Note(String title, String content, String category,
                String color, int favorite, String date, String time) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.color = color;
        this.favorite = favorite;
        this.date = date;
        this.time = time;
    }

    public Note(String title, String content, String category,
                String color, int favorite, String date, String time, String audioPaths) {
        this(title, content, category, color, favorite, date, time);
        this.audioPaths = audioPaths;
    }

    // Getters e Setters
    public int getId()                   { return id; }
    public void setId(int id)            { this.id = id; }
    public String getTitle()             { return title; }
    public void setTitle(String t)       { this.title = t; }
    public String getContent()           { return content; }
    public void setContent(String c)     { this.content = c; }
    public String getCategory()          { return category; }
    public void setCategory(String c)    { this.category = c; }
    public String getColor()             { return color; }
    public void setColor(String c)       { this.color = c; }
    public boolean isFavorite()          { return favorite == 1; }
    public void setFavorite(boolean f)   { this.favorite = f ? 1 : 0; }
    public int getFavoriteInt()          { return favorite; }
    public String getDate()              { return date; }
    public void setDate(String d)        { this.date = d; }
    public String getTime()              { return time; }
    public void setTime(String t)        { this.time = t; }
    public String getAudioPaths()        { return audioPaths; }
    public void setAudioPaths(String a)  { this.audioPaths = a; }
    public String getImagePaths()        { return imagePaths; }
    public void setImagePaths(String i)  { this.imagePaths = i; }
    public String getChecklistJson()     { return checklistJson; }
    public void setChecklistJson(String c) { this.checklistJson = c; }
}
