package com.example.imanhas_emotilog;

/**
 * Purpose: Represents a fixed set of predefined 6 emotions (Happy, Sad, Angry, etc.)
 *           with a display name and emoji. Used throughout the app as a
 *           way to reference an emotion.
 * Design rationale: Implemented as a final class with static final instances.
 *                   Provides helper methods like values() and fromDisplayName()
 *                   so it can behave similarly to an enum while remaining flexible.
 * Limitations: Cannot dynamically add new emotions without changing code;
 *              relies on manual maintenance of the ALL array.
 */

public final class Emotion {
    private final String displayName;
    private final String emoji;

    public static final Emotion HAPPY   = new Emotion("Happy",   "😊");
    public static final Emotion SAD     = new Emotion("Sad",     "😢");
    public static final Emotion ANGRY   = new Emotion("Angry",   "😠");
    public static final Emotion EXCITED = new Emotion("Excited", "🤩");
    public static final Emotion CALM    = new Emotion("Calm",    "😌");
    public static final Emotion BORED   = new Emotion("Bored",   "😐");

    private static final Emotion[] ALL = { HAPPY, SAD, ANGRY, EXCITED, CALM, BORED };

    private Emotion(String displayName, String emoji) {
        this.displayName = displayName;
        this.emoji = emoji;
    }

    public String getDisplayName() { return displayName; }
    public String getEmoji() { return emoji; }

    public static Emotion[] values() { return ALL.clone(); }

    public static Emotion fromDisplayName(String name) {
        if (name == null) return HAPPY;               // safe fallback
        for (Emotion e : ALL) if (e.displayName.equalsIgnoreCase(name)) return e;
        return HAPPY;
    }

    @Override public String toString() { return displayName; }
}
