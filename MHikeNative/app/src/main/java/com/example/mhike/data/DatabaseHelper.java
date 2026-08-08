package com.example.mhike.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mhike.model.Hike;
import com.example.mhike.model.Observation;
import com.example.mhike.util.SearchCriteria;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "mhike.db";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE_HIKES = "hikes";
    private static final String TABLE_OBSERVATIONS = "observations";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        if (db.getVersion() >= DATABASE_VERSION) db.setForeignKeyConstraintsEnabled(true);
    }

    @Override public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) db.setForeignKeyConstraintsEnabled(true);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        createHikesTable(db);
        db.execSQL("CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, hike_id INTEGER NOT NULL, " +
                "observation TEXT NOT NULL, observed_at TEXT NOT NULL, comments TEXT, " +
                "FOREIGN KEY(hike_id) REFERENCES " + TABLE_HIKES + "(id) ON DELETE CASCADE)");
        db.execSQL("CREATE INDEX index_observations_hike_time ON " + TABLE_OBSERVATIONS + "(hike_id, observed_at DESC)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion == 1 && newVersion >= 2) {
            db.execSQL("PRAGMA legacy_alter_table=ON");
            db.execSQL("ALTER TABLE " + TABLE_HIKES + " RENAME TO hikes_old");
            createHikesTable(db);
            db.execSQL("INSERT INTO " + TABLE_HIKES +
                    " (id, name, location, hike_date, parking_available, length_km, difficulty, description, duration_hours) " +
                    "SELECT id, name, location, hike_date, parking_available, length_km, difficulty, description, duration_hours FROM hikes_old");
            db.execSQL("DROP TABLE hikes_old");
            db.execSQL("PRAGMA legacy_alter_table=OFF");
            return;
        }
        throw new SQLiteException("No migration from database version " + oldVersion + " to " + newVersion + '.');
    }

    private void createHikesTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_HIKES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, location TEXT NOT NULL, " +
                "hike_date TEXT NOT NULL, parking_available INTEGER NOT NULL, length_km REAL NOT NULL, " +
                "difficulty TEXT NOT NULL, description TEXT, duration_hours REAL NOT NULL)");
    }

    public long insertHike(Hike hike) { return getWritableDatabase().insert(TABLE_HIKES, null, hikeValues(hike)); }
    public boolean updateHike(Hike hike) { return getWritableDatabase().update(TABLE_HIKES, hikeValues(hike), "id = ?", new String[]{String.valueOf(hike.getId())}) > 0; }
    public Hike getHike(long id) { try (Cursor cursor = getReadableDatabase().query(TABLE_HIKES, null, "id = ?", new String[]{String.valueOf(id)}, null, null, null)) { return cursor.moveToFirst() ? readHike(cursor) : null; } }
    public List<Hike> getAllHikes() { return queryHikes(null, null); }
    public List<Hike> searchHikes(SearchCriteria criteria) { return queryHikes(criteria.getSelection(), criteria.getSelectionArgs()); }
    public boolean deleteHike(long id) { return getWritableDatabase().delete(TABLE_HIKES, "id = ?", new String[]{String.valueOf(id)}) > 0; }
    public void deleteAllHikes() { getWritableDatabase().delete(TABLE_HIKES, null, null); }
    public long insertObservation(Observation observation) { return getWritableDatabase().insert(TABLE_OBSERVATIONS, null, observationValues(observation)); }
    public boolean updateObservation(Observation observation) { return getWritableDatabase().update(TABLE_OBSERVATIONS, observationValues(observation), "id = ?", new String[]{String.valueOf(observation.getId())}) > 0; }
    public Observation getObservation(long id) { try (Cursor cursor = getReadableDatabase().query(TABLE_OBSERVATIONS, null, "id = ?", new String[]{String.valueOf(id)}, null, null, null)) { return cursor.moveToFirst() ? readObservation(cursor) : null; } }
    public List<Observation> getObservationsForHike(long hikeId) { List<Observation> observations = new ArrayList<>(); try (Cursor cursor = getReadableDatabase().query(TABLE_OBSERVATIONS, null, "hike_id = ?", new String[]{String.valueOf(hikeId)}, null, null, "observed_at DESC")) { while (cursor.moveToNext()) observations.add(readObservation(cursor)); } return observations; }
    public boolean deleteObservation(long id) { return getWritableDatabase().delete(TABLE_OBSERVATIONS, "id = ?", new String[]{String.valueOf(id)}) > 0; }

    private List<Hike> queryHikes(String selection, String[] selectionArgs) { List<Hike> hikes = new ArrayList<>(); try (Cursor cursor = getReadableDatabase().query(TABLE_HIKES, null, selection, selection == null ? null : selectionArgs, null, null, "hike_date DESC, name COLLATE NOCASE")) { while (cursor.moveToNext()) hikes.add(readHike(cursor)); } return hikes; }
    private ContentValues hikeValues(Hike hike) { ContentValues values = new ContentValues(); values.put("name", hike.getName()); values.put("location", hike.getLocation()); values.put("hike_date", hike.getDate()); values.put("parking_available", hike.isParkingAvailable() ? 1 : 0); values.put("length_km", hike.getLengthKm()); values.put("difficulty", hike.getDifficulty()); values.put("description", hike.getDescription()); values.put("duration_hours", hike.getDurationHours()); return values; }
    private ContentValues observationValues(Observation observation) { ContentValues values = new ContentValues(); values.put("hike_id", observation.getHikeId()); values.put("observation", observation.getObservation()); values.put("observed_at", observation.getObservedAt()); values.put("comments", observation.getComments()); return values; }
    private Hike readHike(Cursor cursor) { return new Hike(cursor.getLong(cursor.getColumnIndexOrThrow("id")), cursor.getString(cursor.getColumnIndexOrThrow("name")), cursor.getString(cursor.getColumnIndexOrThrow("location")), cursor.getString(cursor.getColumnIndexOrThrow("hike_date")), cursor.getInt(cursor.getColumnIndexOrThrow("parking_available")) == 1, cursor.getDouble(cursor.getColumnIndexOrThrow("length_km")), cursor.getString(cursor.getColumnIndexOrThrow("difficulty")), cursor.getString(cursor.getColumnIndexOrThrow("description")), cursor.getDouble(cursor.getColumnIndexOrThrow("duration_hours"))); }
    private Observation readObservation(Cursor cursor) { return new Observation(cursor.getLong(cursor.getColumnIndexOrThrow("id")), cursor.getLong(cursor.getColumnIndexOrThrow("hike_id")), cursor.getString(cursor.getColumnIndexOrThrow("observation")), cursor.getString(cursor.getColumnIndexOrThrow("observed_at")), cursor.getString(cursor.getColumnIndexOrThrow("comments"))); }
}
