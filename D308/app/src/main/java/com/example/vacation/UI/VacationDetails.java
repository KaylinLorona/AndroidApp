package com.example.vacation.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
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
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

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

        FloatingActionButton fab = findViewById(R.id.floatingActionButton2);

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
            Vacation vacation;
            if (vacationID == -1) {
                if (repository.getmALLVacations().size() == 0) vacationID = 1;
                else vacationID = repository.getmALLVacations().get(repository.getmALLVacations().size() -1).getVacationID() +1;
                vacation = new Vacation(vacationID, editName.getText().toString(), editHotel.getText().toString(), editVacationStartDate.getText().toString(), editVacationEndDate.getText().toString());
                repository.insert(vacation);
                this.finish();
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

        return true;

    }
}