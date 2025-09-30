package com.example.imanhas_emotilog;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Purpose: Binds a list of EmotionEvent objects to RecyclerView rows (emoji, name, timestamp).
 * Design rationale: Minimal ViewHolder + simple adapter; updates via update(...) then
 *                   notifyDataSetChanged() to keep code straightforward for A1.
 * Limitations: No DiffUtil for granular updates; no item click handling; assumes row layout
 *              IDs (tvEmoji, tvEmotion, tvTimestamp) exist.
 */

public class EmotionEventAdapter extends RecyclerView.Adapter<EmotionEventAdapter.EmotionEventViewHolder> {

    private List<EmotionEvent> data = new ArrayList<>();

    public EmotionEventAdapter(List<EmotionEvent> initial) {
        if (initial != null) data = new ArrayList<>(initial);
    }

    /** Call when repository data changes. */
    public void update(List<EmotionEvent> newData) {
        data = (newData == null) ? new ArrayList<>() : new ArrayList<>(newData);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EmotionEventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_emotion_event, parent, false);
        return new EmotionEventViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull EmotionEventViewHolder holder, int position) {
        EmotionEvent event = data.get(position);
        holder.tvEmoji.setText(event.getEmotion().getEmoji());
        holder.tvEmotion.setText(event.getEmotion().getDisplayName());   // matches tvEmotion
        holder.tvTimestamp.setText(event.getFormattedDateTime());        // matches tvTimestamp
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class EmotionEventViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvEmotion, tvTimestamp;

        public EmotionEventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvEmotion = itemView.findViewById(R.id.tvEmotion);       // <- changed
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);   // <- changed
        }
    }
}
