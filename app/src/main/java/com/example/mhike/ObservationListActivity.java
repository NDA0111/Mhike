package com.example.mhike;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mhike.data.DatabaseHelper;
import com.example.mhike.model.Hike;
import com.example.mhike.model.Observation;
import java.util.ArrayList;
import java.util.List;

public class ObservationListActivity extends AppCompatActivity {
    public static final String EXTRA_HIKE_ID = "hike_id";
    private final List<Observation> observations = new ArrayList<>();
    private long hikeId; private DatabaseHelper database; private ArrayAdapter<String> adapter; private TextView emptyView;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_observation_list);
        hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1); database = new DatabaseHelper(this);
        Hike hike = database.getHike(hikeId); if (hike == null) { Toast.makeText(this, "Hike not found.", Toast.LENGTH_SHORT).show(); finish(); return; }
        ((TextView) findViewById(R.id.textObservationHeading)).setText("Observations: " + hike.getName()); emptyView = findViewById(R.id.textEmptyObservations);
        ListView listView = findViewById(R.id.listObservations); adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>()); listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> showActions(observations.get(position)));
        findViewById(R.id.buttonAddObservation).setOnClickListener(v -> openForm(-1));
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
    }
    @Override protected void onResume() { super.onResume(); if (database != null && hikeId >= 0) refresh(); }
    private void refresh() { observations.clear(); observations.addAll(database.getObservationsForHike(hikeId)); adapter.clear(); for (Observation item : observations) adapter.add(item.toString()); adapter.notifyDataSetChanged(); emptyView.setVisibility(observations.isEmpty() ? View.VISIBLE : View.GONE); }
    private void showActions(Observation item) { new AlertDialog.Builder(this).setTitle(item.getObservation()).setItems(new String[]{"Edit", "Delete", "Cancel"}, (dialog, which) -> { if (which == 0) openForm(item.getId()); else if (which == 1) confirmDelete(item); }).show(); }
    private void openForm(long observationId) { Intent intent = new Intent(this, ObservationFormActivity.class); intent.putExtra(ObservationFormActivity.EXTRA_HIKE_ID, hikeId); if (observationId >= 0) intent.putExtra(ObservationFormActivity.EXTRA_OBSERVATION_ID, observationId); startActivity(intent); }
    private void confirmDelete(Observation item) { new AlertDialog.Builder(this).setTitle("Delete Observation?").setMessage(item.getObservation()).setNegativeButton("Cancel", null).setPositiveButton("Delete", (dialog, which) -> {
        try {
            boolean deleted = database.deleteObservation(item.getId());
            Toast.makeText(this, deleted ? "Observation deleted." : "Could not delete observation.", Toast.LENGTH_SHORT).show();
            if (deleted) refresh();
        } catch (SQLiteException error) {
            Toast.makeText(this, "Could not delete observation. Try again.", Toast.LENGTH_LONG).show();
        }
    }).show(); }
    @Override protected void onDestroy() { database.close(); super.onDestroy(); }
}
