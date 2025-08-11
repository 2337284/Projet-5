package com.example.myapplication.data.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.myapplication.data.RentedMovie;
import com.example.myapplication.data.RentedMovieDao;
import com.example.myapplication.data.dao.UserDao;
import com.example.myapplication.data.model.User;

@Database(entities = {User.class, RentedMovie.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    // ✅ Ces méthodes sont OBLIGATOIRES
    public abstract UserDao userDao();
    public abstract RentedMovieDao rentedMovieDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "movie_rental_db"
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }
}
