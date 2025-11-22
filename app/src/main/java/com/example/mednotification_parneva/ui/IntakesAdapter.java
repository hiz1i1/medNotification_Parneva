package com.example.mednotification_parneva.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mednotification_parneva.R;
import com.example.mednotification_parneva.model.Intake;
import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class IntakesAdapter extends RecyclerView.Adapter<IntakesAdapter.IntakeViewHolder> {

    public interface OnTakeClickListener {
        void onTakeClick(Intake intake);
    }

    private List<Intake> items = new ArrayList<>();
    private final OnTakeClickListener listener;

    public IntakesAdapter(OnTakeClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Intake> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public IntakeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_intake, parent, false);
        return new IntakeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull IntakeViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }


    // ---------------------------------------------------------
    //                  ВНУТРЕННИЙ КЛАСС ViewHolder
    // ---------------------------------------------------------
    static class IntakeViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvTime, tvStatus;
        Button btnTake;
        ImageButton btnMore;

        public IntakeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnTake = itemView.findViewById(R.id.btnTake);
            btnMore = itemView.findViewById(R.id.btnMore);
        }

        void bind(Intake intake, OnTakeClickListener listener) {

            if (intake.getMedicine() != null) {
                tvName.setText(intake.getMedicine().getName());
            } else {
                tvName.setText("Без названия");
            }

            tvTime.setText(intake.getScheduledAt());
            tvStatus.setText(intake.isTaken() ? "Принято" : "Не принято");
            btnTake.setEnabled(!intake.isTaken());

            // Кнопка "Принято"
            btnTake.setOnClickListener(v -> listener.onTakeClick(intake));

            // Меню (три точки)
            btnMore.setOnClickListener(v -> showMenu(v, intake));
        }


        // --- POPUP MENU (редактировать / удалить)
        private void showMenu(View v, Intake intake) {
            PopupMenu menu = new PopupMenu(v.getContext(), v);
            menu.inflate(R.menu.menu_actions);

            menu.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();

                if (id == R.id.action_edit) {
                    Intent intent = new Intent(v.getContext(), EditIntakeActivity.class);
                    intent.putExtra("INTAKE_ID", intake.getId());
                    v.getContext().startActivity(intent);
                    return true;
                }

                if (id == R.id.action_delete) {
                    deleteIntake(v, intake);
                    return true;
                }

                return false;
            });

            menu.show();
        }


        // --- УДАЛЕНИЕ
        private void deleteIntake(View v, Intake intake) {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Удалить приём?")
                    .setMessage("Вы уверены, что хотите удалить этот приём?")
                    .setPositiveButton("Удалить", (d, w) -> {

                        ApiService api = RetrofitClient.getApiService();

                        api.deleteIntake(intake.getId()).enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                Toast.makeText(v.getContext(), "Удалено", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                Toast.makeText(v.getContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                            }
                        });

                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        }

    }
}