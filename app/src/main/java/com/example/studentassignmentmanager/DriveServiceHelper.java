package com.example.studentassignmentmanager;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.api.client.http.FileContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Collections;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class DriveServiceHelper {
    private final Executor mExecutor = Executors.newSingleThreadExecutor();
    private final Drive mDriveService;

    public DriveServiceHelper(Drive driveService) {
        mDriveService = driveService;
    }

    public Task<String> createFile(String filePath) {
        return Tasks.call(mExecutor, () -> {
            File metadata = new File()
                    .setParents(Collections.singletonList("root"))
                    .setMimeType("application/x-sqlite3")
                    .setName("NotesDB_backup.db");

            java.io.File filePathSource = new java.io.File(filePath);
            FileContent mediaContent = new FileContent("application/x-sqlite3", filePathSource);

            File googleFile = mDriveService.files().create(metadata, mediaContent).execute();
            if (googleFile == null) {
                throw new IOException("Null result when creating file.");
            }

            return googleFile.getId();
        });
    }

    public Task<String> updateFile(String fileId, String filePath) {
        return Tasks.call(mExecutor, () -> {
            File metadata = new File().setName("NotesDB_backup.db");
            java.io.File filePathSource = new java.io.File(filePath);
            FileContent mediaContent = new FileContent("application/x-sqlite3", filePathSource);

            File googleFile = mDriveService.files().update(fileId, metadata, mediaContent).execute();
            if (googleFile == null) {
                throw new IOException("Null result when updating file.");
            }

            return googleFile.getId();
        });
    }

    public Task<String> findFileId() {
        return Tasks.call(mExecutor, () -> {
            FileList result = mDriveService.files().list()
                    .setQ("name = 'NotesDB_backup.db' and trashed = false")
                    .setSpaces("drive")
                    .setFields("files(id)")
                    .execute();
            if (result.getFiles().size() > 0) {
                return result.getFiles().get(0).getId();
            }
            return null;
        });
    }

    public Task<Void> downloadFile(String fileId, java.io.File targetFile) {
        return Tasks.call(mExecutor, () -> {
            try (OutputStream outputStream = new FileOutputStream(targetFile)) {
                mDriveService.files().get(fileId).executeMediaAndDownloadTo(outputStream);
            }
            return null;
        });
    }
}
