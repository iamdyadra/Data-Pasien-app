package com.ahmdrv.project_akhir_rivaldi.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ahmdrv.project_akhir_rivaldi.models.Buku;
import com.ahmdrv.project_akhir_rivaldi.R;

import java.util.List;

public class BukuAdapter extends RecyclerView.Adapter<BukuAdapter.ViewHolder> {
    private final List<Buku> daftarBuku;
    private final Context context;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public BukuAdapter(Context context, List<Buku> daftarBuku, OnItemClickListener listener) {
        this.context = context;
        this.daftarBuku = daftarBuku;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_buku, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Buku buku = daftarBuku.get(position);

        holder.textJudul.setText(buku.getTitle());
        holder.textPenulis.setText(buku.getAuthor());
        holder.textTanggal.setText(buku.getPublishDate());
        holder.itemView.setOnClickListener(v -> listener.onItemClick(position));
    }

    @Override
    public int getItemCount() {
        return daftarBuku.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textJudul, textPenulis,textTanggal;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textJudul = itemView.findViewById(R.id.textJudul);
            textPenulis = itemView.findViewById(R.id.textPenulis);
            textTanggal = itemView.findViewById(R.id.textTanggal);
        }
    }
}
