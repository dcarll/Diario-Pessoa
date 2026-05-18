package com.diariopessoal.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;
import com.diariopessoal.database.Event;
import com.diariopessoal.database.Note;
import com.diariopessoal.database.Task;

import java.util.ArrayList;
import java.util.List;

public class GlobalSearchAdapter extends RecyclerView.Adapter<GlobalSearchAdapter.ViewHolder> {

    public interface OnResultClickListener {
        void onClick(Object item);
    }

    private List<Object> results = new ArrayList<>();
    private OnResultClickListener listener;

    public GlobalSearchAdapter(OnResultClickListener listener) {
        this.listener = listener;
    }

    public void setResults(List<Object> results) {
        this.results = results;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_global_search, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Object item = results.get(position);
        if (item instanceof Task) {
            Task t = (Task) item;
            holder.ivIcon.setImageResource(R.drawable.ic_tasks_new);
            holder.tvTitle.setText(t.getTitle());
            holder.tvType.setText("Tarefa • " + t.getDate());
        } else if (item instanceof Event) {
            Event e = (Event) item;
            holder.ivIcon.setImageResource(R.drawable.ic_events_new);
            holder.tvTitle.setText(e.getTitle());
            holder.tvType.setText("Evento • " + e.getDate());
        } else if (item instanceof Note) {
            Note n = (Note) item;
            holder.ivIcon.setImageResource(R.drawable.ic_notes_new);
            holder.tvTitle.setText(n.getTitle());
            holder.tvType.setText("Nota • " + n.getDate());
        }
        holder.itemView.setOnClickListener(v -> listener.onClick(item));
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvTitle, tvType;

        ViewHolder(@NonNull View v) {
            super(v);
            ivIcon = v.findViewById(R.id.iv_search_icon);
            tvTitle = v.findViewById(R.id.tv_search_title);
            tvType = v.findViewById(R.id.tv_search_type);
        }
    }
}
