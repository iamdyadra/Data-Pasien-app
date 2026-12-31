package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        AkunManager akun = new AkunManager(this);
        if (akun.sesiAktif()) {
            bukaDashboard();
            return;
        }

        TextView titleLogin = findViewById(R.id.titleLogin);
        TextView textPetunjuk = findViewById(R.id.textPetunjuk);
        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        // Pertama kali dibuka, halaman ini dipakai untuk membuat akun.
        boolean akunBaru = !akun.sudahAdaAkun();
        if (akunBaru) {
            titleLogin.setText("Buat Akun");
            textPetunjuk.setVisibility(View.VISIBLE);
            btnLogin.setText("Buat Akun");
        }

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (akunBaru) {
                if (username.isEmpty()) {
                    etUsername.setError("Username harus diisi");
                    return;
                }
                if (password.length() < AkunManager.PANJANG_PASSWORD_MIN) {
                    etPassword.setError("Minimal " + AkunManager.PANJANG_PASSWORD_MIN + " karakter");
                    return;
                }
                akun.buatAkun(username, password);
            }

            if (akun.masuk(username, password)) {
                bukaDashboard();
            } else {
                Toast.makeText(this, "Username atau password yang Anda masukkan tidak sesuai.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bukaDashboard() {
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
