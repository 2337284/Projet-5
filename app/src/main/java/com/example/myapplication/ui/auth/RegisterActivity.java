package com.example.myapplication.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.dao.UserDao;
import com.example.myapplication.data.model.User;
import com.example.myapplication.utils.HashUtil;
import com.example.myapplication.data.database.AppDatabase;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private EditText name, email, password;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_register);

        name = findViewById(R.id.et_name);
        email = findViewById(R.id.et_email);
        password = findViewById(R.id.et_password);
        userDao = AppDatabase.getInstance(this).userDao();

        findViewById(R.id.btn_register).setOnClickListener(v -> {
            String nameStr = name.getText().toString().trim();
            String emailStr = email.getText().toString().trim();
            String passStr = password.getText().toString().trim();

            if (nameStr.isEmpty() || emailStr.isEmpty() || passStr.isEmpty()) {
                Toast.makeText(this, "Tous les champs sont requis", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                User existingUser = userDao.findByEmail(emailStr);
                if (existingUser != null) {
                    runOnUiThread(() -> Toast.makeText(this, "Email déjà utilisé", Toast.LENGTH_SHORT).show());
                    return;
                }

                User user = new User();
                user.name = nameStr;
                user.email = emailStr;
                user.passwordHash = HashUtil.sha256(passStr);
                user.createdAt = System.currentTimeMillis();

                userDao.insert(user);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Inscription réussie !", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                });
            });
        });
    }
}
