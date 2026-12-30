package com.example.studentassignmentmanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.tasks.Task;
import com.google.api.services.drive.DriveScopes;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final String PREFS_NAME = "LoginPrefs";
    private static final String KEY_REMEMBER_ME = "rememberMe";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_ROLE = "role";

    private TextInputEditText etUsername, etPassword;
    private MaterialCheckBox cbRememberMe;
    private DatabaseHelper dbHelper;
    private SharedPreferences loginPrefs;

    private final ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                handleGoogleSignInResult(result.getData());
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        loginPrefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnRegister = findViewById(R.id.btnGotoRegister);
        MaterialButton btnGoogleSignIn = findViewById(R.id.btnGoogleLogin);
        ImageView ivLoginLogo = findViewById(R.id.ivLogo);

        // Load logo using Glide
        Glide.with(this)
                .load(R.drawable.login_logo)
                .into(ivLoginLogo);

        // Check if session exists
        if (loginPrefs.getBoolean(KEY_REMEMBER_ME, false)) {
            String role = loginPrefs.getString(KEY_ROLE, null);
            if (role != null) {
                navigateToMain(role);
            }
        }

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString();
            String password = etPassword.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String role = dbHelper.checkUser(username, password);
            if (role != null) {
                saveLoginSession(username, role, cbRememberMe.isChecked());
                navigateToMain(role);
            } else {
                Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        });

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        btnGoogleSignIn.setOnClickListener(v -> signInWithGoogle());
    }

    private void signInWithGoogle() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope(DriveScopes.DRIVE_FILE))
                .build();

        GoogleSignInClient googleSignInClient = GoogleSignIn.getClient(this, gso);
        googleSignInLauncher.launch(googleSignInClient.getSignInIntent());
    }

    private void saveLoginSession(String username, String role, boolean rememberMe) {
        SharedPreferences.Editor editor = loginPrefs.edit();
        if (rememberMe) {
            editor.putBoolean(KEY_REMEMBER_ME, true);
            editor.putString(KEY_USERNAME, username);
            editor.putString(KEY_ROLE, role);
        } else {
            editor.clear();
        }
        editor.apply();
    }

    private void handleGoogleSignInResult(Intent data) {
        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            saveLoginSession(account.getEmail(), "STUDENT", cbRememberMe.isChecked());
            navigateToMain("STUDENT");
        } catch (ApiException e) {
            int statusCode = e.getStatusCode();
            
            // Handle cancellation (12501) gracefully without showing an error toast
            if (statusCode == 12501) {
                Log.d(TAG, "Google Sign-In cancelled by user");
                return;
            }

            String errorMessage = "Google Sign-In failed. Code: " + statusCode;
            
            if (statusCode == 10) {
                errorMessage += " (DEVELOPER_ERROR: Check SHA-1 or Client ID)";
            } else if (statusCode == 12500) {
                errorMessage += " (SIGN_IN_FAILED: Check Consent screen)";
            } else if (statusCode == 7) {
                errorMessage += " (NETWORK_ERROR)";
            }

            Log.e(TAG, "signInResult:failed code=" + statusCode);
            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
        }
    }

    private void navigateToMain(String role) {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("USER_ROLE", role);
        startActivity(intent);
        finish();
    }
}
