package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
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


        SharedPreferences sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE);
        boolean isLoggedIn = sharedPref.getBoolean("is_logged_in", false);
        long logTime = sharedPref.getLong("login_time", 0);
        long session = sharedPref.getLong("session_duration", 0);

        long currentTime = System.currentTimeMillis();
        boolean isSessionValid = (currentTime - logTime) < session;

        if (isLoggedIn && isSessionValid) {
            Intent dashboardIntent = new Intent(this,DashboardActivity.class);
            startActivity(dashboardIntent);
            finish();
            return;
        } else {
            SharedPreferences.Editor editor = sharedPref.edit();
            editor.clear();
            editor.apply();
        }

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

       btnLogin.setOnClickListener( e -> {

           String username = etUsername.getText().toString();
           String password = etPassword.getText().toString();

           if(username.equals("admin") && password.equals("admin")){

               long loginTime = System.currentTimeMillis();
               long sessionDuration = 3600000; // 1 jam dalam milidetik

               SharedPreferences loginPref = getSharedPreferences("user_prefs", MODE_PRIVATE);
               SharedPreferences.Editor editor = loginPref.edit();
               editor.putBoolean("is_logged_in", true);
               editor.putString("user_name", username);
               editor.putLong("login_time", loginTime);
               editor.putLong("session_duration", sessionDuration);
               editor.apply();

               Intent intent = new Intent(this, DashboardActivity.class);
               startActivity(intent);
               finish();

           }else{
               Toast.makeText(this,"Username atau password yang Anda masukkan tidak sesuai.",Toast.LENGTH_SHORT).show();
           }
       });
    }
}