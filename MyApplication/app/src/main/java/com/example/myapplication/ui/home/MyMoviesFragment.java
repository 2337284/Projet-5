package com.example.myapplication.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.Toast;
import com.example.myapplication.R;
import com.example.myapplication.data.RentedMovie;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MyMoviesFragment extends Fragment {

    private RentedMovieAdapter adapter;
    private AppDatabase db;
    private int userId;
    private List<RentedMovie> allMovies = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle b) {
        View view = inflater.inflate(R.layout.fragment_my_movies, container, false);

        db = AppDatabase.getInstance(requireContext());
        userId = new SessionManager(requireContext()).getUserId();

        RecyclerView recycler = view.findViewById(R.id.recycler_rented_movies);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RentedMovieAdapter(requireContext(), true); // ✅ Loué uniquement
        recycler.setAdapter(adapter);

        SearchView searchView = view.findViewById(R.id.search_view);
        if (searchView != null) {
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override public boolean onQueryTextSubmit(String query) { return false; }

                @Override public boolean onQueryTextChange(String newText) {
                    filterMovies(newText);
                    return true;
                }
            });
        }

        view.findViewById(R.id.button_export).setOnClickListener(v -> exportMoviesToJson());
        view.findViewById(R.id.button_import).setOnClickListener(v -> importMoviesFromJson());
        view.findViewById(R.id.button_delete_all).setOnClickListener(v -> deleteAllMovies());

        loadRentedMovies(); // 🔄 Initial load

        return view;
    }

    private void filterMovies(String query) {
        List<RentedMovie> filtered = new ArrayList<>();
        for (RentedMovie movie : allMovies) {
            if (movie.title != null && movie.title.toLowerCase().contains(query.toLowerCase())) {
                filtered.add(movie);
            }
        }
        adapter.setRentedMovies(filtered);
    }

    private void loadRentedMovies() {
        new Thread(() -> {
            allMovies = db.rentedMovieDao().getAllRentedMoviesForUser(userId);
            requireActivity().runOnUiThread(() -> adapter.setRentedMovies(allMovies));
        }).start();
    }

    private void deleteAllMovies() {
        new Thread(() -> {
            db.rentedMovieDao().deleteAllForUser(userId);
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(getContext(), "Tous les films ont été supprimés", Toast.LENGTH_SHORT).show();
                loadRentedMovies();
            });
        }).start();
    }

    private void exportMoviesToJson() {
        new Thread(() -> {
            List<RentedMovie> rentedMovies = db.rentedMovieDao().getAllRentedMoviesForUser(userId);
            Gson gson = new Gson();
            String json = gson.toJson(rentedMovies);

            try {
                File file = new File(requireContext().getExternalFilesDir(null), "exported_movies.json");
                FileWriter writer = new FileWriter(file);
                writer.write(json);
                writer.close();

                requireActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Exporté vers : " + file.getAbsolutePath(), Toast.LENGTH_LONG).show()
                );
            } catch (IOException e) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Erreur export : " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    private void importMoviesFromJson() {
        File file = new File(requireContext().getExternalFilesDir(null), "exported_movies.json");

        if (!file.exists()) {
            Toast.makeText(getContext(), "Fichier non trouvé", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                Gson gson = new Gson();
                Type listType = new TypeToken<List<RentedMovie>>() {}.getType();
                List<RentedMovie> imported = gson.fromJson(reader, listType);
                reader.close();

                for (RentedMovie movie : imported) {
                    movie.id = 0;
                    movie.userId = userId;
                }

                db.rentedMovieDao().insertAll(imported);
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Importation réussie !", Toast.LENGTH_SHORT).show();
                    loadRentedMovies();
                });

            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Erreur import : " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }
}
