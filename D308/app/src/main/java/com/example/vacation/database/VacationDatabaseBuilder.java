package com.example.vacation.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.vacation.DAO.ExcursionDAO;
import com.example.vacation.DAO.VacationDAO;
import com.example.vacation.entities.Excursion;
import com.example.vacation.entities.Vacation;

//Changing Version Number below will reset the Database
@Database(entities = {Excursion.class, Vacation.class}, version = 3, exportSchema = false)
public abstract class VacationDatabaseBuilder extends RoomDatabase {
    public abstract VacationDAO vacationDAO();
    public abstract ExcursionDAO excursionDAO();
    private static volatile VacationDatabaseBuilder INSTANCE;

    static VacationDatabaseBuilder getDatabase(final Context context) {
        if (INSTANCE==null) {
            synchronized (VacationDatabaseBuilder.class) {
                if (INSTANCE==null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), VacationDatabaseBuilder.class, "VacationDatabase.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

}
