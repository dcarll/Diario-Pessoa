package com.diariopessoal;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.BackgroundColorSpan;
import android.text.style.BulletSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.diariopessoal.adapters.AudioAdapter;
import com.diariopessoal.adapters.ChecklistAdapter;
import com.diariopessoal.adapters.ImageAdapter;
import com.diariopessoal.database.ChecklistItem;
import com.diariopessoal.database.DatabaseHelper;
import com.diariopessoal.database.Note;
import com.diariopessoal.utils.AppPreferences;
import com.github.chrisbanes.photoview.PhotoView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class QuickNoteActivity extends AppCompatActivity {

    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 200;
    
    private EditText etTitle, etContent;
    private DatabaseHelper db;
    private String selectedColor = "#FFEB3B"; // Amarelo padrão
    private Note existingNote;
    private View btnDelete;

    private MediaRecorder recorder;
    private MediaPlayer player;
    private final List<String> audioPathsList = new ArrayList<>();
    private final List<String> imagePathsList = new ArrayList<>();
    private final List<ChecklistItem> checklistItems = new ArrayList<>();
    private String currentPlayingPath;
    private boolean isRecording = false;
    private boolean isPlaying = false;
    
    private ImageButton btnRecord, btnPlay, btnDeleteAudio, btnAddImage, btnAddChecklist;
    private TextView tvAudioStatus, tvRecordingTime, tvCurrentTime, tvTotalTime;
    private SeekBar audioSeekBar;
    private RecyclerView rvAudios, rvImages, rvChecklist;
    private View layoutActivePlayer, layoutChecklistSection;
    private AudioAdapter audioAdapter;
    private ImageAdapter imageAdapter;
    private ChecklistAdapter checklistAdapter;
    
    private final Handler timerHandler = new Handler();
    private final Handler seekHandler = new Handler();
    private final Handler saveHandler = new Handler();
    private long startTime = 0L;

    private boolean isAutoSaving = false;

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        saveImageToInternalStorage(imageUri);
                    }
                }
            }
    );
    
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            long millis = System.currentTimeMillis() - startTime;
            int seconds = (int) (millis / 1000);
            int minutes = seconds / 60;
            seconds = seconds % 60;
            tvRecordingTime.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            timerHandler.postDelayed(this, 500);
        }
    };

    private final Runnable updateSeekBarRunnable = new Runnable() {
        @Override
        public void run() {
            if (player != null && isPlaying) {
                int currentPos = player.getCurrentPosition();
                audioSeekBar.setProgress(currentPos);
                tvCurrentTime.setText(formatTime(currentPos));
                seekHandler.postDelayed(this, 500);
            }
        }
    };

    private final Runnable autoSaveRunnable = this::saveNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quick_note);

        db = DatabaseHelper.getInstance(this);
        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        btnDelete = findViewById(R.id.btn_delete);
        btnAddImage = findViewById(R.id.btn_add_image);
        btnAddChecklist = findViewById(R.id.btn_add_checklist);
        
        btnRecord = findViewById(R.id.btn_record);
        btnPlay = findViewById(R.id.btn_play_audio);
        btnDeleteAudio = findViewById(R.id.btn_delete_audio);
        tvAudioStatus = findViewById(R.id.tv_audio_status);
        tvRecordingTime = findViewById(R.id.tv_recording_time);
        tvCurrentTime = findViewById(R.id.tv_current_time);
        tvTotalTime = findViewById(R.id.tv_total_time);
        audioSeekBar = findViewById(R.id.audio_seekbar);
        rvAudios = findViewById(R.id.rv_audios);
        rvImages = findViewById(R.id.rv_images);
        rvChecklist = findViewById(R.id.rv_checklist);
        layoutActivePlayer = findViewById(R.id.layout_active_player);
        layoutChecklistSection = findViewById(R.id.layout_checklist_section);

        applyGlobalTheme();

        rvAudios.setLayoutManager(new LinearLayoutManager(this));
        audioAdapter = new AudioAdapter(audioPathsList, this::selectAudioForPlayback);
        rvAudios.setAdapter(audioAdapter);

        rvImages.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        imageAdapter = new ImageAdapter(this, imagePathsList, new ImageAdapter.OnImageActionListener() {
            @Override
            public void onImageClick(String path) {
                showFullScreenImage(path);
            }

            @Override
            public void onImageRemove(int position) {
                imagePathsList.remove(position);
                imageAdapter.notifyItemRemoved(position);
                if (imagePathsList.isEmpty()) rvImages.setVisibility(View.GONE);
                triggerAutoSave();
            }
        });
        rvImages.setAdapter(imageAdapter);

        rvChecklist.setLayoutManager(new LinearLayoutManager(this));
        checklistAdapter = new ChecklistAdapter(checklistItems, this::triggerAutoSave);
        rvChecklist.setAdapter(checklistAdapter);

        existingNote = (Note) getIntent().getSerializableExtra("existing_note");
        if (existingNote != null) {
            etTitle.setText(existingNote.getTitle());
            
            // Carregar conteúdo com formatação HTML
            if (existingNote.getContent() != null) {
                etContent.setText(Html.fromHtml(existingNote.getContent(), Html.FROM_HTML_MODE_LEGACY));
            }

            // Carregar Checklist
            if (existingNote.getChecklistJson() != null && !existingNote.getChecklistJson().isEmpty()) {
                List<ChecklistItem> loaded = new Gson().fromJson(existingNote.getChecklistJson(), 
                        new TypeToken<List<ChecklistItem>>(){}.getType());
                if (loaded != null) {
                    checklistItems.addAll(loaded);
                    checklistAdapter.notifyDataSetChanged();
                    layoutChecklistSection.setVisibility(View.VISIBLE);
                }
            }
            
            selectedColor = existingNote.getColor();
            btnDelete.setVisibility(View.VISIBLE);
            
            String aPaths = existingNote.getAudioPaths();
            if (aPaths != null && !aPaths.isEmpty()) {
                audioPathsList.addAll(Arrays.asList(aPaths.split(";")));
            }

            String iPaths = existingNote.getImagePaths();
            if (iPaths != null && !iPaths.isEmpty()) {
                imagePathsList.addAll(Arrays.asList(iPaths.split(";")));
                rvImages.setVisibility(View.VISIBLE);
            }
            updateAudioUI();
        }

        setupColorSelector();
        setupAudioLogic();
        setupFormattingToolbar();
        setupChecklistLogic();
        setupAutoSaveWatchers();
        
        btnAddImage.setOnClickListener(v -> openImagePicker());

        findViewById(R.id.btn_back).setOnClickListener(v -> {
            saveNote(); // Garantir que salva ao voltar
            finish();
        });
        findViewById(R.id.btn_save_top).setOnClickListener(v -> {
            saveNote();
            finish();
        });
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void applyGlobalTheme() {
        // Tema de Fundo
        String bgTheme = AppPreferences.getBgColor(this);
        View root = findViewById(android.R.id.content).getRootView();
        boolean isDark = bgTheme.equals("#121212");

        if (bgTheme.equals("DEFAULT")) {
            root.setBackgroundResource(R.drawable.bg_gradient);
        } else {
            root.setBackground(null);
            root.setBackgroundColor(Color.parseColor(bgTheme));
        }

        // Cor do Texto da UI (exceto conteúdo da nota)
        int color = AppPreferences.getTextColor(this);
        ((TextView) findViewById(R.id.tv_header_title)).setTextColor(color);
        
        TextView tvAudioStatus = findViewById(R.id.tv_audio_status);
        tvAudioStatus.setTextColor(color);

        // Aplicar contorno e estilo dinâmico na seção de áudio
        com.google.android.material.card.MaterialCardView audioCard = findViewById(R.id.card_audio_section);
        if (audioCard != null) {
            audioCard.setStrokeColor(android.content.res.ColorStateList.valueOf(color));
            // Fundo do card um pouco mais contrastante dependendo do fundo
            audioCard.setCardBackgroundColor(isDark ? Color.parseColor("#33FFFFFF") : Color.parseColor("#1A000000"));
        }
        
        // Ajustar cor do ícone do microfone para combinar com o tema
        if (btnRecord != null) {
            btnRecord.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
            // Se o botão for branco, o ícone deve ser preto para contraste, e vice-versa
            if (color == Color.WHITE) btnRecord.setColorFilter(Color.BLACK);
            else btnRecord.setColorFilter(Color.WHITE);
        }
        
        // Título é sempre preto (exceto se fundo for escuro, para visibilidade)
        etTitle.setTextColor(isDark ? Color.WHITE : Color.BLACK);
        
        // Conteúdo é preto por padrão
        if (existingNote == null || existingNote.getContent() == null) {
            etContent.setTextColor(isDark ? Color.WHITE : Color.BLACK);
        }
    }

    private void setupAutoSaveWatchers() {
        etTitle.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { triggerAutoSave(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        etContent.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Lógica de "Auto-Enter" para listas: Se o modo lista estiver ativo e o usuário quebrar a linha
                if (isListModeActive && count == 1 && s.charAt(start) == '\n') {
                    insertListAtCursor();
                }
                triggerAutoSave();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Permitir alternar check/uncheck ao clicar no símbolo
        etContent.setOnClickListener(v -> {
            int pos = etContent.getSelectionStart();
            if (pos < 0) return;
            Editable text = etContent.getText();
            String sub = text.toString();
            
            int targetIdx = -1;
            if (pos < sub.length() && (sub.charAt(pos) == '☐' || sub.charAt(pos) == '☑')) targetIdx = pos;
            else if (pos > 0 && (sub.charAt(pos-1) == '☐' || sub.charAt(pos-1) == '☑')) targetIdx = pos-1;

            if (targetIdx != -1) {
                char current = sub.charAt(targetIdx);
                text.replace(targetIdx, targetIdx + 1, (current == '☐' ? "☑" : "☐"));
                triggerAutoSave();
            }
        });
    }

    private void triggerAutoSave() {
        saveHandler.removeCallbacks(autoSaveRunnable);
        saveHandler.postDelayed(autoSaveRunnable, 2000); // Salva após 2 segundos de inatividade
    }

    private void setupChecklistLogic() {
        btnAddChecklist.setOnClickListener(v -> {
            layoutChecklistSection.setVisibility(View.VISIBLE);
            addChecklistItem();
        });

        findViewById(R.id.btn_new_checklist_item).setOnClickListener(v -> addChecklistItem());

        TextView tvToggleAll = findViewById(R.id.tv_toggle_all_checklist);
        tvToggleAll.setOnClickListener(v -> {
            boolean anyUnchecked = false;
            for (ChecklistItem item : checklistItems) {
                if (!item.isChecked()) { anyUnchecked = true; break; }
            }
            
            for (ChecklistItem item : checklistItems) item.setChecked(anyUnchecked);
            checklistAdapter.notifyDataSetChanged();
            tvToggleAll.setText(anyUnchecked ? "Desmarcar tudo" : "Marcar tudo");
            triggerAutoSave();
        });
    }

    private void addChecklistItem() {
        checklistItems.add(new ChecklistItem("", false));
        checklistAdapter.notifyItemInserted(checklistItems.size() - 1);
        rvChecklist.scrollToPosition(checklistItems.size() - 1);
        triggerAutoSave();
    }

    private boolean isListModeActive = false;

    private void setupFormattingToolbar() {
        findViewById(R.id.btn_format_bold).setOnClickListener(v -> {
            applySpan(new StyleSpan(Typeface.BOLD));
            triggerAutoSave();
        });
        findViewById(R.id.btn_format_underline).setOnClickListener(v -> {
            applySpan(new UnderlineSpan());
            triggerAutoSave();
        });
        findViewById(R.id.btn_format_size).setOnClickListener(v -> showSizePicker());
        findViewById(R.id.btn_format_color).setOnClickListener(v -> showColorPicker(false));
        findViewById(R.id.btn_format_highlight).setOnClickListener(v -> showColorPicker(true));

        // Novo botão de lista no cursor com modo Toggle
        ImageButton btnList = findViewById(R.id.btn_add_checklist);
        btnList.setOnClickListener(v -> {
            isListModeActive = !isListModeActive;
            // Destaca o botão quando ativo
            btnList.setColorFilter(isListModeActive ? Color.parseColor("#8748FF") : Color.BLACK);
            if (isListModeActive) {
                insertListAtCursor();
            }
        });
    }

    private void insertListAtCursor() {
        int start = etContent.getSelectionStart();
        if (start < 0) start = 0;
        
        Editable text = etContent.getText();
        String itemPrefix = "☐ ";
        
        // Se não estiver no início da linha, adiciona uma quebra de linha antes
        if (start > 0 && text.charAt(start - 1) != '\n') {
            itemPrefix = "\n" + itemPrefix;
        }

        text.insert(start, itemPrefix);
        etContent.setSelection(start + itemPrefix.length());
        triggerAutoSave();
    }

    private void applySpan(Object span) {
        int start = etContent.getSelectionStart();
        int end = etContent.getSelectionEnd();
        if (start < end) {
            Spannable str = etContent.getText();
            str.setSpan(span, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private void showSizePicker() {
        String[] sizes = {"Pequeno", "Normal", "Médio", "Grande", "Extra Grande"};
        int[] values = {12, 16, 20, 24, 30};
        new AlertDialog.Builder(this)
                .setTitle("Tamanho do Texto")
                .setItems(sizes, (dialog, which) -> {
                    applySpan(new AbsoluteSizeSpan(values[which], true));
                    triggerAutoSave();
                })
                .show();
    }

    private void showColorPicker(boolean isHighlight) {
        String[] colorNames = {"Preto", "Vermelho", "Azul", "Verde", "Amarelo", "Roxo"};
        int[] colors = {Color.BLACK, Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.MAGENTA};
        new AlertDialog.Builder(this)
                .setTitle(isHighlight ? "Cor de Destaque" : "Cor do Texto")
                .setItems(colorNames, (dialog, which) -> {
                    if (isHighlight) applySpan(new BackgroundColorSpan(colors[which]));
                    else applySpan(new ForegroundColorSpan(colors[which]));
                    triggerAutoSave();
                })
                .show();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private void saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return;
            
            File file = new File(getFilesDir(), "note_img_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(file);
            
            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }
            
            outputStream.flush();
            outputStream.close();
            inputStream.close();
            
            imagePathsList.add(file.getAbsolutePath());
            imageAdapter.notifyItemInserted(imagePathsList.size() - 1);
            rvImages.setVisibility(View.VISIBLE);
            triggerAutoSave();
            
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Erro ao salvar imagem", Toast.LENGTH_SHORT).show();
        }
    }

    private int currentViewerIndex = 0;

    private void showFullScreenImage(String path) {
        currentViewerIndex = imagePathsList.indexOf(path);
        
        android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_full_screen_image);
        
        PhotoView iv = dialog.findViewById(R.id.iv_full_screen);
        ImageButton btnPrev = dialog.findViewById(R.id.btn_prev_image);
        ImageButton btnNext = dialog.findViewById(R.id.btn_next_image);
        ImageButton btnClose = dialog.findViewById(R.id.btn_close_full_screen);
        
        Runnable updateUI = () -> {
            iv.setImageURI(Uri.parse(imagePathsList.get(currentViewerIndex)));
            btnPrev.setVisibility(currentViewerIndex > 0 ? View.VISIBLE : View.GONE);
            btnNext.setVisibility(currentViewerIndex < imagePathsList.size() - 1 ? View.VISIBLE : View.GONE);
        };
        
        btnPrev.setOnClickListener(v -> {
            if (currentViewerIndex > 0) {
                currentViewerIndex--;
                updateUI.run();
            }
        });
        
        btnNext.setOnClickListener(v -> {
            if (currentViewerIndex < imagePathsList.size() - 1) {
                currentViewerIndex++;
                updateUI.run();
            }
        });
        
        btnClose.setOnClickListener(v -> dialog.dismiss());
        
        updateUI.run();
        dialog.show();
    }

    private void setupColorSelector() {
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
            View view = findViewById(colorIds[i]);
            view.setBackgroundColor(Color.parseColor(color));
            view.setOnClickListener(v -> {
                selectedColor = color;
                for (int id : colorIds) findViewById(id).setAlpha(0.5f);
                v.setAlpha(1.0f);
                triggerAutoSave();
            });
            
            if (color.equals(selectedColor)) view.setAlpha(1.0f);
            else view.setAlpha(0.5f);
        }
    }

    private void showDeleteConfirmation() {
        if (existingNote == null) return;
        
        new AlertDialog.Builder(this)
                .setTitle("Excluir Anotação")
                .setMessage("Tem certeza que deseja excluir esta anotação?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    db.deleteNote(existingNote.getId());
                    
        // Avisar que uma nota foi excluída para atualizar a lista
        Intent intent = new Intent("com.diariopessoal.NOTE_SAVED");
        sendBroadcast(intent);
        
        Toast.makeText(this, "Anotação excluída!", Toast.LENGTH_SHORT).show();
        finish();
    })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void saveNote() {
        String title = etTitle.getText().toString().trim();
        
        // Salvar conteúdo com formatação HTML
        String contentHtml = Html.toHtml(etContent.getText(), Html.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE);

        // Salvar Checklist como JSON
        String checklistJson = "";
        if (!checklistItems.isEmpty()) {
            checklistJson = new Gson().toJson(checklistItems);
        }

        if (title.isEmpty() && etContent.getText().toString().trim().isEmpty() && 
                audioPathsList.isEmpty() && imagePathsList.isEmpty() && checklistItems.isEmpty()) {
            return;
        }

        if (title.isEmpty()) title = "Nota Rápida";

        StringBuilder sbA = new StringBuilder();
        for (int i = 0; i < audioPathsList.size(); i++) {
            sbA.append(audioPathsList.get(i));
            if (i < audioPathsList.size() - 1) sbA.append(";");
        }
        String aPathsString = sbA.toString();

        StringBuilder sbI = new StringBuilder();
        for (int i = 0; i < imagePathsList.size(); i++) {
            sbI.append(imagePathsList.get(i));
            if (i < imagePathsList.size() - 1) sbI.append(";");
        }
        String iPathsString = sbI.toString();

        if (existingNote != null) {
            existingNote.setTitle(title);
            existingNote.setContent(contentHtml);
            existingNote.setColor(selectedColor);
            existingNote.setAudioPaths(aPathsString);
            existingNote.setImagePaths(iPathsString);
            existingNote.setChecklistJson(checklistJson);
            db.updateNote(existingNote);
        } else {
            SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date now = new Date();

            String preselectedDate = getIntent().getStringExtra("preselected_date");
            String dateStr = preselectedDate != null ? preselectedDate : dateFmt.format(now);

            existingNote = new Note();
            existingNote.setTitle(title);
            existingNote.setContent(contentHtml);
            existingNote.setDate(dateStr);
            existingNote.setTime(timeFmt.format(now));
            existingNote.setCategory("Geral");
            existingNote.setColor(selectedColor);
            existingNote.setAudioPaths(aPathsString);
            existingNote.setImagePaths(iPathsString);
            existingNote.setChecklistJson(checklistJson);

            long id = db.addNote(existingNote);
            existingNote.setId((int) id);
        }
        
        // Avisar que uma nota foi salva para atualizar a lista
        Intent intent = new Intent("com.diariopessoal.NOTE_SAVED");
        sendBroadcast(intent);
    }

    private void setupAudioLogic() {
        btnRecord.setOnClickListener(v -> {
            if (isRecording) {
                stopRecording();
            } else {
                if (checkPermissions()) {
                    startRecording();
                } else {
                    requestPermissions();
                }
            }
        });

        btnPlay.setOnClickListener(v -> {
            if (isPlaying) {
                pausePlaying();
            } else {
                resumeOrStartPlaying();
            }
        });

        btnDeleteAudio.setOnClickListener(v -> {
            if (currentPlayingPath != null) {
                File file = new File(currentPlayingPath);
                if (file.exists()) file.delete();
                audioPathsList.remove(currentPlayingPath);
                currentPlayingPath = null;
                stopPlaying();
                updateAudioUI();
                audioAdapter.notifyDataSetChanged();
                triggerAutoSave();
            }
        });

        audioSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    player.seekTo(progress);
                    tvCurrentTime.setText(formatTime(progress));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void selectAudioForPlayback(String path) {
        if (isPlaying) stopPlaying();
        currentPlayingPath = path;
        layoutActivePlayer.setVisibility(View.VISIBLE);
        tvAudioStatus.setText("Áudio selecionado");
        
        // Reset player UI
        audioSeekBar.setProgress(0);
        tvCurrentTime.setText("00:00");
        
        // Pre-load duration if possible
        MediaPlayer tempPlayer = new MediaPlayer();
        try {
            tempPlayer.setDataSource(path);
            tempPlayer.prepare();
            int duration = tempPlayer.getDuration();
            audioSeekBar.setMax(duration);
            tvTotalTime.setText(formatTime(duration));
            tempPlayer.release();
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        startPlaying();
    }

    private boolean checkPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO_PERMISSION);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startRecording();
            } else {
                Toast.makeText(this, "Permissão de áudio negada", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startRecording() {
        String newPath = getExternalCacheDir().getAbsolutePath() + "/note_audio_" + System.currentTimeMillis() + ".3gp";
        recorder = new MediaRecorder();
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        recorder.setOutputFile(newPath);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

        try {
            recorder.prepare();
            recorder.start();
            isRecording = true;
            btnRecord.setImageResource(R.drawable.ic_stop);
            tvAudioStatus.setText("Gravando...");
            tvRecordingTime.setVisibility(View.VISIBLE);
            startTime = System.currentTimeMillis();
            timerHandler.postDelayed(timerRunnable, 0);
            
            // Temporary path to add after stop
            currentPlayingPath = newPath;
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Erro ao iniciar gravação", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopRecording() {
        if (recorder != null) {
            try {
                recorder.stop();
                audioPathsList.add(currentPlayingPath);
            } catch (RuntimeException stopException) {
                // handle cleanup
            }
            recorder.release();
            recorder = null;
            isRecording = false;
            btnRecord.setImageResource(R.drawable.ic_mic);
            tvAudioStatus.setText("Anotações de Voz");
            timerHandler.removeCallbacks(timerRunnable);
            tvRecordingTime.setVisibility(View.GONE);
            updateAudioUI();
            audioAdapter.notifyDataSetChanged();
            triggerAutoSave();
        }
    }

    private void resumeOrStartPlaying() {
        if (player != null && !isPlaying) {
            player.start();
            isPlaying = true;
            btnPlay.setImageResource(R.drawable.ic_stop);
            updateSeekBar();
        } else if (currentPlayingPath != null) {
            startPlaying();
        }
    }

    private void pausePlaying() {
        if (player != null && isPlaying) {
            player.pause();
            isPlaying = false;
            btnPlay.setImageResource(R.drawable.ic_play);
            seekHandler.removeCallbacks(updateSeekBarRunnable);
        }
    }

    private void startPlaying() {
        if (player != null) {
            player.release();
        }
        player = new MediaPlayer();
        try {
            player.setDataSource(currentPlayingPath);
            player.prepare();
            player.start();
            isPlaying = true;
            btnPlay.setImageResource(R.drawable.ic_stop);
            tvAudioStatus.setText("Reproduzindo...");
            
            audioSeekBar.setMax(player.getDuration());
            tvTotalTime.setText(formatTime(player.getDuration()));
            
            updateSeekBar();
            
            player.setOnCompletionListener(mp -> {
                stopPlaying();
                audioSeekBar.setProgress(0);
                tvCurrentTime.setText("00:00");
            });
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Erro ao reproduzir áudio", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopPlaying() {
        if (player != null) {
            player.release();
            player = null;
            isPlaying = false;
            btnPlay.setImageResource(R.drawable.ic_play);
            tvAudioStatus.setText("Anotações de Voz");
            seekHandler.removeCallbacks(updateSeekBarRunnable);
        }
    }

    private void updateSeekBar() {
        seekHandler.postDelayed(updateSeekBarRunnable, 100);
    }

    private String formatTime(int millis) {
        int seconds = millis / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    private void updateAudioUI() {
        if (!audioPathsList.isEmpty()) {
            rvAudios.setVisibility(View.VISIBLE);
            tvAudioStatus.setText("Anotações de Voz");
        } else {
            rvAudios.setVisibility(View.GONE);
            layoutActivePlayer.setVisibility(View.GONE);
            tvAudioStatus.setText("Nenhuma gravação");
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (recorder != null) {
            recorder.release();
            recorder = null;
        }
        if (player != null) {
            player.release();
            player = null;
        }
        saveNote(); // Salvar ao sair da tela
    }
}
