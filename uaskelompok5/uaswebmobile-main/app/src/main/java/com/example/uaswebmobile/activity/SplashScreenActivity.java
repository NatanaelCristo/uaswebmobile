package com.example.uaswebmobile.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.example.uaswebmobile.R;
import com.example.uaswebmobile.util.SharedPrefManager;

public class SplashScreenActivity extends AppCompatActivity {
    private static final int SPLASH_DURATION = 3000; // 3 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPrefManager sharedPrefManager = new SharedPrefManager(this);
            
            Intent intent;
            if (sharedPrefManager.isLoggedIn()) {
                String role = sharedPrefManager.getRole();
                if ("employer".equals(role)) {
                    intent = new Intent(this, EmployerJobManagementActivity.class);
                } else {
                    intent = new Intent(this, JobSeekerDashboardActivity.class);
                }
            } else {
                intent = new Intent(this, LoginActivity.class);
            }
            
            startActivity(intent);
            finish();
        }, SPLASH_DURATION);
    }
}

