package com.diariopessoal.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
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
import com.diariopessoal.adapters.TaskAdapter;
import com.diariopessoal.database.DatabaseHelper;
import com.diariopessoal.database.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class TasksFragment extends Fragment {

    private RecyclerView rvTasks;
    private LinearLayout llEmpty;
    private DatabaseHelper db;
    private List<Task> taskList = new ArrayList<>();
    private String activeCategory = null;

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_tasks, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        super.onViewCreated(view, s);
        db = DatabaseHelper.getInstance(requireContext());
        rvTasks = view.findViewById(R.id.rv_tasks);
        llEmpty = view.findViewById(R.id.ll_empty);

        rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        setupTabLayout(view);
        applyGlobalTextColor(view);
        loadTasks();
    }

    private void applyGlobalTextColor(View view) {
        int color = com.diariopessoal.utils.AppPreferences.getTextColor(requireContext());
        TextView tvEmpty = view.findViewById(R.id.tv_tasks_empty_label);
        if (tvEmpty != null) tvEmpty.setTextColor(color);
    }

    private void setupTabLayout(View view) {
        com.google.android.material.tabs.TabLayout tabLayout = view.findViewById(R.id.tabs_categories);
        if (tabLayout == null) return;

        tabLayout.removeAllTabs();
        tabLayout.addTab(tabLayout.newTab().setText("Todos").setTag(null));
        
        String[] cats = getResources().getStringArray(R.array.task_categories);
        for (String cat : cats) {
            tabLayout.addTab(tabLayout.newTab().setText(cat).setTag(cat));
        }

        tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                activeCategory = (String) tab.getTag();
                loadTasks();
            }
            @Override public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
            @Override public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });
    }

    private void loadTasks() {
        if (!isAdded()) return;
        taskList = db.getAllTasks();
        if (activeCategory != null) {
            List<Task> filtered = new ArrayList<>();
            for (Task t : taskList) if (Objects.equals(activeCategory, t.getCategory())) filtered.add(t);
            taskList = filtered;
        }
        refreshAdapter();
    }

    public void search(String query) {
        if (!isAdded()) return;
        if (query.isEmpty()) { loadTasks(); return; }
        taskList = db.searchTasks(query);
        refreshAdapter();
    }

    private void refreshAdapter() {
        if (llEmpty == null || rvTasks == null) return;
        llEmpty.setVisibility(taskList.isEmpty() ? View.VISIBLE : View.GONE);
        rvTasks.setVisibility(taskList.isEmpty() ? View.GONE : View.VISIBLE);
        TaskAdapter adapter = new TaskAdapter(requireContext(), taskList,
            (task, done) -> db.toggleTask(task.getId(), done),
            this::showTaskDetails,
            task -> { db.deleteTask(task.getId()); loadTasks(); });
        rvTasks.setAdapter(adapter);
    }

    private void showTaskDetails(Task task) {
        TaskDetailsDialog dialog = TaskDetailsDialog.newInstance(task);
        dialog.setListener(new TaskDetailsDialog.OnActionListener() {
            @Override
            public void onEdit(Task task) {
                showEditDialog(task);
            }

            @Override
            public void onDelete(Task task) {
                db.deleteTask(task.getId());
                loadTasks();
            }
        });
        dialog.show(getChildFragmentManager(), "task_details");
    }

    public void showAddDialog() {
        showAddDialog(null);
    }

    public void showAddDialog(String defaultDate) {
        AddTaskDialog dialog = AddTaskDialog.newInstance(null, defaultDate);
        dialog.setListener(task -> {
            long id = db.addTask(task);
            task.setId((int) id);
            if (task.isReminderActive()) scheduleReminder(task);
            loadTasks();
        });
        dialog.show(getChildFragmentManager(), "add_task");
    }

    private void showEditDialog(Task task) {
        AddTaskDialog dialog = AddTaskDialog.newInstance(task, null);
        dialog.setListener(updated -> {
            db.updateTask(updated);
            com.diariopessoal.services.ReminderReceiver.cancel(requireContext(), updated.getId());
            if (updated.isReminderActive()) scheduleReminder(updated);
            loadTasks();
        });
        dialog.show(getChildFragmentManager(), "edit_task");
    }

    private void scheduleReminder(Task task) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            Date date = sdf.parse(task.getDate() + " " + task.getTime());
            if (date == null) return;
            long baseTime = date.getTime();

            if (task.isReminderOneHour()) {
                com.diariopessoal.services.ReminderReceiver.schedule(requireContext(), task.getId() + 1000, 
                    "Tarefa: " + task.getTitle(), "Falta 1 hora!", baseTime - (60 * 60 * 1000));
            }
            if (task.isReminderOneDay()) {
                com.diariopessoal.services.ReminderReceiver.schedule(requireContext(), task.getId() + 2000, 
                    "Tarefa: " + task.getTitle(), "Falta 1 dia!", baseTime - (24 * 60 * 60 * 1000));
            }
            if (task.getReminderCustomMin() > 0) {
                com.diariopessoal.services.ReminderReceiver.schedule(requireContext(), task.getId() + 3000, 
                    "Tarefa: " + task.getTitle(), "Lembrete personalizado!", baseTime - (task.getReminderCustomMin() * 60 * 1000L));
            }
            // Lembrete no horário
            com.diariopessoal.services.ReminderReceiver.schedule(requireContext(), task.getId(), 
                "Tarefa Agora: " + task.getTitle(), task.getDescription(), baseTime);

        } catch (Exception e) { e.printStackTrace(); }
    }

    // ===== Responsive Dialog =====
    public static class AddTaskDialog extends DialogFragment {
        public interface OnSaveListener { void onSave(Task task); }
        
        private static final String ARG_EXISTING_TASK = "existing_task";
        private static final String ARG_PRESELECTED_DATE = "preselected_date";
        
        private Task existingTask;
        private String preselectedDate;
        private OnSaveListener listener;

        public AddTaskDialog() {
            // Obrigatório para DialogFragment
        }

        public static AddTaskDialog newInstance(Task existing, String preselectedDate) {
            AddTaskDialog fragment = new AddTaskDialog();
            Bundle args = new Bundle();
            if (existing != null) args.putSerializable(ARG_EXISTING_TASK, existing);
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
                existingTask = (Task) getArguments().getSerializable(ARG_EXISTING_TASK);
                preselectedDate = getArguments().getString(ARG_PRESELECTED_DATE);
            }
        }

        @Nullable @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle s) {
            return inflater.inflate(R.layout.dialog_add_task, container, false);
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
            ChipGroup cgPriority = view.findViewById(R.id.cg_priority);
            
            MaterialSwitch swReminder = view.findViewById(R.id.switch_reminder);
            LinearLayout layoutRemOptions = view.findViewById(R.id.layout_reminder_options);
            CheckBox cb1h = view.findViewById(R.id.cb_rem_1h);
            CheckBox cb1d = view.findViewById(R.id.cb_rem_1d);
            EditText etCustomRem = view.findViewById(R.id.et_custom_rem_value);

            swReminder.setOnCheckedChangeListener((btn, checked) -> 
                layoutRemOptions.setVisibility(checked ? View.VISIBLE : View.GONE));

            if (existingTask != null) {
                etTitle.setText(existingTask.getTitle());
                etDesc.setText(existingTask.getDescription());
                tvDate.setText(existingTask.getDate());
                tvTime.setText(existingTask.getTime());
                setChipSelectedByText(cgCategory, existingTask.getCategory());
                setChipSelectedByText(cgPriority, existingTask.getPriority());
                
                swReminder.setChecked(existingTask.isReminderActive());
                cb1h.setChecked(existingTask.isReminderOneHour());
                cb1d.setChecked(existingTask.isReminderOneDay());
                if (existingTask.getReminderCustomMin() != -1) {
                    // Valor armazenado no banco como minutos, converter para dias para exibição
                    int days = existingTask.getReminderCustomMin() / (24 * 60);
                    etCustomRem.setText(String.valueOf(days));
                }
            } else {
                SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                String dateToShow = preselectedDate != null ? preselectedDate : fmt.format(Calendar.getInstance().getTime());
                tvDate.setText(dateToShow);
                tvTime.setText("09:00");
                if (cgCategory != null && cgCategory.getChildCount() > 0) ((Chip)cgCategory.getChildAt(0)).setChecked(true);
                if (cgPriority != null && cgPriority.getChildCount() > 0) ((Chip)cgPriority.getChildAt(0)).setChecked(true);
            }

            view.findViewById(R.id.container_date).setOnClickListener(v -> showDatePicker(tvDate));
            view.findViewById(R.id.container_time).setOnClickListener(v -> showTimePicker(tvTime));

            view.findViewById(R.id.btn_save).setOnClickListener(v -> {
                String title = etTitle.getText().toString().trim();
                if (title.isEmpty()) { Toast.makeText(requireContext(), "Informe um título", Toast.LENGTH_SHORT).show(); return; }
                
                Task task = existingTask != null ? existingTask : new Task();
                task.setTitle(title);
                task.setDescription(etDesc.getText().toString());
                task.setCategory(getSelectedChipText(cgCategory));
                task.setPriority(getSelectedChipText(cgPriority));
                task.setDate(tvDate.getText().toString());
                task.setTime(tvTime.getText().toString());
                
                // Lembretes
                task.setReminderActive(swReminder.isChecked());
                task.setReminderOneHour(cb1h.isChecked());
                task.setReminderOneDay(cb1d.isChecked());
                String customVal = etCustomRem.getText().toString().trim();
                if (customVal.isEmpty()) {
                    task.setReminderCustomMin(-1);
                } else {
                    // Valor inserido em dias, converter para minutos para armazenar no banco
                    int days = Integer.parseInt(customVal);
                    task.setReminderCustomMin(days * 24 * 60);
                }
                
                listener.onSave(task);
                dismiss();
            });
        }

        private void showDatePicker(TextView target) {
            Calendar cal = Calendar.getInstance();
            new android.app.DatePickerDialog(requireContext(), (dp, y, m, d) ->
                target.setText(String.format(Locale.getDefault(), "%02d/%02d/%d", d, m+1, y)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        }

        private void showTimePicker(TextView target) {
            Calendar cal = Calendar.getInstance();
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

        private String getSelectedChipText(ChipGroup cg) {
            if (cg == null) return "";
            int id = cg.getCheckedChipId();
            if (id != View.NO_ID) {
                Chip chip = cg.findViewById(id);
                return chip.getText().toString();
            }
            return "";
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
