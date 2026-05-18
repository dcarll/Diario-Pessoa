package com.diariopessoal.fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;
import com.diariopessoal.adapters.CalendarItemsAdapter;
import com.diariopessoal.database.DatabaseHelper;
import com.diariopessoal.database.Event;
import com.diariopessoal.database.Note;
import com.diariopessoal.database.Task;
import com.diariopessoal.utils.EventDecorator;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CalendarFragment extends Fragment {

    private RecyclerView rvDayItems;
    private TextView tvMonthYear;
    private MaterialCalendarView calendarView;
    private CalendarDay selectedDay;
    private DatabaseHelper db;
    private CalendarItemsAdapter adapter;

    private final BroadcastReceiver noteSavedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            loadDayItems();
        }
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = DatabaseHelper.getInstance(requireContext());
        selectedDay = CalendarDay.today();

        tvMonthYear  = view.findViewById(R.id.tv_month_year);
        calendarView = view.findViewById(R.id.calendarView);
        rvDayItems   = view.findViewById(R.id.rv_day_items);
        rvDayItems.setLayoutManager(new LinearLayoutManager(requireContext()));

        setupAdapter();
        setupCalendar();

        tvMonthYear.setOnClickListener(v -> showMonthYearPicker());

        view.findViewById(R.id.btn_prev_month).setOnClickListener(v -> calendarView.goToPrevious());
        view.findViewById(R.id.btn_next_month).setOnClickListener(v -> calendarView.goToNext());

        applyGlobalTextColor(view);
        updateMonthText(calendarView.getCurrentDate());
        loadDayItems();
        updateDecorators();
    }

    private void applyGlobalTextColor(View root) {
        int color = com.diariopessoal.utils.AppPreferences.getTextColor(requireContext());
        tvMonthYear.setTextColor(color);
        ((TextView) root.findViewById(R.id.tv_agenda_label)).setTextColor(color);
    }

    @Override
    public void onResume() {
        super.onResume();
        androidx.core.content.ContextCompat.registerReceiver(requireContext(), noteSavedReceiver,
                new IntentFilter("com.diariopessoal.NOTE_SAVED"), androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    public void onPause() {
        super.onPause();
        requireContext().unregisterReceiver(noteSavedReceiver);
    }

    private void setupAdapter() {
        adapter = new CalendarItemsAdapter(requireContext(), new CalendarItemsAdapter.OnItemActionListener() {
            @Override
            public void onTaskToggle(Task task, boolean done) {
                db.toggleTask(task.getId(), done);
                loadDayItems();
            }

            @Override
            public void onEdit(Object item) {
                if (item instanceof Task) showTaskDetails((Task) item);
                else if (item instanceof Event) showEditEventDialog((Event) item);
                else if (item instanceof Note) showEditNoteDialog((Note) item);
            }

            @Override
            public void onDelete(Object item) {
                showDeleteConfirmation(item);
            }
        });
        rvDayItems.setAdapter(adapter);
    }

    private void showTaskDetails(Task task) {
        TaskDetailsDialog dialog = TaskDetailsDialog.newInstance(task);
        dialog.setListener(new TaskDetailsDialog.OnActionListener() {
            @Override
            public void onEdit(Task task) {
                showEditTaskDialog(task);
            }

            @Override
            public void onDelete(Task task) {
                db.deleteTask(task.getId());
                loadDayItems();
            }
        });
        dialog.show(getChildFragmentManager(), "task_details_calendar");
    }

    private void setupCalendar() {
        calendarView.setSelectionMode(MaterialCalendarView.SELECTION_MODE_SINGLE);
        calendarView.setSelectedDate(selectedDay);
        calendarView.setSelectionColor(ContextCompat.getColor(requireContext(), R.color.accent_purple));
        calendarView.setTopbarVisible(false);
        
        calendarView.setOnDateChangedListener((widget, date, selected) -> {
            selectedDay = date;
            loadDayItems();
        });

        calendarView.setOnMonthChangedListener((widget, date) -> updateMonthText(date));
    }

    private void updateMonthText(CalendarDay date) {
        SimpleDateFormat fmt = new SimpleDateFormat("MMMM yyyy", new Locale("pt", "BR"));
        String monthText = fmt.format(date.getDate());
        if (!monthText.isEmpty()) {
            monthText = monthText.substring(0, 1).toUpperCase() + monthText.substring(1);
        }
        tvMonthYear.setText(monthText);
    }

    private void loadDayItems() {
        if (!isAdded() || getContext() == null) return;
        
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String dateStr = fmt.format(selectedDay.getDate());

        List<Task> tasks = db.getTasksByDate(dateStr);
        List<Event> events = db.getEventsByDate(dateStr);
        List<Note> notes = db.getNotesByDate(dateStr);

        adapter.setData(tasks, events, notes);
        updateDecorators();
    }

    private void updateDecorators() {
        if (!isAdded() || getContext() == null) return;

        Set<String> datesWithContent = db.getDatesWithContent();
        Set<CalendarDay> calendarDays = new HashSet<>();
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        for (String dateStr : datesWithContent) {
            try {
                java.util.Date date = fmt.parse(dateStr);
                if (date != null) {
                    calendarDays.add(CalendarDay.from(date));
                }
            } catch (Exception ignored) {}
        }

        calendarView.removeDecorators();
        calendarView.addDecorator(new EventDecorator(
            ContextCompat.getColor(requireContext(), R.color.accent_purple),
            calendarDays
        ));
    }

    private void showDeleteConfirmation(Object item) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Apagar Item")
                .setMessage("Tem certeza que deseja apagar este item?")
                .setPositiveButton("Apagar", (dialog, which) -> {
                    if (item instanceof Task) db.deleteTask(((Task) item).getId());
                    else if (item instanceof Event) db.deleteEvent(((Event) item).getId());
                    else if (item instanceof Note) {
                        db.deleteNote(((Note) item).getId());
                        // Notificar outras telas (como a de Anotações)
                        android.content.Intent intent = new android.content.Intent("com.diariopessoal.NOTE_SAVED");
                        intent.setPackage(requireContext().getPackageName());
                        requireContext().sendBroadcast(intent);
                    }
                    loadDayItems();
                    Toast.makeText(getContext(), "Item apagado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showEditTaskDialog(Task task) {
        TasksFragment.AddTaskDialog dialog = TasksFragment.AddTaskDialog.newInstance(task, null);
        dialog.setListener(updated -> {
            db.updateTask(updated);
            loadDayItems();
        });
        dialog.show(getChildFragmentManager(), "edit_task_calendar");
    }

    private void showEditEventDialog(Event event) {
        EventsFragment.AddEventDialog dialog = EventsFragment.AddEventDialog.newInstance(event, null);
        dialog.setListener(updated -> {
            db.updateEvent(updated);
            loadDayItems();
        });
        dialog.show(getChildFragmentManager(), "edit_event_calendar");
    }

    private void showEditNoteDialog(Note note) {
        android.content.Intent intent = new android.content.Intent(requireContext(), com.diariopessoal.QuickNoteActivity.class);
        intent.putExtra("existing_note", note);
        startActivity(intent);
    }

    public void resetToToday() {
        selectedDay = CalendarDay.today();
        if (calendarView != null) {
            calendarView.setCurrentDate(selectedDay);
            calendarView.setSelectedDate(selectedDay);
            updateMonthText(selectedDay);
            loadDayItems();
        }
    }

    public void showAddOptionsDialog() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog = 
            new com.google.android.material.bottomsheet.BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_calendar_options, null);
        dialog.setContentView(view);

        view.findViewById(R.id.btn_add_task).setOnClickListener(v -> {
            dialog.dismiss();
            showAddTaskWithDate();
        });

        view.findViewById(R.id.btn_add_event).setOnClickListener(v -> {
            dialog.dismiss();
            showAddEventWithDate();
        });

        view.findViewById(R.id.btn_add_quick_note).setOnClickListener(v -> {
            dialog.dismiss();
            android.content.Intent intent = new android.content.Intent(requireContext(), com.diariopessoal.QuickNoteActivity.class);
            intent.putExtra("preselected_date", getFormattedSelectedDate());
            startActivity(intent);
        });

        dialog.show();
    }

    private void showAddTaskWithDate() {
        String dateStr = getFormattedSelectedDate();
        TasksFragment.AddTaskDialog dialog = TasksFragment.AddTaskDialog.newInstance(null, dateStr);
        dialog.setListener(task -> {
            long id = db.addTask(task);
            task.setId((int) id);
            if (task.isReminderActive()) scheduleTaskReminder(task);
            loadDayItems();
        });
        dialog.show(getChildFragmentManager(), "add_task_calendar");
    }

    private void showAddEventWithDate() {
        String dateStr = getFormattedSelectedDate();
        EventsFragment.AddEventDialog dialog = EventsFragment.AddEventDialog.newInstance(null, dateStr);
        dialog.setListener(event -> {
            long id = db.addEvent(event);
            event.setId((int) id);
            if (event.getReminder() != -1) scheduleEventReminder(event);
            loadDayItems();
        });
        dialog.show(getChildFragmentManager(), "add_event_calendar");
    }

    private void scheduleTaskReminder(Task task) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            java.util.Date date = sdf.parse(task.getDate() + " " + task.getTime());
            if (date == null) return;
            long baseTime = date.getTime();
            if (task.isReminderOneHour()) com.diariopessoal.services.ReminderReceiver.schedule(requireContext(), task.getId() + 1000, "Tarefa: " + task.getTitle(), "Falta 1 hora!", baseTime - (60 * 60 * 1000));
            if (task.isReminderOneDay()) com.diariopessoal.services.ReminderReceiver.schedule(requireContext(), task.getId() + 2000, "Tarefa: " + task.getTitle(), "Falta 1 dia!", baseTime - (24 * 60 * 60 * 1000));
            com.diariopessoal.services.ReminderReceiver.schedule(requireContext(), task.getId(), "Tarefa Agora: " + task.getTitle(), task.getDescription(), baseTime);
        } catch (Exception ignored) {}
    }

    private void scheduleEventReminder(Event event) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            java.util.Date date = sdf.parse(event.getDate() + " " + event.getTime());
            if (date == null) return;
            com.diariopessoal.services.ReminderReceiver.schedule(requireContext(), event.getId(), "Evento: " + event.getTitle(), "Começa em breve!", date.getTime() - (event.getReminder() * 60 * 1000L));
        } catch (Exception ignored) {}
    }

    private String getFormattedSelectedDate() {
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return fmt.format(selectedDay.getDate());
    }

    private void showMonthYearPicker() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_month_year_picker, null);
        builder.setView(view);

        android.widget.NumberPicker monthPicker = view.findViewById(R.id.picker_month);
        android.widget.NumberPicker yearPicker = view.findViewById(R.id.picker_year);
        android.widget.Button btnConfirm = view.findViewById(R.id.btn_confirm);

        String[] months = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", 
                          "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
        
        monthPicker.setMinValue(0);
        monthPicker.setMaxValue(11);
        monthPicker.setDisplayedValues(months);
        monthPicker.setValue(calendarView.getCurrentDate().getMonth() - 1);

        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        yearPicker.setMinValue(currentYear - 50);
        yearPicker.setMaxValue(currentYear + 50);
        yearPicker.setValue(calendarView.getCurrentDate().getYear());

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnConfirm.setOnClickListener(v -> {
            int selectedMonth = monthPicker.getValue() + 1;
            int selectedYear = yearPicker.getValue();
            
            CalendarDay newDate = CalendarDay.from(selectedYear, selectedMonth, 1);
            calendarView.setCurrentDate(newDate);
            updateMonthText(newDate);
            dialog.dismiss();
        });

        dialog.show();
    }
}
