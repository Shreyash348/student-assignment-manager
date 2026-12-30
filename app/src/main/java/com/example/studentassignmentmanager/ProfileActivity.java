package com.example.studentassignmentmanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "LoginPrefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_ROLE = "role";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ImageView ivProfileImage = findViewById(R.id.ivProfileImage);
        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileRole = findViewById(R.id.tvProfileRole);
        MaterialButton btnLogout = findViewById(R.id.btnLogoutProfile);

        findViewById(R.id.toolbarProfile).setOnClickListener(v -> finish());

        // Check for Google account first
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            tvProfileName.setText(account.getDisplayName());
            tvProfileRole.setText("Role: Student (Google)");
            if (account.getPhotoUrl() != null) {
                Glide.with(this).load(account.getPhotoUrl()).circleCrop().into(ivProfileImage);
            }
        } else {
            // Check manual login from SharedPreferences
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String username = prefs.getString(KEY_USERNAME, "User");
            String role = prefs.getString(KEY_ROLE, "STUDENT");
            
            tvProfileName.setText(username);
            tvProfileRole.setText("Role: " + role);
            ivProfileImage.setImageResource(android.R.drawable.ic_menu_myplaces);
        }

        btnLogout.setOnClickListener(v -> logout());
    }

    private void logout() {
        // Sign out from Google
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build();
        GoogleSignInClient client = GoogleSignIn.getClient(this, gso);
        client.signOut().addOnCompleteListener(task -> {
            // Clear preferences
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit().clear().apply();

            // Redirect to Login
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
