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
    String getTitle;

    EditText editName;
    //EditText editVacID;
    Spinner vacationSpinner;
    ArrayList<Vacation> vacationArrayList;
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
        vacationSpinner = findViewById(R.id.spinner);
        editNote = findViewById(R.id.note);
        editDate = findViewById(R.id.date);
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);


        vacationArrayList = new ArrayList<>();
        vacationArrayList.addAll(repository.getmALLVacations());
        //ArrayList<Integer> vacationIdList = new ArrayList<>();
        //for (Vacation vacation : vacationArrayList) {
          //  vacationIdList.add(vacation.getVacationID());
        //}
        ArrayList<String> vacationNameList = new ArrayList<>();
        for (Vacation vacation : vacationArrayList) {
            vacationNameList.add(vacation.getVacationName()); // assuming getVacationName() exists
        }
        ArrayAdapter<String> vacationNameAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vacationNameList);
        vacationNameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        vacationSpinner = findViewById(R.id.spinner);
        vacationSpinner.setAdapter(vacationNameAdapter);

        int selectedIndex = -1;
        for (int i = 0; i < vacationArrayList.size(); i++) {
            if (vacationArrayList.get(i).getVacationID() == vacID) {
                selectedIndex = i;
                break;
            }
        }
        if (selectedIndex >= 0) {
            vacationSpinner.setSelection(selectedIndex);
        } else {
            vacationSpinner.setSelection(Spinner.INVALID_POSITION); // or 0 if you want first item selected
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
                if(!info.equals("")) {// info = "02/10/2022";
                    try {
                        myCalendarStart.setTime(sdf.parse(info));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
                else {
                    myCalendarStart.setTime(Calendar.getInstance().getTime());
                }
                new DatePickerDialog(ExcursionDetails.this, startDate, myCalendarStart.get(Calendar.YEAR), myCalendarStart.get(Calendar.MONTH), myCalendarStart.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

        if (excursionId != -1) {
            for (Excursion exc : repository.getmALLEXCURSIONS()) {
                if (exc.getExcursionID() == excursionId) {
                    // Populate all the existing excursion data
                    editName.setText(exc.getExcursionName());
                    editDate.setText(exc.getExcursionDate());
                    editNote.setText(exc.getNote());
                    // Optional: also set the spinner if vacID is different
                    break;
                }
            }
        }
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
            Excursion excursion;

            int selectedPos = vacationSpinner.getSelectedItemPosition();
            int selectedVacId = -1;

            if (selectedPos >= 0 && selectedPos < vacationArrayList.size()) {
                selectedVacId = vacationArrayList.get(selectedPos).getVacationID();
            } else {
                Toast.makeText(this, "Please select a vacation.", Toast.LENGTH_SHORT).show();
                return true;
            }


            String excursionDateStr = editDate.getText().toString().trim();
            String regex = "^\\d{2}/\\d{2}/\\d{2}$";
            if (!excursionDateStr.matches(regex)) {
                Toast.makeText(this, "Date must be in MM/dd/yy format.", Toast.LENGTH_LONG).show();
                return true;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
            sdf.setLenient(false);

            try {
                Date excursionDate = sdf.parse(excursionDateStr);

                // Find the selected Vacation object
                Vacation selectedVacation = null;
                for (Vacation vac : vacationArrayList) {
                    if (vac.getVacationID() == selectedVacId) {
                        selectedVacation = vac;
                        break;
                    }
                }

                if (selectedVacation == null) {
                    Toast.makeText(this, "Selected vacation not found.", Toast.LENGTH_SHORT).show();
                    return true;
                }

                Date vacationStart = sdf.parse(selectedVacation.getStartDate());
                Date vacationEnd = sdf.parse(selectedVacation.getEndDate());

                // Validate excursion date is within vacation dates
                if (excursionDate.before(vacationStart) || excursionDate.after(vacationEnd)) {
                    Toast.makeText(this, "Excursion date must be between " + selectedVacation.getStartDate() + " and " + selectedVacation.getEndDate() + ".", Toast.LENGTH_LONG).show();
                    return true;
                }

            } catch (ParseException e) {
                Toast.makeText(this, "Invalid date format.", Toast.LENGTH_SHORT).show();
                return true;
            }

            if (excursionId == -1) {
                if (repository.getmALLEXCURSIONS().size() == 0) {
                    excursionId = 1;
                } else {
                    excursionId = repository.getmALLEXCURSIONS().get(repository.getmALLEXCURSIONS().size() - 1).getExcursionID() + 1;
                }

                excursion = new Excursion(excursionId, editName.getText().toString(), editDate.getText().toString(), selectedVacId);
                excursion.setNote(editNote.getText().toString());
                repository.insert(excursion);
                this.finish();
            } else {
                excursion = new Excursion(excursionId, editName.getText().toString(), editDate.getText().toString(), selectedVacId);
                excursion.setNote(editNote.getText().toString());
                repository.update(excursion);
                this.finish();
            }
            return true;
        }

        if (item.getItemId() == R.id.excursiondelete) {
            Excursion currentExcursion = null;
            for (Excursion exc : repository.getmALLEXCURSIONS()) {
                if (exc.getExcursionID() == excursionId) {
                    currentExcursion = exc;
                    break;
                }
            }

            if (currentExcursion != null) {
                String excursionName = currentExcursion.getExcursionName();
                repository.delete(currentExcursion);
                Toast.makeText(this, "Deleted excursion: " + excursionName, Toast.LENGTH_LONG).show();
                finish();
            } else {
                // Optional: show a message if not found
                Toast.makeText(this, "Excursion not found", Toast.LENGTH_SHORT).show();
            }

            return true;
        }

        if (item.getItemId() == R.id.share) {
            String excursionName = editName.getText().toString();
            String excursionDate = editDate.getText().toString();
            String excursionNote = editNote.getText().toString();

            String shareContent = "Excursion Name: " + excursionName + "\n" +
                    "Date: " + excursionDate + "\n" +
                    "Note: " + excursionNote;

            Intent setIntent = new Intent();
            setIntent.setAction(Intent.ACTION_SEND);
            setIntent.putExtra(Intent.EXTRA_TEXT, shareContent);
            setIntent.setType("text/plain");

            Intent shareIntent = Intent.createChooser(setIntent, null);
            startActivity(shareIntent);
            return true;
        }


        if (item.getItemId() == R.id.notify) {
            String dateFromScreen = editDate.getText().toString();  // Excursion date EditText
            String excursionName = editName.getText().toString();   // Excursion name EditText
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
            intent.putExtra("key", "Excursion \"" + excursionName + "\" is today.");

            PendingIntent sender = PendingIntent.getBroadcast(
                    ExcursionDetails.this,
                    ++MainActivity.numAlert,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);

            Toast.makeText(this, "Excursion alert set for " + excursionName, Toast.LENGTH_SHORT).show();
            return true;
        }



        return super.onOptionsItemSelected(item);
    }
}