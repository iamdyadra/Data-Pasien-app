package com.ahmdrv.project_akhir_rivaldi;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ahmdrv.project_akhir_rivaldi.adapters.BukuAdapter;
import com.ahmdrv.project_akhir_rivaldi.models.Buku;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BukuActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private BukuAdapter adapter;
    private List<Buku> daftarBuku;
    private DatabaseHelper dbHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buku);

        SearchView searchView = findViewById(R.id.searchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterBuku(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterBuku(newText);
                return true;
            }
        });

        // Inisialisasi database
        dbHelper = new DatabaseHelper(this);

        // Inisialisasi daftar dan adapter
        daftarBuku = new ArrayList<>();
        adapter = new BukuAdapter(this, daftarBuku, this::showOptionsDialog);

        // Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerBuku);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Ambil data dari database dan tampilkan
        daftarBuku.addAll(fetchBooksFromDatabase());
        adapter.notifyDataSetChanged(); // ← Sekarang ini aman

        // Tombol tambah
        FloatingActionButton fab = findViewById(R.id.fabTambah);
        fab.setOnClickListener(v -> showFormDialog(null));
    }


    private void showFormDialog(@Nullable Integer editIndex) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(editIndex == null ? "Tambah Buku" : "Edit Buku");

        View view = getLayoutInflater().inflate(R.layout.dialog_form_buku, null);

        EditText inputJudul = view.findViewById(R.id.inputJudul);
        EditText inputPenulis = view.findViewById(R.id.inputPenulis);
        EditText inputTanggal = view.findViewById(R.id.inputTanggal);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Form Buku")
                .setView(view)
                .setPositiveButton("Simpan", null) // kita override nanti
                .setNegativeButton("Batal", (d, w) -> d.dismiss())
                .create();

        inputTanggal.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(BukuActivity.this,
                    (view1, year1, monthOfYear, dayOfMonth) -> {
                        String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year1, monthOfYear + 1, dayOfMonth);
                        inputTanggal.setText(date);
                    }, year, month, day);
            datePickerDialog.show();
        });


        if (editIndex != null) {
            Buku buku = daftarBuku.get(editIndex);
            inputJudul.setText(buku.getTitle());
            inputPenulis.setText(buku.getAuthor());
            inputTanggal.setText(buku.getPublishDate());
        }

        dialog.setOnShowListener(dlg -> {
            Button simpanButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            simpanButton.setOnClickListener(v -> {
                String judul = inputJudul.getText().toString().trim();
                String penulis = inputPenulis.getText().toString().trim();
                String tanggal = inputTanggal.getText().toString().trim();

                if(judul.isEmpty() || penulis.isEmpty() || tanggal.isEmpty()){
                    Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (editIndex == null) {
                    boolean success = dbHelper.insertBook(penulis, judul, tanggal);
                    if (success) {
                        daftarBuku.clear();
                        daftarBuku.addAll(fetchBooksFromDatabase());
                        adapter.notifyDataSetChanged();
                    }
                } else {
                    int id = daftarBuku.get(editIndex).getBookCode();
                    boolean updated = dbHelper.updateBook(id, penulis, judul, tanggal);
                    if (updated) {
                        daftarBuku.clear();
                        daftarBuku.addAll(fetchBooksFromDatabase());
                        adapter.notifyDataSetChanged();
                    }
                }

                dialog.dismiss();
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
                        // Dialog konfirmasi hapus
                        new AlertDialog.Builder(this)
                                .setTitle("Konfirmasi Hapus")
                                .setMessage("Apakah kamu yakin ingin menghapus buku ini?")
                                .setPositiveButton("Hapus", (d, w) -> {
                                    int id = daftarBuku.get(index).getBookCode();
                                    boolean success = dbHelper.deleteBook(id);
                                    if (success) {
                                        daftarBuku.remove(index);
                                        adapter.notifyItemRemoved(index);
                                        Toast.makeText(this, "Buku berhasil dihapus", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(this, "Gagal menghapus buku", Toast.LENGTH_SHORT).show();
                                    }
                                })
                                .setNegativeButton("Batal", null)
                                .show();
                    }
                })
                .show();
    }


    private List<Buku> fetchBooksFromDatabase() {
        List<Buku> bukuList = new ArrayList<>();

        Cursor cursor = dbHelper.getAllBooks();

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String author = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AUTHOR));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PUBLISH_DATE));

                bukuList.add(new Buku(id, author, title, date));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bukuList;
    }

    private void filterBuku(String keyword) {
        List<Buku> filtered = new ArrayList<>();
        for (Buku buku : fetchBooksFromDatabase()) {
            if (buku.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                filtered.add(buku);
            }
        }
        daftarBuku.clear();
        daftarBuku.addAll(filtered);
        adapter.notifyDataSetChanged();
    }


}

