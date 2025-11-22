package com.example.mednotification_parneva.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mednotification_parneva.R;
import com.example.mednotification_parneva.model.Intake;
import com.example.mednotification_parneva.model.Medicine;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<Intake> items = new ArrayList<>();
    private final SimpleDateFormat isoFormat =
            new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    public void setItems(List<Intake> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history_intake, parent, false);
        return new HistoryViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        holder.bind(items.get(position), isoFormat, dateFormat, timeFormat);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {

        TextView tvDate, tvTime, tvName, tvStatus;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvTime = itemView.findViewById(R.id.tvHistoryTime);
            tvName = itemView.findViewById(R.id.tvHistoryName);
            tvStatus = itemView.findViewById(R.id.tvHistoryStatus);
        }

        void bind(Intake intake,
                  SimpleDateFormat iso,
                  SimpleDateFormat df,
                  SimpleDateFormat tf) {

            String scheduled = intake.getScheduledAt();
            try {
                Date d = iso.parse(scheduled);
                tvDate.setText(df.format(d));
                tvTime.setText(tf.format(d));
            } catch (ParseException e) {
                tvDate.setText(scheduled);
                tvTime.setText("");
            }

            Medicine m = intake.getMedicine();
            tvName.setText(m != null ? m.getName() : "Неизвестно");

            tvStatus.setText(intake.isTaken() ? "Принято" : "Не принято");
        }
    }
}
