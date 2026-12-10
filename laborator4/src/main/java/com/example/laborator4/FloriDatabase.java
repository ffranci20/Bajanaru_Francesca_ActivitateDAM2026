package com.example.laborator4;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Floare.class}, version = 1, exportSchema = false)
public abstract class FloriDatabase extends RoomDatabase {
    private static FloriDatabase instanta;
    public abstract FloareDAO getFloareDao();

    public static synchronized FloriDatabase getInstance(Context context) {
        if (instanta == null) {
            instanta = Room.databaseBuilder(context.getApplicationContext(),
                            FloriDatabase.class, "flori.db")
                    .allowMainThreadQueries()
                    .build();
        }
        return instanta;
    }

}
