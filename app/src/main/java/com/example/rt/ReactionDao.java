package com.example.rt;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ReactionDao {

    @Insert
    void insert(ReactionEntity reaction);

    @Query("SELECT * FROM reaction_table")
    List<ReactionEntity> getAll();

    @Query("SELECT AVG(reactionTime) FROM reaction_table")
    long getAverage();

    @Query("SELECT MIN(reactionTime) FROM reaction_table")
    long getBest();

    @Query("SELECT COUNT(*) FROM reaction_table")
    int getCount();

}
