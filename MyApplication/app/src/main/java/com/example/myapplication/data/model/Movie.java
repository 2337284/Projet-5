package com.example.myapplication.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "movies")
public class Movie {
    @PrimaryKey
    public int id; // même ID que TMDB pour éviter duplicata

    public String title;
    public String genre;
    public int releaseYear;
    public String language;
    public String country;
    public String actors;
    public String director;
    public String imageUrl;
    public String trailerUrl;
    public int availableCopies;
}
