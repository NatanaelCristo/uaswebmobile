package com.example.uaswebmobile.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import com.example.uaswebmobile.R;
import com.example.uaswebmobile.database.AppDatabase;
import com.example.uaswebmobile.util.SharedPrefManager;

public class JobSeekerDashboardActivity extends AppCompatActivity {
    private AppDatabase database;
    private SharedPrefManager sharedPrefManager;
    private TextView tvTotalApplications, tvBookmarks, tvActiveJobs;
    private CardView cvApplications, cvBookmarks, cvJobs, cvProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_seeker_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Dashboard");
        }

        database = AppDatabase.getDatabase(this);
        sharedPrefManager = new SharedPrefManager(this);

        if (!sharedPrefManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        initViews();
        loadStatistics();
        setupClickListeners();
    }

    private void initViews() {
        tvTotalApplications = findViewById(R.id.tvTotalApplications);
        tvBookmarks = findViewById(R.id.tvBookmarks);
        tvActiveJobs = findViewById(R.id.tvActiveJobs);
        cvApplications = findViewById(R.id.cvApplications);
        cvBookmarks = findViewById(R.id.cvBookmarks);
        cvJobs = findViewById(R.id.cvJobs);
        cvProfile = findViewById(R.id.cvProfile);
    }

    private void loadStatistics() {
        int userId = sharedPrefManager.getUserId();
        
        int totalApplications = database.applicationDao().getApplicationsByJobSeeker(userId).size();
        int totalBookmarks = database.bookmarkDao().getBookmarksByJobSeeker(userId).size();
        int activeJobs = database.jobDao().getAllActiveJobs().size();

        tvTotalApplications.setText(String.valueOf(totalApplications));
        tvBookmarks.setText(String.valueOf(totalBookmarks));
        tvActiveJobs.setText(String.valueOf(activeJobs));
    }

    private void setupClickListeners() {
        cvApplications.setOnClickListener(v -> {
            startActivity(new Intent(this, ApplicationManagementActivity.class));
        });

        cvBookmarks.setOnClickListener(v -> {
            startActivity(new Intent(this, BookmarkActivity.class));
        });

        cvJobs.setOnClickListener(v -> {
            startActivity(new Intent(this, JobListActivity.class));
        });

        cvProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, JobSeekerProfileActivity.class));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_job_seeker, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuProfile) {
            startActivity(new Intent(this, JobSeekerProfileActivity.class));
            return true;
        } else if (id == R.id.menuBookmarks) {
            startActivity(new Intent(this, BookmarkActivity.class));
            return true;
        } else if (id == R.id.menuLogout) {
            sharedPrefManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }
}

