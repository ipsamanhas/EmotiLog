// EmotionRepository.java
package com.example.imanhas_emotilog;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.*;

/**
 * Purpose: Single source of truth for EmotionEvent data (add, list, count), optionally
 *          persisted to disk.
 * Design rationale: Singleton + in-memory list sorted newest-first; exposes small API that
 *                   UI layers consume (separation of concerns).
 * Limitations: Not thread-safe; if persistence isn’t enabled/initialized, data resets on
 *              process death; no migration/versioning.
 */
public class EmotionRepository {

    private static final String PREFS = "emotilog_prefs";
    private static final String KEY_EVENTS = "emotion_events_v1";

    private static EmotionRepository instance;
    private final List<EmotionEvent> emotionEvents = new ArrayList<>();
    private SharedPreferences prefs;

    private EmotionRepository() {}

    public static synchronized EmotionRepository getInstance() {
        if (instance == null) instance = new EmotionRepository();
        return instance;
    }

    public void init(Context appContext) {
        if (prefs == null) {
            prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            loadFromDisk();
        }
    }

    public void addEmotionEvent(EmotionEvent event) {
        if (event == null) return;
        // newest-first without O(n log n) resort: just add at head
        emotionEvents.add(0, event);
        saveToDisk();
    }

    public List<EmotionEvent> getAllEmotionEvents() {
        return Collections.unmodifiableList(emotionEvents);
    }

    public void clearAllEmotions() {
        emotionEvents.clear();
        saveToDisk();
    }

    // per-day helpers
    public List<EmotionEvent> getEmotionsOnDay(Date date) {
        List<EmotionEvent> result = new ArrayList<>();
        long target = date.getTime();
        for (EmotionEvent e : emotionEvents) {
            if (isSameDay(e.getTimestamp(), target)) result.add(e);
        }
        return result;
    }

    public Map<Emotion, Integer> getEmotionCountsForDate(Date date) {
        Map<Emotion, Integer> counts = new EnumMapLike<>();
        // initialize counts
        for (Emotion em : Emotion.values()) counts.put(em, 0);
        long target = date.getTime();
        for (EmotionEvent e : emotionEvents) {
            if (isSameDay(e.getTimestamp(), target)) {
                Emotion em = e.getEmotion();
                counts.put(em, counts.get(em) + 1);
            }
        }
        return counts;
    }

    private boolean isSameDay(long t1, long t2) {
        Calendar c1 = Calendar.getInstance(), c2 = Calendar.getInstance();
        c1.setTimeInMillis(t1);
        c2.setTimeInMillis(t2);
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }

    private void saveToDisk() {
        if (prefs == null) return;
        JSONArray arr = new JSONArray();
        try {
            for (EmotionEvent e : emotionEvents) {
                JSONObject obj = new JSONObject();
                obj.put("emotion", e.getEmotion().getDisplayName()); // name for readability
                obj.put("timestamp", e.getTimestamp());
                arr.put(obj);
            }
            prefs.edit().putString(KEY_EVENTS, arr.toString()).apply();
        } catch (Exception ignored) { /* keep it quiet for this course */ }
    }

    private void loadFromDisk() {
        String json = prefs.getString(KEY_EVENTS, null);
        if (json == null || json.isEmpty()) return;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = arr.length() - 1; i >= 0; i--) { // build oldest→newest, then head-insert later
                JSONObject obj = arr.getJSONObject(i);
                Emotion em = Emotion.fromDisplayName(obj.getString("emotion"));
                long ts = obj.getLong("timestamp");
                emotionEvents.add(0, new EmotionEvent(em, ts)); // ensure newest-first
            }
        } catch (JSONException ignored) { }
    }
    private static final class EnumMapLike<K, V> extends HashMap<K, V> { }
}

