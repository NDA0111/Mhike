package com.example.mhike;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mhike.data.DatabaseHelper;
import com.example.mhike.model.Hike;
import java.util.Locale;

public class HikeDetailActivity extends AppCompatActivity {
    public static final String EXTRA_HIKE_ID = "hike_id";
    private long hikeId; private DatabaseHelper database; private TextView detailsView;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_hike_detail);
        hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1); database = new DatabaseHelper(this); detailsView = findViewById(R.id.textHikeDetails);
        findViewById(R.id.buttonEditHike).setOnClickListener(v -> { Intent intent = new Intent(this, HikeFormActivity.class); intent.putExtra(HikeFormActivity.EXTRA_HIKE_ID, hikeId); startActivity(intent); });
        findViewById(R.id.buttonObservations).setOnClickListener(v -> { Intent intent = new Intent(this, ObservationListActivity.class); intent.putExtra(ObservationListActivity.EXTRA_HIKE_ID, hikeId); startActivity(intent); });
        findViewById(R.id.buttonDeleteHike).setOnClickListener(v -> confirmDelete());
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
    }
    @Override protected void onResume() { super.onResume(); Hike hike = database.getHike(hikeId); if (hike == null) { Toast.makeText(this, "Hike not found.", Toast.LENGTH_SHORT).show(); finish(); return; } detailsView.setText(formatDetails(hike)); }
    private String formatDetails(Hike hike) { return String.format(Locale.getDefault(), "Name\n%s\n\nLocation\n%s\n\nDate\n%s\n\nParking available\n%s\n\nLength\n%.1f km\n\nDifficulty\n%s\n\nEstimated duration\n%.1f hours\n\nDescription\n%s", hike.getName(), hike.getLocation(), hike.getDate(), hike.isParkingAvailable() ? "Yes" : "No", hike.getLengthKm(), hike.getDifficulty(), hike.getDurationHours(), hike.getDescription().isEmpty() ? "None" : hike.getDescription()); }
    private void confirmDelete() { new AlertDialog.Builder(this).setTitle("Delete Hike?").setMessage("All observations for this hike will also be deleted.").setNegativeButton("Cancel", null).setPositiveButton("Delete", (dialog, which) -> {
        try {
            boolean deleted = database.deleteHike(hikeId);
            Toast.makeText(this, deleted ? "Hike deleted." : "Could not delete hike.", Toast.LENGTH_SHORT).show();
            if (deleted) finish();
        } catch (SQLiteException error) {
            Toast.makeText(this, "Could not delete hike. Try again.", Toast.LENGTH_LONG).show();
        }
    }).show(); }
    @Override protected void onDestroy() { database.close(); super.onDestroy(); }
}
