package com.example.mhike;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mhike.data.DatabaseHelper;
import com.example.mhike.model.Observation;
import com.example.mhike.util.ValidationUtils;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ObservationFormActivity extends AppCompatActivity {
    public static final String EXTRA_HIKE_ID = "hike_id";
    public static final String EXTRA_OBSERVATION_ID = "observation_id";
    private EditText observationInput, timeInput, commentsInput; private DatabaseHelper database; private long hikeId, observationId = -1;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_observation_form); database = new DatabaseHelper(this);
        hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1); observationId = getIntent().getLongExtra(EXTRA_OBSERVATION_ID, -1);
        if (database.getHike(hikeId) == null) { Toast.makeText(this, "Hike not found.", Toast.LENGTH_SHORT).show(); finish(); return; }
        observationInput = findViewById(R.id.inputObservation); timeInput = findViewById(R.id.inputObservedAt); commentsInput = findViewById(R.id.inputObservationComments);
        timeInput.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(new Date())); timeInput.setOnClickListener(v -> showDateTimePicker());
        findViewById(R.id.buttonSaveObservation).setOnClickListener(v -> save());
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
        if (observationId >= 0) loadObservation();
    }
    private void loadObservation() { Observation item = database.getObservation(observationId); if (item == null || item.getHikeId() != hikeId) { Toast.makeText(this, "Observation not found.", Toast.LENGTH_SHORT).show(); finish(); return; } setTitle("Edit Observation"); observationInput.setText(item.getObservation()); timeInput.setText(item.getObservedAt()); commentsInput.setText(item.getComments()); }
    private void showDateTimePicker() { Calendar calendar = Calendar.getInstance(); new DatePickerDialog(this, (dateView, year, month, day) -> new TimePickerDialog(this, (timeView, hour, minute) -> timeInput.setText(String.format(Locale.ROOT, "%04d-%02d-%02d %02d:%02d", year, month + 1, day, hour, minute)), calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show(), calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show(); }
    private void save() {
        String text = observationInput.getText().toString().trim();
        String observedAt = timeInput.getText().toString().trim();
        if (ValidationUtils.isBlank(text)) {
            observationInput.setError("Observation is required.");
            observationInput.requestFocus();
            return;
        }
        if (ValidationUtils.isBlank(observedAt)) {
            timeInput.setError("Time is required.");
            timeInput.requestFocus();
            return;
        }
        Observation item = new Observation(observationId, hikeId, text, observedAt,
                commentsInput.getText().toString().trim());
        try {
            boolean success = observationId < 0
                    ? database.insertObservation(item) != -1
                    : database.updateObservation(item);
            Toast.makeText(this, success ? "Observation saved." : "Could not save observation.",
                    Toast.LENGTH_SHORT).show();
            if (success) {
                setResult(RESULT_OK);
                finish();
            }
        } catch (SQLiteException error) {
            Toast.makeText(this,
                    "Could not save observation. Check available storage and try again.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onDestroy() { database.close(); super.onDestroy(); }
}
