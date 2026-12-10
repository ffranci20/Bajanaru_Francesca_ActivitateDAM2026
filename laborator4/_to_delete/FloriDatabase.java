package com.example.laborator4;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

//clasa abstracta pentru baza de date
//entities = tabelele din baza, aici am doar tabela flori (clasa Floare)
//version = versiunea bazei, se mareste doar daca schimb structura tabelei
@Database(entities = {Floare.class}, version = 1, exportSchema = false)
public abstract class FloriDatabase extends RoomDatabase {

    //tin o singura instanta a bazei pentru toata aplicatia (singleton)
    //ca sa nu deschid baza de date de mai multe ori
    private static FloriDatabase instanta;

    //prin metoda asta ajung la dao si deci la metodele de insert, select, update, delete
    //room scrie singur codul ei la compilare
    public abstract FloareDao getFloareDao();

    public static synchronized FloriDatabase getInstance(Context context) {
        //daca baza nu a fost creata inca o creez acum, altfel o folosesc pe cea existenta
        if (instanta == null) {
            instanta = Room.databaseBuilder(
                            context.getApplicationContext(),
                            FloriDatabase.class,
                            "flori.db") //numele fisierului bazei de date din telefon
                    //permite apeluri pe firul principal, ca sa nu mai folosesc executor si handler
                    .allowMainThreadQueries()
                    .build();
        }
        return instanta;
    }
}
