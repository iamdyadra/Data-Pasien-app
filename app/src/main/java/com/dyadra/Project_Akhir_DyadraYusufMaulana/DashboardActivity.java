package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import android.content.Intent;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

public class DashboardActivity extends androidx.appcompat.app.AppCompatActivity {
    private androidx.drawerlayout.widget.DrawerLayout drawerLayout;
    private ListView navList;
    private ImageView menuButton;

    private String[] drawerItems = {
            "Dashboard",
            "Data Pasien",
            "Maps",
            "Keluar"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        drawerLayout = findViewById(R.id.drawer_layout);
        navList = findViewById(R.id.nav_list);
        menuButton = findViewById(R.id.menu_button);

        navList.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, drawerItems));

        //list view pada nav bar
        navList.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0: // Dashboard, sudah di halaman ini
                    break;
                case 1:
                    startActivity(new Intent(this, DataPasienActivity.class));
                    break;
                case 2:
                    startActivity(new Intent(this, MapActivity.class));
                    break;
                case 3:
                    logout();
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

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    public void onPasienClick(View view) {
        startActivity(new Intent(this, DataPasienActivity.class));
    }

    public void onMapClick(View view)
    {
        Intent intent = new Intent(DashboardActivity.this, MapActivity.class);
        startActivity(intent);
    }
}