package com.example.myapplication.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.network.TmdbApiService;
import com.example.myapplication.network.model.TmdbResponse;

import java.util.concurrent.Executors;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieListFragment extends Fragment {

    private MovieAdapter adapter;
    private static final String API_KEY = "3208ea0ee36732ee1c3734f805477fe7";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_movie_list, container, false);

        RecyclerView recycler = v.findViewById(R.id.recycler_movies);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MovieAdapter();
        recycler.setAdapter(adapter);

        fetchMovies();

        return v;
    }

    private void fetchMovies() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.themoviedb.org/3/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TmdbApiService service = retrofit.create(TmdbApiService.class);
        service.getPopularMovies(API_KEY).enqueue(new Callback<TmdbResponse>() {
            @Override
            public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> response) {
                if (response.isSuccessful()) {
                    adapter.setMovies(response.body().results);
                } else {
                    Toast.makeText(getContext(), "Erreur API TMDB", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TmdbResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Connexion échouée", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
