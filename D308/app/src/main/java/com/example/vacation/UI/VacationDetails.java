package com.example.vacation.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacation.R;
import com.example.vacation.database.Repository;
import com.example.vacation.entities.Excursion;
import com.example.vacation.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VacationDetails extends AppCompatActivity {

    String name;
    String hotel;
    String startDate;
    String endDate;
    int vacationID;

    EditText editName;
    EditText editHotel;
    EditText editVacationStartDate;
    EditText editVacationEndDate;
    Repository repository;
    Vacation currentVacation;
    int numExcursions;
    ExcursionAdapter excursionAdapter;
    DatePickerDialog.OnDateSetListener vacationStartDate;
    DatePickerDialog.OnDateSetListener vacationEndDate;
    final Calendar myCalendarStart = Calendar.getInstance();
    final Calendar myCalendarEnd = Calendar.getInstance();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacation_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editName = findViewById(R.id.location);
        editHotel = findViewById(R.id.hotelName);
        editVacationStartDate = findViewById(R.id.startDate);
        editVacationEndDate = findViewById(R.id.endDate);

        name = getIntent().getStringExtra("name");
        hotel = getIntent().getStringExtra("hotel");
        vacationID = getIntent().getIntExtra("id", -1);
        startDate = getIntent().getStringExtra("startDate");
        endDate = getIntent().getStringExtra("endDate");

        editName.setText(name);
        editHotel.setText(hotel);
        editVacationStartDate.setText(startDate);
        editVacationEndDate.setText(endDate);

        String myFormat = "MM/dd/yy"; // same format as ExcursionDetails
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        Button fab = findViewById(R.id.floatingActionButton2);

        if (vacationID == -1) {
            fab.setVisibility(View.GONE);
        } else {
            fab.setVisibility(View.VISIBLE);
        }

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                intent.putExtra("vacID", vacationID);  // pass the current vacation ID
                startActivity(intent);
            }
        });

// Start date picker
        vacationStartDate = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                myCalendarStart.set(Calendar.YEAR, year);
                myCalendarStart.set(Calendar.MONTH, month);
                myCalendarStart.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                editVacationStartDate.setText(sdf.format(myCalendarStart.getTime()));
            }
        };

        editVacationStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String info = editVacationStartDate.getText().toString();
                if (!info.equals("")) {
                    try {
                        myCalendarStart.setTime(sdf.parse(info));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
                new DatePickerDialog(VacationDetails.this, vacationStartDate,
                        myCalendarStart.get(Calendar.YEAR),
                        myCalendarStart.get(Calendar.MONTH),
                        myCalendarStart.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

// End date picker
        vacationEndDate = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                myCalendarEnd.set(Calendar.YEAR, year);
                myCalendarEnd.set(Calendar.MONTH, month);
                myCalendarEnd.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                editVacationEndDate.setText(sdf.format(myCalendarEnd.getTime()));
            }
        };

        editVacationEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String info = editVacationEndDate.getText().toString();
                if (!info.equals("")) {
                    try {
                        myCalendarEnd.setTime(sdf.parse(info));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
                new DatePickerDialog(VacationDetails.this, vacationEndDate,
                        myCalendarEnd.get(Calendar.YEAR),
                        myCalendarEnd.get(Calendar.MONTH),
                        myCalendarEnd.get(Calendar.DAY_OF_MONTH)).show();
            }
        });


        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                intent.putExtra("vacID", vacationID);  // pass the current vacation ID
                startActivity(intent);
            }
        });

        RecyclerView recyclerView = findViewById(R.id.excursionrecyclerview);
        repository = new Repository(getApplication());
        excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }
    @Override
    protected void onResume() {
        super.onResume();
        List<Excursion> filteredExcursions = new ArrayList<>();
        for (Excursion e : repository.getmALLEXCURSIONS()) {
            if (e.getVacationID() == vacationID) filteredExcursions.add(e);
        }
        excursionAdapter.setExcursions(filteredExcursions);
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacationdetails, menu);
        return true;
    }
    public boolean onOptionsItemSelected(MenuItem item) {

        if(item.getItemId() == R.id.vacationsave) {
            String start = editVacationStartDate.getText().toString();
            String end = editVacationEndDate.getText().toString();
            String myFormat = "MM/dd/yy";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
            sdf.setLenient(false);

            String regex = "^\\d{2}/\\d{2}/\\d{2}$";
            if (!start.matches(regex) || !end.matches(regex)){
                Toast.makeText(this, "Dates must be in MM/dd/yy/ format.", Toast.LENGTH_LONG).show();
                return true;
            }

            Date startDateParsed;
            Date endDateParsed;

            try {
                startDateParsed = sdf.parse(start);
                endDateParsed = sdf.parse(end);
                if (endDateParsed.before(startDateParsed)) {
                    Toast.makeText(this, "End date must be after start date.", Toast.LENGTH_LONG).show();
                    return true;
                }
            } catch (ParseException e) {
                Toast.makeText(this, "Invalid date format. Use MM/dd/yy.", Toast.LENGTH_SHORT).show();
                return true;
            }

            Vacation vacation;
            if (vacationID == -1) {
                if (repository.getmALLVacations().size() == 0) vacationID = 1;
                else vacationID = repository.getmALLVacations().get(repository.getmALLVacations().size() -1).getVacationID() +1;
                vacation = new Vacation(vacationID, editName.getText().toString(), editHotel.getText().toString(), editVacationStartDate.getText().toString(), editVacationEndDate.getText().toString());
                repository.insert(vacation);
                Intent intent = new Intent(VacationDetails.this, VacationList.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
            else{
                vacation = new Vacation(vacationID, editName.getText().toString(), editHotel.getText().toString(), editVacationStartDate.getText().toString(), editVacationEndDate.getText().toString());
                repository.update(vacation);
                this.finish();
            }
        }

        if (item.getItemId() == R.id.vacationdelete) {
            for (Vacation vac:repository.getmALLVacations()) {
                if (vac.getVacationID() == vacationID) {
                    currentVacation = vac;
                }
            }
            numExcursions = 0;
            for (Excursion excursion: repository.getmALLEXCURSIONS()) {
                if (excursion.getVacationID() == vacationID) {
                    ++numExcursions;
                }
            }
            if(numExcursions == 0) {
                repository.delete(currentVacation);
                Toast.makeText(VacationDetails.this, currentVacation.getVacationName() + " was deleted", Toast.LENGTH_LONG).show();
                VacationDetails.this.finish();
            }
            else {
            Toast.makeText(VacationDetails.this, "Can't delete a vacation with excursions.", Toast.LENGTH_LONG).show();
            }
        }

        if (item.getItemId() == R.id.share) {
            StringBuilder shareText = new StringBuilder();
            shareText.append("Vacation Details:\n")
                    .append("Location: ").append(editName.getText().toString()).append("\n")
                    .append("Hotel: ").append(editHotel.getText().toString()).append("\n")
                    .append("Start Date: ").append(editVacationStartDate.getText().toString()).append("\n")
                    .append("End Date: ").append(editVacationEndDate.getText().toString()).append("\n\n");

            shareText.append("Excursions:\n");

            List<Excursion> excursionsForVacation = new ArrayList<>();
            for (Excursion e : repository.getmALLEXCURSIONS()) {
                if (e.getVacationID() == vacationID) {
                    excursionsForVacation.add(e);
                }
            }

            if (!excursionsForVacation.isEmpty()) {
                for (Excursion excursion : excursionsForVacation) {
                    shareText.append("- ")
                            .append(excursion.getExcursionName()) // excursion title
                            .append(" (")
                            .append(excursion.getExcursionDate()) // excursion date
                            .append(")\n");
                }
            } else {
                shareText.append("No excursions added.");
            }

            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, shareText.toString().trim());
            sendIntent.setType("text/plain");

            Intent shareIntent = Intent.createChooser(sendIntent, "Share vacation via");
            startActivity(shareIntent);
        }


        if (item.getItemId() == R.id.vacationstartalert) {
            String dateFromScreen = editVacationStartDate.getText().toString();
            String vacationName = editName.getText().toString();
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
            Date myDate;
            try {
                myDate = sdf.parse(dateFromScreen);
            } catch (ParseException e) {
                Toast.makeText(this, "Invalid start date format.", Toast.LENGTH_SHORT).show();
                return true;
            }
            long trigger = myDate.getTime();
            Intent intent = new Intent(VacationDetails.this, MyReceiver.class);
            intent.putExtra("key", "Vacation \"" + vacationName + "\" starts today!");
            PendingIntent sender = PendingIntent.getBroadcast(VacationDetails.this, ++MainActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);
            Toast.makeText(this, "Start alert set for " + vacationName, Toast.LENGTH_SHORT).show();
        }

        if (item.getItemId() == R.id.vacationendalert) {
            String dateFromScreen = editVacationEndDate.getText().toString();
            String vacationName = editName.getText().toString();
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
            Date myDate;
            try {
                myDate = sdf.parse(dateFromScreen);
            } catch (ParseException e) {
                Toast.makeText(this, "Invalid end date format.", Toast.LENGTH_SHORT).show();
                return true;
            }
            long trigger = myDate.getTime();
            Intent intent = new Intent(VacationDetails.this, MyReceiver.class);
            intent.putExtra("key", "Vacation \"" + vacationName + "\" ends today.");
            PendingIntent sender = PendingIntent.getBroadcast(VacationDetails.this, ++MainActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);
            Toast.makeText(this, "End alert set for " + vacationName, Toast.LENGTH_SHORT).show();
        }


        return true;

    }
}