package com.example.studentassignmentmanager;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class AddEditNoteActivity extends AppCompatActivity {

    private static final String TAG = "AddEditNoteActivity";
    private static final int REQUEST_PERMISSION_RECORD = 2;
    private static final String PREFS_NAME = "LoginPrefs";
    private static final String KEY_USERNAME = "username";
    private static final String DB_URL = "https://studentassignmentmanager-598af-default-rtdb.asia-southeast1.firebasedatabase.app";

    private TextInputEditText editTextTitle, editTextContent;
    private Spinner spinnerCategory;
    private ImageView imageViewAttachment;
    private MaterialCardView cardImage;
    private Chip chipVoice, chipFile;
    private MaterialButton buttonPlayVoice, buttonVoiceNote, buttonOpenFile, buttonSave;
    private View uploadControls, imageControls, fileControls, voiceControls;
    private TextInputLayout layoutTitle, layoutContent;
    private MaterialCardView cardCategory;

    private String selectedImagePath = "";
    private String voiceFilePath = "";
    private String selectedFilePath = "";
    private boolean isRecording = false;
    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private String noteId = null;
    private String userRole = "STUDENT";
    private String currentUserId = "";
    private String currentUserName = "";
    private String noteOwnerId = "";

    private DatabaseReference mDatabase;

    private static final String[] CATEGORIES = {"Text Only", "Image", "Voice", "Document"};

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        try {
                            // Take persistable permission to prevent SecurityException on reload
                            getContentResolver().takePersistableUriPermission(imageUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (Exception e) {
                            Log.e(TAG, "Failed to take persistable URI permission", e);
                        }
                        selectedImagePath = imageUri.toString();
                        cardImage.setVisibility(View.VISIBLE);
                        imageViewAttachment.setImageURI(imageUri);
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri fileUri = result.getData().getData();
                    if (fileUri != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(fileUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (Exception e) {
                            Log.e(TAG, "Failed to take persistable URI permission", e);
                        }
                        selectedFilePath = fileUri.toString();
                        chipFile.setVisibility(View.VISIBLE);
                        buttonOpenFile.setVisibility(View.VISIBLE);
                        Toast.makeText(this, "File attached", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_note);

        mDatabase = FirebaseDatabase.getInstance(DB_URL).getReference("notes");
        userRole = getIntent().getStringExtra("USER_ROLE");

        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            currentUserId = account.getId();
            currentUserName = account.getDisplayName();
        } else {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            currentUserId = prefs.getString(KEY_USERNAME, "anonymous");
            currentUserName = currentUserId;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        editTextTitle = findViewById(R.id.editTextTitle);
        editTextContent = findViewById(R.id.editTextContent);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        imageViewAttachment = findViewById(R.id.imageViewAttachment);
        cardImage = findViewById(R.id.cardImage);
        chipVoice = findViewById(R.id.chipVoice);
        chipFile = findViewById(R.id.chipFile);
        buttonVoiceNote = findViewById(R.id.buttonVoiceNote);
        buttonPlayVoice = findViewById(R.id.buttonPlayVoice);
        buttonOpenFile = findViewById(R.id.buttonOpenFile);
        buttonSave = findViewById(R.id.buttonSave);
        uploadControls = findViewById(R.id.adminControls);
        imageControls = findViewById(R.id.imageControls);
        fileControls = findViewById(R.id.fileControls);
        voiceControls = findViewById(R.id.voiceControls);
        layoutTitle = findViewById(R.id.layoutTitle);
        layoutContent = findViewById(R.id.layoutContent);
        cardCategory = findViewById(R.id.cardCategory);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateVisibilityBasedOnCategory(CATEGORIES[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        if (getIntent().hasExtra("NOTE_ID")) {
            noteId = getIntent().getStringExtra("NOTE_ID");
            loadNote(noteId);
        } else {
            uploadControls.setVisibility(View.VISIBLE);
        }

        findViewById(R.id.buttonAddImage).setOnClickListener(v -> pickImage());
        findViewById(R.id.buttonAddFile).setOnClickListener(v -> pickFile());
        buttonVoiceNote.setOnClickListener(v -> toggleRecording());
        buttonPlayVoice.setOnClickListener(v -> playVoiceNote());
        buttonOpenFile.setOnClickListener(v -> openFile());
        buttonSave.setOnClickListener(v -> saveNote());
    }

    private void updateVisibilityBasedOnCategory(String category) {
        if (noteId != null && !currentUserId.equals(noteOwnerId)) {
            imageControls.setVisibility(View.GONE);
            fileControls.setVisibility(View.GONE);
            voiceControls.setVisibility(View.GONE);
            return;
        }

        imageControls.setVisibility(View.GONE);
        fileControls.setVisibility(View.GONE);
        voiceControls.setVisibility(View.GONE);

        switch (category) {
            case "Image": imageControls.setVisibility(View.VISIBLE); break;
            case "Voice": voiceControls.setVisibility(View.VISIBLE); break;
            case "Document": fileControls.setVisibility(View.VISIBLE); break;
        }
    }

    private void loadNote(String id) {
        mDatabase.child(id).get().addOnSuccessListener(snapshot -> {
            Note note = snapshot.getValue(Note.class);
            if (note != null) {
                noteOwnerId = note.getUserId();
                editTextTitle.setText(note.getTitle());
                editTextContent.setText(note.getContent());
                selectedImagePath = note.getImagePath();
                voiceFilePath = note.getVoicePath();
                selectedFilePath = note.getFilePath();
                
                int pos = 0;
                for(int i=0; i<CATEGORIES.length; i++) {
                    if(CATEGORIES[i].equals(note.getCategory())) pos = i;
                }
                spinnerCategory.setSelection(pos);

                try {
                    if (selectedImagePath != null && !selectedImagePath.isEmpty()) {
                        cardImage.setVisibility(View.VISIBLE);
                        imageViewAttachment.setImageURI(Uri.parse(selectedImagePath));
                    }
                } catch (SecurityException se) {
                    Log.e(TAG, "No permission for image: " + selectedImagePath);
                    cardImage.setVisibility(View.GONE);
                    Toast.makeText(this, "Cannot access previous image", Toast.LENGTH_SHORT).show();
                }

                if (voiceFilePath != null && !voiceFilePath.isEmpty()) {
                    chipVoice.setVisibility(View.VISIBLE);
                    buttonPlayVoice.setVisibility(View.VISIBLE);
                }
                if (selectedFilePath != null && !selectedFilePath.isEmpty()) {
                    chipFile.setVisibility(View.VISIBLE);
                    buttonOpenFile.setVisibility(View.VISIBLE);
                }

                if (!currentUserId.equals(noteOwnerId)) {
                    uploadControls.setVisibility(View.GONE);
                    editTextTitle.setEnabled(false);
                    editTextContent.setEnabled(false);
                    spinnerCategory.setEnabled(false);
                } else {
                    uploadControls.setVisibility(View.VISIBLE);
                }
                invalidateOptionsMenu();
            }
        }).addOnFailureListener(e -> Log.e(TAG, "Error loading note", e));
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void pickFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        filePickerLauncher.launch(intent);
    }

    private void openFile() {
        if (selectedFilePath == null || selectedFilePath.isEmpty()) return;
        try {
            Uri fileUri = Uri.parse(selectedFilePath);
            String mime = getContentResolver().getType(fileUri);
            if (mime == null) mime = "*/*";

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(fileUri, mime);
            // CRITICAL: Grant permission to the app that will open this file
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            startActivity(Intent.createChooser(intent, "Open with..."));
        } catch (Exception e) {
            Log.e(TAG, "Error opening file", e);
            Toast.makeText(this, "No app found to open this file or permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_PERMISSION_RECORD);
            return;
        }
        if (!isRecording) startRecording(); else stopRecording();
    }

    private void startRecording() {
        File dir = getExternalFilesDir(null);
        if (dir == null) return;
        voiceFilePath = dir.getAbsolutePath() + "/" + UUID.randomUUID().toString() + ".3gp";
        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        mediaRecorder.setOutputFile(voiceFilePath);
        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecording = true;
            buttonVoiceNote.setText("Stop Recording");
            chipVoice.setVisibility(View.VISIBLE);
            chipVoice.setText("Recording...");
        } catch (IOException e) { 
            Log.e(TAG, "Recording failed", e);
            Toast.makeText(this, "Recording failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            try { mediaRecorder.stop(); } catch (RuntimeException e) {}
            mediaRecorder.release();
            mediaRecorder = null;
            isRecording = false;
            buttonVoiceNote.setText("Record Voice");
            chipVoice.setText("Voice Note Attached");
            buttonPlayVoice.setVisibility(View.VISIBLE);
        }
    }

    private void playVoiceNote() {
        if (voiceFilePath == null || voiceFilePath.isEmpty()) return;
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop(); mediaPlayer.release(); mediaPlayer = null;
            buttonPlayVoice.setText("Play Voice Note");
            return;
        }
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(voiceFilePath);
            mediaPlayer.prepare();
            mediaPlayer.start();
            buttonPlayVoice.setText("Stop Playing");
            mediaPlayer.setOnCompletionListener(mp -> {
                buttonPlayVoice.setText("Play Voice Note");
                mediaPlayer.release(); mediaPlayer = null;
            });
        } catch (IOException e) { Toast.makeText(this, "Error playing audio", Toast.LENGTH_SHORT).show(); }
    }

    private void saveNote() {
        String title = editTextTitle.getText().toString().trim();
        String content = editTextContent.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (title.isEmpty()) {
            layoutTitle.setError("Title required");
            return;
        }

        buttonSave.setEnabled(false);
        Toast.makeText(this, "Uploading...", Toast.LENGTH_SHORT).show();

        if (noteId == null) {
            noteId = mDatabase.push().getKey();
        }
        
        if (noteId == null) {
            Toast.makeText(this, "Database connection error", Toast.LENGTH_SHORT).show();
            buttonSave.setEnabled(true);
            return;
        }

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        
        String img = (selectedImagePath == null) ? "" : selectedImagePath;
        String voice = (voiceFilePath == null) ? "" : voiceFilePath;
        String file = (selectedFilePath == null) ? "" : selectedFilePath;

        Note note = new Note(noteId, title, content, category, img, voice, file, timestamp, currentUserId, currentUserName);

        mDatabase.child(noteId).setValue(note).addOnCompleteListener(task -> {
            buttonSave.setEnabled(true);
            if (task.isSuccessful()) {
                Toast.makeText(AddEditNoteActivity.this, "Note uploaded successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Exception e = task.getException();
                Toast.makeText(AddEditNoteActivity.this, "Error: " + (e != null ? e.getMessage() : "Unknown"), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (noteId != null && currentUserId.equals(noteOwnerId)) {
            getMenuInflater().inflate(R.menu.note_edit_menu, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_delete) {
            showDeleteConfirmation();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    mDatabase.child(noteId).removeValue().addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mediaPlayer != null) { mediaPlayer.release(); mediaPlayer = null; }
    }
}
