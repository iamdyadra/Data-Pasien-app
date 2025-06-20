package com.ahmdrv.project_akhir_rivaldi;

import android.content.Intent;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

public class DashboardActivity extends androidx.appcompat.app.AppCompatActivity {
    private androidx.drawerlayout.widget.DrawerLayout drawerLayout;
    private ListView navList;
    private ImageView menuButton;

    ImageView sensor;

    private String[] drawerItems = {
            "Dashboard",
            "Data Buku",     // ✅ Item baru untuk CRUD buku
            "Profil",
            "Pengaturan",
            "Keluar"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        drawerLayout = findViewById(R.id.drawer_layout);
        navList = findViewById(R.id.nav_list);
        menuButton = findViewById(R.id.menu_button);
        sensor = findViewById(R.id.sensor);

        String currentActivity = getClass().getSimpleName();

        navList.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, drawerItems));

        //list view pada nav bar
        navList.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0: // Beranda
                    startActivity(new Intent(DashboardActivity.this, DashboardActivity.class));
                    break;
                case 1: // Buku
                    startActivity(new Intent(DashboardActivity.this, BukuActivity.class));
                    break;
                case 2: // Profil
                    startActivity(new Intent(DashboardActivity.this, DashboardActivity.class));
                    break;
                case 3: // Pengaturan
                    startActivity(new Intent(DashboardActivity.this, MainActivity.class));
                    break;
                case 4: // Keluar
                    logout(); // atau tampilkan dialog keluar/log out
                    break;
                default:
                    Toast.makeText(this, "Menu tidak dikenali", Toast.LENGTH_SHORT).show();
            }

            drawerLayout.closeDrawer(navList); // Tutup drawer setelah memilih item
        });

        menuButton.setOnClickListener(v -> drawerLayout.openDrawer(navList));
    }

    protected void logout()
    {
        SharedPreferences sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.clear();
        editor.apply();

        finish();
    }

    public void onFeature1Click(View view) {
//        Toast.makeText(this, "Fitur Info diklik", Toast.LENGTH_SHORT).show();

        //pindah ke activit sensor
        sensor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, SensorActivity.class);
                startActivity(intent);
            }
        });
    }

    public void onMapClick(View view)
    {
        Intent intent = new Intent(DashboardActivity.this, MapActivity.class);
        startActivity(intent);
    }
}