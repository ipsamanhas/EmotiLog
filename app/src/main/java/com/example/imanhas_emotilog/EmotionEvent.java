package com.example.imanhas_emotilog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Purpose: Model for a single logged emotion, capturing both the Emotion instance
 *           and the timestamp of when it was recorded.
 * Design rationale: Stores time as epoch millis (long) for easy persistence,
 *                   sorting, and comparison. Provides convenience formatters
 *                   for UI display with human-readable date strings.
 * Limitations: Uses SimpleDateFormat which is not thread-safe (though safe on UI thread);
 *              relies on legacy Calendar APIs for date comparison; does not
 *              support time zones beyond the device default without modification.
 */


public class EmotionEvent {

    private Emotion emotion;
    private long timestamp;
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());

    public EmotionEvent() {
    }

    public EmotionEvent(Emotion emotion, long timestamp) {
        this.emotion = emotion;
        this.timestamp = timestamp;
    }

    public EmotionEvent(Emotion emotion) {
        this.emotion = emotion;
        this.timestamp = System.currentTimeMillis();
    }


    public Emotion getEmotion() {
        return emotion;
    }

    public void setEmotion(Emotion emotion) {
        this.emotion = emotion;
    }


    public long getTimestamp() {
        return timestamp;
    }


    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }


    public String getFormattedDateTime() {
        return DATE_FORMAT.format(new Date(timestamp));
    }


    public String getFormattedTime() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        return timeFormat.format(new Date(timestamp));
    }


    public Date getDateOnly() {
        Date date = new Date(timestamp);
        // reset the time to start of the day for comparisons to be made
        date.setHours(0);
        date.setMinutes(0);
        date.setSeconds(0);
        return date;
    }


    public boolean isSameDay(EmotionEvent other) {
        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String thisDay = dayFormat.format(new Date(this.timestamp));
        String otherDay = dayFormat.format(new Date(other.timestamp));
        return thisDay.equals(otherDay);
    }


    @Override
    public String toString() {
        return "EmotionEvent{" +
                "emotion=" + emotion.getDisplayName() +
                ", timestamp=" + getFormattedDateTime() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        EmotionEvent that = (EmotionEvent) obj;
        return timestamp == that.timestamp && emotion == that.emotion;
    }

    @Override
    public int hashCode() {
        int result = emotion != null ? emotion.hashCode() : 0;
        result = 31 * result + (int) (timestamp ^ (timestamp >>> 32));
        return result;
    }
}