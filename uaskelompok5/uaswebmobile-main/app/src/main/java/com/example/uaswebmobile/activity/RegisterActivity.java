package com.example.uaswebmobile.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.appcompat.app.AppCompatActivity;
import com.example.uaswebmobile.R;
import com.example.uaswebmobile.database.AppDatabase;
import com.example.uaswebmobile.entity.User;
import com.example.uaswebmobile.util.SweetAlertHelper;
import cn.pedant.SweetAlert.SweetAlertDialog;

public class RegisterActivity extends AppCompatActivity {
    private EditText etUsername, etEmail, etPassword, etConfirmPassword;
    private RadioGroup rgRole;
    private RadioButton rbJobSeeker, rbEmployer;
    private Button btnRegister;
    private AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        getSupportActionBar().setTitle("Register");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        database = AppDatabase.getDatabase(this);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        rgRole = findViewById(R.id.rgRole);
        rbJobSeeker = findViewById(R.id.rbJobSeeker);
        rbEmployer = findViewById(R.id.rbEmployer);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();
            int selectedRoleId = rgRole.getCheckedRadioButtonId();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                SweetAlertHelper.showWarning(this, "Perhatian", "Semua field harus diisi");
                return;
            }

            if (!password.equals(confirmPassword)) {
                SweetAlertHelper.showError(this, "Error", "Password tidak cocok");
                return;
            }

            if (selectedRoleId == -1) {
                SweetAlertHelper.showWarning(this, "Perhatian", "Pilih role terlebih dahulu");
                return;
            }

            // Check if username already exists
            if (database.userDao().getUserByUsername(username) != null) {
                SweetAlertHelper.showError(this, "Error", "Username sudah digunakan");
                return;
            }

            // Check if email already exists
            if (database.userDao().getUserByEmail(email) != null) {
                SweetAlertHelper.showError(this, "Error", "Email sudah digunakan");
                return;
            }

            String role = selectedRoleId == rbJobSeeker.getId() ? "job_seeker" : "employer";

            User user = new User(username, email, password, role);
            long userId = database.userDao().insertUser(user);

            if (userId > 0) {
                SweetAlertHelper.showSuccessWithCallback(this, "Berhasil!", "Registrasi berhasil! Silakan login.", 
                    sDialog -> {
                        sDialog.dismissWithAnimation();
                        finish();
                    });
            } else {
                SweetAlertHelper.showError(this, "Gagal", "Registrasi gagal. Silakan coba lagi.");
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
