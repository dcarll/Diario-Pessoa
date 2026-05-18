package com.diariopessoal.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;
import com.diariopessoal.adapters.EventAdapter;
import com.diariopessoal.database.DatabaseHelper;
import com.diariopessoal.database.Event;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class EventsFragment extends Fragment {

    private RecyclerView rvEvents;
    private LinearLayout llEmpty;
    private DatabaseHelper db;
    private List<Event> eventList = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_events, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        super.onViewCreated(view, s);
        db = DatabaseHelper.getInstance(requireContext());
        rvEvents = view.findViewById(R.id.rv_events);
        llEmpty  = view.findViewById(R.id.ll_empty);
        rvEvents.setLayoutManager(new LinearLayoutManager(requireContext()));
        applyGlobalTextColor(view);
        loadEvents();
    }

    private void applyGlobalTextColor(View view) {
        int color = com.diariopessoal.utils.AppPreferences.getTextColor(requireContext());
        TextView tvEmpty = view.findViewById(R.id.tv_events_empty_label);
        if (tvEmpty != null) tvEmpty.setTextColor(color);
    }

    private void loadEvents() {
        if (!isAdded()) return;
        eventList = db.getAllEvents();
        refreshAdapter();
    }

    public void search(String query) {
        if (!isAdded()) return;
        if (query.isEmpty()) { loadEvents(); return; }
        eventList = db.searchEvents(query);
        refreshAdapter();
    }

    private void refreshAdapter() {
        if (llEmpty == null || rvEvents == null) return;
        llEmpty.setVisibility(eventList.isEmpty() ? View.VISIBLE : View.GONE);
        rvEvents.setVisibility(eventList.isEmpty() ? View.GONE : View.VISIBLE);
        EventAdapter adapter = new EventAdapter(requireContext(), eventList,
            this::showEditDialog,
            event -> { db.deleteEvent(event.getId()); loadEvents(); });
        rvEvents.setAdapter(adapter);
    }

    public void showAddDialog() {
        showAddDialog(null);
    }

    public void showAddDialog(String defaultDate) {
        AddEventDialog dialog = AddEventDialog.newInstance(null, defaultDate);
        dialog.setListener(event -> {
            long id = db.addEvent(event);
            event.setId((int) id);
            if (event.getReminder() != -1) scheduleReminder(event);
            loadEvents();
        });
        dialog.show(getChildFragmentManager(), "add_event");
    }

    private void showEditDialog(Event event) {
        AddEventDialog dialog = AddEventDialog.newInstance(event, null);
        dialog.setListener(updated -> {
            db.updateEvent(updated);
            com.diariopessoal.services.ReminderReceiver.cancel(requireContext(), updated.getId());
            if (updated.getReminder() != -1) scheduleReminder(updated);
            loadEvents();
        });
        dialog.show(getChildFragmentManager(), "edit_event");
    }

    private void scheduleReminder(Event event) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            java.util.Date date = sdf.parse(event.getDate() + " " + event.getTime());
            if (date == null) return;
            long baseTime = date.getTime();
            long triggerTime = baseTime - (event.getReminder() * 60 * 1000L);

            com.diariopessoal.services.ReminderReceiver.schedule(requireContext(), event.getId(), 
                "Evento: " + event.getTitle(), "Começa em breve!", triggerTime);
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ===== Responsive Dialog =====
    public static class AddEventDialog extends DialogFragment {
        public interface OnSaveListener { void onSave(Event event); }
        
        private static final String ARG_EXISTING_EVENT = "existing_event";
        private static final String ARG_PRESELECTED_DATE = "preselected_date";
        
        private Event existingEvent;
        private String preselectedDate;
        private OnSaveListener listener;

        public AddEventDialog() {
            // Obrigatório
        }

        public static AddEventDialog newInstance(Event existing, String preselectedDate) {
            AddEventDialog fragment = new AddEventDialog();
            Bundle args = new Bundle();
            if (existing != null) args.putSerializable(ARG_EXISTING_EVENT, existing);
            if (preselectedDate != null) args.putString(ARG_PRESELECTED_DATE, preselectedDate);
            fragment.setArguments(args);
            return fragment;
        }

        public void setListener(OnSaveListener listener) {
            this.listener = listener;
        }

        @Override
        public void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            if (getArguments() != null) {
                existingEvent = (Event) getArguments().getSerializable(ARG_EXISTING_EVENT);
                preselectedDate = getArguments().getString(ARG_PRESELECTED_DATE);
            }
        }

        @Nullable @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle s) {
            return inflater.inflate(R.layout.dialog_add_event, container, false);
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
            super.onViewCreated(view, s);
            applyTheme(view);
            EditText etTitle = view.findViewById(R.id.et_title);
            EditText etDesc  = view.findViewById(R.id.et_description);
            TextView tvDate  = view.findViewById(R.id.tv_date);
            TextView tvTime  = view.findViewById(R.id.tv_time);
            
            ChipGroup cgCategory = view.findViewById(R.id.cg_category);
            ChipGroup cgReminder = view.findViewById(R.id.cg_reminder);
            ChipGroup cgRepeat   = view.findViewById(R.id.cg_repeat);

            if (existingEvent != null) {
                etTitle.setText(existingEvent.getTitle());
                etDesc.setText(existingEvent.getDescription());
                
                // Formatar data do banco (dd/MM/yyyy) para exibição (dd MMM, yyyy)
                tvDate.setText(convertDbDateToDisplay(existingEvent.getDate()));
                tvTime.setText(existingEvent.getTime());
                
                setChipSelectedByText(cgCategory, existingEvent.getCategory());
                setChipSelectedByText(cgRepeat, existingEvent.getRepeatType());
                
                // Mapear lembrete de volta para o texto do chip
                setChipSelectedByReminderValue(cgReminder, existingEvent.getReminder());
            } else {
                SimpleDateFormat displayFmt = new SimpleDateFormat("dd MMM, yyyy", new Locale("pt", "BR"));
                String dateToShow = preselectedDate != null ? 
                    convertDbDateToDisplay(preselectedDate) : 
                    displayFmt.format(Calendar.getInstance().getTime());
                
                tvDate.setText(dateToShow);
                tvTime.setText("09:00");
                
                // Seleção padrão
                if (cgCategory != null && cgCategory.getChildCount() > 0) ((Chip)cgCategory.getChildAt(0)).setChecked(true);
                if (cgReminder != null && cgReminder.getChildCount() > 0) ((Chip)cgReminder.getChildAt(0)).setChecked(true);
                if (cgRepeat != null && cgRepeat.getChildCount() > 0) ((Chip)cgRepeat.getChildAt(0)).setChecked(true);
            }

            view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());
            
            View containerDate = view.findViewById(R.id.container_date);
            containerDate.setOnClickListener(v -> showDatePicker(tvDate));
            
            View containerTime = view.findViewById(R.id.container_time);
            containerTime.setOnClickListener(v -> showTimePicker(tvTime));

            view.findViewById(R.id.btn_cancel).setOnClickListener(v -> dismiss());
            view.findViewById(R.id.btn_save).setOnClickListener(v -> {
                String title = etTitle.getText().toString().trim();
                if (title.isEmpty()) { Toast.makeText(requireContext(), "Informe um título", Toast.LENGTH_SHORT).show(); return; }
                
                Event event = existingEvent != null ? existingEvent : new Event();
                event.setTitle(title);
                event.setDescription(etDesc.getText().toString());
                event.setCategory(getSelectedChipText(cgCategory));
                
                // Converter data de exibição de volta para o formato do banco
                event.setDate(convertDisplayDateToDb(tvDate.getText().toString()));
                event.setTime(tvTime.getText().toString());
                event.setRepeatType(getSelectedChipText(cgRepeat));
                
                // Mapear lembrete para minutos
                event.setReminder(getReminderValueFromText(getSelectedChipText(cgReminder)));
                
                listener.onSave(event);
                dismiss();
            });
        }

        private void showDatePicker(TextView target) {
            Calendar cal = Calendar.getInstance();
            // Se já tiver uma data, começar por ela
            try {
                SimpleDateFormat dbFmt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                java.util.Date current = dbFmt.parse(convertDisplayDateToDb(target.getText().toString()));
                if (current != null) cal.setTime(current);
            } catch (Exception ignored) {}

            new android.app.DatePickerDialog(requireContext(), (dp, y, m, d) -> {
                Calendar chosen = Calendar.getInstance();
                chosen.set(y, m, d);
                SimpleDateFormat displayFmt = new SimpleDateFormat("dd MMM, yyyy", new Locale("pt", "BR"));
                target.setText(displayFmt.format(chosen.getTime()));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        }

        private void showTimePicker(TextView target) {
            Calendar cal = Calendar.getInstance();
            try {
                String[] parts = target.getText().toString().split(":");
                cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
                cal.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
            } catch (Exception ignored) {}

            new android.app.TimePickerDialog(requireContext(), (tp, h, min) ->
                target.setText(String.format(Locale.getDefault(), "%02d:%02d", h, min)),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        }

        private void setChipSelectedByText(ChipGroup cg, String text) {
            if (text == null || cg == null) return;
            for (int i = 0; i < cg.getChildCount(); i++) {
                View child = cg.getChildAt(i);
                if (child instanceof Chip) {
                    Chip chip = (Chip) child;
                    if (chip.getText().toString().equalsIgnoreCase(text)) {
                        chip.setChecked(true);
                        return;
                    }
                }
            }
        }

        private void setChipSelectedByReminderValue(ChipGroup cg, int minutes) {
            String textToFind;
            if (minutes == 5) textToFind = "5 min antes";
            else if (minutes == 15) textToFind = "15 min antes";
            else if (minutes == 60) textToFind = "1 hora antes";
            else if (minutes == 1440) textToFind = "1 dia antes";
            else if (minutes == 0) textToFind = "No horário";
            else return;
            
            setChipSelectedByText(cg, textToFind);
        }

        private int getReminderValueFromText(String text) {
            if (text.contains("5 min")) return 5;
            if (text.contains("15 min")) return 15;
            if (text.contains("1 hora")) return 60;
            if (text.contains("1 dia")) return 1440;
            if (text.contains("horário")) return 0;
            return -1;
        }

        private String getSelectedChipText(ChipGroup cg) {
            if (cg == null) return "";
            int id = cg.getCheckedChipId();
            if (id != View.NO_ID) {
                Chip chip = cg.findViewById(id);
                return chip.getText().toString();
            }
            return "";
        }

        private String convertDbDateToDisplay(String dbDate) {
            try {
                SimpleDateFormat in = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                SimpleDateFormat out = new SimpleDateFormat("dd MMM, yyyy", new Locale("pt", "BR"));
                return out.format(in.parse(dbDate));
            } catch (Exception e) { return dbDate; }
        }

        private String convertDisplayDateToDb(String display) {
            try {
                SimpleDateFormat in = new SimpleDateFormat("dd MMM, yyyy", new Locale("pt", "BR"));
                SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                return out.format(in.parse(display));
            } catch (Exception e) { return display; }
        }

        private void applyTheme(View root) {
            String bgTheme = com.diariopessoal.utils.AppPreferences.getBgColor(requireContext());
            if (bgTheme.equals("DEFAULT")) {
                root.setBackgroundResource(R.drawable.bg_gradient);
            } else {
                root.setBackground(null);
                root.setBackgroundColor(android.graphics.Color.parseColor(bgTheme));
            }

            int textColor = com.diariopessoal.utils.AppPreferences.getTextColor(requireContext());
            applyTextColorToView(root, textColor);
        }

        private void applyTextColorToView(View view, int color) {
            if (view instanceof android.widget.TextView && !(view instanceof android.widget.EditText)) {
                ((android.widget.TextView) view).setTextColor(color);
            } else if (view instanceof android.view.ViewGroup) {
                android.view.ViewGroup group = (android.view.ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    applyTextColorToView(group.getChildAt(i), color);
                }
            }
        }

        @Override
        public void onStart() {
            super.onStart();
            Dialog d = getDialog();
            if (d != null && d.getWindow() != null) {
                d.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
        }
    }
}
