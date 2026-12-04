package com.example.barista_app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.barista_app.R;
import com.example.barista_app.data.local.BrewEntry;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BrewHistoryAdapter extends RecyclerView.Adapter<BrewHistoryAdapter.BrewViewHolder> {

    public interface Listener {
        void onEntryDelete(BrewEntry entry);
    }

    private final List<BrewEntry> entries = new ArrayList<>();
    private final Listener listener;

    public BrewHistoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setEntries(List<BrewEntry> newEntries) {
        entries.clear();
        entries.addAll(newEntries);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BrewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_brew_history, parent, false);
        return new BrewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BrewViewHolder holder, int position) {
        holder.bind(entries.get(position));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    class BrewViewHolder extends RecyclerView.ViewHolder {

        private final TextView nameTextView;
        private final TextView summaryTextView;
        private final TextView dateTextView;
        private final ImageButton deleteButton;

        BrewViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.history_row_name);
            summaryTextView = itemView.findViewById(R.id.history_row_summary);
            dateTextView = itemView.findViewById(R.id.history_row_date);
            deleteButton = itemView.findViewById(R.id.history_row_delete);
        }

        void bind(BrewEntry entry) {
            Context context = itemView.getContext();
            nameTextView.setText(entry.getMethodName());
            summaryTextView.setText(context.getString(R.string.profile_row_summary,
                    entry.getWaterMl(), entry.getCoffeeGrams(), entry.getIntensity()));
            String date = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
                    .format(new Date(entry.getCreatedAt()));
            if (entry.getBrewSeconds() > 0) {
                String duration = String.format(Locale.getDefault(), "%02d:%02d",
                        entry.getBrewSeconds() / 60, entry.getBrewSeconds() % 60);
                dateTextView.setText(context.getString(R.string.history_row_date_with_time, date, duration));
            } else {
                dateTextView.setText(date);
            }
            deleteButton.setOnClickListener(v -> listener.onEntryDelete(entry));
        }
    }
}
