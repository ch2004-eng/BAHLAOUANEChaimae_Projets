package com.example.moviesapp_bahlaouane;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.appcompat.app.AppCompatActivity;
import com.example.moviesapp_bahlaouane.databinding.ActivityWelcomeBinding;
import java.util.Random;

public class WelcomeActivity extends AppCompatActivity {

    private ActivityWelcomeBinding binding;
    private final String[][] quotes = {
            {"\"May the Force be with you.\"", "Star Wars, 1977"},
            {"\"There's no place like home.\"", "The Wizard of Oz, 1939"},
            {"\"I'm going to make him an offer he can't refuse.\"", "The Godfather, 1972"},
            {"\"Toto, I've a feeling we're not in Kansas anymore.\"", "The Wizard of Oz, 1939"},
            {"\"Here's looking at you, kid.\"", "Casablanca, 1942"},
            {"\"Go ahead, make my day.\"", "Sudden Impact, 1983"},
            {"\"I'll be back.\"", "The Terminator, 1984"},
            {"\"Keep your friends close, but your enemies closer.\"", "The Godfather Part II, 1974"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set a random quote
        int randomIndex = new Random().nextInt(quotes.length);
        binding.quoteText.setText(quotes[randomIndex][0]);
        binding.movieTitle.setText("- " + quotes[randomIndex][1]);

        // Simple fade in animation for text
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(1500);
        binding.quoteText.startAnimation(fadeIn);
        binding.movieTitle.startAnimation(fadeIn);
        binding.btnGetStarted.startAnimation(fadeIn);

        // Transition to MainActivity on button click
        binding.btnGetStarted.setOnClickListener(v -> {
            startActivity(new Intent(WelcomeActivity.this, MainActivity.class));
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}