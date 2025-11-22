package com.example.mednotification_parneva.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mednotification_parneva.R;
import com.example.mednotification_parneva.model.Medicine;
import com.example.mednotification_parneva.network.ApiService;

import java.util.ArrayList;
import java.util.List;

public class MedicinesAdapter extends RecyclerView.Adapter<MedicinesAdapter.MedViewHolder> {

    private List<Medicine> items = new ArrayList<>();

    public void setItems(List<Medicine> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicine, parent, false);
        return new MedViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MedViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class MedViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvDosage, tvForm, tvStatus;
        ImageButton btnMore;

        public MedViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvMedName);
            tvDosage = itemView.findViewById(R.id.tvMedDosage);
            tvForm = itemView.findViewById(R.id.tvMedForm);
            tvStatus = itemView.findViewById(R.id.tvMedStatus);
            btnMore = itemView.findViewById(R.id.btnMedMore);
        }

        void bind(Medicine m) {

            tvName.setText(m.getName());
            tvDosage.setText(m.getDosage());
            tvForm.setText(m.getFormType());
            tvStatus.setText(m.isActive() ? "Активно" : "Неактивно");

            btnMore.setOnClickListener(v -> showMenu(v, m));
        }

        private void showMenu(View v, Medicine med) {
            PopupMenu menu = new PopupMenu(v.getContext(), v);
            menu.inflate(R.menu.menu_actions);

            menu.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_edit) {
                    Intent i = new Intent(v.getContext(), EditMedicineActivity.class);
                    i.putExtra("MED_ID", med.getId());
                    v.getContext().startActivity(i);
                    return true;
                }

                if (item.getItemId() == R.id.action_delete) {
                    deleteMedicine(v, med);
                    return true;
                }

                return false;
            });

            menu.show();
        }

        private void deleteMedicine(View v, Medicine med) {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Удалить лекарство?")
                    .setMessage("Удалятся также все приёмы, связанные с этим лекарством.")
                    .setPositiveButton("Удалить", (d, w) -> {

                        ApiService api = com.example.mednotification_parneva.network.RetrofitClient.getApiService();

                        api.deleteMedicine(med.getId()).enqueue(new retrofit2.Callback<Void>() {
                            @Override
                            public void onResponse(retrofit2.Call<Void> call, retrofit2.Response<Void> response) {
                                Toast.makeText(v.getContext(), "Удалено", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                                Toast.makeText(v.getContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                            }
                        });

                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        }

    }

}
