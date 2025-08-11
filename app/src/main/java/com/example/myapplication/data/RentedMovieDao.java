package com.example.myapplication.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RentedMovieDao {

    @Insert
    void insert(RentedMovie movie);

    @Insert
    void insertAll(List<RentedMovie> movies);

    @Query("SELECT * FROM rented_movies WHERE userId = :userId")
    List<RentedMovie> getAllRentedMoviesForUser(int userId);

    @Query("SELECT * FROM rented_movies WHERE userId = :userId AND title = :title LIMIT 1")
    RentedMovie findByTitleForUser(int userId, String title);

    // ✅ Corrigé : ne compte que les films non retournés
    @Query("SELECT COUNT(*) FROM rented_movies WHERE userId = :userId AND returnDate IS NULL")
    int countRentedMoviesForUser(int userId);

    @Query("UPDATE rented_movies SET returnDate = :returnDate WHERE id = :movieId")
    void updateReturnDate(int movieId, String returnDate);

    @Query("DELETE FROM rented_movies WHERE userId = :userId")
    void deleteAllForUser(int userId);

    @Delete
    void delete(RentedMovie movie); // ✅ utilisé pour suppression unitaire
}
