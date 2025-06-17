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
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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
import java.util.Locale;

public class ExcursionDetails extends AppCompatActivity {

    String name;
    int vacID;
    int excursionId;
    private Spinner spinner;

    EditText editName;
    EditText editNote;
    TextView editDate;

    Repository repository;
    DatePickerDialog.OnDateSetListener startDate;
    final Calendar myCalendarStart = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_details);


        repository = new Repository(getApplication());
        name = getIntent().getStringExtra("name");
        editName = findViewById(R.id.excursionName);
        editName.setText(name);
        excursionId = getIntent().getIntExtra("id", -1);
        vacID = getIntent().getIntExtra("vacID", -1);
        editNote = findViewById(R.id.note);
        editDate = findViewById(R.id.date);
        spinner = findViewById(R.id.spinner);
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);


        ArrayList<Vacation> vacationArrayList = new ArrayList<>();
        vacationArrayList.addAll(repository.getmALLVacations());
        ArrayAdapter<Vacation> vacationIdAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vacationArrayList);
        vacationIdAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinner.setAdapter(vacationIdAdapter);

        if (vacID != -1) {
            for (int i = 0; i < vacationArrayList.size(); i++) {
                if (vacationArrayList.get(i).getVacationID() == vacID) {
                    spinner.setSelection(i);
                    break;
                }
            }
        }

        startDate = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                myCalendarStart.set(Calendar.YEAR, year);
                myCalendarStart.set(Calendar.MONTH, month);
                myCalendarStart.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabelStart();
            }
        };

        editDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Date date;
                String info = editDate.getText().toString();
                if (!info.equals("")) {// info = "02/10/2022";
                    try {
                        myCalendarStart.setTime(sdf.parse(info));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                } else {
                    myCalendarStart.setTime(Calendar.getInstance().getTime());
                }
                new DatePickerDialog(ExcursionDetails.this, startDate, myCalendarStart.get(Calendar.YEAR), myCalendarStart.get(Calendar.MONTH), myCalendarStart.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

    }

    public void updateLabelStart() {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        editDate.setText(sdf.format(myCalendarStart.getTime()));
    }


    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_excursiondetails, menu);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        }

        if (item.getItemId() == R.id.excursionsave) {
            String dateString = editDate.getText().toString().trim();

            String regex = "^\\d{2}/\\d{2}/\\d{2}$";
            if (!dateString.matches(regex)){
                Toast.makeText(this, "Dates must be in MM/dd/yy/ format.", Toast.LENGTH_LONG).show();
                return true;
            }
            String myFormat = "MM/dd/yy";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
            sdf.setLenient(false);

            Date excursionDate;
            Date vacationStartDate;
            Date vacationEndDate;

            try {
                excursionDate = sdf.parse(dateString);
            } catch (ParseException e) {
                Toast.makeText(this, "Invalid excursion date format. Use MM/dd/yy.", Toast.LENGTH_LONG).show();
                return true;
            }
            Vacation selectedVacation = (Vacation) spinner.getSelectedItem();
            if (selectedVacation == null) {
                Toast.makeText(this, "No Vacation Selected", Toast.LENGTH_LONG).show();
                return true;
            }

            try {
                vacationStartDate = sdf.parse(selectedVacation.getStartDate());
                vacationEndDate = sdf.parse(selectedVacation.getEndDate());
            } catch (ParseException e) {
                Toast.makeText(this, "Vacation date parsing failed.", Toast.LENGTH_LONG).show();
                return true;
            }

            if (excursionDate.before(vacationStartDate) || excursionDate.after(vacationEndDate)) {
                Toast.makeText(this, "Excursion date must be within the vacation period: " + selectedVacation.getStartDate() + " to " + selectedVacation.getEndDate(),
                        Toast.LENGTH_LONG).show();
                return true;
            }

            int selectedVacID = selectedVacation.getVacationID();
            Excursion excursion;
            if (excursionId == -1) {
                if (repository.getmALLEXCURSIONS().size() == 0) excursionId = 1;
                else
                    excursionId = repository.getmALLEXCURSIONS().get(repository.getmALLEXCURSIONS().size() - 1).getExcursionID() + 1;
                //int selectedVacId = Integer.parseInt(editVacID.getText().toString());
                excursion = new Excursion(excursionId, editName.getText().toString(), editDate.getText().toString(), selectedVacID);
                repository.insert(excursion);
                this.finish();
            } else {
                //int selectedVacId = Integer.parseInt(vacID.getText().toString());
                excursion = new Excursion(excursionId, editName.getText().toString(), editDate.getText().toString(), selectedVacID);
                repository.update(excursion);
                this.finish();
            }
            return true;
        }

        if (item.getItemId() == R.id.share) {
            String shareText = "Excursion Details:\n" +
                    "Name: " + editName.getText().toString() + "\n" +
                    "Date: " + editDate.getText().toString() + "\n" +
                    "Note: " + editNote.getText().toString();

            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            sendIntent.setType("text/plain");

            Intent shareIntent = Intent.createChooser(sendIntent, "Share vacation via");
            startActivity(shareIntent);
        }

        if (item.getItemId() != R.id.notify) {
            String dateFromScreen = editDate.getText().toString();
            String excursionName = editName.getText().toString();
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
            Date myDate;
            try {
                myDate = sdf.parse(dateFromScreen);
            } catch (ParseException e) {
                Toast.makeText(this, "Invalid excursion date format.", Toast.LENGTH_SHORT).show();
                return true;
            }
            long trigger = myDate.getTime();

            Intent intent = new Intent(ExcursionDetails.this, MyReceiver.class);
            intent.putExtra("key", "Excursion \"" + excursionName + "\" is today!");

            PendingIntent sender = PendingIntent.getBroadcast(ExcursionDetails.this, ++MainActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);

            Toast.makeText(this, "Alert set for excursion: " + excursionName, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.

                onOptionsItemSelected(item);
    }
}
