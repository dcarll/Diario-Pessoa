package com.diariopessoal.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.diariopessoal.R;
import com.diariopessoal.database.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskDetailsDialog extends DialogFragment {

    private static final String ARG_TASK = "arg_task";

    public interface OnActionListener {
        void onEdit(Task task);
        void onDelete(Task task);
    }

    private Task task;
    private OnActionListener listener;

    public TaskDetailsDialog() {
        // Obrigatório construtor vazio para DialogFragment
    }

    public static TaskDetailsDialog newInstance(Task task) {
        TaskDetailsDialog fragment = new TaskDetailsDialog();
        Bundle args = new Bundle();
        args.putSerializable(ARG_TASK, task);
        fragment.setArguments(args);
        return fragment;
    }

    public void setListener(OnActionListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            task = (Task) getArguments().getSerializable(ARG_TASK);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_task_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (task == null) {
            dismiss();
            return;
        }

        TextView tvTitle = view.findViewById(R.id.tv_task_title);
        TextView tvDesc = view.findViewById(R.id.tv_task_description);
        TextView tvCategory = view.findViewById(R.id.tv_badge_category);
        TextView tvPriority = view.findViewById(R.id.tv_badge_priority);
        TextView tvDate = view.findViewById(R.id.tv_task_date);
        TextView tvTime = view.findViewById(R.id.tv_task_time);
        TextView tvReminders = view.findViewById(R.id.tv_reminders_list);

        tvTitle.setText(task.getTitle());
        tvDesc.setText(task.getDescription());
        tvDate.setText(task.getDate());
        tvTime.setText(task.getTime());

        // Categoria
        if (task.getCategory() != null) {
            tvCategory.setText(task.getCategory().toUpperCase());
        }
        
        // Prioridade
        if (task.getPriority() != null) {
            tvPriority.setText(task.getPriority().toUpperCase());
            int priorityColor;
            switch (task.getPriority()) {
                case "Alta": priorityColor = requireContext().getColor(R.color.priority_high); break;
                case "Média": priorityColor = requireContext().getColor(R.color.accent_yellow); break;
                default: priorityColor = requireContext().getColor(R.color.accent_green); break;
            }
            tvPriority.setTextColor(priorityColor);
        }

        // Lembretes
        if (task.isReminderActive()) {
            List<String> activeReminders = new ArrayList<>();
            if (task.isReminderOneHour()) activeReminders.add("1 hora antes");
            if (task.isReminderOneDay()) activeReminders.add("1 dia antes");
            if (task.getReminderCustomMin() != -1) {
                activeReminders.add(task.getReminderCustomMin() + " minutos antes");
            }
            
            if (activeReminders.isEmpty()) {
                tvReminders.setText("Ativo (No horário)");
            } else {
                StringBuilder sb = new StringBuilder();
                for (String r : activeReminders) sb.append("• ").append(r).append("\n");
                tvReminders.setText(sb.toString().trim());
            }
        } else {
            tvReminders.setText("Nenhum lembrete configurado");
        }

        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btn_delete).setOnClickListener(v -> {
            if (listener != null) listener.onDelete(task);
            dismiss();
        });
        view.findViewById(R.id.btn_edit).setOnClickListener(v -> {
            if (listener != null) listener.onEdit(task);
            dismiss();
        });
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
