package com.example.moviesapp_bahlaouane;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.AsyncListDiffer;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.moviesapp_bahlaouane.databinding.ActivityMovieItemListBinding;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyMovieAdapter extends
        RecyclerView.Adapter<MyMovieAdapter.ViewHolder> implements Filterable {

    private final AsyncListDiffer<MyMovieData> mDiffer;
    private List<MyMovieData> originalList = new ArrayList<>();
    private final Context context;
    private OnFavoriteClickListener favoriteClickListener;
    private OnFilterResultListener filterResultListener;

    public interface OnFavoriteClickListener {
        void onFavoriteClick(MyMovieData movie);
    }

    public interface OnFilterResultListener {
        void onFilterResult(int count);
    }

    private static final DiffUtil.ItemCallback<MyMovieData> DIFF_CALLBACK = new DiffUtil.ItemCallback<MyMovieData>() {
        @Override
        public boolean areItemsTheSame(@NonNull MyMovieData oldItem, @NonNull MyMovieData newItem) {
            return oldItem.getMovieId() == newItem.getMovieId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull MyMovieData oldItem, @NonNull MyMovieData newItem) {
            // Compare all fields that affect UI
            return oldItem.isFavorite() == newItem.isFavorite() &&
                    oldItem.getMovieName().equals(newItem.getMovieName()) &&
                    oldItem.getMovieDate().equals(newItem.getMovieDate()) &&
                    oldItem.getMovieImage().equals(newItem.getMovieImage()) &&
                    oldItem.getVoteAverage() == newItem.getVoteAverage();
        }
    };

    public MyMovieAdapter(List<MyMovieData> movieList, Context context) {
        this.mDiffer = new AsyncListDiffer<>(this, DIFF_CALLBACK);
        this.originalList = new ArrayList<>(movieList);
        this.mDiffer.submitList(new ArrayList<>(movieList));
        this.context = context;
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.favoriteClickListener = listener;
    }

    public void setOnFilterResultListener(OnFilterResultListener listener) {
        this.filterResultListener = listener;
    }

    public void updateData(List<MyMovieData> newList, String filterConstraint) {
        this.originalList = new ArrayList<>(newList);
        if (filterConstraint == null || filterConstraint.isEmpty()) {
            mDiffer.submitList(new ArrayList<>(newList));
        } else {
            // Appliquer le filtre sur la nouvelle liste pour maintenir la vue actuelle
            String filterPattern = filterConstraint.toLowerCase().trim();
            List<MyMovieData> filteredResults = new ArrayList<>();
            for (MyMovieData movie : newList) {
                if (movie.getMovieName().toLowerCase().contains(filterPattern)) {
                    filteredResults.add(movie);
                }
            }
            mDiffer.submitList(filteredResults);
        }
    }

    public void updateData(List<MyMovieData> newList) {
        updateData(newList, "");
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ActivityMovieItemListBinding binding = ActivityMovieItemListBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final MyMovieData movieData = mDiffer.getCurrentList().get(position);
        holder.binding.textName.setText(movieData.getMovieName());
        holder.binding.textdate.setText(movieData.getMovieDate());
        holder.binding.textRating.setText(String.format(Locale.getDefault(), "%.1f", movieData.getVoteAverage()));

        // Favorite icon state
        holder.binding.imgFavorite.setImageResource(movieData.isFavorite() ? 
                android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
        
        holder.binding.imgFavorite.setColorFilter(movieData.isFavorite() ? 
                0xFFFFD700 : 0xFFFFFFFF); // Gold if favorite, White otherwise

        holder.binding.imgFavorite.setOnClickListener(v -> {
            if (favoriteClickListener != null) {
                favoriteClickListener.onFavoriteClick(movieData);
            }
        });

        ViewCompat.setTransitionName(holder.binding.imageview, "poster_" + movieData.getMovieId());

        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w500" + movieData.getMovieImage())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(holder.binding.imageview);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MovieDetailActivity.class);
            intent.putExtra("movieId", movieData.getMovieId());
            intent.putExtra("movieTitle", movieData.getMovieName());
            intent.putExtra("movieOverview", movieData.getMovieDescription());
            intent.putExtra("moviePoster", movieData.getMovieImage());
            intent.putExtra("movieBackdrop", movieData.getBackdropPath());
            intent.putExtra("movieRating", (float) movieData.getVoteAverage());
            
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return mDiffer.getCurrentList().size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ActivityMovieItemListBinding binding;

        public ViewHolder(@NonNull ActivityMovieItemListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    @Override
    public Filter getFilter() {
        return movieFilter;
    }

    private final Filter movieFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<MyMovieData> resultsList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                resultsList.addAll(originalList);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (MyMovieData movie : originalList) {
                    if (movie.getMovieName().toLowerCase().contains(filterPattern)) {
                        resultsList.add(movie);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = resultsList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            if (results.values != null) {
                mDiffer.submitList((List<MyMovieData>) results.values, () -> {
                    if (filterResultListener != null) {
                        filterResultListener.onFilterResult(mDiffer.getCurrentList().size());
                    }
                });
            }
        }
    };
}
