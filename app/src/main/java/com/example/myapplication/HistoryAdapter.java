package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private List<GameHistory> historyList;

    public HistoryAdapter(List<GameHistory> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GameHistory item = historyList.get(position);
        holder.tvDate.setText("Date: " + item.getDate());
        holder.tvLevel.setText("Level: " + item.getLevel());
        holder.tvAttempts.setText("Attempts: " + item.getAttempts());
        holder.tvResult.setText(item.getResult());
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvLevel, tvAttempts, tvResult;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvLevel = itemView.findViewById(R.id.tvHistoryLevel);
            tvAttempts = itemView.findViewById(R.id.tvHistoryAttempts);
            tvResult = itemView.findViewById(R.id.tvHistoryResult);
        }
    }
}