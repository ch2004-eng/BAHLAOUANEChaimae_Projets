package com.example.moviesapp_bahlaouane;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "movies")
public class MyMovieData {
    @PrimaryKey
    @SerializedName("id")
    private int movieId;

    @SerializedName("title")
    private String movieName;

    @SerializedName("release_date")
    private String movieDate;

    @SerializedName("poster_path")
    private String movieImage;

    @SerializedName("overview")
    private String movieDescription;

    @SerializedName("backdrop_path")
    private String backdropPath;

    @SerializedName("vote_average")
    private double voteAverage;

    @androidx.room.ColumnInfo(name = "is_favorite")
    private boolean isFavorite = false;

    public MyMovieData(int movieId, String movieName, String movieDate, String movieImage, String backdropPath, double voteAverage, String movieDescription) {
        this.movieId = movieId;
        this.movieName = movieName;
        this.movieDate = movieDate;
        this.movieImage = movieImage;
        this.backdropPath = backdropPath;
        this.voteAverage = voteAverage;
        this.movieDescription = movieDescription;
    }

    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }

    public String getMovieName() { return movieName; }
    public void setMovieName(String movieName) { this.movieName = movieName; }

    public String getMovieDate() { return movieDate; }
    public void setMovieDate(String movieDate) { this.movieDate = movieDate; }

    public String getMovieImage() { return movieImage; }
    public void setMovieImage(String movieImage) { this.movieImage = movieImage; }

    public String getMovieDescription() { return movieDescription; }
    public void setMovieDescription(String movieDescription) { this.movieDescription = movieDescription; }

    public String getBackdropPath() { return backdropPath; }
    public void setBackdropPath(String backdropPath) { this.backdropPath = backdropPath; }

    public double getVoteAverage() { return voteAverage; }
    public void setVoteAverage(double voteAverage) { this.voteAverage = voteAverage; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}