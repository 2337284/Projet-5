package com.example.myapplication.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.data.dao.UserDao;
import com.example.myapplication.data.model.User;
import com.example.myapplication.utils.HashUtil;
import com.example.myapplication.utils.SessionManager;

import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private EditText email, password;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.et_email);
        password = findViewById(R.id.et_password);
        userDao = AppDatabase.getInstance(this).userDao();

        findViewById(R.id.btn_login).setOnClickListener(v -> {
            String emailStr = email.getText().toString().trim();
            String passStr = password.getText().toString().trim();

            if (emailStr.isEmpty() || passStr.isEmpty()) {
                Toast.makeText(this, "Champs requis", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                User u = userDao.findByEmail(emailStr);
                if (u != null && u.passwordHash.equals(HashUtil.sha256(passStr))) {
                    SessionManager session = new SessionManager(this);
                    session.saveUsername(u.name);
                    session.saveUserId(u.id);

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Identifiants invalides", Toast.LENGTH_SHORT).show());
                }
            });
        });

        findViewById(R.id.btn_to_register).setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish(); // 🔄 Retour propre
        });
    }
}
