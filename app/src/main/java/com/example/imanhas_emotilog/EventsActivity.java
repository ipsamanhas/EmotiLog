package com.example.imanhas_emotilog;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Purpose: Shows the history list of logged emotions and a per-day summary dialog.
 * Design rationale: Read-only view backed by a shared Repository. Toolbar provides a clear
 *                   back affordance; summary via dialog avoids extra screens.
 * Limitations: Large histories are not paginated; summary uses device locale/time.
 */
public class EventsActivity extends AppCompatActivity {

    private RecyclerView rvEvents;
    private TextView tvEmpty;
    private MaterialButton btnSummary;
    private MaterialButton btnClear;
    private EmotionEventAdapter adapter;
    private EmotionRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        // Toolbar + back arrow
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Main Page");
        }

        // Views
        rvEvents   = findViewById(R.id.rvEvents);
        tvEmpty    = findViewById(R.id.tvEmpty);
        btnSummary = findViewById(R.id.btnSummary);
        btnClear   = findViewById(R.id.btnClear);

        // data
        repo = EmotionRepository.getInstance();

        // list setup
        rvEvents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmotionEventAdapter(repo.getAllEmotionEvents());
        rvEvents.setAdapter(adapter);

        // actions
        btnSummary.setOnClickListener(v -> showDatePicker());

        btnClear.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Clear all?")
                        .setMessage("This will delete all logged emotions.")
                        .setPositiveButton("Delete", (d, w) -> {
                            repo.clearAllEmotions();
                            refresh();
                        })
                        .setNegativeButton("Cancel", null)
                        .show()
        );

        refresh();
    }

    // handle toolbar back arrow
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<EmotionEvent> list = repo.getAllEmotionEvents();
        adapter.update(list);
        boolean empty = (list == null || list.isEmpty());
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvEvents.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void showDatePicker() {
        final Calendar cal = Calendar.getInstance();
        DatePickerDialog dlg = new DatePickerDialog(
                this,
                (DatePicker view, int year, int month, int dayOfMonth) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(Calendar.YEAR, year);
                    chosen.set(Calendar.MONTH, month);
                    chosen.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    chosen.set(Calendar.HOUR_OF_DAY, 0);
                    chosen.set(Calendar.MINUTE, 0);
                    chosen.set(Calendar.SECOND, 0);
                    chosen.set(Calendar.MILLISECOND, 0);
                    showSummaryDialog(chosen.getTime());
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dlg.show();
    }

    private void showSummaryDialog(Date date) {
        Map<Emotion, Integer> counts = repo.getEmotionCountsForDate(date);
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

        StringBuilder body = new StringBuilder("You felt…\n\n");
        for (Emotion e : Emotion.values()) {
            int n = counts.get(e);
            body.append(e.getEmoji())
                    .append("  ")
                    .append(e.getDisplayName())
                    .append(" — ")
                    .append(n)
                    .append(n == 1 ? " time" : " times")
                    .append(" today.\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Mood Summary — " + sdf.format(date))
                .setMessage(body.toString())
                .setPositiveButton("OK", null)
                .show();
    }
}
