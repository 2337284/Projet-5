package com.example.myapplication.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.data.RentedMovie;
import com.example.myapplication.utils.SessionManager;

public class MovieDetailsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle b) {
        View view = inf.inflate(R.layout.fragment_movie_details, container, false);

        TextView titleText = view.findViewById(R.id.details_title);
        TextView overviewText = view.findViewById(R.id.details_overview);
        ImageView posterImage = view.findViewById(R.id.details_poster);
        Button rentButton = view.findViewById(R.id.button_rent);

        Bundle args = getArguments();
        if (args != null) {
            String title = args.getString("movieTitle");
            String posterPath = args.getString("posterPath");
            String overview = args.getString("overview");

            titleText.setText(title);
            overviewText.setText(overview);

            Glide.with(this)
                    .load("https://image.tmdb.org/t/p/w500" + posterPath)
                    .into(posterImage);

            AppDatabase db = AppDatabase.getInstance(requireContext());
            SessionManager session = new SessionManager(requireContext());
            int userId = session.getUserId();

            new Thread(() -> {
                RentedMovie existing = db.rentedMovieDao().findByTitleForUser(userId, title);
                int rentedCount = db.rentedMovieDao().countRentedMoviesForUser(userId); // ✅

                requireActivity().runOnUiThread(() -> {
                    if (existing != null) {
                        rentButton.setText("✅ Déjà loué");
                        rentButton.setEnabled(false);
                    } else if (rentedCount >= 5) {
                        rentButton.setText("❌ Limite atteinte");
                        rentButton.setEnabled(false);
                        Toast.makeText(getContext(), "Vous avez déjà loué 5 films.", Toast.LENGTH_LONG).show();
                    } else {
                        rentButton.setOnClickListener(v -> {
                            RentedMovie movie = new RentedMovie(userId, title, posterPath, overview);

                            new Thread(() -> {
                                db.rentedMovieDao().insert(movie);
                                requireActivity().runOnUiThread(() -> {
                                    rentButton.setText("✅ Loué !");
                                    rentButton.setEnabled(false);
                                });
                            }).start();
                        });
                    }
                });
            }).start();
        }

        return view;
    }
}
