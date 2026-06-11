package com.example.moviesapp_bahlaouane;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import java.util.List;

@Dao
public interface MovieDao {
    @Query("SELECT * FROM movies")
    LiveData<List<MyMovieData>> getAllMovies();

    @Query("SELECT * FROM movies WHERE is_favorite = 1")
    LiveData<List<MyMovieData>> getFavorites();

    @Query("SELECT * FROM movies WHERE movieId = :id LIMIT 1")
    MyMovieData getMovieByIdSync(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMovies(List<MyMovieData> movies);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMovie(MyMovieData movie);

    @Update
    void updateMovie(MyMovieData movie);

    @Query("DELETE FROM movies WHERE is_favorite = 0")
    void deleteAllNonFavorites();

    @Query("DELETE FROM movies WHERE movieId = :id")
    void deleteMovieById(int id);

    @Query("SELECT movieId FROM movies WHERE is_favorite = 1")
    List<Integer> getFavoriteIdsSync();

    @Transaction
    default void refreshMovies(List<MyMovieData> movies) {
        List<Integer> favoriteIds = getFavoriteIdsSync();
        if (favoriteIds != null) {
            for (MyMovieData movie : movies) {
                if (favoriteIds.contains(movie.getMovieId())) {
                    movie.setFavorite(true);
                }
            }
        }
        deleteAllNonFavorites();
        insertMovies(movies);
    }
}