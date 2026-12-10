package com.example.sae302;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {
    ImageButton button_logo;
    Button button_search;
    Button button_save;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        button_logo = findViewById(R.id.logo);
        button_search = findViewById(R.id.search);
        button_save = findViewById(R.id.save);

        button_logo.setOnClickListener( View -> {
            Intent i = new Intent(SettingsActivity.this, MainActivity.class);
            startActivity(i);
        });

        button_search.setOnClickListener(View -> {
            Intent i = new Intent(SettingsActivity.this, SearchActivity.class);
            startActivity(i);
        });

        button_save.setOnClickListener(View -> {
            Intent i = new Intent(SettingsActivity.this, MainActivity.class);
            startActivity(i);
        });
    }
}