package com.example.uaswebmobile.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.example.uaswebmobile.R;
import com.example.uaswebmobile.database.AppDatabase;
import com.example.uaswebmobile.entity.Application;
import com.example.uaswebmobile.entity.Bookmark;
import com.example.uaswebmobile.entity.Job;
import com.example.uaswebmobile.util.SharedPrefManager;
import com.example.uaswebmobile.util.SweetAlertHelper;
import cn.pedant.SweetAlert.SweetAlertDialog;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class JobDetailActivity extends AppCompatActivity {
    private TextView tvJobTitle, tvCompany, tvLocation, tvType, tvSalary, tvDescription, tvDate;
    private Button btnApply, btnBookmark;
    private AppDatabase database;
    private SharedPrefManager sharedPrefManager;
    private Job job;
    private boolean isBookmarked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        database = AppDatabase.getDatabase(this);
        sharedPrefManager = new SharedPrefManager(this);

        int jobId = getIntent().getIntExtra("job_id", -1);
        if (jobId == -1) {
            SweetAlertHelper.showError(this, "Error", "Job tidak ditemukan");
            finish();
            return;
        }

        job = database.jobDao().getJobById(jobId);
        if (job == null) {
            SweetAlertHelper.showError(this, "Error", "Job tidak ditemukan");
            finish();
            return;
        }

        tvJobTitle = findViewById(R.id.tvJobTitle);
        tvCompany = findViewById(R.id.tvCompany);
        tvLocation = findViewById(R.id.tvLocation);
        tvType = findViewById(R.id.tvType);
        tvSalary = findViewById(R.id.tvSalary);
        tvDescription = findViewById(R.id.tvDescription);
        tvDate = findViewById(R.id.tvDate);
        btnApply = findViewById(R.id.btnApply);
        btnBookmark = findViewById(R.id.btnBookmark);

        displayJobDetails();
        checkBookmarkStatus();
        checkApplicationStatus();

        btnBookmark.setOnClickListener(v -> toggleBookmark());
        btnApply.setOnClickListener(v -> applyJob());
    }

    private void displayJobDetails() {
        tvJobTitle.setText(job.judulPekerjaan);
        tvCompany.setText(job.namaPerusahaan);
        tvLocation.setText(job.lokasi);
        tvType.setText(job.tipePekerjaan);
        tvSalary.setText(formatCurrency(job.gajiMin) + " - " + formatCurrency(job.gajiMax));
        tvDescription.setText(job.deskripsi);
        tvDate.setText("Diposting: " + job.tanggalPosting);

        // Set background and text color based on job type
        if ("full-time".equalsIgnoreCase(job.tipePekerjaan)) {
            tvType.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_job_type_full_time));
        } else if ("part-time".equalsIgnoreCase(job.tipePekerjaan)) {
            tvType.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_job_type_part_time));
        } else {
            tvType.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_job_type_default));
        }
        tvType.setTextColor(Color.WHITE);
        tvType.setPadding(16, 8, 16, 8);
    }

    private String formatCurrency(int amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return format.format(amount).replace(",00", "");
    }

    private void checkBookmarkStatus() {
        int userId = sharedPrefManager.getUserId();
        Bookmark bookmark = database.bookmarkDao().getBookmarkByJobAndSeeker(job.id, userId);
        isBookmarked = bookmark != null;
        btnBookmark.setText(isBookmarked ? "Hapus Bookmark" : "Bookmark");
    }

    private void checkApplicationStatus() {
        int userId = sharedPrefManager.getUserId();
        Application application = database.applicationDao().getApplicationByJobAndSeeker(job.id, userId);
        if (application != null) {
            btnApply.setEnabled(false);
            btnApply.setText("Sudah Dilamar - " + application.status);
        }
    }

    private void toggleBookmark() {
        int userId = sharedPrefManager.getUserId();
        if (isBookmarked) {
            Bookmark bookmark = database.bookmarkDao().getBookmarkByJobAndSeeker(job.id, userId);
            if (bookmark != null) {
                database.bookmarkDao().deleteBookmark(bookmark);
                SweetAlertHelper.showSuccess(this, "Berhasil", "Bookmark dihapus");
            }
        } else {
            Bookmark bookmark = new Bookmark(job.id, userId);
            database.bookmarkDao().insertBookmark(bookmark);
            SweetAlertHelper.showSuccess(this, "Berhasil", "Job berhasil di-bookmark");
        }
        checkBookmarkStatus();
    }

    private void applyJob() {
        int userId = sharedPrefManager.getUserId();

        // Check if already applied
        Application existing = database.applicationDao().getApplicationByJobAndSeeker(job.id, userId);
        if (existing != null) {
            SweetAlertHelper.showWarning(this, "Perhatian", "Anda sudah melamar pekerjaan ini");
            return;
        }

        SweetAlertHelper.showConfirmDialog(this, "Konfirmasi", 
            "Apakah Anda yakin ingin melamar pekerjaan ini?",
            "Ya, Lamar", "Batal",
            sDialog -> {
                sDialog.dismissWithAnimation();
                
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                String tanggalLamaran = sdf.format(new Date());

                Application application = new Application(job.id, userId, "submitted", tanggalLamaran);
                long result = database.applicationDao().insertApplication(application);

                if (result > 0) {
                    SweetAlertHelper.showSuccess(this, "Berhasil!", "Lamaran berhasil dikirim!");
                    btnApply.setEnabled(false);
                    btnApply.setText("Sudah Dilamar - submitted");
                } else {
                    SweetAlertHelper.showError(this, "Gagal", "Gagal mengirim lamaran. Silakan coba lagi.");
                }
            });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
