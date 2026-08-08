package com.example.mhike;

import android.app.DatePickerDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mhike.data.DatabaseHelper;
import com.example.mhike.model.Hike;
import com.example.mhike.util.ValidationUtils;
import java.util.Calendar;
import java.util.Locale;

public class HikeFormActivity extends AppCompatActivity {
    public static final String EXTRA_HIKE_ID = "hike_id";
    private EditText nameInput, locationInput, dateInput, lengthInput, descriptionInput, durationInput;
    private RadioGroup parkingGroup;
    private Spinner difficultySpinner;
    private ArrayAdapter<CharSequence> difficultyAdapter;
    private DatabaseHelper database;
    private long hikeId = -1;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_form);
        database = new DatabaseHelper(this);
        bindViews();
        difficultyAdapter = ArrayAdapter.createFromResource(this, R.array.difficulty_options, android.R.layout.simple_spinner_item);
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        difficultySpinner.setAdapter(difficultyAdapter);
        dateInput.setOnClickListener(v -> showDatePicker());
        findViewById(R.id.buttonSaveHike).setOnClickListener(v -> validateAndConfirm());
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
        hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1);
        if (hikeId >= 0) loadHike();
    }

    private void bindViews() {
        nameInput = findViewById(R.id.inputHikeName);
        locationInput = findViewById(R.id.inputLocation);
        dateInput = findViewById(R.id.inputDate);
        parkingGroup = findViewById(R.id.groupParking);
        lengthInput = findViewById(R.id.inputLength);
        difficultySpinner = findViewById(R.id.spinnerDifficulty);
        descriptionInput = findViewById(R.id.inputDescription);
        durationInput = findViewById(R.id.inputDuration);
    }

    private void showDatePicker() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> dateInput.setText(String.format(Locale.ROOT, "%04d-%02d-%02d", year, month + 1, day)), now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadHike() {
        Hike hike = database.getHike(hikeId);
        if (hike == null) { Toast.makeText(this, "Hike not found.", Toast.LENGTH_SHORT).show(); finish(); return; }
        setTitle("Edit Hike");
        nameInput.setText(hike.getName()); locationInput.setText(hike.getLocation()); dateInput.setText(hike.getDate());
        parkingGroup.check(hike.isParkingAvailable() ? R.id.radioParkingYes : R.id.radioParkingNo);
        lengthInput.setText(String.valueOf(hike.getLengthKm())); descriptionInput.setText(hike.getDescription());
        durationInput.setText(String.valueOf(hike.getDurationHours()));
        difficultySpinner.setSelection(difficultyAdapter.getPosition(hike.getDifficulty()));
    }

    private void validateAndConfirm() {
        String name = text(nameInput), location = text(locationInput), date = text(dateInput);
        Double length = ValidationUtils.parsePositiveDouble(text(lengthInput));
        Double duration = ValidationUtils.parsePositiveDouble(text(durationInput));
        if (ValidationUtils.isBlank(name)) { showError(nameInput, "Name is required."); return; }
        if (ValidationUtils.isBlank(location)) { showError(locationInput, "Location is required."); return; }
        if (ValidationUtils.isBlank(date)) { showError(dateInput, "Date is required."); return; }
        if (parkingGroup.getCheckedRadioButtonId() == -1) { Toast.makeText(this, "Choose whether parking is available.", Toast.LENGTH_SHORT).show(); return; }
        if (length == null) { showError(lengthInput, "Enter a positive length."); return; }
        if (duration == null) { showError(durationInput, "Enter a positive duration."); return; }
        boolean parking = parkingGroup.getCheckedRadioButtonId() == R.id.radioParkingYes;
        Hike hike = new Hike(hikeId, name, location, date, parking, length,
                difficultySpinner.getSelectedItem().toString(), text(descriptionInput), duration);
        showConfirmation(hike);
    }

    private void showConfirmation(Hike hike) {
        String message = "Name: " + hike.getName() + "\nLocation: " + hike.getLocation() + "\nDate: " + hike.getDate() +
                "\nParking: " + (hike.isParkingAvailable() ? "Yes" : "No") + "\nLength: " + hike.getLengthKm() + " km" +
                "\nDifficulty: " + hike.getDifficulty() + "\nDuration: " + hike.getDurationHours() + " hours" +
                "\nDescription: " + (hike.getDescription().isEmpty() ? "None" : hike.getDescription());
        new AlertDialog.Builder(this).setTitle(hikeId < 0 ? "Confirm New Hike" : "Confirm Changes").setMessage(message)
                .setNegativeButton("Back", null).setPositiveButton("Save", (dialog, which) -> saveHike(hike)).show();
    }

    private void saveHike(Hike hike) {
        try {
            boolean success = hikeId < 0 ? database.insertHike(hike) != -1 : database.updateHike(hike);
            Toast.makeText(this, success ? "Hike saved." : "Could not save hike.", Toast.LENGTH_SHORT).show();
            if (success) { setResult(RESULT_OK); finish(); }
        } catch (SQLiteException error) {
            Toast.makeText(this, "Could not save hike. Check available storage and try again.", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onDestroy() { database.close(); super.onDestroy(); }

    private String text(EditText input) { return input.getText().toString().trim(); }
    private void showError(EditText input, String message) { input.setError(message); input.requestFocus(); }
}
