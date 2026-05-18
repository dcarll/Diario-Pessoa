package com.diariopessoal.adapters;

import android.media.MediaMetadataRetriever;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class AudioAdapter extends RecyclerView.Adapter<AudioAdapter.ViewHolder> {

    public interface OnAudioClickListener {
        void onAudioClick(String path);
    }

    private List<String> audioPaths;
    private OnAudioClickListener listener;

    public AudioAdapter(List<String> audioPaths, OnAudioClickListener listener) {
        this.audioPaths = audioPaths;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_audio_note, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String path = audioPaths.get(position);
        File file = new File(path);
        holder.tvName.setText("Gravação " + (position + 1));
        holder.tvDuration.setText(getDuration(path));
        holder.itemView.setOnClickListener(v -> listener.onAudioClick(path));
    }

    @Override
    public int getItemCount() {
        return audioPaths.size();
    }

    private String getDuration(String path) {
        try {
            MediaMetadataRetriever retriever = new MediaMetadataRetriever();
            retriever.setDataSource(path);
            String time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            long timeInMillis = Long.parseLong(time);
            retriever.release();
            
            int seconds = (int) (timeInMillis / 1000);
            int minutes = seconds / 60;
            seconds = seconds % 60;
            return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        } catch (Exception e) {
            return "00:00";
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDuration;
        ViewHolder(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tv_audio_name);
            tvDuration = v.findViewById(R.id.tv_audio_duration);
        }
    }
}
