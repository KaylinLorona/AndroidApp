package com.example.vacation.database;

import android.app.Application;

import com.example.vacation.DAO.ExcursionDAO;
import com.example.vacation.DAO.VacationDAO;
import com.example.vacation.entities.Excursion;
import com.example.vacation.entities.Vacation;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Repository {
    private ExcursionDAO mExcursionDAO;
    private VacationDAO mVacationDAO;

    private List<Vacation> mALLVacations;
    private List<Excursion> mALLEXCURSIONS;

    private static int NUMBER_OF_THREADS=4;
    static final ExecutorService databaseExcutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);


    //Constructor
    public Repository(Application application) {
        VacationDatabaseBuilder db = VacationDatabaseBuilder.getDatabase(application);
        mExcursionDAO = db.excursionDAO();
        mVacationDAO = db.vacationDAO();
    }

    //VACATIONS
    public List<Vacation>getmALLVacations() {
        databaseExcutor.execute(() -> {
            mALLVacations = mVacationDAO.getAllVacations();
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return mALLVacations;
    }

    public void insert(Vacation vacation) {
        databaseExcutor.execute(()-> {
            mVacationDAO.insert(vacation);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Vacation vacation) {
        databaseExcutor.execute(()-> {
            mVacationDAO.update(vacation);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(Vacation vacation) {
        databaseExcutor.execute(()-> {
            mVacationDAO.delete(vacation);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    // EXCURSIONS
    public List<Excursion>getmALLEXCURSIONS() {
        databaseExcutor.execute(() -> {
            mALLEXCURSIONS = mExcursionDAO.getAllExcursions();
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return mALLEXCURSIONS;
    }

    public List<Excursion>getAssociatedEXCURSIONS(int vacationID) {
        databaseExcutor.execute(() -> {
            mALLEXCURSIONS = mExcursionDAO.getAssociatedExcursions(vacationID);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return mALLEXCURSIONS;
    }

    public void insert(Excursion excursion) {
        databaseExcutor.execute(()-> {
            mExcursionDAO.insert(excursion);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Excursion excursion) {
        databaseExcutor.execute(()-> {
            mExcursionDAO.update(excursion);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(Excursion excursion) {
        databaseExcutor.execute(()-> {
            mExcursionDAO.delete(excursion);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


}
