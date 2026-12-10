package com.example.laborator4;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
//la test recomandarea e sa implementam cu room, putem si cu helper
//nu ave, api dar avem json sau xml
@Dao
public interface FloareDAO {
    @Insert
    long insertFloare(Floare floare);

    @Query("SELECT * FROM floare")
    List<Floare> getToateFlorile();

    @Query("SELECT * FROM Floare WHERE denumire = :denumire LIMIT 1")
    Floare getFloareDupaDenumire(String denumire);

    @Update
    void updateFloare(Floare floare);

    @Delete
    void deleteFloare(Floare floare);
}
