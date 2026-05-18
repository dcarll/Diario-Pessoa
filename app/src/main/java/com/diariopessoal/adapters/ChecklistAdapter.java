package com.diariopessoal.adapters;

import android.graphics.Paint;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;
import com.diariopessoal.database.ChecklistItem;

import java.util.List;

public class ChecklistAdapter extends RecyclerView.Adapter<ChecklistAdapter.ViewHolder> {

    private List<ChecklistItem> items;
    private Runnable onChange;

    public ChecklistAdapter(List<ChecklistItem> items, Runnable onChange) {
        this.items = items;
        this.onChange = onChange;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_checklist, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChecklistItem item = items.get(position);
        
        holder.etText.removeTextChangedListener(holder.textWatcher);
        holder.etText.setText(item.getText());
        holder.cbCheck.setChecked(item.isChecked());
        
        updateStrikeThrough(holder.etText, item.isChecked());

        holder.cbCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            item.setChecked(isChecked);
            updateStrikeThrough(holder.etText, isChecked);
            onChange.run();
        });

        holder.btnRemove.setOnClickListener(v -> {
            items.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, items.size());
            onChange.run();
        });

        holder.textWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                item.setText(s.toString());
                onChange.run();
            }
            @Override public void afterTextChanged(Editable s) {}
        };
        holder.etText.addTextChangedListener(holder.textWatcher);
    }

    private void updateStrikeThrough(EditText et, boolean isChecked) {
        if (isChecked) {
            et.setPaintFlags(et.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            et.setAlpha(0.5f);
        } else {
            et.setPaintFlags(et.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            et.setAlpha(1.0f);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbCheck;
        EditText etText;
        ImageButton btnRemove;
        TextWatcher textWatcher;

        ViewHolder(@NonNull View v) {
            super(v);
            cbCheck = v.findViewById(R.id.cb_checklist);
            etText = v.findViewById(R.id.et_checklist_text);
            btnRemove = v.findViewById(R.id.btn_remove_item);
        }
    }
}
