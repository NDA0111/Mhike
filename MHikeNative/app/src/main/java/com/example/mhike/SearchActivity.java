package com.example.mhike;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mhike.data.DatabaseHelper;
import com.example.mhike.model.Hike;
import com.example.mhike.util.SearchCriteria;
import com.example.mhike.util.ValidationUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SearchActivity extends AppCompatActivity {
    private static final String STATE_HAS_SEARCHED = "has_searched";

    private final List<Hike> results = new ArrayList<>();
    private EditText nameInput;
    private EditText locationInput;
    private EditText lengthInput;
    private EditText dateInput;
    private ArrayAdapter<String> adapter;
    private TextView emptyView;
    private DatabaseHelper database;
    private boolean hasSearched;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        database = new DatabaseHelper(this);
        nameInput = findViewById(R.id.inputSearchName);
        locationInput = findViewById(R.id.inputSearchLocation);
        lengthInput = findViewById(R.id.inputSearchLength);
        dateInput = findViewById(R.id.inputSearchDate);
        emptyView = findViewById(R.id.textEmptySearch);

        ListView list = findViewById(R.id.listSearchResults);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, HikeDetailActivity.class);
            intent.putExtra(HikeDetailActivity.EXTRA_HIKE_ID, results.get(position).getId());
            startActivity(intent);
        });
        dateInput.setOnClickListener(v -> showDatePicker());
        findViewById(R.id.buttonSearch).setOnClickListener(v -> search());
        findViewById(R.id.buttonClearSearch).setOnClickListener(v -> clear());
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
        hasSearched = savedInstanceState != null && savedInstanceState.getBoolean(STATE_HAS_SEARCHED);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasSearched) search();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putBoolean(STATE_HAS_SEARCHED, hasSearched);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    private void showDatePicker() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) ->
                dateInput.setText(String.format(Locale.ROOT, "%04d-%02d-%02d",
                        year, month + 1, day)), now.get(Calendar.YEAR),
                now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void search() {
        String length = lengthInput.getText().toString().trim();
        if (!ValidationUtils.isBlank(length)
                && ValidationUtils.parsePositiveDouble(length) == null) {
            lengthInput.setError("Enter a positive length or leave blank.");
            lengthInput.requestFocus();
            return;
        }
        hasSearched = true;
        SearchCriteria criteria = new SearchCriteria(nameInput.getText().toString(),
                locationInput.getText().toString(), length, dateInput.getText().toString());
        results.clear();
        results.addAll(database.searchHikes(criteria));
        adapter.clear();
        for (Hike hike : results) adapter.add(hike.toString());
        adapter.notifyDataSetChanged();
        emptyView.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void clear() {
        hasSearched = false;
        nameInput.setText("");
        locationInput.setText("");
        lengthInput.setText("");
        dateInput.setText("");
        results.clear();
        adapter.clear();
        adapter.notifyDataSetChanged();
        emptyView.setVisibility(View.GONE);
    }
}
