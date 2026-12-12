package hu.kulturflow.model;

import java.time.LocalDateTime;

public class TechnicalRider {
    private final int id;
    private final int eventId;
    private final String fileName;
    private final String contentType;
    private final long fileSizeBytes;
    private final String storagePath;
    private final LocalDateTime uploadedAt;

    public TechnicalRider(
            int id,
            int eventId,
            String fileName,
            String contentType,
            long fileSizeBytes,
            String storagePath,
            LocalDateTime uploadedAt
    ) {
        this.id = id;
        this.eventId = eventId;
        this.fileName = fileName;
        this.contentType = contentType;
        this.fileSizeBytes = fileSizeBytes;
        this.storagePath = storagePath;
        this.uploadedAt = uploadedAt;
    }

    public int getId() {
        return id;
    }

    public int getEventId() {
        return eventId;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}