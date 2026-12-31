package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.dyadra.Project_Akhir_DyadraYusufMaulana.adapters.PasienAdapter;
import com.dyadra.Project_Akhir_DyadraYusufMaulana.models.Pasien;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DataPasienActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private PasienAdapter adapter;
    private List<Pasien> daftarPasien;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pasien);

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) {
                filterPasien(query);
                return true;
            }

            @Override public boolean onQueryTextChange(String newText) {
                filterPasien(newText);
                return true;
            }
        });

        dbHelper = new DatabaseHelper(this);
        daftarPasien = new ArrayList<>();
        adapter = new PasienAdapter(this, daftarPasien, this::showOptionsDialog);

        recyclerView = findViewById(R.id.recyclerPasien);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        daftarPasien.addAll(fetchPasienFromDatabase());
        adapter.notifyDataSetChanged();

        FloatingActionButton fab = findViewById(R.id.fabTambah);
        fab.setOnClickListener(v -> showFormDialog(null));
    }

    private void showFormDialog(@Nullable Integer editIndex) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(editIndex == null ? "Tambah Pasien" : "Edit Pasien");

        View view = getLayoutInflater().inflate(R.layout.dialog_form_pasien, null);

        EditText inputNama = view.findViewById(R.id.inputNama);
        EditText inputAlamat = view.findViewById(R.id.inputAlamat);
        EditText inputJenisKelamin = view.findViewById(R.id.inputJenisKelamin);
        EditText inputTanggalLahir = view.findViewById(R.id.inputTanggalLahir);
        EditText inputKeluhan = view.findViewById(R.id.inputKeluhan);

        AlertDialog dialog = builder
                .setView(view)
                .setPositiveButton("Simpan", null)
                .setNegativeButton("Batal", (d, w) -> d.dismiss())
                .create();

        inputTanggalLahir.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(DataPasienActivity.this,
                    (view1, year1, monthOfYear, dayOfMonth) -> {
                        String date = String.format(Locale.US, "%04d-%02d-%02d", year1, monthOfYear + 1, dayOfMonth);
                        inputTanggalLahir.setText(date);
                    }, year, month, day);
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            datePickerDialog.show();
        });

        if (editIndex != null) {
            Pasien pasien = daftarPasien.get(editIndex);
            inputNama.setText(pasien.getNama());
            inputAlamat.setText(pasien.getAlamat());
            inputJenisKelamin.setText(pasien.getJenisKelamin());
            inputTanggalLahir.setText(pasien.getTanggalLahir());
            inputKeluhan.setText(pasien.getKeluhan());
        }

        dialog.setOnShowListener(dlg -> {
            Button simpanButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            simpanButton.setOnClickListener(v -> {
                String nama = inputNama.getText().toString().trim();
                String alamat = inputAlamat.getText().toString().trim();
                String jk = inputJenisKelamin.getText().toString().trim();
                String tgl = inputTanggalLahir.getText().toString().trim();
                String keluhan = inputKeluhan.getText().toString().trim();

                if (nama.isEmpty() || alamat.isEmpty() || jk.isEmpty() || tgl.isEmpty() || keluhan.isEmpty()) {
                    Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!jk.equalsIgnoreCase("L") && !jk.equalsIgnoreCase("P")) {
                    Toast.makeText(this, "Jenis kelamin diisi L atau P", Toast.LENGTH_SHORT).show();
                    return;
                }
                jk = jk.toUpperCase(Locale.ROOT);

                boolean success;
                if (editIndex == null) {
                    success = dbHelper.insertPasien(nama, alamat, jk, tgl, keluhan);
                } else {
                    int id = daftarPasien.get(editIndex).getIdPasien();
                    success = dbHelper.updatePasien(id, nama, alamat, jk, tgl, keluhan);
                }

                if (success) {
                    daftarPasien.clear();
                    daftarPasien.addAll(fetchPasienFromDatabase());
                    adapter.notifyDataSetChanged();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void showOptionsDialog(int index) {
        String[] options = {"Edit", "Hapus"};
        new AlertDialog.Builder(this)
                .setTitle("Pilih Aksi")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showFormDialog(index);
                    } else if (which == 1) {
                        new AlertDialog.Builder(this)
                                .setTitle("Konfirmasi Hapus")
                                .setMessage("Apakah kamu yakin ingin menghapus data pasien ini?")
                                .setPositiveButton("Hapus", (d, w) -> {
                                    int id = daftarPasien.get(index).getIdPasien();
                                    boolean success = dbHelper.deletePasien(id);
                                    if (success) {
                                        daftarPasien.remove(index);
                                        adapter.notifyItemRemoved(index);
                                        Toast.makeText(this, "Pasien berhasil dihapus", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(this, "Gagal menghapus pasien", Toast.LENGTH_SHORT).show();
                                    }
                                })
                                .setNegativeButton("Batal", null)
                                .show();
                    }
                })
                .show();
    }

    private List<Pasien> fetchPasienFromDatabase() {
        List<Pasien> pasienList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllPasien();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String nama = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAMA));
                String alamat = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ALAMAT));
                String jk = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JK));
                String tgl = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TGL_LAHIR));
                String keluhan = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_KELUHAN));
                pasienList.add(new Pasien(id, nama, alamat, jk, tgl, keluhan));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return pasienList;
    }

    private void filterPasien(String keyword) {
        List<Pasien> filtered = new ArrayList<>();
        for (Pasien pasien : fetchPasienFromDatabase()) {
            if (pasien.getNama().toLowerCase().contains(keyword.toLowerCase())) {
                filtered.add(pasien);
            }
        }
        daftarPasien.clear();
        daftarPasien.addAll(filtered);
        adapter.notifyDataSetChanged();
    }
}
