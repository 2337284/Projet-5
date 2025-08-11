package com.example.myapplication.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.myapplication.data.model.Rental;

import java.util.List;

@Dao
public interface RentalDao {

    @Insert
    void insert(Rental rental);

    @Query("SELECT * FROM rentals WHERE userId = :userId AND returnDate IS NULL")
    LiveData<List<Rental>> getCurrentRentals(int userId);

    @Update
    void update(Rental rental);

    @Query("SELECT * FROM rentals WHERE userId = :userId")
    LiveData<List<Rental>> getAllRentalsForUser(int userId);
}
