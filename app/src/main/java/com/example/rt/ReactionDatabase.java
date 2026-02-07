package com.example.rt;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {ReactionEntity.class}, version = 1)
public abstract class ReactionDatabase extends RoomDatabase {

    private static ReactionDatabase instance;

    public abstract ReactionDao reactionDao();

    public static synchronized ReactionDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    ReactionDatabase.class,
                    "reaction_db"
            ).build();
        }
        return instance;
    }
}
