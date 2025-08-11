package com.example.myapplication.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.myapplication.R;
import com.example.myapplication.utils.SessionManager;

public class LoginFragment extends Fragment {

    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle b) {
        View view = inf.inflate(R.layout.fragment_login, container, false);

        sessionManager = new SessionManager(requireContext());

        EditText usernameEditText = view.findViewById(R.id.et_username);
        Button loginButton = view.findViewById(R.id.btn_login);

        loginButton.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString().trim();

            if (TextUtils.isEmpty(username)) {
                Toast.makeText(getContext(), "Veuillez entrer un nom", Toast.LENGTH_SHORT).show();
            } else {
                sessionManager.saveUsername(username);
                Toast.makeText(getContext(), "Bienvenue " + username, Toast.LENGTH_SHORT).show();

                // Rediriger vers l'accueil
                Navigation.findNavController(view).navigate(R.id.movieListFragment);

            }
        });

        return view;
    }
}
