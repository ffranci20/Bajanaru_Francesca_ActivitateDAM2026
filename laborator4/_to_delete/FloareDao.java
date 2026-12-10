package com.example.laborator4;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

//dao = data access object, aici declar toate operatiile pe care le fac cu tabela flori
//e doar o interfata, codul care lucreaza efectiv cu sqlite il genereaza room singur la compilare
@Dao
public interface FloareDao {

    //1. inserare - adauga o floare noua in tabela
    //intoarce id ul generat automat pentru randul nou
    @Insert
    long insertFloare(Floare floare);

    //2. selectie - aduce toate florile salvate in tabela
    @Query("SELECT * FROM flori")
    List<Floare> getToateFlorile();

    //3. selectie dupa un criteriu - cauta o floare dupa denumire
    //:denumire se inlocuieste cu valoarea parametrului primit de metoda
    //limit 1 ca sa intoarca o singura floare, chiar daca ar fi mai multe cu acelasi nume
    @Query("SELECT * FROM flori WHERE denumire = :denumire LIMIT 1")
    Floare getFloareDupaDenumire(String denumire);

    //4. modificare - room cauta randul dupa id (cheia primara) si ii schimba restul valorilor
    @Update
    void updateFloare(Floare floare);

    //5. stergere - room cauta randul dupa id si il sterge din tabela
    @Delete
    void deleteFloare(Floare floare);
}
