package com.example.myapplication.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "rentals")
public class Rental {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;
    public int movieId;

    public long rentalDate;
    public Long returnDate; // Nullable
}
