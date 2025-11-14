package com.example.m_hike_native.ui.observation;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.example.m_hike_native.R;
import com.example.m_hike_native.data.db.DatabaseHelper;
import com.example.m_hike_native.data.models.Observation;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditObservationActivity extends AppCompatActivity {

    private TextInputEditText obsObservation, obsTime, obsComments;
    private Button saveButton;
    private TextView titleText;

    private DatabaseHelper dbHelper;
    private String mode = "ADD";
    private long hikeId;
    private long obsIdToEdit;

    private Calendar selectedDateTime = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_observation);

        dbHelper = new DatabaseHelper(this);

        titleText = findViewById(R.id.obs_title);
        obsObservation = findViewById(R.id.obs_observation);
        obsTime = findViewById(R.id.obs_time);
        obsComments = findViewById(R.id.obs_comments);
        saveButton = findViewById(R.id.obs_save_button);

        Intent intent = getIntent();
        mode = intent.getStringExtra("MODE");
        hikeId = intent.getLongExtra("HIKE_ID", -1);

        if (mode.equals("EDIT")) {
            obsIdToEdit = intent.getLongExtra("OBS_ID", -1);
            titleText.setText("Edit Observation");
            saveButton.setText("Update Observation");
            loadObservationData();
        } else {
            titleText.setText("Add Observation");
            updateTimeEditText(selectedDateTime);
        }

        obsTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDateTimePicker();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndSave();
            }
        });
    }

    private void loadObservationData() {
        if (obsIdToEdit == -1) return;
        Observation obs = dbHelper.getObservationById(obsIdToEdit);
        if (obs != null) {
            obsObservation.setText(obs.getObservation());
            obsTime.setText(obs.getTime());
            obsComments.setText(obs.getComments());
        }
    }

    private void showDateTimePicker() {
        final Calendar currentDate = Calendar.getInstance();
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                selectedDateTime.set(year, month, dayOfMonth);
                new TimePickerDialog(AddEditObservationActivity.this, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        selectedDateTime.set(Calendar.MINUTE, minute);
                        updateTimeEditText(selectedDateTime);
                    }
                }, currentDate.get(Calendar.HOUR_OF_DAY), currentDate.get(Calendar.MINUTE), true).show();
            }
        }, currentDate.get(Calendar.YEAR), currentDate.get(Calendar.MONTH), currentDate.get(Calendar.DATE)).show();
    }

    private void updateTimeEditText(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        obsTime.setText(sdf.format(calendar.getTime()));
    }

    private void validateAndSave() {
        String observation = obsObservation.getText().toString().trim();
        String time = obsTime.getText().toString().trim();
        String comments = obsComments.getText().toString().trim();

        if (TextUtils.isEmpty(observation)) {
            obsObservation.setError("Observation is required");
            return;
        }
        if (TextUtils.isEmpty(time)) {
            obsTime.setError("Time is required");
            return;
        }

        if (mode.equals("ADD")) {
            Observation newObs = new Observation(hikeId, observation, time, comments);
            boolean isAdded = dbHelper.addObservation(newObs);
            if (isAdded) {
                Toast.makeText(this, "Observation added", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error adding observation", Toast.LENGTH_SHORT).show();
            }
        } else {
            Observation updatedObs = new Observation((int) obsIdToEdit, hikeId, observation, time, comments);
            boolean isUpdated = dbHelper.updateObservation(updatedObs);
            if (isUpdated) {
                Toast.makeText(this, "Observation updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating observation", Toast.LENGTH_SHORT).show();
            }
        }
    }
}