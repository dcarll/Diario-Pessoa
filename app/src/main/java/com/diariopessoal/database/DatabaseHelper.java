package com.diariopessoal.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "diario_pessoal.db";
    private static final int    DB_VERSION = 6; // Incrementado para adicionar checklist

    // Tabela Tasks
    private static final String TABLE_TASKS = "tasks";
    private static final String T_ID       = "id";
    private static final String T_TITLE    = "title";
    private static final String T_DESC     = "description";
    private static final String T_CAT      = "category";
    private static final String T_PRIORITY = "priority";
    private static final String T_DATE     = "date";
    private static final String T_TIME     = "time";
    private static final String T_DONE     = "completed";
    
    // Novos campos de Lembrete
    private static final String T_REM_ACTIVE = "reminder_active";
    private static final String T_REM_1H     = "reminder_1h";
    private static final String T_REM_1D     = "reminder_1d";
    private static final String T_REM_CUSTOM = "reminder_custom";

    // Tabela Events
    private static final String TABLE_EVENTS = "events";
    private static final String E_ID         = "id";
    private static final String E_TITLE      = "title";
    private static final String E_DESC       = "description";
    private static final String E_CAT        = "category";
    private static final String E_DATE       = "date";
    private static final String E_TIME       = "time";
    private static final String E_REMINDER   = "reminder";
    private static final String E_REPEAT     = "repeat_type";

    // Tabela Notes
    private static final String TABLE_NOTES = "notes";
    private static final String N_ID        = "id";
    private static final String N_TITLE     = "title";
    private static final String N_CONTENT   = "content";
    private static final String N_CAT       = "category";
    private static final String N_COLOR     = "color";
    private static final String N_FAV       = "favorite";
    private static final String N_DATE      = "date";
    private static final String N_TIME      = "time";
    private static final String N_AUDIO     = "audio_path";
    private static final String N_IMAGE     = "image_paths";
    private static final String N_CHECKLIST = "checklist";

    // Singleton
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context ctx) {
        if (instance == null) instance = new DatabaseHelper(ctx.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_TASKS + " (" +
            T_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            T_TITLE    + " TEXT NOT NULL," +
            T_DESC     + " TEXT," +
            T_CAT      + " TEXT," +
            T_PRIORITY + " TEXT," +
            T_DATE     + " TEXT," +
            T_TIME     + " TEXT," +
            T_DONE     + " INTEGER DEFAULT 0," +
            T_REM_ACTIVE + " INTEGER DEFAULT 0," +
            T_REM_1H + " INTEGER DEFAULT 0," +
            T_REM_1D + " INTEGER DEFAULT 0," +
            T_REM_CUSTOM + " INTEGER DEFAULT -1)");

        db.execSQL("CREATE TABLE " + TABLE_EVENTS + " (" +
            E_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            E_TITLE    + " TEXT NOT NULL," +
            E_DESC     + " TEXT," +
            E_CAT      + " TEXT," +
            E_DATE     + " TEXT," +
            E_TIME     + " TEXT," +
            E_REMINDER + " INTEGER DEFAULT -1," +
            E_REPEAT   + " TEXT DEFAULT 'Nenhuma')");

        db.execSQL("CREATE TABLE " + TABLE_NOTES + " (" +
            N_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            N_TITLE   + " TEXT NOT NULL," +
            N_CONTENT + " TEXT," +
            N_CAT     + " TEXT," +
            N_COLOR   + " TEXT DEFAULT '#FFD700'," +
            N_FAV     + " INTEGER DEFAULT 0," +
            N_DATE    + " TEXT," +
            N_TIME    + " TEXT," +
            N_AUDIO   + " TEXT," +
            N_IMAGE   + " TEXT," +
            N_CHECKLIST + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 6) {
            // Estratégia simples: recriar todas as tabelas para garantir compatibilidade total
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
            onCreate(db);
        }
    }

    // =================== TASKS CRUD ===================

    public long addTask(Task task) {
        ContentValues cv = new ContentValues();
        cv.put(T_TITLE, task.getTitle());
        cv.put(T_DESC, task.getDescription());
        cv.put(T_CAT, task.getCategory());
        cv.put(T_PRIORITY, task.getPriority());
        cv.put(T_DATE, task.getDate());
        cv.put(T_TIME, task.getTime());
        cv.put(T_DONE, task.getCompletedInt());
        cv.put(T_REM_ACTIVE, task.getReminderActiveInt());
        cv.put(T_REM_1H, task.getReminderOneHourInt());
        cv.put(T_REM_1D, task.getReminderOneDayInt());
        cv.put(T_REM_CUSTOM, task.getReminderCustomMin());
        return getWritableDatabase().insert(TABLE_TASKS, null, cv);
    }

    public List<Task> getAllTasks() {
        List<Task> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE_TASKS, null, null, null, null, null,
            T_DONE + " ASC, " + T_PRIORITY + " DESC, " + T_DATE + " ASC");
        if (c.moveToFirst()) do { list.add(cursorToTask(c)); } while (c.moveToNext());
        c.close();
        return list;
    }

    public List<Task> getTasksByDate(String date) {
        List<Task> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE_TASKS, null, T_DATE + "=?",
            new String[]{date}, null, null, T_DONE + " ASC");
        if (c.moveToFirst()) do { list.add(cursorToTask(c)); } while (c.moveToNext());
        c.close();
        return list;
    }

    public List<Task> searchTasks(String query) {
        List<Task> list = new ArrayList<>();
        String like = "%" + query + "%";
        Cursor c = getReadableDatabase().query(TABLE_TASKS, null,
            T_TITLE + " LIKE ? OR " + T_DESC + " LIKE ?",
            new String[]{like, like}, null, null, T_DATE + " ASC");
        if (c.moveToFirst()) do { list.add(cursorToTask(c)); } while (c.moveToNext());
        c.close();
        return list;
    }

    public int updateTask(Task task) {
        ContentValues cv = new ContentValues();
        cv.put(T_TITLE, task.getTitle());
        cv.put(T_DESC, task.getDescription());
        cv.put(T_CAT, task.getCategory());
        cv.put(T_PRIORITY, task.getPriority());
        cv.put(T_DATE, task.getDate());
        cv.put(T_TIME, task.getTime());
        cv.put(T_DONE, task.getCompletedInt());
        cv.put(T_REM_ACTIVE, task.getReminderActiveInt());
        cv.put(T_REM_1H, task.getReminderOneHourInt());
        cv.put(T_REM_1D, task.getReminderOneDayInt());
        cv.put(T_REM_CUSTOM, task.getReminderCustomMin());
        return getWritableDatabase().update(TABLE_TASKS, cv, T_ID + "=?",
            new String[]{String.valueOf(task.getId())});
    }

    public int toggleTask(int id, boolean completed) {
        ContentValues cv = new ContentValues();
        cv.put(T_DONE, completed ? 1 : 0);
        return getWritableDatabase().update(TABLE_TASKS, cv, T_ID + "=?",
            new String[]{String.valueOf(id)});
    }

    public void deleteTask(int id) {
        getWritableDatabase().delete(TABLE_TASKS, T_ID + "=?",
            new String[]{String.valueOf(id)});
    }

    private Task cursorToTask(Cursor c) {
        Task t = new Task();
        t.setId(c.getInt(c.getColumnIndexOrThrow(T_ID)));
        t.setTitle(c.getString(c.getColumnIndexOrThrow(T_TITLE)));
        t.setDescription(c.getString(c.getColumnIndexOrThrow(T_DESC)));
        t.setCategory(c.getString(c.getColumnIndexOrThrow(T_CAT)));
        t.setPriority(c.getString(c.getColumnIndexOrThrow(T_PRIORITY)));
        t.setDate(c.getString(c.getColumnIndexOrThrow(T_DATE)));
        t.setTime(c.getString(c.getColumnIndexOrThrow(T_TIME)));
        t.setCompleted(c.getInt(c.getColumnIndexOrThrow(T_DONE)) == 1);
        t.setReminderActive(c.getInt(c.getColumnIndexOrThrow(T_REM_ACTIVE)) == 1);
        t.setReminderOneHour(c.getInt(c.getColumnIndexOrThrow(T_REM_1H)) == 1);
        t.setReminderOneDay(c.getInt(c.getColumnIndexOrThrow(T_REM_1D)) == 1);
        t.setReminderCustomMin(c.getInt(c.getColumnIndexOrThrow(T_REM_CUSTOM)));
        return t;
    }

    // =================== EVENTS CRUD ===================

    public long addEvent(Event event) {
        ContentValues cv = new ContentValues();
        cv.put(E_TITLE, event.getTitle());
        cv.put(E_DESC, event.getDescription());
        cv.put(E_CAT, event.getCategory());
        cv.put(E_DATE, event.getDate());
        cv.put(E_TIME, event.getTime());
        cv.put(E_REMINDER, event.getReminder());
        cv.put(E_REPEAT, event.getRepeatType());
        return getWritableDatabase().insert(TABLE_EVENTS, null, cv);
    }

    public List<Event> getAllEvents() {
        List<Event> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE_EVENTS, null, null, null, null, null,
            E_DATE + " ASC, " + E_TIME + " ASC");
        if (c.moveToFirst()) do { list.add(cursorToEvent(c)); } while (c.moveToNext());
        c.close();
        return list;
    }

    public List<Event> getEventsByDate(String date) {
        List<Event> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE_EVENTS, null, E_DATE + "=?",
            new String[]{date}, null, null, E_TIME + " ASC");
        if (c.moveToFirst()) do { list.add(cursorToEvent(c)); } while (c.moveToNext());
        c.close();
        return list;
    }

    public List<Event> searchEvents(String query) {
        List<Event> list = new ArrayList<>();
        String like = "%" + query + "%";
        Cursor c = getReadableDatabase().query(TABLE_EVENTS, null,
            E_TITLE + " LIKE ? OR " + E_DESC + " LIKE ?",
            new String[]{like, like}, null, null, E_DATE + " ASC");
        if (c.moveToFirst()) do { list.add(cursorToEvent(c)); } while (c.moveToNext());
        c.close();
        return list;
    }

    public int updateEvent(Event event) {
        ContentValues cv = new ContentValues();
        cv.put(E_TITLE, event.getTitle());
        cv.put(E_DESC, event.getDescription());
        cv.put(E_CAT, event.getCategory());
        cv.put(E_DATE, event.getDate());
        cv.put(E_TIME, event.getTime());
        cv.put(E_REMINDER, event.getReminder());
        cv.put(E_REPEAT, event.getRepeatType());
        return getWritableDatabase().update(TABLE_EVENTS, cv, E_ID + "=?",
            new String[]{String.valueOf(event.getId())});
    }

    public void deleteEvent(int id) {
        getWritableDatabase().delete(TABLE_EVENTS, E_ID + "=?",
            new String[]{String.valueOf(id)});
    }

    private Event cursorToEvent(Cursor c) {
        Event e = new Event();
        e.setId(c.getInt(c.getColumnIndexOrThrow(E_ID)));
        e.setTitle(c.getString(c.getColumnIndexOrThrow(E_TITLE)));
        e.setDescription(c.getString(c.getColumnIndexOrThrow(E_DESC)));
        e.setCategory(c.getString(c.getColumnIndexOrThrow(E_CAT)));
        e.setDate(c.getString(c.getColumnIndexOrThrow(E_DATE)));
        e.setTime(c.getString(c.getColumnIndexOrThrow(E_TIME)));
        e.setReminder(c.getInt(c.getColumnIndexOrThrow(E_REMINDER)));
        e.setRepeatType(c.getString(c.getColumnIndexOrThrow(E_REPEAT)));
        return e;
    }

    // =================== NOTES CRUD ===================

    public long addNote(Note note) {
        ContentValues cv = new ContentValues();
        cv.put(N_TITLE, note.getTitle());
        cv.put(N_CONTENT, note.getContent());
        cv.put(N_CAT, note.getCategory());
        cv.put(N_COLOR, note.getColor());
        cv.put(N_FAV, note.getFavoriteInt());
        cv.put(N_DATE, note.getDate());
        cv.put(N_TIME, note.getTime());
        cv.put(N_AUDIO, note.getAudioPaths());
        cv.put(N_IMAGE, note.getImagePaths());
        cv.put(N_CHECKLIST, note.getChecklistJson());
        return getWritableDatabase().insert(TABLE_NOTES, null, cv);
    }

    public List<Note> getAllNotes() {
        List<Note> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE_NOTES, null, null, null, null, null,
            N_FAV + " DESC, " + N_DATE + " DESC");
        if (c.moveToFirst()) do { list.add(cursorToNote(c)); } while (c.moveToNext());
        c.close();
        return list;
    }

    public List<Note> getNotesByDate(String date) {
        List<Note> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE_NOTES, null, N_DATE + "=?",
            new String[]{date}, null, null, N_TIME + " ASC");
        if (c.moveToFirst()) do { list.add(cursorToNote(c)); } while (c.moveToNext());
        c.close();
        return list;
    }

    public java.util.Set<String> getDatesWithContent() {
        java.util.Set<String> dates = new java.util.HashSet<>();
        SQLiteDatabase db = getReadableDatabase();
        
        // Buscar em Tasks
        Cursor c1 = db.rawQuery("SELECT DISTINCT date FROM tasks", null);
        if (c1.moveToFirst()) do { dates.add(c1.getString(0)); } while (c1.moveToNext());
        c1.close();
        
        // Buscar em Events
        Cursor c2 = db.rawQuery("SELECT DISTINCT date FROM events", null);
        if (c2.moveToFirst()) do { dates.add(c2.getString(0)); } while (c2.moveToNext());
        c2.close();
        
        // Buscar em Notes
        Cursor c3 = db.rawQuery("SELECT DISTINCT date FROM notes", null);
        if (c3.moveToFirst()) do { dates.add(c3.getString(0)); } while (c3.moveToNext());
        c3.close();
        
        return dates;
    }

    public List<Note> searchNotes(String query) {
        List<Note> list = new ArrayList<>();
        String like = "%" + query + "%";
        Cursor c = getReadableDatabase().query(TABLE_NOTES, null,
            N_TITLE + " LIKE ? OR " + N_CONTENT + " LIKE ?",
            new String[]{like, like}, null, null, N_FAV + " DESC");
        if (c.moveToFirst()) do { list.add(cursorToNote(c)); } while (c.moveToNext());
        c.close();
        return list;
    }

    public int updateNote(Note note) {
        ContentValues cv = new ContentValues();
        cv.put(N_TITLE, note.getTitle());
        cv.put(N_CONTENT, note.getContent());
        cv.put(N_CAT, note.getCategory());
        cv.put(N_COLOR, note.getColor());
        cv.put(N_FAV, note.getFavoriteInt());
        cv.put(N_DATE, note.getDate());
        cv.put(N_TIME, note.getTime());
        cv.put(N_AUDIO, note.getAudioPaths());
        cv.put(N_IMAGE, note.getImagePaths());
        cv.put(N_CHECKLIST, note.getChecklistJson());
        return getWritableDatabase().update(TABLE_NOTES, cv, N_ID + "=?",
            new String[]{String.valueOf(note.getId())});
    }

    public int toggleFavorite(int id, boolean fav) {
        ContentValues cv = new ContentValues();
        cv.put(N_FAV, fav ? 1 : 0);
        return getWritableDatabase().update(TABLE_NOTES, cv, N_ID + "=?",
            new String[]{String.valueOf(id)});
    }

    public void deleteNote(int id) {
        getWritableDatabase().delete(TABLE_NOTES, N_ID + "=?",
            new String[]{String.valueOf(id)});
    }

    private Note cursorToNote(Cursor c) {
        Note n = new Note();
        n.setId(c.getInt(c.getColumnIndexOrThrow(N_ID)));
        n.setTitle(c.getString(c.getColumnIndexOrThrow(N_TITLE)));
        n.setContent(c.getString(c.getColumnIndexOrThrow(N_CONTENT)));
        n.setCategory(c.getString(c.getColumnIndexOrThrow(N_CAT)));
        n.setColor(c.getString(c.getColumnIndexOrThrow(N_COLOR)));
        n.setFavorite(c.getInt(c.getColumnIndexOrThrow(N_FAV)) == 1);
        n.setDate(c.getString(c.getColumnIndexOrThrow(N_DATE)));
        n.setTime(c.getString(c.getColumnIndexOrThrow(N_TIME)));
        n.setAudioPaths(c.getString(c.getColumnIndexOrThrow(N_AUDIO)));
        n.setImagePaths(c.getString(c.getColumnIndexOrThrow(N_IMAGE)));
        n.setChecklistJson(c.getString(c.getColumnIndexOrThrow(N_CHECKLIST)));
        return n;
    }
}
