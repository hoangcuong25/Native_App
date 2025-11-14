package com.example.m_hike_native.ui.hike;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import com.example.m_hike_native.ui.observation.AddEditObservationActivity;
import com.example.m_hike_native.ui.observation.ObservationAdapter;
import com.example.m_hike_native.R;
import com.example.m_hike_native.data.db.DatabaseHelper;
import com.example.m_hike_native.data.models.Hike;

public class HikeDetailActivity extends AppCompatActivity implements ObservationAdapter.OnObservationListener {

    private DatabaseHelper dbHelper;
    private long hikeId;
    private Hike currentHike;

    private TextView nameTv, locationTv, dateTv, lengthTv, difficultyTv, parkingTv, descriptionTv, terrainTv, gearTv;
    private Button deleteButton, editButton;

    private Button addObsButton;
    private RecyclerView obsRecyclerView;
    private ObservationAdapter obsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail);

        dbHelper = new DatabaseHelper(this);

        Intent intent = getIntent();
        hikeId = intent.getLongExtra("HIKE_ID", -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Error: Hike ID not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        nameTv = findViewById(R.id.detail_hike_name);
        locationTv = findViewById(R.id.detail_hike_location);
        dateTv = findViewById(R.id.detail_hike_date);
        lengthTv = findViewById(R.id.detail_hike_length);
        difficultyTv = findViewById(R.id.detail_hike_difficulty);
        parkingTv = findViewById(R.id.detail_hike_parking);
        descriptionTv = findViewById(R.id.detail_hike_description);
        terrainTv = findViewById(R.id.detail_hike_terrain);
        gearTv = findViewById(R.id.detail_hike_gear);
        deleteButton = findViewById(R.id.delete_hike_button);
        editButton = findViewById(R.id.edit_hike_button);

        addObsButton = findViewById(R.id.add_observation_button);
        obsRecyclerView = findViewById(R.id.obs_recycler_view);
        obsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadHikeDetails();
        loadObservations();

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HikeDetailActivity.this, AddHikeActivity.class);
                intent.putExtra("MODE", "EDIT");
                intent.putExtra("HIKE_ID", hikeId);
                startActivity(intent);
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteConfirmationDialog();
            }
        });

        addObsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent addObsIntent = new Intent(HikeDetailActivity.this, AddEditObservationActivity.class);
                addObsIntent.putExtra("MODE", "ADD");
                addObsIntent.putExtra("HIKE_ID", hikeId);
                startActivity(addObsIntent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikeDetails();
        loadObservations();
    }

    private void loadHikeDetails() {
        currentHike = dbHelper.getHikeById(hikeId);
        if (currentHike == null) {
            Toast.makeText(this, "Error loading hike. It might have been deleted.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        nameTv.setText(currentHike.getName());
        locationTv.setText("Location: " + currentHike.getLocation());
        dateTv.setText("Date: " + currentHike.getDate());
        lengthTv.setText("Length: " + currentHike.getLength() + " km");
        difficultyTv.setText("Difficulty: " + currentHike.getDifficulty());
        parkingTv.setText("Parking: " + currentHike.getParking());
        updateOptionalField(descriptionTv, "Description: ", currentHike.getDescription());
        updateOptionalField(terrainTv, "Terrain: ", currentHike.getTerrain());
        updateOptionalField(gearTv, "Recommended Gear: ", currentHike.getGear());
    }

    private void loadObservations() {
        Cursor cursor = dbHelper.getObservationsForHike(hikeId);
        if (obsAdapter == null) {
            obsAdapter = new ObservationAdapter(this, cursor, this);
            obsRecyclerView.setAdapter(obsAdapter);
        } else {
            obsAdapter.swapCursor(cursor);
        }
    }

    private void updateOptionalField(TextView textView, String prefix, String content) {
        if (content == null || content.trim().isEmpty()) {
            textView.setVisibility(View.GONE);
        } else {
            textView.setText(prefix + content);
            textView.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirm Deletion");
        builder.setMessage("Are you sure you want to delete this hike? This will also delete all its observations.");
        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                boolean isDeleted = dbHelper.deleteHike(hikeId);
                if (isDeleted) {
                    Toast.makeText(HikeDetailActivity.this, "Hike deleted.", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(HikeDetailActivity.this, "Error deleting hike.", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    @Override
    public void onEditClick(long obsId) {
        Intent editObsIntent = new Intent(this, AddEditObservationActivity.class);
        editObsIntent.putExtra("MODE", "EDIT");
        editObsIntent.putExtra("HIKE_ID", hikeId);
        editObsIntent.putExtra("OBS_ID", obsId);
        startActivity(editObsIntent);
    }

    @Override
    public void onDeleteClick(long obsId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Observation");
        builder.setMessage("Are you sure you want to delete this observation?");

        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                boolean isDeleted = dbHelper.deleteObservation(obsId);
                if (isDeleted) {
                    Toast.makeText(HikeDetailActivity.this, "Observation deleted.", Toast.LENGTH_SHORT).show();
                    loadObservations();
                } else {
                    Toast.makeText(HikeDetailActivity.this, "Error deleting observation.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}