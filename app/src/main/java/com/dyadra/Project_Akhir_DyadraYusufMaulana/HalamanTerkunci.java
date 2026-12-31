package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

/** Induk halaman yang hanya boleh dibuka setelah login. Kalau sesinya habis, kembali ke halaman login. */
public abstract class HalamanTerkunci extends AppCompatActivity {

    @Override
    protected void onResume() {
        super.onResume();
        if (!new AkunManager(this).sesiAktif()) {
            keLogin();
        }
    }

    protected void keLogin() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
