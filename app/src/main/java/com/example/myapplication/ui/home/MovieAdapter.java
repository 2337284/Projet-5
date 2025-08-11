package com.example.myapplication.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;
import android.os.Bundle;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.network.model.TmdbMovie;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<TmdbMovie> movies;

    public void setMovies(List<TmdbMovie> movies) {
        this.movies = movies;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int vType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        TmdbMovie movie = movies.get(position);
        holder.title.setText(movie.title);

        Glide.with(holder.itemView.getContext())
                .load("https://image.tmdb.org/t/p/w500" + movie.posterPath)
                .into(holder.poster);

        // 🚫 Cache le bouton "Retourner" car ce n'est pas un film déjà loué
        holder.returnBtn.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("movieTitle", movie.title);
            bundle.putString("posterPath", movie.posterPath);
            bundle.putString("overview", movie.overview);

            androidx.navigation.Navigation.findNavController(holder.itemView)
                    .navigate(R.id.movieDetailsFragment, bundle);
        });
    }

    @Override
    public int getItemCount() {
        return (movies == null) ? 0 : movies.size();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView poster;
        Button returnBtn;

        MovieViewHolder(View v) {
            super(v);
            title = v.findViewById(R.id.tv_title);
            poster = v.findViewById(R.id.iv_poster);
            returnBtn = v.findViewById(R.id.btn_return); // ✔️ important : pour pouvoir le cacher
        }
    }
}
