package com.example.studentassignmentmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.Scope;
import com.google.android.material.search.SearchBar;
import com.google.android.material.search.SearchView;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class MainActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private NoteAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Note> notesList;
    private DriveServiceHelper mDriveServiceHelper;
    private String userRole = "STUDENT";
    private boolean pendingSync = false;
    private boolean pendingRestore = false;
    private DatabaseReference mDatabase;
    private static final String DB_URL = "https://studentassignmentmanager-598af-default-rtdb.asia-southeast1.firebasedatabase.app";

    private final ActivityResultLauncher<Intent> signInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    handleSignInResult(result.getData());
                } else {
                    pendingSync = false;
                    pendingRestore = false;
                    Toast.makeText(this, "Cloud access denied", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userRole = getIntent().getStringExtra("USER_ROLE");
        if (userRole == null) userRole = "STUDENT";

        mDatabase = FirebaseDatabase.getInstance(DB_URL).getReference("notes");
        dbHelper = new DatabaseHelper(this);
        notesList = new ArrayList<>();

        RecyclerView recyclerView = findViewById(R.id.recyclerViewNotes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new NoteAdapter(notesList, this);
        recyclerView.setAdapter(adapter);

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAddNote);
        fab.setVisibility(View.VISIBLE);
        
        setTitle("Dashboard");

        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
            intent.putExtra("USER_ROLE", userRole);
            startActivity(intent);
        });

        setupSearchAndMenu();
        checkExistingGoogleAccount();
        listenForNotes();
    }

    private void listenForNotes() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                notesList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Note note = postSnapshot.getValue(Note.class);
                    if (note != null) {
                        notesList.add(note);
                    }
                }
                adapter.setNotes(notesList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Failed to load notes: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSearchAndMenu() {
        SearchBar searchBar = findViewById(R.id.search_bar);
        SearchView searchView = findViewById(R.id.search_view);
        
        searchBar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_profile) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                intent.putExtra("USER_ROLE", userRole);
                startActivity(intent);
                return true;
            } else if (id == R.id.action_sync) {
                if (mDriveServiceHelper == null) {
                    pendingSync = true;
                    requestSignIn();
                } else {
                    syncToDrive();
                }
                return true;
            }
            return false;
        });

        searchView.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterNotes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterNotes(String query) {
        if (query.isEmpty()) {
            adapter.setNotes(notesList);
        } else {
            List<Note> filtered = notesList.stream()
                    .filter(n -> n.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                            n.getContent().toLowerCase().contains(query.toLowerCase()))
                    .collect(Collectors.toList());
            adapter.setNotes(filtered);
        }
    }

    private void checkExistingGoogleAccount() {
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            initializeDriveHelper(account);
        }
    }

    private void requestSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope(DriveScopes.DRIVE_FILE))
                .requestIdToken(getString(R.string.google_client_id))
                .build();
        GoogleSignInClient client = GoogleSignIn.getClient(this, gso);
        signInLauncher.launch(client.getSignInIntent());
    }

    private void handleSignInResult(Intent result) {
        GoogleSignIn.getSignedInAccountFromIntent(result)
                .addOnSuccessListener(this::initializeDriveHelper)
                .addOnFailureListener(exception -> {
                    pendingSync = false;
                    pendingRestore = false;
                    Toast.makeText(this, "Sign in failed: " + exception.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void initializeDriveHelper(GoogleSignInAccount googleAccount) {
        GoogleAccountCredential credential = GoogleAccountCredential.usingOAuth2(
                this, Collections.singleton(DriveScopes.DRIVE_FILE));
        credential.setSelectedAccount(googleAccount.getAccount());
        Drive googleDriveService = new Drive.Builder(
                new NetHttpTransport(),
                new GsonFactory(),
                credential)
                .setApplicationName("NoteApp")
                .build();
        mDriveServiceHelper = new DriveServiceHelper(googleDriveService);
        
        if (pendingSync) {
            pendingSync = false;
            syncToDrive();
        } else if (pendingRestore) {
            pendingRestore = false;
            restoreFromDrive();
        }
    }

    private void syncToDrive() {
        if (mDriveServiceHelper == null) return;
        String dbPath = getDatabasePath("NotesDB").getAbsolutePath();
        mDriveServiceHelper.findFileId().addOnSuccessListener(fileId -> {
            if (fileId == null) {
                mDriveServiceHelper.createFile(dbPath).addOnSuccessListener(id -> Toast.makeText(this, "Database synced!", Toast.LENGTH_SHORT).show());
            } else {
                mDriveServiceHelper.updateFile(fileId, dbPath).addOnSuccessListener(id -> Toast.makeText(this, "Cloud update success!", Toast.LENGTH_SHORT).show());
            }
        }).addOnFailureListener(e -> Toast.makeText(this, "Cloud error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void restoreFromDrive() {
        if (mDriveServiceHelper == null) return;
        mDriveServiceHelper.findFileId().addOnSuccessListener(fileId -> {
            if (fileId != null) {
                File localDb = getDatabasePath("NotesDB");
                mDriveServiceHelper.downloadFile(fileId, localDb).addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Data restored!", Toast.LENGTH_SHORT).show();
                });
            } else {
                Toast.makeText(this, "No cloud backup found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
        intent.putExtra("NOTE_ID", note.getId());
        intent.putExtra("USER_ROLE", userRole);
        startActivity(intent);
    }
}
