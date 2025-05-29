package com.example.vacation.database;

import androidx.room.Database;

import com.example.vacation.entities.Excursion;
import com.example.vacation.entities.Vacation;

@Database(entities = {Excursion.class, Vacation.class}, version = 1, exportSchema = false)
public class VacationDatabaseBuilder {
}
