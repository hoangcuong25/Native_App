package com.example.m_hike_native.ui.hike;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.m_hike_native.MainActivity;
import com.example.m_hike_native.R;
import com.example.m_hike_native.data.db.DatabaseHelper;
import com.example.m_hike_native.data.models.Hike;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;

public class AddHikeActivity extends AppCompatActivity {

    private TextInputEditText hikeName, hikeLocation, hikeDate, hikeLength, hikeDescription, hikeTerrain, hikeGear;
    private RadioGroup parkingGroup;
    private Spinner difficultySpinner;
    private Button saveButton;
    private RadioButton parkingYes, parkingNo;

    private String mode = "ADD";
    private long hikeIdToEdit = -1;
    private DatabaseHelper dbHelper;
    private Hike hikeToEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

        dbHelper = new DatabaseHelper(this);

        hikeName = findViewById(R.id.hike_name);
        hikeLocation = findViewById(R.id.hike_location);
        hikeDate = findViewById(R.id.hike_date);
        parkingGroup = findViewById(R.id.parking_group);
        parkingYes = findViewById(R.id.parking_yes);
        parkingNo = findViewById(R.id.parking_no);
        hikeLength = findViewById(R.id.hike_length);
        difficultySpinner = findViewById(R.id.hike_difficulty_spinner);
        hikeDescription = findViewById(R.id.hike_description);
        hikeTerrain = findViewById(R.id.hike_terrain);
        hikeGear = findViewById(R.id.hike_gear);
        saveButton = findViewById(R.id.save_button);

        setupDifficultySpinner();
        setupDatePicker();

        Intent intent = getIntent();
        if (intent != null && intent.getStringExtra("MODE") != null && intent.getStringExtra("MODE").equals("EDIT")) {
            mode = "EDIT";
            hikeIdToEdit = intent.getLongExtra("HIKE_ID", -1);

            if (hikeIdToEdit != -1) {
                hikeToEdit = dbHelper.getHikeById(hikeIdToEdit);
                if (hikeToEdit != null) {
                    populateForm(hikeToEdit);
                }
            }
        }

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndProceed();
            }
        });
    }

    private void setupDifficultySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.difficulty_levels, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        difficultySpinner.setAdapter(adapter);
    }

    private void setupDatePicker() {
        hikeDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();
                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(AddHikeActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                                hikeDate.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year);
                            }
                        }, year, month, day);
                datePickerDialog.show();
            }
        });
    }

    private void validateAndProceed() {
        String name = hikeName.getText().toString().trim();
        String location = hikeLocation.getText().toString().trim();
        String date = hikeDate.getText().toString().trim();
        String lengthStr = hikeLength.getText().toString().trim();
        int selectedParkingId = parkingGroup.getCheckedRadioButtonId();
        boolean isParkingSelected = (selectedParkingId != -1);
        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            hikeName.setError("Name is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(location)) {
            hikeLocation.setError("Location is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(date)) {
            hikeDate.setError("Date is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(lengthStr)) {
            hikeLength.setError("Length is required");
            isValid = false;
        }

        if (!isParkingSelected) {
            Toast.makeText(this, "Please select parking information", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (isValid) {
            String parking = (selectedParkingId == R.id.parking_yes) ? "Yes" : "No";
            String difficulty = difficultySpinner.getSelectedItem().toString();
            String description = hikeDescription.getText().toString().trim();
            String terrain = hikeTerrain.getText().toString().trim();
            String gear = hikeGear.getText().toString().trim();

            double lengthDouble;
            try {
                lengthDouble = Double.parseDouble(lengthStr);
            } catch (NumberFormatException e) {
                lengthDouble = 0.0;
            }

            if (mode.equals("ADD")) {
                Hike newHike = new Hike(name, location, date, parking, lengthDouble, difficulty, description, terrain, gear);
                boolean isInserted = dbHelper.addHike(newHike);
                if (isInserted) {
                    Toast.makeText(this, "Hike saved!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error saving hike.", Toast.LENGTH_SHORT).show();
                }

            } else {
                Hike updatedHike = new Hike(
                        (int) hikeIdToEdit,
                        name, location, date, parking, lengthDouble, difficulty, description, terrain, gear
                );
                boolean isUpdated = dbHelper.updateHike(updatedHike);
                if (isUpdated) {
                    Toast.makeText(this, "Hike updated!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error updating hike.", Toast.LENGTH_SHORT).show();
                }
            }

            Intent mainIntent = new Intent(AddHikeActivity.this, MainActivity.class);
            mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(mainIntent);
            finish();
        }
    }

    private void populateForm(Hike hike) {
        hikeName.setText(hike.getName());
        hikeLocation.setText(hike.getLocation());
        hikeDate.setText(hike.getDate());
        hikeLength.setText(String.valueOf(hike.getLength()));
        hikeDescription.setText(hike.getDescription());
        hikeTerrain.setText(hike.getTerrain());
        hikeGear.setText(hike.getGear());

        if (hike.getParking().equals("Yes")) {
            parkingYes.setChecked(true);
        } else {
            parkingNo.setChecked(true);
        }

        ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) difficultySpinner.getAdapter();
        int spinnerPosition = adapter.getPosition(hike.getDifficulty());
        difficultySpinner.setSelection(spinnerPosition);

        saveButton.setText("Update");
    }
}