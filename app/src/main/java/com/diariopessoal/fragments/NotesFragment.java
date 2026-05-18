package com.diariopessoal.fragments;

import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
import com.diariopessoal.adapters.NotesAdapter;
import com.diariopessoal.database.DatabaseHelper;
import com.diariopessoal.database.Note;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import java.util.List;
import java.util.Locale;

public class NotesFragment extends Fragment {

    private RecyclerView rvNotes;
    private LinearLayout llEmpty;
    private DatabaseHelper db;
    private List<Note> noteList = new ArrayList<>();
    private NotesAdapter adapter;

    private final BroadcastReceiver noteSavedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d("NotesFragment", "Broadcast recebido: " + intent.getAction());
            loadNotes();
        }
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_notes, c, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadNotes(); // Recarrega ao voltar para a tela
        // Usar ContextCompat para garantir registro correto em todas as versões
        androidx.core.content.ContextCompat.registerReceiver(requireContext(), noteSavedReceiver, 
            new IntentFilter("com.diariopessoal.NOTE_SAVED"), androidx.core.content.ContextCompat.RECEIVER_EXPORTED);
    }

    @Override
    public void onPause() {
        super.onPause();
        try {
            requireContext().unregisterReceiver(noteSavedReceiver);
        } catch (Exception ignored) {}
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        super.onViewCreated(view, s);
        db = DatabaseHelper.getInstance(requireContext());
        rvNotes = view.findViewById(R.id.rv_notes);
        llEmpty = view.findViewById(R.id.ll_empty);
        rvNotes.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        applyGlobalTextColor(view);
        setupAdapter();
        loadNotes();
    }

    private void applyGlobalTextColor(View view) {
        int color = com.diariopessoal.utils.AppPreferences.getTextColor(requireContext());
        TextView tvEmpty = view.findViewById(R.id.tv_notes_empty_label);
        if (tvEmpty != null) tvEmpty.setTextColor(color);
    }

    private void setupAdapter() {
        adapter = new NotesAdapter(requireContext(), noteList,
            this::showEditDialog,
            note -> { 
                db.deleteNote(note.getId()); 
                loadNotes(); 
                // Também notificar outras telas que algo mudou
                Intent intent = new Intent("com.diariopessoal.NOTE_SAVED");
                intent.setPackage(requireContext().getPackageName());
                requireContext().sendBroadcast(intent);
            },
            (note, fav) -> { 
                db.toggleFavorite(note.getId(), fav); 
                loadNotes(); 
                // Também notificar outras telas que algo mudou
                Intent intent = new Intent("com.diariopessoal.NOTE_SAVED");
                intent.setPackage(requireContext().getPackageName());
                requireContext().sendBroadcast(intent);
            });
        rvNotes.setAdapter(adapter);
    }

    private void loadNotes() {
        if (db == null) db = DatabaseHelper.getInstance(requireContext());
        List<Note> newNotes = db.getAllNotes();
        noteList.clear();
        noteList.addAll(newNotes);
        refreshUI();
    }

    public void search(String query) {
        if (query.isEmpty()) { 
            loadNotes(); 
            return; 
        }
        List<Note> filteredNotes = db.searchNotes(query);
        noteList.clear();
        noteList.addAll(filteredNotes);
        refreshUI();
    }

    private void refreshUI() {
        llEmpty.setVisibility(noteList.isEmpty() ? View.VISIBLE : View.GONE);
        rvNotes.setVisibility(noteList.isEmpty() ? View.GONE : View.VISIBLE);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    public void showAddDialog() {
        Intent intent = new Intent(requireContext(), com.diariopessoal.QuickNoteActivity.class);
        startActivity(intent);
    }

    private void showEditDialog(Note note) {
        Intent intent = new Intent(requireContext(), com.diariopessoal.QuickNoteActivity.class);
        intent.putExtra("existing_note", note);
        startActivity(intent);
    }

    // ===== Responsive Dialog =====
    public static class AddNoteDialog extends DialogFragment {
        public interface OnSaveListener { void onSave(Note note); }
        
        private static final String ARG_EXISTING_NOTE = "existing_note";
        
        private Note existingNote;
        private OnSaveListener listener;
        private String selectedColor = "#FFD700";

        public AddNoteDialog() {
            // Obrigatório
        }

        public static AddNoteDialog newInstance(Note existing) {
            AddNoteDialog fragment = new AddNoteDialog();
            Bundle args = new Bundle();
            if (existing != null) args.putSerializable(ARG_EXISTING_NOTE, existing);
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
                existingNote = (Note) getArguments().getSerializable(ARG_EXISTING_NOTE);
                if (existingNote != null) selectedColor = existingNote.getColor();
            }
        }

        @Nullable @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle s) {
            return inflater.inflate(R.layout.dialog_add_note, container, false);
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
            super.onViewCreated(view, s);
            applyTheme(view);
            TextInputEditText etTitle   = view.findViewById(R.id.et_title);
            TextInputEditText etContent = view.findViewById(R.id.et_content);
            AutoCompleteTextView spCategory = view.findViewById(R.id.sp_category);

            String[] cats = requireContext().getResources().getStringArray(R.array.note_categories);
            spCategory.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, cats));

            if (existingNote != null) {
                etTitle.setText(existingNote.getTitle());
                etContent.setText(existingNote.getContent());
                spCategory.setText(existingNote.getCategory(), false);
            } else {
                spCategory.setText(cats[0], false);
            }

            // Configurar seletor de cores
            int[] colorIds = {
                R.id.color_yellow, R.id.color_blue, R.id.color_green, R.id.color_pink, R.id.color_purple,
                R.id.color_orange, R.id.color_red, R.id.color_teal, R.id.color_indigo, R.id.color_grey
            };
            String[] colors = {
                "#FFEB3B", "#81D4FA", "#A5D6A7", "#FFCDD2", "#E1BEE7",
                "#FFCC80", "#EF9A9A", "#80CBC4", "#9FA8DA", "#B0BEC5"
            };
            for (int i = 0; i < colorIds.length; i++) {
                final String color = colors[i];
                View colorView = view.findViewById(colorIds[i]);
                colorView.setBackgroundColor(Color.parseColor(color));
                colorView.setOnClickListener(v -> {
                    selectedColor = color;
                    // Reset borda dos outros, destaca selecionado
                    for (int id : colorIds) {
                        view.findViewById(id).setAlpha(0.5f);
                    }
                    colorView.setAlpha(1.0f);
                    colorView.setScaleX(1.3f);
                    colorView.setScaleY(1.3f);
                });
            }

            view.findViewById(R.id.btn_cancel).setOnClickListener(v -> dismiss());
            view.findViewById(R.id.btn_save).setOnClickListener(v -> {
                String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
                if (title.isEmpty()) { Toast.makeText(requireContext(), "Informe um título", Toast.LENGTH_SHORT).show(); return; }

                SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
                Calendar now = Calendar.getInstance();

                Note note = existingNote != null ? existingNote : new Note();
                note.setTitle(title);
                note.setContent(etContent.getText() != null ? etContent.getText().toString() : "");
                note.setCategory(spCategory.getText().toString());
                note.setColor(selectedColor);
                if (existingNote == null) {
                    note.setDate(dateFmt.format(now.getTime()));
                    note.setTime(timeFmt.format(now.getTime()));
                }
                listener.onSave(note);
                dismiss();
            });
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
