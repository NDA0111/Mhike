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
import java.util.ArrayList;
import java.util.List;

public class HikeListActivity extends AppCompatActivity {
    private final List<Hike> hikes = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private DatabaseHelper database;
    private TextView emptyView;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_hike_list);
        database = new DatabaseHelper(this); emptyView = findViewById(R.id.textEmptyHikes);
        ListView listView = findViewById(R.id.listHikes);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>()); listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> { Intent intent = new Intent(this, HikeDetailActivity.class); intent.putExtra(HikeDetailActivity.EXTRA_HIKE_ID, hikes.get(position).getId()); startActivity(intent); });
        findViewById(R.id.buttonListAddHike).setOnClickListener(v -> startActivity(new Intent(this, HikeFormActivity.class)));
        findViewById(R.id.buttonDeleteAll).setOnClickListener(v -> confirmReset());
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
    }
    @Override protected void onResume() { super.onResume(); refresh(); }
    private void refresh() { hikes.clear(); hikes.addAll(database.getAllHikes()); adapter.clear(); for (Hike hike : hikes) adapter.add(hike.toString()); adapter.notifyDataSetChanged(); emptyView.setVisibility(hikes.isEmpty() ? View.VISIBLE : View.GONE); }
    private void confirmReset() {
        if (hikes.isEmpty()) { Toast.makeText(this, "Database is already empty.", Toast.LENGTH_SHORT).show(); return; }
        new AlertDialog.Builder(this).setTitle("Delete All Hikes?").setMessage("This also deletes every observation. This action cannot be undone.").setNegativeButton("Cancel", null).setPositiveButton("Delete All", (dialog, which) -> {
            try {
                database.deleteAllHikes(); refresh();
                Toast.makeText(this, "Database reset.", Toast.LENGTH_SHORT).show();
            } catch (SQLiteException error) {
                Toast.makeText(this, "Could not reset database. Try again.", Toast.LENGTH_LONG).show();
            }
        }).show();
    }
    @Override protected void onDestroy() { database.close(); super.onDestroy(); }
}
