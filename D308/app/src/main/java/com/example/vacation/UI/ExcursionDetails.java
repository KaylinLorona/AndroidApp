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
    Spinner spinner;

    EditText editName;
   // EditText editVacID;
    EditText editNote;
    TextView editDate;

    Repository repository;
    DatePickerDialog.OnDateSetListener startDate;
    final Calendar myCalendarStart = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_details);
        //ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
        // Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
        // v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
        //  return insets;
        // });

        repository = new Repository(getApplication());
        name = getIntent().getStringExtra("name");
        editName = findViewById(R.id.excursionName);
        editName.setText(name);
        excursionId = getIntent().getIntExtra("id", -1);
        vacID = getIntent().getIntExtra("vacID", -1);
        //editVacID = findViewById(R.id.vacationId);
        editNote = findViewById(R.id.note);
        editDate = findViewById(R.id.date);
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        Spinner spinner = findViewById(R.id.spinner);
        ArrayList<Vacation> vacationArrayList = new ArrayList<>();
        vacationArrayList.addAll(repository.getmALLVacations());
        //ArrayList<Vacation> vacationIdList = new ArrayList<>();
        //for (Vacation vacation : vacationArrayList) {
        //    vacationIdList.add(vacation.getVacationID());
        //}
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
        Vacation selectedVacation = (Vacation) spinner.getSelectedItem();
        int selectedVacID = selectedVacation.getVacationID();
        if (item.getItemId() == R.id.excursionsave) {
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
            Intent setIntent = new Intent();
            setIntent.setAction(Intent.ACTION_SEND);
            setIntent.putExtra(Intent.EXTRA_TEXT, editNote.getText().toString() + "EXTRA_TEXT");
            setIntent.putExtra(Intent.EXTRA_TITLE, editNote.getText().toString() + "EXTRA_TEXT");
            setIntent.setType("text/plain");
            Intent shareIntent = Intent.createChooser(setIntent, null);
            startActivity(shareIntent);
            return true;
        }

        if (item.getItemId() == R.id.notify) {
            String dateFromScreen = editDate.getText().toString();
            String myFormat = "MM/dd/yy";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
            Date myDate = null;
            try {
                myDate = sdf.parse(dateFromScreen);
            }
            catch (ParseException e) {
                e.printStackTrace();
            }
            Long trigger = myDate.getTime();
            Intent intent = new Intent(ExcursionDetails.this, MyReceiver.class);
            intent.putExtra("key", "message I want to see");
            PendingIntent sender = PendingIntent.getBroadcast(ExcursionDetails.this, ++MainActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}