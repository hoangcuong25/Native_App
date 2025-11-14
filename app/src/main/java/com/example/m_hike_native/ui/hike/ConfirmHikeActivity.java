package com.example.m_hike_native.ui.hike;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.m_hike_native.MainActivity;
import com.example.m_hike_native.R;
import com.example.m_hike_native.data.db.DatabaseHelper;
import com.example.m_hike_native.data.models.Hike;

public class ConfirmHikeActivity extends AppCompatActivity {

    private String name, location, date, parking, lengthStr, difficulty, description, terrain, gear;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_hike);

        dbHelper = new DatabaseHelper(this);

        TextView nameTv = findViewById(R.id.confirm_name);
        TextView locationTv = findViewById(R.id.confirm_location);
        TextView dateTv = findViewById(R.id.confirm_date);
        TextView parkingTv = findViewById(R.id.confirm_parking);
        TextView lengthTv = findViewById(R.id.confirm_length);
        TextView difficultyTv = findViewById(R.id.confirm_difficulty);
        TextView descriptionTv = findViewById(R.id.confirm_description);
        TextView terrainTv = findViewById(R.id.confirm_terrain);
        TextView gearTv = findViewById(R.id.confirm_gear);

        Button editButton = findViewById(R.id.edit_button);
        Button confirmButton = findViewById(R.id.confirm_button);

        Intent intent = getIntent();

        name = intent.getStringExtra("HIKE_NAME");
        location = intent.getStringExtra("HIKE_LOCATION");
        date = intent.getStringExtra("HIKE_DATE");
        parking = intent.getStringExtra("HIKE_PARKING");
        lengthStr = intent.getStringExtra("HIKE_LENGTH");
        difficulty = intent.getStringExtra("HIKE_DIFFICULTY");
        description = intent.getStringExtra("HIKE_DESCRIPTION");
        terrain = intent.getStringExtra("HIKE_TERRAIN");
        gear = intent.getStringExtra("HIKE_GEAR");

        nameTv.setText("Name: " + name);
        locationTv.setText("Location: " + location);
        dateTv.setText("Date: " + date);
        parkingTv.setText("Parking: " + parking);
        lengthTv.setText("Length: " + lengthStr + " km");
        difficultyTv.setText("Difficulty: " + difficulty);

        if (description == null || description.isEmpty()) {
            descriptionTv.setVisibility(View.GONE);
        } else {
            descriptionTv.setText("Description: " + description);
        }
        if (terrain == null || terrain.isEmpty()) {
            terrainTv.setVisibility(View.GONE);
        } else {
            terrainTv.setText("Terrain: " + terrain);
        }
        if (gear == null || gear.isEmpty()) {
            gearTv.setVisibility(View.GONE);
        } else {
            gearTv.setText("Gear: " + gear);
        }

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                double lengthDouble;
                try {
                    lengthDouble = Double.parseDouble(lengthStr);
                } catch (NumberFormatException e) {
                    lengthDouble = 0.0;
                }

                Hike newHike = new Hike(name, location, date, parking, lengthDouble, difficulty, description, terrain, gear);

                boolean isInserted = dbHelper.addHike(newHike);

                if (isInserted) {
                    Toast.makeText(ConfirmHikeActivity.this, "Hike saved successfully!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(ConfirmHikeActivity.this, "Error! Unable to save hike.", Toast.LENGTH_LONG).show();
                }

                Intent mainActivityIntent = new Intent(ConfirmHikeActivity.this, MainActivity.class);
                mainActivityIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(mainActivityIntent);
                finish();
            }
        });
    }
}