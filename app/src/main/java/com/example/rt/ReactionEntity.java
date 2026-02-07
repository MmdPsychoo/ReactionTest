package com.example.rt;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "reaction_table")
public class ReactionEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int buttonIndex;
    public long reactionTime;
    public long timestamp;
    public int difficulty; // 0 easy | 1 normal | 2 hard

    public ReactionEntity(int buttonIndex, long reactionTime, long timestamp, int difficulty) {
        this.buttonIndex = buttonIndex;
        this.reactionTime = reactionTime;
        this.timestamp = timestamp;
        this.difficulty = difficulty;
    }
}
