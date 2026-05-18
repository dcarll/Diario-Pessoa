package com.diariopessoal.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;
import com.diariopessoal.database.Event;
import com.diariopessoal.database.Note;
import com.diariopessoal.database.Task;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CalendarItemsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_TASK  = 0;
    private static final int TYPE_EVENT = 1;
    private static final int TYPE_NOTE  = 2;

    public interface OnItemActionListener {
        void onTaskToggle(Task task, boolean done);
        void onEdit(Object item);
        void onDelete(Object item);
    }

    private final Context context;
    private final List<Object> items = new ArrayList<>();
    private final OnItemActionListener listener;

    public CalendarItemsAdapter(Context ctx, OnItemActionListener listener) {
        this.context = ctx;
        this.listener = listener;
    }

    public void setData(List<Task> tasks, List<Event> events, List<Note> notes) {
        items.clear();
        if (tasks != null) items.addAll(tasks);
        if (events != null) items.addAll(events);
        if (notes != null) items.addAll(notes);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        Object item = items.get(position);
        if (item instanceof Task) return TYPE_TASK;
        if (item instanceof Event) return TYPE_EVENT;
        if (item instanceof Note) return TYPE_NOTE;
        return -1;
    }

    @NonNull @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case TYPE_TASK:
                return new TaskViewHolder(inflater.inflate(R.layout.item_task, parent, false));
            case TYPE_EVENT:
                return new EventViewHolder(inflater.inflate(R.layout.item_event, parent, false));
            case TYPE_NOTE:
                return new NoteViewHolder(inflater.inflate(R.layout.item_note, parent, false));
            default:
                throw new IllegalArgumentException("Unknown view type");
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = items.get(position);
        if (holder instanceof TaskViewHolder) {
            bindTask((TaskViewHolder) holder, (Task) item);
        } else if (holder instanceof EventViewHolder) {
            bindEvent((EventViewHolder) holder, (Event) item);
        } else if (holder instanceof NoteViewHolder) {
            bindNote((NoteViewHolder) holder, (Note) item);
        }
    }

    private void bindTask(TaskViewHolder h, Task task) {
        h.tvTitle.setText(task.getTitle());
        h.tvDesc.setText(task.getDescription());
        h.tvDateTime.setText(task.getDate() + ", " + task.getTime());
        h.cbDone.setChecked(task.isCompleted());

        int barColor;
        switch (task.getPriority() == null ? "" : task.getPriority()) {
            case "Alta":   barColor = Color.parseColor("#FF5252"); break;
            case "Média":  barColor = Color.parseColor("#FFB300"); break;
            default:       barColor = Color.parseColor("#00E676"); break;
        }
        h.priorityBar.setBackgroundColor(barColor);
        h.tvPriorityBadge.setText(task.getPriority() != null ? task.getPriority().toUpperCase() : "BAIXA");
        h.tvPriorityBadge.getBackground().setTint(barColor);

        if (task.isCompleted()) {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            h.tvDesc.setPaintFlags(h.tvDesc.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            h.itemView.setAlpha(0.6f);
        } else {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            h.tvDesc.setPaintFlags(h.tvDesc.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            h.itemView.setAlpha(1.0f);
        }

        h.cbDone.setOnCheckedChangeListener((btn, checked) -> listener.onTaskToggle(task, checked));
        h.itemView.setOnClickListener(v -> listener.onEdit(task));
        h.itemView.setOnLongClickListener(v -> {
            listener.onDelete(task);
            return true;
        });
    }

    private void bindEvent(EventViewHolder h, Event event) {
        h.tvTitle.setText(event.getTitle());
        h.tvTime.setText(event.getTime());
        if (h.tvCategory != null) {
            h.tvCategory.setText(event.getCategory());
            h.tvCategory.setVisibility(event.getCategory() != null && !event.getCategory().isEmpty() ? View.VISIBLE : View.GONE);
        }
        
        h.itemView.setOnClickListener(v -> listener.onEdit(event));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(event));
        h.itemView.setOnLongClickListener(v -> {
            listener.onDelete(event);
            return true;
        });
    }

    private void bindNote(NoteViewHolder h, Note note) {
        h.tvTitle.setText(note.getTitle());
        h.tvContent.setText(note.getContent());
        h.tvDate.setText(note.getDate());
        
        if (note.getAudioPaths() != null && !note.getAudioPaths().isEmpty()) {
            h.ivAudio.setVisibility(View.VISIBLE);
        } else {
            h.ivAudio.setVisibility(View.GONE);
        }

        if (note.getImagePaths() != null && !note.getImagePaths().isEmpty()) {
            h.ivImage.setVisibility(View.VISIBLE);
        } else {
            h.ivImage.setVisibility(View.GONE);
        }
        
        try {
            h.cardNote.setCardBackgroundColor(Color.parseColor(note.getColor()));
        } catch (Exception e) {
            h.cardNote.setCardBackgroundColor(Color.WHITE);
        }
        
        h.btnFavorite.setImageResource(note.isFavorite() ? android.R.drawable.btn_star_big_on : R.drawable.ic_star_outline);
        if (note.isFavorite()) h.btnFavorite.setColorFilter(Color.parseColor("#FFD600"));
        else h.btnFavorite.setColorFilter(null);
        
        h.btnDelete.setOnClickListener(v -> listener.onDelete(note));
        h.itemView.setOnClickListener(v -> listener.onEdit(note));
        h.itemView.setOnLongClickListener(v -> {
            listener.onDelete(note);
            return true;
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        View priorityBar;
        TextView tvTitle, tvDesc, tvPriorityBadge, tvDateTime;
        CheckBox cbDone;
        TaskViewHolder(View v) {
            super(v);
            priorityBar = v.findViewById(R.id.view_priority_indicator);
            tvTitle = v.findViewById(R.id.tv_task_title);
            tvDesc = v.findViewById(R.id.tv_task_desc);
            tvPriorityBadge = v.findViewById(R.id.tv_task_priority_badge);
            tvDateTime = v.findViewById(R.id.tv_task_datetime);
            cbDone = v.findViewById(R.id.cb_task_done);
        }
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime, tvCategory;
        View btnDelete;
        EventViewHolder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tv_event_title);
            tvTime = v.findViewById(R.id.tv_event_time);
            tvCategory = v.findViewById(R.id.tv_event_repeat); // Usando tv_event_repeat como categoria no adapter
            btnDelete = v.findViewById(R.id.btn_delete_event);
        }
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardNote;
        TextView tvTitle, tvContent, tvDate;
        ImageButton btnFavorite;
        View btnDelete;
        android.widget.ImageView ivAudio, ivImage;
        NoteViewHolder(View v) {
            super(v);
            cardNote = (MaterialCardView) v;
            tvTitle = v.findViewById(R.id.tv_note_title);
            tvContent = v.findViewById(R.id.tv_note_content);
            tvDate = v.findViewById(R.id.tv_note_date);
            btnFavorite = v.findViewById(R.id.btn_note_favorite);
            btnDelete = v.findViewById(R.id.btn_delete_note);
            ivAudio = v.findViewById(R.id.iv_audio_indicator);
            ivImage = v.findViewById(R.id.iv_image_indicator);
        }
    }
}
