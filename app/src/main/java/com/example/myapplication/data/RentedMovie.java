package com.example.myapplication.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "rented_movies")
public class RentedMovie {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;
    public String title;
    public String posterPath;
    public String overview;
    public String returnDate; // Format "yyyy-MM-dd"


    // 🟢 Constructeur utilisé par Room
    public RentedMovie(int userId, String title, String posterPath, String overview) {
        this.userId = userId;
        this.title = title;
        this.posterPath = posterPath;
        this.overview = overview;
    }

    // 🔵 Constructeur vide requis par Room (optionnel ici, mais clair)
    @Ignore
    public RentedMovie() {
    }
}
