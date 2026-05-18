package com.diariopessoal.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;
import com.diariopessoal.database.Event;

import java.util.List;
import java.util.Objects;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    public interface OnEditListener   { void onEdit(Event event); }
    public interface OnDeleteListener { void onDelete(Event event); }

    private final Context context;
    private final List<Event> events;
    private final OnEditListener   editListener;
    private final OnDeleteListener deleteListener;

    public EventAdapter(Context ctx, List<Event> events,
                        OnEditListener edit, OnDeleteListener delete) {
        this.context        = ctx;
        this.events         = events;
        this.editListener   = edit;
        this.deleteListener = delete;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Event event = events.get(pos);

        // Extrair dia e mês da data (formato dd/MM/yyyy)
        String date = event.getDate() != null ? event.getDate() : "--/--/----";
        String[] parts = date.split("/");
        h.tvDay.setText(parts.length > 0 ? parts[0] : "--");
        h.tvMonth.setText(parts.length > 1 ? getMonthAbbr(parts[1]) : "--");

        h.tvTitle.setText(event.getTitle());
        h.tvTime.setText(event.getTime() != null ? context.getString(R.string.time_prefix, event.getTime()) : "");

        String repeat = event.getRepeatType();
        if (repeat != null && !Objects.equals(repeat, "Nenhuma")) {
            h.tvRepeat.setVisibility(View.VISIBLE);
            h.tvRepeat.setText(context.getString(R.string.repeat_prefix, repeat));
        } else {
            h.tvRepeat.setVisibility(View.GONE);
        }

        h.itemView.setOnClickListener(v -> editListener.onEdit(event));
        h.btnDelete.setOnClickListener(v -> deleteListener.onDelete(event));
    }

    private String getMonthAbbr(String month) {
        String[] months = {"Jan","Fev","Mar","Abr","Mai","Jun","Jul","Ago","Set","Out","Nov","Dez"};
        try { int m = Integer.parseInt(month); return months[m - 1]; } catch (Exception e) { return month; }
    }

    @Override
    public int getItemCount() { return events.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDay, tvMonth, tvTitle, tvTime, tvRepeat;
        ImageButton btnDelete;

        ViewHolder(@NonNull View v) {
            super(v);
            tvDay    = v.findViewById(R.id.tv_event_day);
            tvMonth  = v.findViewById(R.id.tv_event_month);
            tvTitle  = v.findViewById(R.id.tv_event_title);
            tvTime   = v.findViewById(R.id.tv_event_time);
            tvRepeat = v.findViewById(R.id.tv_event_repeat);
            btnDelete  = v.findViewById(R.id.btn_delete_event);
        }
    }
}
