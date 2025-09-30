package com.example.imanhas_emotilog;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import java.util.Map;
import java.util.HashMap;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Purpose: The main screen where users log emotions via 6 buttons and navigate to their History.
 * Design rationale: Keep interaction one-tap simple; delegate storage to a shared Repository
 *                   (Singleton) to separate UI from data.
 * Limitations: Assumes the Repository is initialized; no offline sync or background work.
 */

public class MainActivity extends AppCompatActivity {

    private EmotionRepository emotionRepository;
    private Button btnHappy, btnSad, btnAngry, btnExcited, btnCalm, btnBored, btnViewEvents;

    private Map<Integer, Emotion> idToEmotion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        emotionRepository = EmotionRepository.getInstance();
        emotionRepository.init(getApplicationContext());

        initializeViews();

        idToEmotion = new HashMap<>();
        idToEmotion.put(R.id.btnHappy,   Emotion.HAPPY);
        idToEmotion.put(R.id.btnSad,     Emotion.SAD);
        idToEmotion.put(R.id.btnAngry,   Emotion.ANGRY);
        idToEmotion.put(R.id.btnExcited, Emotion.EXCITED);
        idToEmotion.put(R.id.btnCalm,    Emotion.CALM);
        idToEmotion.put(R.id.btnBored,   Emotion.BORED);

        setupEmotionButtons();
    }

    private void initializeViews() {
        btnHappy      = findViewById(R.id.btnHappy);
        btnSad        = findViewById(R.id.btnSad);
        btnAngry      = findViewById(R.id.btnAngry);
        btnExcited    = findViewById(R.id.btnExcited);
        btnCalm       = findViewById(R.id.btnCalm);
        btnBored      = findViewById(R.id.btnBored);
        btnViewEvents = findViewById(R.id.btnViewEvents);
    }

    private void setupEmotionButtons() {
        View.OnClickListener logClick = v -> {
            Emotion e = idToEmotion.get(v.getId());
            if (e == null) return;

            EmotionEvent event = new EmotionEvent(e, System.currentTimeMillis());
            emotionRepository.addEmotionEvent(event);

            Toast.makeText(this, e.getDisplayName() + " logged!", Toast.LENGTH_SHORT).show();
            animateButton((Button) v);
        };

        btnHappy.setOnClickListener(logClick);
        btnSad.setOnClickListener(logClick);
        btnAngry.setOnClickListener(logClick);
        btnExcited.setOnClickListener(logClick);
        btnCalm.setOnClickListener(logClick);
        btnBored.setOnClickListener(logClick);

        btnViewEvents.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, EventsActivity.class)));
    }

    private void animateButton(Button button) {
        button.animate()
                .scaleX(0.9f).scaleY(0.9f).setDuration(50)
                .withEndAction(() -> button.animate()
                        .scaleX(1f).scaleY(1f)
                        .setDuration(100)
                        .start())
                .start();
    }
}




