package com.dyadra.Project_Akhir_DyadraYusufMaulana.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dyadra.Project_Akhir_DyadraYusufMaulana.R;
import com.dyadra.Project_Akhir_DyadraYusufMaulana.models.Pasien;

import java.util.List;

public class PasienAdapter extends RecyclerView.Adapter<PasienAdapter.ViewHolder> {

    private final List<Pasien> daftarPasien;
    private final Context context;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public PasienAdapter(Context context, List<Pasien> daftarPasien, OnItemClickListener listener) {
        this.context = context;
        this.daftarPasien = daftarPasien;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pasien, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pasien pasien = daftarPasien.get(position);

        holder.textId.setText("ID: " + pasien.getIdPasien());
        holder.textNama.setText("Nama: " + pasien.getNama());
        holder.textAlamat.setText("Alamat: " + pasien.getAlamat());
        holder.textJenisKelamin.setText("Jenis Kelamin: " + ("L".equals(pasien.getJenisKelamin()) ? "Laki-laki" : "Perempuan"));
        holder.textTanggalLahir.setText("Tanggal Lahir: " + pasien.getTanggalLahir());
        holder.textKeluhan.setText("Keluhan: " + pasien.getKeluhan());

        // Posisi dibaca saat diklik, karena bisa bergeser setelah ada data yang dihapus.
        holder.itemView.setOnClickListener(v -> {
            int posisi = holder.getAdapterPosition();
            if (posisi != RecyclerView.NO_POSITION) {
                listener.onItemClick(posisi);
            }
        });
    }

    @Override
    public int getItemCount() {
        return daftarPasien.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textId, textNama, textAlamat, textJenisKelamin, textTanggalLahir, textKeluhan;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textId = itemView.findViewById(R.id.textId);
            textNama = itemView.findViewById(R.id.textNama);
            textAlamat = itemView.findViewById(R.id.textAlamat);
            textJenisKelamin = itemView.findViewById(R.id.textJenisKelamin);
            textTanggalLahir = itemView.findViewById(R.id.textTanggalLahir);
            textKeluhan = itemView.findViewById(R.id.textKeluhan);
        }
    }
}
