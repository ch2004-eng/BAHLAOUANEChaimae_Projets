package com.example.moviesapp_bahlaouane;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MovieResponse {
    @SerializedName("results")
    private List<MyMovieData> movies;

    public List<MyMovieData> getMovies() {
        return movies;
    }
}