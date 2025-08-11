package com.example.myapplication.network.model;

import com.google.gson.annotations.SerializedName;

public class TmdbMovie {
    public int id;
    public String title;

    @SerializedName("poster_path")
    public String posterPath;

    public String overview;

    @SerializedName("release_date")
    public String releaseDate;
}
