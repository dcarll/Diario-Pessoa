package com.diariopessoal.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.R;

import java.util.List;

public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ViewHolder> {

    public interface OnImageActionListener {
        void onImageClick(String path);
        void onImageRemove(int position);
    }

    private final Context context;
    private final List<String> imagePaths;
    private final OnImageActionListener listener;

    public ImageAdapter(Context context, List<String> imagePaths, OnImageActionListener listener) {
        this.context = context;
        this.imagePaths = imagePaths;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_image_note, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String path = imagePaths.get(position);
        holder.imageView.setImageURI(Uri.parse(path));
        
        holder.itemView.setOnClickListener(v -> listener.onImageClick(path));
        holder.btnRemove.setOnClickListener(v -> listener.onImageRemove(position));
    }

    @Override
    public int getItemCount() {
        return imagePaths.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ImageButton btnRemove;

        ViewHolder(@NonNull View v) {
            super(v);
            imageView = v.findViewById(R.id.iv_note_image);
            btnRemove = v.findViewById(R.id.btn_remove_image);
        }
    }
}
