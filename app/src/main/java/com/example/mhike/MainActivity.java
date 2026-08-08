package com.example.mhike;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        findViewById(R.id.buttonAddHike).setOnClickListener(v -> startActivity(new Intent(this, HikeFormActivity.class)));
        findViewById(R.id.buttonViewHikes).setOnClickListener(v -> startActivity(new Intent(this, HikeListActivity.class)));
        findViewById(R.id.buttonSearchHikes).setOnClickListener(v -> startActivity(new Intent(this, SearchActivity.class)));
    }
}
