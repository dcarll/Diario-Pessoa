package com.diariopessoal.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;
import com.diariopessoal.database.Note;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.ViewHolder> {

    public interface OnEditListener       { void onEdit(Note note); }
    public interface OnDeleteListener     { void onDelete(Note note); }
    public interface OnFavoriteListener   { void onFavorite(Note note, boolean fav); }

    private final Context context;
    private final List<Note> notes;
    private final OnEditListener     editListener;
    private final OnDeleteListener   deleteListener;
    private final OnFavoriteListener favListener;

    public NotesAdapter(Context ctx, List<Note> notes,
                        OnEditListener edit, OnDeleteListener delete, OnFavoriteListener fav) {
        this.context        = ctx;
        this.notes          = notes;
        this.editListener   = edit;
        this.deleteListener = delete;
        this.favListener    = fav;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_note, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Note note = notes.get(pos);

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

        // Cores vibrantes
        try {
            int cardColor = Color.parseColor(note.getColor());
            ((MaterialCardView) h.itemView).setCardBackgroundColor(cardColor);
        } catch (Exception e) {
            ((MaterialCardView) h.itemView).setCardBackgroundColor(context.getColor(R.color.note_yellow));
        }
        
        // Estrela de favorito simplificada (cor preta com alpha na imagem)
        h.btnFav.setImageResource(note.isFavorite() 
            ? android.R.drawable.btn_star_big_on 
            : R.drawable.ic_star_outline);

        h.btnFav.setOnClickListener(v -> favListener.onFavorite(note, !note.isFavorite()));
        h.btnDelete.setOnClickListener(v -> deleteListener.onDelete(note));
        h.itemView.setOnClickListener(v -> editListener.onEdit(note));
        h.itemView.setOnLongClickListener(v -> { deleteListener.onDelete(note); return true; });
    }

    @Override
    public int getItemCount() { return notes.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvCategory, tvDate;
        ImageButton btnFav, btnDelete;
        View colorDot;
        android.widget.ImageView ivAudio, ivImage;

        ViewHolder(@NonNull View v) {
            super(v);
            tvTitle    = v.findViewById(R.id.tv_note_title);
            tvContent  = v.findViewById(R.id.tv_note_content);
            tvCategory = v.findViewById(R.id.tv_note_category);
            tvDate     = v.findViewById(R.id.tv_note_date);
            btnFav     = v.findViewById(R.id.btn_note_favorite);
            btnDelete  = v.findViewById(R.id.btn_delete_note);
            colorDot   = v.findViewById(R.id.view_note_color);
            ivAudio    = v.findViewById(R.id.iv_audio_indicator);
            ivImage    = v.findViewById(R.id.iv_image_indicator);
        }
    }
}
