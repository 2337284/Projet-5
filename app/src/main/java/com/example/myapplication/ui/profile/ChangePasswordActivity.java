package com.example.myapplication.ui.profile;

import com.example.myapplication.data.dao.UserDao;
import com.example.myapplication.data.model.User;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;
import com.example.myapplication.utils.HashUtil;
import com.example.myapplication.utils.SessionManager;
import com.example.myapplication.data.database.AppDatabase;
import java.util.concurrent.Executors;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText oldPass, newPass, confirmPass;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_change_password);

        oldPass = findViewById(R.id.et_old_pass);
        newPass = findViewById(R.id.et_new_pass);
        confirmPass = findViewById(R.id.et_confirm_pass);

        findViewById(R.id.btn_update_pass).setOnClickListener(v -> updatePassword());
    }

    private void updatePassword() {
        String old = oldPass.getText().toString();
        String newP = newPass.getText().toString();
        String conf = confirmPass.getText().toString();

        if (old.isEmpty() || newP.isEmpty() || !newP.equals(conf)) {
            Toast.makeText(this, "Champs invalides ou non correspondants", Toast.LENGTH_SHORT).show();
            return;
        }

        if (old.equals(newP)) {
            Toast.makeText(this, "Le nouveau mot de passe doit être différent de l'ancien", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = new SessionManager(this).getUserId();
        Executors.newSingleThreadExecutor().execute(() -> {
            UserDao dao = AppDatabase.getInstance(this).userDao();
            User user = dao.findById(userId);
            if (user != null && user.passwordHash.equals(HashUtil.sha256(old))) {
                user.passwordHash = HashUtil.sha256(newP);
                dao.update(user); // ✅ Mise à jour

                runOnUiThread(() -> {
                    Toast.makeText(this, "Mot de passe mis à jour !", Toast.LENGTH_SHORT).show();
                    finish(); // ✅ Retour automatique au profil
                });
            } else {
                runOnUiThread(() -> Toast.makeText(this, "Ancien mot de passe incorrect", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
