package com.jewelryshop.app.activities;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.jewelryshop.app.R;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        ImageView ivBack = findViewById(R.id.ivAboutBack);
        ivBack.setOnClickListener(v -> { finish(); overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right); });
    }
    @Override public void onBackPressed() { finish(); overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right); }
}
