package com.example.moviesapp_bahlaouane;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {MyMovieData.class}, version = 5)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;
    public abstract MovieDao movieDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "movie_database")
                    .fallbackToDestructiveMigration()
                    .setJournalMode(JournalMode.TRUNCATE) // More storage-friendly journal mode
                    .build();
        }
        return instance;
    }
}