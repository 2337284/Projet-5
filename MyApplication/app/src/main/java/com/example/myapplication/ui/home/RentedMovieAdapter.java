package com.example.myapplication.ui.home;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.RentedMovie;
import com.example.myapplication.data.database.AppDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class RentedMovieAdapter extends RecyclerView.Adapter<RentedMovieAdapter.ViewHolder> {

    private List<RentedMovie> rentedMovies;
    private final AppDatabase db;
    private final boolean isRentedMode;
    private final Context context;

    public RentedMovieAdapter(Context context, boolean isRentedMode) {
        this.context = context;
        this.db = AppDatabase.getInstance(context);
        this.isRentedMode = isRentedMode;
    }

    public void setRentedMovies(List<RentedMovie> rentedMovies) {
        this.rentedMovies = rentedMovies;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int pos) {
        RentedMovie movie = rentedMovies.get(pos);
        holder.title.setText(movie.title);

        Glide.with(holder.itemView.getContext())
                .load("https://image.tmdb.org/t/p/w500" + movie.posterPath)
                .into(holder.poster);

        if (!isRentedMode) {
            holder.returnBtn.setVisibility(View.GONE);
            holder.deleteBtn.setVisibility(View.GONE);
            return;
        }

        holder.returnBtn.setVisibility(View.VISIBLE);

        if (movie.returnDate != null && !movie.returnDate.isEmpty()) {
            holder.returnBtn.setText("🔁 Retourné");
            holder.returnBtn.setEnabled(false);

            holder.deleteBtn.setVisibility(View.VISIBLE);
            holder.deleteBtn.setOnClickListener(v -> {
                Executors.newSingleThreadExecutor().execute(() -> {
                    db.rentedMovieDao().delete(movie);
                    rentedMovies.remove(pos);

                    ((Activity) context).runOnUiThread(() -> {
                        notifyItemRemoved(pos);
                        notifyItemRangeChanged(pos, getItemCount());
                        Toast.makeText(context, "Film supprimé ❌", Toast.LENGTH_SHORT).show();
                    });
                });
            });
        } else {
            holder.deleteBtn.setVisibility(View.GONE);

            holder.returnBtn.setText("Retourner");
            holder.returnBtn.setEnabled(true);

            holder.returnBtn.setOnClickListener(v -> {
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                Executors.newSingleThreadExecutor().execute(() -> {
                    db.rentedMovieDao().updateReturnDate(movie.id, today);
                    movie.returnDate = today;

                    ((Activity) context).runOnUiThread(() -> {
                        notifyItemChanged(pos);
                        Toast.makeText(context, "Film retourné ✅", Toast.LENGTH_SHORT).show();
                    });
                });
            });
        }
    }

    @Override
    public int getItemCount() {
        return (rentedMovies == null) ? 0 : rentedMovies.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView poster;
        Button returnBtn, deleteBtn;

        ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tv_title);
            poster = itemView.findViewById(R.id.iv_poster);
            returnBtn = itemView.findViewById(R.id.btn_return);
            deleteBtn = itemView.findViewById(R.id.btn_delete);
        }
    }
}
