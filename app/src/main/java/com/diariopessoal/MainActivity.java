package com.diariopessoal;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.diariopessoal.adapters.GlobalSearchAdapter;
import com.diariopessoal.database.DatabaseHelper;
import com.diariopessoal.database.Event;
import com.diariopessoal.database.Note;
import com.diariopessoal.database.Task;
import com.diariopessoal.databinding.ActivityMainBinding;
import com.diariopessoal.fragments.CalendarFragment;
import com.diariopessoal.fragments.EventsFragment;
import com.diariopessoal.fragments.NotesFragment;
import com.diariopessoal.fragments.TasksFragment;
import com.diariopessoal.utils.AppPreferences;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private TasksFragment tasksFragment;
    private EventsFragment eventsFragment;
    private CalendarFragment calendarFragment;
    private NotesFragment notesFragment;
    private DatabaseHelper db;
    private GlobalSearchAdapter searchAdapter;

    private boolean isMenuOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = DatabaseHelper.getInstance(this);

        // Janela translúcida
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );

        applyTheme();
        initFragments();
        setupExpandableMenu();
        setupGlobalSearch();
        setupFAB();
        setupToolbarButtons();

        // Inicia no Calendário
        loadFragment(calendarFragment);
    }

    private void applyTheme() {
        String bgTheme = AppPreferences.getBgColor(this);
        View root = binding.getRoot();
        
        boolean isDark = bgTheme.equals("#121212");

        if (bgTheme.equals("DEFAULT")) {
            root.setBackgroundResource(R.drawable.bg_gradient);
        } else {
            root.setBackground(null);
            root.setBackgroundColor(Color.parseColor(bgTheme));
        }

        int textColor = AppPreferences.getTextColor(this);
        applyTextColorToView(root, textColor);

        // Se o fundo for preto, o cursor e texto de busca devem ser brancos se o usuário não escolheu outra cor
        if (isDark && textColor == Color.BLACK) {
            binding.etSearch.setTextColor(Color.WHITE);
        }
    }

    private void applyTextColorToView(View view, int color) {
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(color);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyTextColorToView(group.getChildAt(i), color);
            }
        }
    }

    private void setupGlobalSearch() {
        searchAdapter = new GlobalSearchAdapter(item -> {
            binding.etSearch.setText("");
            binding.cardSearchResults.setVisibility(View.GONE);
            
            if (item instanceof Task) {
                loadFragment(tasksFragment);
            } else if (item instanceof Event) {
                loadFragment(eventsFragment);
            } else if (item instanceof Note) {
                Intent intent = new Intent(this, QuickNoteActivity.class);
                intent.putExtra("existing_note", (Note) item);
                startActivity(intent);
            }
        });

        binding.rvGlobalSearchResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvGlobalSearchResults.setAdapter(searchAdapter);

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
                
                if (current instanceof CalendarFragment) {
                    performGlobalSearch(query);
                } else {
                    binding.cardSearchResults.setVisibility(View.GONE);
                    dispatchSearchToFragment(query, current);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void performGlobalSearch(String query) {
        if (query.isEmpty()) {
            binding.cardSearchResults.setVisibility(View.GONE);
            return;
        }

        List<Object> allResults = new ArrayList<>();
        allResults.addAll(db.searchTasks(query));
        allResults.addAll(db.searchEvents(query));
        allResults.addAll(db.searchNotes(query));

        if (!allResults.isEmpty()) {
            searchAdapter.setResults(allResults);
            binding.cardSearchResults.setVisibility(View.VISIBLE);
        } else {
            binding.cardSearchResults.setVisibility(View.GONE);
        }
    }

    private void dispatchSearchToFragment(String query, Fragment current) {
        if (current instanceof TasksFragment)   ((TasksFragment)   current).search(query);
        else if (current instanceof EventsFragment)  ((EventsFragment)  current).search(query);
        else if (current instanceof NotesFragment)   ((NotesFragment)   current).search(query);
    }

    private void setupExpandableMenu() {
        binding.fabMenu.setOnClickListener(v -> toggleMenu());
        
        binding.fabEvents.setOnClickListener(v -> { loadFragment(eventsFragment); toggleMenu(); });
        binding.fabTasks.setOnClickListener(v -> { loadFragment(tasksFragment); toggleMenu(); });
        binding.fabCalendar.setOnClickListener(v -> { loadFragment(calendarFragment); toggleMenu(); });
        binding.fabNotes.setOnClickListener(v -> { loadFragment(notesFragment); toggleMenu(); });
    }

    private void toggleMenu() {
        if (!isMenuOpen) {
            // Abrir
            binding.containerFabSettings.setVisibility(View.VISIBLE);
            binding.containerFabEvents.setVisibility(View.VISIBLE);
            binding.containerFabTasks.setVisibility(View.VISIBLE);
            binding.containerFabCalendar.setVisibility(View.VISIBLE);
            binding.containerFabNotes.setVisibility(View.VISIBLE);
            binding.fabMenu.animate().rotation(45f).start();
            isMenuOpen = true;
        } else {
            // Fechar
            binding.containerFabSettings.setVisibility(View.GONE);
            binding.containerFabEvents.setVisibility(View.GONE);
            binding.containerFabTasks.setVisibility(View.GONE);
            binding.containerFabCalendar.setVisibility(View.GONE);
            binding.containerFabNotes.setVisibility(View.GONE);
            binding.fabMenu.animate().rotation(0f).start();
            isMenuOpen = false;
        }
    }

    private void setupToolbarButtons() {
        binding.btnHome.setOnClickListener(v -> {
            loadFragment(calendarFragment);
            // Garantir que o fragmento está pronto antes de resetar
            binding.getRoot().postDelayed(() -> {
                if (calendarFragment.isAdded()) {
                    calendarFragment.resetToToday();
                }
            }, 100);
        });

        findViewById(R.id.btn_settings).setOnClickListener(v -> {
            showSettingsDialog();
            toggleMenu(); // Fecha o menu ao abrir configurações
        });
    }

    private void showSettingsDialog() {
        View v = getLayoutInflater().inflate(R.layout.dialog_settings, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(v).create();

        // Cores de Texto
        v.findViewById(R.id.btn_text_black).setOnClickListener(view -> updateTheme(Color.BLACK, null, dialog));
        v.findViewById(R.id.btn_text_white).setOnClickListener(view -> updateTheme(Color.WHITE, null, dialog));
        v.findViewById(R.id.btn_text_blue).setOnClickListener(view -> updateTheme(Color.parseColor("#2196F3"), null, dialog));
        v.findViewById(R.id.btn_text_green).setOnClickListener(view -> updateTheme(Color.parseColor("#4CAF50"), null, dialog));
        v.findViewById(R.id.btn_text_yellow).setOnClickListener(view -> updateTheme(Color.parseColor("#FFEB3B"), null, dialog));
        v.findViewById(R.id.btn_text_orange).setOnClickListener(view -> updateTheme(Color.parseColor("#FF9800"), null, dialog));

        // Temas de Fundo
        v.findViewById(R.id.bg_theme_default).setOnClickListener(view -> updateTheme(null, "DEFAULT", dialog));
        v.findViewById(R.id.bg_theme_dark).setOnClickListener(view -> updateTheme(null, "#121212", dialog));
        v.findViewById(R.id.bg_theme_blue).setOnClickListener(view -> updateTheme(null, "#E3F2FD", dialog));
        v.findViewById(R.id.bg_theme_sepia).setOnClickListener(view -> updateTheme(null, "#F4ECD8", dialog));
        v.findViewById(R.id.bg_theme_pink).setOnClickListener(view -> updateTheme(null, "#FCE4EC", dialog));
        v.findViewById(R.id.bg_theme_purple).setOnClickListener(view -> updateTheme(null, "#F3E5F5", dialog));
        v.findViewById(R.id.bg_theme_green).setOnClickListener(view -> updateTheme(null, "#E8F5E9", dialog));

        v.findViewById(R.id.btn_reset_defaults).setOnClickListener(view -> {
            AppPreferences.resetDefaults(this);
            dialog.dismiss();
            recreate();
        });

        v.findViewById(R.id.btn_close_settings).setOnClickListener(view -> dialog.dismiss());
        dialog.show();
    }

    private void updateTheme(Integer textColor, String bgColor, AlertDialog dialog) {
        if (textColor != null) AppPreferences.setTextColor(this, textColor);
        if (bgColor != null) AppPreferences.setBgColor(this, bgColor);
        dialog.dismiss();
        recreate();
    }

    private void initFragments() {
        tasksFragment   = new TasksFragment();
        eventsFragment  = new EventsFragment();
        calendarFragment= new CalendarFragment();
        notesFragment   = new NotesFragment();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.fragment_container, fragment)
            .commit();
    }

    private void setupFAB() {
        binding.fabAdd.setOnTouchListener(new View.OnTouchListener() {
            private float dX, dY;
            private float startX, startY;
            private static final int CLICK_ACTION_THRESHOLD = 10;

            @Override
            public boolean onTouch(View view, android.view.MotionEvent event) {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        dX = view.getX() - event.getRawX();
                        dY = view.getY() - event.getRawY();
                        startX = event.getRawX();
                        startY = event.getRawY();
                        return true;

                    case android.view.MotionEvent.ACTION_MOVE:
                        view.animate()
                            .x(event.getRawX() + dX)
                            .y(event.getRawY() + dY)
                            .setDuration(0)
                            .start();
                        return true;

                    case android.view.MotionEvent.ACTION_UP:
                        float endX = event.getRawX();
                        float endY = event.getRawY();
                        if (Math.abs(startX - endX) < CLICK_ACTION_THRESHOLD && Math.abs(startY - endY) < CLICK_ACTION_THRESHOLD) {
                            handleFABClick();
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    private void handleFABClick() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (current instanceof TasksFragment) {
            ((TasksFragment) current).showAddDialog();
        } else if (current instanceof EventsFragment) {
            ((EventsFragment) current).showAddDialog();
        } else if (current instanceof NotesFragment) {
            Intent intent = new Intent(this, QuickNoteActivity.class);
            startActivity(intent);
        } else if (current instanceof CalendarFragment) {
            ((CalendarFragment) current).showAddOptionsDialog();
        }
    }
}
