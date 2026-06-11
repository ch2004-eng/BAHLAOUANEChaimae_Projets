package com.example.moviesapp_bahlaouane;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.moviesapp_bahlaouane.databinding.ActivityMainBinding;
import com.google.android.material.chip.Chip;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import android.widget.EditText;
import android.widget.ImageButton;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MovieViewModel movieViewModel;
    private MyMovieAdapter adapter;
    private String currentCategory = "Popular";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        setupRecyclerView();
        setupViewModel();
        setupSearchView();
        setupSwipeRefresh();
        setupCategoryChips();
        setupChatFab();
    }

    private void setupChatFab() {
        if (binding.fabChat != null) {
            binding.fabChat.setOnClickListener(v -> showChatBot());
        }
    }

    private void showChatBot() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.layout_chat_bot, null, false);
        dialog.setContentView(view);

        RecyclerView rv = view.findViewById(R.id.recyclerViewChat);
        EditText et = view.findViewById(R.id.editTextMessage);
        ImageButton btn = view.findViewById(R.id.buttonSend);

        List<ChatMessage> messages = new ArrayList<>();
        ChatAdapter chatAdapter = new ChatAdapter(messages);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(chatAdapter);

        messages.add(new ChatMessage("Assistant Cinéma prêt. 🤖\nDis-moi 'recommander' pour une idée !", false));
        
        btn.setOnClickListener(v -> {
            String userText = et.getText().toString().trim();
            if (userText.isEmpty()) return;

            messages.add(new ChatMessage(userText, true));
            chatAdapter.notifyItemInserted(messages.size() - 1);
            rv.scrollToPosition(messages.size() - 1);
            et.setText("");

            // Réponse rapide sans délai excessif pour éviter les lags
            String botResponse = generateSimpleResponse(userText);
            
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                messages.add(new ChatMessage(botResponse, false));
                chatAdapter.notifyItemInserted(messages.size() - 1);
                rv.scrollToPosition(messages.size() - 1);
            }, 800); 
        });

        dialog.show();
    }

    private String generateSimpleResponse(String input) {
        String lower = input.toLowerCase();
        List<MyMovieData> favs = movieViewModel.getFavorites().getValue();
        List<MyMovieData> all = movieViewModel.getMovies().getValue();

        if (lower.contains("recommander") || lower.contains("film") || lower.contains("idée")) {
            if (favs != null && !favs.isEmpty() && all != null && !all.isEmpty()) {
                MyMovieData f = favs.get(new Random().nextInt(favs.size()));
                MyMovieData s = all.get(new Random().nextInt(all.size()));
                return "Puisque tu as aimé '" + f.getMovieName() + "', regarde '" + s.getMovieName() + "' ! 🎬";
            } else if (all != null && !all.isEmpty()) {
                MyMovieData r = all.get(new Random().nextInt(all.size()));
                return "Je te suggère '" + r.getMovieName() + "'. Ajoute des favoris pour plus de précision ! 🍿";
            }
            return "Je charge encore les films... Réessaie dans une seconde. ⏳";
        }
        
        if (lower.contains("bonjour") || lower.contains("salut")) return "Bonjour ! Prêt pour un film ? 😊";
        if (lower.contains("merci")) return "Avec plaisir ! Bon film ! 🎬";
        
        return "Demande-moi une 'recommandation' ! 🤖";
    }

    private void setupRecyclerView() {
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MyMovieAdapter(new ArrayList<>(), this);
        adapter.setOnFavoriteClickListener(movie -> movieViewModel.toggleFavorite(movie));
        adapter.setOnFilterResultListener(count -> {
            if (count == 0) {
                binding.recyclerView.setVisibility(View.GONE);
                binding.emptyState.setVisibility(View.VISIBLE);
                binding.emptyStateText.setText("Aucun résultat");
            } else {
                binding.recyclerView.setVisibility(View.VISIBLE);
                binding.emptyState.setVisibility(View.GONE);
            }
        });
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupViewModel() {
        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        showLoading();

        movieViewModel.getMovies().observe(this, movies -> {
            if (!currentCategory.equals("Favorites")) {
                updateUI(movies);
            }
        });

        movieViewModel.getFavorites().observe(this, favorites -> {
            if (currentCategory.equals("Favorites")) {
                updateUI(favorites);
            }
        });
    }

    private void updateUI(List<MyMovieData> movies) {
        if (movies == null) return;
        
        runOnUiThread(() -> {
            hideLoading();
            binding.swipeRefreshLayout.setRefreshing(false);
            
            String currentSearch = "";
            if (binding.editTextSearch.getText() != null) {
                currentSearch = binding.editTextSearch.getText().toString();
            }
            adapter.updateData(movies, currentSearch);
            
            if (movies.isEmpty() && currentSearch.isEmpty()) {
                binding.recyclerView.setVisibility(View.GONE);
                binding.emptyState.setVisibility(View.VISIBLE);
                binding.emptyStateText.setText(currentCategory.equals("Favorites") ? 
                        "Aucun favori enregistré" : "Aucun film trouvé");
            } else {
                binding.recyclerView.setVisibility(View.VISIBLE);
                binding.emptyState.setVisibility(View.GONE);
            }
        });
    }

    private void showLoading() {
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        binding.recyclerView.setVisibility(View.GONE);
        binding.emptyState.setVisibility(View.GONE);
    }

    private void hideLoading() {
        binding.shimmerView.stopShimmer();
        binding.shimmerView.setVisibility(View.GONE);
    }

    private void setupSearchView() {
        binding.editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            if (currentCategory.equals("Favorites")) {
                binding.swipeRefreshLayout.setRefreshing(false);
            } else {
                movieViewModel.refreshMovies(currentCategory, new MovieRepository.OnRefreshCallback() {
                    @Override
                    public void onSuccess() { runOnUiThread(() -> binding.swipeRefreshLayout.setRefreshing(false)); }
                    @Override
                    public void onError() { runOnUiThread(() -> binding.swipeRefreshLayout.setRefreshing(false)); }
                });
            }
        });
    }

    private void setupCategoryChips() {
        binding.chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            Chip chip = findViewById(checkedId);
            currentCategory = chip.getText().toString();
            
            showLoading();
            if (currentCategory.equals("Favorites")) {
                List<MyMovieData> favs = movieViewModel.getFavorites().getValue();
                updateUI(favs != null ? favs : new ArrayList<>());
            } else {
                movieViewModel.refreshMovies(currentCategory);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding.shimmerView.getVisibility() == View.VISIBLE) binding.shimmerView.startShimmer();
    }

    @Override
    protected void onPause() {
        binding.shimmerView.stopShimmer();
        super.onPause();
    }
}
