package com.example.myapplication.ui.profile;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.myapplication.data.model.User;
import com.example.myapplication.R;
import com.example.myapplication.ui.auth.LoginActivity;
import com.example.myapplication.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import com.example.myapplication.data.database.AppDatabase;
public class ProfileFragment extends Fragment {

    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        sessionManager = new SessionManager(requireContext());

        TextView usernameText = view.findViewById(R.id.profile_username);
        TextView emailText = view.findViewById(R.id.profile_email);
        TextView dateText = view.findViewById(R.id.profile_date);
        Button changePasswordBtn = view.findViewById(R.id.button_change_password);

        // Chargement user
        int userId = sessionManager.getUserId();
        AppDatabase db = AppDatabase.getInstance(requireContext());
        new Thread(() -> {
            User user = db.userDao().findById(userId);
            if (user != null) {
                requireActivity().runOnUiThread(() -> {
                    usernameText.setText("Bonjour, " + user.name);
                    emailText.setText("Email: " + user.email);

                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    dateText.setText("Inscrit le: " + sdf.format(new Date(user.createdAt)));
                });
            }
        }).start();

        changePasswordBtn.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ChangePasswordActivity.class));
        });

        view.findViewById(R.id.button_logout).setOnClickListener(v -> {
            sessionManager.clearSession();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }
}
