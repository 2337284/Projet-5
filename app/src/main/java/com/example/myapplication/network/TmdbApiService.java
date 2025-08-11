package com.example.myapplication.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

import com.example.myapplication.network.model.TmdbResponse;

public interface TmdbApiService {
    @GET("movie/popular")
    Call<TmdbResponse> getPopularMovies(@Query("api_key") String apiKey);
}
