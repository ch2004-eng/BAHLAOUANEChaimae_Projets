package com.example.moviesapp_bahlaouane;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.example.moviesapp_bahlaouane.databinding.ActivityMovieDetailBinding;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieDetailActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private ActivityMovieDetailBinding binding;
    private MovieViewModel movieViewModel;
    private String trailerKey;
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private MyMovieData currentMovie;
    private List<MyMovieData> favoriteMovies = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMovieDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }

        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Observe favorites to update UI automatically
        movieViewModel.getFavorites().observe(this, favorites -> {
            this.favoriteMovies = favorites;
            updateFavoriteStatus();
        });

        int movieId = getIntent().getIntExtra("movieId", -1);
        String title = getIntent().getStringExtra("movieTitle");
        String overview = getIntent().getStringExtra("movieOverview");
        String poster = getIntent().getStringExtra("moviePoster");
        String backdrop = getIntent().getStringExtra("movieBackdrop");
        float rating = getIntent().getFloatExtra("movieRating", 0f);

        // AFFICHAGE IMMÉDIAT : On ne dépend plus du réseau pour le texte de base
        if (title != null) {
            currentMovie = new MyMovieData(movieId, title, "", poster, backdrop, (double) rating, overview);
            displayMovie(currentMovie);
        }

        if (movieId != -1) {
            loadMovieDetails(movieId);
        }

        binding.playButton.setOnClickListener(v -> playTrailer());
        binding.fabFavorite.setOnClickListener(v -> toggleFavorite());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void loadMovieDetails(int movieId) {
        // Fetch details from API using ViewModel
        movieViewModel.getMovieDetails(movieId, new Callback<MyMovieData>() {
            @Override
            public void onResponse(Call<MyMovieData> call, Response<MyMovieData> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentMovie = response.body();
                    updateFavoriteStatus();
                    displayMovie(currentMovie);
                }
            }

            @Override
            public void onFailure(Call<MyMovieData> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });

        // Fetch Trailer using ViewModel
        movieViewModel.getMovieVideos(movieId, new Callback<VideoResponse>() {
            @Override
            public void onResponse(Call<VideoResponse> call, Response<VideoResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getResults() != null) {
                    for (VideoResponse.VideoResult video : response.body().getResults()) {
                        if (video.getSite().equalsIgnoreCase("YouTube") && 
                           (video.getType().equalsIgnoreCase("Trailer") || video.getType().equalsIgnoreCase("Teaser"))) {
                            trailerKey = video.getKey();
                            binding.playButton.setVisibility(android.view.View.VISIBLE);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<VideoResponse> call, Throwable t) {
                binding.playButton.setVisibility(android.view.View.GONE);
            }
        });
    }

    private void updateFavoriteStatus() {
        if (currentMovie != null && favoriteMovies != null) {
            boolean isFav = false;
            for (MyMovieData fav : favoriteMovies) {
                if (fav.getMovieId() == currentMovie.getMovieId()) {
                    isFav = true;
                    break;
                }
            }
            currentMovie.setFavorite(isFav);
            updateFavoriteIcon();
        }
    }

    private void displayMovie(MyMovieData movie) {
        if (movie == null || binding == null) return;
        
        String title = movie.getMovieName() != null ? movie.getMovieName() : "Titre inconnu";
        binding.collapsingToolbar.setTitle(title);
        binding.textName.setText(title);
        
        String overview = movie.getMovieDescription();
        if (overview == null || overview.isEmpty() || overview.equals("null")) {
            binding.Details.setText("Résumé non disponible pour le moment.");
        } else {
            binding.Details.setText(overview);
        }
        
        binding.ratingBar.setRating((float) (movie.getVoteAverage() / 2));

        String posterPath = movie.getMovieImage();
        if (posterPath != null && !posterPath.isEmpty()) {
            String posterUrl = "https://image.tmdb.org/t/p/w500" + posterPath;
            Glide.with(this)
                .load(posterUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.imageview);
        }

        String backdropPath = movie.getBackdropPath();
        if (backdropPath != null && !backdropPath.isEmpty()) {
            String backdropUrl = "https://image.tmdb.org/t/p/w1280" + backdropPath;
            Glide.with(this)
                .load(backdropUrl)
                .centerCrop()
                .into(binding.imageBackdrop);
        }
    }

    private void toggleFavorite() {
        if (currentMovie != null) {
            boolean newStatus = !currentMovie.isFavorite();
            currentMovie.setFavorite(newStatus);
            movieViewModel.toggleFavorite(currentMovie);
            
            String msg = newStatus ? "Added to Favorites" : "Removed from Favorites";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            updateFavoriteIcon();
        }
    }

    private void updateFavoriteIcon() {
        if (currentMovie != null) {
            binding.fabFavorite.setImageResource(currentMovie.isFavorite() ? 
                    android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
            binding.fabFavorite.setSupportImageTintList(android.content.res.ColorStateList.valueOf(
                    currentMovie.isFavorite() ? 0xFFFFD700 : 0xFFFFFFFF));
        }
    }

    private void playTrailer() {
        if (trailerKey != null) {
            android.content.Intent intent = new android.content.Intent(this, VideoPlayer.class);
            intent.putExtra("videoUrl", "https://www.youtube.com/embed/" + trailerKey);
            startActivity(intent);
        } else {
            Toast.makeText(this, "No trailer available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (mMap == null) return;

        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(true);
        
        // Appliquer le style de manière sécurisée
        try {
            googleMap.setMapStyle(com.google.android.gms.maps.model.MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style));
        } catch (Exception e) {
            e.printStackTrace();
        }

        addCinemaMarkers();

        // On vérifie la permission avant d'activer la couche "Ma Position"
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(current, 12));
                } else {
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(33.5731, -7.5898), 11));
                }
            });
        } else {
            // Position par défaut sans bloquer
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(33.5731, -7.5898), 10));
        }
    }

    private void addCinemaMarkers() {
        List<Cinema> cinemas = new ArrayList<>();
        cinemas.add(new Cinema("IMAX Morocco Mall", "Morocco Mall, Casablanca", 33.5731, -7.5898));
        cinemas.add(new Cinema("Megarama Casablanca", "Corniche, Casablanca", 33.5951, -7.6325));
        cinemas.add(new Cinema("Cinéma Lynx", "Maârif, Casablanca", 33.5852, -7.6201));
        cinemas.add(new Cinema("Megarama Rabat", "Rabat Agdal", 33.9691, -6.8376));
        cinemas.add(new Cinema("Cinéma Renaissance", "Avenue Mohammed V, Rabat", 34.0195, -6.8361));

        for (Cinema cinema : cinemas) {
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(cinema.lat, cinema.lng))
                    .title(cinema.name)
                    .snippet(cinema.address)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));
        }
    }

    private static class Cinema {
        String name;
        String address;
        double lat;
        double lng;

        Cinema(String name, String address, double lat, double lng) {
            this.name = name;
            this.address = address;
            this.lat = lat;
            this.lng = lng;
        }
    }
}