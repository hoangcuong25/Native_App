package com.example.m_hike_native.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.example.m_hike_native.data.models.Hike;
import com.example.m_hike_native.data.models.Observation;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "mhike.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_HIKES = "hikes";
    public static final String TABLE_OBSERVATIONS = "observations";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_PARKING = "parking";
    public static final String COLUMN_LENGTH = "length";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_TERRAIN = "terrain";
    public static final String COLUMN_GEAR = "gear";

    public static final String COLUMN_OBS_ID = "obs_id";
    public static final String COLUMN_OBS_HIKE_ID = "hike_id";
    public static final String COLUMN_OBSERVATION = "observation";
    public static final String COLUMN_OBS_TIME = "time";
    public static final String COLUMN_OBS_COMMENTS = "comments";

    private static final String CREATE_TABLE_HIKES = "CREATE TABLE " + TABLE_HIKES + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NAME + " TEXT, " +
            COLUMN_LOCATION + " TEXT, " +
            COLUMN_DATE + " TEXT, " +
            COLUMN_PARKING + " TEXT, " +
            COLUMN_LENGTH + " REAL, " +
            COLUMN_DIFFICULTY + " TEXT, " +
            COLUMN_DESCRIPTION + " TEXT, " +
            COLUMN_TERRAIN + " TEXT, " +
            COLUMN_GEAR + " TEXT" +
            ")";

    private static final String CREATE_TABLE_OBSERVATIONS = "CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
            COLUMN_OBS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_OBSERVATION + " TEXT, " +
            COLUMN_OBS_TIME + " TEXT, " +
            COLUMN_OBS_COMMENTS + " TEXT, " +
            COLUMN_OBS_HIKE_ID + " INTEGER, " +
            "FOREIGN KEY(" + COLUMN_OBS_HIKE_ID + ") REFERENCES " + TABLE_HIKES + "(" + COLUMN_ID + ")" +
            ")";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_HIKES);
        db.execSQL(CREATE_TABLE_OBSERVATIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
        onCreate(db);
    }

    public boolean addHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(COLUMN_NAME, hike.getName());
        cv.put(COLUMN_LOCATION, hike.getLocation());
        cv.put(COLUMN_DATE, hike.getDate());
        cv.put(COLUMN_PARKING, hike.getParking());
        cv.put(COLUMN_LENGTH, hike.getLength());
        cv.put(COLUMN_DIFFICULTY, hike.getDifficulty());
        cv.put(COLUMN_DESCRIPTION, hike.getDescription());
        cv.put(COLUMN_TERRAIN, hike.getTerrain());
        cv.put(COLUMN_GEAR, hike.getGear());

        long result = db.insert(TABLE_HIKES, null, cv);
        db.close();
        return result != -1;
    }

    public Cursor getAllHikes() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_HIKES + " ORDER BY " + COLUMN_ID + " DESC";
        return db.rawQuery(query, null);
    }

    public Hike getHikeById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_HIKES,
                null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        Hike hike = null;
        if (cursor != null && cursor.moveToFirst()) {
            int idCol = cursor.getColumnIndexOrThrow(COLUMN_ID);
            int nameCol = cursor.getColumnIndexOrThrow(COLUMN_NAME);
            int locationCol = cursor.getColumnIndexOrThrow(COLUMN_LOCATION);
            int dateCol = cursor.getColumnIndexOrThrow(COLUMN_DATE);
            int parkingCol = cursor.getColumnIndexOrThrow(COLUMN_PARKING);
            int lengthCol = cursor.getColumnIndexOrThrow(COLUMN_LENGTH);
            int difficultyCol = cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY);
            int descriptionCol = cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION);
            int terrainCol = cursor.getColumnIndexOrThrow(COLUMN_TERRAIN);
            int gearCol = cursor.getColumnIndexOrThrow(COLUMN_GEAR);

            hike = new Hike(
                    cursor.getInt(idCol),
                    cursor.getString(nameCol),
                    cursor.getString(locationCol),
                    cursor.getString(dateCol),
                    cursor.getString(parkingCol),
                    cursor.getDouble(lengthCol),
                    cursor.getString(difficultyCol),
                    cursor.getString(descriptionCol),
                    cursor.getString(terrainCol),
                    cursor.getString(gearCol)
            );
            cursor.close();
        }

        db.close();
        return hike;
    }

    public boolean deleteHike(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(
                TABLE_HIKES,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return result > 0;
    }

    public void deleteAllHikes() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HIKES, null, null);
        db.close();
    }

    public boolean updateHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(COLUMN_NAME, hike.getName());
        cv.put(COLUMN_LOCATION, hike.getLocation());
        cv.put(COLUMN_DATE, hike.getDate());
        cv.put(COLUMN_PARKING, hike.getParking());
        cv.put(COLUMN_LENGTH, hike.getLength());
        cv.put(COLUMN_DIFFICULTY, hike.getDifficulty());
        cv.put(COLUMN_DESCRIPTION, hike.getDescription());
        cv.put(COLUMN_TERRAIN, hike.getTerrain());
        cv.put(COLUMN_GEAR, hike.getGear());

        int result = db.update(
                TABLE_HIKES,
                cv,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(hike.getId())}
        );

        db.close();
        return result > 0;
    }

    public Cursor searchHikes(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_NAME + " LIKE ?";
        String[] selectionArgs = new String[]{"%" + query + "%"};
        String orderBy = COLUMN_ID + " DESC";

        return db.query(
                TABLE_HIKES,
                null,
                selection,
                selectionArgs,
                null,
                null,
                orderBy
        );
    }

    public boolean addObservation(Observation observation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(COLUMN_OBS_HIKE_ID, observation.getHikeId());
        cv.put(COLUMN_OBSERVATION, observation.getObservation());
        cv.put(COLUMN_OBS_TIME, observation.getTime());
        cv.put(COLUMN_OBS_COMMENTS, observation.getComments());

        long result = db.insert(TABLE_OBSERVATIONS, null, cv);
        db.close();
        return result != -1;
    }

    public Cursor getObservationsForHike(long hikeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_OBSERVATIONS +
                " WHERE " + COLUMN_OBS_HIKE_ID + " = " + hikeId +
                " ORDER BY " + COLUMN_OBS_ID + " DESC";

        return db.rawQuery(query, null);
    }

    public Observation getObservationById(long obsId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_OBSERVATIONS,
                null,
                COLUMN_OBS_ID + " = ?",
                new String[]{String.valueOf(obsId)},
                null, null, null
        );

        Observation obs = null;
        if (cursor != null && cursor.moveToFirst()) {
            obs = new Observation(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_OBS_ID)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_HIKE_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBSERVATION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_COMMENTS))
            );
            cursor.close();
        }
        db.close();
        return obs;
    }

    public boolean updateObservation(Observation observation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(COLUMN_OBSERVATION, observation.getObservation());
        cv.put(COLUMN_OBS_TIME, observation.getTime());
        cv.put(COLUMN_OBS_COMMENTS, observation.getComments());

        int result = db.update(
                TABLE_OBSERVATIONS,
                cv,
                COLUMN_OBS_ID + " = ?",
                new String[]{String.valueOf(observation.getId())}
        );
        db.close();
        return result > 0;
    }

    public boolean deleteObservation(long obsId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(
                TABLE_OBSERVATIONS,
                COLUMN_OBS_ID + " = ?",
                new String[]{String.valueOf(obsId)}
        );
        db.close();
        return result > 0;
    }
}