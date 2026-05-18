package com.diariopessoal.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;
import com.diariopessoal.database.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    public interface OnToggleListener  { void onToggle(Task task, boolean done); }
    public interface OnEditListener    { void onEdit(Task task); }
    public interface OnDeleteListener  { void onDelete(Task task); }

    private final Context context;
    private final List<Task> tasks;
    private final OnToggleListener toggleListener;
    private final OnEditListener   editListener;
    private final OnDeleteListener deleteListener;

    public TaskAdapter(Context ctx, List<Task> tasks,
                       OnToggleListener toggle, OnEditListener edit, OnDeleteListener delete) {
        this.context        = ctx;
        this.tasks          = tasks;
        this.toggleListener = toggle;
        this.editListener   = edit;
        this.deleteListener = delete;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Task task = tasks.get(pos);

        h.tvTitle.setText(task.getTitle());
        h.tvDesc.setText(task.getDescription());
        h.tvDateTime.setText(task.getDate() + ", " + task.getTime());
        h.cbDone.setChecked(task.isCompleted());

        // Cor da barra de prioridade e badge
        int priorityColor;
        switch (task.getPriority() == null ? "" : task.getPriority()) {
            case "Alta":   priorityColor = Color.parseColor("#FF5252"); break;
            case "Média":  priorityColor = Color.parseColor("#FFB300"); break;
            default:       priorityColor = Color.parseColor("#00E676"); break;
        }
        h.viewPriorityIndicator.setBackgroundColor(priorityColor);
        h.tvPriorityBadge.setText(task.getPriority() != null ? task.getPriority().toUpperCase() : "BAIXA");
        h.tvPriorityBadge.getBackground().setTint(priorityColor);

        // Strike-through se concluída
        if (task.isCompleted()) {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            h.tvDesc.setPaintFlags(h.tvDesc.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            h.itemView.setAlpha(0.6f);
        } else {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            h.tvDesc.setPaintFlags(h.tvDesc.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            h.itemView.setAlpha(1.0f);
        }

        h.cbDone.setOnCheckedChangeListener((btn, checked) -> toggleListener.onToggle(task, checked));
        h.itemView.setOnClickListener(v -> editListener.onEdit(task));
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View viewPriorityIndicator;
        TextView tvTitle, tvDesc, tvPriorityBadge, tvDateTime;
        CheckBox cbDone;

        ViewHolder(@NonNull View v) {
            super(v);
            viewPriorityIndicator = v.findViewById(R.id.view_priority_indicator);
            tvTitle     = v.findViewById(R.id.tv_task_title);
            tvDesc      = v.findViewById(R.id.tv_task_desc);
            tvPriorityBadge = v.findViewById(R.id.tv_task_priority_badge);
            tvDateTime  = v.findViewById(R.id.tv_task_datetime);
            cbDone      = v.findViewById(R.id.cb_task_done);
        }
    }
}
