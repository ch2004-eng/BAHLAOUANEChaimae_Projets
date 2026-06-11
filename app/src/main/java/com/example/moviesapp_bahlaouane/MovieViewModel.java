package com.example.moviesapp_bahlaouane;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;

public class MovieViewModel extends AndroidViewModel {
    private final MovieRepository repository;
    private final LiveData<List<MyMovieData>> movies;
    private final LiveData<List<MyMovieData>> favorites;

    public MovieViewModel(@NonNull Application application) {
        super(application);
        repository = MovieRepository.getInstance(application);
        movies = repository.getAllMovies();
        favorites = repository.getFavorites();
        refreshMovies("Popular");
    }

    public LiveData<List<MyMovieData>> getMovies() {
        return movies;
    }

    public LiveData<List<MyMovieData>> getFavorites() {
        return favorites;
    }

    public void refreshMovies(String category) {
        repository.refreshMovies(category, null);
    }
    
    public void refreshMovies(String category, MovieRepository.OnRefreshCallback callback) {
        repository.refreshMovies(category, callback);
    }

    public void toggleFavorite(MyMovieData movie) {
        repository.toggleFavorite(movie);
    }

    public void getMovieDetails(int movieId, retrofit2.Callback<MyMovieData> callback) {
        repository.getMovieDetails(movieId, callback);
    }

    public void getMovieVideos(int movieId, retrofit2.Callback<VideoResponse> callback) {
        repository.getMovieVideos(movieId, callback);
    }
}