package com.example.moviesapp_bahlaouane;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MovieRepository {
    private static MovieRepository instance;
    private final MovieDao movieDao;
    private final TmdbApi tmdbApi;
    private final ExecutorService executorService;
    private final LiveData<List<MyMovieData>> allMovies;
    private final String API_KEY = "58807d426eb18ac7f7eabd5c0f7d63af";

    private MovieRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        movieDao = db.movieDao();
        allMovies = movieDao.getAllMovies();
        executorService = Executors.newFixedThreadPool(4);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.themoviedb.org/3/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        tmdbApi = retrofit.create(TmdbApi.class);
    }

    public static synchronized MovieRepository getInstance(Application application) {
        if (instance == null) {
            instance = new MovieRepository(application);
        }
        return instance;
    }

    public LiveData<List<MyMovieData>> getAllMovies() {
        return allMovies;
    }

    public LiveData<List<MyMovieData>> getFavorites() {
        return movieDao.getFavorites();
    }

    public void refreshMovies(String category, final OnRefreshCallback callback) {
        Call<MovieResponse> call;
        switch (category) {
            case "Top Rated":
                call = tmdbApi.getTopRatedMovies(API_KEY);
                break;
            case "Upcoming":
                call = tmdbApi.getUpcomingMovies(API_KEY);
                break;
            case "Popular":
            default:
                call = tmdbApi.getPopularMovies(API_KEY);
                break;
        }

        call.enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executorService.execute(() -> {
                        movieDao.refreshMovies(response.body().getMovies());
                        if (callback != null) callback.onSuccess();
                    });
                } else if (callback != null) {
                    callback.onError();
                }
            }

            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                if (callback != null) callback.onError();
            }
        });
    }

    public void toggleFavorite(MyMovieData movie) {
        executorService.execute(() -> {
            MyMovieData dbMovie = movieDao.getMovieByIdSync(movie.getMovieId());
            if (dbMovie != null) {
                // Si le film est déjà en base, on inverse son état
                dbMovie.setFavorite(!dbMovie.isFavorite());
                movieDao.insertMovie(dbMovie);
            } else {
                // Si le film n'est pas en base (ex: vient de l'API), on le marque favori et on l'insère
                movie.setFavorite(true);
                movieDao.insertMovie(movie);
            }
        });
    }

    public void getMovieDetails(int movieId, Callback<MyMovieData> callback) {
        tmdbApi.getMovieDetails(movieId, API_KEY).enqueue(callback);
    }

    public void getMovieVideos(int movieId, Callback<VideoResponse> callback) {
        tmdbApi.getMovieVideos(movieId, API_KEY).enqueue(callback);
    }

    public interface OnRefreshCallback {
        void onSuccess();
        void onError();
    }
}